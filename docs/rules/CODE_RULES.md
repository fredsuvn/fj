# Code Rules

Rules for writing production code in this project.

## 1. API design and naming

These rules govern project-owned code. Imported code, such as the `fj-asm` module, is not governed by these rules; it
belongs to its originating library.

The rules apply to all project-owned code, not only the public API. Non-public types and members may omit the contract
description from public-facing Javadoc because they are not part of the documented API; all other requirements —
naming, nullness, annotations, exceptions, formatting and concurrency — apply to them as they do to public code.

Each code example illustrates only the rule it accompanies and omits other required details. The examples are not
complete declarations or templates; the other rules still apply to real code.

### 1.1 Packages and utility classes

Library API packages are `space.sunqian.fj.<package>`. Project-internal code lives under `internal.<package>` and is
not library API.

A utility class is `final`, exposes only static methods and constants, and has a private constructor. The private
constructor is declared last. A class that only holds constants is a constants class, not a utility class.

Public utility classes in the library API carry the `XxxKit` suffix. Other library utility classes are package-private
or public with `@Internal`. Utility classes in the `internal` module are project-internal: they may be public without
the `Kit` suffix or `@Internal`, such as `IOTester`. `Fj` is the library facade and `FjLoader` is its loader;
`FjInternal` is the entry facade of the `internal` module and `FjTester` is the entry facade of its `test` package.
These are entry, facade or loader types, not `Kit` utilities; `FjLoader` carries `@Internal`.

```java
package space.sunqian.fj.foo;

public final class FooKit {

    public static void run() {
    }

    private FooKit() {
    }
}
```

Shared package-private utility methods and constants normally go in a related `XxxKit` when that Kit owns the same
domain. When no related Kit exists, the default holder is a package-private `final` `XxxHelper` class with only static
members and a private constructor.

The name `XxxHelper` is a default, not a requirement. When the methods and constants are closely related and clearly
form a cohesive role of their own, they may be grouped under a name that states that role, such as `IOChecker` for IO
checks, even when a related Kit exists. This exception affects only the choice and name of the helper class: it remains
package-private and `final`, has only static members and a private constructor, and holds shared internal helpers only.
Such a class does not replace `XxxBack`, `XxxImpls` or `XxxAdapters` (see §1.2), and a helper used by only one class
stays private in that class or its backing class.

### 1.2 Interfaces and implementations

When an abstraction needs polymorphic or replaceable implementations, expose an interface. An interface may offer
default implementations through its own static factory methods. In Java 8 an interface cannot hide those
implementations: it has no private members, and its nested types are implicitly public. When the default
implementations must stay out of the public API, the standard placement is a package-private `XxxBack` class holding
private implementation classes and any other non-public code that backs the interface. Static factory methods on the
interface delegate directly to `XxxBack`; the interface carries no creation logic of its own. The `Back` suffix marks
this interface-backing role. Other package-private placement is acceptable when it keeps implementation details out
of the public API.

An `XxxBack` is needed only when an interface's own default implementations or non-public supporting code need a
package-private home. An interface without such code, or whose implementations are better placed elsewhere, needs no
`XxxBack`. An implementation may instead live in another suitable `XxxBack` or in a package-private implementation
group, such as `XxxImpls` for a group of implementations or `XxxAdapters` for a group of adapters, named after its role.
`XxxBack` is not a requirement for every implementation of the interface. Put shared skeleton code in an
`AbstractXxx` class. A non-public `AbstractXxx` class used for internal implementation does not need to be declared
in a separate file; it may be declared inside `XxxBack`.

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

A very simple implementation, such as a method reference or a single lambda expression, may be returned directly from
a factory without an `XxxBack` class:

```java
public interface Foo<K, V> {

    static <K, V> @Nonnull Foo<K, V> of(@Nonnull Map<K, V> map) {
        return map::computeIfAbsent;
    }

    V get(K key, Function<? super K, ? extends V> loader);
}
```

An interface returned by another interface's factory needs no `XxxBack` of its own; its implementation may live in
the backing class of the interface that owns or creates it. In this example, `FooBack` holds the implementations of
both `Foo` and `SubFoo`, and no `SubFooBack` is needed:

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

For example, an implementation group that holds implementations directly:

```java
final class FooImpls {

    static @Nonnull FooInputStream from(@Nonnull byte[] data) {
        return new ByteArrayFooInputStream(data);
    }

    private FooImpls() {
    }
}
```

### 1.3 Behavioral naming

