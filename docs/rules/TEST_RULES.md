# Test Rules

Rules for writing tests in this project.

## 1. Test structure

### 1.1 Test class

A test class is `public class XxxTest` under `tests.<module>.<package under test>` and has no class-level Javadoc.
Name it after the class under test: `FooTest` for `Foo`, `FooKitTest` for `FooKit`. The short form that drops only the
`Kit` suffix (`FooTest` for `FooKit`) is allowed when the package has no other class with that short name. A test
covering several classes uses a name that covers them, such as `FooBarTest`.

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
least one `@Test` method, directly or in a `@Nested` class. `@Nested` groups several small and simple units that each
need only a few short tests; a class whose behavior is non-trivial (many operations, long tests) gets its own test
class instead of being nested in another test class.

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

## 3. Execution and coverage

### 3.1 Version-dependent tests

Use `@RequireJdk` with the minimum JDK feature version. The test runs on that version and later, and is skipped on
an older JDK. Tests without a version requirement need no annotation: the JDK 8 and JDK 17 test tasks run all tests.

```java
@RequireJdk(17)
public class FooTest {
}
```

### 3.2 Coverage

Coverage must be 100%, enforced by a `jacocoTestCoverageVerification` task so the figure is checked rather than assumed.
The reporting tool may change — currently JaCoCo — but the requirement does not.

A public member exists because a caller needs it, never to raise the coverage figure. A member without a real caller is
deleted; a class that only holds constants is excluded from the coverage task rather than given a method that exists
only to be covered.

### 3.3 Expected exceptions

An `assertThrows` lambda reaches its normal return only when the call does not throw. For every expected-exception
assertion, add a permissive double that returns normally at that call, so the lambda is fully covered and the tester is
proven to detect the missing exception.

```java
assertThrows(IndexOutOfBoundsException.class, () -> out.write(new byte[10], 2, -1));

// a permissive stream accepts the invalid bounds: the call returns, so this assertion fails
assertThrows(AssertionFailedError.class, () -> IOTester.testOutputStream(permissiveFactory, content, closeable(false)));
```

### 3.4 Test isolation

Tests share no mutable state and do not depend on execution order. Use `@BeforeEach` / `@AfterEach` when needed.

```java
@BeforeEach
public void setUp() {
    foo = Foo.of("foo");
}
```
