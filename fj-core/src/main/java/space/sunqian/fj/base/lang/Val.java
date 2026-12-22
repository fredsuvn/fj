package space.sunqian.fj.base.lang;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.annotation.RetainedParam;
import space.sunqian.annotation.Unmodifiable;

import java.util.function.Supplier;

/**
 * A read-only reference to a value.
 * <p>
 * The value may change if this reference is backed by a mutable {@link Var}; a reference created by {@link #of(Object)}
 * never changes. Two references are equal when their values are equal.
 * <p>
 * A reference created by {@link #ofLazy(Supplier)} evaluates its supplier on first access and caches the result. The
 * two-argument overload can make lazy evaluation thread-safe.
 *
 * @param <T> the type of the value
 * @author sunqian
 */
@Unmodifiable
public interface Val<T> {

    /**
     * Returns a read-only reference holding the given value.
     *
     * @param value the given value
     * @param <T>   the type of the value
     * @return a read-only reference holding the given value
     */
    static <T> @Nonnull Val<T> of(@RetainedParam T value) {
        return VarBack.ofVal(value);
    }

    /**
     * Returns a read-only reference holding {@code null}.
     *
     * @param <T> the type of the value
     * @return a read-only reference holding {@code null}
     */
    static <T> @Nonnull Val<T> ofNull() {
        return VarBack.ofValNull();
    }

    /**
     * Returns a non-thread-safe lazy read-only reference whose value is computed by the given supplier on first
     * access.
     * <p>
     * This overload is equivalent to {@link #ofLazy(Supplier, boolean)} with {@code threadSafe} set to {@code false}.
     * It does not synchronize lazy evaluation: concurrent first access may invoke the supplier more than once. Use the
     * two-argument overload with {@code threadSafe} set to {@code true} when the reference is shared between threads.
     * <p>
     * The supplier is called on first access and its result, including {@code null}, is cached. If the supplier throws,
     * the value remains uninitialized so a later access can retry.
     *
     * @param supplier the supplier computing the value
     * @param <T>      the type of the value
     * @return a lazy read-only reference
     */
    static <T> @Nonnull Val<T> ofLazy(@Nonnull @RetainedParam Supplier<? extends T> supplier) {
        return VarBack.ofValLazy(supplier, false);
    }

    /**
     * Returns a lazy read-only reference, optionally making its lazy evaluation thread-safe.
     * <p>
     * When {@code threadSafe} is {@code true}, first evaluation is synchronized, so the supplier is evaluated once on
     * successful initialization and its result is safely published to other threads; later accesses read the cached
     * value without locking. If the supplier throws, the value remains uninitialized and a later access may retry.
     * When {@code threadSafe} is {@code false}, this overload behaves like {@link #ofLazy(Supplier)} and is not
     * synchronized.
     *
     * @param supplier   the supplier computing the value
     * @param threadSafe whether lazy evaluation must be thread-safe
     * @param <T>        the type of the value
     * @return a lazy read-only reference
     */
    static <T> @Nonnull Val<T> ofLazy(
        @Nonnull @RetainedParam Supplier<? extends T> supplier, boolean threadSafe
    ) {
        return VarBack.ofValLazy(supplier, threadSafe);
    }

    /**
     * Returns the referenced value, evaluating the supplier of a lazy reference on first access.
     *
     * @return the referenced value
     */
    T get();

    /**
     * Returns whether the given object is a reference holding an equal value.
     *
     * @param o the given object to compare
     * @return whether the given object is equal to this reference
     */
    @Override
    boolean equals(@Nullable Object o);

    /**
     * Returns the hash code of the referenced value.
     *
     * @return the hash code of the referenced value
     */
    @Override
    int hashCode();

    /**
     * Returns the string representation of this reference, in the form {@code [value]}.
     *
     * @return the string representation of this reference
     */
    @Override
    @Nonnull
    String toString();
}
