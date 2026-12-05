package space.sunqian.fj.base.option;

import space.sunqian.annotation.Immutable;
import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.fj.Fj;

/**
 * An immutable key-value pair; the value may be {@code null}.
 * <pre>{@code
 * Option<String, String> server = Option.of("server", null);
 * Option<String, String> heap = Option.of("Xms", "1G");
 * }</pre>
 *
 * @param <K> the key type
 * @param <V> the value type
 * @author sunqian
 */
@Immutable
public interface Option<K, V> {

    /**
     * Returns an option with the given key and value.
     *
     * @param key   the given key
     * @param value the given value
     * @param <K>   the key type
     * @param <V>   the value type
     * @return an option with the given key and value
     */
    static <K, V> @Nonnull Option<K, V> of(@Nonnull K key, @Nullable V value) {
        return OptionBack.of(key, value);
    }

    /**
     * Returns an option with the given key and a {@code null} value.
     *
     * @param key the given key
     * @param <K> the key type
     * @param <V> the value type
     * @return an option with the given key and a {@code null} value
     */
    static <K, V> @Nonnull Option<K, V> of(@Nonnull K key) {
        return of(key, null);
    }

    /**
     * Returns a shared empty option array.
     *
     * @param <K> the key type
     * @param <V> the value type
     * @return a shared empty option array
     */
    static <K, V> @Nonnull Option<K, V>[] emptyOptions() {
        return Fj.as(OptionBack.EMPTY_OPTIONS);
    }

    /**
     * Returns the key of this option.
     *
     * @return the key of this option
     */
    @Nonnull
    K key();

    /**
     * Returns the value of this option.
     *
     * @return the value of this option, may be {@code null}
     */
    @Nullable
    V value();

    /**
     * Returns whether the given object is an option with an equal key and value.
     *
     * @param o the given object to compare
     * @return whether the given object is equal to this option
     */
    @Override
    boolean equals(@Nullable Object o);

    /**
     * Returns the hash code of this option, computed from its key and value.
     *
     * @return the hash code of this option
     */
    @Override
    int hashCode();

    /**
     * Returns the string representation of this option, in the form {@code [key: value]}.
     *
     * @return the string representation of this option
     */
    @Override
    @Nonnull
    String toString();
}
