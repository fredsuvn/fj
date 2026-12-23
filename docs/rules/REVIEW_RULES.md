# Review Rules

Rules for reviewing changes in this project.

## 1. Conformance

### 1.1 Standards

Every reviewed file conforms to the standards of this project. A new standard joins this list when the project adopts
it.

```text
CODE_RULES       production code
TEST_RULES       tests
ACCEPTANCE_RULES acceptance workflow
```

## 2. Review content

The following are the key items to review, not an exhaustive list.

### 2.1 Comments

A comment describes what the code actually does. A comment that promises a contract the code does not implement is a
defect, not a wording problem. Its wording is grammatical, uses the professional term for the concept, and follows the
convention of the domain.

```java
// defect: the Javadoc promises closing, the stream is never closed.
/**
 * Copies the given stream to the given target and closes the stream.
 */
public void copyTo(@Nonnull InputStream src, @Nonnull Path target) throws IOException {
    Files.copy(src, target);
}
```

```java
// defect: "recieve" is misspelled, and "do the copy" is not the term this domain uses.
/**
 * Recieve the bytes and do the copy to the given target.
 */
public void copyTo(@Nonnull InputStream src, @Nonnull Path target) {
    ...
}
```

### 2.2 Naming

A name describes what the type, method or variable actually does. A name that promises behaviour the code does not
implement is a defect, not a wording problem: the caller reads the name and calls it expecting that behaviour. Name the
element after the role it actually plays, and rename it as part of the fix.

```java
// defect: the interface is named for reading, but every method writes.
public interface Reader {

    void write(byte @Nonnull [] data);
}
```

```java
// named for the role it plays
public interface Writer {

    void write(byte @Nonnull [] data);
}
```

### 2.3 Annotations

An annotation is a promise about the annotated element: the implementation keeps it, and a precondition it implies is
documented with the member.

```java
// defect: unsynchronized state behind @ThreadSafe.
@ThreadSafe
public final class Cache {

    private final Map<String, String> values = new HashMap<>();

    public void put(@Nonnull String key, @Nonnull String value) {
        values.put(key, value);
    }
}
```

### 2.4 package-info

The package documentation lists the types the package actually has and illustrates it with an example that still holds.

```java
// defect: BarKit was deleted, the package documentation still lists it.
/**
 * Types:
 * <ul>
 *     <li>{@link FooKit}</li>
 *     <li>{@link BarKit}</li>
 * </ul>
 */
package space.sunqian.fj.foo;
```

### 2.5 Boundaries

Empty input, null, out-of-range index, extreme value and overflow are checked, together with the error each one produces.

```java
// defect: an empty array throws ArrayIndexOutOfBoundsException, which the Javadoc does not mention.
public @Nonnull String first(@Nonnull String[] values) {
    return values[0];
}
```

### 2.6 Concurrency

A type shared between threads is checked for the safety its annotation claims: no unsynchronized mutable state, no
publication without a happens-before edge.

```java
// defect: count is incremented without synchronization or volatile.
@ThreadSafe
public final class Counter {

    private int count;

    public int next() {
        return count++;
    }
}
```

### 2.7 Resources

Every stream, channel, connection and process owned by the code under review is released on the success path and on the
failure path. If ownership is transferred to the caller, the contract states that transfer; the resource is released if
the operation fails before the transfer.

```java
// defect: an exception before close() leaks the stream.
public void write(@Nonnull Path path, byte @Nonnull [] data) throws IOException {
    OutputStream out = Files.newOutputStream(path);
    out.write(data);
    out.close();
}
```

### 2.8 Failure atomicity

Ask what remains when an operation fails halfway: nothing, a documented partial result, or an inconsistent state. A
transactional operation rolls back.

```java
// defect: a failure halfway leaves the earlier rows written, and the Javadoc does not say so.
public void save(@Nonnull List<@Nonnull String> rows) throws IOException {
    for (String row : rows) {
        append(row);
    }
}
```

### 2.9 Duplication and leftovers

Logic that expresses one contract and must change in lockstep must not be duplicated. Merely similar code that can
evolve independently is not, by itself, a defect. A class that has grown into a subsystem of its own, and code that is
dead or left over from an earlier name, are defects of the change.

```java
// defect: dead code kept as a comment.
// public static void main(String[] args) {
//     ...
// }
```

### 2.10 Tests

A test must fail when the behaviour is wrong. The expected value comes from the specification or an external fact, never
from the code under test, and no data is made up to let an assertion pass. A test narrowed to the input the
implementation happens to handle is the same defect: it passes while the behaviour outside that input is wrong.

```java
// defect: the expected value is the value the code under test just produced, so the assertion cannot fail.
@Test
public void testFormat() {
    String text = Foo.format(42);
    assertEquals(Foo.format(42), text);
}
```

```java
// defect: only the special case the implementation accepts is tested, so a wrong result elsewhere passes.
@Test
public void testJoin() {
    assertEquals("", TextKit.join(Collections.emptyList()));
}
```

## 3. Findings

### 3.1 Severity

Every finding has one of three levels. A documentation defect is graded by whether a caller relies on it: a wrong public
contract is a blocker, a stale package or project document is a should-fix, a wording problem is a nit. A defect is
graded by its level alone, whether the change introduced it or it already existed in the touched file.

An unresolved defect remains recorded and is reported again in later reviews until it is fixed. When to fix it, and in
which round, is decided as needed rather than prescribed by these rules.

```text
Blocker     The Javadoc promises closing; the code never closes the stream
Should-fix  Two copies of one range-invariant validation must be kept in sync
Nit         "recieve" in a comment
```

### 3.2 Report

Every finding states the same content, one row per finding: an id, the location, the problem, the basis, the severity and
the suggested fix. The basis is the standard that is violated or the failure the defect causes.

```text
F1 | Foo.java:42    | Javadoc promises closing; the stream is never closed | CODE_RULES | Blocker    | Close the stream, or fix the Javadoc
F2 | FooBack.java:17 | Two copies of one range-invariant check must change in lockstep | CODE_RULES | Should-fix | Extract one helper
```

### 3.3 No forced findings

An empty result is valid. When nothing is worth changing, the report says so, and no finding is invented to fill it.

```text
Good: No findings worth fixing.
Bad:  Three nits listed only to show that the review found something.
```
