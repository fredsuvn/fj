package space.sunqian.fj.base.lang;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.annotation.RetainedParam;
import space.sunqian.annotation.ThreadSafe;
import space.sunqian.annotation.Unmodifiable;
import space.sunqian.fj.base.lock.LockException;
import space.sunqian.fj.base.lock.SimpleLocker;

import java.util.Objects;
import java.util.function.Supplier;

final class VarBack {

    static <T> @Nonnull Val<T> ofVal(@RetainedParam T value) {
        return new ValImpl<>(value);
    }

    static <T> @Nonnull Val<T> ofValNull() {
        return new ValImpl<>(null);
    }

    static <T> @Nonnull Val<T> ofValLazy(
        @Nonnull @RetainedParam Supplier<? extends T> supplier, boolean threadSafe
    ) {
        return threadSafe ? new ThreadSafeLazyValImpl<>(supplier) : new LazyValImpl<>(supplier);
    }

    static <T> @Nonnull Var<T> ofVar(@RetainedParam T value) {
        return new VarImpl<>(value);
    }

    static <T> @Nonnull Var<T> ofVarNull() {
        return new VarImpl<>(null);
    }

    abstract static class AbstractVal<T> implements Val<T> {

        @Override
        public boolean equals(@Nullable Object o) {
            if (this == o) {
                return true;
            }
            if (!(o instanceof Val<?>)) {
                return false;
            }
            @SuppressWarnings("PatternVariableCanBeUsed")
            Val<?> other = (Val<?>) o;
            return Objects.equals(get(), other.get());
        }

        @Override
        public int hashCode() {
            return Objects.hashCode(get());
        }

        @Override
        public @Nonnull String toString() {
            return "[" + get() + "]";
        }
    }

    @Unmodifiable
    private static final class ValImpl<T> extends AbstractVal<T> {

        private final T value;

        private ValImpl(@RetainedParam T value) {
            this.value = value;
        }

        @Override
        public T get() {
            return value;
        }
    }

    private static final class VarImpl<T> extends AbstractVal<T> implements Var<T> {

        private T value;

        private VarImpl(@RetainedParam T value) {
            this.value = value;
        }

        @Override
        public T get() {
            return value;
        }

        @Override
        public @Nonnull Var<T> set(@RetainedParam T value) {
            this.value = value;
            return this;
        }

        @Override
        public @Nonnull Var<T> clear() {
            return set(null);
        }

        @SuppressWarnings("MethodDoesntCallSuperMethod")
        @Override
        public @Nonnull Var<T> clone() {
            return new VarImpl<>(get());
        }
    }

    @Unmodifiable
    private static final class LazyValImpl<T> extends AbstractVal<T> {

        private final @Nonnull Supplier<? extends T> supplier;
        private T value;
        private boolean initialized;

        private LazyValImpl(@Nonnull @RetainedParam Supplier<? extends T> supplier) {
            this.supplier = supplier;
        }

        @Override
        public T get() {
            if (!initialized) {
                value = supplier.get();
                initialized = true;
            }
            return value;
        }
    }

    @ThreadSafe
    @Unmodifiable
    private static final class ThreadSafeLazyValImpl<T> extends AbstractVal<T> {

        private final @Nonnull Supplier<? extends T> supplier;
        private final @Nonnull SimpleLocker locker = SimpleLocker.newMonitor();
        private volatile T value;
        private volatile boolean initialized;

        private ThreadSafeLazyValImpl(@Nonnull @RetainedParam Supplier<? extends T> supplier) {
            this.supplier = supplier;
        }

        @Override
        public T get() {
            if (initialized) {
                return value;
            }
            try {
                return locker.call(this::initialize);
            } catch (LockException e) {
                // The monitor lock cannot fail to acquire; this is the wrapped runtime exception.
                throw (RuntimeException) e.getCause();
            }
        }

        private T initialize() {
            if (!initialized) {
                value = supplier.get();
                initialized = true;
            }
            return value;
        }
    }

    private VarBack() {
    }
}
