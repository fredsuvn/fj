package space.sunqian.fj.collect;

import space.sunqian.annotation.Nonnull;

/**
 * Provides uniform access to the elements of an array of any component type.
 *
 * @author sunqian
 */
public interface ArrayOperator {

    /**
     * Returns an {@code ArrayOperator} for the given array type.
     *
     * @param arrayType the array type
     * @return an {@code ArrayOperator} for the given array type
     * @throws IllegalArgumentException if the given array type is not an array type
     */
    static @Nonnull ArrayOperator of(@Nonnull Class<?> arrayType) throws IllegalArgumentException {
        return ArrayBack.operator(arrayType);
    }

    /**
     * Returns the element at the specified index in the given array.
     *
     * @param array the given array
     * @param index the specified index of the element
     * @return the element at the specified index in the given array
     * @throws ArrayIndexOutOfBoundsException if the specified index is out of bounds
     */
    Object get(@Nonnull Object array, int index) throws ArrayIndexOutOfBoundsException;

    /**
     * Sets the element at the specified index in the given array.
     *
     * @param array the given array
     * @param index the specified index of the element
     * @param value the value to be set
     * @throws ArrayIndexOutOfBoundsException if the specified index is out of bounds
     * @throws ClassCastException            if the value cannot be cast to the component type
     */
    void set(@Nonnull Object array, int index, Object value) throws ArrayIndexOutOfBoundsException;

    /**
     * Returns the length of the given array.
     *
     * @param array the given array
     * @return the length of the given array
     */
    int length(@Nonnull Object array);
}
