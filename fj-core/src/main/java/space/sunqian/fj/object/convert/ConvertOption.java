package space.sunqian.fj.object.convert;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.annotation.RetainedParam;
import space.sunqian.fj.Fj;
import space.sunqian.fj.base.chars.CharsKit;
import space.sunqian.fj.base.date.DateFormatter;
import space.sunqian.fj.base.lang.Option;
import space.sunqian.fj.base.lang.OptionKit;
import space.sunqian.fj.base.number.NumberFormatter;
import space.sunqian.fj.collect.ArrayKit;
import space.sunqian.fj.io.ByteIO;
import space.sunqian.fj.io.CharIO;
import space.sunqian.fj.object.bean.BeanCopier;
import space.sunqian.fj.object.bean.BeanIntrospector;
import space.sunqian.fj.object.bean.BeanType;
import space.sunqian.fj.object.bean.PropertyType;
import space.sunqian.fj.object.builder.BuilderProvider;

import java.nio.charset.Charset;
import java.util.Map;

/**
 * Option for object conversion and data mapping.
 *
 * @author sunqian
 */
public enum ConvertOption {

    /**
     * Key of {@link #strictSourceTypeMode(boolean)}.
     * <p>
     * Option to enable strict source type mode. In strict type mode, the conversion will strictly treat the source
     * object as the specified source type.
     * <p>
     * By default, this option is disabled. In this case, if some error occurs when introspecting the source type, the
     * conversion will try again with the {@link Object#getClass()} as the source type.
     */
    STRICT_SOURCE_TYPE_MODE,

    /**
     * Key of {@link #strictTargetTypeMode(boolean)}.
     * <p>
     * Option to enable strict target type mode. In strict type mode, the conversion will strictly convert the source
     * object to the target type, especially for target wildcard type and type variables.
     * <p>
     * By default, this option is disabled. In this case, the target type for wildcard and type variables will be
     * treated as their bounds type. For example, the target type of {@code ? extends String} will be treated as
     * {@code String}.
     */
    STRICT_TARGET_TYPE_MODE,

    /**
     * Key of {@link #newInstanceMode(boolean)}.
     * <p>
     * Option to enable new instance mode. In new instance mode, the conversion will always create a new instance of the
     * target type even if the target type is assignable from the source type.
     * <p>
     * By default, this option is disabled. In this case, the conversion could return the source object if the target
     * type is assignable from the source type.
     */
    NEW_INSTANCE_MODE,

    /**
     * Key of {@link #beanIntrospector(BeanIntrospector)}.
     */
    BEAN_INTROSPECTOR,

    /**
     * Key of {@link #builderProvider(BuilderProvider)}.
     */
    BUILDER_PROVIDER,

    /**
     * Key of {@link #beanCopier(BeanCopier)}.
     */
    BEAN_COPIER,

    /**
     * Key of {@link #sourceBeanType(BeanType)}.
     */
    SOURCE_BEAN_TYPE,

    /**
     * Key of {@link #targetBeanType(BeanType)}.
     */
    TARGET_BEAN_TYPE,

    /**
     * Key of {@link #sourcePropertyType(PropertyType)}.
     */
    SOURCE_PROPERTY_TYPE,

    /**
     * Key of {@link #targetPropertyType(PropertyType)}.
     */
    TARGET_PROPERTY_TYPE,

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

    /**
     * Key of {@link #byteIO(ByteIO)}.
     */
    BYTE_IO,

    /**
     * Key of {@link #charIO(CharIO)}.
     */
    CHAR_IO,

    /**
     * Key of {@link #charset(Charset)}.
     */
    CHARSET,

    /**
     * Key of {@link #dateFormatter(DateFormatter)}.
     */
    DATE_FORMATTER,

    /**
     * Key of {@link #numberFormatter(NumberFormatter)}.
     */
    NUMBER_FORMATTER,
    ;

