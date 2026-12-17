package space.sunqian.fj.base.lang;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.annotation.RetainedParam;
import space.sunqian.fj.Fj;
import space.sunqian.fj.base.string.StringKit;

import java.util.Arrays;
import java.util.Objects;

/**
 * Utilities for {@link Option}.
 *
 * @author sunqian
 */
public final class OptionKit {

    /**
     * Returns the first {@link Option} whose key equals the given key, or {@code null} if none matches. The result is
     * cast to the given option type {@code O}.
     *
     * @param key     the given key
     * @param options the given options
     * @param <K>     the key type
     * @param <V>     the value type
     * @param <O>     the returned {@link Option} type
     * @return the matching {@link Option}, or {@code null}
     */
    public static <K, V, O extends Option<K, V>> @Nullable O findOption(
        @Nonnull K key,
        @Nonnull Option<?, ?> @Nonnull ... options
    ) {
        for (Option<?, ?> option : options) {
            if (Objects.equals(option.key(), key)) {
                return Fj.as(option);
            }
        }
        return null;
    }

    /**
     * Returns the value of the first {@link Option} whose key equals the given key, or {@code null} if none matches.
     * The result is cast to the given value type {@code V}.
     *
     * @param key     the given key
     * @param options the given options
     * @param <V>     the value type
     * @return the value of the matching {@link Option}, or {@code null}
     */
    public static <V> @Nullable V findValue(@Nonnull Object key, @Nonnull Option<?, ?> @Nonnull ... options) {
        @Nullable Option<?, V> option = OptionKit.findOption(key, options);
        return option == null ? null : option.value();
    }

    /**
     * Returns whether the given options contain an instance of {@link Option} whose key equals the given key.
     *
     * @param key     the given key
     * @param options the given options
     * @return whether the given options contain a matching {@link Option}
     */
    public static boolean containsKey(@Nonnull Object key, @Nonnull Option<?, ?> @Nonnull ... options) {
        return OptionKit.findOption(key, options) != null;
    }

    /**
     * Merges the additional options into the default options.
     * <p>
     * If the additional options do not change the result - they are empty, or every additional {@link Option} is
     * already present with the same key and value - the default options array itself is returned. Otherwise a new array
     * is created: an additional {@link Option} whose key exists in the default options replaces the default
     * {@link Option} with that key, and an additional {@link Option} with a new key is appended in the order of the
     * additional options.
     * <p>
     * The keys of the options are expected to be unique; if the default options or the additional options contain
     * duplicate keys, the result of merging is unspecified.
     *
     * @param defaultOptions    the default options
     * @param additionalOptions the additional options
     * @param <K>               the key type
     * @param <V>               the value type
     * @return the merged options
     */
    public static <K, V> @Nonnull Option<K, V> @Nonnull [] mergeOptions(
        @Nonnull Option<?, ?> @Nonnull @RetainedParam [] defaultOptions,
        @Nonnull Option<?, ?> @Nonnull ... additionalOptions
    ) {

        // No additional options
        if (additionalOptions.length == 0) {
            return Fj.as(defaultOptions);
        }

        // The number of new options
        int newOptionCount = 0;
        // Whether there are overwritten options
        boolean hasOverride = false;
        for (Option<?, ?> additionalOption : additionalOptions) {
            int checkIndex = checkAdditionalOption(additionalOption, defaultOptions);
            if (checkIndex >= defaultOptions.length) {
                newOptionCount++;
            } else if (checkIndex >= 0) {
                hasOverride = true;
            }
        }

        // No new option, no overwritten option
        if (newOptionCount == 0 && !hasOverride) {
            return Fj.as(defaultOptions);
        }

        // Otherwise, returns the new array with merged options
        Option<?, ?>[] result = Arrays.copyOf(defaultOptions, defaultOptions.length + newOptionCount);
        int additionalIndex = defaultOptions.length;
        for (Option<?, ?> additionalOption : additionalOptions) {
            int checkIndex = checkAdditionalOption(additionalOption, defaultOptions);
            if (checkIndex >= defaultOptions.length) {
                result[additionalIndex++] = additionalOption;
            } else if (checkIndex >= 0) {
                result[checkIndex] = additionalOption;
            }
        }
        return Fj.as(result);
    }

    /**
     * Merges one additional {@link Option} into the default options.
     * <p>
     * If an instance of {@link Option} with the same key and value is already present, the default options array itself
     * is returned. Otherwise a new array is created: the additional {@link Option} replaces the first default
     * {@link Option} with the same key, or is appended when no default {@link Option} has that key.
     *
     * @param defaultOptions   the default options
     * @param additionalOption the additional {@link Option}
     * @param <K>              the key type
     * @param <V>              the value type
     * @return the merged options
     */
    public static <K, V> @Nonnull Option<K, V> @Nonnull [] mergeOption(
        @Nonnull Option<?, ?> @Nonnull @RetainedParam [] defaultOptions,
        @Nonnull Option<?, ?> additionalOption
    ) {
        int checkIndex = checkAdditionalOption(additionalOption, defaultOptions);
        Option<?, ?>[] result;
        if (checkIndex < 0) {
            return Fj.as(defaultOptions);
        } else if (checkIndex >= defaultOptions.length) {
            result = Arrays.copyOf(defaultOptions, defaultOptions.length + 1);
            result[defaultOptions.length] = additionalOption;
        } else {
            result = Arrays.copyOf(defaultOptions, defaultOptions.length);
            result[checkIndex] = additionalOption;
        }
        return Fj.as(result);
    }

    /**
     * Returns:
     * <ul>
     *     <li>
     *         {@code -1}: no need to merge;
     *     </li>
     *     <li>
     *         {@code 0} to {@code defaultOptions.length - 1}: should override;
     *     </li>
     *     <li>
     *         {@code defaultOptions.length}: should append;
     *     </li>
     * </ul>
     */
    private static int checkAdditionalOption(
        @Nonnull Option<?, ?> additionalOption,
        @Nonnull Option<?, ?> @Nonnull [] defaultOptions
    ) {
        for (int i = 0; i < defaultOptions.length; i++) {
            Option<?, ?> defaultOption = defaultOptions[i];
            if (Objects.equals(additionalOption.key(), defaultOption.key())) {
                if (!Objects.equals(additionalOption.value(), defaultOption.value())) {
                    return i;
                }
                return -1;
            }
        }
        return defaultOptions.length;
    }

    /**
     * Returns whether the given options contain an instance of {@link Option} whose key equals the given key and whose
     * value is enabled, checked by
     * {@link space.sunqian.fj.base.string.StringKit#isEnabled(CharSequence)}.
     * <p>
     * An instance of {@link Option} is enabled when its value is {@code Boolean.TRUE}, a number equal to {@code 1}, or
     * a string enabled by {@link space.sunqian.fj.base.string.StringKit#isEnabled(CharSequence)}; any other value,
     * including {@code null}, is disabled.
     *
     * @param key     the given key
     * @param options the given options
     * @return whether the matching {@link Option} is enabled
     */
    public static boolean isEnabled(@Nonnull Object key, @Nonnull Option<?, ?> @Nonnull ... options) {
        @Nullable Option<?, ?> option = OptionKit.findOption(key, options);
        if (option == null) {
            return false;
        }
        Object value = option.value();
        if (value == null) {
            return false;
        }
        if (value instanceof Boolean) {
            return (boolean) value;
        }
        if (value instanceof Number) {
            return ((Number) value).intValue() == 1;
        }
        if (value instanceof String) {
            return StringKit.isEnabled((String) value);
        }
        return false;
    }

    private OptionKit() {
    }
}
