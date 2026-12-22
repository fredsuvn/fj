package space.sunqian.fj.collect;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.annotation.OutParam;
import space.sunqian.annotation.RetainedParam;
import space.sunqian.annotation.Unmodifiable;
import space.sunqian.fj.Fj;
import space.sunqian.fj.base.function.IndexedDoublePredicate;
import space.sunqian.fj.base.function.IndexedIntPredicate;
import space.sunqian.fj.base.function.IndexedLongPredicate;
import space.sunqian.fj.base.function.IndexedPredicate;

import java.lang.reflect.Array;
import java.io.Serializable;
import java.util.AbstractList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.RandomAccess;
import java.util.function.Function;

/**
 * Utilities for arrays.
 *
 * @author sunqian
 */
public final class ArrayKit {

    /**
     * Returns whether the given array is null or empty.
     *
     * @param array the given array
     * @param <T>   the type of elements of the given array
     * @return whether the given array is null or empty
     */
    public static <T> boolean isEmpty(T @Nullable [] array) {
        return array == null || array.length == 0;
    }

    /**
     * Returns whether the given array is null or empty.
     *
     * @param array the given array
     * @return whether the given array is null or empty
     */
    public static boolean isEmpty(boolean @Nullable [] array) {
        return array == null || array.length == 0;
    }

    /**
     * Returns whether the given array is null or empty.
     *
     * @param array the given array
     * @return whether the given array is null or empty
     */
    public static boolean isEmpty(byte @Nullable [] array) {
        return array == null || array.length == 0;
    }

    /**
     * Returns whether the given array is null or empty.
     *
     * @param array the given array
     * @return whether the given array is null or empty
     */
    public static boolean isEmpty(short @Nullable [] array) {
        return array == null || array.length == 0;
    }

    /**
     * Returns whether the given array is null or empty.
     *
     * @param array the given array
     * @return whether the given array is null or empty
     */
    public static boolean isEmpty(char @Nullable [] array) {
        return array == null || array.length == 0;
    }

    /**
     * Returns whether the given array is null or empty.
     *
     * @param array the given array
     * @return whether the given array is null or empty
     */
    public static boolean isEmpty(int @Nullable [] array) {
        return array == null || array.length == 0;
    }

    /**
     * Returns whether the given array is null or empty.
     *
     * @param array the given array
     * @return whether the given array is null or empty
     */
    public static boolean isEmpty(long @Nullable [] array) {
        return array == null || array.length == 0;
    }

    /**
     * Returns whether the given array is null or empty.
     *
     * @param array the given array
     * @return whether the given array is null or empty
     */
    public static boolean isEmpty(float @Nullable [] array) {
        return array == null || array.length == 0;
    }

    /**
     * Returns whether the given array is null or empty.
     *
     * @param array the given array
     * @return whether the given array is null or empty
     */
    public static boolean isEmpty(double @Nullable [] array) {
        return array == null || array.length == 0;
    }

    /**
     * Fills the given array with the given value and returns the given array.
     *
     * @param array the given array
     * @param value the given value
     * @param <T>   the type of elements of the given array
     * @return the given array
     */
    public static <T> T @Nonnull [] fill(T @Nonnull @OutParam [] array, T value) {
        Arrays.fill(array, value);
        return array;
    }

    /**
     * Fills the given array with the given value and returns the given array.
     *
     * @param array the given array
     * @param value the given value
     * @return the given array
     */
    public static boolean @Nonnull [] fill(boolean @Nonnull @OutParam [] array, boolean value) {
        Arrays.fill(array, value);
        return array;
    }

    /**
     * Fills the given array with the given value and returns the given array.
     *
     * @param array the given array
     * @param value the given value
     * @return the given array
     */
    public static byte @Nonnull [] fill(byte @Nonnull @OutParam [] array, byte value) {
        Arrays.fill(array, value);
        return array;
    }

    /**
     * Fills the given array with the given value and returns the given array.
     *
     * @param array the given array
     * @param value the given value
     * @return the given array
     */
    public static short @Nonnull [] fill(short @Nonnull @OutParam [] array, short value) {
        Arrays.fill(array, value);
        return array;
    }

    /**
     * Fills the given array with the given value and returns the given array.
     *
     * @param array the given array
     * @param value the given value
     * @return the given array
     */
    public static char @Nonnull [] fill(char @Nonnull @OutParam [] array, char value) {
        Arrays.fill(array, value);
        return array;
    }

    /**
     * Fills the given array with the given value and returns the given array.
     *
     * @param array the given array
     * @param value the given value
     * @return the given array
     */
    public static int @Nonnull [] fill(int @Nonnull @OutParam [] array, int value) {
        Arrays.fill(array, value);
        return array;
    }

    /**
     * Fills the given array with the given value and returns the given array.
     *
     * @param array the given array
     * @param value the given value
     * @return the given array
     */
    public static long @Nonnull [] fill(long @Nonnull @OutParam [] array, long value) {
        Arrays.fill(array, value);
        return array;
    }

    /**
     * Fills the given array with the given value and returns the given array.
     *
     * @param array the given array
     * @param value the given value
     * @return the given array
     */
    public static float @Nonnull [] fill(float @Nonnull @OutParam [] array, float value) {
        Arrays.fill(array, value);
        return array;
    }

    /**
     * Fills the given array with the given value and returns the given array.
     *
     * @param array the given array
     * @param value the given value
     * @return the given array
     */
    public static double @Nonnull [] fill(double @Nonnull @OutParam [] array, double value) {
        Arrays.fill(array, value);
        return array;
    }

    /**
     * Maps the source array to the dest array by the specified mapper.
     * <p>
     * If the dest array's length equals the source array's length, the dest array will be returned. Otherwise, a new
     * array with the same component type as the dest array and the length of the source array will be created and
     * returned.
     * <p>
     * Each element of the source array will be mapped to a new element by the specified mapper, then be set into the
     * result array at corresponding index. If the mapper throws an exception, elements before the failing element may
     * already have been written to the result array, which is the dest array when its length equals the source array's
     * length.
     * <p>
     * The nonnull results of the mapper must be assignable to the component type of the dest array; otherwise an
     * {@link ArrayStoreException} may be thrown.
     *
     * @param source the source array
     * @param dest   the dest array
     * @param mapper the specified mapper
     * @param <T>    the type of elements of the source array
     * @param <R>    the type of elements of the dest array
     * @return the given dest or a new result array
     */
    public static <T, R> R @Nonnull [] map(
        T @Nonnull [] source,
        R @Nonnull @OutParam [] dest,
        @Nonnull Function<? super T, ? extends R> mapper
    ) {
        R[] result;
        if (dest.length == source.length) {
            result = dest;
        } else {
            result = newArray(dest.getClass().getComponentType(), source.length);
        }
        map0(source, result, 0, mapper);
        return result;
    }