    /**
     * Sets option to enable strict source type mode. In strict type mode, the conversion will strictly treat the source
     * object as the specified source type.
     * <p>
     * By default, this option is disabled. In this case, if some error occurs when introspecting the source type, the
     * conversion will try again with the {@link Object#getClass()} as the source type.
     *
     * @param strictSourceType whether to enable strict source type mode
     * @return an option to specify to enable/disable strict source type mode
     */
    public static @Nonnull Option<@Nonnull ConvertOption, ?> strictSourceTypeMode(boolean strictSourceType) {
        return Option.of(STRICT_SOURCE_TYPE_MODE, strictSourceType);
    }

    /**
     * Returns whether the given options specify to enable strict source type mode. The related option configuration
     * method is {@link #strictSourceTypeMode(boolean)}.
     *
     * @param options the given options
     * @return {@code true} if the given options specify to enable strict source type mode, {@code false} otherwise
     */
    public static boolean isStrictSourceTypeMode(@Nonnull Option<?, ?> @Nonnull [] options) {
        return OptionKit.isEnabled(ConvertOption.STRICT_SOURCE_TYPE_MODE, options);
    }

    /**
     * Sets option to enable strict target type mode. In strict type mode, the conversion will strictly convert the
     * source object to the target type, especially for target wildcard type and type variables.
     * <p>
     * By default, this option is disabled. In this case, the target type for wildcard and type variables will be
     * treated as their bounds type. For example, the target type of {@code ? extends String} will be treated as
     * {@code String}.
     *
     * @param strictTargetType whether to enable strict target type mode
     * @return an option to specify to enable/disable strict target type mode
     */
    public static @Nonnull Option<@Nonnull ConvertOption, ?> strictTargetTypeMode(boolean strictTargetType) {
        return Option.of(STRICT_TARGET_TYPE_MODE, strictTargetType);
    }

    /**
     * Returns whether the given options specify to enable strict target type mode. The related option configuration
     * method is {@link #strictTargetTypeMode(boolean)}.
     *
     * @param options the given options
     * @return {@code true} if the given options specify to enable strict target type mode, {@code false} otherwise
     */
    public static boolean isStrictTargetTypeMode(@Nonnull Option<?, ?> @Nonnull [] options) {
        return OptionKit.isEnabled(ConvertOption.STRICT_TARGET_TYPE_MODE, options);
    }

    /**
     * Sets option to enable new instance mode. In new instance mode, the conversion will attempt to create a new
     * instance of the target type even if the target type is assignable from the source type.
     * <p>
     * By default, this option is disabled. In this case, the conversion could return the source object if the target
     * type is assignable from the source type.
     *
     * @param newInstanceMode whether to enable new instance mode
     * @return an option to specify to enable/disable new instance mode
     */
    public static @Nonnull Option<@Nonnull ConvertOption, ?> newInstanceMode(boolean newInstanceMode) {
        return Option.of(NEW_INSTANCE_MODE, newInstanceMode);
    }

    /**
     * Returns whether the given options specify to enable new instance mode. The related option configuration method is
     * {@link #newInstanceMode(boolean)}.
     *
     * @param options the given options
     * @return {@code true} if the given options specify to enable new instance mode, {@code false} otherwise
     */
    public static boolean isNewInstanceMode(@Nonnull Option<?, ?> @Nonnull [] options) {
        return OptionKit.isEnabled(ConvertOption.NEW_INSTANCE_MODE, options);
    }

    /**
     * Returns an option to specify the {@link BeanIntrospector}.
     * <p>
     * By default, {@link BeanIntrospector#defaultIntrospector()} is used.
     *
     * @param beanIntrospector the specified {@link BeanIntrospector}
     * @return an option to specify the {@link BeanIntrospector}
     */
    public static @Nonnull Option<@Nonnull ConvertOption, @Nonnull BeanIntrospector> beanIntrospector(
        @Nonnull BeanIntrospector beanIntrospector
    ) {
        return Option.of(BEAN_INTROSPECTOR, beanIntrospector);
    }

