# Code Rules

Rules for writing production code in this project.

## 1. Types, names and format

These rules govern project-owned code. Imported code, such as the `fj-asm` module, is not governed by these rules; it
belongs to its originating library.

The rules apply to all project-owned code, not only the public API. Non-public types and members may omit the contract description
from public-facing Javadoc because they are not part of the documented API; all other requirements — naming, nullness,
annotations, exceptions, formatting and concurrency — apply to them as they do to public code.

### 1.1 Package and suffix naming

Packages are `space.sunqian.fj.<package>`, and utility classes use the `XxxKit` suffix.

```java
package space.sunqian.fj.foo;

public final class FooKit {
}
```

### 1.2 Utility classes

A utility class is `public final`, exposes only static methods and constants, and has a private constructor. The
private constructor is declared last. The same applies to every class that only holds static members: the `final`
states that the class is not an extension point.

```java
public final class FooKit {

    public static void run() {
    }

    private FooKit() {
    }
}
```

### 1.3 Interfaces and implementations

When an abstraction needs polymorphic or replaceable implementations, expose an interface. When an interface `Xxx` has
static factory methods that create implementations, the standard placement is a package-private `XxxBack` class with
private implementation classes, also holding non-public code that backs the interface. This placement keeps
implementation classes out of the public interface, because a Java 8 interface cannot contain private members or
implementation classes; the `Back` suffix is used consistently for these interface-backing classes so they are easy
to identify and manage. Static factory methods on the interface delegate directly to `XxxBack`; the interface carries
no creation logic of its own. A very simple implementation, such as a method reference or a single lambda expression,
may be returned directly from the factory without a `XxxBack` class. Other package-private placement is acceptable when
it keeps implementation details out of the public API.

An interface that is implemented by other classes does not require a `XxxBack` class; those classes implement the
interface directly. `XxxBack` is only the backing implementation of an interface's own factories and non-public
supporting code, not a requirement for every implementation of the interface. Put shared skeleton code in an
`AbstractXxx` class. A non-public `AbstractXxx` class used for internal implementation does not need to be declared
in a separate file; it may be declared inside `XxxBack`.

Internal implementation groups that are not the backing implementation of an interface are not required to use the
`Back` suffix. Name them after what they are, such as `XxxImpls` for a group of implementations or `XxxAdapters` for
a group of adapters.

Shared package-private utility methods and constants are placed in a related `XxxKit` when that Kit owns the same
domain. When no related Kit exists, place them in a package-private `XxxHelper` class with only static members and a
private constructor. `XxxHelper` holds shared internal helpers only: `XxxBack` remains for interface backing,
`XxxImpls` and `XxxAdapters` remain for implementation groups, and a helper used by only one class stays private in
that class or its backing class.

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
        return new NamedFoo(FooHelper.normalize(name));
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

`AbstractFoo` is used when several implementations share code. Both `FooBack` and `AbstractFoo` use the shared
package-private `FooHelper`:

```java
public abstract class AbstractFoo implements Foo {

    private final @Nonnull String name;

    protected AbstractFoo(@Nonnull String name) {
        this.name = FooHelper.normalize(name);
    }

    @Override
    public @Nonnull String name() {
        return name;
    }
}

final class FooHelper {

    static @Nonnull String normalize(@Nonnull String value) {
        return value.trim();
    }

    private FooHelper() {
    }
}
```

A very simple implementation may be returned directly from a factory without an `XxxBack` class:

```java
public interface Foo<K, V> {

    static <K, V> @Nonnull Foo<K, V> of(@Nonnull Map<K, V> map) {
        return map::computeIfAbsent;
    }

    V get(K key, Function<? super K, ? extends V> loader);
}
```

An interface returned by another interface's factory needs no `XxxBack` of its own; its implementation may live in
the backing class of the interface that owns or creates it. In this example, `FooBack` implements both `Foo` and
`SubFoo`, and no `SubFooBack` is needed:

```java
public interface Foo {

    static @Nonnull Foo of(@Nonnull String name) {
        return FooBack.of(name);
    }

    @Nonnull
    SubFoo subFoo();
}

public interface SubFoo {

    @Nonnull
    String name();
}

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
        public @Nonnull SubFoo subFoo() {
            return new NamedSubFoo(name);
        }
    }

    private static final class NamedSubFoo implements SubFoo {

        private final @Nonnull String name;

        private NamedSubFoo(@Nonnull String name) {
            this.name = name;
        }

        @Override
        public @Nonnull String name() {
            return name;
        }
    }
}
```

