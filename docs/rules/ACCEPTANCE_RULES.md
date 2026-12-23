# Acceptance Rules

Rules for accepting a package or module.

## 1. Two-step acceptance

Acceptance is performed in two ordered steps. Step 2 starts only after step 1 is completely finished.

### 1.1 Step 1: design, structure and naming

Review whether the design, package structure, abstractions, and naming are reasonable against `CODE_RULES`. If anything
is unreasonable, present it to the user for a decision before changing it. Do not begin step 2 while step 1 has
unresolved items.

### 1.2 Step 2: detailed review

After step 1 is completely finished, review every detail against `CODE_RULES`, `TEST_RULES`, and `REVIEW_RULES`,
especially:

- comments, Javadoc, and documentation contracts;
- annotation contracts;
- unit tests and their validity;
- `package-info.java` files.

Trivial comment or annotation issues may be fixed directly. Any other issue requires a user decision before changing,
especially any change to logic.

### 1.3 Repeat each step after changes

Whenever a step produces any change, execute that step again. Repeat until there is nothing left to change in that
step.

## 2. Compliance

Every step follows the project rules, including `CODE_RULES`, `TEST_RULES`, `REVIEW_RULES`, and
`CONVERSATION_RULES`.

## 3. Execution

Before each acceptance run, review all project rules other than these acceptance rules: `CODE_RULES`, `TEST_RULES`,
`REVIEW_RULES`, and `CONVERSATION_RULES`.

When asked to accept a package or module using these acceptance rules, set the goal and execute the two steps
automatically in order.