A name states what the type, method or variable actually does. It follows the role the element plays: not a role the
element was once planned for, not the way it currently happens to be implemented, and not the single caller that uses
it. A name that contradicts the behavior costs every reader a look at the body to find out what it means, and it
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

### 1.4 Hard-coded names and values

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

### 1.5 Factory names and toString format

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

### 1.6 Typed result APIs

When an API produces a value according to a type specified by the caller — whether it converts, parses, deserializes,
looks up or creates the value — express that type with `Class<T>` for a non-generic type or `TypeRef<T>` when generic
information matters. Keep `T` in the result type, directly or as a type argument of a typed result such as `List<T>`.
Do not expose a raw `Type` overload for the same typed operation: `Type` carries no compile-time type argument, so an
overload that promises `T` must rely on an unchecked cast.

Raw `Type` is appropriate for low-level operations that inherently inspect, resolve or handle arbitrary runtime type
information, such as converter SPIs, backing classes and reflection utilities. Those operations may return `Object` or
type metadata instead of a claimed compile-time `T`.

```java
// T is List<String>; the generic result is preserved
List<String> names = parser.parse(json, new TypeRef<List<String>>() {});

// T is User; Class<T> is sufficient for a non-generic type
User user = parser.parse(json, User.class);

// Low-level: sourceType and targetType are Type values; the result is Object
Object value = converter.convert(source, sourceType, targetType);
```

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

## 2. Annotations and contracts

### 2.1 Annotation contracts

Contract annotations state properties of their targets that would otherwise need a sentence in the Javadoc. An
annotation on a type or a member is a contract. Callers, tools and implementations rely on it unconditionally, so an
implementation that cannot honor it is a bug, not a reason to drop the annotation. An annotation on an interface or
a method binds every implementation and every override.

```java
@ThreadSafe
public interface Listener {

    @CachedResult
    @Nonnull Event lastEvent();
}
```

When the contract holds only under a precondition, the precondition is part of the contract and is documented with the
member.

```java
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

Semantic annotations — `@Nonnull`, `@Nullable`, `@Immutable`, `@Unmodifiable`, `@ThreadSafe`, `@RetainedParam`,
`@OutParam` and `@CachedResult` — describe implementations' contracts, not their visibility. Apply each annotation to
every declaration that satisfies its contract, including package-private and private members, unless the rule for
that annotation allows omission. For example, when a public declaration annotated with `@CachedResult` delegates to an
internal factory, that factory carries `@CachedResult` too; do not keep semantic annotations only on the public API.

### 2.2 Annotation placement and order

Place a type-use annotation on the type — before the return type and before each parameter type — not on the method
declaration. An annotation on its own line above a member without an access modifier — a package-private method, or an
interface method without an explicit `public` — is allowed, because that is how IDEs format such a declaration. Type
arguments carry the annotation in place: `List<@Nonnull String>`, `Function<? super @Nonnull K, ? extends V>`.

```java
// preferred
public @Nonnull String nameOf(@Nonnull Foo foo);

public static void fill(@Nonnull List<@Nonnull String> values);

// avoid
@Nonnull
public String nameOf(@Nonnull Foo foo);
```

When annotations are stacked, the more specific one goes last: the closer an annotation is to the method declaration,
the lower it sits. `@Override` comes after `@SuppressWarnings`.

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

### 2.3 Nullness

Nullness is determined separately for each type position. There are three cases: the value must not be null
(`@Nonnull`), null is legal (`@Nullable`), or the member does not determine nullness and the position is left
unannotated. This applies to parameters, return values and type arguments: `@Nonnull List<@Nonnull String>` declares
both the list and its elements non-null.

`@Nonnull` declares that the annotated value must not be null. Passing null to a parameter annotated `@Nonnull` violates
the parameter's precondition, and a method whose return type is annotated `@Nonnull` must not return null. A value
annotated as non-null needs no null check.

```java
public @Nonnull String nameOf(@Nonnull Foo foo);

static int lengthOf(@Nonnull String value) {
    return value.length();
}
```

`@Nullable` declares that the annotated value may be null: null is a legal value. A caller must handle a nullable
result, and a method must accept null for a nullable parameter.

```java
public @Nullable String find(@Nonnull String key) {
    ...
}
```

When the member does not determine a position's nullness, no annotation is used. The nullness depends on the context:
on the caller, or on a parameter. The element type of `List<T>` and the result type `R` of `Function<T, R>` are the
typical cases. Handle it per use case and document what the nullness depends on.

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

### 2.4 Immutability

Annotate `@Immutable` only when every instance is immutable — a type with a mutable subclass cannot carry it.

```java
@Immutable
public final class Money {

