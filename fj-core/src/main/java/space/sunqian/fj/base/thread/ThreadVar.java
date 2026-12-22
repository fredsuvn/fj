package space.sunqian.fj.base.thread;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.RetainedParam;
import space.sunqian.annotation.ThreadSafe;

import java.util.function.Supplier;

/**
 * A mutable variable whose value is bound separately to each thread.
 * <p>
 * Every thread has its own value. The value for a thread is computed by the given supplier the first time it is
 * accessed in that thread, and is removed when {@link #remove()} is called. A variable created by {@link #ofNull()}
 * instead starts with {@code null} in every thread and has no initializer.
 * <p>
 * This interface is thread-safe, but it does not synchronize the initializer: different threads may call the
 * initializer concurrently on their first access, so the initializer must be safe for concurrent use.
 *
 * <pre>{@code
 * ThreadVar<StringBuilder> builders = ThreadVar.of(() -> new StringBuilder());
 * }</pre>
 *
 * @param <T> the type of the value
 * @author sunqian
 */
@ThreadSafe
public interface ThreadVar<T> extends ThreadVal<T> {

    /**
     * Returns a new thread variable with the given initializer.
     *
     * @param initializer the supplier computing the initial value for a thread; it may be called concurrently from
     *                    multiple threads and must be safe for concurrent use
     * @param <T>         the type of the value
     * @return a new thread variable with the given initializer
     */
    static <T> @Nonnull ThreadVar<T> of(@Nonnull @RetainedParam Supplier<? extends T> initializer) {
        return ThreadVarBack.of(initializer);
    }

    /**
     * Returns a new thread variable whose initial value is the given value in every thread.
     * <p>
     * Every thread starts with the same value reference; use {@link #of(Supplier)} when a separate value should be
     * created for each thread.
     *
     * @param value the initial value
     * @param <T>   the type of the value
     * @return a new thread variable with the given initial value
     */
    static <T> @Nonnull ThreadVar<T> of(@RetainedParam T value) {
        return ThreadVarBack.of(value);
    }

    /**
     * Returns a new thread variable whose initial value is {@code null} in every thread.
     * <p>
     * The variable has no initializer. {@link #get()} returns {@code null} until a non-null value is set in the current
     * thread, and returns {@code null} again after {@link #remove()} is called.
     *
     * @param <T> the type of the value
     * @return a new thread variable with {@code null} as the initial value
     */
    static <T> @Nonnull ThreadVar<T> ofNull() {
        return ThreadVarBack.ofNull();
    }

    /**
     * Sets the value of this variable in the current thread.
     *
     * @param value the new value, may be {@code null}
     */
    void set(@RetainedParam T value);
}
