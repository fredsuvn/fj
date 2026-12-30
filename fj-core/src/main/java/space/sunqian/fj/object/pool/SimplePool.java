package space.sunqian.fj.object.pool;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.annotation.ThreadSafe;
import space.sunqian.fj.Fj;

import java.time.Duration;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.Supplier;

/**
 * Simplified object pool interface, provides methods for pooling objects.
 * <p>
 * The pooling objects has 2 states:
 * <ul>
 *     <li>active: the object is used, typically via {@link #get()} method;</li>
 *     <li>idle: the object is not used and prepared in the pool, using {@link #release(Object)} method can return
 *     active object to idle state;</li>
 * </ul>
 * <p>
 * Closing the pool destroys all objects and returns the unreleased objects with the exceptions thrown while destroying
 * them.
 * <p>
 * This interface extends {@link Supplier}, so it can be used as a supplier of objects.
 *
 * @param <T> the type of objects in the pool
 * @author sunqian
 */
@ThreadSafe
public interface SimplePool<T> extends Supplier<T> {

    /**
     * Returns a builder for {@link SimplePool}.
     *
     * @param <T> the type of objects in the pool
     * @return a builder for {@link SimplePool}
     */
    static <T> @Nonnull Builder<T> newBuilder() {
        return new Builder<>();
    }

    /**
     * Gets an object from the pool, or {@code null} if no object is available.
     * <p>
     * If any exception occurs during this operation, {@link #close()} will be invoked to close this pool and destroy
     * all unreleased objects. If the pool is already closed, an {@link ObjectPoolException} is thrown.
     *
     * @return the object from the pool, or {@code null} if no object is available
     * @throws ObjectPoolException if the pool is closed or failed to get an object
     */
    @Nullable
    @Override
    T get() throws ObjectPoolException;

    /**
     * Releases the given active object to the pool. Returns {@code true} if the object is released successfully,
     * {@code false} otherwise. If the object is not acquired from this pool, this method will do nothing just return
     * {@code false}.
     * <p>
     * If any exception occurs during the release process, {@link #close()} will be invoked to close this pool and
     * destroy all unreleased objects. If the pool is already closed, an {@link ObjectPoolException} is thrown.
     *
     * @param obj the given active object to release
     * @return {@code true} if the object is released successfully, {@code false} otherwise
     * @throws ObjectPoolException if the pool is closed or failed to release an object
     */
    boolean release(@Nonnull T obj) throws ObjectPoolException;

    /**
     * Cleans the pool, removing invalid or timed-out idle objects. When the total number of objects (idle and active)
     * exceeds the core size, idle objects that have reached the idle timeout are removed. When the total number of
     * objects is less than the core size, new idle objects are created up to the core size. The active objects are not
     * removed or cleaned.
     * <p>
     * If any exception occurs during the clean process, {@link #close()} will be invoked to close this pool and destroy
     * all unreleased objects. If the pool is already closed, an {@link ObjectPoolException} is thrown.
     *
     * @throws ObjectPoolException if the pool is closed or any exception occurs during the clean process
     */
    void clean() throws ObjectPoolException;

    /**
     * Closes the pool and destroys all objects, including idle and active objects. Returns a {@link Map} containing
     * every unreleased object: the value is the exception thrown while destroying the object, or {@code null} if the
     * object was destroyed normally. If the pool is already closed, an empty {@link Map} will be returned.
     *
     * @return a {@link Map} containing every unreleased object with the exception thrown while destroying it, or an
     * empty {@link Map} if the pool is already closed
     */
    @Nonnull
    Map<@Nonnull T, ? extends @Nullable Throwable> close();

    /**
     * Returns whether the pool is closed.
     *
     * @return {@code true} if the pool is closed, {@code false} otherwise
     */
    boolean isClosed();

    /**
     * Returns the number of objects in the pool.
     *
     * @return the number of objects in the pool
     */
    int size();

    /**
     * Returns the number of idle objects in the pool.
     *
     * @return the number of idle objects in the pool
     */
    int idleSize();

    /**
     * Returns the number of active objects in the pool. If the pool is closed, all objects have been destroyed and
     * this method returns {@code 0}.
     *
     * @return the number of active objects in the pool, or {@code 0} if the pool is closed
     */
    int activeSize();

    /**
     * Builder class for {@link SimplePool}.
     *
     * @param <T> the type of objects in the pool
     * @author sunqian
     */
    class Builder<T> {

