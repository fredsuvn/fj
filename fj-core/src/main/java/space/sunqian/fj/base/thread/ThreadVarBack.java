package space.sunqian.fj.base.thread;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.RetainedParam;
import space.sunqian.annotation.ThreadSafe;

import java.util.function.Supplier;

final class ThreadVarBack {

    static <T> @Nonnull ThreadVal<T> ofVal(@Nonnull @RetainedParam Supplier<? extends T> initializer) {
        return new ThreadValImpl<>(initializer);
    }

    static <T> @Nonnull ThreadVal<T> ofVal(@RetainedParam T value) {
        return new ThreadValImpl<>(() -> value);
    }

    static <T> @Nonnull ThreadVal<T> ofValNull() {
        return new ThreadValImpl<>(() -> null);
    }

    static <T> @Nonnull ThreadVar<T> of(@Nonnull @RetainedParam Supplier<? extends T> initializer) {
        return new ThreadVarImpl<>(initializer);
    }

    static <T> @Nonnull ThreadVar<T> of(@RetainedParam T value) {
        return new ThreadVarImpl<>(() -> value);
    }

    static <T> @Nonnull ThreadVar<T> ofNull() {
        return new ThreadVarImpl<>(() -> null);
    }

    @ThreadSafe
    private static class ThreadValImpl<T> implements ThreadVal<T> {

        protected final @Nonnull ThreadLocal<T> local;

        private ThreadValImpl(@Nonnull @RetainedParam Supplier<? extends T> initializer) {
            this.local = ThreadLocal.withInitial(initializer);
        }

        @Override
        public T get() {
            return local.get();
        }

        @Override
        public void remove() {
            local.remove();
        }
    }

    @ThreadSafe
    private static final class ThreadVarImpl<T> extends ThreadValImpl<T> implements ThreadVar<T> {

        private ThreadVarImpl(@Nonnull @RetainedParam Supplier<? extends T> initializer) {
            super(initializer);
        }

        @Override
        public void set(@RetainedParam T value) {
            local.set(value);
        }
    }

    private ThreadVarBack() {
    }
}
