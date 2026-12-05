package space.sunqian.fj.base.lang;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;

/**
 * A mutable two-element tuple: {@code [t0, t1]}, the mutable version of {@link Tuple2}.
 * <p>
 * The elements may be {@code null}. Mutating a tuple that is used as a map key breaks the lookup.
 *
 * @param <T0> the type of the first element
 * @param <T1> the type of the second element
 * @author sunqian
 */
public final class MTuple2<T0, T1> extends Tuple2<T0, T1> {

    /**
     * Returns a mutable tuple with the given elements.
     *
     * @param t0   the first element
     * @param t1   the second element
     * @param <T0> the type of the first element
     * @param <T1> the type of the second element
     * @return a mutable tuple with the given elements
     */
    public static <T0, T1> @Nonnull MTuple2<T0, T1> of(@Nullable T0 t0, @Nullable T1 t1) {
        return new MTuple2<>(t0, t1);
    }

    /**
     * Returns a mutable tuple whose elements are both {@code null}.
     *
     * @param <T0> the type of the first element
     * @param <T1> the type of the second element
     * @return a mutable tuple whose elements are both {@code null}
     */
    public static <T0, T1> @Nonnull MTuple2<T0, T1> newTuple() {
        return new MTuple2<>(null, null);
    }

    private MTuple2(@Nullable T0 t0, @Nullable T1 t1) {
        super(t0, t1);
    }

    /**
     * Sets the first element.
     *
     * @param t0 the new first element
     * @return this tuple itself
     */
    public @Nonnull MTuple2<T0, T1> set0(@Nullable T0 t0) {
        set0Value(t0);
        return this;
    }

    /**
     * Sets the second element.
     *
     * @param t1 the new second element
     * @return this tuple itself
     */
    public @Nonnull MTuple2<T0, T1> set1(@Nullable T1 t1) {
        set1Value(t1);
        return this;
    }

    /**
     * Returns a clone of this tuple with the current elements.
     *
     * @return a clone of this tuple
     */
    @SuppressWarnings("MethodDoesntCallSuperMethod")
    @Override
    public @Nonnull MTuple2<T0, T1> clone() {
        return new MTuple2<>(get0(), get1());
    }
}
