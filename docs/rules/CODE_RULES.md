# Code Rules

Rules for writing production code in this project.

### 1. Package and suffix naming

Packages are `space.sunqian.fj.<package>`, and utility classes use the `XxxKit` suffix.

```java
package space.sunqian.fj.foo;

public final class FooKit {
}
```

### 2. Utility classes

A utility class is `public`, exposes only static methods, and has a private constructor.

```java
public final class FooKit {

    public static void run() {
    }

    private FooKit() {
    }
}
```

### 3. Interfaces and implementations

Expose an interface. Put its implementations in a package-private `XxxBack` class as static factories with private
implementation classes, and put shared skeleton code in an `AbstractXxx` class.

```java
public interface Foo {

    static @Nonnull Foo of(@Nonnull String name) {
        return FooBack.of(name);
    }

    @Nonnull String name();
}
```

```java
final class FooBack {

    static @Nonnull Foo of(@Nonnull String name) {
        return new NamedFoo(name);
    }

    private static final class NamedFoo implements Foo {

        private final @Nonnull String name;

        private NamedFoo(@Nonnull String name) {
            this.name = name;
        }

        @Override
        public @Nonnull String name() {
            return name;
        }
    }
}
```

`AbstractFoo` is used when several implementations share code:

```java
public abstract class AbstractFoo implements Foo {
}
```

### 4. Annotate nullness

Every public parameter and return value carries `@Nonnull` or `@Nullable`. Place the annotation on the type — before
the return type and before each parameter type — not on the method declaration.

```java
// preferred
public @Nonnull String nameOf(@Nonnull Foo foo);

// avoid
@Nonnull
public String nameOf(@Nonnull Foo foo);
```

### 5. Use non-null values directly

A value annotated as non-null needs no null check.

```java
static int lengthOf(@Nonnull String value) {
    return value.length();
}
```

### 6. Unannotated means context-dependent

No nullness annotation means nullness depends on the context — the element type of `List<T>` is the typical case.
Handle it per use case and document the behavior.

```java
// The element nullness is intentionally unspecified: the caller decides.
static boolean containsNull(@Nonnull List<String> values) {
    for (String value : values) {
        if (value == null) {
            return true;
        }
    }
    return false;
}
```

### 7. Static methods

Static methods are stateless and therefore thread-safe; do not annotate them with `@ThreadSafe`.

```java
public static void run() {
}
```

### 8. Thread-safe interfaces

An interface may be annotated `@ThreadSafe`, which requires every implementation to be thread-safe. An implementation
annotates itself to describe its own state.

```java
@ThreadSafe
public interface Foo {

    void put(@Nonnull String key, @Nonnull String value);
}
```

### 9. Exceptions

Custom exceptions extend `FjRuntimeException` (or a domain base such as `IORuntimeException`, which extends it) or
`FjException`. Prefer the runtime one.

```java
public class FooRuntimeException extends FjRuntimeException {
}
```

### 10. Javadoc style

Public Javadoc is concise and clear. It may span several paragraphs and follows the Java API documentation style.
Describe what a type or member is, not one particular use of it.

```java
/**
 * Returns the name of the given foo.
 * <p>
 * The returned name is never empty.
 *
 * @param foo the given foo
 * @return the name of the given foo
 */
public @Nonnull String nameOf(@Nonnull Foo foo);
```

### 11. Document every public and protected member

Every public and protected member has Javadoc; only the depth varies. An obvious method needs one sentence, a
non-obvious contract needs all the details.

```java
/**
 * Returns the name.
 */
public @Nonnull String name();

/**
 * Returns the value for the given key, or {@code null} if the entry has expired.
 * <p>
 * Expired entries are removed by the next call to {@link #clean()}.
 *
 * @param key the given key
 * @return the value for the key, or {@code null} if the entry has expired
 */
public @Nullable String get(@Nonnull String key);
```

### 12. Javadoc tags

Use tags as needed: `@param`, `@return`, `@throws`, `@implNote`, `@see`. Public types carry `@author sunqian`.

```java
/**
 * Returns the value for the given key.
 *
 * @param key the given key
 * @return the value for the key
 * @throws IllegalArgumentException if the key is empty
 * @implNote The lookup is case-sensitive.
 * @see Bar
 */
public @Nonnull String get(@Nonnull String key);
```

### 13. Group related statements

Wrap a run of related statements that should not be extracted into a method in `{ ... }`, labeled by a comment. The
comment may be a line comment or a `/* ... */` block when one line is not enough.

```java
{
    // normalize the input
    ...
}
{
    /*
     * Write the result in chunks and flush after each chunk,
     * so that a failure keeps the chunks already written.
     */
    ...
}
```

### 14. Formatting

Indent with 4 spaces and keep lines within 120 columns. Parameter annotations may stand on their own line or sit
inline with the type.

```java
public static void copy(
    @Nonnull Foo src,
    @Nonnull Bar dst
) {
}
```

### 15. Semantic annotations

`@Immutable` marks immutable objects. `@RetainedParam` marks a parameter whose referenced object the method retains.
`@OutParam` marks a parameter whose referenced object the method may modify. `@Internal` marks API that is not public.

```java
@Immutable
public final class Foo {
}

public static void retain(@Nonnull @RetainedParam List<@Nonnull String> values) {
}

public static void fill(@Nonnull @OutParam List<@Nonnull String> values) {
}

@Internal
public class FooBack {
}
```

### 16. Override annotation

An overriding method carries `@Override`, including methods that implement an interface. When annotations are
stacked, the most method-specific one goes last: `@Override` comes after `@SuppressWarnings`.

```java
public final class Foo implements Runnable {

    @SuppressWarnings("MethodDoesntCallSuperMethod")
    @Override
    public Foo clone() {
        return new Foo();
    }

    @Override
    public void run() {
    }
}
```

