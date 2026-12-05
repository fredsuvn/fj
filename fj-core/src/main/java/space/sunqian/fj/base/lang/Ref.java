package space.sunqian.fj.base.lang;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;

import java.util.Objects;

/**
 * A read-only reference to a value.
 * <p>
 * The value may change if this reference is backed by a mutable {@link MRef}; a reference created by
 * {@link #of(Object)} never changes. Two references are equal when their values are equal.
 *
 * @param <T> the type of the value
 * @author sunqian
 */
public class Ref<T> {

    private T value;

    /**
     * Constructs a reference holding the given value.
     *
     * @param value the given value
     */
    protected Ref(@Nullable T value) {
        this.value = value;
    }

    /**
     * Returns a read-only reference holding the given value.
     *
     * @param value the given value
     * @param <T>   the type of the value
     * @return a read-only reference holding the given value
     */
    public static <T> @Nonnull Ref<T> of(@Nullable T value) {
        return new Ref<>(value);
    }

    /**
     * Returns a read-only reference holding {@code null}.
     *
     * @param <T> the type of the value
     * @return a read-only reference holding {@code null}
     */
    public static <T> @Nonnull Ref<T> ofNull() {
        return new Ref<>(null);
    }

    /**
     * Returns the referenced value.
     *
     * @return the referenced value, may be {@code null}
     */
    public @Nullable T get() {
        return value;
    }

    /**
     * Replaces the referenced value.
     *
     * @param value the new value
     */
    protected final void setValue(@Nullable T value) {
        this.value = value;
    }

    /**
     * Returns whether the given object is a reference holding an equal value.
     *
     * @param o the given object to compare
     * @return whether the given object is equal to this reference
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Ref<?>)) {
            return false;
        }
        @SuppressWarnings("PatternVariableCanBeUsed")
        Ref<?> other = (Ref<?>) o;
        return Objects.equals(get(), other.get());
    }

    /**
     * Returns the hash code of the referenced value.
     *
     * @return the hash code of the referenced value
     */
    @Override
    public int hashCode() {
        return Objects.hashCode(get());
    }

    /**
     * Returns a string representation of this reference.
     *
     * @return a string representation of this reference
     */
    @Override
    public String toString() {
        return "[" + get() + "]";
    }
}
