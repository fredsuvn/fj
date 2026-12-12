# Refactor Rules

Rules for reviewing and refactoring a package or module in this project.

This document covers the process. `CODE_RULES`, `TEST_RULES` and `REVIEW_RULES` define the standards the result must
meet and how findings are reported.

## 1. Scope and baseline

### 1.1 Scope

State the package and the API boundary before changing code.

- Which package, module or layer is in scope.
- Which types are public API and which are implementation details.
- Which existing behavior and compatibility promises must be kept.
- Which known issues are explicitly out of scope.

A refactor should not grow into an unrelated cleanup of neighboring packages. Record unrelated findings and handle them
separately.

### 1.2 Baseline

Before the first change, record the current state:

- the test tasks that pass;
- the current coverage figure;
- the current public API inventory;
- the production, test, sample and documentation references of the types in scope.

The baseline makes later regressions and accidental API changes visible.

### 1.3 Public API inventory

List the public types and their responsibilities before judging them. Include:

- interfaces and abstract classes;
- public utility classes;
- public enums, exceptions and constants;
- static factory methods and public constructors;
- public methods that are likely to be used outside the library.

## 2. Architecture and API review

### 2.1 Package structure

Review the package as a set of layers, not as a list of files.

- Does each type have one clear responsibility?
- Does the dependency direction stay one way?
- Are implementation details hidden behind package-private types?
- Are public types exposed only when they form a stable contract?
- Does the package duplicate a capability that belongs to another package or the JDK?

### 2.2 Public API value

Internal usage is evidence, not a deletion criterion.

This library is used outside this repository. A public type may serve an expected external scenario even when no
production code in this repository calls it. Tests and documentation may be its only internal consumers. That does not
make it useless.

For every public type, ask:

1. Which external scenario does it serve?
2. Does it have a distinct contract that no other public API provides?
3. Is it complete enough to be used and maintained?
4. Is it documented and tested?
5. Is it consistent with the package's architecture and naming?

A public API is kept when it has a distinct external purpose and a maintainable contract. Add documentation and tests
instead of deleting it only because the library does not call it.

Do not use an internal call count as a substitute for this judgment.

A public type may be removed or made package-private only when at least one of these is true:

- it has no distinct contract and is fully covered by another API;
- it clearly duplicates the JDK or another public API without adding value;
- it has no coherent external purpose and no documentation or tests;
- the capability is explicitly out of scope;
- the owner has approved a breaking API change.

```java
// Kept even when the library does not call it: it is a public convenience for callers.
public final class FooKit {

    public static @Nonnull String describe(@Nonnull Foo foo) {
        return foo.name();
    }

    private FooKit() {
    }
}
```

```java
// Removed when no API accepts or returns it and it carries no independent contract.
public enum Mode {
    NORMAL
}
```

An internal implementation type is judged differently: it can be deleted or hidden whenever no supported behavior
depends on it.

### 2.3 Interface and class design

Check the shape of each public type.

- Does an interface express a real abstraction, or only one implementation?
- Is an abstract class used only where shared skeleton code is needed?
- Are static factories on the interface, with implementations in a package-private `XxxBack` type?
- Is a value object an interface when a final class would be simpler?
- Are mutability, nullness, ownership and thread safety stated?
- Are checked exceptions, runtime exceptions and generic `Exception` used deliberately?

An interface is justified by a contract, not by the expectation that someone may implement it later.

### 2.4 Naming

Names describe the concept, not the implementation.

- Interface names describe a role or capability, not a suffix such as `Operator` when a shorter noun is accurate.
- Class names do not imply a JDK type they do not extend or implement.
- Method names describe the result or action consistently across byte/char or other symmetric pairs.
- Factory names follow `CODE_RULES`.
- A name introduced by a refactor is used consistently in code, tests, Javadoc and package documentation.

### 2.5 Duplication and dead code

Look for:

- two public APIs that expose the same operation with different names;
- a type that is only a pass-through to another API;
- a constant or enum that no API consumes;
- commented-out code, old names and old package links;
- tests that duplicate production behavior instead of verifying the contract.

