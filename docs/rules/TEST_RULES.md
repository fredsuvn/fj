# Test Rules

Rules for writing tests in this project.

### 1. Test class

A test class is `public class XxxTest` under `tests.<module>.<package under test>` and has no class-level Javadoc.
Name it after the class under test: `FooTest` for `Foo`, `FooKitTest` for `FooKit`. The short form that drops only the
`Kit` suffix (`FooTest` for `FooKit`) is allowed when the package has no other class with that short name. A test
covering several classes uses a name that covers them, such as `FooBarTest`.

```java
package tests.core.foo;

public class FooTest {
}
```

### 2. One behavior per test

One test verifies one behavior; the same behavior may be checked with several inputs and expected outcomes. Split a
test into several only when the inputs and outputs of one method are too complex to follow in one place. Test methods
are named `testXxx`.

```java
@Test
public void testName() {
    assertEquals("foo", Foo.of("foo").name());
    assertEquals("", Foo.of("").name());
}
```

### 3. Assertions

Assertions use JUnit 5 static imports. Omit messages unless the failure is not self-explanatory.

```java
assertEquals(2, values.size());
```

### 4. Multi-scenario tests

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

### 5. Shared fixtures and exceptions

Data used by several tests — sample objects, expected values, converters, reflective `Method`, `Field` or
`Constructor` objects — is held in `private static final` fields and initialized once. Handle exceptions as the test
requires: `throws Exception`, `try/catch`, or `assertThrows`; a checked exception raised while initializing a static
fixture is converted to `AssertionFailedError` with the cause kept.

```java
private static final @Nonnull Foo SAMPLE = new Foo("foo");
```

```java
@Test
public void testRejectsNull() {
    assertThrows(NullPointerException.class, () -> Foo.of(null));
}

@Test
public void testNameField() throws Exception {
    Field field = Foo.class.getDeclaredField("name");
    assertNotNull(field);
}
```

### 6. Helper methods

Extract shared logic into `private static` helpers at the end of the class.

```java
private static @Nonnull Foo fooWith(@Nonnull String name) {
    return Foo.of(name);
}
```

### 7. Test data classes

Test data classes use Lombok (`@Data` and friends) and are defined in the test file.

```java
@Data
public static class FooData {

    private String name;
}
```

### 8. Version-dependent tests

Tag version-specific tests, for example `@J17Only` and `@J17Also`.

```java
@J17Only
public class FooTest {
}
```

### 9. Coverage

Coverage must be 100%. The reporting tool may change — currently JaCoCo — but the requirement does not.

### 10. Test isolation

Tests share no mutable state and do not depend on execution order. Use `@BeforeEach` / `@AfterEach` when needed.

```java
@BeforeEach
public void setUp() {
    foo = Foo.of("foo");
}
```

### 11. Consistency

Naming and formatting follow the code rules; Javadoc may be omitted.

```java
@Test
public void testFoo() {
}
```
