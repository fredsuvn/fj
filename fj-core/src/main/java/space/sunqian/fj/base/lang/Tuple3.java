package space.sunqian.fj.base.lang;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;

import java.util.Objects;

/**
 * A read-only three-element tuple: {@code [t0, t1, t2]}.
 * <p>
 * The elements may be {@code null}. This class is the read-only base of {@link MTuple3}; a tuple created by
 * {@link #of(Object, Object, Object)} never changes.
 *
 * @param <T0> the type of the first element
 * @param <T1> the type of the second element
 * @param <T2> the type of the third element
 * @author sunqian
 */
public class Tuple3<T0, T1, T2> {

    /**
     * Returns a tuple with the given elements.
     *
     * @param t0   the first element
     * @param t1   the second element
     * @param t2   the third element
     * @param <T0> the type of the first element
     * @param <T1> the type of the second element
     * @param <T2> the type of the third element
     * @return a tuple with the given elements
     */
    public static <T0, T1, T2> @Nonnull Tuple3<T0, T1, T2> of(@Nullable T0 t0, @Nullable T1 t1, @Nullable T2 t2) {
        return new Tuple3<>(t0, t1, t2);
    }

    private T0 t0;
    private T1 t1;
    private T2 t2;

    /**
     * Constructs a tuple with the given elements.
     *
     * @param t0 the first element
     * @param t1 the second element
     * @param t2 the third element
     */
    protected Tuple3(@Nullable T0 t0, @Nullable T1 t1, @Nullable T2 t2) {
        this.t0 = t0;
        this.t1 = t1;
        this.t2 = t2;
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
     * Returns the third element.
     *
     * @return the third element, may be {@code null}
     */
    public @Nullable T2 get2() {
        return t2;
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
     * Replaces the third element. Used by mutable subclasses.
     *
     * @param t2 the new third element
     */
    protected final void set2Value(@Nullable T2 t2) {
        this.t2 = t2;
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
        if (!(o instanceof Tuple3<?, ?, ?>)) {
            return false;
        }
        @SuppressWarnings("PatternVariableCanBeUsed")
        Tuple3<?, ?, ?> other = (Tuple3<?, ?, ?>) o;
        return Objects.equals(get0(), other.get0())
            && Objects.equals(get1(), other.get1())
            && Objects.equals(get2(), other.get2());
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
        result = 31 * result + Objects.hashCode(get2());
        return result;
    }

    /**
     * Returns the string representation of this tuple, in the form {@code [t0, t1, t2]}.
     *
     * @return the string representation of this tuple
     */
    @Override
    public String toString() {
        return "[" + get0() + ", " + get1() + ", " + get2() + "]";
    }
}
