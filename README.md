# Café POS

Offline-first Android Point-of-Sale application built with Kotlin, Jetpack Compose, Room, Hilt, and WorkManager, implementing Parts A–E (plus Part F pure-Kotlin domain modules) of [specs.md](specs.md) under Clean Architecture + Strict MVI.

## Demo Video & Debug APK

### Video Walkthrough

<video src="Video_Guide.mp4" controls width="100%">
  Your viewer does not support embedded video. Watch or download <a href="Video_Guide.mp4">Video_Guide.mp4</a> directly.
</video>

- **Direct video link:** [Stream / Watch Video_Guide.mp4](Video_Guide.mp4)

### Download APK

- **Android Debug APK:** [Download CafPos-debug.apk](CafPos-debug.apk) (`minSdk 24`, install directly on an Android device or emulator)

## Setup & Commands

- **Requirements:** Android Studio / JDK 17+ (Gradle 9.6.0 wrapper included), Android SDK `compileSdk 37`, `minSdk 24`.
- **Run all Section 8 acceptance tests (TC-01 through TC-18):**
  ```bash
  ./gradlew test
  ```
- **Print Appendix B & Q6 engine outputs:**
  ```bash
  ./gradlew :domain:pricing:test :data:repository:testDebugUnitTest --info
  ```
- **Build Debug APK:**
  ```bash
  ./gradlew assembleDebug
  ```
  Output APK: `app/build/outputs/apk/debug/app-debug.apk`

## Multi-Module Architecture

```text
app/                      # :app — Application shell, MainActivity, NavHost, Theme
core/
  model/                  # :core:model (Pure JVM) — Catalog, Order, Payment, Summary domain models
  database/               # :core:database — Room database, entities, DAOs, DatabaseModule
  network/                # :core:network (Pure JVM) — PosApiDtos, FakePosApiService, AppendixACatalogFactory
  common/                 # :core:common (Pure JVM) — MoneyFormat, Asia/Dhaka time constants
domain/
  validation/             # :domain:validation (Pure JVM) — validate() & ValidateSelectionUseCase (TC-01..TC-04)
  pricing/                # :domain:pricing (Pure JVM) — priceOrder() & PriceOrderUseCase (TC-05..TC-08)
  payment/                # :domain:payment (Pure JVM) — CardTerminalGateway interface
  orders/                 # :domain:orders (Pure JVM) — OrderRepository, CatalogRepository, ServerClockProvider, SyncScheduler
  sales/                  # :domain:sales (Pure JVM) — computeDailySalesSummary & ObserveDailySalesSummaryUseCase
data/
  repository/             # :data:repository — Repositories, Mappers, ServerClockProviderImpl, CardTerminalGatewayImpl, unchanged LegacyCardTerminal.java (TC-09..TC-16, TC-18)
  sync/                   # :data:sync — OrderSyncWorker & WorkManagerSyncScheduler
feature/
  catalog/                # :feature:catalog — CategoryFilterBar, ProductCatalogCard, ItemCustomizerDialog
  order/                  # :feature:order — PosScreen/ViewModel, OrdersScreen/ViewModel (TC-17)
  payment/                # :feature:payment — PaymentDialog, ReceiptDoneDialog, PriceBreakdownSection
  sales/                  # :feature:sales — SummaryScreen/ViewModel
```

## Key Documents

- [DECISIONS.md](DECISIONS.md) — Design decisions (`D1–D6`) and hand-worked checkpoints (`C1–C4`).
- [ANSWERS.md](ANSWERS.md) — Engine-computed answers (`Q1–Q6`) for Appendix B and TC-06/TC-12.

## Trade-offs

- **Pure JVM domain & core modules:** `:core:model`, `:core:common`, `:core:network`, and all `:domain:*` modules compile with `org.jetbrains.kotlin.jvm` and zero Android dependencies, enforcing strict architectural boundaries and fast plain-JVM unit tests.
- **In-memory DAO fake for JVM tests:** `OrderRepositoryImpl` and `PosViewModel` unit tests run against an in-memory `CafPosDao` implementation so TC-09..TC-18 execute quickly via `./gradlew test` while exercising the real repository, real `FakePosApiService`, and real `LegacyCardTerminal`.
- **Reboot clock drift:** Using `SystemClock.elapsedRealtime()` prevents wall-clock tampering while offline and across app restarts in the same boot session; after a full device reboot while completely offline, the app falls back until the next server response refreshes the anchor.
