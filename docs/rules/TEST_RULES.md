# Test Rules

Rules for writing tests in this project.

Each test example illustrates only the rule it accompanies and omits other required details. The examples are not
complete test classes or templates; the other rules still apply to real tests.

## 1. Test structure

### 1.1 Test class naming

A test class is `public class XxxTest` under `tests.<module>.<package under test>`. Its name ends with `Test`. A test
class that requires a minimum JDK version ends with `TestJ{jdkVersion}` instead, such as `FooTestJ9` or `FooTestJ17`,
and carries the matching `@RequireJdk` annotation. Name a test after the class under test: `FooTest` for `Foo`,
`FooKitTest` for `FooKit`. The short form that drops only the `Kit` suffix (`FooTest` for `FooKit`) is allowed when
the package has no other class with that short name.

A test covering several classes otherwise uses a name that covers them, such as `FooBarTest`. A project-wide
structural test that checks a convention across packages uses `tests.<module>.GlobalTest`.

```java
package tests.core.foo;

public class FooTest {
}
```

### 1.2 Test class organization

Use the smallest useful number of test classes for the package:

- A package with few, similar types may use one test named after the package, such as `DateTest` and `NumberTest`.
- Small, closely related types may share one test named after their common concept, such as `VarTest` covering `Val`
  and `Var`, and `ThreadVarTest` covering `ThreadVal` and `ThreadVar`.
- When the package currently contains only part of the concept named by the package, name the test after the content
  under test, such as `SimpleLockerTest` in the lock package and `RandomizerTest` in the random package.
- Content with substantially different behavior may have its own test class, such as `ThreadTest` and
  `ThreadGateTest` in the thread package.

### 1.3 Behaviors and scenarios

Tests are divided by the behavior or scenario they verify. A test method fully verifies one cohesive behavior or
scenario; a different behavior or scenario belongs in a different test.

A `{ ... }` block may group related setup or assertions of one scenario inside a test method, labeled by a comment, but
it does not replace separate test methods for different behaviors or a `@ParameterizedTest` for multiple inputs.

```java
public class FooTest {

    @Test
    public void testCopy() {
        Foo source = Foo.of("value");
        Foo copy = source.copy();
        {
            // the copy has the same name as the source
            assertEquals("value", copy.name());
        }
        {
            // the copy is independent of the source
            copy.setName("changed");
            assertEquals("value", source.name());
        }
    }
}
```

### 1.4 Parameterized tests

Several inputs for the same behavior may be organized as parameterized tests.

```java
@ParameterizedTest
@MethodSource("names")
public void testName(String name) {
    assertEquals(name, Foo.of(name).name());
}

private static Stream<String> names() {
    return Stream.of("foo", "");
}
```

Similar behaviors that have the same check shape are isomorphic checks: for example, different predicates that classify
a cause type are tested by one `@ParameterizedTest` that passes the cause together with the corresponding predicate or
expected value, instead of writing one test method per predicate.

```java
@ParameterizedTest
@MethodSource("causePredicates")
public void testIsCausedBy(
    Throwable cause, Predicate<WaitException> predicate, boolean expected
) {
    assertEquals(expected, predicate.test(new WaitException(cause)));
}

private static Stream<Arguments> causePredicates() {
    return Stream.of(
        arguments(
            new CancellationException(),
            (Predicate<WaitException>) WaitException::isCausedByCancellation,
            true
        ),
        arguments(
            new TimeoutException(),
            (Predicate<WaitException>) WaitException::isCausedByTimeout,
            true
        ),
        arguments(
            new RuntimeException(),
            (Predicate<WaitException>) WaitException::isCausedByTimeout,
            false
        )
    );
}
```

### 1.5 Test methods and nested classes

Test methods are named `testXxx`, and related tests may be grouped in a `@Nested` class. A test class has at least one
`@Test` or `@ParameterizedTest` method, directly or in a `@Nested` class. `@Nested` groups several small and simple
units that each need only a few short tests; a class whose behavior is non-trivial (many operations, long tests) gets
its own test class instead of being nested in another test class.

```java
public class FooBarTest {

    @Nested
    public class FooTests {

        @Test
        public void testName() {
            assertEquals("foo", Foo.of("foo").name());
        }
    }

    @Nested
    public class BarTests {

        @Test
        public void testValue() {
            assertEquals(1, Bar.of(1).value());
        }
    }
}
```

### 1.6 Consistency

Naming and formatting follow the code rules. Javadoc, including class-level Javadoc, may be omitted when the test
class and method names make the tested behavior clear.

```java
@Test
public void testFoo() {
}
```

## 2. Test code

### 2.1 Assertions and exceptions

Assertions use JUnit 5 static imports, and the arguments follow the order of the JUnit method: the expected value first,
the actual value second. Omit messages unless the failure is not self-explanatory. Handle exceptions as the test
requires: `throws Exception`, `try/catch`, or `assertThrows`.

```java
assertEquals(2, values.size());
assertEquals("foo", Foo.of("foo").name());
assertThrows(NullPointerException.class, () -> Foo.of(null));
```