Use internal references to find candidates, not to make the final decision for public API; apply section 2.2.

### 2.6 Decisions and findings

Record the architectural decisions before editing:

- what stays public;
- what becomes package-private;
- what is renamed;
- what is deleted;
- what breaking changes are accepted;
- what is intentionally deferred.

Report defects and open questions using the finding format in `REVIEW_RULES`.

## 3. Structural refactoring

### 3.1 Interface and API first

Change the public contract before changing implementations.

- Rename interfaces, methods and parameters.
- Move static factories to their new owner.
- Adjust visibility.
- Add or remove overloads deliberately.

Do not leave the old and new public API in place unless a deliberate deprecation period is part of the plan.

### 3.2 Implementation

After the contract is stable:

- move implementation code to the new `XxxBack` or implementation type;
- preserve the old behavior unless the plan explicitly changes it;
- remove dead helpers and old implementation types;
- keep dependency direction consistent with section 2.1.

### 3.3 Call sites, tests, samples and documentation

Update all consumers in the same change:

- production call sites;
- unit tests;
- samples and benchmarks;
- Javadoc links;
- package documentation;
- documentation that names the old type.

Tests that protect the changed contract are updated at this stage. Tests that only need reorganization are polished in
section 4.

### 3.4 Incremental verification

Compile and test after each coherent phase rather than after the entire refactor.

At minimum:

```text
compile all supported Java versions
run the affected tests
run the package tests
```

Do not continue on a broken compile or a failing contract test.

### 3.5 Behavior preservation and breaking changes

A refactor preserves behavior by default.

When a behavior or public contract must change:

- state it explicitly in the plan;
- update tests to assert the new contract, not to make the old test pass;
- mention the breaking change in the final report.

Do not mix unrelated behavioral changes into a structural refactor.

## 4. Detailed polish

After the structure and contracts are settled:

### 4.1 Javadoc and comments

- Every public type and method states its contract.
- Nullness, mutability, ownership, lifecycle and thread safety are documented where relevant.
- Comments describe what the code does, not what an earlier version used to do.
- Old names and old package links are removed.
- Package documentation lists the types the package actually has.

### 4.2 Tests

- Split tests by the type or behavior they cover.
- Use one behavior per test method; use labeled blocks for simple variants.
- Use shared test utilities from `internal` instead of package-local duplicates when they fit.
- Keep special-purpose fakes only when they cover behavior the shared utility cannot express.
- Remove tests that only restate the implementation.
- Keep coverage at the project target.

### 4.3 package-info and cross-references

- Update package documentation when types move or are deleted.
- Check links from other packages and from the project documentation.
- Do not leave a link to a renamed type to be fixed later.

### 4.4 Final naming and leftovers

- Search for old type names, old package names and commented-out code.
- Remove unused imports and dead helper types.
- Normalize formatting and line endings according to the project setup.
- Keep the final diff focused on the refactor.

## 5. Verification and closure

### 5.1 Verification

Before closing the scope, run:

- all supported JDK compiles;
- the JDK-specific test tasks;
- the full test suite;
- the coverage report;
- Javadoc for the changed packages;
- compilation of samples and benchmarks when the change affects them;
- `git diff --check` for whitespace errors.

### 5.2 Closure criteria

A package can be closed when:

- the public API is intentional and documented;
- implementation details are not public by accident;
- there are no unresolved Blocker or Should-fix findings in scope;
- all tests pass on every supported JDK;
- coverage is at the project target;
- no old names, package links or dead types remain;
- the package documentation matches the package;
- the final diff contains no unrelated changes.

An empty finding list is a valid result. Do not invent findings to justify more work.

## 6. Relationship to other rules

- `CODE_RULES` defines production code and naming standards.
- `TEST_RULES` defines test structure and test code standards.
- `REVIEW_RULES` defines how to report review findings.
- This document defines the order of work and the decisions required before, during and after a refactor.

When a rule in this document and a language or framework rule conflict, follow the language or framework rule and record
the exception in the review report.
