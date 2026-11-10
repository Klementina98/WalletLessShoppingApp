# Merchant stories: design

Status: in progress. Steps 1 to 4 (data layer, dashboard row, viewer, Firebase guide) are merged into the parent branch. Step 5 (read the stories published by the merchant app from `storyCollections`) is in review and needs a device test. See the rollout section.
Parent branch: `feature/implementing-merchants-stories`

## Goal

Let merchants advertise inside WalletLess with Instagram-style stories (their weekly or daily flyer, discounted or new products). The feature should show merchants a real advertising point inside the app, which is the basis for charging them later.

## Decisions

- Merchants publish stories with the WalletLessMerchant app. The app never uploads anything.
- A user sees stories only for merchants whose card they have scanned from the catalogue. Cards added with the unknown-card flow have no merchant, so they have no stories.
- No statistics (views, clicks) and no payment plan for now. First goal: show merchants a feature worth paying for.

## Data model (Realtime Database)

Merchants publish stories with the WalletLessMerchant app, which writes to `storyCollections`. This app only reads. The merchant catalogue under `MKD` gets one extra field, `merchantId`, that links a catalogue entry to the merchant's account:

```
MKD/{catalogueId}:
    merchantId:      "{merchantUid}"     link to the merchant account, set in the console

storyCollections/{merchantUid}/stories/{storyId}:
    imageUrl:        "https://..."       required, 9:16 image
    scheduleDate:    1696946200.494145   epoch SECONDS (decimals), story is shown from this time
    expirationDate:  1697032600.494151   epoch SECONDS, story is hidden from this time
    promotionUrl:    "https://..."       optional, opened when the user taps "see the offer"
```

The app reads `MKD/{catalogueId}/merchantId` first and then `storyCollections/{merchantUid}/stories`. `catalogueId` is also the `cardId` of the user's saved card, and stays the merchant id everywhere inside the app, so no local (Room) schema change is needed. The merchant app has no story order, so stories are ordered by start time.

## Security rules

- The app reads `MKD` and `storyCollections` without login, so both need `.read: true`.
- `storyCollections` is written by the merchant app. Writes should be limited to the owner (`auth.uid === $merchantUid`). An open `.write: true` lets anyone overwrite any merchant's stories. See the guide before changing rules, because other apps and nodes depend on them.
- The merchant user id comes from the database, so it is checked to be a plain key before it is used to build a path.

## App design

Follows the existing layers and patterns.

**Domain**
- `Story(id, merchantId, imageUrl, startsAt, expiresAt, order, linkUrl?)`
- `MerchantStories(merchant, stories)`
- `StoryRepository.getStoriesFor(merchantIds)`

**Data**
- `StoryDTO` mirrors a `storyCollections` record (dates in seconds) with default values and a no-argument constructor (needed by Firebase). `toDomainModel` converts seconds to milliseconds and validates the record. Needs ProGuard keep rules once R8 is enabled.
- `StoryRemoteDataSource`: a one-shot `suspend` read per merchant (the merchant uid lookup and the stories read), filtered to stories that have started and not expired. Do not use a flow that never completes (see PR #4). Realtime Database has no "id in (...)" query, and a user has only a handful of merchants, so two small reads per merchant are acceptable (cached for 5 minutes). Limit how many run at once.

**Presentation**
- `StoriesViewModel` takes the ids of the user's catalogue cards, loads their stories and exposes one state. Merchants without active stories are left out.
- Dashboard: stories appear on the Dashboard screen, in one horizontal line directly above the scanned cards list (`ScannedCardSection`). Each item is a circle with the merchant logo and a ring for unseen stories. The line scrolls horizontally when there are more merchants than fit. Order: unseen first, then nearest (reusing the existing distance logic). The line is only shown when at least one merchant has an active story, so users without stories see the dashboard exactly as today.
- Viewer: full screen with progress bars, tap right or left to move, hold to pause, swipe down to close, auto-advance after a few seconds, optional "see the offer" link. Built with Compose, no new library.
- Seen state is stored on the device only. It is not tracked or sent anywhere.

**Images**
- Loaded and disk-cached with Glide (already a dependency). Keep them small (WebP, a few hundred KB, 9:16).
- The merchant app uploads images to Firebase Storage and stores the download URL in the story. Any `https` URL works.

**Offline and errors**
- If stories cannot be loaded, the row is simply hidden. A failure must never affect the rest of the dashboard.

## Rollout

Each step is its own branch, merged into the parent branch after it is tested on a device. The parent branch is merged into `develop` once the whole feature is stable.

1. `feature/stories-data-layer`: model, DTO, data source, repository, tests with fakes.
2. `feature/stories-dashboard-row`: ViewModel and the horizontal line of circles above the scanned cards list on the Dashboard.
3. `feature/stories-viewer`: full-screen viewer and local seen state.
4. `docs/stories-firebase-guide`: how stories reach the app, plus the rules.
5. `feature/stories-from-story-collections`: read the stories published by the merchant app (`storyCollections`) instead of a hand-made `stories/MKD` node.

Keep the parent branch in sync with `develop` (merge `develop` into it before each new step).

## Risks and open points

- **Moderation and policy:** the app owner is responsible for what appears. Check Google Play's ads and content policies, and make sure the privacy policy and data-safety form are in place before publishing.
- **Expiry** is checked against the device clock for now. A server-side cleanup of old stories can come later.
- **Cost:** image downloads grow with the number of users. Compress images and cache them.
- **Later, not now:** anonymous per-story totals for merchants, and a payment plan. Keep story ids stable so totals can be added later.
