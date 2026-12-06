/**
 * Common exceptions and throwable utilities, such as the root {@link FjRuntimeException} for unchecked failures and
 * {@link FjException} for checked ones.
 * <p>
 * Utilities:
 * <ul>
 *     <li>{@link ThrowKit}</li>
 * </ul>
 * Root exceptions:
 * <ul>
 *     <li>{@link FjException}: the root checked exception;</li>
 *     <li>{@link FjRuntimeException}: the root runtime exception.</li>
 * </ul>
 * Runtime exceptions:
 * <ul>
 *     <li>{@link AwaitingException}</li>
 *     <li>{@link WrappedException}</li>
 *     <li>{@link UnreachablePointException}</li>
 *     <li>{@link UnsupportedEnvException}</li>
 * </ul>
 * Unknown type exceptions:
 * <ul>
 *     <li>{@link UnknownTypeException}</li>
 *     <li>{@link UnknownArrayTypeException}</li>
 *     <li>{@link UnknownPrimitiveTypeException}</li>
 * </ul>
 *
 * @author sunqian
 */
package space.sunqian.fj.base.exception;
