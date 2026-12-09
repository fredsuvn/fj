# Test Rules

Rules for writing tests in this project.

## 1. Test classes and methods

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

One test verifies one behavior; several inputs for that behavior go to a `@ParameterizedTest`. Split a test into
several only when the inputs and outputs of one method are too complex to follow in one place. Test methods are named
`testXxx`; related tests may be grouped in a `@Nested` class.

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

### 1.3 Consistency

Naming and formatting follow the code rules; Javadoc may be omitted.

```java
@Test
public void testFoo() {
}
```

## 2. Assertions and scenarios

### 2.1 Assertions

Assertions use JUnit 5 static imports, and the arguments follow the order of the JUnit method: the expected value first,
the actual value second. Omit messages unless the failure is not self-explanatory.

```java
assertEquals(2, values.size());
assertEquals("foo", Foo.of("foo").name());
assertThrows(NullPointerException.class, () -> Foo.of(null));
```

### 2.2 Multi-scenario tests

Split multi-scenario tests into `{ ... }` blocks, each labeled by a comment. The comment may be a line comment or a
`/* ... */` block when one line is not enough.

```java
{
    // empty input
    ...
}
{
    /*
     * A single element: the result must be the element itself,
     * not a copy.
     */
    ...
}
```

## 3. Fixtures and data

### 3.1 Shared fixtures and exceptions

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

### 3.2 Test data classes

Test data classes use Lombok (`@Data` and friends). Data used by one module only is defined in the test file; data
shared by several modules lives in `fj-tests/src/main/java/internal/data`.

```java
@Data
public static class FooData {

    private String name;
}
```

## 4. Execution and coverage

### 4.1 Version-dependent tests

Tag version-specific tests, for example `@J17Only` and `@J17Also`.

```java
@J17Only
public class FooTest {
}
```

### 4.2 Coverage

Coverage must be 100%, enforced by a `jacocoTestCoverageVerification` task so the figure is checked rather than assumed.
The reporting tool may change — currently JaCoCo — but the requirement does not.

A public member exists because a caller needs it, never to raise the coverage figure. A member without a real caller is
deleted; a class that only holds constants is excluded from the coverage task rather than given a method that exists
only to be covered.

### 4.3 Test isolation

Tests share no mutable state and do not depend on execution order. Use `@BeforeEach` / `@AfterEach` when needed.

```java
@BeforeEach
public void setUp() {
    foo = Foo.of("foo");
}
```
