package space.sunqian.fj.base.lang;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;

/**
 * A mutable three-element tuple: {@code [t0, t1, t2]}, the mutable version of {@link Tuple3}.
 * <p>
 * The elements may be {@code null}. Mutating a tuple that is used as a map key breaks the lookup.
 *
 * @param <T0> the type of the first element
 * @param <T1> the type of the second element
 * @param <T2> the type of the third element
 * @author sunqian
 */
public final class MTuple3<T0, T1, T2> extends Tuple3<T0, T1, T2> {

    /**
     * Returns a mutable tuple with the given elements.
     *
     * @param t0   the first element
     * @param t1   the second element
     * @param t2   the third element
     * @param <T0> the type of the first element
     * @param <T1> the type of the second element
     * @param <T2> the type of the third element
     * @return a mutable tuple with the given elements
     */
    public static <T0, T1, T2> @Nonnull MTuple3<T0, T1, T2> of(
        @Nullable T0 t0, @Nullable T1 t1, @Nullable T2 t2
    ) {
        return new MTuple3<>(t0, t1, t2);
    }

    /**
     * Returns a mutable tuple whose elements are all {@code null}.
     *
     * @param <T0> the type of the first element
     * @param <T1> the type of the second element
     * @param <T2> the type of the third element
     * @return a mutable tuple whose elements are all {@code null}
     */
    public static <T0, T1, T2> @Nonnull MTuple3<T0, T1, T2> newTuple() {
        return new MTuple3<>(null, null, null);
    }

    private MTuple3(@Nullable T0 t0, @Nullable T1 t1, @Nullable T2 t2) {
        super(t0, t1, t2);
    }

    /**
     * Sets the first element.
     *
     * @param t0 the new first element
     * @return this tuple itself
     */
    public @Nonnull MTuple3<T0, T1, T2> set0(@Nullable T0 t0) {
        set0Value(t0);
        return this;
    }

    /**
     * Sets the second element.
     *
     * @param t1 the new second element
     * @return this tuple itself
     */
    public @Nonnull MTuple3<T0, T1, T2> set1(@Nullable T1 t1) {
        set1Value(t1);
        return this;
    }

    /**
     * Sets the third element.
     *
     * @param t2 the new third element
     * @return this tuple itself
     */
    public @Nonnull MTuple3<T0, T1, T2> set2(@Nullable T2 t2) {
        set2Value(t2);
        return this;
    }

    /**
     * Returns a clone of this tuple with the current elements.
     *
     * @return a clone of this tuple
     */
    @SuppressWarnings("MethodDoesntCallSuperMethod")
    @Override
    public @Nonnull MTuple3<T0, T1, T2> clone() {
        return new MTuple3<>(get0(), get1(), get2());
    }
}