    /**
     * Returns the specified {@link BeanIntrospector} from the given options, or
     * {@link BeanIntrospector#defaultIntrospector()} if the given options does not contain a
     * {@link ConvertOption#BEAN_INTROSPECTOR}.
     *
     * @param options the given options
     * @return the specified {@link BeanIntrospector} from the given options, or
     * {@link BeanIntrospector#defaultIntrospector()} if the given options does not contain a
     * {@link ConvertOption#BEAN_INTROSPECTOR}
     */
    public static @Nonnull BeanIntrospector getBeanIntrospector(
        @Nonnull Option<?, ?> @Nonnull ... options
    ) {
        return Fj.nonnull(
            OptionKit.findValue(ConvertOption.BEAN_INTROSPECTOR, options),
            BeanIntrospector.defaultIntrospector()
        );
    }

    /**
     * Returns an option to specify the {@link BuilderProvider} to generate data object during the conversion.
     * <p>
     * By default, the {@link BuilderProvider#defaultProvider()} is used.
     *
     * @param builderProvider the {@link BuilderProvider} to be specified
     * @return an option to specify the {@link BuilderProvider} to generate data object during the conversion
     */
    public static @Nonnull Option<@Nonnull ConvertOption, @Nonnull BuilderProvider> builderProvider(
        @Nonnull BuilderProvider builderProvider
    ) {
        return Option.of(BUILDER_PROVIDER, builderProvider);
    }

    /**
     * Returns the specified {@link BuilderProvider} from the given options, or
     * {@link BuilderProvider#defaultProvider()} if the given options does not contain a
     * {@link ConvertOption#BUILDER_PROVIDER}.
     *
     * @param options the given options
     * @return the specified {@link BuilderProvider} from the given options, or
     * {@link BuilderProvider#defaultProvider()} if the given options does not contain a
     * {@link ConvertOption#BUILDER_PROVIDER}
     */
    public static @Nonnull BuilderProvider getBuilderProvider(
        @Nonnull Option<?, ?> @Nonnull ... options
    ) {
        return Fj.nonnull(
            OptionKit.findValue(ConvertOption.BUILDER_PROVIDER, options),
            BuilderProvider.defaultProvider()
        );
    }

    /**
     * Returns an option to specify the {@link BeanCopier}.
     * <p>
     * By default, the {@link BeanCopier#defaultCopier()} is used.
     *
     * @param beanCopier the {@link BeanCopier} to be specified
     * @return an option to specify the {@link BeanCopier}
     */
    public static @Nonnull Option<@Nonnull ConvertOption, @Nonnull BeanCopier> beanCopier(
        @Nonnull BeanCopier beanCopier
    ) {
        return Option.of(BEAN_COPIER, beanCopier);
    }

    /**
     * Returns the specified {@link BeanCopier} from the given options, or {@link BeanCopier#defaultCopier()} if the
     * given options does not contain a {@link ConvertOption#BEAN_COPIER}.
     *
     * @param options the given options
     * @return the specified {@link BeanCopier} from the given options, or {@link BeanCopier#defaultCopier()} if the
     * given options does not contain a {@link ConvertOption#BEAN_COPIER}
     */
    public static @Nonnull BeanCopier getBeanCopier(@Nonnull Option<?, ?> @Nonnull ... options) {
        return Fj.nonnull(
            OptionKit.findValue(ConvertOption.BEAN_COPIER, options),
            BeanCopier.defaultCopier()
        );
    }

    /**
     * Returns an option to specify the source {@link BeanType}.
     *
     * @param beanType the source {@link BeanType}
     * @return an option to specify the source {@link BeanType}
     */
    public static @Nonnull Option<@Nonnull ConvertOption, @Nonnull BeanType> sourceBeanType(
        @Nonnull BeanType beanType
    ) {
        return Option.of(SOURCE_BEAN_TYPE, beanType);
    }

    /**
     * Returns the specified source {@link BeanType} from the given options, or {@code null} if not present.
     *
     * @param options the given options
     * @return the specified source {@link BeanType} from the given options, or {@code null} if not present
     */
    public static @Nullable BeanType getSourceBeanType(@Nonnull Option<?, ?> @Nonnull ... options) {
        return OptionKit.findValue(ConvertOption.SOURCE_BEAN_TYPE, options);
    }

