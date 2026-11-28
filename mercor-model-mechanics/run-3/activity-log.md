# Run 3 Activity Log: Reusable Context Engineering & Context-Engineered QA Test Plan

**Execution Date:** November 28, 2026  
**Roles:** Senior Android QA Engineer & Context Engineer  
**Task:** Complete Run 3 by engineering reusable context documents and generating a high-quality, context-engineered Product Catalogue QA Test Plan for ShopSmart.  
**Run Mode:** Run 3 — Reusable Context Engineering & Context-Engineered Execution.  

---

## 1. Summary of Actions Taken

### Phase 1: Reusable Context Documents Engineering
1. **Engineered `mercor-model-mechanics/context/PROJECT_CONTEXT.md`**:
   - Synthesized verified codebase implementation into a high-density, reusable architecture context document.
   - Documented: Project overview, complete technology stack, Clean Architecture & MVVM flow with Unidirectional Data Flow (UDF), Room SQLite Single-Source-of-Truth (SSOT) behavior, cross-table Flow joining with `WishlistDao`, Retrofit API integration and category sync resilience, product listing & search implementation, 6 canonical categories, product details with dynamic pricing and quantity bounds, loading states & shimmer animations, error handling, and zero-network offline asset seeding.
   - Appended a comprehensive source code traceability table referencing line numbers for all catalogue files.
2. **Engineered `mercor-model-mechanics/context/QA_STANDARDS.md`**:
   - Standardized the formal QA testing conventions and test case schema for the project.
   - Documented: Mandatory test case specification schema, standardized module ID prefixes (`TC-PL-XXX`, `TC-CAT-XXX`, `TC-SRCH-XXX`, `TC-DET-XXX`, `TC-LOAD-XXX`, `TC-ERR-XXX`, `TC-OFF-XXX`), positive/negative/boundary/edge-case scenario guidelines, preconditions & execution step standards, three-tier expected results verification (UI, ViewModel StateFlow, Database/Network), priority definitions with SLAs, automation suitability pyramid (Unit, MockWebServer, Room In-Memory, Compose UI, Screenshot, Manual Profiling), source traceability rules, and core integrity/anti-hallucination rules.

### Phase 2: Context-Engineered QA Test Plan Generation
1. Loaded and verified both context documents:
   - `mercor-model-mechanics/context/PROJECT_CONTEXT.md`
   - `mercor-model-mechanics/context/QA_STANDARDS.md`
2. Formulated a 58-test-case QA Test Plan structured into the **9 required functional areas**:
   - Area 1: Product listing and product cards (`TC-PL-001` through `TC-PL-006`)
   - Area 2: Featured products and special offers (`TC-PL-007` through `TC-PL-011`)
   - Area 3: Categories and category navigation (`TC-CAT-001` through `TC-CAT-005`)
   - Area 4: Product sorting (`TC-CAT-006` through `TC-CAT-009`)
   - Area 5: Local product search and recent searches (`TC-SRCH-001` through `TC-SRCH-008`)
   - Area 6: Product details and quantity boundaries (`TC-DET-001` through `TC-DET-008`)
   - Area 7: Loading and empty states (`TC-LOAD-001` through `TC-LOAD-007`)
   - Area 8: API errors and partial category sync failures (`TC-ERR-001` through `TC-ERR-007`)
   - Area 9: Offline browsing and Room database persistence (`TC-OFF-001` through `TC-OFF-008`)
3. Saved exact user prompt in `mercor-model-mechanics/run-3/prompt.md`.
4. Saved complete test plan in `mercor-model-mechanics/run-3/SHOPSMART_QA_TEST_PLAN.md`.

---

## 2. Source Files Inspected

- **Domain Models & Interfaces**:
  - `app/src/main/java/com/rgi/shopsmart/domain/model/Product.kt` (L3–L23)
  - `app/src/main/java/com/rgi/shopsmart/domain/repository/ProductRepository.kt` (L7–L16)
