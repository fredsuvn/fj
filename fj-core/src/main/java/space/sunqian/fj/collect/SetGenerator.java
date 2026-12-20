package space.sunqian.fj.collect;

import space.sunqian.annotation.Nonnull;

import java.util.Set;
import java.util.function.IntFunction;

/**
 * Creates a new {@link Set}. The capacity is a hint for the initial capacity; set types without capacity ignore it.
 *
 * @param <T> the type of elements
 * @author sunqian
 */
@FunctionalInterface
public interface SetGenerator<T> extends IntFunction<Set<T>> {

    /**
     * Returns a new set with the given initial capacity where supported.
     *
     * @param capacity the requested initial capacity of the set
     * @return a new set with the requested initial capacity where supported
     */
    @Override
    @Nonnull
    Set<T> apply(int capacity);

    /**
     * Returns a new set with the given initial capacity where supported.
     *
     * @param capacity the requested initial capacity of the set
     * @return a new set with the requested initial capacity where supported
     */
    default @Nonnull Set<T> generate(int capacity) {
        return apply(capacity);
    }
}
