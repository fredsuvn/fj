package space.sunqian.fj.base.option;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.annotation.RetainedParam;
import space.sunqian.fj.Fj;
import space.sunqian.fj.base.string.StringKit;

import java.util.Arrays;
import java.util.Objects;

/**
 * Utilities for {@link Option} arrays.
 *
 * @author sunqian
 */
public class OptionKit {

    /**
     * Returns the first option whose key equals the given key, or {@code null} if none matches. The result is cast to
     * the given option type {@code O}.
     *
     * @param key     the given key
     * @param options the given options
     * @param <K>     the key type
     * @param <V>     the value type
     * @param <O>     the returned option type
     * @return the matching option, or {@code null}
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
     * Returns the value of the first option whose key equals the given key, or {@code null} if none matches. The result
     * is cast to the given value type {@code V}.
     *
     * @param key     the given key
     * @param options the given options
     * @param <V>     the value type
     * @return the value of the matching option, or {@code null}
     */
    public static <V> V findValue(@Nonnull Object key, @Nonnull Option<?, ?> @Nonnull ... options) {
        @Nullable Option<?, V> option = OptionKit.findOption(key, options);
        return option == null ? null : option.value();
    }

    /**
     * Returns whether the given options contain an option whose key equals the given key.
     *
     * @param key     the given key
     * @param options the given options
     * @return whether the given options contain a matching option
     */
    public static boolean containsKey(@Nonnull Object key, @Nonnull Option<?, ?> @Nonnull ... options) {
        return OptionKit.findOption(key, options) != null;
    }

    /**
     * Merges the additional options into the default options.
     * <p>
     * If there are no additional options, the default options array is returned as is. Otherwise, a new array is
     * created: an additional option whose key exists in the default options replaces the default option at the same
     * index, and an additional option with a new key is appended in the order of the additional options.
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
        if (additionalOptions.length == 0) {
            return Fj.as(defaultOptions);
        }
        int newCount = 0;
        SKIP_COUNT:
        for (Option<?, ?> additionalOption : additionalOptions) {
            for (Option<?, ?> defaultOption : defaultOptions) {
                if (Objects.equals(additionalOption.key(), defaultOption.key())) {
                    continue SKIP_COUNT;
                }
            }
            newCount++;
        }
        Option<?, ?>[] result = Arrays.copyOf(defaultOptions, defaultOptions.length + newCount);
        int additionalIndex = defaultOptions.length;
        ADDITIONAL:
        for (Option<?, ?> additionalOption : additionalOptions) {
            for (int i = 0; i < defaultOptions.length; i++) {
                Option<?, ?> defaultOption = defaultOptions[i];
                if (Objects.equals(defaultOption.key(), additionalOption.key())) {
                    result[i] = additionalOption;
                    continue ADDITIONAL;
                }
            }
            result[additionalIndex++] = additionalOption;
        }
        return Fj.as(result);
    }

    /**
     * Merges one additional option into the default options.
     * <p>
     * A new array is always created: if the key of the additional option exists in the default options, it replaces the
     * default option at the same index; otherwise it is appended.
     *
     * @param defaultOptions   the default options
     * @param additionalOption the additional option
     * @param <K>              the key type
     * @param <V>              the value type
     * @return the merged options
     */
    public static <K, V> @Nonnull Option<K, V> @Nonnull [] mergeOption(
        @Nonnull Option<?, ?> @Nonnull [] defaultOptions,
        @Nonnull Option<?, ?> additionalOption
    ) {
        for (int i = 0; i < defaultOptions.length; i++) {
            if (Objects.equals(defaultOptions[i].key(), additionalOption.key())) {
                Option<?, ?>[] result = Arrays.copyOf(defaultOptions, defaultOptions.length);
                result[i] = additionalOption;
                return Fj.as(result);
            }
        }
        Option<?, ?>[] result = Arrays.copyOf(defaultOptions, defaultOptions.length + 1);
        result[defaultOptions.length] = additionalOption;
        return Fj.as(result);
    }

    /**
     * Returns whether the given options contain an option whose key equals the given key and whose value is enabled,
     * checked by {@link StringKit#isEnabled(CharSequence)}.
     * <p>
     * An option is enabled when its value is {@code Boolean.TRUE}, a number equal to {@code 1}, or a string enabled by
     * {@link StringKit#isEnabled(CharSequence)}; any other value, including {@code null}, is disabled.
     *
     * @param key     the given key
     * @param options the given options
     * @return whether the matching option is enabled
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
