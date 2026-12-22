package space.sunqian.fj.base.lang;

import space.sunqian.annotation.Immutable;
import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.fj.base.exception.WrappedException;

import java.util.Objects;
import java.util.function.Function;

final class RetBack {

    static <T> @Nonnull Ret<T> ofValue(T value) {
        return new ValueRet<>(value);
    }

    static <T> @Nonnull Ret<T> ofError(@Nonnull Throwable error) {
        return new ErrorRet<>(error);
    }

    @Immutable
    private static final class ValueRet<T> implements Ret<T> {

        private final T value;

        private ValueRet(T value) {
            this.value = value;
        }

        @Override
        public T get() {
            return value;
        }

        @Override
        public T get(@Nonnull Function<@Nonnull Throwable, ? extends T> handler) {
            return value;
        }

        @Override
        public boolean equals(@Nullable Object o) {
            if (this == o) {
                return true;
            }
            if (!(o instanceof ValueRet<?>)) {
                return false;
            }
            @SuppressWarnings("PatternVariableCanBeUsed")
            ValueRet<?> other = (ValueRet<?>) o;
            return Objects.equals(value, other.value);
        }

        @Override
        public int hashCode() {
            return Objects.hashCode(value);
        }

        @Override
        public @Nonnull String toString() {
            return "[" + value + "]";
        }
    }

    @Immutable
    private static final class ErrorRet<T> implements Ret<T> {

        private final @Nonnull Throwable error;

        private ErrorRet(@Nonnull Throwable error) {
            this.error = error;
        }

        @Override
        public T get() throws WrappedException {
            throw new WrappedException(error);
        }

        @Override
        public T get(@Nonnull Function<@Nonnull Throwable, ? extends T> handler) {
            return handler.apply(error);
        }

        @Override
        public boolean equals(@Nullable Object o) {
            if (this == o) {
                return true;
            }
            if (!(o instanceof ErrorRet<?>)) {
                return false;
            }
            @SuppressWarnings("PatternVariableCanBeUsed")
            ErrorRet<?> other = (ErrorRet<?>) o;
            return Objects.equals(error, other.error);
        }

        @Override
        public int hashCode() {
            return Objects.hashCode(error);
        }

        @Override
        public @Nonnull String toString() {
            return "[err: " + error + "]";
        }
    }

    private RetBack() {
    }
}
