# Run 1 User Prompt

```markdown
Your project inspection is approved.

Now begin the actual Run 1 testing assignment.

Use the findings from your inspection and execute the following:

1. Run existing authentication repository unit tests.
2. Test valid DummyJSON login using the documented demo credentials.
3. Test invalid login and HTTP error handling.
4. Inspect and test product API retrieval.
5. Run the application on an Android emulator if available.
6. Test login screen rendering, empty-field validation, invalid login, successful login and navigation to Home.
7. Verify product catalogue rendering.
8. Identify one genuine missing automated UI test or defect.
9. Add one small targeted automated test or fix only if justified.

Execute:
- `./gradlew :app:assembleDebug`
- `./gradlew :app:testDebugUnitTest`
- `./gradlew :app:connectedDebugAndroidTest` if an emulator is available.

Do not claim API or UI runtime tests passed unless actually executed.

Update:
- `mercor-certification/run-1/activity-log.md`
- `mercor-certification/run-1/test-results.md`

Include actual commands, test outcomes, failures, screenshots if available, and remaining limitations.

This is Run 1. Do not start Run 2 yet.
```
