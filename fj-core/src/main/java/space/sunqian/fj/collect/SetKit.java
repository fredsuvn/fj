package space.sunqian.fj.collect;

import space.sunqian.annotation.Immutable;
import space.sunqian.annotation.Nonnull;
import space.sunqian.fj.Fj;

import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Set;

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

    private SetKit() {
    }
}
