package space.sunqian.fj.base.function;

/**
 * The {@code long} version of {@link RangeFunction}: an operation that accepts an object and a range, and returns the
 * part of the object within that range.
 * <p>
 * This is a functional interface whose functional method is {@link #apply(Object, long, long)}.
 *
 * @param <T> the type of the object to be sliced
 * @param <R> the type of the resulting part
 * @author sunqian
 */
@FunctionalInterface
public interface LongRangeFunction<T, R> {

    /**
     * Applies this function to the given object and range.
     *
     * @param t     the object to be sliced
     * @param start the start index, inclusive
     * @param end   the end index, exclusive
     * @return the part of the object within the range
     */
    R apply(T t, long start, long end);
}