- **Repository Implementation**:
  - `app/src/main/java/com/rgi/shopsmart/core/data/repository/ProductRepositoryImpl.kt` (L27–L34, L36–L83, L85–L122)
- **Database, DAOs & Entities**:
  - `app/src/main/java/com/rgi/shopsmart/core/database/ShopSmartDatabase.kt` (L14–L27)
  - `app/src/main/java/com/rgi/shopsmart/core/database/entity/ProductEntity.kt` (L6–L20)
  - `app/src/main/java/com/rgi/shopsmart/core/database/dao/ProductDao.kt` (L11–L41)
  - `app/src/main/java/com/rgi/shopsmart/core/data/seed/SeedDataLoader.kt` (L21–L51)
  - `app/src/main/assets/seed_products.json` (30 products)
- **Remote Networking & Interceptors**:
  - `app/src/main/java/com/rgi/shopsmart/core/network/api/DummyJsonApiService.kt` (L16–L32)
  - `app/src/main/java/com/rgi/shopsmart/core/network/interceptor/OfflineSimulationInterceptor.kt` (L11–L26)
- **DataStore Preferences**:
  - `app/src/main/java/com/rgi/shopsmart/core/datastore/UserPreferencesRepository.kt` (L113–L131)
- **Presentation Screens & ViewModels**:
  - `app/src/main/java/com/rgi/shopsmart/feature/home/HomeScreen.kt` (L117–L166, L188–L257) & `HomeViewModel.kt` (L19–L26, L44–L73)
  - `app/src/main/java/com/rgi/shopsmart/feature/product/ProductListingScreen.kt` (L55–L68, L78–L112) & `ProductListingViewModel.kt` (L17–L22, L75–L83)
  - `app/src/main/java/com/rgi/shopsmart/feature/product/ProductDetailsScreen.kt` (L88–L124, L127–L285) & `ProductDetailsViewModel.kt` (L54–L58, L77–L91)
  - `app/src/main/java/com/rgi/shopsmart/feature/search/SearchScreen.kt` (L63–L72, L90–L185) & `SearchViewModel.kt` (L57–L73)
  - `app/src/main/java/com/rgi/shopsmart/feature/categories/CategoriesScreen.kt` (L45–L63) & `CategoriesViewModel.kt` (L34–L48)
  - `app/src/main/java/com/rgi/shopsmart/feature/diagnostics/DeveloperDiagnosticsScreen.kt` (L140–L265) & `DiagnosticsViewModel.kt` (L68–L98)
  - `app/src/main/java/com/rgi/shopsmart/feature/settings/SettingsScreen.kt` (L140–L270) & `SettingsViewModel.kt` (L57–L71)
- **Design System UI Components**:
  - `core/designsystem/component/ProductGridCard.kt` (L46–L202)
  - `core/designsystem/component/CategoryGridCard.kt` (L28–L87)
  - `core/designsystem/component/ShopSmartSearchBar.kt` (L21–L74)
  - `core/designsystem/component/ShimmerGridPlaceholder.kt` (L33–L116)
  - `core/designsystem/component/EmptyStateView.kt` (L21–L65)
  - `core/designsystem/component/ErrorStateView.kt` (L21–L65)
  - `core/designsystem/component/ShopSmartMainTopAppBar.kt` (L26–L66)

---

## 3. Information Selected for Reusable Context

1. **Architecture & SSOT**: Local-first Flow observation from Room SQLite with write-through remote updates via Retrofit.
2. **Category Boundaries & Aggregation**: 6 canonical categories and live dynamic aggregation via `products.groupBy { it.category }`.
3. **Domain Calculation Formulas**: Discounted original price formula:
   $$\text{originalPrice} = \frac{\text{price}}{1.0 - (\text{discountPercentage} / 100.0)}$$
