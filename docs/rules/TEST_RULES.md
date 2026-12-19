# Test Rules

Rules for writing tests in this project.

## 1. Test structure

### 1.1 Test class

A test class is `public class XxxTest` under `tests.<module>.<package under test>` and has no class-level Javadoc.
Its name ends with `Test`. A test class that requires a minimum JDK version ends with `TestJ{jdkVersion}` instead,
such as `FooTestJ9` or `FooTestJ17`, and carries the matching `@RequireJdk` annotation. Tests without a version
requirement need no annotation. Name a test after the class under test: `FooTest` for `Foo`, `FooKitTest` for
`FooKit`. The short form that drops only the `Kit` suffix (`FooTest` for `FooKit`) is allowed when the package has no
other class with that short name.

Use the smallest useful number of test classes for the package:

- A package with few, similar types may use one test named after the package, such as `DateTest` and `NumberTest`.
- Small, closely related types may share one test named after their common concept, such as `VarTest` covering `Val`
  and `Var`, and `ThreadVarTest` covering `ThreadVal` and `ThreadVar`.
- When the package currently contains only part of the concept named by the package, name the test after the content
  under test, such as `SimpleLockerTest` in the lock package and `RandomizerTest` in the random package.
- Content with substantially different behavior may have its own test class, such as `ThreadTest` and
  `ThreadGateTest` in the thread package.

A test covering several classes otherwise uses a name that covers them, such as `FooBarTest`.

A project-wide structural test that checks a convention across packages uses `tests.<module>.GlobalTest`.

```java
package tests.core.foo;

public class FooTest {
}
```

### 1.2 One behavior per test

Normally one test method verifies one behavior. A method that covers unrelated behaviors is split into one method per
behavior. Several inputs for that behavior go to a `@ParameterizedTest`; simple cases or scenario variants that do not
share one data shape go into a `{ ... }` block, each labeled by a comment, which may be a line comment or a
`/* ... */` block when one line is not enough. Prefer these blocks over several small `@Test` methods: the number of
test methods reflects distinct behaviors or substantially different scenarios, not the number of cases. A case whose
behavior or scenario differs substantially from the others gets its own test method even when the case itself is
simple. Test methods are named `testXxx`, and related tests may be grouped in a `@Nested` class. A test class has at
least one `@Test` or `@ParameterizedTest` method, directly or in a `@Nested` class. `@Nested` groups several small
and simple units that each need only a few short tests; a class whose behavior is non-trivial (many operations, long
tests) gets its own test class instead of being nested in another test class.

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

Simple cases that verify the same behavior share one test method; a different behavior gets its own method even when it
is equally simple.

```java
public class FooTest {

    @Test
    public void testName() {
        {
            // empty name
            assertEquals("", Foo.of("").name());
        }
        {
            /*
             * A name with spaces: the spaces are kept as they are,
             * not trimmed or collapsed.
             */
            assertEquals("a b", Foo.of("a b").name());
        }
        {
            // a name with leading and trailing spaces: they are preserved
            assertEquals(" a ", Foo.of(" a ").name());
        }
    }

    @Test
    public void testNull() {
        // rejecting null is a different behavior, so it gets its own method
        assertThrows(NullPointerException.class, () -> Foo.of(null));
    }
}
```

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

### 1.3 Consistency

Naming and formatting follow the code rules; Javadoc may be omitted.

```java
@Test
public void testFoo() {
}
```

## 2. Test code

### 2.1 Assertions

Assertions use JUnit 5 static imports, and the arguments follow the order of the JUnit method: the expected value first,
the actual value second. Omit messages unless the failure is not self-explanatory.

```java
assertEquals(2, values.size());
assertEquals("foo", Foo.of("foo").name());
assertThrows(NullPointerException.class, () -> Foo.of(null));
```

### 2.2 Shared fixtures and exceptions

Data used by several tests — sample objects, expected values, converters, reflective `Method`, `Field` or
`Constructor` objects — is held in `private static final` fields and initialized once. Handle exceptions as the test
requires: `throws Exception`, `try/catch`, or `assertThrows`; a checked exception raised while initializing a static
fixture is converted to `AssertionFailedError` with the cause kept.

```java
private static final @Nonnull Foo SAMPLE = new Foo("foo");

private static final @Nonnull Method NAME;

static {
    try {
        NAME = Foo.class.getDeclaredMethod("name");
    } catch (NoSuchMethodException e) {
        throw new AssertionFailedError("Foo.name not found", e);
    }
}
```

```java
@Test
public void testRejectsNull() {
    assertThrows(NullPointerException.class, () -> Foo.of(null));
}
```

### 2.3 Test data classes

Test data classes use Lombok (`@Data` and friends). Data used by one module only is defined in the test file; data
shared by several modules lives in `fj-tests/src/main/java/internal/data`.

```java
@Data
public static class FooData {

    private String name;
}
```

## 3. Test validity

### 3.1 Inputs from the contract

A test chooses its inputs from the contract, not from the values the implementation happens to accept. Use inputs
that represent every behaviour the member promises, including its boundaries and error cases; a case that passes
does not verify the others. An input chosen because it is the one the implementation happens to handle proves
nothing about the general behaviour and must be replaced.

```java
// defect: only the empty input is tested because the implementation special-cases it;
// joining a non-empty list is never checked
assertEquals("", TextKit.join(List.of()));

// the behaviour includes elements, so the join is verified with a non-empty list
assertEquals("a,b", TextKit.join(List.of("a", "b")));
```

### 3.2 Assertions that can fail

An assertion must be capable of failing when the behaviour is wrong. The expected value comes from the specification
or an external fact, never from the code under test, and the input exercises the behaviour instead of avoiding the
part that is wrong. When a test fails, decide from the specification whether the implementation or the test is wrong;
do not narrow the input, loosen the assertion or change the expected value until it passes, because that removes the
check rather than fixing it.

```java
// defect: the assertion only accepts the prefix, so a wrong suffix still passes
assertTrue(Foo.format(42).startsWith("4"));

// the contract fixes the whole result
assertEquals("42", Foo.format(42));
```

## 4. Execution and coverage

### 4.1 Version-dependent tests

Use `@RequireJdk` with the minimum JDK feature version. The test runs on that version and later, and is skipped on
an older JDK. Tests without a version requirement need no annotation: the JDK 8 and JDK 17 test tasks run all tests.

```java
@RequireJdk(17)
public class FooTestJ17 {
}
```

### 4.2 Coverage

Coverage must be 100% for every metric in the coverage report, not just one of them, and is checked against the report
rather than assumed. The reporting tool is not prescribed — currently JaCoCo — and the requirement is independent of
it.

A public member exists because a caller needs it, never to raise the coverage figure. A member without a real caller is
deleted; a class that only holds constants is excluded from the coverage requirement rather than given a method that
exists only to be covered.

### 4.3 Expected exceptions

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

### 4.4 Test isolation

Tests share no mutable state and do not depend on execution order. Use `@BeforeEach` / `@AfterEach` when needed.

```java
@BeforeEach
public void setUp() {
    foo = Foo.of("foo");
}
```
