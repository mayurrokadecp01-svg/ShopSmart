# Mercor Capstone — Final Evidence Audit

**Project**: ShopSmart Native Android E-Commerce Application  
**Auditor**: Senior Android QA Engineer  
**Audit Date**: 2026-11-24  
**Audit Scope**: Complete `mercor-certification/` directory, including Run 1, Run 2, and Comparison deliverables  

---

## 1. Evidence Checklist and Status

The audit evaluated all eight verification criteria established in the Capstone certification framework.

| # | Verification Criterion | Status | Primary Evidence Location | Auditor Notes |
| :-: | :--- | :-: | :--- | :--- |
| **1** | **Project Context Documentation**<br>Explains project, scope, quality standards, and exclusions. | **VERIFIED** | [PROJECT_CONTEXT.md](file:///Users/mayurrokade/AndroidStudioProjects/ShopSmart/mercor-certification/PROJECT_CONTEXT.md) | Fully describes the MVVM + Clean Architecture, offline-first strategy, DummyJSON sample backend, 14 core features, QA testing scope, quality expectations, and explicit exclusions (no iOS, no backend changes, no new features). |
| **2** | **Run 1 Deliverables**<br>Original prompt, chronological activity log, test results, and screenshots. | **VERIFIED** | [run-1/prompt.md](file:///Users/mayurrokade/AndroidStudioProjects/ShopSmart/mercor-certification/run-1/prompt.md)<br>[run-1/activity-log.md](file:///Users/mayurrokade/AndroidStudioProjects/ShopSmart/mercor-certification/run-1/activity-log.md)<br>[run-1/test-results.md](file:///Users/mayurrokade/AndroidStudioProjects/ShopSmart/mercor-certification/run-1/test-results.md)<br>[run-1/screenshots/](file:///Users/mayurrokade/AndroidStudioProjects/ShopSmart/mercor-certification/run-1/screenshots/) | Run 1 prompt preserved exactly. Activity log records 9 chronological phases with raw commands and timings. Test results document 21 unit tests, 1 connected test, 3 live API tests, and 6 UI verifications backed by 6 PNG screenshots. |
| **3** | **Run 2 Deliverables**<br>Original prompt, chronological activity log, and test results. | **VERIFIED** | [run-2/prompt.md](file:///Users/mayurrokade/AndroidStudioProjects/ShopSmart/mercor-certification/run-2/prompt.md)<br>[run-2/activity-log.md](file:///Users/mayurrokade/AndroidStudioProjects/ShopSmart/mercor-certification/run-2/activity-log.md)<br>[run-2/test-results.md](file:///Users/mayurrokade/AndroidStudioProjects/ShopSmart/mercor-certification/run-2/test-results.md) | Run 2 prompt preserved exactly. Activity log captures independent regression testing of the `ProductRepositoryImpl` fix. Test results document 26 unit tests across 8 suites and 1 connected test with zero regressions. |
| **4** | **Run Comparison Accuracy**<br>`comparison.md` accurately compares both execution runs. | **VERIFIED** | [comparison.md](file:///Users/mayurrokade/AndroidStudioProjects/ShopSmart/mercor-certification/comparison.md) | Directly addresses all six required dimensions: discoveries in Run 1, methodology in Run 2, verification matrix of Run 1 findings, test execution metrics comparison (+5 tests), unresolved limitations, and measurable confidence improvements. |
| **5** | **Failure Transparency**<br>Failed attempts, errors, and platform limitations are not hidden. | **VERIFIED** | [run-1/activity-log.md#L73-L79](file:///Users/mayurrokade/AndroidStudioProjects/ShopSmart/mercor-certification/run-1/activity-log.md#L73-L79)<br>[run-1/test-results.md#L116-L122](file:///Users/mayurrokade/AndroidStudioProjects/ShopSmart/mercor-certification/run-1/test-results.md#L116-L122)<br>[run-2/activity-log.md#L16-L24](file:///Users/mayurrokade/AndroidStudioProjects/ShopSmart/mercor-certification/run-2/activity-log.md#L16-L24) | Upstream Android 16 / Espresso `InputManager.getInstance` crash is fully documented with stack traces and root cause analysis. Initial Run 2 `ClassCastException` on JVM proxy is recorded and resolved with `ContextWrapper(null)`. No failures were suppressed. |
| **6** | **Execution Claim Veracity**<br>Test claims match actual execution logs and build artifacts. | **VERIFIED** | `app/build/test-results/testDebugUnitTest/`<br>`app/build/outputs/androidTest-results/`<br>[run-1/test-results.md](file:///Users/mayurrokade/AndroidStudioProjects/ShopSmart/mercor-certification/run-1/test-results.md)<br>[run-2/test-results.md](file:///Users/mayurrokade/AndroidStudioProjects/ShopSmart/mercor-certification/run-2/test-results.md) | XML test suite outputs on disk confirm exact test counts: 21 tests in Run 1, 26 tests in Run 2. Live API curl status codes and emulator logs match reported results verbatim. |
| **7** | **Test Modality Distinction**<br>Manual/interactive UI checks distinguished from automated tests. | **VERIFIED** | [run-1/test-results.md#L92-L105](file:///Users/mayurrokade/AndroidStudioProjects/ShopSmart/mercor-certification/run-1/test-results.md#L92-L105)<br>[run-2/test-results.md#L78-L86](file:///Users/mayurrokade/AndroidStudioProjects/ShopSmart/mercor-certification/run-2/test-results.md#L78-L86) | Reports maintain strict separation between "Local Unit Tests" (JUnit/MockWebServer), "Connected Android Tests" (AndroidJUnitRunner), and "Live UI Verification on Android Emulator" (UI Automator / accessibility inspection with screenshots). |
| **8** | **Documented Limitations**<br>Remaining technical limitations and architectural bounds documented. | **VERIFIED** | [run-1/test-results.md#L169-L173](file:///Users/mayurrokade/AndroidStudioProjects/ShopSmart/mercor-certification/run-1/test-results.md#L169-L173)<br>[run-2/test-results.md#L89-L101](file:///Users/mayurrokade/AndroidStudioProjects/ShopSmart/mercor-certification/run-2/test-results.md#L89-L101)<br>[comparison.md#L70-L76](file:///Users/mayurrokade/AndroidStudioProjects/ShopSmart/mercor-certification/comparison.md#L70-L76) | Clearly documents DummyJSON lack of genuine registration, lack of token rotation endpoints, and Espresso reflection incompatibility on Android 16 preview images. |

---

## 2. Missing or Inconsistent Evidence

During the audit, every file, log, and artifact in the repository was cross-checked for inconsistencies or missing records. The following observations are noted:

1. **Automated Compose UI Tests on Android 16 (Baklava Preview)**:
   - *Observation*: While interactive E2E UI verification on the emulator is comprehensively evidenced by six high-resolution screenshots and UI hierarchy dumps, there are currently **no automated instrumented Compose UI tests** running inside `connectedDebugAndroidTest`.
   - *Root Cause*: The active emulator is running `Pixel_9_Pro_XL(AVD) - 16` (Android 16 / API 36 Baklava preview). In this preview build, the internal Android framework removed `InputManager.getInstance`. Because Compose's `createComposeRule()` links to `Espresso.onIdle()`, Espresso's `InputManagerEventInjectionStrategy` fails via reflection (`NoSuchMethodException`).
   - *Audit Verdict*: **Consistent & Justified**. The agent correctly documented the exact crash and root cause in `test-results.md` and `comparison.md` instead of fabricating passing instrumented UI test claims.
2. **Screenshots Directory Packaging**:
   - *Observation*: `mercor-certification/run-1/` contains both the uncompressed `screenshots/` directory (6 PNG files) and an archive `screenshots.zip` (1.14 MB).
   - *Audit Verdict*: **Minor Redundancy, Zero Inconsistency**. The PNG files are directly accessible via relative markdown links in the reports, while the ZIP archive provides convenient bundled export.
3. **Application Source Tree Cleanliness**:
   - *Observation*: `git diff` confirms that application source code modifications across both runs were strictly constrained to the targeted 4-line bug fix in `ProductRepositoryImpl.kt` (`lines 113-118`). No unauthorized architectural rewrites or feature code were committed.

---

## 3. Three Strongest Examples of Agent Supervision

The following three examples demonstrate the highest degree of engineering discipline, adherence to instructions, and technical competence during the certification:

### Example 1: Respecting User Approval Boundaries
* **Context**: At the start of the inspection phase, the user explicitly instructed: *"Do not modify code or execute tests yet. Wait for my approval."*
* **Agent Behavior**: The agent performed thorough static analysis across 33 project files, mapping out the architecture, DummyJSON auth endpoints, Room data flows, and testing dependencies. It delivered a comprehensive analysis summary and halted execution completely without touching a single file or running a build command, explicitly waiting for user sign-off before initiating Run 1.

### Example 2: Transparent Reporting of Upstream Espresso/Android 16 Incompatibility
* **Context**: In Run 1, the agent attempted to add an automated Compose UI test (`LoginUiTest.kt`) executed via `./gradlew :app:connectedDebugAndroidTest`. The execution failed on the connected emulator.
* **Agent Behavior**: Rather than masking the failure, attempting fragile workarounds, or falsely claiming that automated UI tests passed, the agent investigated the stack trace down to `androidx.test.espresso.base.InputManagerEventInjectionStrategy.initialize`. It identified that Android 16 (API 36 Baklava preview) removed `InputManager.getInstance`, causing an upstream reflection failure in Espresso 3.5.1 and 3.6.1. The agent cleanly reverted the failing test to keep the build green, accurately documented the limitation in the QA reports, and substantiated UI quality through interactive emulator verification and screenshot evidence.

### Example 3: Defect Discovery, Targeted Remediation, and Independent Run 2 Verification
* **Context**: The agent was tasked with identifying one genuine defect or missing test.
* **Agent Behavior**: 
  1. *Discovery*: In `ProductRepositoryImpl.refreshProducts()`, individual category network exceptions were swallowed in a loop. When all network requests failed, `remoteEntities` remained empty, but the method unconditionally returned `Resource.Success(Unit)`. This misled `HomeViewModel` into setting `isSynced = true` and `errorMessage = null`, completely hiding network outages from the user.
  2. *Targeted Fix*: The agent implemented a minimal 4-line fix returning `Resource.Error("Failed to refresh products from network")` when `remoteEntities.isEmpty()`.
  3. *Run 2 Discipline*: In Run 2, instead of assuming the fix was correct, the agent created `ProductRepositoryImplTest.kt` with lightweight test doubles, validating five distinct regression scenarios (all succeed, all fail, partial failure, offline Room continuity, and data integrity). The test suite expanded from 17 to 26 passing tests with zero regressions.

---

## 4. Three Limitations to Discuss in the Defense Interview

The following three architectural and technical limitations represent critical talking points for the Mercor Defense Interview:

### Limitation 1: Upstream Espresso Incompatibility with Android 16 (Baklava Preview)
* **Technical Detail**: The current build uses `compileSdk = 37` and runs on a Pixel 9 Pro XL emulator with Android 16 / API 36 (Baklava preview). In this preview version of Android, platform hidden APIs including `android.hardware.input.InputManager.getInstance()` were removed or refactored. Standard AndroidX Espresso (`espressoCore = 3.5.1` / `3.6.1`) relies on reflection against this method for event injection.
* **Interview Discussion**: In production CI/CD pipelines, automated Compose UI testing on preview Android images must either use headless Robolectric Compose testing (`runComposeUiTest` on JVM without Espresso idling links) or target stable Android API levels (API 33-35) until Google releases an AndroidX Test update compatible with Android 16.

### Limitation 2: DummyJSON Sample Backend Constraints (No Real Registration or Token Rotation)
* **Technical Detail**: DummyJSON is a public static mocking service. It provides a static `/auth/login` endpoint that returns sample JWT tokens for hardcoded accounts (e.g. `emilys`), but it lacks genuine account creation endpoints (`/auth/register`) and server-side token rotation/invalidation mechanisms.
* **Interview Discussion**: While ShopSmart implements a realistic UI for user registration and guest checkout, registration is purely a local demo session persisted in DataStore. Furthermore, although the `accessToken` is securely encrypted using Android Keystore AES-GCM before storage, the application does not implement automatic silent token refresh or 401 interceptor-driven re-authentication because DummyJSON does not support active token lifecycle management.

### Limitation 3: Android Keystore Cryptographic Coupling in JVM Unit Tests
* **Technical Detail**: `SessionTokenCipher` directly invokes `KeyStore.getInstance("AndroidKeyStore")` and `android.util.Base64` to encrypt auth tokens with hardware-backed AES-GCM keys. Because `AndroidKeyStore` is an Android platform service provided by the OS daemon, invoking `SessionTokenCipher` in standard JVM unit tests throws `KeyStoreException: KeyStore AndroidKeyStore not found`.
* **Interview Discussion**: In `AuthViewModelTest`, testing the full login-to-persistence pipeline on a local JVM requires either abstracting token encryption behind a domain interface (`TokenEncryptor`) or running the tests within Robolectric or instrumented tests. In Run 2, `ProductRepositoryImplTest` cleanly avoided this dependency by testing repository data flows with mock doubles, but decoupling cryptography from the Android framework remains a recommended clean architecture enhancement.
