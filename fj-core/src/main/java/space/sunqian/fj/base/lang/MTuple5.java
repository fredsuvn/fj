package space.sunqian.fj.base.lang;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;

/**
 * A mutable five-element tuple: {@code [t0, t1, t2, t3, t4]}, the mutable version of {@link Tuple5}.
 * <p>
 * The elements may be {@code null}. Mutating a tuple that is used as a map key breaks the lookup.
 *
 * @param <T0> the type of the first element
 * @param <T1> the type of the second element
 * @param <T2> the type of the third element
 * @param <T3> the type of the fourth element
 * @param <T4> the type of the fifth element
 * @author sunqian
 */
public final class MTuple5<T0, T1, T2, T3, T4> extends Tuple5<T0, T1, T2, T3, T4> {

    /**
     * Returns a mutable tuple with the given elements.
     *
     * @param t0   the first element
     * @param t1   the second element
     * @param t2   the third element
     * @param t3   the fourth element
     * @param t4   the fifth element
     * @param <T0> the type of the first element
     * @param <T1> the type of the second element
     * @param <T2> the type of the third element
     * @param <T3> the type of the fourth element
     * @param <T4> the type of the fifth element
     * @return a mutable tuple with the given elements
     */
    public static <T0, T1, T2, T3, T4> @Nonnull MTuple5<T0, T1, T2, T3, T4> of(
        @Nullable T0 t0, @Nullable T1 t1, @Nullable T2 t2, @Nullable T3 t3, @Nullable T4 t4
    ) {
        return new MTuple5<>(t0, t1, t2, t3, t4);
    }

    /**
     * Returns a mutable tuple whose elements are all {@code null}.
     *
     * @param <T0> the type of the first element
     * @param <T1> the type of the second element
     * @param <T2> the type of the third element
     * @param <T3> the type of the fourth element
     * @param <T4> the type of the fifth element
     * @return a mutable tuple whose elements are all {@code null}
     */
    public static <T0, T1, T2, T3, T4> @Nonnull MTuple5<T0, T1, T2, T3, T4> newTuple() {
        return new MTuple5<>(null, null, null, null, null);
    }

    private MTuple5(
        @Nullable T0 t0, @Nullable T1 t1, @Nullable T2 t2, @Nullable T3 t3, @Nullable T4 t4
    ) {
        super(t0, t1, t2, t3, t4);
    }

    /**
     * Sets the first element.
     *
     * @param t0 the new first element
     * @return this tuple itself
     */
    public @Nonnull MTuple5<T0, T1, T2, T3, T4> set0(@Nullable T0 t0) {
        set0Value(t0);
        return this;
    }

    /**
     * Sets the second element.
     *
     * @param t1 the new second element
     * @return this tuple itself
     */
    public @Nonnull MTuple5<T0, T1, T2, T3, T4> set1(@Nullable T1 t1) {
        set1Value(t1);
        return this;
    }

    /**
     * Sets the third element.
     *
     * @param t2 the new third element
     * @return this tuple itself
     */
    public @Nonnull MTuple5<T0, T1, T2, T3, T4> set2(@Nullable T2 t2) {
        set2Value(t2);
        return this;
    }

    /**
     * Sets the fourth element.
     *
     * @param t3 the new fourth element
     * @return this tuple itself
     */
    public @Nonnull MTuple5<T0, T1, T2, T3, T4> set3(@Nullable T3 t3) {
        set3Value(t3);
        return this;
    }

    /**
     * Sets the fifth element.
     *
     * @param t4 the new fifth element
     * @return this tuple itself
     */
    public @Nonnull MTuple5<T0, T1, T2, T3, T4> set4(@Nullable T4 t4) {
        set4Value(t4);
        return this;
    }

    /**
     * Returns a clone of this tuple with the current elements.
     *
     * @return a clone of this tuple
     */
    @SuppressWarnings("MethodDoesntCallSuperMethod")
    @Override
    public @Nonnull MTuple5<T0, T1, T2, T3, T4> clone() {
        return new MTuple5<>(get0(), get1(), get2(), get3(), get4());
    }
}
