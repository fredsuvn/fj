package space.sunqian.fj.base.function;

import space.sunqian.annotation.Nonnull;

import java.util.concurrent.Callable;

/**
 * An extension interface of {@link Callable} that returns {@code int} via {@link #callAsInt()}; the default
 * implementation of {@link #call()} calls {@link #callAsInt()} and returns its result.
 *
 * @author sunqian
 */
@FunctionalInterface
public interface IntCallable extends Callable<Integer> {

    /**
     * Computes a result as {@code int}, or throws an exception if unable to do so.
     *
     * @return computed result
     * @throws Exception if unable to compute a result
     */
    int callAsInt() throws Exception;

    /**
     * Calls {@link #callAsInt()} and returns its result.
     *
     * @return the result of {@link #callAsInt()}
     * @throws Exception if {@link #callAsInt()} throws an exception
     */
    @Override
    default @Nonnull Integer call() throws Exception {
        return callAsInt();
    }
}
