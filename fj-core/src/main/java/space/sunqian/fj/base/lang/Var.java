package space.sunqian.fj.base.lang;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.RetainedParam;

/**
 * A mutable reference to a value: {@link #set(Object)} replaces the referenced value.
 *
 * @param <T> the type of the value
 * @author sunqian
 */
public interface Var<T> extends Val<T> {

    /**
     * Returns a mutable reference initialized with the given value.
     *
     * @param value the given value
     * @param <T>   the type of the value
     * @return a mutable reference initialized with the given value
     */
    static <T> @Nonnull Var<T> of(@RetainedParam T value) {
        return VarBack.ofVar(value);
    }

    /**
     * Returns a mutable reference initialized with {@code null}.
     *
     * @param <T> the type of the value
     * @return a mutable reference initialized with {@code null}
     */
    static <T> @Nonnull Var<T> ofNull() {
        return VarBack.ofVarNull();
    }

    /**
     * Replaces the referenced value.
     *
     * @param value the new value
     * @return this reference itself
     */
    @Nonnull
    Var<T> set(@RetainedParam T value);

    /**
     * Replaces the referenced value with {@code null}.
     *
     * @return this reference itself
     */
    @Nonnull
    Var<T> clear();

    /**
     * Returns a new reference holding the current value. Changing this variable or the returned variable does not
     * affect the other.
     *
     * @return a new reference holding the current value
     */
    @Nonnull
    Var<T> clone();
}