    /**
     * Returns an option to specify the target {@link BeanType}.
     *
     * @param beanType the target {@link BeanType}
     * @return an option to specify the target {@link BeanType}
     */
    public static @Nonnull Option<@Nonnull ConvertOption, @Nonnull BeanType> targetBeanType(
        @Nonnull BeanType beanType
    ) {
        return Option.of(TARGET_BEAN_TYPE, beanType);
    }

    /**
     * Returns the specified target {@link BeanType} from the given options, or {@code null} if not present.
     *
     * @param options the given options
     * @return the specified target {@link BeanType} from the given options, or {@code null} if not present
     */
    public static @Nullable BeanType getTargetBeanType(@Nonnull Option<?, ?> @Nonnull ... options) {
        return OptionKit.findValue(ConvertOption.TARGET_BEAN_TYPE, options);
    }

    /**
     * Returns an option to specify the source {@link PropertyType}.
     *
     * @param propertyType the source {@link PropertyType}
     * @return an option to specify the source {@link PropertyType}
     */
    public static @Nonnull Option<@Nonnull ConvertOption, @Nonnull PropertyType> sourcePropertyType(
        @Nonnull PropertyType propertyType
    ) {
        return Option.of(SOURCE_PROPERTY_TYPE, propertyType);
    }

    /**
     * Returns the specified source {@link PropertyType} from the given options, or {@code null} if not present.
     *
     * @param options the given options
     * @return the specified source {@link PropertyType} from the given options, or {@code null} if not present
     */
    public static @Nullable PropertyType getSourcePropertyType(@Nonnull Option<?, ?> @Nonnull ... options) {
        return OptionKit.findValue(ConvertOption.SOURCE_PROPERTY_TYPE, options);
    }

    /**
     * Returns an option to specify the target {@link PropertyType}.
     *
     * @param propertyType the target {@link PropertyType}
     * @return an option to specify the target {@link PropertyType}
     */
    public static @Nonnull Option<@Nonnull ConvertOption, @Nonnull PropertyType> targetPropertyType(
        @Nonnull PropertyType propertyType
    ) {
        return Option.of(TARGET_PROPERTY_TYPE, propertyType);
    }

    /**
     * Returns the specified target {@link PropertyType} from the given options, or {@code null} if not present.
     *
     * @param options the given options
     * @return the specified target {@link PropertyType} from the given options, or {@code null} if not present
     */
    public static @Nullable PropertyType getTargetPropertyType(@Nonnull Option<?, ?> @Nonnull ... options) {
        return OptionKit.findValue(ConvertOption.TARGET_PROPERTY_TYPE, options);
    }

    /**
     * Returns an option to ignore copy properties with the specified property names (or key for map).
     * <p>
     * By default, all readable properties will be attempted to be copied.
     *
     * @param ignoredProperties the names (or key) of ignored properties
     * @return an option to ignore copy properties with the specified property names (or key for map)
     */
    public static @Nonnull Option<@Nonnull ConvertOption, @Nonnull Object @Nonnull []> ignoreProperties(
        @Nonnull @RetainedParam Object @Nonnull ... ignoredProperties
    ) {
        return Option.of(IGNORE_PROPERTIES, ignoredProperties);
    }

    /**
     * Check whether the property is specified to ignore by the given options. The related option
     * {@link #ignoreProperties(Object...)}.
     *
     * @param propertyName the property name to check
     * @param options      the given options
     * @return {@code true} if the property is specified to ignore, {@code false} otherwise
     */
    public static boolean isIgnoreProperty(@Nonnull Object propertyName, @Nonnull Option<?, ?> @Nonnull [] options) {
        Object[] ignoredProperties = OptionKit.findValue(ConvertOption.IGNORE_PROPERTIES, options);
        if (ignoredProperties == null) {
            return false;
        }
        return ArrayKit.indexOf(ignoredProperties, propertyName) >= 0;
    }

