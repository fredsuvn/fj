package space.sunqian.fj.collect;

import space.sunqian.annotation.Nonnull;

import java.util.List;
import java.util.function.IntFunction;

/**
 * Creates a new {@link List}. The capacity is a hint for the initial capacity; list types without capacity ignore it.
 *
 * @param <T> the type of elements
 * @author sunqian
 */
@FunctionalInterface
public interface ListGenerator<T> extends IntFunction<List<T>> {

    /**
     * Returns a new list with the given initial capacity where supported.
     *
     * @param capacity the requested initial capacity of the list
     * @return a new list with the requested initial capacity where supported
     */
    @Override
    @Nonnull
    List<T> apply(int capacity);

    /**
     * Returns a new list with the given initial capacity where supported.
     *
     * @param capacity the requested initial capacity of the list
     * @return a new list with the requested initial capacity where supported
     */
    default @Nonnull List<T> generate(int capacity) {
        return apply(capacity);
    }
}
