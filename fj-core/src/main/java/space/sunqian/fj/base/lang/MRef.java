package space.sunqian.fj.base.lang;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;

/**
 * A mutable reference to a value: {@link #set(Object)} replaces the referenced value.
 *
 * @param <T> the type of the value
 * @author sunqian
 */
public final class MRef<T> extends Ref<T> {

    private MRef(@Nullable T value) {
        super(value);
    }

    /**
     * Returns a mutable reference initialized with the given value.
     *
     * @param value the given value
     * @param <T>   the type of the value
     * @return a mutable reference initialized with the given value
     */
    public static <T> @Nonnull MRef<T> of(@Nullable T value) {
        return new MRef<>(value);
    }

    /**
     * Replaces the referenced value.
     *
     * @param value the new value
     * @return this reference itself
     */
    public @Nonnull MRef<T> set(@Nullable T value) {
        setValue(value);
        return this;
    }

    /**
     * Replaces the referenced value with {@code null}.
     *
     * @return this reference itself
     */
    public @Nonnull MRef<T> clear() {
        return set(null);
    }

    /**
     * Returns a new reference holding the current value.
     *
     * @return a new reference holding the current value
     */
    @SuppressWarnings("MethodDoesntCallSuperMethod")
    @Override
    public @Nonnull MRef<T> clone() {
        return new MRef<>(get());
    }
}
