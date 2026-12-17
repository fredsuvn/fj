package space.sunqian.fj.base.lang;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;

import java.util.Objects;

/**
 * Shared value semantics for {@link Val} implementations.
 */
abstract class AbstractVal<T> implements Val<T> {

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