    /**
     * Maps the source array to a new array by the specified mapper.
     * <p>
     * This method tries to create a new array to receive the mapping result and return. Each element of the source
     * array will be mapped to a new element by the specified mapper, then be set into the created new array at
     * corresponding index. The component type of the new array is the type of the first nonnull new element. If the
     * source array is empty or all new elements are null, an {@link UnsupportedOperationException} will be thrown.
     * <p>
     * The nonnull results of the mapper must be assignable to the same component type; otherwise an
     * {@link ArrayStoreException} may be thrown.
     *
     * @param source the source array
     * @param mapper the specified mapper
     * @param <T>    the type of elements of the source array
     * @param <R>    the type of elements of the result array
     * @return a new result array
     * @throws UnsupportedOperationException if the source array is empty or all new elements are null
     */
    public static <T, R> R @Nonnull [] map(
        T @Nonnull [] source,
        @Nonnull Function<? super T, ? extends R> mapper
    ) throws UnsupportedOperationException {
        for (int i = 0; i < source.length; i++) {
            R r = mapper.apply(source[i]);
            if (r != null) {
                R[] dest = newArray(r.getClass(), source.length);
                dest[i] = r;
                map0(source, dest, i + 1, mapper);
                return dest;
            }
        }
        throw new UnsupportedOperationException("Can not resolve the type of elements.");
    }

    private static <T, R> void map0(
        T @Nonnull [] source,
        R @Nonnull @OutParam [] dest,
        int start,
        @Nonnull Function<? super T, ? extends R> mapper
    ) {
        for (int i = start; i < source.length; i++) {
            T t = source[i];
            R r = mapper.apply(t);
            dest[i] = r;
        }
    }

    /**
     * Creates a new empty array with the specified component type and length.
     *
     * @param componentType the specified component type; must not be {@code void}
     * @param length        the specified length; must not be negative
     * @param <A>           the type of created array, not the type of elements
     * @return the created array
     */
    public static <A> @Nonnull A newArray(@Nonnull Class<?> componentType, int length) {
        return Fj.as(Array.newInstance(componentType, length));
    }

    /**
     * Returns the value from the given array at the specified index. If the array or the value is null, or the index is
     * out of bounds, returns the default value.
     *
     * @param array        the given array
     * @param index        the specified index
     * @param defaultValue the default value
     * @param <T>          the type of elements
     * @return the value from the given array at the specified index
     */
    public static <T> T get(T @Nullable [] array, int index, T defaultValue) {
        if (array == null || index < 0 || index >= array.length) {
            return defaultValue;
        }
        T value = array[index];
        return value == null ? defaultValue : value;
    }

    /**
     * Returns the value from the given array at the specified index. If the array is null, or the index is out of
     * bounds, returns the default value.
     *
     * @param array        the given array
     * @param index        the specified index
     * @param defaultValue the default value
     * @return the value from the given array at the specified index
     */
    public static boolean get(boolean @Nullable [] array, int index, boolean defaultValue) {
        if (array == null || index < 0 || index >= array.length) {
            return defaultValue;
        }
        return array[index];
    }

    /**
     * Returns the value from the given array at the specified index. If the array is null, or the index is out of
     * bounds, returns the default value.
     *
     * @param array        the given array
     * @param index        the specified index
     * @param defaultValue the default value
     * @return the value from the given array at the specified index
     */
    public static byte get(byte @Nullable [] array, int index, byte defaultValue) {
        if (array == null || index < 0 || index >= array.length) {
            return defaultValue;
        }
        return array[index];
    }

    /**
     * Returns the value from the given array at the specified index. If the array is null, or the index is out of
     * bounds, returns the default value.
     *
     * @param array        the given array
     * @param index        the specified index
     * @param defaultValue the default value
     * @return the value from the given array at the specified index
     */
    public static short get(short @Nullable [] array, int index, short defaultValue) {
        if (array == null || index < 0 || index >= array.length) {
            return defaultValue;
        }
        return array[index];
    }

    /**
     * Returns the value from the given array at the specified index. If the array is null, or the index is out of
     * bounds, returns the default value.
     *
     * @param array        the given array
     * @param index        the specified index
     * @param defaultValue the default value
     * @return the value from the given array at the specified index
     */
    public static char get(char @Nullable [] array, int index, char defaultValue) {
        if (array == null || index < 0 || index >= array.length) {
            return defaultValue;
        }
        return array[index];
    }

    /**
     * Returns the value from the given array at the specified index. If the array is null, or the index is out of
     * bounds, returns the default value.
     *
     * @param array        the given array
     * @param index        the specified index
     * @param defaultValue the default value
     * @return the value from the given array at the specified index
     */
    public static int get(int @Nullable [] array, int index, int defaultValue) {
        if (array == null || index < 0 || index >= array.length) {
            return defaultValue;
        }
        return array[index];
    }

    /**
     * Returns the value from the given array at the specified index. If the array is null, or the index is out of
     * bounds, returns the default value.
     *
     * @param array        the given array
     * @param index        the specified index
     * @param defaultValue the default value
     * @return the value from the given array at the specified index
     */
    public static long get(long @Nullable [] array, int index, long defaultValue) {
        if (array == null || index < 0 || index >= array.length) {
            return defaultValue;
        }
        return array[index];
    }

    /**
     * Returns the value from the given array at the specified index. If the array is null, or the index is out of
     * bounds, returns the default value.
     *
     * @param array        the given array
     * @param index        the specified index
     * @param defaultValue the default value
     * @return the value from the given array at the specified index
     */
    public static float get(float @Nullable [] array, int index, float defaultValue) {
        if (array == null || index < 0 || index >= array.length) {
            return defaultValue;
        }
        return array[index];
    }

