# MortiseID Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Build MortiseID (`com.northfield.mortiseid`) from scratch as a bespoke, offline-first commercial Google Play Android app with deterministic furniture dating, interactive Compose Canvas joinery comparator, Room + DataStore persistence, Google Play Billing v8, Firebase AI Logic (`gemini-2.5-flash`), tenant-scoped Auth + named Firestore sync, 13-locale i18n parity, and Maestro E2E verification.

**Architecture:** Clean single-flavor Play-first Kotlin + Jetpack Compose + Material 3 architecture under `com.northfield.mortiseid` (`domain/` pure-Kotlin engines, `data/` Room + DataStore + Billing v8 + Firebase AI + Tenant Auth/Firestore, `ui/` theme + Canvas comparator + 4-stage Inspection Wizard / Species Deck / Flip Estimator / Pro Studio).

**Tech Stack:** Kotlin 2.2.21, AGP 8.10.1, Compose BOM 2024.12.01, Material 3, Room 2.6.1 (`@Upsert`, `exportSchema = true`), DataStore 1.1.1, Play Billing 8.0.0, Firebase BoM 34.0.0 (`firebase-ai`, `firebase-auth`, `firebase-firestore`), Google Credential Manager, Detekt 1.23.8, Spotless 6.25.0, Robolectric 4.14.1 (`sdk=35`), Maestro.

**Spec:** `D:\App Factory\apps\mortise-id\docs\APP_SPEC.md` and `D:\App Factory\apps\mortise-id\docs\DESIGN_IDENTITY.md`

## Global Constraints
- `compileSdk = 36`, `targetSdk = 36`, `minSdk = 26`, `applicationId = "com.northfield.mortiseid"`, `versionCode = 10000`, `versionName = "1.0.0"`.
- Zero local `./gradlew`, Kotlin compilation, or emulator execution on Windows; all build/lint/test/E2E runs execute on GitHub Actions.
- `BuildConfig` constants: `FIREBASE_PROJECT_ID = "fleet-04-maani"`, `FIREBASE_TENANT_ID = "mortise-id-hiheb"`, `FIRESTORE_DATABASE_ID = "mortise-id"`.
- Conditional `com.google.gms.google-services` only when `app/google-services.json` exists; dynamic `default_web_client_id` lookup.
- 13-locale parity passing `python "D:\App Factory\scripts\validate_i18n.py" mortise-id --fix-percent` with 0 errors.

## Review Focus
- Unprovisioned CI / offline device without `google-services.json` or Play Store billing: AI inspector, Auth sync, and Billing must degrade cleanly to deterministic preview/local mode with zero crashes.
- `ModalBottomSheet` & `AlertDialog` windows in Maestro E2E: each dialog/sheet content root must explicitly set `Modifier.semantics { testTagsAsResourceId = true }`.
- `150%` fontScale and rotation/process-death: wizard choices, caliper values, and calculator inputs survive configuration change via `rememberSaveable` / `SavedStateHandle`.
- CSV formula injection & oversized JSON imports: `CsvSanitizer` neutralizes `=`, `+`, `-`, `@`, `\t`, `\r` prefixes and rejects imports exceeding size/count limits.
- Room KSP + R8 full mode: `kspReleaseKotlin` ordered after `kspDebugKotlin`, `@Upsert` on cascade-parent tables, and keep rules for `@Serializable`, Room `<init>`, Play Billing v8, Firebase AI, and `keep.xml`.

---

### Task 1: Bespoke Gradle Build & Static Analysis Configuration
- [ ] Create `settings.gradle.kts`, `build.gradle.kts`, `gradle.properties`, `gradle/libs.versions.toml`, `config/detekt/detekt.yml`, `app/build.gradle.kts`, `app/proguard-rules.pro`, `app/src/test/resources/robolectric.properties`, and `app/src/main/res/raw/keep.xml`.
- [ ] Ensure `git update-index --chmod=+x gradlew`.

### Task 2: Pure-Kotlin Domain Engine & Unit Tests
- [ ] Create `domain/model/JoineryModels.kt`, `domain/engine/FurnitureDatingEngine.kt`, `domain/engine/RestorationEstimator.kt`, `domain/engine/WoodTaxonomyCatalog.kt`, `domain/export/CsvSanitizer.kt`, and `domain/pdf/HangTagGenerator.kt`.
- [ ] Create comprehensive JVM unit tests in `app/src/test/java/com/northfield/mortiseid/domain/` covering dating accuracy across 1750–1980 (hand-cut, Knapp, machine dovetail), restoration cost & ROI formulas, CSV formula escaping, and import bounds.

### Task 3: Persistence, Billing v8, Firebase AI & Tenant Cloud Sync
- [ ] Create Room entities/DAOs/DB (`data/local/MortiseDatabase.kt`, `@Upsert`, schema dir), `data/preferences/UserPreferencesRepository.kt` (`withContext(Dispatchers.IO)`), `data/billing/BillingRepository.kt` (`billing-ktx:8.0.0` + `ON_RESUME` refresh + Pro Preview toggle), `data/ai/JoineryAiRepository.kt` (`gemini-2.5-flash` + offline preview fallback), and `data/sync/CloudSyncRepository.kt` (tenant `mortise-id-hiheb` + named Firestore `mortise-id`).
- [ ] Write unit tests for Billing state machine, AI fallback, and Room persistence.

### Task 4: Theme, Bespoke Canvas Comparator, Navigation & All 4 Screens + Shortcuts
- [ ] Create `ui/theme/Color.kt`, `Type.kt`, `Theme.kt` (Organic Calm + Libre Baskerville + Inter + `tnum`).
- [ ] Create `ui/components/JoineryComparatorCanvas.kt` (interactive caliper overlay + cross-sections + flip-card era timeline).
- [ ] Create `ui/screens/InspectWizardScreen.kt`, `SpeciesDeckScreen.kt`, `EstimateLedgerScreen.kt`, `StudioScreen.kt`, `PaywallSheet.kt`, `MortiseApp.kt`, `MainActivity.kt`, `AndroidManifest.xml`, `res/xml/shortcuts.xml`, and `res/xml/file_paths.xml`.
- [ ] Add Robolectric Compose UI tests in `app/src/test/java/com/northfield/mortiseid/MortiseUiTest.kt`.

### Task 5: 13-Locale i18n, Fastlane Metadata & Multilingual Docs
- [ ] Extract all Compose strings into `res/values/strings.xml`, configure `res/xml/locales_config.xml`, delegate native translations (`Model="flash_lite"`) for 12 `values-<qual>/strings.xml`, 13 Fastlane metadata folders, `LICENSE`, `README.md`, `PRIVACY_POLICY.md`, and 24 `docs/i18n/*` files.
- [ ] Run `python "D:\App Factory\scripts\validate_i18n.py" mortise-id --fix-percent` until `[PASS]`.

### Task 6: PR #1 (`feat/bespoke-app`) -> Cloud CI + Merge
- [ ] Push `feat/bespoke-app`, open PR #1, monitor with `schedule(DurationSeconds=120)`, fix any CI/gate issue, merge PR #1 to `main`.

### Task 7: PR #2 (`feat/qa-release-e2e`) -> Adversarial QA, Maestro Flows, R8/16KB/KVM E2E & Signed Play AAB
- [ ] Branch `feat/qa-release-e2e`, run 1-pass adversarial QA (`invoke_subagent(..., Model="flash")`), author the 3 `.maestro/*.yaml` flows, push PR #2, monitor until Stage 1 + Stage 2 + Release Gate pass 100%, merge to `main`, and run `play-publish.yml` (`mode=build_only`) to verify signed AAB.
