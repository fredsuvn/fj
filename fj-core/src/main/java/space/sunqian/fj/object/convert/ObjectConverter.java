package space.sunqian.fj.object.convert;

import space.sunqian.annotation.Immutable;
import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.annotation.ThreadSafe;
import space.sunqian.fj.Fj;
import space.sunqian.fj.base.lang.Option;
import space.sunqian.fj.base.lang.OptionKit;
import space.sunqian.fj.collect.ArrayKit;
import space.sunqian.fj.object.bean.BeanCopier;
import space.sunqian.fj.object.builder.BuilderProvider;
import space.sunqian.fj.object.convert.converters.AssignableConverter;
import space.sunqian.fj.object.convert.converters.CommonConverter;
import space.sunqian.fj.reflect.TypeRef;

import java.lang.reflect.Type;
import java.util.Collections;
import java.util.List;

/**
 * This interface is used to convert an object from the specified type to the target type.
 * <p>
 * An {@link ObjectConverter} is a conversion node that can also be a composite of other converters. The basic method
 * {@link #convert(Object, Type, Type, ObjectConverter, Option...)} returns {@link #UNSUPPORTED} when it cannot handle
 * the conversion so that a composite converter can try the next converter. The high-level conversion methods merge the
 * default options and throw {@link UnsupportedObjectConvertException} when every converter returns
 * {@link #UNSUPPORTED}.
 * <p>
 * A {@link ObjectConverter} can have a list of default options. The parameter options of a conversion method (such as
 * {@link #convert(Object, Type, Type, Option...)}) will be merged with the default options when the method is called,
 * and any parameter option with the same key as a default option will override it. The supported built-in options are
 * defined in {@link ConvertOption}.
 * <p>
 * The thread safety of the methods in this interface is determined by its dependent option objects, such as
 * {@link BuilderProvider}, {@link BeanCopier}, and other objects. By default, they are all thread-safe.
 * <p>
 * The converters and default options supplied to a converter must be safe for concurrent use.
 *
 * @author sunqian
 * @implNote The default implementations of {@link ObjectConverter} support annotations defined in
 * {@link space.sunqian.fj.object.annotation}.
 */
@ThreadSafe
public interface ObjectConverter {

    /**
     * A sentinel returned by the basic conversion method to indicate that the converter does not support the
     * conversion. It must not be returned as a valid conversion result.
     */
    @Nonnull
    Object UNSUPPORTED = new Object();

    /**
     * Returns the default {@link ObjectConverter}. Here are converters in the default converter:
     * <ul>
     *     <li>{@link AssignableConverter#getInstance()};</li>
     *     <li>{@link CommonConverter#getInstance()};</li>
     * </ul>
     *
     * @return the default converter
     * @see AssignableConverter
     * @see CommonConverter
     */
    static @Nonnull ObjectConverter defaultConverter() {
        return ObjectConverterBack.DEFAULT;
    }

    /**
     * Creates and returns a new {@link ObjectConverter} with the given converters.
     *
     * @param converters the given converters
     * @return a new {@link ObjectConverter} with the given converters
     */
    static @Nonnull ObjectConverter newConverter(@Nonnull ObjectConverter @Nonnull ... converters) {
        return newConverter(ArrayKit.list(converters));
    }

    /**
     * Creates and returns a new {@link ObjectConverter} with given converters.
     *
     * @param converters given converters
     * @return a new {@link ObjectConverter} with given converters
     */
    static @Nonnull ObjectConverter newConverter(@Nonnull List<@Nonnull ObjectConverter> converters) {
        return newConverter(converters, Collections.emptyList());
    }

    /**
     * Creates and returns a new {@link ObjectConverter} with given converters and default options.
     *
     * @param converters     given converters
     * @param defaultOptions given default options
     * @return a new {@link ObjectConverter} with given converters and default options
     */
    static @Nonnull ObjectConverter newConverter(
        @Nonnull List<@Nonnull ObjectConverter> converters,
        @Nonnull List<@Nonnull Option<?, ?>> defaultOptions
    ) {
        return new ObjectConverterBack(converters, defaultOptions);
    }

