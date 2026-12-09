/**
 * Annotations that document API contracts which the compiler cannot check: nullness, immutability, thread-safety,
 * parameter semantics, and API visibility.
 *
 * <h2>Nullness</h2>
 * <p>
 * {@link Nonnull} and {@link Nullable} declare the nullness of a value:
 *
 * <pre>{@code
 * public void greet(@Nonnull String name, @Nullable String title) {
 *     System.out.println(title == null ? name : title + " " + name);
 * }
 * }</pre>
 * <p>
 * Annotating every member quickly becomes noisy. {@link NonnullByDefault} and {@link NullableByDefault} set a default
 * for a whole package, type, method, or constructor instead, so only the exceptions need to be annotated:
 *
 * <pre>{@code
 * // package-info.java
 * @NonnullByDefault
 * package com.example.model;
 * }</pre>
 *
 * <pre>{@code
 * @NonnullByDefault
 * public class User {
 *
 *     private final String name;              // non-null by default
 *
 *     @Nullable
 *     private final String nickname;          // the only nullable member
 * }
 * }</pre>
 *
 * <h2>Immutability and thread-safety</h2>
 * <p>
 * {@link Immutable} declares that a type's observable state never changes after construction; {@link ThreadSafe}
 * declares that concurrent calls need no synchronization by the caller. Both are documentation-level promises, not
 * runtime enforcement:
 *
 * <pre>{@code
 * @Immutable
 * public final class Money {
 *
 *     private final long cents;
 * }
 *
 * @ThreadSafe
 * public class Cache {
 *
 *     public synchronized void put(String key, Object value) {
 *         // ...
 *     }
 * }
 * }</pre>
 * <p>
 * {@link Unmodifiable} is weaker: the annotated element cannot be modified through this reference, but its content may
 * still change through another reference or another thread. Use {@link Immutable} only when every instance is truly
 * immutable, and {@link Unmodifiable} for a view that rejects modification.
 *
 * <h2>Parameter semantics</h2>
 * <p>
 * Java passes references by value, so a method can never replace a caller's argument, but it can modify the object the
 * argument refers to. {@link OutParam} warns about exactly that, while {@link RetainedParam} warns that the method
 * keeps the object after returning:
 *
 * <pre>{@code
 * // The caller's list is modified.
 * public void fill(@OutParam List<String> target) {
 *     target.add("value");
 * }
 *
 * // The caller must not modify the array after this call.
 * public void register(@RetainedParam Object[] elements) {
 *     this.elements = elements;
 * }
 * }</pre>
 *
 * <h2>API visibility and caching</h2>
 * <p>
 * {@link Internal} marks API that is not part of the public contract and may change without notice.
 * {@link CachedResult} marks a method whose result the implementation already caches, so callers need not cache it
 * again.
 *
 * <h2>Relationship with JSR-305</h2>
 * <p>
 * This package builds on the JSR-305 annotations shipped in {@code javax.annotation}: {@link Nonnull} and
 * {@link Nullable} are type qualifier nicknames for {@code javax.annotation.Nonnull}, and {@link NonnullByDefault} and
 * {@link NullableByDefault} use {@code javax.annotation.meta.TypeQualifierDefault}. Tools that understand JSR-305
 * therefore treat these annotations as their JSR-305 counterparts.
 *
 * @author sunqian
 */
package space.sunqian.annotation;
