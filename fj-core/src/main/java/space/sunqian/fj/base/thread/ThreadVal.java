package space.sunqian.fj.base.thread;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.RetainedParam;
import space.sunqian.annotation.ThreadSafe;

import java.util.function.Supplier;

/**
 * A read-only value bound separately to each thread.
 * <p>
 * Every thread has its own value. The value for a thread is computed by the given supplier the first time it is
 * accessed in that thread. {@link #remove()} discards the current thread's value so the next access computes it again;
 * the value itself cannot be set through this interface.
 * <p>
 * This interface is thread-safe, but it does not synchronize the initializer: different threads may call the
 * initializer concurrently on their first access, so the initializer must be safe for concurrent use.
 * <p>
 * The mutable counterpart is {@link ThreadVar}.
 *
 * <pre>{@code
 * ThreadVal<StringBuilder> builders = ThreadVal.of(() -> new StringBuilder());
 * }</pre>
 *
 * @param <T> the type of the value
 * @author sunqian
 */
@ThreadSafe
public interface ThreadVal<T> {

    /**
     * Returns a new read-only thread value with the given initializer.
     *
     * @param initializer the supplier computing the initial value for a thread; it may be called concurrently from
     *                    multiple threads and must be safe for concurrent use
     * @param <T>         the type of the value
     * @return a new read-only thread value with the given initializer
     */
    static <T> @Nonnull ThreadVal<T> of(@Nonnull @RetainedParam Supplier<? extends T> initializer) {
        return ThreadVarBack.ofVal(initializer);
    }

    /**
     * Returns a new read-only thread value whose initial value is the given value in every thread.
     * <p>
     * Every thread starts with the same value reference; use {@link #of(Supplier)} when a separate value should be
     * created for each thread.
     *
     * @param value the initial value
     * @param <T>   the type of the value
     * @return a new read-only thread value with the given initial value
     */
    static <T> @Nonnull ThreadVal<T> of(@RetainedParam T value) {
        return ThreadVarBack.ofVal(value);
    }

    /**
     * Returns a new read-only thread value whose initial value is {@code null} in every thread.
     *
     * @param <T> the type of the value
     * @return a new read-only thread value whose initial value is {@code null}
     */
    static <T> @Nonnull ThreadVal<T> ofNull() {
        return ThreadVarBack.ofValNull();
    }

    /**
     * Returns the value of this thread value in the current thread.
     *
     * @return the value in the current thread, which may be {@code null}
     */
    T get();

    /**
     * Removes the value of this thread value in the current thread; the next {@link #get()} computes it again.
     */
    void remove();
}
