package space.sunqian.fj.base.function;

import space.sunqian.annotation.Nonnull;

import java.util.concurrent.Callable;

/**
 * An extension interface of {@link Callable} that returns {@code boolean} via {@link #callAsBoolean()}; the default
 * implementation of {@link #call()} calls {@link #callAsBoolean()} and returns its result.
 *
 * @author sunqian
 */
@FunctionalInterface
public interface BooleanCallable extends Callable<Boolean> {

    /**
     * Computes a result as {@code boolean}, or throws an exception if unable to do so.
     *
     * @return computed result
     * @throws Exception if unable to compute a result
     */
    boolean callAsBoolean() throws Exception;

    /**
     * Calls {@link #callAsBoolean()} and returns its result.
     *
     * @return the result of {@link #callAsBoolean()}
     * @throws Exception if {@link #callAsBoolean()} throws an exception
     */
    @Override
    default @Nonnull Boolean call() throws Exception {
        return callAsBoolean();
    }
}
