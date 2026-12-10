/**
 * Meta-annotations that define type qualifiers: how a qualifier is declared, renamed, used as a default, and
 * validated.
 * <p>
 * Types:
 * <ul>
 *     <li>{@link TypeQualifier}: marks an annotation as a type qualifier;</li>
 *     <li>{@link TypeQualifierNickname}: marks an annotation as a nickname of another qualifier;</li>
 *     <li>{@link TypeQualifierDefault}: sets a qualifier as the default of a package, type, method or constructor;</li>
 *     <li>{@link TypeQualifierValidator}: validates a constant value against a qualifier;</li>
 *     <li>{@link When}: where the possible values of a qualifier sit between always and never.</li>
 * </ul>
 * <p>
 * A qualifier declares itself with {@link TypeQualifier}, such as:
 *
 * <pre>{@code
 * @TypeQualifier
 * public @interface Nonnull {
 * }
 * }</pre>
 *
 * @author sunqian
 */
package javax.annotation.meta;
