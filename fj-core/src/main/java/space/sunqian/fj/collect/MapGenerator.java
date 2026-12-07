package space.sunqian.fj.collect;

import space.sunqian.annotation.Nonnull;

import java.util.Map;
import java.util.function.IntFunction;

/**
 * Creates a new {@link Map} with a given initial capacity.
 *
 * @param <K> the type of keys
 * @param <V> the type of values
 * @author sunqian
 */
@FunctionalInterface
public interface MapGenerator<K, V> extends IntFunction<Map<K, V>> {

    /**
     * Returns a new map with the given initial capacity.
     *
     * @param capacity the initial capacity of the map
     * @return a new map with the given initial capacity
     */
    @Override
    @Nonnull
    Map<K, V> apply(int capacity);

    /**
     * Returns a new map with the given initial capacity.
     *
     * @param capacity the initial capacity of the map
     * @return a new map with the given initial capacity
     */
    default @Nonnull Map<K, V> generate(int capacity) {
        return apply(capacity);
    }
}