    /**
     * Returns an option to specify whether ignores {@code null} properties from the source object in the conversion.
     * <p>
     * By default, this option is disabled.
     *
     * @param ignoreNull whether ignores {@code null} properties from the source object
     * @return an option to specify to ignore null properties from the source object in the conversion
     */
    public static @Nonnull Option<@Nonnull ConvertOption, ?> ignoreNull(boolean ignoreNull) {
        return Option.of(IGNORE_NULL, ignoreNull);
    }

    /**
     * Check whether the given option specifies to enable to ignore null values. The related option
     * {@link #ignoreNull(boolean)}.
     *
     * @param options the given options to check
     * @return {@code true} if the option specifies to enable to ignore null values, {@code false} otherwise
     */
    public static boolean isIgnoreNull(@Nonnull Option<?, ?> @Nonnull [] options) {
        return OptionKit.isEnabled(ConvertOption.IGNORE_NULL, options);
    }

    /**
     * Returns an option to specify whether includes {@code class} properties, which from {@link Object#getClass()}, for
     * the source object in the conversion.
     * <p>
     * By default, this option is disabled.
     *
     * @param includeClass whether includes {@code class} properties, which from {@link Object#getClass()}, for the
     *                     source object
     * @return an option to specify to include {@code class} properties, which from {@link Object#getClass()}, for the
     * source object in the conversion
     */
    public static @Nonnull Option<@Nonnull ConvertOption, ?> includeClass(boolean includeClass) {
        return Option.of(INCLUDE_CLASS, includeClass);
    }

    /**
     * Check whether the given option specifies to enable to include {@code class} properties, which from
     * {@link Object#getClass()}. The related option configuration method is {@link #includeClass(boolean)}.
     *
     * @param options the given options to check
     * @return {@code true} if the option specifies to enable to include {@code class} properties, {@code false}
     * otherwise
     */
    @SuppressWarnings("BooleanMethodIsAlwaysInverted")
    public static boolean isIncludeClass(@Nonnull Option<?, ?> @Nonnull [] options) {
        return OptionKit.isEnabled(ConvertOption.INCLUDE_CLASS, options);
    }

    /**
     * Returns an option to specify the {@link ByteIO} if needed.
     * <p>
     * By default, the {@link ByteIO#defaultIO()} is used.
     *
     * @param byteIO the {@link ByteIO} to be specified
     * @return an option to specify the {@link ByteIO} if needed
     */
    public static @Nonnull Option<@Nonnull ConvertOption, @Nonnull ByteIO> byteIO(@Nonnull ByteIO byteIO) {
        return Option.of(BYTE_IO, byteIO);
    }

    /**
     * Returns the specified {@link ByteIO} from the given options, or {@link ByteIO#defaultIO()} if the given options
     * does not contain a {@link ConvertOption#BYTE_IO}.
     *
     * @param options the given options
     * @return the specified {@link ByteIO} from the given options, or {@link ByteIO#defaultIO()} if the given options
     * does not contain a {@link ConvertOption#BYTE_IO}
     */
    public static @Nonnull ByteIO getByteIO(@Nonnull Option<?, ?> @Nonnull [] options) {
        return Fj.nonnull(
            OptionKit.findValue(ConvertOption.BYTE_IO, options),
            ByteIO.defaultIO()
        );
    }

    /**
     * Returns an option to specify the {@link CharIO} if needed.
     * <p>
     * By default, the {@link CharIO#defaultIO()} is used.
     *
     * @param charIO the {@link CharIO} to be specified
     * @return an option to specify the {@link CharIO} if needed
     */
    public static @Nonnull Option<@Nonnull ConvertOption, @Nonnull CharIO> charIO(@Nonnull CharIO charIO) {
        return Option.of(CHAR_IO, charIO);
    }

