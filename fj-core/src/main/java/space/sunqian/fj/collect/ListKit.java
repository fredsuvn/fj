package space.sunqian.fj.collect;

import space.sunqian.annotation.Immutable;
import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.annotation.RetainedParam;
import space.sunqian.fj.Fj;
import space.sunqian.fj.reflect.TypeKit;

import java.lang.reflect.Type;
import java.util.AbstractList;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.LinkedList;
import java.util.List;
import java.util.RandomAccess;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Utilities for {@link List}.
 *
 * @author sunqian
 */
public final class ListKit {

    /**
     * Returns a new immutable list containing the elements of the given array.
     *
     * @param array the given array
     * @param <T>   the type of elements
     * @return a new immutable list containing the elements of the given array
     */
    @SafeVarargs
    public static <T> @Nonnull @Immutable List<T> toList(T @Nonnull ... array) {
        return ArrayKit.list(array.clone());
    }

    /**
     * Returns a new {@link ArrayList} initialized with the given array.
     *
     * @param array the given array
     * @param <T>   the type of elements
     * @return a new {@link ArrayList} initialized with the given array
     */
    @SafeVarargs
    public static <T> @Nonnull ArrayList<T> toArrayList(T @Nonnull ... array) {
        return new ArrayList<>(Arrays.asList(array));
    }

    /**
     * Returns a new {@link LinkedList} initialized with the given array.
     *
     * @param array the given array
     * @param <T>   the type of elements
     * @return a new {@link LinkedList} initialized with the given array
     */
    @SafeVarargs
    public static <T> @Nonnull LinkedList<T> toLinkedList(T @Nonnull ... array) {
        return new LinkedList<>(Arrays.asList(array));
    }

    /**
     * Returns a new immutable list containing the elements of the given iterable.
     *
     * @param it  the given iterable
     * @param <T> the type of elements
     * @return a new immutable list containing the elements of the given iterable
     */
    public static <T> @Nonnull @Immutable List<T> toList(@Nonnull Iterable<? extends T> it) {
        Object[] array = CollectKit.toArray(it);
        List<Object> list = ArrayKit.list(array);
        return Fj.as(list);
    }

    /**
     * Returns a new {@link ArrayList} initialized with the given iterable.
     *
     * @param it  the given iterable
     * @param <T> the type of elements
     * @return a new {@link ArrayList} initialized with the given iterable
     */
    public static <T> @Nonnull ArrayList<T> toArrayList(@Nonnull Iterable<T> it) {
        if (it instanceof Collection) {
            return new ArrayList<>((Collection<T>) it);
        }
        return CollectKit.addAll(new ArrayList<>(), it);
    }

    /**
     * Returns a new {@link LinkedList} initialized with the given iterable.
     *
     * @param it  the given iterable
     * @param <T> the type of elements
     * @return a new {@link LinkedList} initialized with the given iterable
     */
    public static <T> @Nonnull LinkedList<T> toLinkedList(@Nonnull Iterable<T> it) {
        if (it instanceof Collection) {
            return new LinkedList<>((Collection<T>) it);
        }
        return CollectKit.addAll(new LinkedList<>(), it);
    }

    /**
     * Returns a composite view of multiple lists as a single list. The returned list provides a unified view of all
     * elements from the provided lists, in the order they are specified. Changes to the underlying lists will be
     * reflected in the composite view.
     * <p>
     * The returned list is fixed-size, serializable and implements {@link RandomAccess}, and is mutable if the
     * corresponding underlying list is mutable. The total number of elements in all lists must not exceed
     * {@link Integer#MAX_VALUE}; otherwise the size of the view overflows and its behavior is undefined.
     *
     * @param lists the lists to compose into the view
     * @param <T>   the type of elements
     * @return a composite view of multiple lists
     */
    @SafeVarargs
    public static <T> @Nonnull List<T> compositeView(@Nonnull List<T> @Nonnull @RetainedParam ... lists) {
        return ListBack.compositeList(lists);
    }

    /**
     * Returns a composite view of multiple lists as a single list. The returned list provides a unified view of all
     * elements from the provided lists, in the order they are specified. Changes to the underlying lists will be
     * reflected in the composite view.
     * <p>
     * The returned list is fixed-size, serializable and implements {@link RandomAccess}, and is mutable if the
     * corresponding underlying list is mutable. The total number of elements in all lists must not exceed
     * {@link Integer#MAX_VALUE}; otherwise the size of the view overflows and its behavior is undefined.
     *
     * @param lists the lists to compose into the view
     * @param <T>   the type of elements
     * @return a composite view of multiple lists
     */
    public static <T> @Nonnull List<T> compositeView(@Nonnull @RetainedParam List<@Nonnull List<T>> lists) {
        return ListBack.compositeList(lists);
    }

    /**
     * Returns a new list instance with the given list type and initial capacity. If the given list type is unsupported,
     * returns {@code null}. The supported list types are described by {@link #listGenerator(Type)}. The capacity is
     * used when the list type supports an initial capacity; {@link LinkedList} and {@link CopyOnWriteArrayList} ignore
     * it.
     *
     * @param listType        the given list type
     * @param initialCapacity the initial capacity
     * @param <T>             the type of the list elements
     * @return a new list instance, or {@code null} if the given list type is unsupported
     * @throws IllegalArgumentException if the initial capacity is negative
     */
    public static <T> @Nullable List<T> newList(
        @Nonnull Type listType, int initialCapacity
    ) throws IllegalArgumentException {
        if (initialCapacity < 0) {
            throw new IllegalArgumentException("initialCapacity must not be negative");
        }
        ListGenerator<T> generator = listGenerator(listType);
        if (generator == null) {
            return null;
        }
        return generator.generate(initialCapacity);
    }

    /**
     * Returns an instance of {@link ListGenerator} that creates a new list instance with the given list type. If the
     * given list type is unsupported, returns {@code null}. The supported list types are:
     * <ul>
     *     <li>{@link Iterable}</li>
     *     <li>{@link Collection}</li>
     *     <li>{@link List}</li>
     *     <li>{@link AbstractList}</li>
     *     <li>{@link ArrayList}</li>
     *     <li>{@link LinkedList}</li>
     *     <li>{@link CopyOnWriteArrayList}</li>
     * </ul>
     * The capacity passed to the generator is used when the list type supports an initial capacity.
     *
     * @param listType the given list type
     * @param <T>      the type of the list elements
     * @return an instance of {@link ListGenerator} that creates a new list instance with the given list type, or
     * {@code null} if the given list type is unsupported
     */
    public static <T> @Nullable ListGenerator<T> listGenerator(@Nonnull Type listType) {
        Class<?> rawClass = TypeKit.getRawClass(listType);
        if (rawClass == null) {
            return null;
        }
        return Fj.as(CollectBack.listGenerator(rawClass));
    }

    private ListKit() {
    }
}
