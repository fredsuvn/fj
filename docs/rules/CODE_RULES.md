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
implementation classes, and put shared skeleton code in an `AbstractXxx` class. Static factory methods on the interface
delegate directly to `XxxBack`; the interface carries no creation logic of its own.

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

### 4. Read-only and mutable types

When a type needs both a read-only and a mutable form, make the read-only type the base (`Xxx`) and the mutable type
its final subclass (`MXxx`). The base holds private state, exposes protected accessors, and defines `equals` and
`hashCode` once; mutable subclasses never override them.

```java
public class Foo {

    private String value;

    protected Foo(@Nonnull String value) {
        this.value = value;
    }

    public @Nonnull String value() {
        return value;
    }

    protected final void updateValue(@Nonnull String value) {
        this.value = value;
    }

    @Override
    public boolean equals(Object o) {
        ...
    }

    @Override
    public int hashCode() {
        ...
    }
}

public final class MFoo extends Foo {

    public @Nonnull MFoo setValue(@Nonnull String value) {
        updateValue(value);
        return this;
    }
}
```

Annotate `@Immutable` only when every instance is immutable — a type with a mutable subclass cannot carry it.

### 5. Annotate nullness

Every public parameter and return value carries `@Nonnull` or `@Nullable`. Place the annotation on the type — before
the return type and before each parameter type — not on the method declaration. Type arguments carry the annotation
too: `List<@Nonnull String>`, `Function<? super @Nonnull K, ? extends V>`.

```java
// preferred
public @Nonnull String nameOf(@Nonnull Foo foo);

public static void fill(@Nonnull List<@Nonnull String> values);

// avoid
@Nonnull
public String nameOf(@Nonnull Foo foo);
```

### 6. Use non-null values directly

A value annotated as non-null needs no null check.

```java
static int lengthOf(@Nonnull String value) {
    return value.length();
}
```

### 7. Unannotated means context-dependent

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

### 8. Static methods

Static methods are stateless and therefore thread-safe; do not annotate them with `@ThreadSafe`.

```java
public static void run() {
}
```

### 9. Thread-safe interfaces

An interface may be annotated `@ThreadSafe`, which requires every implementation to be thread-safe. An implementation
annotates itself to describe its own state.

```java
@ThreadSafe
public interface Foo {

    void put(@Nonnull String key, @Nonnull String value);
}
```

### 10. Exceptions

Custom exceptions extend `FjRuntimeException` (or a domain base such as `IORuntimeException`, which extends it) or
`FjException`. Prefer the runtime one.

Concrete runtime exceptions are named `XxxException`; add the `Runtime` suffix only to avoid a name clash with a JDK
exception, as in `IORuntimeException`. Every exception declares `serialVersionUID` and suppresses the corresponding
IDE inspection.

```java
public class FooException extends FjRuntimeException {

    @SuppressWarnings("MissingSerialAnnotation")
    private static final long serialVersionUID = 1L;
}
```

### 11. Javadoc content

Public Javadoc is concise and clear. It may span several paragraphs and follows the Java API documentation style.
Describe what a type or member is, not one particular use of it. A `XxxKit` describes itself as utilities for `Xxx`,
not for one container it happens to accept, and preconditions of a type belong in that type's Javadoc rather than in
its utility class.

Refer to a type with `{@link Type}` in prose, not plain text, so that renaming the type updates the documentation as
well. Do not put `a` or `an` directly before a link, because the article depends on the class name: write
`a new {@link Foo}` when a new instance is created, and `an instance of {@link Foo}` otherwise.

In `@param` and `@return`, describe the role of the value, not its type. When the role differs from the class name,
write the role without a link: for `copyTo(Path target)` write `@param target the target path`, not
`@param target the given {@link Path}`.

```java
/**
 * Returns a new {@link Foo} with the given name.
 *
 * @param name the name of the new {@link Foo}
 * @return a new {@link Foo} with the given name
 */
public static @Nonnull Foo of(@Nonnull String name) {
    ...
}

/**
 * Copies a file to the given target.
 *
 * @param source the source path
 * @param target the target path
 */
public void copyTo(@Nonnull Path source, @Nonnull Path target) {
    ...
}
```

### 12. Document every public and protected member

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
 * @param key the key to look up
 * @return the value for the key, or {@code null} if the entry has expired
 */
public @Nullable String get(@Nonnull String key);
```

### 13. Javadoc tags

Use tags as needed: `@param`, `@return`, `@throws`, `@implNote`, `@see`. Public types carry `@author sunqian`.

```java
/**
 * Returns the value for the given key.
 *
 * @param key the key to look up
 * @return the value for the key
 * @throws IllegalArgumentException if the key is empty
 * @implNote The lookup is case-sensitive.
 * @see Bar
 */
public @Nonnull String get(@Nonnull String key);
```

### 14. Group related statements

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

### 15. Formatting

Indent with 4 spaces and keep lines within 120 columns. Parameter annotations may stand on their own line or sit
inline with the type.

```java
public static void copy(
    @Nonnull Foo src,
    @Nonnull Bar dst
) {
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

### 17. Semantic annotations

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

### 18. Keep package documentation current

Package documentation states the package's purpose and types, and preferably illustrates the package with a short
example — using wording such as "such as", "for example", or an inline code sample. Any change to a package's contents
updates its `package-info.java` in the same change: adding, removing or renaming a type, or changing the package's
purpose.

```java
/**
 * Text utilities: helpers for common string operations, such as joining, splitting and padding.
 * <p>
 * Types:
 * <ul>
 *     <li>{@link FooKit}: joining and splitting helpers;</li>
 *     <li>{@link BarKit}: padding helpers.</li>
 * </ul>
 */
package com.example.text;
```

### 19. No dead source files

Do not keep abandoned code as fully commented-out files. Delete it; version control keeps the history.

### 20. Segment long methods

A long method may be split into phases separated by blank lines, each phase introduced by a one-line comment that
states its intent rather than restating the code.

```java
public static List<Foo> merge(List<Foo> defaults, Foo... additional) {

    // Nothing to merge
    if (additional.length == 0) {
        return defaults;
    }

    // Count the new elements
    ...

    // Build the merged list
    ...
}
```

### 21. Class and method names

Do not write the name of a class or method as a string literal when the corresponding `Class` or `Method` object is
available: use `Foo.class.getName()`, `method.getName()` and so on, so that renaming the type or method updates the
code automatically.

```java
// preferred
new StackTraceElement(Foo.class.getName(), method.getName(), "Foo.java", 1);

// avoid
new StackTraceElement("com.example.Foo", "bar", "Foo.java", 1);
```

A reflective lookup such as `Foo.class.getMethod("bar")` needs the name as a key; keep that literal next to the
declaration it refers to.

### 22. Method names

A method that searches, computes or creates names the action with a verb: `findByName`, `merge`, `of`. A noun is
reserved for an accessor that reads a stored property without noticeable cost, such as a record component or
`name()`.

```java
// preferred: the element is searched in the collection
public static @Nullable Foo findByName(@Nonnull Collection<Foo> values, @Nonnull String name);

// preferred: a stored property
public @Nonnull String name();
```
