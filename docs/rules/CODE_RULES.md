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

A utility class is `public final`, exposes only static methods, and has a private constructor. The same applies to every
class that only holds static members: the `final` states that the class is not an extension point.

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

### 4. Read-only, mutable and immutable types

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

An interface or an abstract class may carry it as well: it then promises that every implementation is immutable, the
Javadoc states the promise, and every implementation in this library satisfies it. Use `@Unmodifiable` when the object
cannot be modified through this reference while its content may still change, as with a view backed by mutable data.

```java
@Immutable
public final class Money {

    private final long cents;
}

@Immutable
public interface Point {

    int x();

    int y();
}

// Not modifiable through the returned reference, but the backing list may still change.
public @Unmodifiable List<@Nonnull String> names() {
    return Collections.unmodifiableList(names);
}
```

### 5. Annotate nullness

Every public parameter and return value whose nullness the member determines carries `@Nonnull` or `@Nullable`. Place the
annotation on the type — before the return type and before each parameter type — not on the method declaration. Type
arguments carry the annotation too: `List<@Nonnull String>`, `Function<? super @Nonnull K, ? extends V>`.

```java
// preferred
public @Nonnull String nameOf(@Nonnull Foo foo);

public static void fill(@Nonnull List<@Nonnull String> values);

// avoid
@Nonnull
public String nameOf(@Nonnull Foo foo);
```

A value annotated as non-null needs no null check.

```java
static int lengthOf(@Nonnull String value) {
    return value.length();
}
```

No annotation means the nullness depends on the context: on the caller, or on a parameter. The element type of `List<T>`
and the result type `R` of `Function<T, R>` are the typical cases. Handle it per use case and document what the nullness
depends on.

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

```java
// R is unannotated: the nullness of the result is the nullness of the function's result.
public static <T, R> R apply(
    @Nonnull Function<? super @Nonnull T, ? extends R> function, @Nonnull T value
);

// The elements are unannotated: the caller decides whether they may be null.
public @Nonnull List<T> values();
```

### 6. Static methods

Static methods are stateless and therefore thread-safe; do not annotate them with `@ThreadSafe`.

```java
public static void run() {
}
```

### 7. Annotations on interfaces and methods

An annotation on an interface or a method binds every implementation and every override: the implementation must honour
it and may not weaken it. `@ThreadSafe` on an interface requires every implementation to be thread-safe; `@CachedResult`
on a method requires every override to return a cached result. An implementation annotates itself to describe its own
state.

```java
@ThreadSafe
public interface Foo {

    @CachedResult
    @Nonnull String name();

    void put(@Nonnull String key, @Nonnull String value);
}
```

### 8. Exceptions

Custom exceptions extend `FjRuntimeException` (or a domain base such as `IORuntimeException`, which extends it) or
`FjException`. Prefer the runtime one.

Concrete runtime exceptions are named `XxxException`; add the `Runtime` suffix only to avoid a name clash with a JDK
exception, as in `IORuntimeException`. Every exception declares `serialVersionUID` and suppresses the corresponding
IDE inspection.

Every exception a method may throw, checked or unchecked, appears in the `throws` clause and in an `@throws` tag that
states the condition; the signature and the tags list the same types.

```java
public class FooException extends FjRuntimeException {

    @SuppressWarnings("MissingSerialAnnotation")
    private static final long serialVersionUID = 1L;
}
```

### 9. Javadoc content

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

### 10. Document every public and protected member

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

### 11. Javadoc tags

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

### 12. Group and segment code with comments

A run of related statements that should not be extracted into a method goes into a `{ ... }` block labeled by a comment;
a long method is split into phases separated by blank lines, each introduced by a one-line comment that states its intent
rather than restating the code. The comment may be a line comment or a `/* ... */` block when one line is not enough.

```java
public static List<Foo> merge(List<Foo> defaults, Foo... additional) {

    // Nothing to merge
    if (additional.length == 0) {
        return defaults;
    }

    // Count the new elements
    ...

    {
        /*
         * Write the result in chunks and flush after each chunk,
         * so that a failure keeps the chunks already written.
         */
        ...
    }
}
```

### 13. Formatting

Indent with 4 spaces and keep lines within 120 columns. Parameter annotations may stand on their own line or sit
inline with the type.

```java
public static void copy(
    @Nonnull Foo src,
    @Nonnull Bar dst
) {
}
```

### 14. Override annotation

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

### 16. Keep package documentation current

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

### 17. Class and method names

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

### 18. Method names

A method that searches, computes or creates names the action with a verb: `findByName`, `merge`, `of`. A noun is
reserved for an accessor that reads a stored property without noticeable cost, such as a record component or
`name()`.

```java
// preferred: the element is searched in the collection
public static @Nullable Foo findByName(@Nonnull Collection<Foo> values, @Nonnull String name);

// preferred: a stored property
public @Nonnull String name();
```

### 19. An annotation is a contract

An annotation on a type or a member is a contract. Callers, tools and implementations rely on it unconditionally, so an
implementation that cannot honour it is a bug, not a reason to drop the annotation. When the contract holds only under a
precondition, the precondition is part of the contract and is documented with the member.

```java
@ThreadSafe
public interface Listener {

    void onEvent(@Nonnull Event event);
}

/**
 * Registers the given listener, which is called from any thread.
 *
 * @param listener the listener to register; every implementation must be safe for concurrent use
 */
public static void register(@Nonnull Listener listener) {
    ...
}
```

```java
/**
 * Returns a cache backed by the given map.
 *
 * @param map the given map; it must be safe for concurrent use, because the returned cache reads it concurrently
 * @return a cache backed by the given map
 */
public static <K, V> @Nonnull Cache<K, V> backedBy(@Nonnull Map<K, V> map) {
    ...
}
```

### 20. Factory names and toString format

A factory returning an empty container is named `empty`; a factory returning a value, or elements, that are `null` is
named `ofNull`, or `ofNulls` when it sets several elements; every other factory is named `of`.

```java
Foo.empty();
Foo.ofNull();
Foo.ofNulls();
Foo.of(value);
```

A `toString` writes a value container as `[a, b]`, an interval or a slice as `[a, b)`, a key-value pair as `[k: v]`, and
a result as `[v]` for a value or `[err: e]` for an error. The Javadoc of every `toString` states the exact format.
