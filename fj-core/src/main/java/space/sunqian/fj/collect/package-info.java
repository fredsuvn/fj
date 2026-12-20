/**
 * Utilities and types for arrays, collections and streams, such as array conversion, collection factories and
 * array-backed list views.
 * <pre>{@code
 * Set<String> names = SetKit.toSet("a", "b");
 * }</pre>
 * <p>
 * Utilities:
 * <ul>
 *     <li>{@link CollectKit}: conversions between iterables, iterators and enumerations;</li>
 *     <li>{@link ListKit}: list creation and conversion;</li>
 *     <li>{@link SetKit}: set creation;</li>
 *     <li>{@link MapKit}: map creation and chain resolution;</li>
 *     <li>{@link ArrayKit}: array creation, search and conversion, and array-backed list views;</li>
 *     <li>{@link StreamKit}: streams over arrays and iterables, and suppliers over streams.</li>
 * </ul>
 * Interfaces:
 * <ul>
 *     <li>{@link ArrayOps}: uniform element access to an array;</li>
 *     <li>{@link ListGenerator}: creates a list, using the given capacity where supported;</li>
 *     <li>{@link SetGenerator}: creates a set, using the given capacity where supported;</li>
 *     <li>{@link MapGenerator}: creates a map, using the given capacity where supported.</li>
 * </ul>
 *
 * @author sunqian
 */
package space.sunqian.fj.collect;

