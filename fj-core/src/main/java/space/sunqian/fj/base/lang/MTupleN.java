package space.sunqian.fj.base.lang;

import space.sunqian.annotation.Nonnull;

/**
 * A mutable tuple of N elements of the same type: {@code [v0, v1, ...]}, the mutable version of {@link TupleN}.
 * <p>
 * The elements may be {@code null}. Mutating a tuple that is used as a map key breaks the lookup.
 *
 * @param <T> the type of the elements
 * @author sunqian
 */
public final class MTupleN<T> extends TupleN<T> {

    /**
     * Returns a mutable tuple with the given elements.
     *
     * @param values the elements of the tuple, may contain {@code null}
     * @param <T>    the type of the elements
     * @return a mutable tuple with the given elements
     */
    @SafeVarargs
    public static <T> @Nonnull MTupleN<T> of(T @Nonnull ... values) {
        return new MTupleN<>(values);
    }

    /**
     * Returns a mutable tuple whose elements are all {@code null}.
     *
     * @param size the number of elements
     * @param <T>  the type of the elements
     * @return a mutable tuple whose elements are all {@code null}
     * @throws NegativeArraySizeException if the size is negative
     */
    @SuppressWarnings("unchecked")
    public static <T> @Nonnull MTupleN<T> newTuple(int size) throws NegativeArraySizeException {
        return new MTupleN<>((T[]) new Object[size]);
    }

    private MTupleN(T @Nonnull [] values) {
        super(values);
    }

    /**
     * Sets the element at the given index.
     *
     * @param index the zero-based element index
     * @param value the new element
     * @return this tuple itself
     * @throws IndexOutOfBoundsException if the index is out of range
     */
    public @Nonnull MTupleN<T> set(int index, T value) throws IndexOutOfBoundsException {
        setValue(index, value);
        return this;
    }

    /**
     * Returns a clone of this tuple with the current elements.
     *
     * @return a clone of this tuple
     */
    @SuppressWarnings("MethodDoesntCallSuperMethod")
    @Override
    public @Nonnull MTupleN<T> clone() {
        T[] values = cloneValues();
        return new MTupleN<>(values);
    }
}
