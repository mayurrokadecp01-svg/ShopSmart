# Mercor Capstone — Run 2: Regression Testing and Verification

```markdown
# Mercor Capstone — Run 2: Regression Testing and Verification

Act as a Senior Android QA Engineer reviewing the changes from Run 1.

## Objective
Independently verify the `ProductRepositoryImpl.refreshProducts()` failure-handling fix and the new Product API tests. Do not assume the Run 1 implementation is correct.

## 1. Review Run 1 changes
- Inspect the Git diff and identify every modified, added and removed file.
- Review the `refreshProducts()` implementation.
- Review the new `ProductApiTest` cases.
- Review any dependency changes in `libs.versions.toml`.
- Check whether the removed `LoginUiTest` left any unnecessary dependencies or configuration.

## 2. Regression scenarios
Verify these cases:

1. All category API requests succeed.
2. All category API requests fail.
3. Some category API requests succeed while others fail.
4. The local Room catalogue remains usable when the network fails.
5. The repository returns the correct Resource result for each scenario.
6. Existing authentication and product API tests continue to pass.

Use existing test infrastructure and add targeted tests only where necessary.

## 3. Execute verification
Run:

- `./gradlew :app:assembleDebug`
- `./gradlew :app:testDebugUnitTest`
- `./gradlew :app:connectedDebugAndroidTest` if the emulator is available.

Do not claim a test passed unless its execution and result are verified.

## 4. Review code quality
Check:
- Error handling and Resource state correctness.
- Partial network failure behaviour.
- Room database consistency.
- Unnecessary code or dependency changes.
- Regression risks.

Do not refactor unrelated code or introduce new features.

## 5. Evidence and documentation
Update:
- `mercor-certification/run-2/prompt.md`
- `mercor-certification/run-2/activity-log.md`
- `mercor-certification/run-2/test-results.md`
- `mercor-certification/comparison.md`

The comparison must explain:
- What Run 1 discovered.
- What changed in Run 2.
- Which Run 1 findings were verified.
- What tests passed or failed.
- What remains unresolved.
- How the Run 2 result improved confidence in the application.

Keep the work limited to this regression-testing assignment. Preserve all actual command outputs and distinguish verified results from assumptions.
```
