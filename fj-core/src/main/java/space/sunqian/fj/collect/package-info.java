/**
 * Utilities and types for arrays, collections and streams, such as array conversion, collection factories and array
 * slices.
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
 *     <li>{@link ArrayOperator}: uniform element access to an array;</li>
 *     <li>{@link ArraySlice}: a view of an array;</li>
 *     <li>{@link ListGenerator}: creates a list with a given initial capacity;</li>
 *     <li>{@link SetGenerator}: creates a set with a given initial capacity;</li>
 *     <li>{@link MapGenerator}: creates a map with a given initial capacity.</li>
 * </ul>
 * Array slice implementations:
 * <ul>
 *     <li>{@link BooleanArraySlice}: for {@code boolean[]};</li>
 *     <li>{@link ByteArraySlice}: for {@code byte[]};</li>
 *     <li>{@link CharArraySlice}: for {@code char[]};</li>
 *     <li>{@link ShortArraySlice}: for {@code short[]};</li>
 *     <li>{@link IntArraySlice}: for {@code int[]};</li>
 *     <li>{@link LongArraySlice}: for {@code long[]};</li>
 *     <li>{@link FloatArraySlice}: for {@code float[]};</li>
 *     <li>{@link DoubleArraySlice}: for {@code double[]};</li>
 *     <li>{@link ObjectArraySlice}: for {@code T[]}.</li>
 * </ul>
 *
 * @author sunqian
 */
package space.sunqian.fj.collect;
