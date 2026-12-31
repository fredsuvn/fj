# Review Rules

Rules for reviewing and accepting code and documentation in this project.

## 1. Standards

Every reviewed file conforms to the standards of this project. A new standard joins this list when the project adopts
it:

- `CODE_RULES`: production code;
- `TEST_RULES`: tests.

`REVIEW_RULES` governs how these standards are applied; it is not a conformance standard for reviewed files.

## 2. Review scope

Review all code, tests, documentation and package structure in scope against every applicable rule in `CODE_RULES`
and `TEST_RULES`. The review is not limited to a fixed checklist: any violation of either rule set is a finding,
whether or not it is called out separately. Review both the changed code and its interactions with the surrounding
package, and verify that comments, documentation and tests remain consistent with the actual behavior.

## 3. Acceptance

Acceptance reviews a package or module in two ordered steps. Step 2 starts only after Step 1 is completely finished.

### 3.1 Before starting

Read all project rules before each review or acceptance run: `CODE_RULES`, `TEST_RULES` and `REVIEW_RULES`. Every step
follows them. When asked to review or accept a package or module, set the goal and execute the review steps in order
automatically.

### 3.2 Step 1: design, structure and naming

Review whether the design, package structure, abstractions and naming are reasonable against `CODE_RULES`. Present
every unreasonable finding to the user for a decision before changing it. Do not begin Step 2 while Step 1 has
unresolved items.

### 3.3 Step 2: detailed review

After Step 1 is completely finished, review every detail against `CODE_RULES` and `TEST_RULES`, following
`REVIEW_RULES`, especially comments, Javadoc, documentation contracts, annotation contracts, unit tests and their
validity, and `package-info.java`. Trivial editorial issues that do not change meaning — typos, comment formatting or
annotation formatting — may be fixed directly. Any other issue requires a user decision before changing, especially
any logic change.

### 3.4 Repeat after changes

Whenever a step produces any change, execute that step again until no item remains to change.

## 4. Review results

### 4.1 No forced findings

An empty result is valid. When nothing is worth changing, report that there are no findings worth fixing, and do not
invent findings to fill a report.

### 4.2 Reporting

A review result does not need a fixed report template; report it to the user directly in a clear and concise form.
