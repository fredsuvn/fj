package space.sunqian.fj.base.lang;

import space.sunqian.annotation.CachedResult;
import space.sunqian.annotation.Immutable;
import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.fj.Fj;

import java.util.Objects;

final class OptionBack {

    static final @Nonnull Option<?, ?> @Nonnull [] EMPTY_OPTIONS = new Option<?, ?>[0];

    static <K, V> @Nonnull Option<K, V> of(@Nonnull K key, @Nullable V value) {
        return new OptionImpl<>(key, value);
    }

    @CachedResult
    static <K, V> @Nonnull Option<K, V> @Nonnull [] emptyOptions() {
        return Fj.as(EMPTY_OPTIONS);
    }

    @Immutable
    private static final class OptionImpl<K, V> implements Option<K, V> {

        private final @Nonnull K key;
        private final @Nullable V value;

        private OptionImpl(@Nonnull K key, @Nullable V value) {
            this.key = key;
            this.value = value;
        }

        @Override
        public @Nonnull K key() {
            return key;
        }

        @Override
        public @Nullable V value() {
            return value;
        }

        @Override
        public boolean equals(@Nullable Object o) {
            if (this == o) {
                return true;
            }
            if (!(o instanceof Option<?, ?>)) {
                return false;
            }
            @SuppressWarnings("PatternVariableCanBeUsed")
            Option<?, ?> other = (Option<?, ?>) o;
            return Objects.equals(key, other.key()) && Objects.equals(value, other.value());
        }

        @Override
        public int hashCode() {
            return Objects.hash(key, value);
        }

        @Override
        public @Nonnull String toString() {
            return "[" + key + ": " + value + "]";
        }
    }

    private OptionBack() {
    }
}