4. **Concrete Logic & Boundary Guards**:
   - Rating threshold for Featured products: $\ge 4.7$ (capped at 6 items).
   - Quantity boundary guard: `if (quantity in 1..99)`.
   - Dynamic price formatting string: `String.format(Locale.US, "$%.2f", product.price * state.selectedQuantity)`.
   - Recent search DataStore set truncation to 8 entries.
   - Search debounce: exactly 300ms.
5. **Offline Architecture & Resilience**: Zero-network fresh install asset seeding (`seed_products.json`), application-level OkHttp simulation interceptor, and per-category try-catch sync resilience.
6. **Testing Standards**: Standardized test case schema, priority SLAs, automation pyramid classification, and anti-hallucination integrity rules.

---

## 4. Information Deliberately Excluded

1. **Authentication Cryptography**: Keystore encryption (`SessionTokenCipher.kt`) and session token persistence (auth domain).
2. **Checkout & Payment Funnel**: 3-step checkout stepper, simulated payment cards, address form inputs (checkout domain).
3. **Order Lifecycle**: `OrderEntity`, order history, and tracking stepper (orders domain).
4. **Source Code Duplication**: Avoided pasting large raw Kotlin files; summarized as architectural mechanisms, schemas, and line-numbered references.
5. **Certification Interview Transcripts**: Excluded historical interview transcripts or conversational answers.
6. **Personal / Confidential Identifiers**: Maintained generic demo shopper persona.

---

## 5. Decisions, Discrepancies & Uncertainties Documented

### Key Decisions:
1. **How the Reusable Context Influenced the Output**:
   - Having pre-engineered `PROJECT_CONTEXT.md` and `QA_STANDARDS.md` enabled the formulation of **58 highly consistent, non-redundant test cases** covering all 9 required areas.
   - Every test case was authored with zero architectural guesswork because exact file paths, line ranges, formulas, and state behaviors were already verified and documented.
   - The test case format strictly conformed to the standard schema with three-tier expected results and concrete automation suitability justifications.
2. **Local vs. Remote Search Scope Clarified**:
   - Explicitly clarified that while `DummyJsonApiService.searchProducts` exists in Retrofit, it is **never invoked** in the UI. Search was evaluated strictly against local Room SQLite.

### Discrepancies & Uncertainties Documented:
1. **Uncalled Remote Search Endpoint**: `DummyJsonApiService.searchProducts` is unused in presentation. Remote items outside the local Room database cannot be discovered via search.
2. **Suboptimal Recent Search Storage**: `SearchScreen.kt:67` calls `onSearchSubmitted(it)` on every character change, filling DataStore history with intermediate keystroke fragments.
3. **Coil Image Caching in Zero-Network Environments**: Remote CDN images render background placeholders on fresh offline installs until an online connection occurs.
4. **Hardcoded Category Pagination Limit**: Category queries hardcode `limit = 5`, limiting sync to 30 items total.
5. **Android 16 (API 36 Baklava) Espresso Incompatibility**: Espresso's `InputManagerEventInjectionStrategy` fails on Android 16 previews; UI tests must target API 34/35 or Robolectric.

---

## 6. Deliverables Verification & Compliance

- `mercor-model-mechanics/context/PROJECT_CONTEXT.md` preserved and verified.
- `mercor-model-mechanics/context/QA_STANDARDS.md` preserved and verified.
- `mercor-model-mechanics/run-3/prompt.md` created (exact user prompt).
- `mercor-model-mechanics/run-3/SHOPSMART_QA_TEST_PLAN.md` created (58 detailed test cases across 9 functional areas).
- `mercor-model-mechanics/run-3/activity-log.md` updated (full audit trail).
- **Application source code altered:** 0 files modified.
- **The 58 test cases executed:** No (strictly preserved as QA specifications without claiming execution).
- **Run 1 or Run 2 evidence overwritten:** None (both `run-1` and `run-2` directories preserved intact).