    /**
     * Converts the given source object to the target type.
     * <p>
     * The conversion options parameter can be empty, in which case the default options will be used. Otherwise, the
     * conversion operation uses the options merged from the default and conversion options, where conversion options
     * override defaults for the same key.
     *
     * @param src        the given source object
     * @param targetType the target type
     * @param options    the conversion options
     * @param <T>        the target type
     * @return the converted object, {@code null} is permitted
     * @throws UnsupportedObjectConvertException if the conversion to the target type is unsupported
     * @throws ObjectConvertException            if the conversion failed
     */
    default <T> @Nullable T convert(
        @Nullable Object src,
        @Nonnull Class<? extends T> targetType,
        @Nonnull Option<?, ?> @Nonnull ... options
    ) throws UnsupportedObjectConvertException, ObjectConvertException {
        return Fj.as(convert(src, (Type) targetType, options));
    }

    /**
     * Converts the given source object from the specified source type to the target type.
     * <p>
     * The conversion options parameter can be empty, in which case the default options will be used. Otherwise, the
     * conversion operation uses the options merged from the default and conversion options, where conversion options
     * override defaults for the same key.
     *
     * @param src        the given source object
     * @param srcType    the specified source type
     * @param targetType the target type
     * @param options    the conversion options
     * @param <T>        the target type
     * @return the converted object, {@code null} is permitted
     * @throws UnsupportedObjectConvertException if the conversion from the specified source type to the target type is
     *                                           unsupported
     * @throws ObjectConvertException            if the conversion failed
     */
    default <T> @Nullable T convert(
        @Nullable Object src,
        @Nonnull Type srcType,
        @Nonnull Class<? extends T> targetType,
        @Nonnull Option<?, ?> @Nonnull ... options
    ) throws UnsupportedObjectConvertException, ObjectConvertException {
        return Fj.as(convert(src, srcType, (Type) targetType, options));
    }

    /**
     * Converts the given source object to the target type.
     * <p>
     * The conversion options parameter can be empty, in which case the default options will be used. Otherwise, the
     * conversion operation uses the options merged from the default and conversion options, where conversion options
     * override defaults for the same key.
     *
     * @param src        the given source object
     * @param targetType the type ref of the target type
     * @param options    the conversion options
     * @param <T>        the target type
     * @return the converted object, {@code null} is permitted
     * @throws UnsupportedObjectConvertException if the conversion to the target type is unsupported
     * @throws ObjectConvertException            if the conversion failed
     */
    default <T> @Nullable T convert(
        @Nullable Object src,
        @Nonnull TypeRef<? extends T> targetType,
        @Nonnull Option<?, ?> @Nonnull ... options
    ) throws UnsupportedObjectConvertException, ObjectConvertException {
        return Fj.as(convert(src, targetType.type(), options));
    }

    /**
     * Converts the given source object from the specified source type to the target type.
     * <p>
     * The conversion options parameter can be empty, in which case the default options will be used. Otherwise, the
     * conversion operation uses the options merged from the default and conversion options, where conversion options
     * override defaults for the same key.
     *
     * @param src        the given source object
     * @param srcType    the specified source type
     * @param targetType the type ref of the target type
     * @param options    the conversion options
     * @param <T>        the target type
     * @return the converted object, {@code null} is permitted
     * @throws UnsupportedObjectConvertException if the conversion from the specified source type to the target type is
     *                                           unsupported
     * @throws ObjectConvertException            if the conversion failed
     */
    default <T> @Nullable T convert(
        @Nullable Object src,
        @Nonnull Type srcType,
        @Nonnull TypeRef<? extends T> targetType,
        @Nonnull Option<?, ?> @Nonnull ... options
    ) throws UnsupportedObjectConvertException, ObjectConvertException {
        return Fj.as(convert(src, srcType, targetType.type(), options));
    }

    /**
     * Converts the given source object to the target type.
     * <p>
     * The conversion options parameter can be empty, in which case the default options will be used. Otherwise, the
     * conversion operation uses the options merged from the default and conversion options, where conversion options
     * override defaults for the same key.
     *
     * @param src        the given source object
     * @param targetType the target type
     * @param options    the conversion options
     * @return the converted object, {@code null} is permitted
     * @throws UnsupportedObjectConvertException if the conversion to the target type is unsupported
     * @throws ObjectConvertException            if the conversion failed
     */
    default @Nullable Object convert(
        @Nullable Object src,
        @Nonnull Type targetType,
        @Nonnull Option<?, ?> @Nonnull ... options
    ) throws UnsupportedObjectConvertException, ObjectConvertException {
        return convert(src, src == null ? Object.class : src.getClass(), targetType, options);
    }