### 2.2 Shared fixtures

Data used by several tests — sample objects, expected values, converters, reflective `Method`, `Field` or
`Constructor` objects — is held in `private static final` fields and initialized once. A shared fixture must be
immutable; create a fresh fixture for each test when the data is mutable. A checked exception raised while initializing
a static fixture is converted to `AssertionFailedError` with the cause kept.

```java
private static final @Nonnull String SAMPLE = "foo";

private static final @Nonnull Method NAME;

static {
    try {
        NAME = Foo.class.getDeclaredMethod("name");
    } catch (NoSuchMethodException e) {
        throw new AssertionFailedError("Foo.name not found", e);
    }
}
```

### 2.3 Test data classes

Test data classes use Lombok (`@Data` and friends). Data used by one test file only is defined in that file; data
shared by several test classes in one module lives in an independent file in that module's test source set; data shared
by several modules lives in `fj-tests/src/main/java/internal/data`.

```java
@Data
public static class FooData {

    private String name;
}
```

## 3. Test validity

### 3.1 Inputs from the contract

A test chooses its inputs from the contract, not from the values the implementation happens to accept. Use inputs
that represent every behavior the member promises, including its boundaries and error cases; a case that passes
does not verify the others. An input chosen because it is the one the implementation happens to handle proves
nothing about the general behavior and must be replaced.

```java
// defect: only the empty input is tested because the implementation special-cases it;
// joining a non-empty list is never checked
assertEquals("", TextKit.join(Collections.emptyList()));

// the behavior includes elements, so the join is verified with a non-empty list
assertEquals("a,b", TextKit.join(Arrays.asList("a", "b")));
```

### 3.2 Effective assertions

An assertion must be capable of failing when the behavior is wrong. The expected value comes from the specification
or an external fact, never from the code under test, and the input exercises the behavior instead of avoiding the
part that is wrong. When a test fails, decide from the specification whether the implementation or the test is wrong;
do not narrow the input, loosen the assertion or change the expected value until it passes, because that removes the
check rather than fixing it.

```java
// defect: the assertion only accepts the prefix, so a wrong suffix still passes
assertTrue(Foo.format(42).startsWith("4"));

// the contract fixes the whole result
assertEquals("42", Foo.format(42));
```

### 3.3 Expected exceptions

An `assertThrows` lambda reaches its normal return only when the call does not throw. A test that verifies a test helper
or tester detects a missing exception adds a permissive double that returns normally at that call, so the lambda is
fully covered and the helper is proven to detect the missing exception. An ordinary test of production code does not
need a permissive double: `assertThrows` already fails when the call does not throw.

```java
// inside the tester under test: the invalid bounds must be rejected
assertThrows(IndexOutOfBoundsException.class, () -> out.write(new byte[10], 2, -1));

// a permissive stream accepts the invalid bounds: the call returns, so the tester must fail
assertThrows(AssertionFailedError.class, () -> IOTester.testOutputStream(permissiveFactory, content, closeable(false)));
```

## 4. Execution and coverage

### 4.1 Version-dependent tests

Use `@RequireJdk` with the minimum JDK feature version. The test runs on that version and later, and is skipped on
an older JDK. Tests without a version requirement need no annotation and run in both the JDK 8 and JDK 17 test tasks.

```java
@RequireJdk(17)
public class FooTestJ17 {
}
```

### 4.2 Coverage

All project-owned production code must reach 100% for every metric in the coverage report, not just one of them, and
the result is checked against the report rather than assumed. The requirement covers generated code such as
Lombok-generated methods. Imported code, such as the `fj-asm` module, is not project-owned and is outside the
requirement. Project-owned code is excluded only when `COVERAGE_EXCEPTIONS` records its module and exact package or
type with a reason; unlisted code is not excluded. The reporting tool is not prescribed — currently JaCoCo — and the
requirement is independent of it.

Coverage follows the production code, not the reverse: a coverage shortfall never justifies deleting production code
or changing it merely to make it easier to test. Code that is not reachable through ordinary inputs may be exercised
using reflection, specially constructed objects, or similar means.

A class that only holds constants and has no executable code is outside coverage measurement, not an exclusion. If it
contains executable code, such as a constructor, that code remains subject to the 100% requirement.

### 4.3 Test isolation

Tests share no mutable state and do not depend on execution order. Use `@BeforeEach` / `@AfterEach` when needed.

```java
@BeforeEach
public void setUp() {
    foo = Foo.of("foo");
}
```

### 4.4 Acceptance scope and dependencies

Acceptance tests for a package or module are isolated from project-owned code outside the acceptance scope. Use
deterministic fakes or stubs for project dependencies that are not accepted yet; do not call their real
implementations. A real dependency implementation may be used only when that dependency is already accepted or is
included in the same acceptance scope. Imported libraries and the test framework are external dependencies, not
project code under acceptance. Coverage of code outside the acceptance scope is not evidence for the current
acceptance.
