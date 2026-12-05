package space.sunqian.fj.base.lang;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;

import java.util.Objects;

/**
 * A read-only two-element tuple: {@code [t0, t1]}.
 * <p>
 * The elements may be {@code null}. This class is the read-only base of {@link MTuple2}; a tuple created by
 * {@link #of(Object, Object)} never changes.
 *
 * @param <T0> the type of the first element
 * @param <T1> the type of the second element
 * @author sunqian
 */
public class Tuple2<T0, T1> {

    /**
     * Returns a tuple with the given elements.
     *
     * @param t0   the first element
     * @param t1   the second element
     * @param <T0> the type of the first element
     * @param <T1> the type of the second element
     * @return a tuple with the given elements
     */
    public static <T0, T1> @Nonnull Tuple2<T0, T1> of(@Nullable T0 t0, @Nullable T1 t1) {
        return new Tuple2<>(t0, t1);
    }

    private T0 t0;
    private T1 t1;

    /**
     * Constructs a tuple with the given elements.
     *
     * @param t0 the first element
     * @param t1 the second element
     */
    protected Tuple2(@Nullable T0 t0, @Nullable T1 t1) {
        this.t0 = t0;
        this.t1 = t1;
    }

    /**
     * Returns the first element.
     *
     * @return the first element, may be {@code null}
     */
    public @Nullable T0 get0() {
        return t0;
    }

    /**
     * Returns the second element.
     *
     * @return the second element, may be {@code null}
     */
    public @Nullable T1 get1() {
        return t1;
    }

    /**
     * Replaces the first element. Used by mutable subclasses.
     *
     * @param t0 the new first element
     */
    protected final void set0Value(@Nullable T0 t0) {
        this.t0 = t0;
    }

    /**
     * Replaces the second element. Used by mutable subclasses.
     *
     * @param t1 the new second element
     */
    protected final void set1Value(@Nullable T1 t1) {
        this.t1 = t1;
    }

    /**
     * Returns whether the given object is a tuple with equal elements.
     *
     * @param o the given object to compare
     * @return whether the given object is equal to this tuple
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Tuple2<?, ?>)) {
            return false;
        }
        @SuppressWarnings("PatternVariableCanBeUsed")
        Tuple2<?, ?> other = (Tuple2<?, ?>) o;
        return Objects.equals(get0(), other.get0()) && Objects.equals(get1(), other.get1());
    }

    /**
     * Returns the hash code of this tuple, computed from its elements.
     *
     * @return the hash code of this tuple
     */
    @Override
    public int hashCode() {
        int result = Objects.hashCode(get0());
        result = 31 * result + Objects.hashCode(get1());
        return result;
    }

    /**
     * Returns the string representation of this tuple, in the form {@code [t0, t1]}.
     *
     * @return the string representation of this tuple
     */
    @Override
    public String toString() {
        return "[" + get0() + ", " + get1() + "]";
    }
}