    /**
     * Returns the value from the given array at the specified index. If the array is null, or the index is out of
     * bounds, returns the default value.
     *
     * @param array        the given array
     * @param index        the specified index
     * @param defaultValue the default value
     * @return the value from the given array at the specified index
     */
    public static double get(double @Nullable [] array, int index, double defaultValue) {
        if (array == null || index < 0 || index >= array.length) {
            return defaultValue;
        }
        return array[index];
    }

    /**
     * Returns the first index of the element which equals the specified value via {@link Fj#equals(Object, Object)} at
     * the given array. If none of the elements found, returns -1.
     *
     * @param array the given array
     * @param value the specified value
     * @param <T>   the type of elements
     * @return the first index of the element which equals the specified value via {@link Fj#equals(Object, Object)} at
     * the given array
     */
    public static <T> int indexOf(T @Nonnull [] array, T value) {
        for (int i = 0; i < array.length; i++) {
            if (Fj.equals(array[i], value)) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Returns the first index of the element which equals the specified value at the given array. If none of the
     * elements found, returns -1.
     *
     * @param array the given array
     * @param value the specified value
     * @return the first index of the element which equals the specified value at the given array
     */
    public static int indexOf(boolean @Nonnull [] array, boolean value) {
        for (int i = 0; i < array.length; i++) {
            if (array[i] == value) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Returns the first index of the element which equals the specified value at the given array. Each element will be
     * passed as {@code int}. If none of the elements found, returns -1.
     *
     * @param array the given array
     * @param value the specified value
     * @return the first index of the element which equals the specified value at the given array
     */
    public static int indexOf(byte @Nonnull [] array, byte value) {
        for (int i = 0; i < array.length; i++) {
            if (array[i] == value) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Returns the first index of the element which equals the specified value at the given array. Each element will be
     * passed as {@code int}. If none of the elements found, returns -1.
     *
     * @param array the given array
     * @param value the specified value
     * @return the first index of the element which equals the specified value at the given array
     */
    public static int indexOf(short @Nonnull [] array, short value) {
        for (int i = 0; i < array.length; i++) {
            if (array[i] == value) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Returns the first index of the element which equals the specified value at the given array. Each element will be
     * passed as {@code int}. If none of the elements found, returns -1.
     *
     * @param array the given array
     * @param value the specified value
     * @return the first index of the element which equals the specified value at the given array
     */
    public static int indexOf(char @Nonnull [] array, char value) {
        for (int i = 0; i < array.length; i++) {
            if (array[i] == value) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Returns the first index of the element which equals the specified value at the given array. If none of the
     * elements found, returns -1.
     *
     * @param array the given array
     * @param value the specified value
     * @return the first index of the element which equals the specified value at the given array
     */
    public static int indexOf(int @Nonnull [] array, int value) {
        for (int i = 0; i < array.length; i++) {
            if (array[i] == value) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Returns the first index of the element which equals the specified value at the given array. If none of the
     * elements found, returns -1.
     *
     * @param array the given array
     * @param value the specified value
     * @return the first index of the element which equals the specified value at the given array
     */
    public static int indexOf(long @Nonnull [] array, long value) {
        for (int i = 0; i < array.length; i++) {
            if (array[i] == value) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Returns the first index of the element which equals the specified value at the given array. Each element will be
     * passed as {@code double}. If none of the elements found, returns -1.
     *
     * @param array the given array
     * @param value the specified value
     * @return the first index of the element which equals the specified value at the given array
     */
    public static int indexOf(float @Nonnull [] array, float value) {
        for (int i = 0; i < array.length; i++) {
            if (array[i] == value) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Returns the first index of the element which equals the specified value at the given array. If none of the
     * elements found, returns -1.
     *
     * @param array the given array
     * @param value the specified value
     * @return the first index of the element which equals the specified value at the given array
     */
    public static int indexOf(double @Nonnull [] array, double value) {
        for (int i = 0; i < array.length; i++) {
            if (array[i] == value) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Returns the first index of the element for which the specified predicate returns {@code true} in the given array.
     * If no element passes the predicate, returns -1.
     *
     * @param array     the given array
     * @param predicate the specified predicate
     * @param <T>       the type of elements
     * @return the first index of the element for which the specified predicate returns {@code true} in the given array
     */
    public static <T> int indexOf(T @Nonnull [] array, @Nonnull IndexedPredicate<T> predicate) {
        for (int i = 0; i < array.length; i++) {
            if (predicate.test(i, array[i])) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Returns the first index of the element for which the specified predicate returns {@code true} in the given array.
     * If the element is {@code true}, the passed argument is 1, otherwise 0.
     * If no element passes the predicate, returns -1.
     *
     * @param array     the given array
     * @param predicate the specified predicate
     * @return the first index of the element for which the specified predicate returns {@code true} in the given array
     */
    public static int indexOf(boolean @Nonnull [] array, @Nonnull IndexedIntPredicate predicate) {
        for (int i = 0; i < array.length; i++) {
            int v = array[i] ? 1 : 0;
            if (predicate.test(i, v)) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Returns the first index of the element for which the specified predicate returns {@code true} in the given array.
     * Each element will be passed as {@code int}. If no element passes the predicate, returns -1.
     *
     * @param array     the given array
     * @param predicate the specified predicate
     * @return the first index of the element for which the specified predicate returns {@code true} in the given array
     */
    public static int indexOf(byte @Nonnull [] array, @Nonnull IndexedIntPredicate predicate) {
        for (int i = 0; i < array.length; i++) {
            int v = array[i];
            if (predicate.test(i, v)) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Returns the first index of the element for which the specified predicate returns {@code true} in the given array.
     * Each element will be passed as {@code int}. If no element passes the predicate, returns -1.
     *
     * @param array     the given array
     * @param predicate the specified predicate
     * @return the first index of the element for which the specified predicate returns {@code true} in the given array
     */
    public static int indexOf(short @Nonnull [] array, @Nonnull IndexedIntPredicate predicate) {
        for (int i = 0; i < array.length; i++) {
            int v = array[i];
            if (predicate.test(i, v)) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Returns the first index of the element for which the specified predicate returns {@code true} in the given array.
     * Each element will be passed as {@code int}. If no element passes the predicate, returns -1.
     *
     * @param array     the given array
     * @param predicate the specified predicate
     * @return the first index of the element for which the specified predicate returns {@code true} in the given array
     */
    public static int indexOf(char @Nonnull [] array, @Nonnull IndexedIntPredicate predicate) {
        for (int i = 0; i < array.length; i++) {
            int v = array[i];
            if (predicate.test(i, v)) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Returns the first index of the element for which the specified predicate returns {@code true} in the given array.
     * If no element passes the predicate, returns -1.
     *
     * @param array     the given array
     * @param predicate the specified predicate
     * @return the first index of the element for which the specified predicate returns {@code true} in the given array
     */
    public static int indexOf(int @Nonnull [] array, @Nonnull IndexedIntPredicate predicate) {
        for (int i = 0; i < array.length; i++) {
            int v = array[i];
            if (predicate.test(i, v)) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Returns the first index of the element for which the specified predicate returns {@code true} in the given array.
     * If no element passes the predicate, returns -1.
     *
     * @param array     the given array
     * @param predicate the specified predicate
     * @return the first index of the element for which the specified predicate returns {@code true} in the given array
     */
    public static int indexOf(long @Nonnull [] array, @Nonnull IndexedLongPredicate predicate) {
        for (int i = 0; i < array.length; i++) {
            long v = array[i];
            if (predicate.test(i, v)) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Returns the first index of the element for which the specified predicate returns {@code true} in the given array.
     * Each element will be passed as {@code double}. If no element passes the predicate, returns -1.
     *
     * @param array     the given array
     * @param predicate the specified predicate
     * @return the first index of the element for which the specified predicate returns {@code true} in the given array
     */
    public static int indexOf(float @Nonnull [] array, @Nonnull IndexedDoublePredicate predicate) {
        for (int i = 0; i < array.length; i++) {
            double v = array[i];
            if (predicate.test(i, v)) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Returns the first index of the element for which the specified predicate returns {@code true} in the given array.
     * If no element passes the predicate, returns -1.
     *
     * @param array     the given array
     * @param predicate the specified predicate
     * @return the first index of the element for which the specified predicate returns {@code true} in the given array
     */
    public static int indexOf(double @Nonnull [] array, @Nonnull IndexedDoublePredicate predicate) {
        for (int i = 0; i < array.length; i++) {
            double v = array[i];
            if (predicate.test(i, v)) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Returns the last index of the element which equals the specified value via {@link Fj#equals(Object, Object)} at
     * the given array. If none of the elements found, returns -1.
     * <p>
     * It is the reverse order method of the {@link #indexOf(Object[], Object)}.
     *
     * @param array the given array
     * @param value the specified value
     * @param <T>   the type of elements
     * @return the last index of the element which equals the specified value via {@link Fj#equals(Object, Object)} at
     * the given array
     */
    public static <T> int lastIndexOf(T @Nonnull [] array, T value) {
        for (int i = array.length - 1; i >= 0; i--) {
            if (Fj.equals(array[i], value)) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Returns the last index of the element which equals the specified value at the given array. If none of the
     * elements found, returns -1.
     * <p>
     * It is the reverse order method of the {@link #indexOf(boolean[], boolean)}.
     *
     * @param array the given array
     * @param value the specified value
     * @return the last index of the element which equals the specified value at the given array
     */
    public static int lastIndexOf(boolean @Nonnull [] array, boolean value) {
        for (int i = array.length - 1; i >= 0; i--) {
            if (array[i] == value) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Returns the last index of the element which equals the specified value at the given array. Each element will be
     * passed as {@code int}. If none of the elements found, returns -1.
     * <p>
     * It is the reverse order method of the {@link #indexOf(byte[], byte)}.
     *
     * @param array the given array
     * @param value the specified value
     * @return the last index of the element which equals the specified value at the given array
     */
    public static int lastIndexOf(byte @Nonnull [] array, byte value) {
        for (int i = array.length - 1; i >= 0; i--) {
            if (array[i] == value) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Returns the last index of the element which equals the specified value at the given array. Each element will be
     * passed as {@code int}. If none of the elements found, returns -1.
     * <p>
     * It is the reverse order method of the {@link #indexOf(short[], short)}.
     *
     * @param array the given array
     * @param value the specified value
     * @return the last index of the element which equals the specified value at the given array
     */
    public static int lastIndexOf(short @Nonnull [] array, short value) {
        for (int i = array.length - 1; i >= 0; i--) {
            if (array[i] == value) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Returns the last index of the element which equals the specified value at the given array. Each element will be
     * passed as {@code int}. If none of the elements found, returns -1.
     * <p>
     * It is the reverse order method of the {@link #indexOf(char[], char)}.
     *
     * @param array the given array
     * @param value the specified value
     * @return the last index of the element which equals the specified value at the given array
     */
    public static int lastIndexOf(char @Nonnull [] array, char value) {
        for (int i = array.length - 1; i >= 0; i--) {
            if (array[i] == value) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Returns the last index of the element which equals the specified value at the given array. If none of the
     * elements found, returns -1.
     * <p>
     * It is the reverse order method of the {@link #indexOf(int[], int)}.
     *
     * @param array the given array
     * @param value the specified value
     * @return the last index of the element which equals the specified value at the given array
     */
    public static int lastIndexOf(int @Nonnull [] array, int value) {
        for (int i = array.length - 1; i >= 0; i--) {
            if (array[i] == value) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Returns the last index of the element which equals the specified value at the given array. If none of the
     * elements found, returns -1.
     * <p>
     * It is the reverse order method of the {@link #indexOf(long[], long)}.
     *
     * @param array the given array
     * @param value the specified value
     * @return the last index of the element which equals the specified value at the given array
     */
    public static int lastIndexOf(long @Nonnull [] array, long value) {
        for (int i = array.length - 1; i >= 0; i--) {
            if (array[i] == value) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Returns the last index of the element which equals the specified value at the given array. Each element will be
     * passed as {@code double}. If none of the elements found, returns -1.
     * <p>
     * It is the reverse order method of the {@link #indexOf(float[], float)}.
     *
     * @param array the given array
     * @param value the specified value
     * @return the last index of the element which equals the specified value at the given array
     */
    public static int lastIndexOf(float @Nonnull [] array, float value) {
        for (int i = array.length - 1; i >= 0; i--) {
            if (array[i] == value) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Returns the last index of the element which equals the specified value at the given array. If none of the
     * elements found, returns -1.
     * <p>
     * It is the reverse order method of the {@link #indexOf(double[], double)}.
     *
     * @param array the given array
     * @param value the specified value
     * @return the last index of the element which equals the specified value at the given array
     */
    public static int lastIndexOf(double @Nonnull [] array, double value) {
        for (int i = array.length - 1; i >= 0; i--) {
            if (array[i] == value) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Returns the last index of the element for which the specified predicate returns {@code true} in the given array.
     * If no element passes the predicate, returns -1.
     * <p>
     * It is the reverse order method of the {@link #indexOf(Object[], IndexedPredicate)}.
     *
     * @param array     the given array
     * @param predicate the specified predicate
     * @param <T>       the type of elements
     * @return the last index of the element for which the specified predicate returns {@code true} in the given array
     */
    public static <T> int lastIndexOf(T @Nonnull [] array, @Nonnull IndexedPredicate<T> predicate) {
        for (int i = array.length - 1; i >= 0; i--) {
            if (predicate.test(i, array[i])) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Returns the last index of the element for which the specified predicate returns {@code true} in the given array.
     * If the element is {@code true}, the passed argument is 1, otherwise 0.
     * If no element passes the predicate, returns -1.
     * <p>
     * It is the reverse order method of the {@link #indexOf(boolean[], IndexedIntPredicate)}.
     *
     * @param array     the given array
     * @param predicate the specified predicate
     * @return the last index of the element for which the specified predicate returns {@code true} in the given array
     */
    public static int lastIndexOf(boolean @Nonnull [] array, @Nonnull IndexedIntPredicate predicate) {
        for (int i = array.length - 1; i >= 0; i--) {
            int v = array[i] ? 1 : 0;
            if (predicate.test(i, v)) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Returns the last index of the element for which the specified predicate returns {@code true} in the given array.
     * Each element will be passed as {@code int}. If no element passes the predicate, returns -1.
     * <p>
     * It is the reverse order method of the {@link #indexOf(byte[], IndexedIntPredicate)}.
     *
     * @param array     the given array
     * @param predicate the specified predicate
     * @return the last index of the element for which the specified predicate returns {@code true} in the given array
     */
    public static int lastIndexOf(byte @Nonnull [] array, @Nonnull IndexedIntPredicate predicate) {
        for (int i = array.length - 1; i >= 0; i--) {
            int v = array[i];
            if (predicate.test(i, v)) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Returns the last index of the element for which the specified predicate returns {@code true} in the given array.
     * Each element will be passed as {@code int}. If no element passes the predicate, returns -1.
     * <p>
     * It is the reverse order method of the {@link #indexOf(short[], IndexedIntPredicate)}.
     *
     * @param array     the given array
     * @param predicate the specified predicate
     * @return the last index of the element for which the specified predicate returns {@code true} in the given array
     */
    public static int lastIndexOf(short @Nonnull [] array, @Nonnull IndexedIntPredicate predicate) {
        for (int i = array.length - 1; i >= 0; i--) {
            int v = array[i];
            if (predicate.test(i, v)) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Returns the last index of the element for which the specified predicate returns {@code true} in the given array.
     * Each element will be passed as {@code int}. If no element passes the predicate, returns -1.
     * <p>
     * It is the reverse order method of the {@link #indexOf(char[], IndexedIntPredicate)}.
     *
     * @param array     the given array
     * @param predicate the specified predicate
     * @return the last index of the element for which the specified predicate returns {@code true} in the given array
     */
    public static int lastIndexOf(char @Nonnull [] array, @Nonnull IndexedIntPredicate predicate) {
        for (int i = array.length - 1; i >= 0; i--) {
            int v = array[i];
            if (predicate.test(i, v)) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Returns the last index of the element for which the specified predicate returns {@code true} in the given array.
     * If no element passes the predicate, returns -1.
     * <p>
     * It is the reverse order method of the {@link #indexOf(int[], IndexedIntPredicate)}.
     *
     * @param array     the given array
     * @param predicate the specified predicate
     * @return the last index of the element for which the specified predicate returns {@code true} in the given array
     */
    public static int lastIndexOf(int @Nonnull [] array, @Nonnull IndexedIntPredicate predicate) {
        for (int i = array.length - 1; i >= 0; i--) {
            int v = array[i];
            if (predicate.test(i, v)) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Returns the last index of the element for which the specified predicate returns {@code true} in the given array.
     * If no element passes the predicate, returns -1.
     * <p>
     * It is the reverse order method of the {@link #indexOf(long[], IndexedLongPredicate)}.
     *
     * @param array     the given array
     * @param predicate the specified predicate
     * @return the last index of the element for which the specified predicate returns {@code true} in the given array
     */
    public static int lastIndexOf(long @Nonnull [] array, @Nonnull IndexedLongPredicate predicate) {
        for (int i = array.length - 1; i >= 0; i--) {
            long v = array[i];
            if (predicate.test(i, v)) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Returns the last index of the element for which the specified predicate returns {@code true} in the given array.
     * Each element will be passed as {@code double}. If no element passes the predicate, returns -1.
     * <p>
     * It is the reverse order method of the {@link #indexOf(float[], IndexedDoublePredicate)}.
     *
     * @param array     the given array
     * @param predicate the specified predicate
     * @return the last index of the element for which the specified predicate returns {@code true} in the given array
     */
    public static int lastIndexOf(float @Nonnull [] array, @Nonnull IndexedDoublePredicate predicate) {
        for (int i = array.length - 1; i >= 0; i--) {
            double v = array[i];
            if (predicate.test(i, v)) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Returns the last index of the element for which the specified predicate returns {@code true} in the given array.
     * If no element passes the predicate, returns -1.
     * <p>
     * It is the reverse order method of the {@link #indexOf(double[], IndexedDoublePredicate)}.
     *
     * @param array     the given array
     * @param predicate the specified predicate
     * @return the last index of the element for which the specified predicate returns {@code true} in the given array
     */
    public static int lastIndexOf(double @Nonnull [] array, @Nonnull IndexedDoublePredicate predicate) {
        for (int i = array.length - 1; i >= 0; i--) {
            double v = array[i];
            if (predicate.test(i, v)) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Returns the given variable arguments as an array.
     *
     * @param elements the given variable arguments
     * @param <T>      the type of elements
     * @return the given variable arguments as an array
     */
    @SafeVarargs
    public static <T> T @Nonnull [] array(T @Nonnull ... elements) {
        return elements;
    }

    /**
     * Returns a read-only list backed by the given array. The list itself cannot be modified, but changes to the
     * backing array write through to it. The returned list is serializable and implements {@link RandomAccess}.
     *
     * @param array the given array
     * @param <T>   the type of elements
     * @return a read-only list backed by the given array
     */
    @SafeVarargs
    public static <T> @Nonnull @Unmodifiable List<T> list(T @Nonnull @RetainedParam ... array) {
        return unmodifiableArrayList(array);
    }

    /**
     * Returns a read-only list backed by the given array. The list itself cannot be modified, but changes to the
     * backing array write through to it. The returned list is serializable and implements {@link RandomAccess}.
     *
     * @param array the given array
     * @return a read-only list backed by the given array
     */
    public static @Nonnull @Unmodifiable List<@Nonnull Boolean> booleanList(boolean @Nonnull @RetainedParam ... array) {
        return unmodifiableArrayList(array);
    }

    /**
     * Returns a read-only list backed by the given array. The list itself cannot be modified, but changes to the
     * backing array write through to it. The returned list is serializable and implements {@link RandomAccess}.
     *
     * @param array the given array
     * @return a read-only list backed by the given array
     */
    public static @Nonnull @Unmodifiable List<@Nonnull Byte> byteList(byte @Nonnull @RetainedParam ... array) {
        return unmodifiableArrayList(array);
    }

    /**
     * Returns a read-only list backed by the given array. The list itself cannot be modified, but changes to the
     * backing array write through to it. The returned list is serializable and implements {@link RandomAccess}.
     *
     * @param array the given array
     * @return a read-only list backed by the given array
     */
    public static @Nonnull @Unmodifiable List<@Nonnull Short> shortList(short @Nonnull @RetainedParam ... array) {
        return unmodifiableArrayList(array);
    }

    /**
     * Returns a read-only list backed by the given array. The list itself cannot be modified, but changes to the
     * backing array write through to it. The returned list is serializable and implements {@link RandomAccess}.
     *
     * @param array the given array
     * @return a read-only list backed by the given array
     */
    public static @Nonnull @Unmodifiable List<@Nonnull Character> charList(char @Nonnull @RetainedParam ... array) {
        return unmodifiableArrayList(array);
    }

    /**
     * Returns a read-only list backed by the given array. The list itself cannot be modified, but changes to the
     * backing array write through to it. The returned list is serializable and implements {@link RandomAccess}.
     *
     * @param array the given array
     * @return a read-only list backed by the given array
     */
    public static @Nonnull @Unmodifiable List<@Nonnull Integer> intList(int @Nonnull @RetainedParam ... array) {
        return unmodifiableArrayList(array);
    }

    /**
     * Returns a read-only list backed by the given array. The list itself cannot be modified, but changes to the
     * backing array write through to it. The returned list is serializable and implements {@link RandomAccess}.
     *
     * @param array the given array
     * @return a read-only list backed by the given array
     */
    public static @Nonnull @Unmodifiable List<@Nonnull Long> longList(long @Nonnull @RetainedParam ... array) {
        return unmodifiableArrayList(array);
    }

    /**
     * Returns a read-only list backed by the given array. The list itself cannot be modified, but changes to the
     * backing array write through to it. The returned list is serializable and implements {@link RandomAccess}.
     *
     * @param array the given array
     * @return a read-only list backed by the given array
     */
    public static @Nonnull @Unmodifiable List<@Nonnull Float> floatList(float @Nonnull @RetainedParam ... array) {
        return unmodifiableArrayList(array);
    }

    /**
     * Returns a read-only list backed by the given array. The list itself cannot be modified, but changes to the
     * backing array write through to it. The returned list is serializable and implements {@link RandomAccess}.
     *
     * @param array the given array
     * @return a read-only list backed by the given array
     */
    public static @Nonnull @Unmodifiable List<@Nonnull Double> doubleList(double @Nonnull @RetainedParam ... array) {
        return unmodifiableArrayList(array);
    }

    /**
     * Returns a fixed-size list backed by the given array. Changes to the returned list "write through" to the array,
     * and vice versa. The returned list is serializable and implements {@link RandomAccess}.
     *
     * @param array the given array
     * @return a fixed-size list backed by the given array
     */
    public static @Nonnull List<@Nonnull Boolean> asList(boolean @Nonnull @RetainedParam ... array) {
        return arrayList(array);
    }

    /**
     * Returns a fixed-size list backed by the given array. Changes to the returned list "write through" to the array,
     * and vice versa. The returned list is serializable and implements {@link RandomAccess}.
     *
     * @param array the given array
     * @return a fixed-size list backed by the given array
     */
    public static @Nonnull List<@Nonnull Byte> asList(byte @Nonnull @RetainedParam ... array) {
        return arrayList(array);
    }

    /**
     * Returns a fixed-size list backed by the given array. Changes to the returned list "write through" to the array,
     * and vice versa. The returned list is serializable and implements {@link RandomAccess}.
     *
     * @param array the given array
     * @return a fixed-size list backed by the given array
     */
    public static @Nonnull List<@Nonnull Short> asList(short @Nonnull @RetainedParam ... array) {
        return arrayList(array);
    }

    /**
     * Returns a fixed-size list backed by the given array. Changes to the returned list "write through" to the array,
     * and vice versa. The returned list is serializable and implements {@link RandomAccess}.
     *
     * @param array the given array
     * @return a fixed-size list backed by the given array
     */
    public static @Nonnull List<@Nonnull Character> asList(char @Nonnull @RetainedParam ... array) {
        return arrayList(array);
    }

    /**
     * Returns a fixed-size list backed by the given array. Changes to the returned list "write through" to the array,
     * and vice versa. The returned list is serializable and implements {@link RandomAccess}.
     *
     * @param array the given array
     * @return a fixed-size list backed by the given array
     */
    public static @Nonnull List<@Nonnull Integer> asList(int @Nonnull @RetainedParam ... array) {
        return arrayList(array);
    }

    /**
     * Returns a fixed-size list backed by the given array. Changes to the returned list "write through" to the array,
     * and vice versa. The returned list is serializable and implements {@link RandomAccess}.
     *
     * @param array the given array
     * @return a fixed-size list backed by the given array
     */
    public static @Nonnull List<@Nonnull Long> asList(long @Nonnull @RetainedParam ... array) {
        return arrayList(array);
    }

    /**
     * Returns a fixed-size list backed by the given array. Changes to the returned list "write through" to the array,
     * and vice versa. The returned list is serializable and implements {@link RandomAccess}.
     *
     * @param array the given array
     * @return a fixed-size list backed by the given array
     */
    public static @Nonnull List<@Nonnull Float> asList(float @Nonnull @RetainedParam ... array) {
        return arrayList(array);
    }

    /**
     * Returns a fixed-size list backed by the given array. Changes to the returned list "write through" to the array,
     * and vice versa. The returned list is serializable and implements {@link RandomAccess}.
     *
     * @param array the given array
     * @return a fixed-size list backed by the given array
     */
    public static @Nonnull List<@Nonnull Double> asList(double @Nonnull @RetainedParam ... array) {
        return arrayList(array);
    }

    private static @Nonnull List<@Nonnull Boolean> arrayList(boolean @Nonnull @RetainedParam [] array) {
        return new BooleanArrayList(array);
    }

    private static @Nonnull List<@Nonnull Byte> arrayList(byte @Nonnull @RetainedParam [] array) {
        return new ByteArrayList(array);
    }

    private static @Nonnull List<@Nonnull Short> arrayList(short @Nonnull @RetainedParam [] array) {
        return new ShortArrayList(array);
    }

    private static @Nonnull List<@Nonnull Character> arrayList(char @Nonnull @RetainedParam [] array) {
        return new CharArrayList(array);
    }

    private static @Nonnull List<@Nonnull Integer> arrayList(int @Nonnull @RetainedParam [] array) {
        return new IntArrayList(array);
    }

    private static @Nonnull List<@Nonnull Long> arrayList(long @Nonnull @RetainedParam [] array) {
        return new LongArrayList(array);
    }

    private static @Nonnull List<@Nonnull Float> arrayList(float @Nonnull @RetainedParam [] array) {
        return new FloatArrayList(array);
    }

    private static @Nonnull List<@Nonnull Double> arrayList(double @Nonnull @RetainedParam [] array) {
        return new DoubleArrayList(array);
    }

    private static <T> @Nonnull @Unmodifiable List<T> unmodifiableArrayList(
        T @Nonnull @RetainedParam [] array
    ) {
        return ArrayKit.isEmpty(array) ? Collections.emptyList() : new UnmodifiableList<>(array);
    }

    private static @Nonnull @Unmodifiable List<@Nonnull Boolean> unmodifiableArrayList(
        boolean @Nonnull @RetainedParam [] array
    ) {
        return ArrayKit.isEmpty(array) ? Collections.emptyList() : new BooleanUnmodifiableList(array);
    }

    private static @Nonnull @Unmodifiable List<@Nonnull Byte> unmodifiableArrayList(
        byte @Nonnull @RetainedParam [] array
    ) {
        return ArrayKit.isEmpty(array) ? Collections.emptyList() : new ByteUnmodifiableList(array);
    }

    private static @Nonnull @Unmodifiable List<@Nonnull Short> unmodifiableArrayList(
        short @Nonnull @RetainedParam [] array
    ) {
        return ArrayKit.isEmpty(array) ? Collections.emptyList() : new ShortUnmodifiableList(array);
    }

    private static @Nonnull @Unmodifiable List<@Nonnull Character> unmodifiableArrayList(
        char @Nonnull @RetainedParam [] array
    ) {
        return ArrayKit.isEmpty(array) ? Collections.emptyList() : new CharUnmodifiableList(array);
    }

    private static @Nonnull @Unmodifiable List<@Nonnull Integer> unmodifiableArrayList(
        int @Nonnull @RetainedParam [] array
    ) {
        return ArrayKit.isEmpty(array) ? Collections.emptyList() : new IntUnmodifiableList(array);
    }

    private static @Nonnull @Unmodifiable List<@Nonnull Long> unmodifiableArrayList(
        long @Nonnull @RetainedParam [] array
    ) {
        return ArrayKit.isEmpty(array) ? Collections.emptyList() : new LongUnmodifiableList(array);
    }

    private static @Nonnull @Unmodifiable List<@Nonnull Float> unmodifiableArrayList(
        float @Nonnull @RetainedParam [] array
    ) {
        return ArrayKit.isEmpty(array) ? Collections.emptyList() : new FloatUnmodifiableList(array);
    }

    private static @Nonnull @Unmodifiable List<@Nonnull Double> unmodifiableArrayList(
        double @Nonnull @RetainedParam [] array
    ) {
        return ArrayKit.isEmpty(array) ? Collections.emptyList() : new DoubleUnmodifiableList(array);
    }

    private static final class BooleanArrayList
        extends AbstractList<@Nonnull Boolean> implements RandomAccess, Serializable {

        private final boolean @Nonnull [] array;

        private BooleanArrayList(boolean @Nonnull @RetainedParam [] array) {
            this.array = array;
        }

        @Override
        public @Nonnull Boolean get(int index) {
            return array[index];
        }

        @Override
        public @Nonnull Boolean set(int index, @Nonnull Boolean element) {
            Boolean old = array[index];
            array[index] = element;
            return old;
        }

        @Override
        public int size() {
            return array.length;
        }
    }

    private static final class ByteArrayList
        extends AbstractList<@Nonnull Byte> implements RandomAccess, Serializable {

        private final byte @Nonnull [] array;

        private ByteArrayList(byte @Nonnull @RetainedParam [] array) {
            this.array = array;
        }

        @Override
        public @Nonnull Byte get(int index) {
            return array[index];
        }

        @Override
        public @Nonnull Byte set(int index, @Nonnull Byte element) {
            Byte old = array[index];
            array[index] = element;
            return old;
        }

        @Override
        public int size() {
            return array.length;
        }
    }

    private static final class ShortArrayList
        extends AbstractList<@Nonnull Short> implements RandomAccess, Serializable {

        private final short @Nonnull [] array;

        private ShortArrayList(short @Nonnull @RetainedParam [] array) {
            this.array = array;
        }

        @Override
        public @Nonnull Short get(int index) {
            return array[index];
        }

        @Override
        public @Nonnull Short set(int index, @Nonnull Short element) {
            short old = array[index];
            array[index] = element;
            return old;
        }

        @Override
        public int size() {
            return array.length;
        }
    }

    private static final class CharArrayList
        extends AbstractList<@Nonnull Character> implements RandomAccess, Serializable {

        private final char @Nonnull [] array;

        private CharArrayList(char @Nonnull @RetainedParam [] array) {
            this.array = array;
        }

        @Override
        public @Nonnull Character get(int index) {
            return array[index];
        }

        @Override
        public @Nonnull Character set(int index, @Nonnull Character element) {
            Character old = array[index];
            array[index] = element;
            return old;
        }

        @Override
        public int size() {
            return array.length;
        }
    }

    private static final class IntArrayList
        extends AbstractList<@Nonnull Integer> implements RandomAccess, Serializable {

        private final int @Nonnull [] array;

        private IntArrayList(int @Nonnull @RetainedParam [] array) {
            this.array = array;
        }

        @Override
        public @Nonnull Integer get(int index) {
            return array[index];
        }

        @Override
        public @Nonnull Integer set(int index, @Nonnull Integer element) {
            Integer old = array[index];
            array[index] = element;
            return old;
        }

        @Override
        public int size() {
            return array.length;
        }
    }

    private static final class LongArrayList
        extends AbstractList<@Nonnull Long> implements RandomAccess, Serializable {

        private final long @Nonnull [] array;

        private LongArrayList(long @Nonnull @RetainedParam [] array) {
            this.array = array;
        }

        @Override
        public @Nonnull Long get(int index) {
            return array[index];
        }

        @Override
        public @Nonnull Long set(int index, @Nonnull Long element) {
            Long old = array[index];
            array[index] = element;
            return old;
        }

        @Override
        public int size() {
            return array.length;
        }
    }

    private static final class FloatArrayList
        extends AbstractList<@Nonnull Float> implements RandomAccess, Serializable {

        private final float @Nonnull [] array;

        private FloatArrayList(float @Nonnull @RetainedParam [] array) {
            this.array = array;
        }

        @Override
        public @Nonnull Float get(int index) {
            return array[index];
        }

        @Override
        public @Nonnull Float set(int index, @Nonnull Float element) {
            Float old = array[index];
            array[index] = element;
            return old;
        }

        @Override
        public int size() {
            return array.length;
        }
    }

    private static final class DoubleArrayList
        extends AbstractList<@Nonnull Double> implements RandomAccess, Serializable {

        private final double @Nonnull [] array;

        private DoubleArrayList(double @Nonnull @RetainedParam [] array) {
            this.array = array;
        }

        @Override
        public @Nonnull Double get(int index) {
            return array[index];
        }

        @Override
        public @Nonnull Double set(int index, @Nonnull Double element) {
            Double old = array[index];
            array[index] = element;
            return old;
        }

        @Override
        public int size() {
            return array.length;
        }
    }

    @Unmodifiable
    private static final class UnmodifiableList<T>
        extends AbstractList<T> implements RandomAccess, Serializable {

        private final T @Nonnull [] array;

        private UnmodifiableList(T @Nonnull @RetainedParam [] array) {
            this.array = array;
        }

        @Override
        public T get(int index) {
            return array[index];
        }

        @Override
        public int size() {
            return array.length;
        }
    }

    @Unmodifiable
    private static final class BooleanUnmodifiableList
        extends AbstractList<@Nonnull Boolean> implements RandomAccess, Serializable {

        private final boolean @Nonnull [] array;

        private BooleanUnmodifiableList(boolean @Nonnull @RetainedParam [] array) {
            this.array = array;
        }

        @Override
        public @Nonnull Boolean get(int index) {
            return array[index];
        }

        @Override
        public int size() {
            return array.length;
        }
    }

    @Unmodifiable
    private static final class ByteUnmodifiableList
        extends AbstractList<@Nonnull Byte> implements RandomAccess, Serializable {

        private final byte @Nonnull [] array;

        private ByteUnmodifiableList(byte @Nonnull @RetainedParam [] array) {
            this.array = array;
        }

        @Override
        public @Nonnull Byte get(int index) {
            return array[index];
        }

        @Override
        public int size() {
            return array.length;
        }
    }

    @Unmodifiable
    private static final class ShortUnmodifiableList
        extends AbstractList<@Nonnull Short> implements RandomAccess, Serializable {

        private final short @Nonnull [] array;

        private ShortUnmodifiableList(short @Nonnull @RetainedParam [] array) {
            this.array = array;
        }

        @Override
        public @Nonnull Short get(int index) {
            return array[index];
        }

        @Override
        public int size() {
            return array.length;
        }
    }

    @Unmodifiable
    private static final class CharUnmodifiableList
        extends AbstractList<@Nonnull Character> implements RandomAccess, Serializable {

        private final char @Nonnull [] array;

        private CharUnmodifiableList(char @Nonnull @RetainedParam [] array) {
            this.array = array;
        }

        @Override
        public @Nonnull Character get(int index) {
            return array[index];
        }

        @Override
        public int size() {
            return array.length;
        }
    }

    @Unmodifiable
    private static final class IntUnmodifiableList
        extends AbstractList<@Nonnull Integer> implements RandomAccess, Serializable {

        private final int @Nonnull [] array;

        private IntUnmodifiableList(int @Nonnull @RetainedParam [] array) {
            this.array = array;
        }

        @Override
        public @Nonnull Integer get(int index) {
            return array[index];
        }

        @Override
        public int size() {
            return array.length;
        }
    }

    @Unmodifiable
    private static final class LongUnmodifiableList
        extends AbstractList<@Nonnull Long> implements RandomAccess, Serializable {

        private final long @Nonnull [] array;

        private LongUnmodifiableList(long @Nonnull @RetainedParam [] array) {
            this.array = array;
        }

        @Override
        public @Nonnull Long get(int index) {
            return array[index];
        }

        @Override
        public int size() {
            return array.length;
        }
    }

    @Unmodifiable
    private static final class FloatUnmodifiableList
        extends AbstractList<@Nonnull Float> implements RandomAccess, Serializable {

        private final float @Nonnull [] array;

        private FloatUnmodifiableList(float @Nonnull @RetainedParam [] array) {
            this.array = array;
        }

        @Override
        public @Nonnull Float get(int index) {
            return array[index];
        }

        @Override
        public int size() {
            return array.length;
        }
    }

    @Unmodifiable
    private static final class DoubleUnmodifiableList
        extends AbstractList<@Nonnull Double> implements RandomAccess, Serializable {

        private final double @Nonnull [] array;

        private DoubleUnmodifiableList(double @Nonnull @RetainedParam [] array) {
            this.array = array;
        }

        @Override
        public @Nonnull Double get(int index) {
            return array[index];
        }

        @Override
        public int size() {
            return array.length;
        }
    }

    private ArrayKit() {
    }
}
