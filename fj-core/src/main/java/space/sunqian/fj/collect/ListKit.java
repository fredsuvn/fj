package space.sunqian.fj.collect;

import space.sunqian.annotation.Immutable;
import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.annotation.RetainedParam;
import space.sunqian.fj.Fj;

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
public class ListKit {

    /**
     * Returns a read-only list backed by the given array. The list itself cannot be modified, but changes to the
     * backing array write through to it. The returned list is serializable and
     * implements {@link RandomAccess}.
     *
     * @param array the given array
     * @param <T>   the type of elements
     * @return a read-only list backed by the given array
     */
    @SafeVarargs
    public static <T> @Nonnull List<T> list(T @Nonnull @RetainedParam ... array) {
        return ListBack.immutableList(array);
    }

    /**
     * Returns a read-only list backed by the given array. The list itself cannot be modified, but changes to the
     * backing array write through to it. The returned list is serializable and
     * implements {@link RandomAccess}.
     *
     * @param array the given array
     * @return a read-only list backed by the given array
     */
    public static @Nonnull List<@Nonnull Boolean> booleanList(boolean @Nonnull @RetainedParam ... array) {
        return ListBack.immutableList(array);
    }

    /**
     * Returns a read-only list backed by the given array. The list itself cannot be modified, but changes to the
     * backing array write through to it. The returned list is serializable and
     * implements {@link RandomAccess}.
     *
     * @param array the given array
     * @return a read-only list backed by the given array
     */
    public static @Nonnull List<@Nonnull Byte> byteList(byte @Nonnull @RetainedParam ... array) {
        return ListBack.immutableList(array);
    }

    /**
     * Returns a read-only list backed by the given array. The list itself cannot be modified, but changes to the
     * backing array write through to it. The returned list is serializable and
     * implements {@link RandomAccess}.
     *
     * @param array the given array
     * @return a read-only list backed by the given array
     */
    public static @Nonnull List<@Nonnull Short> shortList(short @Nonnull @RetainedParam ... array) {
        return ListBack.immutableList(array);
    }

    /**
     * Returns a read-only list backed by the given array. The list itself cannot be modified, but changes to the
     * backing array write through to it. The returned list is serializable and
     * implements {@link RandomAccess}.
     *
     * @param array the given array
     * @return a read-only list backed by the given array
     */
    public static @Nonnull List<@Nonnull Character> charList(char @Nonnull @RetainedParam ... array) {
        return ListBack.immutableList(array);
    }

    /**
     * Returns a read-only list backed by the given array. The list itself cannot be modified, but changes to the
     * backing array write through to it. The returned list is serializable and
     * implements {@link RandomAccess}.
     *
     * @param array the given array
     * @return a read-only list backed by the given array
     */
    public static @Nonnull List<@Nonnull Integer> intList(int @Nonnull @RetainedParam ... array) {
        return ListBack.immutableList(array);
    }

    /**
     * Returns a read-only list backed by the given array. The list itself cannot be modified, but changes to the
     * backing array write through to it. The returned list is serializable and
     * implements {@link RandomAccess}.
     *
     * @param array the given array
     * @return a read-only list backed by the given array
     */
    public static @Nonnull List<@Nonnull Long> longList(long @Nonnull @RetainedParam ... array) {
        return ListBack.immutableList(array);
    }

    /**
     * Returns a read-only list backed by the given array. The list itself cannot be modified, but changes to the
     * backing array write through to it. The returned list is serializable and
     * implements {@link RandomAccess}.
     *
     * @param array the given array
     * @return a read-only list backed by the given array
     */
    public static @Nonnull List<@Nonnull Float> floatList(float @Nonnull @RetainedParam ... array) {
        return ListBack.immutableList(array);
    }

    /**
     * Returns a read-only list backed by the given array. The list itself cannot be modified, but changes to the
     * backing array write through to it. The returned list is serializable and
     * implements {@link RandomAccess}.
     *
     * @param array the given array
     * @return a read-only list backed by the given array
     */
    public static @Nonnull List<@Nonnull Double> doubleList(double @Nonnull @RetainedParam ... array) {
        return ListBack.immutableList(array);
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
        List<Object> list = list(array);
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
     * corresponding underlying list is mutable.
     *
     * @param lists the lists to compose into the view
     * @param <T>   the type of elements
     * @return a composite view of multiple lists
     */
    @SafeVarargs
    public static <T> @Nonnull List<T> compositeView(@Nonnull List<T> @Nonnull ... lists) {
        return ListBack.compositeList(lists);
    }

    /**
     * Returns a composite view of multiple lists as a single list. The returned list provides a unified view of all
     * elements from the provided lists, in the order they are specified. Changes to the underlying lists will be
     * reflected in the composite view.
     * <p>
     * The returned list is fixed-size, serializable and implements {@link RandomAccess}, and is mutable if the
     * corresponding underlying list is mutable.
     *
     * @param lists the lists to compose into the view
     * @param <T>   the type of elements
     * @return a composite view of multiple lists
     */
    public static <T> @Nonnull List<T> compositeView(@Nonnull List<@Nonnull List<T>> lists) {
        return ListBack.compositeList(lists);
    }

    /**
     * Returns a new list instance with the given list type and initial capacity. If the given list type is unsupported,
     * returns {@code null}. The supported list types are described by {@link #listGenerator(Type)}.
     *
     * @param listType        the given list type
     * @param initialCapacity the initial capacity
     * @param <T>             the type of the list elements
     * @return a new list instance, or {@code null} if the given list type is unsupported
     */
    public static <T> @Nullable List<T> newList(@Nonnull Type listType, int initialCapacity) {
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
     *
     * @param listType the given list type
     * @param <T>      the type of the list elements
     * @return an instance of {@link ListGenerator} that creates a new list instance with the given list type, or
     * {@code null} if the given list type is unsupported
     */
    public static <T> @Nullable ListGenerator<T> listGenerator(@Nonnull Type listType) {
        return Fj.as(CollectBack.listGenerator(listType));
    }

    private ListKit() {
    }
}
