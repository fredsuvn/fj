package space.sunqian.fj.collect;

import space.sunqian.annotation.Nonnull;

import java.util.Map;
import java.util.function.IntFunction;

/**
 * Creates a new {@link Map}. The capacity is a hint for the initial capacity; map types without capacity ignore it.
 *
 * @param <K> the type of keys
 * @param <V> the type of values
 * @author sunqian
 */
@FunctionalInterface
public interface MapGenerator<K, V> extends IntFunction<Map<K, V>> {

    /**
     * Returns a new map with the given initial capacity where supported.
     *
     * @param capacity the requested initial capacity of the map
     * @return a new map with the requested initial capacity where supported
     */
    @Override
    @Nonnull
    Map<K, V> apply(int capacity);

    /**
     * Returns a new map with the given initial capacity where supported.
     *
     * @param capacity the requested initial capacity of the map
     * @return a new map with the requested initial capacity where supported
     */
    default @Nonnull Map<K, V> generate(int capacity) {
        return apply(capacity);
    }
}
