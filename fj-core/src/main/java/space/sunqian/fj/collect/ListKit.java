package space.sunqian.fj.collect;

import space.sunqian.annotation.Immutable;
import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.RetainedParam;
import space.sunqian.fj.Fj;

import java.io.Serializable;
import java.util.AbstractList;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.LinkedList;
import java.util.List;
import java.util.RandomAccess;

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
        return compositeList(lists);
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
        return compositeList(lists);
    }

    @SafeVarargs
    private static <T> @Nonnull List<T> compositeList(@Nonnull List<T> @Nonnull @RetainedParam ... lists) {
        return new CompositeListOfArray<>(lists);
    }

    private static <T> @Nonnull List<T> compositeList(@Nonnull @RetainedParam List<@Nonnull List<T>> lists) {
        return new CompositeListOfList<>(lists);
    }

    private static final class CompositeListOfArray<T>
        extends AbstractList<T> implements RandomAccess, Serializable {

        private final @Nonnull List<T> @Nonnull [] lists;

        private CompositeListOfArray(@Nonnull List<T> @Nonnull @RetainedParam [] lists) {
            this.lists = lists;
        }

        @Override
        public T get(int index) {
            long pos = getElementPos(index);
            int listIndex = (int) (pos >>> 32);
            int elementIndex = (int) (pos & 0x00000000ffffffffL);
            return lists[listIndex].get(elementIndex);
        }

        @Override
        public T set(int index, T element) {
            long pos = getElementPos(index);
            int listIndex = (int) (pos >>> 32);
            int elementIndex = (int) (pos & 0x00000000ffffffffL);
            return lists[listIndex].set(elementIndex, element);
        }

        private long getElementPos(final int index) {
            int x = index;
            for (int i = 0; i < lists.length; i++) {
                List<T> list = lists[i];
                if (x < list.size()) {
                    return ((long) i << 32) | (x & 0x00000000ffffffffL);
                } else {
                    x -= list.size();
                }
            }
            throw new IndexOutOfBoundsException("Index: " + index + ".");
        }

        @Override
        public int size() {
            int size = 0;
            for (List<T> list : lists) {
                size += list.size();
            }
            return size;
        }
    }

    private static final class CompositeListOfList<T>
        extends AbstractList<T> implements RandomAccess, Serializable {

        private final @Nonnull List<@Nonnull List<T>> lists;

        private CompositeListOfList(@Nonnull @RetainedParam List<@Nonnull List<T>> lists) {
            this.lists = lists;
        }

        @Override
        public T get(int index) {
            long pos = getElementPos(index);
            int listIndex = (int) (pos >>> 32);
            int elementIndex = (int) (pos & 0x00000000ffffffffL);
            return lists.get(listIndex).get(elementIndex);
        }

        @Override
        public T set(int index, T element) {
            long pos = getElementPos(index);
            int listIndex = (int) (pos >>> 32);
            int elementIndex = (int) (pos & 0x00000000ffffffffL);
            return lists.get(listIndex).set(elementIndex, element);
        }

        private long getElementPos(final int index) {
            int x = index;
            int i = 0;
            for (List<T> list : lists) {
                if (x < list.size()) {
                    return ((long) i << 32) | (x & 0x00000000ffffffffL);
                } else {
                    x -= list.size();
                }
                i++;
            }
            throw new IndexOutOfBoundsException("Index: " + index + ".");
        }

        @Override
        public int size() {
            int size = 0;
            for (List<T> list : lists) {
                size += list.size();
            }
            return size;
        }
    }

    private ListKit() {
    }
}