A standalone internal implementation group is named after its role rather than with the `Back` suffix:

```java
final class FooImpls {

    static @Nonnull FooInputStream from(@Nonnull byte[] data) {
        return new ByteArrayFooInputStream(data);
    }

    private FooImpls() {
    }
}
```

### 1.4 Names describe behaviour

A name states what the type, method or variable actually does. It follows the role the element plays: not a role the
element was once planned for, not the way it currently happens to be implemented, and not the single caller that uses
it. A name that contradicts the behaviour costs every reader a look at the body to find out what it means, and it
cannot be repaired by documenting the mismatch.

```java
// preferred: the name states the role the type plays
public interface Writer {

    void write(@Nonnull String text);
}

// avoid: the name states a role the type does not play
public interface Reader {

    void write(@Nonnull String text);
}
```

A method that searches, computes or creates names the action with a verb: `findByName`, `merge`, `of`. A noun is
reserved for an accessor that reads a stored property without noticeable cost, such as a record component or
`name()`. Conventional JDK-style methods such as `size()`, `iterator()`, `stream()`, `hashCode()` and `toString()`,
and methods returning lightweight views whose cost is expected from the API, are exempt from this preference.

```java
// preferred: the element is searched in the collection
public static @Nullable Foo findByName(@Nonnull Collection<Foo> values, @Nonnull String name);

// preferred: a stored property
public @Nonnull String name();
```

### 1.5 Avoid hard-coding

Avoid writing in the code a value that the code can derive from an object it already has. A class or method name is
the common case: when the corresponding `Class` or `Method` object is available, use `Foo.class.getName()` or
`method.getName()`, so that renaming the type or method updates the code automatically.

```java
// preferred
new StackTraceElement(Foo.class.getName(), method.getName(), "Foo.java", 1);

// avoid
new StackTraceElement("com.example.Foo", "bar", "Foo.java", 1);
```

The same rule covers a name that is derived from a type — an internal name, a package name, a resource path. Compute
it from the `Class` object instead of writing the expected result:

```java
// preferred: the internal name is computed from the type
private static final @Nonnull String NAME = Foo.class.getName().replace('.', '/');

// avoid: the same name written out by hand
private static final @Nonnull String NAME = "com/example/Foo";
```

A reflective lookup such as `Foo.class.getMethod("bar")` needs the name as a key; keep that literal next to the
declaration it refers to.

### 1.6 Factory names and toString format

A factory name states where the value comes from and how it relates to the arguments. The relation chooses the word,
not a fixed suffix:

```text
of(...)          the arguments are the parts the value is made of
from(...)        the arguments are another representation, parsed or adapted
as...(...)       the argument is presented as the result, usually under another role or interface, without copying
wrap(...)        the result is a wrapper around an argument and is backed by that argument
new...(...)      the result is independent, owning its state or a resource
empty()          the result is an empty container
ofNull(...)      the result is non-null but holds or represents null
ofNulls(...)     the result is non-null but holds or represents several null elements
default...()     a default instance for that factory; different defaults may have different states
getInstance()    a singleton instance; callers normally receive the same instance
```

The list is a set of examples, not a closed vocabulary. When no relationship word is accurate, name the factory after
what it returns, as `FooKit.foos(...)` returns the foos it is given. A name that leaves the relation to the arguments
unclear is a defect, not a style preference.

```java
// the arguments are parts of the value
Foo.of("a", "b");

// the argument is another representation
Foo.from(bytes);

// the result is a view of the argument
Foo.wrap(values);

// the result is independent and configurable
Foo.newFoo(true);
```

A `toString` with a defined format contract writes a value container as `[a, b]`, an interval or a slice as `[a, b)`, a
key-value pair as `[k: v]`, and a result as `[v]` for a value or `[err: e]` for an error. Its Javadoc states the exact
format. A diagnostic `toString` without a stable format contract need not specify its exact output.

### 1.7 Versioned implementations

A provider whose implementation differs per JDK feature version selects it on the interface:

```java
public interface FooProvider {

    @Nonnull FooProvider INST = FjLoader.loadImpl(FooProvider.class, 17);

    void run();
}
```

