package space.sunqian.fj.collect;

import space.sunqian.annotation.Nonnull;

import java.util.Set;
import java.util.function.IntFunction;

/**
 * Creates a new {@link Set} with a given initial capacity.
 *
 * @param <T> the type of elements

 * @author sunqian
 */
@FunctionalInterface
public interface SetGenerator<T> extends IntFunction<Set<T>> {

    /**
     * Returns a new set with the given initial capacity.
     *
     * @param capacity the initial capacity of the set
     * @return a new set with the given initial capacity
     */
    @Override
    @Nonnull
    Set<T> apply(int capacity);

    /**
     * Returns a new set with the given initial capacity.
     *
     * @param capacity the initial capacity of the set
     * @return a new set with the given initial capacity
     */
    default @Nonnull Set<T> generate(int capacity) {
        return apply(capacity);
    }
}