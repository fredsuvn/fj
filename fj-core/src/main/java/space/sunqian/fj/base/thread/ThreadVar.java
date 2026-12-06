package space.sunqian.fj.base.thread;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.annotation.ThreadSafe;

import java.util.function.Function;

/**
 * A variable whose value is bound to each thread separately.
 * <p>
 * Every thread has its own value. The value of a thread is computed by the given initializer the first time it is
 * accessed in that thread, and is removed when {@link #remove()} is called.
 *
 * @param <V> the type of the value
 * @author sunqian
 */
@ThreadSafe
public interface ThreadVar<V> {

    /**
     * Returns a new thread variable with the given initializer.
     *
     * @param initializer the function computing the initial value for a thread
     * @param <V>         the type of the value
     * @return a new thread variable with the given initializer
     */
    static <V> @Nonnull ThreadVar<V> of(@Nonnull Function<? super @Nonnull Thread, ? extends V> initializer) {
        return ThreadVarBack.of(initializer);
    }

    /**
     * Returns the value of this variable in the current thread.
     *
     * @return the value of this variable in the current thread, may be {@code null}
     */
    @Nullable
    V get();

    /**
     * Sets the value of this variable in the current thread.
     *
     * @param value the new value, may be {@code null}
     */
    void set(@Nullable V value);

    /**
     * Removes the value of this variable in the current thread; the next access computes it again.
     */
    void remove();
}
