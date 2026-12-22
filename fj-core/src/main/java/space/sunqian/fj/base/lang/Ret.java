package space.sunqian.fj.base.lang;

import space.sunqian.annotation.Nonnull;
import space.sunqian.fj.base.exception.WrappedException;

import java.util.function.Function;

/**
 * The result of a call: a return value or an error.
 * <p>
 * {@link #get()} returns the value, or throws the error wrapped by {@link WrappedException}; {@link #get(Function)}
 * returns the value, or delegates the error to the given handler.
 * <p>
 * Implementations may resolve their result lazily, for example when the call runs asynchronously. Equality is defined
 * by the implementation; the instances created by {@link #of(Object)} and {@link #ofThrowable(Throwable)} compare their
 * values and errors.
 *
 * @param <T> the type of the return value
 * @author sunqian
 */
public interface Ret<T> {

    /**
     * Returns a result holding the given return value. An instance of {@link Throwable} passed as the value is held as
     * a return value; use {@link #ofThrowable(Throwable)} to create a result holding an error.
     *
     * @param value the given return value
     * @param <T>   the type of the return value
     * @return a result holding the given return value
     */
    static <T> @Nonnull Ret<T> of(T value) {
        return RetBack.ofValue(value);
    }

    /**
     * Returns a result holding the given error. This method differs from {@link #of(Object)} in that the given
     * throwable is held as an error instead of a return value.
     *
     * @param error the given error
     * @param <T>   the type of the return value
     * @return a result holding the given error
     */
    static <T> @Nonnull Ret<T> ofThrowable(@Nonnull Throwable error) {
        return RetBack.ofError(error);
    }

    /**
     * Returns the return value.
     *
     * @return the return value, may be {@code null}
     * @throws WrappedException if this result holds an error
     */
    T get() throws WrappedException;

    /**
     * Returns the return value, or delegates the error to the given handler.
     *
     * @param handler the handler for the error
     * @return the return value, or the result of the handler
     */
    T get(@Nonnull Function<@Nonnull Throwable, ? extends T> handler);

    /**
     * Returns the string representation of this result, in the form {@code [value]} for a return value or
     * {@code [err: error]} for an error.
     *
     * @return the string representation of this result
     */
    @Override
    @Nonnull
    String toString();
}
