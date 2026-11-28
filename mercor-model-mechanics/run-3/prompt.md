# Mercor Mastering Model Mechanics — Run 3: Context-Engineered QA Test Plan

Act as a Senior Android QA Engineer.

I am completing Run 3 of my Mercor Mastering Model Mechanics capstone.

## Objective
Create a high-quality ShopSmart Android Product Catalogue QA test plan using the reusable context documents prepared for this run.

## Step 1 — Read the reusable context

Read these files first:

- `mercor-model-mechanics/context/PROJECT_CONTEXT.md`
- `mercor-model-mechanics/context/QA_STANDARDS.md`

Use them as the primary project and QA references.

Then inspect the relevant production source code to verify important implementation details and source references.

## Step 2 — Create the QA test plan

Generate a comprehensive test plan covering:

1. Product listing and product cards
2. Featured products and special offers
3. Categories and category navigation
4. Product sorting
5. Local product search and recent searches
6. Product details and quantity boundaries
7. Loading and empty states
8. API errors and partial category sync failures
9. Offline browsing and Room database persistence

Follow the exact test case format and ID conventions in `QA_STANDARDS.md`.

Include positive, negative, boundary and relevant edge-case scenarios.

For each test case include:
- Test case ID and descriptive title
- Feature
- Source code references
- Scenario type
- Preconditions
- Numbered test steps
- Specific expected results
- Priority
- Automation suitability

## Step 3 — Accuracy requirements

- Verify implementation details against actual source code.
- Do not invent application functionality.
- Clearly label assumptions and uncertainties.
- Distinguish local search from remote API search.
- Do not mark tests as passed or executed.
- Do not modify application source code.
- Do not execute the QA test cases.
- Do not overwrite Run 1 or Run 2 evidence.

## Step 4 — Save the deliverables

Create these files:

1. `mercor-model-mechanics/run-3/SHOPSMART_QA_TEST_PLAN.md`
2. `mercor-model-mechanics/run-3/prompt.md`

Create or update:

3. `mercor-model-mechanics/run-3/activity-log.md`

Preserve the existing context files.

## Step 5 — Final report

Report:
- Number of test cases generated.
- Number of functional areas covered.
- How the reusable context influenced the output.
- Important source-code discrepancies or uncertainties.
- Files created.
- Confirmation that application source code was not modified and tests were not executed.