The arguments are the JDK feature versions that have a dedicated implementation. Version 8 is never listed: the
unsuffixed `FooProviderImpl` is the JDK 8 implementation. At runtime the loader selects the highest listed version that
is not greater than the running JDK, or `FooProviderImpl` when none applies. It loads only the selected implementation;
if that implementation is missing, is not an enum with an `INST` constant, or is not an instance of the provider,
loading fails with `UnknownTypeException` instead of falling back to a lower version.

Every implementation is an enum with an `INST` constant, named `FooProviderImpl` or `FooProviderImplByJ<n>`, and
implements the provider interface. An `FooProviderImplByJ<n>` class is compiled by the `compileJava<n>` task with
`--release n`. The version list must name exactly the dedicated implementations that exist.

## 2. Language-level contracts

### 2.1 Annotate nullness

Every parameter and return value whose nullness the member determines carries `@Nonnull` or `@Nullable`. Place the
annotation on the type — before the return type and before each parameter type — not on the method declaration. An
annotation on its own line above a member without an access modifier — a package-private method, or an interface method
without an explicit `public` — is allowed, because that is how IDEs format such a declaration. Type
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

### 2.2 Immutability annotations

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

### 2.3 Thread-safety

`@ThreadSafe` on a type declares that concurrent calls need no synchronization by the caller; on an interface it requires
every implementation to be thread-safe. An implementation annotates itself to describe its own state.

```java
@ThreadSafe
public interface Foo {

    void put(@Nonnull String key, @Nonnull String value);
}
```

Static methods are stateless or effectively stateless by convention, so they need no `@ThreadSafe` annotation.

```java
public static void run() {
}
```

### 2.4 Internal API

Mark public or protected API outside the public contract with `@Internal`: it may change or disappear without notice. A
Javadoc sentence does not replace the annotation. Package-private and private declarations need no `@Internal` because
their visibility already marks them as implementation details.

```java
@Internal
public final class FooLoader {
}
```

### 2.5 Supplementary annotations

These annotations state an additional property of their target, which would otherwise need a sentence in the Javadoc.
They are contracts like the annotations above; see 2.6.

`@RetainedParam` marks a parameter whose referenced object the method retains after the call; the caller must not
assume the method copied it, and modifying it afterwards may change the method's behavior. `@OutParam` marks a
parameter whose referenced object the method may modify. `@CachedResult` marks a return value that may be a previously
returned cached instance rather than a new instance, so the caller need not cache it again. It does not apply to a
method that always returns the same singleton or always returns a new instance.

```java
// The method keeps the array, so modifying it afterwards may change its behavior.
public void register(@Nonnull @RetainedParam Object[] elements) {
    this.elements = elements;
}

// The method modifies the caller's list.
public void fill(@Nonnull @OutParam List<@Nonnull String> target) {
    target.add("value");
}

// The result is already cached; the caller need not cache it again.
@CachedResult
public @Nonnull String name() {
    return name;
}
```

### 2.6 Annotations are contracts

An annotation on a type or a member is a contract. Callers, tools and implementations rely on it unconditionally, so an
implementation that cannot honour it is a bug, not a reason to drop the annotation. An annotation on an interface or a
method binds every implementation and every override. When the contract holds only under a precondition, the precondition
is part of the contract and is documented with the member.

Semantic annotations — `@Nonnull`, `@Nullable`, `@Immutable`, `@Unmodifiable`, `@ThreadSafe`, `@RetainedParam`,
`@OutParam` and `@CachedResult` — describe the implementation's contract, not its visibility. Apply them to every
declaration that satisfies the contract, including package-private and private members. For example, when a public
declaration annotated with `@CachedResult` delegates to an internal factory, that factory carries `@CachedResult` too;
do not keep semantic annotations only on the public API.

