# ShopSmart Android — Project Context

## 1. Project Overview

ShopSmart is a native Android e-commerce application developed as a learning and professional engineering project.

The application demonstrates a real-world shopping experience, including authentication, product browsing, search, wishlist, cart, checkout and order management.

The application uses DummyJSON as its sample backend API.

## 2. Technology Stack

- Language: Kotlin
- UI: Jetpack Compose
- Design: Material Design 3
- Architecture: MVVM + Clean Architecture
- Local Database: Room
- Networking: Retrofit + OkHttp
- Dependency Injection: Hilt
- Asynchronous Programming: Kotlin Coroutines and Flow
- Preferences: DataStore
- Image Loading: Coil
- Navigation: Navigation Compose
- Testing: JUnit and available Android testing frameworks

## 3. Existing Application Features

The current implementation includes:

1. Onboarding
2. Login and demo registration
3. Guest mode
4. Home and product catalogue
5. Product categories
6. Product search
7. Product details
8. Wishlist
9. Shopping cart
10. Simulated checkout
11. Order confirmation
12. Order history
13. Profile and settings
14. Developer diagnostics

Authentication uses the DummyJSON login API. Registration is a demo/local flow because DummyJSON does not provide a genuine user-registration endpoint.

## 4. Application Architecture

The application follows an offline-first approach.

- Retrofit communicates with DummyJSON.
- Remote product responses are saved in Room.
- Room acts as the local source of truth for product data.
- Compose screens observe application state through ViewModels and reactive data streams.
- Bundled seed data provides initial catalogue content.
- DataStore maintains application preferences and session information.
- An application-level offline simulation mechanism is available for testing.

## 5. Current Project Status

The initial implementation is complete.

Reported verification:
- Debug APK build successful.
- Unit test suite successful.
- Authentication and product catalogue implemented.
- Offline simulation implemented.

These are existing project claims and must be independently verified when conducting the current testing task.

## 6. Current Assignment — Mercor Capstone

The current assignment is focused on testing, not building new application features.

The agent must act as a Senior Android QA Engineer.

Primary testing scope:

### API Testing
- Valid DummyJSON login.
- Invalid login.
- Authentication error handling.
- Loading and response handling.
- Token handling.
- Product API response and retrieval.

### UI Testing
- Login screen rendering.
- Empty form validation.
- Invalid credentials.
- Successful login.
- Loading and error states.
- Navigation to Home.
- Product catalogue rendering.

### Small Improvement
Identify one genuine defect or missing automated test. Implement a small targeted improvement only when supported by evidence.

## 7. Quality Expectations

- Inspect the actual source code before making conclusions.
- Execute tests rather than relying only on code inspection.
- Report expected and actual results.
- Identify failures and explain their impact.
- Do not fabricate test results.
- Do not claim emulator-based UI verification without actually running it.
- Avoid unnecessary architectural changes.
- Preserve existing working functionality.

## 8. Scope Exclusions

The current assignment does not include:

- iOS development.
- Backend development.
- Major architecture changes.
- New shopping features.
- Real payment gateway integration.
- Unrelated company or client projects.

## 9. Expected Deliverables

- API test results.
- UI test results.
- Actual build and unit-test output.
- One justified small improvement, if applicable.
- Agent activity log.
- Findings and limitations.

The project owner will independently review the agent's work and compare the first and second execution runs.