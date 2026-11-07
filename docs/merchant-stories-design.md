# Merchant stories: design

Status: in progress. Step 1 (data layer) is merged into the parent branch, step 2 (dashboard row) is in review, step 3 (viewer) is implemented on `feature/stories-viewer` and needs a device test, and step 4 (Firebase guide, rules template, sample data) is in `docs/stories-firebase-guide.md`. See the rollout section.
Parent branch: `feature/implementing-merchants-stories`

## Goal

Let merchants advertise inside WalletLess with Instagram-style stories (their weekly or daily flyer, discounted or new products). The feature should show merchants a real advertising point inside the app, which is the basis for charging them later.

## Decisions

- Merchants will eventually upload stories themselves. For now, stories are added through the Firebase console. The app never uploads anything.
- A user sees stories only for merchants whose card they have scanned from the catalogue. Cards added with the unknown-card flow have no merchant, so they have no stories.
- No statistics (views, clicks) and no payment plan for now. First goal: show merchants a feature worth paying for.

## Data model (Realtime Database)

The existing merchant catalogue under `MKD` is unchanged. Stories live in a separate node:

```
stories/MKD/{merchantId}/{storyId}:
    imageUrl:  "https://..."      required, 9:16 image
    startsAt:  1730000000000      epoch millis, story is shown from this time
    expiresAt: 1730600000000      epoch millis, story is hidden after this time
    order:     0                  position inside the merchant's stories
    linkUrl:   "https://..."      optional, opened when the user taps "see the offer"
```

`merchantId` is the catalogue id of the merchant, which is also the `cardId` of the user's saved card.

## Security rules

- `stories`: read allowed, write denied for all clients. Only the console or an admin tool writes.
- The app has no login, so writes must be closed on every node, not only on `stories`. Review the current rules in the Firebase console before the first release of this feature.

## App design

Follows the existing layers and patterns.

**Domain**
- `Story(id, merchantId, imageUrl, startsAt, expiresAt, order, linkUrl?)`
- `MerchantStories(merchant, stories)`
- `StoryRepository.getStoriesFor(merchantIds)`

**Data**
- `StoryDTO` with default values and a no-argument constructor (needed by Firebase). Needs ProGuard keep rules once R8 is enabled.
- `StoryRemoteDataSource`: a one-shot `suspend` read per merchant, filtered to stories that have started and not expired. Do not use a flow that never completes (see PR #4). Realtime Database has no "id in (...)" query, and a user has only a handful of merchants, so one read per merchant is acceptable. Limit how many run at once.

**Presentation**
- `StoriesViewModel` takes the ids of the user's catalogue cards, loads their stories and exposes one state. Merchants without active stories are left out.
- Dashboard: stories appear on the Dashboard screen, in one horizontal line directly above the scanned cards list (`ScannedCardSection`). Each item is a circle with the merchant logo and a ring for unseen stories. The line scrolls horizontally when there are more merchants than fit. Order: unseen first, then nearest (reusing the existing distance logic). The line is only shown when at least one merchant has an active story, so users without stories see the dashboard exactly as today.
- Viewer: full screen with progress bars, tap right or left to move, hold to pause, swipe down to close, auto-advance after a few seconds, optional "see the offer" link. Built with Compose, no new library.
- Seen state is stored on the device only. It is not tracked or sent anywhere.

**Images**
- Loaded and disk-cached with Glide (already a dependency). Keep them small (WebP, a few hundred KB, 9:16).
- First version: host the images anywhere and paste the URL into the console. Firebase Storage can come later; check its plan requirements first.

**Offline and errors**
- If stories cannot be loaded, the row is simply hidden. A failure must never affect the rest of the dashboard.

## Rollout

Each step is its own branch, merged into the parent branch after it is tested on a device. The parent branch is merged into `develop` once the whole feature is stable.

1. `feature/stories-data-layer`: model, DTO, data source, repository, tests with fakes.
2. `feature/stories-dashboard-row`: ViewModel and the horizontal line of circles above the scanned cards list on the Dashboard.
3. `feature/stories-viewer`: full-screen viewer and local seen state.
4. `docs/stories-firebase-guide`: how to add a story in the console, plus the rules.

Keep the parent branch in sync with `develop` (merge `develop` into it before each new step).

## Risks and open points

- **Moderation and policy:** the app owner is responsible for what appears. Check Google Play's ads and content policies, and make sure the privacy policy and data-safety form are in place before publishing.
- **Expiry** is checked against the device clock for now. A server-side cleanup of old stories can come later.
- **Cost:** image downloads grow with the number of users. Compress images and cache them.
- **Later, not now:** merchant self-service upload (a web portal with login), anonymous per-story totals for merchants, and a payment plan. Keep story ids stable so totals can be added later.