    /**
     * Converts the given source object from the specified source type to the target type.
     * <p>
     * The conversion options parameter can be empty, in which case the default options will be used. Otherwise, the
     * conversion operation uses the options merged from the default and conversion options, where conversion options
     * override defaults for the same key.
     *
     * @param src        the given source object
     * @param srcType    the specified source type
     * @param targetType the target type
     * @param options    the conversion options
     * @return the converted object, {@code null} is permitted
     * @throws UnsupportedObjectConvertException if the conversion from the specified source type to the target type is
     *                                           unsupported
     * @throws ObjectConvertException            if the conversion failed
     */
    default @Nullable Object convert(
        @Nullable Object src,
        @Nonnull Type srcType,
        @Nonnull Type targetType,
        @Nonnull Option<?, ?> @Nonnull ... options
    ) throws UnsupportedObjectConvertException, ObjectConvertException {
        @Nonnull Option<?, ?> @Nonnull [] defaultOptions = defaultOptions().toArray(new Option[0]);
        @Nonnull Option<?, ?> @Nonnull [] actualOptions = OptionKit.mergeOptions(defaultOptions, options);
        Object result;
        try {
            result = convert(src, srcType, targetType, this, actualOptions);
        } catch (Exception e) {
            throw new ObjectConvertException(e);
        }
        if (result == UNSUPPORTED) {
            throw new UnsupportedObjectConvertException(src, srcType, targetType, this, actualOptions);
        }
        return result;
    }

    /**
     * Converts the given source object to the given target type using the given top-level converter for recursive
     * conversions. Returns {@link #UNSUPPORTED} if this converter does not support the conversion, so that a composite
     * converter can try the next converter.
     *
     * @param src        the given source object
     * @param srcType    the specified type of the given source object
     * @param targetType the specified type of the target object
     * @param converter  the top-level converter used for recursive conversions
     * @param options    the conversion options
     * @return the converted object, {@code null} is permitted, or {@link #UNSUPPORTED} if the conversion is unsupported
     * @throws Exception any exception can be thrown here
     */
    @Nullable Object convert(
        @Nullable Object src,
        @Nonnull Type srcType,
        @Nonnull Type targetType,
        @Nonnull ObjectConverter converter,
        @Nonnull Option<?, ?> @Nonnull ... options
    ) throws Exception;

    /**
     * Returns all child converters of this {@link ObjectConverter}. A leaf converter returns a singleton list
     * containing itself.
     *
     * @return all child converters of this {@link ObjectConverter}
     */
    @Nonnull
    @Immutable
    default List<@Nonnull ObjectConverter> converters() {
        return Collections.singletonList(this);
    }

    /**
     * Returns the default options of this {@link ObjectConverter}.
     *
     * @return the default options of this {@link ObjectConverter}
     */
    @Nonnull
    @Immutable
    default List<@Nonnull Option<?, ?>> defaultOptions() {
        return Collections.emptyList();
    }

    /**
     * Returns a new {@link ObjectConverter} whose first converter is the given converter and whose remaining
     * converters are this {@link ObjectConverter}.
     *
     * @param firstConverter the first converter
     * @return a new {@link ObjectConverter} whose first converter is the given converter and whose remaining
     * converters are this {@link ObjectConverter}
     */
    default @Nonnull ObjectConverter withFirstConverter(@Nonnull ObjectConverter firstConverter) {
        return newConverter(ArrayKit.list(firstConverter, this), defaultOptions());
    }

    /**
     * Returns a new {@link ObjectConverter} whose default options are the given options.
     *
     * @param defaultOptions the default options
     * @return a new {@link ObjectConverter} whose default options are the given options
     */
    default @Nonnull ObjectConverter withDefaultOptions(@Nonnull Option<?, ?> @Nonnull ... defaultOptions) {
        return newConverter(converters(), ArrayKit.list(defaultOptions));
    }
}
