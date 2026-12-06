package space.sunqian.fj.base.thread;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.annotation.Nullable;

import java.util.function.Function;

final class ThreadVarBack {

    static <V> @Nonnull ThreadVar<V> of(@Nonnull Function<? super @Nonnull Thread, ? extends V> initializer) {
        return new ThreadVarImpl<>(initializer);
    }

    private ThreadVarBack() {
    }

    @SuppressWarnings("ClassCanBeRecord")
    private static final class ThreadVarImpl<V> implements ThreadVar<V> {

        private final @Nonnull ThreadLocal<V> local;

        private ThreadVarImpl(@Nonnull Function<? super @Nonnull Thread, ? extends V> initializer) {
            this.local = ThreadLocal.withInitial(() -> initializer.apply(Thread.currentThread()));
        }

        @Override
        public @Nullable V get() {
            return local.get();
        }

        @Override
        public void set(@Nullable V value) {
            local.set(value);
        }

        @Override
        public void remove() {
            local.remove();
        }
    }
}
