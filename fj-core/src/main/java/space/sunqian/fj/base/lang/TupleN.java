package space.sunqian.fj.base.lang;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.annotation.Unmodifiable;
import space.sunqian.fj.base.CheckKit;

import java.util.Arrays;
import java.util.Objects;

/**
 * A read-only tuple of N elements of the same type: {@code [v0, v1, ...]}. The elements may be {@code null}.
 * <p>
 * Unlike {@link Tuple2} to {@link Tuple5}, the number of elements is determined at construction. Use {@link #get(int)}
 * for a typed element. This class is the read-only base of {@link MTupleN}; a tuple created by {@link #of(Object...)}
 * never changes.
 *
 * @param <T> the type of the elements
 * @author sunqian
 */
@Unmodifiable
public class TupleN<T> {

    /**
     * Returns a tuple with the given elements.
     *
     * @param values the elements of the tuple, may contain {@code null}
     * @param <T>    the type of the elements
     * @return a tuple with the given elements
     */
    @SafeVarargs
    public static <T> @Nonnull TupleN<T> of(T @Nonnull ... values) {
        return new TupleN<>(values);
    }

    private final T @Nonnull [] values;

    /**
     * Constructs a tuple with a copy of the given elements.
     *
     * @param values the elements of the tuple, may contain {@code null}
     */
    @SuppressWarnings("unchecked")
    protected TupleN(T @Nonnull [] values) {
        this.values = (T[]) Arrays.copyOf(values, values.length, Object[].class);
    }

    /**
     * Returns the number of elements in this tuple.
     *
     * @return the number of elements
     */
    public int size() {
        return values.length;
    }

    /**
     * Returns the element at the given index.
     *
     * @param index the zero-based element index
     * @return the element at the given index, may be {@code null}
     * @throws IndexOutOfBoundsException if the index is out of range
     */
    public T get(int index) throws IndexOutOfBoundsException {
        checkIndex(index);
        return values[index];
    }

    /**
     * Replaces the element at the given index. Used by mutable subclasses.
     *
     * @param index the zero-based element index
     * @param value the new element
     * @throws IndexOutOfBoundsException if the index is out of range
     */
    protected final void setValue(int index, T value) throws IndexOutOfBoundsException {
        checkIndex(index);
        values[index] = value;
    }

    private void checkIndex(int index) throws IndexOutOfBoundsException {
        CheckKit.checkInBounds(index, 0, values.length);
    }

    /**
     * Returns a shallow copy of the internal element array.
     *
     * @return a copy of the internal element array
     */
    protected T @Nonnull [] cloneValues() {
        return values.clone();
    }

    /**
     * Returns whether the given object is a tuple with equal elements.
     *
     * @param o the given object to compare
     * @return whether the given object is equal to this tuple
     */
    @Override
    public boolean equals(@Nullable Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof TupleN)) {
            return false;
        }
        @SuppressWarnings("PatternVariableCanBeUsed")
        TupleN<?> other = (TupleN<?>) o;
        return Arrays.equals(values, other.values);
    }

    /**
     * Returns the hash code of this tuple, computed from its elements.
     *
     * @return the hash code of this tuple
     */
    @Override
    public int hashCode() {
        int result = 0;
        for (Object value : values) {
            result = 31 * result + Objects.hashCode(value);
        }
        return result;
    }

    /**
     * Returns the string representation of this tuple, in the form {@code [v0, v1, ...]}.
     *
     * @return the string representation of this tuple
     */
    @Override
    public @Nonnull String toString() {
        StringBuilder builder = new StringBuilder();
        builder.append('[');
        for (int i = 0; i < values.length; i++) {
            if (i > 0) {
                builder.append(", ");
            }
            builder.append(values[i]);
        }
        builder.append(']');
        return builder.toString();
    }
}