```java
@ThreadSafe
public interface Listener {

    @CachedResult
    @Nonnull Event lastEvent();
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

### 2.7 SimpleLocker

Higher-level library code, such as business logic, services and public APIs, should use `SimpleLocker` for mutual
exclusion and read/write protection when its capabilities fit. Prefer the capability-appropriate `SimpleLocker`
operation over scattering `synchronized`, `ReentrantLock`, `ReadWriteLock` or manual lock/unlock code through that
code.

Low-level code may use JDK locks and monitors directly. This includes `ThreadGate`, the implementations in `base.lock`,
and other primitives that exist to build synchronization.

```java
SimpleLocker locker = SimpleLocker.newReadWrite();
locker.run(() -> updateState());
String value = locker.callRead(() -> readState());
```

## 3. Exceptions

### 3.1 Exceptions

Custom exceptions extend `FjRuntimeException` (or a domain base such as `IORuntimeException`, which extends it) or
`FjException`. Prefer the runtime one. A module that cannot depend on `fj-core`, such as `fj-internal`, extends
`RuntimeException` instead and still declares `serialVersionUID`.

Concrete runtime exceptions are named `XxxException`; add the `Runtime` suffix only to avoid a name clash with a JDK
exception, as in `IORuntimeException`. Every exception declares `serialVersionUID`.

Every exception a method defines as its contract, checked or unchecked, appears in the `throws` clause and in an
`@throws` tag that states the condition; the signature and the tags list the same types.

```java
public class FooException extends FjRuntimeException {

    private static final long serialVersionUID = 1L;
}
```

### 3.2 Precondition violations

A caller violating a documented parameter precondition — passing {@code null} where `@Nonnull` is required, a
read-only buffer where a writable one is required, or an out-of-range value — may trigger an unexpected unchecked
exception. Such an exception is not part of the method contract: do not declare it in the `throws` clause or in an
`@throws` tag. Document the precondition instead; the caller owns it. Exceptions the method deliberately defines as its
validation contract are covered by 3.1 instead.

```java
/**
 * Fills the given byte buffer with the given bytes. The buffer must be writable.
 *
 * @param buffer the buffer to fill; must be writable
 * @param data   the bytes to write
 */
public static void fill(@Nonnull ByteBuffer buffer, byte @Nonnull [] data) {
    buffer.put(data);
}
```

Passing a read-only buffer raises `ReadOnlyBufferException`, which is not listed because the writable precondition is
documented instead. Likewise, passing {@code null} to a {@code @Nonnull} parameter may raise
{@link NullPointerException}; the method does not declare it because the caller has violated the nullness precondition.

## 4. Code style

### 4.1 Override and suppression

An overriding method carries `@Override`, including methods that implement an interface. Use `@SuppressWarnings` only
where it is needed, on the narrowest scope, and add a comment when the reason is not obvious.

```java
@Override
public @Nonnull String name() {
    ...
}

@SuppressWarnings("unchecked")
private static <T> @Nonnull T cast(@Nonnull Object value) {
    return (T) value;
}
```

### 4.2 Annotation order

When annotations are stacked, the more specific one goes last: the closer an annotation is to the method declaration, the
lower it sits. `@Override` comes after `@SuppressWarnings`.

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

### 4.3 Formatting

Indent with 4 spaces and keep lines within 120 columns. Parameter annotations may stand on their own line or sit
inline with the type.

Generated code is exempt from the line limit. A generated file carries the marker `// GENERATED:` on its first line,
before the `package` declaration, and the generator owns its formatting.

```java
public static void copy(
    @Nonnull Foo src,
    @Nonnull Bar dst
) {
}
```

### 4.4 Group and segment code with comments

A run of related statements that should not be extracted into a method may go into a `{ ... }` block labeled by a comment
when a separate scope or phase improves readability; it is not required for every statement group. A long method is
split into phases separated by blank lines, each introduced by a one-line comment that states its intent rather than
restating the code. The comment may be a line comment or a `/* ... */` block when one line is not enough.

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

## 5. Comments and Javadoc

### 5.1 Comments and Javadoc describe actual behavior

Every comment and Javadoc must accurately describe the implementation it accompanies. When a method or type has
behavior that is not obvious from its name or signature, or has effects beyond returning a value — such as mutating
the receiver or arguments, retaining references, performing I/O, changing state, blocking, sharing returned content,
or imposing ordering or preconditions — the comment states that behavior explicitly. Do not describe behavior that is
not implemented, and do not omit behavior callers must rely on.

```java
// Wrong: the comment promises a new list, but the implementation mutates target and returns it.
/**
 * Returns a new list with the given value appended.
 */
public @Nonnull List<String> append(@Nonnull List<String> target, @Nonnull String value) {
    target.add(value);
    return target;
}

// Right: the comment states the mutation, the returned reference and the parameter roles.
/**
 * Appends the given value to the given list and returns the same list.
 * <p>
 * The given list is modified in place.
 *
 * @param target the list to modify
 * @param value  the value to append
 * @return the given list itself
 */
public @Nonnull List<String> append(@Nonnull List<String> target, @Nonnull String value) {
    target.add(value);
    return target;
}
```

