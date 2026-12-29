package space.sunqian.fj.object.bean;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.RetainedParam;
import space.sunqian.fj.base.lang.Option;
import space.sunqian.fj.base.lang.OptionKit;
import space.sunqian.fj.collect.ArrayKit;

/**
 * Option for bean property copying.
 *
 * @author sunqian
 */
public enum BeanOption {

    /**
     * Key of {@link #ignoreProperties(Object...)}.
     */
    IGNORE_PROPERTIES,

    /**
     * Key of {@link #ignoreNull(boolean)}.
     */
    IGNORE_NULL,

    /**
     * Key of {@link #includeClass(boolean)}.
     */
    INCLUDE_CLASS,
    ;

    /**
     * Returns an option to ignore copy properties with the specified property names (or key for map).
     * <p>
     * By default, all readable properties will be attempted to be copied.
     *
     * @param ignoredProperties the names (or key) of ignored properties
     * @return an option to ignore copy properties with the specified property names (or key for map)
     */
    public static @Nonnull Option<@Nonnull BeanOption, @Nonnull Object @Nonnull []> ignoreProperties(
        @Nonnull @RetainedParam Object @Nonnull ... ignoredProperties
    ) {
        return Option.of(IGNORE_PROPERTIES, ignoredProperties);
    }

    /**
     * Check whether the property is specified to ignore by the given options. The related option is
     * {@link #ignoreProperties(Object...)}.
     *
     * @param propertyName the property name to check
     * @param options      the given options
     * @return {@code true} if the property is specified to ignore, {@code false} otherwise
     */
    public static boolean isIgnoreProperty(@Nonnull Object propertyName, @Nonnull Option<?, ?> @Nonnull [] options) {
        Object[] ignoredProperties = OptionKit.findValue(BeanOption.IGNORE_PROPERTIES, options);
        if (ignoredProperties == null) {
            return false;
        }
        return ArrayKit.indexOf(ignoredProperties, propertyName) >= 0;
    }

    /**
     * Returns an option to specify whether ignores {@code null} properties from the source object during copying.
     * <p>
     * By default, this option is disabled.
     *
     * @param ignoreNull whether ignores {@code null} properties from the source object
     * @return an option to specify to ignore null properties from the source object during copying
     */
    public static @Nonnull Option<@Nonnull BeanOption, ?> ignoreNull(boolean ignoreNull) {
        return Option.of(IGNORE_NULL, ignoreNull);
    }

    /**
     * Check whether the given options specify to ignore null properties. The related option is
     * {@link #ignoreNull(boolean)}.
     *
     * @param options the given options to check
     * @return {@code true} if the options specify to ignore null properties, {@code false} otherwise
     */
    public static boolean isIgnoreNull(@Nonnull Option<?, ?> @Nonnull [] options) {
        return OptionKit.isEnabled(BeanOption.IGNORE_NULL, options);
    }

    /**
     * Returns an option to specify whether includes {@code class} properties, which from {@link Object#getClass()}, for
     * the source object during copying.
     * <p>
     * By default, this option is disabled.
     *
     * @param includeClass whether includes {@code class} properties, which from {@link Object#getClass()}, for the
     *                     source object
     * @return an option to specify to include {@code class} properties, which from {@link Object#getClass()}, for the
     * source object during copying
     */
    public static @Nonnull Option<@Nonnull BeanOption, ?> includeClass(boolean includeClass) {
        return Option.of(INCLUDE_CLASS, includeClass);
    }

    /**
     * Check whether the given options specify to include {@code class} properties, which from
     * {@link Object#getClass()}. The related option configuration method is {@link #includeClass(boolean)}.
     *
     * @param options the given options to check
     * @return {@code true} if the options specify to include {@code class} properties, {@code false} otherwise
     */
    @SuppressWarnings("BooleanMethodIsAlwaysInverted")
    public static boolean isIncludeClass(@Nonnull Option<?, ?> @Nonnull [] options) {
        return OptionKit.isEnabled(BeanOption.INCLUDE_CLASS, options);
    }
}
