/**
 * The JSR-305 annotations bundled with this library, so that the annotations of this library build on a dependency-free
 * distribution. The types are the reference implementation of
 * <a href="https://jcp.org/en/jsr/detail?id=305">JSR-305</a> and are kept unchanged.
 * <p>
 * Types:
 * <ul>
 *     <li>{@link Nonnull}: the annotated element must not be null;</li>
 *     <li>{@link javax.annotation.concurrent.Immutable}, {@link javax.annotation.concurrent.ThreadSafe} and
 *     {@link javax.annotation.concurrent.NotThreadSafe}: the concurrency policy of a type;</li>
 *     <li>{@link javax.annotation.meta.TypeQualifier}, {@link javax.annotation.meta.TypeQualifierDefault},
 *     {@link javax.annotation.meta.TypeQualifierNickname}, {@link javax.annotation.meta.TypeQualifierValidator} and
 *     {@link javax.annotation.meta.When}: the meta-annotations a nullness annotation is built from.</li>
 * </ul>
 * <p>
 * A nickname pairs a qualifier with {@link javax.annotation.meta.TypeQualifierNickname}, such as:
 *
 * <pre>{@code
 * @Nonnull(when = When.MAYBE)
 * @TypeQualifierNickname
 * public @interface Nullable {
 * }
 * }</pre>
 *
 * @author sunqian
 */
package javax.annotation;
