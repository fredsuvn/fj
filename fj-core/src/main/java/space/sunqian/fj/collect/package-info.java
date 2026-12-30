/**
 * Utilities and types for arrays, collections and streams, including collection extension wrappers.
 * <pre>{@code
 * Set<String> names = SetKit.toSet("a", "b");
 * }</pre>
 * <p>
 * Utilities:
 * <ul>
 *     <li>{@link CollectKit}: conversions between iterables, iterators and enumerations;</li>
 *     <li>{@link ListKit}: list conversion and composite list views;</li>
 *     <li>{@link SetKit}: set conversion;</li>
 *     <li>{@link MapKit}: map conversion and chain resolution;</li>
 *     <li>{@link ArrayKit}: array creation, search and conversion, and array-backed list views;</li>
 *     <li>{@link StreamKit}: streams over arrays and iterables, and suppliers over streams.</li>
 * </ul>
 * Interfaces:
 * <ul>
 *     <li>{@link ArrayOps}: uniform element access to an array;</li>
 *     <li>{@link MapEx}: map wrapper with typed value access and conversion methods;</li>
 *     <li>{@link ListEx}: list wrapper with typed value access and conversion methods.</li>
 * </ul>
 * Exceptions:
 * <ul>
 *     <li>{@link CollectionException}: exception for collection generation operations.</li>
 * </ul>
 * Subpackages:
 * <ul>
 *     <li>{@link space.sunqian.fj.collect.generators}: generators for maps, lists and sets.</li>
 * </ul>
 *
 * <h2>Typed collection wrappers</h2>
 * <p>
 * {@link MapEx} and {@link ListEx} wrap existing maps and lists as live views and convert stored values on access:
 *
 * <pre>{@code
 * MapEx<String, Object> data = MapEx.wrap(MapKit.toMap("port", "8080"));
 * int port = data.getInt("port");
 * ListEx<Object> values = ListEx.wrap(Arrays.asList("1", "2"));
 * int first = values.getInt(0);
 * }</pre>
 *
 * @author sunqian
 */
package space.sunqian.fj.collect;
