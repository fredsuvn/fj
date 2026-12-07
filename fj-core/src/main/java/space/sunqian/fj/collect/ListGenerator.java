package space.sunqian.fj.collect;

import space.sunqian.annotation.Nonnull;

import java.util.List;
import java.util.function.IntFunction;

/**
 * Creates a new {@link List} with a given initial capacity.
 *
 * @param <T> the type of elements

 * @author sunqian
 */
@FunctionalInterface
public interface ListGenerator<T> extends IntFunction<List<T>> {

    /**
     * Returns a new list with the given initial capacity.
     *
     * @param capacity the initial capacity of the list
     * @return a new list with the given initial capacity
     */
    @Override
    @Nonnull
    List<T> apply(int capacity);

    /**
     * Returns a new list with the given initial capacity.
     *
     * @param capacity the initial capacity of the list
     * @return a new list with the given initial capacity
     */
    default @Nonnull List<T> generate(int capacity) {
        return apply(capacity);
    }
}