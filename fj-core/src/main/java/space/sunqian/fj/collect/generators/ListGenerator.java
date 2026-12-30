package space.sunqian.fj.collect.generators;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.fj.collect.CollectionException;

import java.lang.reflect.Type;
import java.util.List;

/**
 * Generates a new {@link List} instance for the specified {@link Type}.
 * <p>
 * Preset list types use built-in factories and respect the initial capacity where the list type supports it. Other
 * concrete public list classes are instantiated through their public no-argument constructor, or through their public
 * single-{@code int} constructor when {@link CapacityMode#INT_CONSTRUCTOR} is specified.
 *
 * @author sunqian
 */
public interface ListGenerator {

    /**
     * Returns the default {@link ListGenerator}.
     *
     * @return the default list generator
     */
    static @Nonnull ListGenerator defaultGenerator() {
        return ListGeneratorBack.DEFAULT;
    }

    /**
     * Generates a new list for the specified type with initial capacity {@code 0} and {@link CapacityMode#NO_ARG}.
     *
     * @param type the target list type
     * @param <E>  the type of elements
     * @return a new list, or {@code null} if the given type is unsupported
     * @throws CollectionException if a supported list type cannot be instantiated
     */
    default <E> @Nullable List<E> generate(@Nonnull Type type) throws CollectionException {
        return generate(type, 0, CapacityMode.NO_ARG);
    }

    /**
     * Generates a new list for the specified type with the given initial capacity and {@link CapacityMode#NO_ARG}.
     *
     * @param type            the target list type
     * @param initialCapacity the initial capacity
     * @param <E>             the type of elements
     * @return a new list, or {@code null} if the given type is unsupported
     * @throws IllegalArgumentException if the initial capacity is negative
     * @throws CollectionException      if a supported list type cannot be instantiated
     */
    default <E> @Nullable List<E> generate(
        @Nonnull Type type, int initialCapacity
    ) throws IllegalArgumentException, CollectionException {
        return generate(type, initialCapacity, CapacityMode.NO_ARG);
    }

    /**
     * Generates a new list for the specified type with the given initial capacity and capacity mode.
     *
     * @param type            the target list type
     * @param initialCapacity the initial capacity
     * @param capacityMode    the capacity mode for non-preset concrete list classes
     * @param <E>             the type of elements
     * @return a new list, or {@code null} if the given type is unsupported
     * @throws IllegalArgumentException if the initial capacity is negative
     * @throws CollectionException      if a supported list type cannot be instantiated
     */
    <E> @Nullable List<E> generate(
        @Nonnull Type type, int initialCapacity, @Nonnull CapacityMode capacityMode
    ) throws IllegalArgumentException, CollectionException;
}
