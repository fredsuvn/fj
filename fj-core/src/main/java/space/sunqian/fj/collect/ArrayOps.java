package space.sunqian.fj.collect;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.OutParam;

/**
 * Provides uniform access to the elements of an array of any component type.
 *
 * @author sunqian
 */
public interface ArrayOps {

    /**
     * Returns an {@code ArrayOps} for the given array type.
     *
     * @param arrayType the array type
     * @return an {@code ArrayOps} for the given array type
     * @throws IllegalArgumentException if the given array type is not an array type
     */
    static @Nonnull ArrayOps of(@Nonnull Class<?> arrayType) throws IllegalArgumentException {
        return ArrayOpsBack.of(arrayType);
    }

    /**
     * Returns the element at the specified index in the given array.
     *
     * @param array the given array; must be an instance of the array type used to create this {@code ArrayOps}
     * @param index the specified index of the element
     * @return the element at the specified index in the given array; non-null for a primitive array, and possibly
     * {@code null} for an object array whose element is {@code null}
     * @throws ArrayIndexOutOfBoundsException if the specified index is out of bounds
     */
    Object get(@Nonnull Object array, int index) throws ArrayIndexOutOfBoundsException;

    /**
     * Sets the element at the specified index in the given array.
     *
     * @param array the given array; must be an instance of the array type used to create this {@code ArrayOps}
     * @param index the specified index of the element
     * @param value the value to be set; must be assignable to the array's component type, or for a primitive
     *              array the corresponding non-null boxed value
     * @throws ArrayIndexOutOfBoundsException if the specified index is out of bounds
     */
    void set(@Nonnull @OutParam Object array, int index, Object value) throws ArrayIndexOutOfBoundsException;

    /**
     * Returns the length of the given array.
     *
     * @param array the given array; must be an instance of the array type used to create this {@code ArrayOps}
     * @return the length of the given array
     */
    int length(@Nonnull Object array);
}