    /**
     * Returns the specified {@link CharIO} from the given options, or {@link CharIO#defaultIO()} if the given options
     * does not contain a {@link ConvertOption#CHAR_IO}.
     *
     * @param options the given options
     * @return the specified {@link CharIO} from the given options, or {@link CharIO#defaultIO()} if the given options
     * does not contain a {@link ConvertOption#CHAR_IO}
     */
    public static @Nonnull CharIO getCharIO(@Nonnull Option<?, ?> @Nonnull [] options) {
        return Fj.nonnull(
            OptionKit.findValue(ConvertOption.CHAR_IO, options),
            CharIO.defaultIO()
        );
    }

    /**
     * Returns an option to specify the {@link Charset} if needed.
     * <p>
     * By default, the {@link CharsKit#defaultCharset()} is used.
     *
     * @param charset the {@link Charset} to be specified
     * @return an option to specify the {@link Charset} if needed
     */
    public static @Nonnull Option<@Nonnull ConvertOption, @Nonnull Charset> charset(
        @Nonnull Charset charset
    ) {
        return Option.of(CHARSET, charset);
    }

    /**
     * Returns the specified {@link Charset} from the given options, or {@link CharsKit#defaultCharset()} if the given
     * options does not contain a {@link ConvertOption#CHARSET}.
     *
     * @param options the given options
     * @return the specified {@link Charset} from the given options, or {@link CharsKit#defaultCharset()} if the given
     * options does not contain a {@link ConvertOption#CHARSET}
     */
    public static @Nonnull Charset getCharset(@Nonnull Option<?, ?> @Nonnull [] options) {
        return Fj.nonnull(
            OptionKit.findValue(ConvertOption.CHARSET, options),
            CharsKit.defaultCharset()
        );
    }

    /**
     * Returns an option to specify the {@link DateFormatter} if needed.
     * <p>
     * By default, the {@link DateFormatter#defaultFormatter()} is used.
     *
     * @param dateFormatter the {@link DateFormatter} to be specified
     * @return an option to specify the {@link DateFormatter} if needed
     */
    public static @Nonnull Option<@Nonnull ConvertOption, @Nonnull DateFormatter> dateFormatter(
        @Nonnull DateFormatter dateFormatter
    ) {
        return Option.of(DATE_FORMATTER, dateFormatter);
    }

    /**
     * Returns the specified {@link DateFormatter} from the given options, or {@link DateFormatter#defaultFormatter()}
     * if the given options does not contain a {@link ConvertOption#DATE_FORMATTER}.
     *
     * @param options the given options
     * @return the specified {@link DateFormatter} from the given options, or {@link DateFormatter#defaultFormatter()}
     * if the given options does not contain a {@link ConvertOption#DATE_FORMATTER}
     */
    public static @Nonnull DateFormatter getDateFormatter(@Nonnull Option<?, ?> @Nonnull [] options) {
        return Fj.nonnull(
            OptionKit.findValue(ConvertOption.DATE_FORMATTER, options),
            DateFormatter.defaultFormatter()
        );
    }

    /**
     * Returns an option to specify the {@link NumberFormatter} if needed.
     * <p>
     * By default, {@link NumberFormatter#common()} is used.
     *
     * @param numberFormatter the {@link NumberFormatter} to be specified
     * @return an option to specify the {@link NumberFormatter} if needed
     */
    public static @Nonnull Option<@Nonnull ConvertOption, @Nonnull NumberFormatter> numberFormatter(
        @Nonnull NumberFormatter numberFormatter
    ) {
        return Option.of(NUMBER_FORMATTER, numberFormatter);
    }

    /**
     * Returns the specified {@link NumberFormatter} from the given options, or {@link NumberFormatter#common()} if the
     * given options does not contain a {@link ConvertOption#NUMBER_FORMATTER}.
     *
     * @param options the given options
     * @return the specified {@link NumberFormatter} from the given options, or {@link NumberFormatter#common()} if the
     * given options does not contain a {@link ConvertOption#NUMBER_FORMATTER}
     */
    public static @Nonnull NumberFormatter getNumberFormatter(@Nonnull Option<?, ?> @Nonnull [] options) {
        return Fj.nonnull(
            OptionKit.findValue(ConvertOption.NUMBER_FORMATTER, options),
            NumberFormatter.common()
        );
    }
}
