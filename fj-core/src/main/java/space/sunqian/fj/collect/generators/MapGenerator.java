package space.sunqian.fj.collect.generators;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.fj.collect.CollectionException;

import java.lang.reflect.Type;
import java.util.Map;

/**
 * Generates a new {@link Map} instance for the specified {@link Type}.
 * <p>
 * Preset map types use built-in factories and respect the initial capacity where the map type supports it. Other
 * concrete public map classes are instantiated through their public no-argument constructor, or through their public
 * single-{@code int} constructor when {@link CapacityMode#INT_CONSTRUCTOR} is specified.
 *
 * @author sunqian
 */
public interface MapGenerator {

    /**
     * Returns the default {@link MapGenerator}.
     *
     * @return the default map generator
     */
    static @Nonnull MapGenerator defaultGenerator() {
        return MapGeneratorBack.DEFAULT;
    }

    /**
     * Generates a new map for the specified type with initial capacity {@code 0} and {@link CapacityMode#NO_ARG}.
     *
     * @param type the target map type
     * @param <K>  the type of keys
     * @param <V>  the type of values
     * @return a new map, or {@code null} if the given type is unsupported
     * @throws CollectionException if a supported map type cannot be instantiated
     */
    default <K, V> @Nullable Map<K, V> generate(@Nonnull Type type) throws CollectionException {
        return generate(type, 0, CapacityMode.NO_ARG);
    }

    /**
     * Generates a new map for the specified type with the given initial capacity and {@link CapacityMode#NO_ARG}.
     *
     * @param type            the target map type
     * @param initialCapacity the initial capacity
     * @param <K>             the type of keys
     * @param <V>             the type of values
     * @return a new map, or {@code null} if the given type is unsupported
     * @throws IllegalArgumentException if the initial capacity is negative
     * @throws CollectionException      if a supported map type cannot be instantiated
     */
    default <K, V> @Nullable Map<K, V> generate(
        @Nonnull Type type, int initialCapacity
    ) throws IllegalArgumentException, CollectionException {
        return generate(type, initialCapacity, CapacityMode.NO_ARG);
    }

    /**
     * Generates a new map for the specified type with the given initial capacity and capacity mode.
     *
     * @param type            the target map type
     * @param initialCapacity the initial capacity
     * @param capacityMode    the capacity mode for non-preset concrete map classes
     * @param <K>             the type of keys
     * @param <V>             the type of values
     * @return a new map, or {@code null} if the given type is unsupported
     * @throws IllegalArgumentException if the initial capacity is negative
     * @throws CollectionException      if a supported map type cannot be instantiated
     */
    <K, V> @Nullable Map<K, V> generate(
        @Nonnull Type type, int initialCapacity, @Nonnull CapacityMode capacityMode
    ) throws IllegalArgumentException, CollectionException;
}
