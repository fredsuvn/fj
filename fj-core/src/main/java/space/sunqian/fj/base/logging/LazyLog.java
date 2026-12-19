package space.sunqian.fj.base.logging;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.annotation.RetainedParam;
import space.sunqian.annotation.ThreadSafe;
import space.sunqian.fj.Fj;

import java.util.function.Supplier;

/**
 * Wraps an object or a string supplier and computes its string representation lazily.
 * <p>
 * For an object, the first {@link #toString()} call computes {@link Fj#toString(Object)} and caches it; a
 * {@code null} origin is converted to {@code "null"}. For a supplier, the first {@link #toString()} call obtains the
 * result of {@link Supplier#get()} and caches it. In both cases the string representation is computed only when
 * {@link #toString()} is called. A successful conversion is cached and performed at most once, including when multiple
 * threads call {@link #toString()} concurrently; a failed conversion is not cached.
 * <p>
 * This interface is typically used to reduce the overhead of string concatenation for log messages.
 *
 * @param <T> the type of the wrapped object
 * @author sunqian
 */
@ThreadSafe
public interface LazyLog<T> {

    /**
     * Returns a new instance of {@link LazyLog} to wrap the given object. The string representation is computed by
     * {@link Fj#toString(Object)} on the first {@link #toString()} call and then cached.
     *
     * @param origin the given wrapped object
     * @param <T>    the type of the given wrapped object
     * @return a new instance of {@link LazyLog} to wrap the given object
     */
    static <T> @Nonnull LazyLog<T> wrap(@Nullable @RetainedParam T origin) {
        return LazyLogBack.wrap(origin);
    }

    /**
     * Returns a new instance of {@link LazyLog} to wrap the given {@code toString} supplier. The given {@code toString}
     * supplier provides the same function as the {@link Object#toString()} of the wrapped object using
     * {@link Supplier#get()}. The supplier is called on the first {@link #toString()} call and its result is then
     * cached.
     *
     * @param supplier the given {@code toString} supplier
     * @return a new instance of {@link LazyLog} to wrap the given {@code toString} supplier
     */
    static @Nonnull LazyLog<@Nonnull Supplier<@Nonnull String>> wrap(
        @Nonnull @RetainedParam Supplier<@Nonnull String> supplier
    ) {
        return LazyLogBack.wrap(supplier);
    }

    /**
     * Returns the wrapped object.
     *
     * @return the wrapped object
     */
    T origin();

    /**
     * Returns the cached string representation of the wrapped value, computing it on the first call.
     *
     * @return the cached string representation of the wrapped value
     */
    @Override
    @Nonnull
    String toString();
}