    private final long cents;
}
```

An interface or an abstract class may carry it as well: it then promises that every implementation is immutable, the
Javadoc states the promise, and every implementation in this library satisfies it.

```java
@Immutable
public interface Point {

    int x();

    int y();
}
```

Use `@Unmodifiable` when the object cannot be modified through this reference while its content may still change, as
with a view backed by mutable data.

```java
// Not modifiable through the returned reference, but the backing list may still change.
public @Unmodifiable List<@Nonnull String> names() {
    return Collections.unmodifiableList(names);
}
```

### 2.5 Thread safety

`@ThreadSafe` on a type declares that concurrent calls need no synchronization by the caller; on an interface it
requires every implementation to be thread-safe. An implementation of an annotated interface inherits that contract
and need not repeat the annotation. A type that does not inherit the contract annotates itself when it claims thread
safety, describing its own state.

```java
@ThreadSafe
public interface Foo {

    void put(@Nonnull String key, @Nonnull String value);
}
```

A static method that is stateless, or accesses only thread-safe state, needs no `@ThreadSafe` annotation. A static
method backed by mutable static state must carry the annotation when it is safe for concurrent use.

```java
public static void run() {
}
```

### 2.6 Retained parameters

`@RetainedParam` marks a parameter whose referenced object the method retains after the call: the method stores a
reference to the parameter object in state that outlives the call, such as a field or returned wrapper. The caller must
not assume the method copied the object, and modifying the object afterwards may affect the method's behavior or
result. Returning the parameter itself does not by itself retain it, and objects merely reachable through the parameter
are not retained with it.

`@RetainedParam` is a concise supplement to the Javadoc. When retention is obvious to a caller from the method name or
established API semantics — for example, `wrap` or `as...` for a backed view, or `HashMap.put` for a stored entry —
prefer letting the name and Javadoc state the contract without the annotation; this keeps the code simpler and
reserves the annotation for cases where it adds information. When retention is not obvious, as for `buildList`, prefer
the annotation. Avoid redundant annotation and prose. Because obviousness is a judgment, this preference guides
reviewers rather than imposing a mechanical check. Do not annotate a method whose Javadoc states that it copies the
parameter. The annotation states only that a reference is retained; when the consequences of that retention are not
implied by the fact, the Javadoc still describes them. The absence of the annotation does not promise that the
parameter is not retained.

```java
// The brief Javadoc does not say whether the array is copied or retained, so the annotation supplies that fact.
/**
 * Builds a list from the given array.
 */
public static <T> @Nonnull List<T> buildList(T @Nonnull @RetainedParam [] array) {
    ...
}
```

```java
// The Javadoc already states that the returned list is backed by the array and how changes propagate.
/**
 * Returns a list backed by the given array. Changes to the array are visible in the list, and vice versa.
 */
public static <T> @Nonnull List<T> asList(T @Nonnull [] array) {
    ...
}
```

### 2.7 Modified parameters

`@OutParam` marks a parameter whose referenced object the method may modify. When the modification is an expected
consequence of the operation the method performs on that object — for example, consuming a `ByteBuffer`, advancing a
`Random`, or setting values on a builder — prefer letting the method name, operation and Javadoc convey that effect
without the annotation. When the method may modify a parameter in a way its stated operation does not imply, such as
`resolve(map)` replacing the map's values, prefer the annotation. Avoid redundant annotation and prose. Because
obviousness is a judgment, this preference guides reviewers rather than imposing a mechanical check. Do not annotate a
parameter the contract promises not to modify. The annotation states only that modification is possible; when the
conditions or consequences are not implied by the operation, the Javadoc still explains them. The absence of the
annotation does not promise that the parameter is not modified. Reassigning the parameter variable itself does not
modify the referenced object.

```java
// The name does not imply that resolve replaces the map's values, so the annotation flags that modification.
/**
 * Resolves each value in the given map, replacing it with the resolved value.
 */
public static void resolve(@Nonnull @OutParam Map<@Nonnull String, Object> map) {
    ...
}
```

```java
// The method consumes the buffer and advances its position; the Javadoc states that effect.
/**
 * Writes the remaining bytes of the given buffer, advancing it to its limit.
 */
