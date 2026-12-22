package space.sunqian.fj.collect;

import space.sunqian.annotation.Immutable;
import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.fj.Fj;
import space.sunqian.fj.reflect.TypeKit;

import java.lang.reflect.Type;
import java.util.AbstractSet;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.ConcurrentSkipListSet;
import java.util.concurrent.CopyOnWriteArraySet;

/**
 * Utilities for {@link Set}.
 *
 * @author sunqian
 */
public final class SetKit {

    /**
     * Returns a new immutable set containing the elements of the given array, added in array order with duplicates
     * ignored. The behavior of this method is equivalent to:
     * <pre>{@code
     * return Collections.unmodifiableSet(toLinkedHashSet(array));
     * }</pre>
     *
     * @param array the given array
     * @param <T>   the type of elements
     * @return a new immutable set containing the elements of the given array
     */
    @SafeVarargs
    public static <T> @Nonnull @Immutable Set<T> toSet(T @Nonnull ... array) {
        return Collections.unmodifiableSet(toLinkedHashSet(array));
    }

    /**
     * Returns a new {@link HashSet} initialized with the given array.
     *
     * @param array the given array
     * @param <T>   the type of elements
     * @return a new {@link HashSet} initialized with the given array
     */
    @SafeVarargs
    public static <T> @Nonnull HashSet<T> toHashSet(T @Nonnull ... array) {
        return new HashSet<>(Arrays.asList(array));
    }

    /**
     * Returns a new {@link LinkedHashSet} initialized with the given array.
     *
     * @param array the given array
     * @param <T>   the type of elements
     * @return a new {@link LinkedHashSet} initialized with the given array
     */
    @SafeVarargs
    public static <T> @Nonnull LinkedHashSet<T> toLinkedHashSet(T @Nonnull ... array) {
        return new LinkedHashSet<>(Arrays.asList(array));
    }

    /**
     * Returns a new immutable set containing the elements of the given iterable, added in iterable order with
     * duplicates ignored. This is the iterable version of {@link #toSet(Object[])}.
     *
     * @param it  the given iterable
     * @param <T> the type of elements
     * @return a new immutable set containing the elements of the given iterable
     */
    public static <T> @Nonnull @Immutable Set<T> toSet(@Nonnull Iterable<? extends T> it) {
        Object[] array = CollectKit.toArray(it);
        Set<Object> set = toSet(array);
        return Fj.as(set);
    }

    /**
     * Returns a new {@link HashSet} initialized with the given iterable.
     *
     * @param it  the given iterable
     * @param <T> the type of elements
     * @return a new {@link HashSet} initialized with the given iterable
     */
    public static <T> @Nonnull HashSet<T> toHashSet(@Nonnull Iterable<T> it) {
        if (it instanceof Collection) {
            return new HashSet<>((Collection<T>) it);
        }
        return CollectKit.addAll(new HashSet<>(), it);
    }

    /**
     * Returns a new {@link LinkedHashSet} initialized with the given iterable.
     *
     * @param it  the given iterable
     * @param <T> the type of elements
     * @return a new {@link LinkedHashSet} initialized with the given iterable
     */
    public static <T> @Nonnull LinkedHashSet<T> toLinkedHashSet(@Nonnull Iterable<T> it) {
        if (it instanceof Collection) {
            return new LinkedHashSet<>((Collection<T>) it);
        }
        return CollectKit.addAll(new LinkedHashSet<>(), it);
    }

    /**
     * Returns a new set instance with the given set type and initial capacity. If the given set type is unsupported,
     * returns {@code null}. The supported set types are described by {@link #setGenerator(Type)}. The capacity is used
     * when the set type supports an initial capacity; {@link TreeSet}, {@link CopyOnWriteArraySet} and
     * {@link ConcurrentSkipListSet} ignore it.
     *
     * @param setType         the given set type
     * @param initialCapacity the initial capacity
     * @param <T>             the type of the set elements
     * @return a new set instance, or {@code null} if the given set type is unsupported
     * @throws IllegalArgumentException if the initial capacity is negative
     */
    public static <T> @Nullable Set<T> newSet(
        @Nonnull Type setType, int initialCapacity
    ) throws IllegalArgumentException {
        if (initialCapacity < 0) {
            throw new IllegalArgumentException("initialCapacity must not be negative");
        }
        SetGenerator<T> generator = setGenerator(setType);
        if (generator == null) {
            return null;
        }
        return generator.generate(initialCapacity);
    }

    /**
     * Returns an instance of {@link SetGenerator} that creates a new set instance with the given set type. If the given
     * set type is unsupported, returns {@code null}. The supported set types are:
     * <ul>
     *     <li>{@link Iterable}</li>
     *     <li>{@link Collection}</li>
     *     <li>{@link Set}</li>
     *     <li>{@link AbstractSet}</li>
     *     <li>{@link HashSet}</li>
     *     <li>{@link LinkedHashSet}</li>
     *     <li>{@link TreeSet}</li>
     *     <li>{@link CopyOnWriteArraySet}</li>
     *     <li>{@link ConcurrentSkipListSet}</li>
     * </ul>
     * The capacity passed to the generator is used when the set type supports an initial capacity.
     *
     * @param setType the given set type
     * @param <T>     the type of the set elements
     * @return an instance of {@link SetGenerator} that creates a new set instance with the given set type, or
     * {@code null} if the given set type is unsupported
     */
    public static <T> @Nullable SetGenerator<T> setGenerator(@Nonnull Type setType) {
        Class<?> rawClass = TypeKit.getRawClass(setType);
        if (rawClass == null) {
            return null;
        }
        return Fj.as(SET_GENERATORS.get(rawClass));
    }

    private static final @Nonnull Map<@Nonnull Type, @Nonnull SetGenerator<?>> SET_GENERATORS =
        setGenerators();

    private static @Nonnull Map<@Nonnull Type, @Nonnull SetGenerator<?>> setGenerators() {
        Map<Type, SetGenerator<?>> map = new HashMap<>();
        map.put(Iterable.class, HashSet::new);
        map.put(Collection.class, HashSet::new);
        map.put(Set.class, HashSet::new);
        map.put(AbstractSet.class, HashSet::new);
        map.put(HashSet.class, HashSet::new);
        map.put(LinkedHashSet.class, LinkedHashSet::new);
        map.put(TreeSet.class, size -> new TreeSet<>());
        map.put(CopyOnWriteArraySet.class, size -> new CopyOnWriteArraySet<>());
        map.put(ConcurrentSkipListSet.class, size -> new ConcurrentSkipListSet<>());
        return map;
    }

    private SetKit() {
    }
}
