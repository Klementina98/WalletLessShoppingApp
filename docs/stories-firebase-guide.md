# Merchant stories: Firebase guide

How to add, change and remove merchant stories, and how to set up the database rules. For the design behind it see [merchant-stories-design.md](merchant-stories-design.md).

For now stories are managed by hand in the Firebase console. The app only reads them.

## Where stories live

Realtime Database, next to the merchant catalogue:

```
MKD/{merchantKey}                          merchant catalogue (existing)
stories/MKD/{merchantKey}/{storyId}        one record per story
```

- `{merchantKey}` is the key of the merchant under `MKD`. The app uses the merchant's `id` field to look the merchant up under `MKD`, so **the key and the `id` field must be the same value**. Copy it from the merchant's node.
- `{storyId}` can be any unique key. Firebase's "+" button or the keys used in the sample file both work.

## Story fields

| Field | Type | Required | Meaning |
|---|---|---|---|
| `imageUrl` | string | yes | `https` link to the story image |
| `startsAt` | number | yes | epoch milliseconds, shown from this time |
| `expiresAt` | number | yes | epoch milliseconds, hidden from this time; must be later than `startsAt` |
| `order` | number | no (default 0) | position among the merchant's stories, lowest first |
| `linkUrl` | string | no | `https` link opened by the "See offer" button |

A story is silently dropped by the app when:
- `imageUrl` is missing, is not `https`, is not a valid URL, or is longer than 2048 characters
- `expiresAt` is not later than `startsAt`
- the current time is before `startsAt` or at/after `expiresAt`
- a field has the wrong type (for example text in `startsAt`)

If only `linkUrl` is bad (not `https`), the story is still shown and the link is left out.

At most **10 stories per merchant** are shown (the first ten by `order`, then by start time).

## Images

- Portrait 9:16, for example 1080 x 1920 pixels. Other shapes are cropped to fit.
- WebP or JPEG, ideally **under 300 to 400 KB**. Big images cost your users mobile data and cost you download bandwidth.
- The URL must be `https` and publicly readable without login.
- Host them anywhere (a CDN, your own site, or Firebase Storage). Firebase Storage on a new project may need a paid plan, so check that in the console before relying on it.
- Only use images you have the right to show, and that the merchant has approved. You are responsible for what appears in the app.

## Timestamps

Both times are epoch **milliseconds** (not seconds). On macOS or Linux:

```
echo $(( $(date +%s) * 1000 ))                       # now
echo $(( ($(date +%s) + 7 * 24 * 3600) * 1000 ))     # in 7 days
```

## Add a story

1. Firebase console, then Realtime Database, then the Data tab.
2. Open `MKD` and find the merchant. Note its key.
3. Go to (or create) `stories` then `MKD` then `{merchantKey}`.
4. Add a child with a new key, and add the fields above (`imageUrl`, `startsAt`, `expiresAt`, optionally `order` and `linkUrl`). Numbers must be added as numbers, not text.
5. Repeat for more stories of the same merchant.

Several stories at once: use the three-dot menu on a node, then Import JSON. See `stories-sample-data.json` (below). Importing replaces whatever is at the chosen node.

## Change or remove a story

- **End it now:** set `expiresAt` to a past time, or delete the story node.
- **Edit it:** change the fields in place.
- **Remove a whole merchant:** delete `stories/MKD/{merchantKey}`.

Changes do not appear instantly on phones: the app keeps stories for **5 minutes** and re-checks when it comes back to the foreground. Expect up to about 5 minutes. A story that has already expired disappears on its own at its expiry time, even from the cache.

## Database rules

`firebase/database.rules.json` is a template:

```json
{
  "rules": {
    ".read": false,
    ".write": false,
    "MKD":     { ".read": true },
    "stories": { "MKD": { ".read": true } }
  }
}
```

It means: everyone can read the catalogue and the stories, and nobody can write anything through the app or the open internet. Edits made in the Firebase console are not affected by rules, so you can still add stories there.

This repository does not deploy the rules. Apply them yourself:

1. **Before changing anything, open the Rules tab and save a copy of the current rules.** I have not seen them. If other parts of the project (or other apps using the same database) read other nodes, those would stop working with this template.
2. Check that the app reads only `MKD` and `stories/MKD` (today it does).
3. Paste the template and publish.
4. Use the Rules Playground to check: a read of `/stories/MKD/anything` is allowed, a write to `/stories/MKD/anything` is denied, a write to `/MKD/anything` is denied.
5. Open the app and confirm the Merchants list and the Dashboard still load.

The app has no login, so closing writes on every node matters more than anything else in this guide. Anyone who has the app can read the same data the app reads.

## Test with sample data

`stories-sample-data.json` has two merchants:

- Replace `REPLACE_WITH_MERCHANT_KEY_1` and `REPLACE_WITH_MERCHANT_KEY_2` with real merchant keys from `MKD`. Use merchants you have scanned a card for.
- The first merchant has 2 stories that should appear (one with a "See offer" link) and 3 that must stay hidden (expired, not started yet, and an `http` image).
- Import it at `stories/MKD`. Warning: this replaces everything under `stories/MKD`.
- The sample images come from `picsum.photos` (a free placeholder service), for testing only. Never use them for real merchants.
- The active stories expire in the year 2100, so they stay visible while you test. Use real dates for real stories.

What to check in the app:

- [ ] A merchant you scanned shows a circle above the card list, with an unseen ring.
- [ ] A merchant you did not scan shows nothing.
- [ ] Only the two active stories of the first merchant count. The expired, not started and `http` ones never appear.
- [ ] Cards added with the "add it yourself" flow never show stories.
- [ ] With no stories at all, the Dashboard looks exactly as before.

## A story does not show up

Check in this order:

1. Is the merchant's card in the app, and was it added from the catalogue (not the "add it yourself" flow)?
2. Does `stories/MKD/{merchantKey}` use exactly the same key as the merchant under `MKD`?
3. Is `imageUrl` an `https` link that opens in a browser, and is `expiresAt` later than `startsAt` and later than now (in milliseconds)?
4. Are the numbers stored as numbers?
5. Do the rules allow reading `stories`? A denied read looks the same as no stories.
6. Wait up to 5 minutes, or fully close and reopen the app.
7. Look at Logcat for Firebase errors (`PERMISSION_DENIED` means the rules).

## Before going live

- Decide who reviews what merchants upload. You are responsible for the content.
- Check Google Play's advertising and content policies, and keep the privacy policy and data-safety form up to date (the app already uses location).
- The app does not record who watched which story. If you later offer merchants numbers, keep them anonymous and aggregated, and update the privacy policy first.