public void writeBuffer(@Nonnull ByteBuffer src) {
    ...
}
```

### 2.8 Cached return values

`@CachedResult` marks a method whose return value may be a previously returned cached instance rather than a new
instance, so the caller need not cache it again. It does not apply to a method that always returns the same singleton or
always returns a new instance.

```java
private @Nullable String name;

// The first call caches the result; later calls return the cached instance.
@CachedResult
public @Nonnull String name() {
    if (name == null) {
        name = createName();
    }
    return name;
}
```

### 2.9 Internal API

Mark public or protected library API outside the public contract with `@Internal`: it may change or disappear without
notice. A Javadoc sentence does not replace the annotation. Package-private and private declarations need no
`@Internal` because their visibility already marks them as implementation details. Types in the `internal` module are
project-internal, not library API; their package marks them as internal and they need no `@Internal`.

```java
@Internal
public final class FooLoader {
}
```

## 3. Comments and Javadoc

### 3.1 Comment and Javadoc accuracy

Every comment and Javadoc must accurately describe the implementation it accompanies. When a method or type has
behavior that is not obvious from its name or signature, or has effects beyond returning a value — such as mutating
the receiver or arguments, retaining references, performing I/O, changing state, blocking, sharing returned content,
or imposing ordering or preconditions — the behavior is stated explicitly in the Javadoc or by a semantic annotation
whose contract expresses it. For example, `@RetainedParam` can state retention in place of a sentence; §2.6 defines
when to use the annotation and what the Javadoc must still explain. Do not describe behavior that is not
implemented, and do not omit behavior callers must rely on.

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

### 3.2 Javadoc content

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

### 3.3 Public and protected documentation

Every public and protected type and member has Javadoc, either written directly or inherited from an overridden
declaration; only the depth varies. An obvious method needs one sentence, a non-obvious contract needs all the
details. An overriding method whose contract is unchanged may rely on the inherited Javadoc or use `{@inheritDoc}`
instead of repeating the description.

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

### 3.4 Javadoc format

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
implementation detail from public or protected Javadoc; link to the public type or member that exposes the behavior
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

### 3.5 Package documentation

Every package has a `package-info.java` that briefly states the package's purpose and scope, lists or groups its main
types, and explains the groups that need it in short sections, typically introduced by an `<h2>` heading. It
describes the package as a whole rather than repeating the Javadoc of each member.

When a group provides functionality that is uncommon in the community or whose use is not self-explanatory, include a
short code example in that group's section. A package whose purpose and usage are obvious needs no forced example.

Adding, removing or renaming a type, changing the package's purpose, or changing behavior illustrated by an example
updates the package documentation in the same change.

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

### 3.6 Current documentation

Every comment, Javadoc sentence, example and document describes the code that actually exists. When a change
invalidates any of them — an old name, a removed behavior, a changed precondition, or an example that no longer
compiles or produces the shown result — update it in the same change. A stale comment or example is a defect, not a
follow-up item.

## 4. Use of library low-level interfaces

### 4.1 Lock selection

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

## 5. Exceptions

### 5.1 Exception types and declarations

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

### 5.2 Precondition violations

A caller violating a documented parameter precondition — passing {@code null} where `@Nonnull` is required, a
read-only buffer where a writable one is required, or an out-of-range value — may trigger an unexpected unchecked
exception. Such an exception is not part of the method contract: do not declare it in the `throws` clause or in an
`@throws` tag. Document the precondition instead; the caller owns it. An exception the method deliberately defines as
its validation contract is part of the contract and is declared and documented as an exception.

```java
/**
 * Fills the given byte buffer with the given bytes. The buffer must be writable and have at least
 * {@code data.length} bytes remaining.
 *
 * @param buffer the buffer to fill; must be writable and have enough remaining space
 * @param data   the bytes to write
 */
public static void fill(@Nonnull ByteBuffer buffer, byte @Nonnull [] data) {
    buffer.put(data);
}
```

Passing a read-only buffer raises `ReadOnlyBufferException`, which is not listed because the writable precondition is
documented instead. Likewise, passing {@code null} to a {@code @Nonnull} parameter may raise
{@link NullPointerException}; the method does not declare it because the caller has violated the nullness precondition.

## 6. Code style

### 6.1 Override and suppression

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

### 6.2 Formatting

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

### 6.3 Comment-delimited code groups

A run of related statements that should not be extracted into a method may go into a `{ ... }` block labeled by a
comment when a separate scope or phase improves readability; it is not required for every statement group. A long
method is split into phases separated by blank lines, each introduced by a one-line comment that states its intent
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