        // size:

        private int coreSize = 1;
        private int maxSize = -1;
        private long idleTimeoutMillis = 60000;

        // actions:

        private Supplier<? extends @Nonnull T> supplier;
        private @Nonnull Predicate<? super @Nonnull T> validator = t -> true;
        private @Nonnull Consumer<? super @Nonnull T> destroyer = t -> {};

        /**
         * Sets the supplier for creating new objects.
         *
         * @param supplier the supplier for creating new objects
         * @return this builder
         */
        public @Nonnull Builder<T> supplier(@Nonnull Supplier<? extends @Nonnull T> supplier) {
            this.supplier = supplier;
            return this;
        }

        /**
         * Sets the validator for checking object validity.
         *
         * @param validator the validator for checking object validity
         * @return this builder
         */
        public @Nonnull Builder<T> validator(@Nonnull Predicate<? super @Nonnull T> validator) {
            this.validator = validator;
            return this;
        }

        /**
         * Sets the destroyer for destroying objects.
         *
         * @param destroyer the destroyer for destroying objects
         * @return this builder
         */
        public @Nonnull Builder<T> destroyer(@Nonnull Consumer<? super @Nonnull T> destroyer) {
            this.destroyer = destroyer;
            return this;
        }

        /**
         * Sets the core size of the pool.
         *
         * @param coreSize the core size of the pool
         * @return this builder
         * @throws IllegalArgumentException if coreSize is less than or equal to 0, or if maxSize has been set and
         *                                  coreSize is greater than maxSize
         */
        public @Nonnull Builder<T> coreSize(int coreSize) throws IllegalArgumentException {
            if (coreSize <= 0) {
                throw new IllegalArgumentException("coreSize must be greater than 0.");
            }
            if (maxSize >= 0 && coreSize > maxSize) {
                throw new IllegalArgumentException("coreSize must be less than or equal to maxSize.");
            }
            this.coreSize = coreSize;
            return this;
        }

        /**
         * Sets the max size of the pool. If maxSize is not set, the max size equals the core size.
         *
         * @param maxSize the max size of the pool
         * @return this builder
         * @throws IllegalArgumentException if maxSize is less than coreSize
         */
        public @Nonnull Builder<T> maxSize(int maxSize) throws IllegalArgumentException {
            if (maxSize < coreSize) {
                throw new IllegalArgumentException("maxSize must be greater than or equal to coreSize.");
            }
            this.maxSize = maxSize;
            return this;
        }

        /**
         * Sets the idle timeout in milliseconds of the pool.
         *
         * @param idleTimeoutMillis the idle timeout in milliseconds of the pool
         * @return this builder
         * @throws IllegalArgumentException if idleTimeout is less than or equal to 0
         */
        public @Nonnull Builder<T> idleTimeout(long idleTimeoutMillis) throws IllegalArgumentException {
            if (idleTimeoutMillis <= 0) {
                throw new IllegalArgumentException("idleTimeout must be greater than 0.");
            }
            this.idleTimeoutMillis = idleTimeoutMillis;
            return this;
        }

        /**
         * Sets the idle timeout of the pool.
         *
         * @param idleTimeout the idle timeout of the pool
         * @return this builder
         * @throws IllegalArgumentException if idleTimeout is less than or equal to 0
         */
        public @Nonnull Builder<T> idleTimeout(@Nonnull Duration idleTimeout) throws IllegalArgumentException {
            if (idleTimeout.isZero() || idleTimeout.isNegative()) {
                throw new IllegalArgumentException("idleTimeout must be greater than 0.");
            }
            this.idleTimeoutMillis = idleTimeout.toMillis();
            return this;
        }

        /**
         * Builds a {@link SimplePool} instance. If some exception occurs during the initialization, a closed pool will
         * be returned.
         *
         * @param <T1> the type of objects in the pool, it is used to pass the generic type in method-chaining
         * @return the built {@link SimplePool} instance
         * @throws IllegalArgumentException if supplier is not set
         */
        public <T1 extends T> @Nonnull SimplePool<T1> build() throws IllegalArgumentException {
            if (supplier == null) {
                throw new IllegalArgumentException("Supplier must be set.");
            }
            return Fj.as(new SimplePoolBack<>(
                coreSize, maxSize < 0 ? coreSize : maxSize, idleTimeoutMillis, supplier, validator, destroyer
            ));
        }
    }
}
