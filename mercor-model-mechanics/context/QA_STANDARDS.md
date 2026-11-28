# ShopSmart Android — Catalogue QA Standards & Testing Guidelines

## 1. Overview & Purpose

This standard defines the formal Quality Assurance (QA) engineering conventions, test case formats, execution guidelines, and verification rules for the **ShopSmart Android Product Catalogue**. All QA test plans, test cases, and automated test specifications created for this project must strictly comply with these standards.

---

## 2. Test Case ID Conventions

All test cases must use standardized, module-prefixed identifiers following the format: `TC-<MODULE>-<NUMBER>` (3 digits, zero-padded).

| Module Prefix | Functional Domain | Subsystem Under Test |
| :--- | :--- | :--- |
| `TC-PL-XXX` | Product Listing | Home featured items, special offers, category product grids, card components, quick cart/wishlist actions. |
| `TC-CAT-XXX` | Categories & Filtering | 6 canonical categories, category count aggregation, category navigation, in-memory sorting algorithms. |
| `TC-SRCH-XXX` | Product Search | Multi-field Room SQLite `LIKE` search, 300ms debounce, recent search history, empty results states. |
| `TC-DET-XXX` | Product Details | Product detail views, dynamic price recalculation, quantity boundaries, variant chips, specifications, sticky bottom CTA. |
| `TC-LOAD-XXX` | Loading States | `ShimmerGridPlaceholder` animation, transition states, debounce indicators, image placeholders, button progress. |
| `TC-ERR-XXX` | API Error Handling | Partial category sync resilience, total network failure, HTTP 404/5xx, timeouts, sync status badge transitions, retry logic. |
| `TC-OFF-XXX` | Offline & Caching | Zero-network APK asset seeding, Airplane mode browsing, offline SQLite search, OkHttp simulation toggle, demo data resets. |

---

## 3. Mandatory Test Case Specification Format

Every test case in a ShopSmart QA document must follow this exact schema:

```markdown
#### TC-<MODULE>-<NUMBER>: <Descriptive Title>
- **Feature**: <Target Sub-feature Name>
- **Source Code**: `<relative/file/path.kt:lines>`
- **Scenario Type**: <Positive | Negative | Boundary | Edge Case | Performance | Timing>
- **Preconditions**: <Exact initial environment, database, network, and auth state>
- **Test Steps**:
  1. <Step 1>
  2. <Step 2>
  3. <Step 3>
- **Expected Result**: <Detailed verification across UI visual state, ViewModel StateFlow, and Database/Network behavior>
- **Priority**: <Critical | High | Medium | Low>
- **Automation Suitability**: <Automation tier with specific technical justification>
```

---

## 4. Scenario Types: Positive, Negative & Boundary Testing

A high-integrity test suite must provide balanced coverage across all scenario types:

### Positive Scenarios (Happy Path)
- Validates that documented requirements execute successfully under normal operating conditions.
- *Examples*: Navigating to a category, successfully toggling a wishlist heart, sorting items by price, adding products to cart.

### Negative Scenarios (Fault Injection & Error Handling)
- Validates system resilience when unexpected, erroneous, or hostile conditions occur.
- *Examples*: Complete network loss during category sync, HTTP 404 on product lookup, searching for non-existent keywords, tapping decrement when quantity is at minimum.

### Boundary Scenarios (Limit Enforcement)
- Validates exact upper and lower range limits, thresholds, and transition edges.
- *Examples*:
  - **Quantity Counter**: Boundary at `quantity = 1` (cannot decrement) and `quantity = 99` (cannot increment).
  - **Featured Products**: Boundary at `rating = 4.7` (inclusive threshold).
  - **Recent Searches**: Boundary at `8` stored queries (9th query displaces oldest).
  - **Search Debounce**: Boundary at `300`ms (keystrokes at 299ms do not trigger query; at 301ms query executes).

### Edge Cases & Non-Functional Scenarios
- Validates system behavior under atypical constraints.
- *Examples*: SQLite special characters (`%`, single quotes) in search queries, rapid fling scrolling causing memory/image allocation pressure, process death during active cart sessions.

---

## 5. Preconditions, Steps & Expected Result Standards

### Preconditions
Preconditions must be deterministic, explicit, and repeatable:
- **Device State**: Network connectivity (High-speed Wi-Fi, 3G Throttled, Airplane mode).
- **Database State**: Table row counts (e.g., fresh install with 30 seed items, empty cart, cleared database).
- **Application State**: Current active destination route, user authentication state (Guest vs Authenticated Demo User).

### Test Steps
- Must be numbered, sequential, unambiguous, and action-oriented.
- Explicitly state exact user inputs, tap targets, and navigation actions.

