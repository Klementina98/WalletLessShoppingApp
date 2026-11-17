# WalletLess

An Android app that keeps your loyalty and shopping cards on your phone, so you don't have to carry them in a wallet. Scan a card once, and show its barcode at the checkout later. Cards are sorted by how close the nearest store is.

- Package: `com.walletless.walletlessApp`
- Version: 1.6 (code 13)
- Android: minSdk 24, compileSdk / targetSdk 36
- Languages: English and Macedonian

## Features

- **Dashboard:** your saved cards, nearest store first (uses the device location).
- **Merchants:** a catalogue of known merchants loaded from Firebase, with search. Pick a merchant and scan your card to add it.
- **Scan a card:** camera scanning of QR codes and barcodes (QR, Code 128, Code 39, Code 93, Aztec, ITF, Data Matrix, PDF417, Codabar, EAN-13, EAN-8).
- **Unknown cards:** add a card that isn't in the catalogue by name.
- **Show a card:** the saved code is redrawn as a barcode or QR code for the checkout.
- **Settings:** language switch (English / Macedonian).

Cards are stored on the device only (Room). The merchant catalogue is read from Firebase Realtime Database.

## Tech stack

| Area | Library | Version |
|---|---|---|
| Build | Android Gradle Plugin / Gradle / Java | 8.5.2 / 8.7 / 17 |
| Language | Kotlin | 1.8.10 |
| UI | Jetpack Compose (compiler 1.4.3, UI 1.4.3), Navigation Compose | |
| DI | Hilt | 2.45 |
| Local storage | Room | 2.5.0 |
| Remote data | Firebase Realtime Database (BoM 31.2.2) | |
| Async | Kotlin coroutines and Flow | 1.6.4 |
| Camera | CameraX | 1.4.2 |
| Barcode scanning | ML Kit barcode scanning (Google Play services) | 18.3.0 |
| Barcode drawing | ZXing core | 3.4.1 |
| Location | Play Services Location | 18.0.0 |
| Images | Glide | 4.14.2 |

## Architecture

Single-module app (`app`) organised in layers:

```
app/src/main/java/com/walletless/walletlessApp/
├── domain/        Models (ScannedCard, LoyaltyCard, Location), repository and
│                  service interfaces (UserLocationSource, NetworkChecker), distance sorting
├── data/
│   ├── data_source/local/    Room entities, DAO, local data source, one-off data cleanup
│   ├── data_source/remote/   Firebase DTOs and data sources
│   ├── repository/           Repository implementations (mapping between layers)
│   └── network/              Connectivity check
├── presentation/  Compose screens, components and ViewModels (state exposed as StateFlow)
│   ├── scannedLoyaltyCard/   Dashboard, ScannedCardViewModel, LocationManager
│   ├── loyaltyCard/          Merchants list, LoyaltyCardViewModel
│   ├── camera/               Camera scan, ML Kit analyzer, barcode generator
│   └── settings/             Language settings
├── navigation/    NavHost, routes, bottom navigation
├── di/            Hilt modules (database, Firebase, location, repositories, app)
└── ui/theme/      Compose theme
```

How the main pieces fit together:

- **Dashboard:** `ScannedCardViewModel` combines the saved cards (Room, via the repository) with the user's location (`UserLocationSource`) and exposes one sorted state.
- **Location:** `LocationManager` is a Hilt singleton shared by the Activity and the ViewModel. The Activity asks for the permission, the manager only fetches updates.
- **Adding a merchant card:** the camera screen returns the scanned code, and the ViewModel looks the merchant up once in Firebase (`getLoyaltyCardById`) and saves it locally together with its store locations.
- **Local data:** a card and its locations are two Room tables linked by `cardId`. Saving and deleting go through DAO `@Transaction` methods, and `ScannedCardLocationsCleanup` repairs rows left by older versions when the database opens.

## Getting started

Requirements: Android Studio with JDK 17, an emulator or device (a Google Play image or device is needed for ML Kit barcode scanning).

