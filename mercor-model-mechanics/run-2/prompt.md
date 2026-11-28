# Mercor Mastering Model Mechanics — Run 2: Improved Prompt

Act as a Senior Android QA Engineer.

I am working on ShopSmart, an existing Android e-commerce application.

Technology stack:
- Kotlin
- Jetpack Compose
- Material Design 3
- MVVM
- Clean Architecture
- Room Database
- Retrofit and OkHttp
- Hilt
- Kotlin Coroutines and Flow

## Objective

Create an accurate and professional QA test plan for the existing ShopSmart product catalogue.

## Step 1: Inspect the implementation

Inspect the relevant source files for:
- Product listing
- Product categories
- Product search
- Product details
- Product repository
- Room database
- Retrofit API
- Offline and error handling

Do not assume functionality based only on documentation. Verify important behaviour in the source code.

## Step 2: Create test cases

Cover:
1. Product listing
2. Category filtering
3. Product search
4. Product details
5. Loading states
6. API errors
7. Offline and cached catalogue behaviour

For each test case include:
- Test case ID
- Feature
- Preconditions
- Test steps
- Expected result
- Priority
- Automation suitability

## Step 3: Quality requirements

- Do not invent application functionality.
- Do not assume API behaviour without evidence.
- Distinguish verified implementation from assumptions.
- Include positive, negative and boundary scenarios.
- Avoid duplicate test cases.
- Identify missing test coverage.
- Reference relevant source files.
- Clearly report uncertainties.

## Restrictions

- Do not modify application source code.
- Do not implement new features.
- Do not run destructive commands.
- Do not claim that test cases passed unless actually executed.

## Deliverables

Create:

1. mercor-model-mechanics/run-2/SHOPSMART_QA_TEST_PLAN.md
2. mercor-model-mechanics/run-2/prompt.md
3. mercor-model-mechanics/run-2/activity-log.md

Save the exact prompt in prompt.md.

Record the files inspected, decisions, problems and uncertainties in activity-log.md.

This is Run 2. Do not use reusable context files from the context folder yet.
