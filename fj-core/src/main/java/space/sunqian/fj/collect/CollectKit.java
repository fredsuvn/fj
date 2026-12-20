package space.sunqian.fj.collect;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.annotation.OutParam;
import space.sunqian.annotation.RetainedParam;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Enumeration;
import java.util.Iterator;
import java.util.List;

/**
 * Utilities for collections, iterables, iterators and enumerations.
 *
 * @author sunqian
 */
public final class CollectKit {

    /**
     * Returns whether the given iterable is null or empty.
     *
     * @param iterable the given iterable
     * @return whether the given iterable is null or empty
     */
    public static boolean isEmpty(@Nullable Iterable<?> iterable) {
        if (iterable == null) {
            return true;
        }
        if (iterable instanceof Collection) {
            return ((Collection<?>) iterable).isEmpty();
        }
        return !iterable.iterator().hasNext();
    }

    /**
     * Converts the given iterable into an array.
     *
     * @param it the given iterable
     * @return the array
     */
    public static Object @Nonnull [] toArray(@Nonnull Iterable<?> it) {
        if (it instanceof Collection) {
            return ((Collection<?>) it).toArray();
        }
        List<?> list = addAll(new ArrayList<>(), it);
        return list.toArray();
    }

    /**
     * Converts the given iterable into an array with the given component type.
     *
     * @param it            the given iterable
     * @param componentType the component type of the returned array; must be a reference type compatible with the
     *                      elements
     * @param <T>           the type of elements
     * @return the array
     */
    public static <T> T @Nonnull [] toArray(@Nonnull Iterable<?> it, @Nonnull Class<?> componentType) {
        if (it instanceof Collection) {
            @SuppressWarnings("PatternVariableCanBeUsed")
            Collection<?> collection = (Collection<?>) it;
            T[] array = ArrayKit.newArray(componentType, collection.size());
            return collection.toArray(array);
        }
        List<?> list = addAll(new ArrayList<>(), it);
        return toArray(list, componentType);
    }

    /**
     * Adds all elements of the given array to the given collection and returns the given collection.
     *
     * @param collection the given collection
     * @param array      the given array
     * @param <T>        the type of elements
     * @param <C>        the type of the given collection
     * @return the given collection
     */
    @SafeVarargs
    public static <T, C extends Collection<? super T>> @Nonnull C addAll(
        @Nonnull @OutParam C collection,
        T @Nonnull ... array
    ) {
        collection.addAll(Arrays.asList(array));
        return collection;
    }

    /**
     * Adds all elements of the given iterable to the given collection and returns the given collection.
     *
     * @param collection the given collection
     * @param it         the given iterable
     * @param <T>        the type of elements
     * @param <C>        the type of the given collection
     * @return the given collection
     */
    public static <T, C extends Collection<? super T>> @Nonnull C addAll(
        @Nonnull @OutParam C collection,
        @Nonnull Iterable<? extends T> it
    ) {
        if (it instanceof Collection) {
            collection.addAll((Collection<? extends T>) it);
        } else {
            for (T e : it) {
                collection.add(e);
            }
        }
        return collection;
    }

    /**
     * Returns the given enumeration as an {@link Iterator}.
     *
     * @param enumeration the given enumeration
     * @param <T>         the type of elements
     * @return the given enumeration as an {@link Iterator}
     */
    public static <T> @Nonnull Iterator<T> asIterator(
        @Nonnull @RetainedParam Enumeration<? extends T> enumeration
    ) {
        return new Iterator<T>() {
            @Override
            public boolean hasNext() {
                return enumeration.hasMoreElements();
            }

            @Override
            public T next() {
                return enumeration.nextElement();
            }
        };
    }

    /**
     * Returns the given iterator as an {@link Enumeration}.
     *
     * @param iterator the given iterator
     * @param <T>      the type of elements
     * @return the given iterator as an {@link Enumeration}
     */
    public static <T> @Nonnull Enumeration<T> asEnumeration(
        @Nonnull @RetainedParam Iterator<? extends T> iterator
    ) {
        return new Enumeration<T>() {
            @Override
            public boolean hasMoreElements() {
                return iterator.hasNext();
            }

            @Override
            public T nextElement() {
                return iterator.next();
            }
        };
    }

    private CollectKit() {
    }
}
