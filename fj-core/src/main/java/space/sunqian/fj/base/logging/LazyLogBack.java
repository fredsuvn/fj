package space.sunqian.fj.base.logging;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.annotation.RetainedParam;
import space.sunqian.annotation.ThreadSafe;
import space.sunqian.fj.Fj;
import space.sunqian.fj.base.lock.LockException;
import space.sunqian.fj.base.lock.SimpleLocker;

import java.util.function.Supplier;

final class LazyLogBack {

    static <T> @Nonnull LazyLog<T> wrap(@Nullable @RetainedParam T origin) {
        return new LazyLogOfObject<>(origin);
    }

    static @Nonnull LazyLog<@Nonnull Supplier<@Nonnull String>> wrap(
        @Nonnull @RetainedParam Supplier<@Nonnull String> supplier
    ) {
        return new LazyLogOfSupplier(supplier);
    }

    @ThreadSafe
    private static abstract class AbstractLazyLog<T> implements LazyLog<T> {

        private final @Nonnull SimpleLocker locker = SimpleLocker.newMonitor();
        // Reads use a lock-free fast path. Writes stay inside locker.call, and volatile publishes the cached String.
        private volatile @Nullable String value;

        @Override
        public @Nonnull String toString() {
            String cached = value;
            if (cached != null) {
                return cached;
            }
            try {
                return locker.call(this::value);
            } catch (LockException e) {
                // The monitor lock cannot fail to acquire; this is the wrapped runtime exception.
                throw (RuntimeException) e.getCause();
            }
        }

        private @Nonnull String value() {
            String current = value;
            if (current == null) {
                current = computeValue();
                value = current;
            }
            return current;
        }

        protected abstract @Nonnull String computeValue();
    }

    @ThreadSafe
    private static final class LazyLogOfObject<T> extends AbstractLazyLog<T> {

        private final @Nullable T origin;

        private LazyLogOfObject(@Nullable @RetainedParam T origin) {
            this.origin = origin;
        }

        @Override
        public @Nullable T origin() {
            return origin;
        }

        @Override
        protected @Nonnull String computeValue() {
            return Fj.toString(origin);
        }
    }

    @ThreadSafe
    private static final class LazyLogOfSupplier extends AbstractLazyLog<Supplier<String>> {

        private final @Nonnull Supplier<@Nonnull String> supplier;

        private LazyLogOfSupplier(@Nonnull @RetainedParam Supplier<@Nonnull String> supplier) {
            this.supplier = supplier;
        }

        @Override
        public @Nonnull Supplier<@Nonnull String> origin() {
            return supplier;
        }

        @Override
        protected @Nonnull String computeValue() {
            return supplier.get();
        }
    }

    private LazyLogBack() {
    }
}