1. Clone the repository and open it in Android Studio.
2. Let Gradle sync. `app/google-services.json` is part of the repository.
3. Run the `app` configuration. If the Run button is disabled, check Gradle sync and that a device is selected.

The merchant catalogue is read from the `MKD` node of the Firebase Realtime Database, so the app currently covers one country's catalogue.

## Build and test

```
./gradlew :app:assembleDebug            # build a debug APK
./gradlew :app:testDebugUnitTest        # unit tests (JVM, no device needed)
ANDROID_SERIAL=<device> ./gradlew :app:connectedDebugAndroidTest   # instrumented tests
./gradlew :app:lintRelease              # lint with the release rules (must report no errors)
./gradlew :app:bundleRelease            # unsigned release bundle: app/build/outputs/bundle/release/app-release.aab
```

- Unit tests cover the ViewModels, repositories and the distance sorting.
- Instrumented tests run the Room DAO against an in-memory database and need an emulator or device. Set `ANDROID_SERIAL` when more than one device is connected.

## Release

### Version and SDK
- `versionCode` and `versionName` are in `app/build.gradle`. `versionCode` must be higher than every build ever uploaded to Google Play, so check the Play Console before bumping it.
- Google Play requires new apps and updates to target a recent Android version (Android 16, API 36, since 31 August 2026), so `targetSdk` and `compileSdk` are 36. Android Gradle Plugin 8.5.2 warns that it was only tested up to API 34. The build works, and upgrading AGP, Gradle, Kotlin and Compose together is planned as its own change.
- Merchant stories are developed on `feature/implementing-merchants-stories` and are not part of this release.

### Backup
Only the Room database (`wallet_less_db`: saved cards and their store locations) and the language preference are backed up to the user's Google Drive backup and moved to a new phone. The rules are in `app/src/main/res/xml/data_extraction_rules.xml` (Android 12 and newer) and `backup_rules.xml` (Android 11 and older). Keep the two files in sync, and update them if the database name or the preference name changes. Room uses a destructive migration, so a schema change needs a real migration before release.

### Lint
`lintRelease` must report no errors. `NotificationPermission` is switched off in `app/build.gradle` on purpose: it is raised by Glide's `NotificationTarget` class and the app never posts notifications.

### Before uploading a release
- [ ] `./gradlew :app:testDebugUnitTest :app:lintRelease :app:bundleRelease` succeed
- [ ] `connectedDebugAndroidTest` passes on a device or emulator
- [ ] Release build checked on a real device: scan a card, add an unknown card, location sorting, offline, language switch, delete a card
- [ ] Screens checked on Android 15 or newer for content behind the status and navigation bars (targetSdk 36 draws edge to edge), the back gesture, and a tablet or foldable
- [ ] Backup checked: add a card, `adb shell bmgr backupnow com.walletless.walletlessApp`, uninstall, reinstall, `adb shell bmgr restore com.walletless.walletlessApp`, the card is back
- [ ] Bundle signed with the upload key (below), then uploaded to an internal or closed test track first
- [ ] Play Console: privacy policy URL, Data safety form (precise location, camera, backup), permission declarations, content rating, store listing and release notes
- [ ] After the release: merge the release branch into `develop` and `main`, and tag it (for example `v1.6`)

### Signing
- There is no signing configuration in Gradle. Release builds are signed through Android Studio (Build > Generate Signed Bundle / APK).
- **Never commit keystores, certificates or passwords.** `.gitignore` excludes `*.jks`, `*.keystore`, `*.pem` and the `keystore private cert*` folder. Keep the keystore outside the repository (for example in an encrypted backup) and the password in a password manager.

## Contributing

- `main` holds stable, release-ready code. `develop` is the integration branch.
- Create feature and fix branches from `develop` and open pull requests into `develop`. Typical prefixes: `bugfix/`, `chore/`, `test/`, `docs/`, `security/`.
- Add or update tests together with functional changes.
- Add the trailer `Co-Authored-By: Claude <noreply@anthropic.com>` to commits that were written with Claude's help.
- Don't log secrets or personal data such as the user's coordinates.