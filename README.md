# WalletLess

An Android app that keeps your loyalty and shopping cards on your phone, so you don't have to carry them in a wallet. Scan a card once, and show its barcode at the checkout later. Cards are sorted by how close the nearest store is.

- Package: `com.walletless.walletlessApp`
- Version: 1.5 (code 12)
- Android: minSdk 24, compileSdk / targetSdk 34
- Languages: English and Macedonian

## Features

- **Dashboard:** your saved cards, nearest store first (uses the device location).
- **Merchants:** a catalogue of known merchants loaded from Firebase, with search. Pick a merchant and scan your card to add it.
- **Scan a card:** camera scanning of QR codes and barcodes (QR, Code 128, Code 39, Code 93, Aztec, ITF, Data Matrix, PDF417, Codabar, EAN-13, EAN-8).
- **Unknown cards:** add a card that isn't in the catalogue by name.
- **Show a card:** the saved code is redrawn as a barcode or QR code for the checkout.
- **Merchant stories (in progress):** merchants can advertise with Instagram-style stories shown in a line above the cards on the Dashboard, for merchants whose card you have scanned. Stories are published with the WalletLessMerchant app. See [docs/stories-firebase-guide.md](docs/stories-firebase-guide.md) and [docs/merchant-stories-design.md](docs/merchant-stories-design.md).
- **Settings:** language switch (English / Macedonian).

Cards are stored on the device only (Room). The merchant catalogue and the stories are read from Firebase Realtime Database; which stories you have seen is remembered on the device only. The database rules the app needs are in `firebase/database.rules.json` (an excerpt to merge into your rules by hand in the Firebase console).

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
```

- Unit tests cover the ViewModels, repositories and the distance sorting.
- Instrumented tests run the Room DAO against an in-memory database and need an emulator or device. Set `ANDROID_SERIAL` when more than one device is connected.

## Release signing

- There is no signing configuration in Gradle. Release builds are signed through Android Studio (Build > Generate Signed Bundle / APK).
- **Never commit keystores, certificates or passwords.** `.gitignore` excludes `*.jks`, `*.keystore`, `*.pem` and the `keystore private cert*` folder. Keep the keystore outside the repository (for example in an encrypted backup) and the password in a password manager.

## Contributing

- `main` holds stable, release-ready code. `develop` is the integration branch.
- Create feature and fix branches from `develop` and open pull requests into `develop`. Typical prefixes: `bugfix/`, `chore/`, `test/`, `docs/`, `security/`.
- Add or update tests together with functional changes.
- Add the trailer `Co-Authored-By: Claude <noreply@anthropic.com>` to commits that were written with Claude's help.
- Don't log secrets or personal data such as the user's coordinates.