# Review Rules

Rules for reviewing and accepting code and documentation in this project.

## 1. Standards and records

Every reviewed file conforms to the standards of this project. A new standard joins this list when the project adopts
it:

- `CODE_RULES`: production code;
- `TEST_RULES`: tests.

`COVERAGE_EXCEPTIONS` records approved exceptions to the coverage requirement in `TEST_RULES`; it is an exception list,
not a conformance standard. `REVIEW_RULES` governs how these standards are applied; it is not a conformance standard
for reviewed files.

## 2. Review scope

Review all code, tests, documentation and package structure in scope against every applicable rule in `CODE_RULES`
and `TEST_RULES`. The review is not limited to a fixed checklist: any violation of either rule set is a finding,
whether or not it is called out separately. Review both the changed code and its interactions with the surrounding
package, and verify that comments, documentation and tests remain consistent with the actual behavior.

## 3. Acceptance

Acceptance reviews a package or module in two ordered steps. Step 2 starts only after Step 1 is completely finished.

### 3.1 Preparation

Before each review or acceptance run, read `CODE_RULES`, `TEST_RULES`, `REVIEW_RULES` and `COVERAGE_EXCEPTIONS`. Every
step follows the rule sets; coverage exclusions are limited to those recorded in the exception list. When asked to
review or accept a package or module, set the goal and execute the review steps in order automatically.

### 3.2 Step 1: design, structure and naming

Review whether the design, package structure, abstractions and naming are reasonable against `CODE_RULES`. Present
every unreasonable finding to the user for a decision before changing it. Do not begin Step 2 while Step 1 has
unresolved items.

### 3.3 Step 2: detailed review

After Step 1 is completely finished, review every detail against `CODE_RULES` and `TEST_RULES`, following
`REVIEW_RULES`. Every applicable rule remains in scope. Give particular attention to these areas:

- comments and Javadoc: they accurately describe the actual behavior, including the consequences of annotations that
  the annotations themselves do not convey, and stay current with the code;
- annotation contracts: annotations are accurate and cover the declarations required by their rules. For
  `@RetainedParam` and `@OutParam`, follow `CODE_RULES` §2.5 and §2.6: prefer documentation to the annotation when
  retention or modification is obvious, which keeps the code simpler and reserves the annotation for cases where it
  adds information;
- unit tests: they verify behaviors from the contract, their assertions can fail, expected-exception checks and
  coverage measurements are valid, and every coverage exclusion is recorded in `COVERAGE_EXCEPTIONS`;
- package documentation: `package-info.java` states the current purpose and scope, lists the main types, and is
  updated in the same change whenever a type, the package's purpose or illustrated behavior changes.

Trivial editorial issues that do not change meaning — typos, comment formatting or annotation formatting — may be
fixed directly. Any other issue requires a user decision before changing, especially any logic change.

### 3.4 Rechecks after changes

After a step produces any change, recheck the affected step. If a Step 2 change affects design, package structure,
abstractions or naming, return to Step 1 and complete it again before continuing Step 2. Repeat until no known finding
remains to resolve and no user decision is pending.

## 4. Review results

### 4.1 No forced findings

An empty result is valid. When nothing is worth changing, report that there are no findings worth fixing, and do not
invent findings to fill a report.

### 4.2 Reporting

A review result does not need a fixed report template; report it to the user directly in a clear and concise form.