### 5.2 Javadoc content

Public Javadoc is concise and clear. It may span several paragraphs and follows the Java API documentation style.
Describe what a type or member is, not one particular use of it. A `XxxKit` describes itself as utilities for `Xxx`,
not for one container it happens to accept, and preconditions of a type belong in that type's Javadoc rather than in
its utility class.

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

### 5.3 Document every public and protected member

Every public and protected member has Javadoc, either written directly or inherited from an overridden declaration;
only the depth varies. An obvious method needs one sentence, a non-obvious contract needs all the details. An
overriding method whose contract is unchanged may rely on the inherited Javadoc or use `{@inheritDoc}` instead of
repeating the description.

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

### 5.4 Javadoc format

Javadoc comments are always multiline: the opening `/**` and the closing `*/` each occupy their own line. Do not write
a one-line `/** ... */` comment.

```java
/**
 * Returns the name.
 */
```

Separate paragraphs with `<p>`. Refer to a type with `{@link Type}` in prose, not plain text, so that renaming the type
updates the documentation as well. Use the type's simple name in the link and import it when it is not in the same
package, instead of writing its fully-qualified name.

```java
import java.util.List;

/**
 * Returns a new {@link List} containing the values.
 */
```

Do not write the qualified name in the link: `{@link java.util.List}`.

Do not put `a` or `an` directly before a link, because the article depends on the class name: write
`a new {@link Foo}` when a new instance is created, and `an instance of {@link Foo}` otherwise.

Javadoc link targets must be visible to the documented API. Do not link a private field, method or other inaccessible
implementation detail from public or protected Javadoc; link to the public type or member that exposes the behaviour
instead, or write the implementation detail in prose or `{@code name}` when it is not part of the contract.

```java
// use a visible API target
/**
 * Formats the value using {@link FooFormatter#defaultFormatter()}.
 */

// avoid linking to a private helper
/**
 * Formats the value using {@link #defaultFormatter}.
 */
```

Use tags as needed: `@param`, `@return`, `@throws`, `@implNote`, `@see`. Put block tags after the description, separated
by a blank Javadoc line. Public types carry `@author sunqian`.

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
public @Nonnull String get(@Nonnull String key) throws IllegalArgumentException;
```

### 5.5 Package documentation

Every package has a `package-info.java` that briefly states the package's purpose and scope, lists or groups its main
types, and explains the groups that need it in short sections, typically introduced by an `<h2>` heading. It
describes the package as a whole rather than repeating the Javadoc of each member.

When a group provides functionality that is uncommon in the community or whose use is not self-explanatory, include a
short code example in that group's section. A package whose purpose and usage are obvious needs no forced example.

Package documentation follows 5.6: adding, removing or renaming a type, changing the package's purpose, or changing
behavior illustrated by an example updates its `package-info.java` in the same change.

```java
/**
 * Text utilities: helpers for common string operations, such as joining, splitting and padding.
 * <p>
 * The package contains:
 * <ul>
 *     <li>joining and splitting: {@link FooKit};</li>
 *     <li>padding: {@link BarKit}.</li>
 * </ul>
 *
 * <h2>Joining and splitting</h2>
 * <p>
 * {@link FooKit} joins a sequence of values with a delimiter and splits the result back into parts.
 *
 * <pre>{@code
 * String line = FooKit.join(Arrays.asList("a", "b", "c"), ",");
 * List<String> parts = FooKit.split(line, ",");
 * }</pre>
 *
 * <h2>Padding</h2>
 * <p>
 * {@link BarKit} pads text to a fixed width, such as aligning columns.
 *
 * <pre>{@code
 * String padded = BarKit.pad("value", 8);
 * }</pre>
 *
 * @author sunqian
 */
package space.sunqian.fj.text;
```

### 5.6 Keep documentation current

Every comment, Javadoc sentence, example and document describes the code that actually exists. When a change
invalidates any of them — an old name, a removed behavior, a changed precondition, or an example that no longer
compiles or produces the shown result — update it in the same change. A stale comment or example is a defect, not a
follow-up item.
