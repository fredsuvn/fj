package space.sunqian.fj.base.lang;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.fj.base.exception.WrappedException;

import java.util.function.Function;

/**
 * The result of a call: a return value or an error.
 * <p>
 * {@link #get()} returns the value, or throws the error wrapped by {@link WrappedException}; {@link #get(Function)}
 * returns the value, or delegates the error to the given handler.
 * <p>
 * Implementations may resolve their result lazily, for example when the call runs asynchronously. Equality is defined
 * by the implementation; the instances created by {@link #of(Object)} and {@link #of(Throwable)} compare their values
 * and errors.
 *
 * @param <T> the type of the return value
 * @author sunqian
 */
public interface Ret<T> {

    /**
     * Returns a result holding the given return value.
     *
     * @param value the given return value
     * @param <T>   the type of the return value
     * @return a result holding the given return value
     */
    static <T> @Nonnull Ret<T> of(@Nullable T value) {
        return RetBack.ofValue(value);
    }

    /**
     * Returns a result holding the given error.
     *
     * @param error the given error
     * @param <T>   the type of the return value
     * @return a result holding the given error
     */
    static <T> @Nonnull Ret<T> of(@Nonnull Throwable error) {
        return RetBack.ofError(error);
    }

    /**
     * Returns the return value.
     *
     * @return the return value, may be {@code null}
     * @throws WrappedException if this result holds an error
     */
    @Nullable
    T get() throws WrappedException;

    /**
     * Returns the return value, or delegates the error to the given handler.
     *
     * @param handler the handler for the error
     * @return the return value, or the result of the handler
     */
    @Nullable
    T get(@Nonnull Function<Throwable, ? extends T> handler);
}