### Expected Result Requirements (Three-Tier Verification)
Expected results must never be vague (e.g. "it should work"). They must provide verifiable criteria across:
1. **Presentation / UI Layer**: Text strings, formatting (`$%.2f`), component states, snackbar notifications, color changes, badge increments.
2. **Architecture / State Flow Layer**: ViewModel `uiState` emissions, `isLoading` flags, `selectedSort` enum transitions.
3. **Data / Network Layer**: Room SQLite row insertions/deletions, OkHttp request paths, interceptor exceptions.

---

## 6. Priority Definitions

| Priority Level | Architectural Impact & Defect Criteria | Catalogue Example |
| :--- | :--- | :--- |
| **Critical** | Core business workflow failure, application crash, database corruption, or complete loss of catalogue access. | Room table crash on launch; SQLite syntax crash on search query; app crashes in Airplane mode; Add to Cart fails silently. |
| **High** | Major functional failure directly impacting customer experience with no immediate workaround. | In-memory sorting drops products; dynamic price calculation returns wrong amount; quantity bounds fail; search results fail to render. |
| **Medium** | Secondary feature failure or edge-case flaw where a reasonable user workaround exists. | Category count badge lags until next sync; search debounce timing anomaly; fallback image placeholder visual defect. |
| **Low** | Minor cosmetic inconsistency, formatting anomaly, or non-functional polish. | Spacing inconsistency in filter chips; currency display missing trailing zero (`$14.5` vs `$14.50`). |

---

## 7. Automation Suitability Classification

To maximize testing ROI, every test case must specify its automation suitability using the standard testing pyramid:

| Automation Classification | Target Mechanism & Tools | Best Suited Scenarios |
| :--- | :--- | :--- |
| **Automated — Unit Test** | JVM / JUnit 4 + Turbine + Coroutines Test Scheduler + MockK | ViewModel state transitions, mathematical formulas (discount calculation, price dynamic formatting), sorting algorithms, Flow emissions. |
| **Automated — MockWebServer** | Retrofit + OkHttp MockWebServer | Remote endpoint request verification, path/query formatting, HTTP 404/5xx handling, resilient partial sync loops. |
| **Automated — Room In-Memory DAO** | AndroidX Room Testing in-memory SQLite DB | SQLite `LIKE` queries, wildcard escaping, collation, unique constraint handling, cascade deletes. |
| **Automated — Compose UI Test** | Robolectric / Instrumented `createComposeRule` | Screen composition, button click dispatching, snackbar rendering, layout verification, state updates. |
| **Automated — Screenshot / Regression** | Compose Preview Screenshot Testing | Shimmer animations, card layouts, dark/light theme rendering, visual regression. |
| **Manual / Exploratory** | Physical Device / Android Studio Profiler | Device radio toggling (Airplane mode), memory allocation under rapid scroll, gesture ergonomics, landscape layout responsiveness. |

---

## 8. Source Traceability & Code Verification Rules

### Rule 1: Source Traceability Requirement
Every test case must explicitly reference the production code file path and line numbers governing the behavior. If a behavior is governed by multiple layers, reference both the UI component and the underlying repository/DAO.

### Rule 2: Distinguishing Verified Behavior from Assumptions
- **Verified Behavior**: Functionality verified directly by inspecting production source code, unit tests, or executing runtime commands.
- **Assumptions**: Inferred behavior not explicitly implemented in code. Must be strictly prefixed with `[Assumption]` or `[Uncertainty]` and flagged in the test plan for developer clarification.
- *Example Discrepancy*: Retrofit declares `searchProducts` (`DummyJsonApiService.kt:22-26`), but source code inspection reveals the UI never invokes it. The QA plan must reflect verified local search, not assumed remote search.

---

## 9. Core Integrity & Anti-Hallucination Rules

### Rule 3: Never Invent Application Functionality
QA Engineers must never invent features not present in the codebase.
- **Explicitly Deferred / Excluded Features in ShopSmart**:
  - Voice Search (no speech recognizer implementation exists).
  - Barcode / QR Code Scanning (no CameraX or ML Kit dependencies exist).
  - Multi-Currency Conversion (currency is strictly US Dollars `$`).
  - Server-Side Catalogue Pagination (API sync is hardcoded to `limit = 5`).
  - Real Payment Gateways (simulated demo mode only).
- Creating test cases for non-existent features constitutes a severe QA specification defect.

### Rule 4: Never Claim Unexecuted Tests Passed
- A test plan is a specification of test scenarios, preconditions, steps, expected outcomes, and automation suitability.
- Test cases must **never** be marked as "Passed", "Verified", or "Executed" unless actually executed on an emulator, device, or automated test runner.
- Distinguish test planning from test execution reporting.
