package space.sunqian.fj.base.function;

import space.sunqian.annotation.Nonnull;

import java.util.concurrent.Callable;

/**
 * An extension interface of {@link Callable} that returns {@code long} via {@link #callAsLong()}; the default
 * implementation of {@link #call()} calls {@link #callAsLong()} and returns its result.
 *
 * @author sunqian
 */
@FunctionalInterface
public interface LongCallable extends Callable<Long> {

    /**
     * Computes a result as {@code long}, or throws an exception if unable to do so.
     *
     * @return computed result
     * @throws Exception if unable to compute a result
     */
    long callAsLong() throws Exception;

    /**
     * Calls {@link #callAsLong()} and returns its result.
     *
     * @return the result of {@link #callAsLong()}
     * @throws Exception if {@link #callAsLong()} throws an exception
     */
    @Override
    default @Nonnull Long call() throws Exception {
        return callAsLong();
    }
}
