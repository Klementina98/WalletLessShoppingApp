# Merchant stories: Firebase guide

How stories reach the app, how to link a merchant, and which database rules the app needs. For the design behind it see [merchant-stories-design.md](merchant-stories-design.md).

Merchants publish stories with the **WalletLessMerchant** app (`com.walletless.WalletLessMerchant`). This app only reads them.

## Where stories live

Realtime Database:

```
MKD/{catalogueId}                                   merchant catalogue (existing)
    merchantId: "{merchantUid}"                     link to the merchant account (you set this)
storyCollections/{merchantUid}/stories/{storyId}    one record per story, written by the merchant app
```

The app finds a merchant's stories in two reads:

1. `MKD/{catalogueId}/merchantId` gives the merchant's user id (`merchantUid`).
2. `storyCollections/{merchantUid}/stories` gives the stories.

`{catalogueId}` is the key of the merchant under `MKD`, which is also the id of the card the user scanned. The key and the entry's `id` field must be the same value.

## Link a merchant to its stories

A merchant with an empty `merchantId` has no stories in the app. For each merchant that publishes stories:

1. Realtime Database, then `storyCollections`. Open the merchant's node and copy its key (the merchant user id). It is also the `merchantId` field inside the node.
2. Open `MKD/{catalogueId}` for the same merchant.
3. Set its `merchantId` field to the copied value, as text. Be careful to link the right pairs: a wrong link shows one merchant's stories under another merchant's logo.

## Story fields the app uses

| Field | Type | Meaning |
|---|---|---|
| `imageUrl` | string | `https` link to the story image |
| `scheduleDate` | number | epoch **seconds** (decimals allowed), shown from this time |
| `expirationDate` | number | epoch **seconds**, hidden from this time; must be later than `scheduleDate` |
| `promotionUrl` | string | optional `https` link opened by the "See the offer" button; empty means no button |

Other fields (`id`, `isFeatured`, `pathComponent`, `merchantId`, `profileImage`, `profileName`) are ignored. The story id is the key of the story node.

A story is silently dropped by the app when:
- `imageUrl` is missing, is not `https`, is not a valid URL, or is longer than 2048 characters
- a date is missing, negative or not a number, or `expirationDate` is not later than `scheduleDate`
- the current time is before `scheduleDate` or at/after `expirationDate`
- a field has the wrong type

If only `promotionUrl` is bad (not `https`), the story is still shown and the link is left out.

At most **10 stories per merchant** are shown, the first ten by start time.

## Images

- Portrait 9:16, for example 1080 x 1920 pixels. Other shapes are shown whole, with black bars.
- WebP or JPEG, ideally **under 300 to 400 KB**. Big images cost your users mobile data.
- The URL must be `https` and readable without login. Firebase Storage download links from the merchant app qualify.
- Only use images you have the right to show, and that the merchant has approved.

## Timestamps

Epoch **seconds** (not milliseconds). On macOS or Linux:

```
date +%s                                   # now
echo $(( $(date +%s) + 7 * 24 * 3600 ))    # in 7 days
```

## Change or remove a story

Merchants do this in their app. In the console, set `expirationDate` to a past time or delete the story node.

Changes do not appear instantly on phones: the app keeps stories for **5 minutes** and re-checks when it comes back to the foreground. A story that has expired disappears on its own at its expiry time, even from the cache.

## Database rules

The app only needs to **read** two things:

- `MKD` (already readable)
- `storyCollections` (stories of every merchant, without login)

`firebase/database.rules.json` is an excerpt with those reads and a per-owner write rule for the merchant app:

```json
{
  "rules": {
    "MKD": { ".read": true, ".write": false },
    "storyCollections": {
      ".read": true,
      "$merchantUid": {
        ".write": "auth != null && auth.uid === $merchantUid"
      }
    }
  }
}
```

It is **not a complete rule set**. This repository does not deploy rules, and other nodes (`AllCards`, `users`, `merchants`, `Development`) and other apps depend on your current rules. Merge it into them, do not replace them:

1. Open the Rules tab and save a copy of the current rules first.
2. Make sure `storyCollections` allows read for everyone.
3. Replace an open `"storyCollections": { ".write": true }` with the per-owner write rule above, so one merchant (or anyone with the database URL) cannot overwrite another merchant's stories. First check that the merchant app signs in with Firebase Auth and that the user id equals the `storyCollections` key, otherwise it will stop saving stories.
4. Use the Rules Playground: a read of `/storyCollections/anything` is allowed without login, and a write is denied without login or with another user's id.
5. Open both apps and confirm the dashboard stories and publishing still work.

## Test with real data

1. Publish two stories for a merchant with the merchant app, or import `stories-sample-data.json` (three of its five stories must stay hidden) at `storyCollections/{testMerchantUid}/stories`. **Importing replaces everything at the node you choose**, so use a test merchant's `stories` node, never `storyCollections` itself or a real merchant's node. The sample images come from `picsum.photos`, for testing only.
2. Link the merchant (see above).
3. In the app, add that merchant's card from the catalogue.

What to check in the app:

- [ ] A merchant you scanned, with a linked `merchantId` and active stories, shows a circle with an unseen ring.
- [ ] A merchant whose `merchantId` is empty shows nothing.
- [ ] A merchant you did not scan shows nothing.
- [ ] Expired and not-yet-started stories never appear.
- [ ] A story with a `promotionUrl` shows "See the offer", one without does not.
- [ ] Cards added with the "add it yourself" flow never show stories.
- [ ] With no stories at all, the dashboard looks exactly as before.

## A story does not show up

Check in this order:

1. Is the merchant's card in the app, and was it added from the catalogue (not the "add it yourself" flow)?
2. Does `MKD/{catalogueId}/merchantId` equal the key of the merchant under `storyCollections`, exactly?
3. Is `imageUrl` an `https` link that opens in a browser, and is `expirationDate` later than `scheduleDate` and later than now, in seconds?
4. Are the dates stored as numbers?
5. Do the rules allow reading `MKD` and `storyCollections`? A denied read looks the same as no stories.
6. Wait up to 5 minutes, or fully close and reopen the app.
7. Look at Logcat for Firebase errors (`PERMISSION_DENIED` means the rules).

## Before going live

- Decide who reviews what merchants publish. You are responsible for the content.
- Check Google Play's advertising and content policies, and keep the privacy policy and data-safety form up to date (the app already uses location).
- The app does not record who watched which story. If you later offer merchants numbers, keep them anonymous and aggregated, and update the privacy policy first.
