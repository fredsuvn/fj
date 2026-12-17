package space.sunqian.fj.base.function;

import space.sunqian.annotation.Nonnull;

import java.util.concurrent.Callable;

/**
 * An extension interface of {@link Callable} that returns {@code double} via {@link #callAsDouble()}; the default
 * implementation of {@link #call()} calls {@link #callAsDouble()} and returns its result.
 *
 * @author sunqian
 */
@FunctionalInterface
public interface DoubleCallable extends Callable<Double> {

    /**
     * Computes a result as {@code double}, or throws an exception if unable to do so.
     *
     * @return computed result
     * @throws Exception if unable to compute a result
     */
    double callAsDouble() throws Exception;

    /**
     * Calls {@link #callAsDouble()} and returns its result.
     *
     * @return the result of {@link #callAsDouble()}
     * @throws Exception if {@link #callAsDouble()} throws an exception
     */
    @Override
    default @Nonnull Double call() throws Exception {
        return callAsDouble();
    }
}
