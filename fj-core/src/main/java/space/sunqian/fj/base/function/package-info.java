/**
 * Additional functional interfaces: indexed and range variants of standard functions, and callables that may throw
 * checked exceptions.
 * <p>
 * Indexed and range variants of the interfaces in {@link java.util.function}:
 *
 * <h2>Functions</h2>
 * <ul>
 *     <li>{@link IndexedFunction}</li>
 *     <li>{@link IndexedIntFunction}</li>
 *     <li>{@link IndexedLongFunction}</li>
 *     <li>{@link IndexedDoubleFunction}</li>
 *     <li>{@link RangeFunction}</li>
 *     <li>{@link LongRangeFunction}</li>
 * </ul>
 *
 * <h2>Consumers</h2>
 * <ul>
 *     <li>{@link IndexedConsumer}</li>
 *     <li>{@link IndexedIntConsumer}</li>
 *     <li>{@link IndexedLongConsumer}</li>
 *     <li>{@link IndexedDoubleConsumer}</li>
 * </ul>
 *
 * <h2>Predicates</h2>
 * <ul>
 *     <li>{@link IndexedPredicate}</li>
 *     <li>{@link IndexedIntPredicate}</li>
 *     <li>{@link IndexedLongPredicate}</li>
 *     <li>{@link IndexedDoublePredicate}</li>
 * </ul>
 *
 * <h2>Runnables and callables</h2>
 * <p>
 * Runnables and callables that may throw checked exceptions or return a primitive result:
 * <ul>
 *     <li>{@link CheckedRunnable}</li>
 *     <li>{@link BooleanCallable}</li>
 *     <li>{@link IntCallable}</li>
 *     <li>{@link LongCallable}</li>
 *     <li>{@link DoubleCallable}</li>
 * </ul>
 *
 * <p>
 * For example, an indexed function receives the element index together with the element:
 *
 * <pre>{@code
 * IndexedFunction<String, Integer> length = (index, value) -> index + value.length();
 * int result = length.apply(1, "abc");
 * }</pre>
 *
 * @author sunqian
 */
package space.sunqian.fj.base.function;
