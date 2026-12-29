package space.sunqian.fj.object.bean;

import space.sunqian.annotation.Immutable;
import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.ThreadSafe;
import space.sunqian.fj.base.lang.Option;
import space.sunqian.fj.collect.ArrayKit;
import space.sunqian.fj.object.convert.ConvertOption;
import space.sunqian.fj.object.convert.ObjectConverter;

import java.lang.reflect.Type;
import java.util.Collections;
import java.util.List;

/**
 * This interface is used to copy properties from one object to another. The source and destination can be a
 * {@link java.util.Map} or a non-map object that can be introspected to a {@link BeanType}. The destination can also be
 * a {@link BeanBuilder} created by {@link BeanType#newBuilder()}; use the {@link BeanBuilder} overloads, which read the
 * target type from {@link BeanBuilder#beanType()}, and call {@link BeanBuilder#build()} afterwards. Copying to a
 * {@link BeanBuilder} only sets properties and does not call {@code build()}. Passing a {@link BeanBuilder} to an
 * overload with an {@code Object} destination treats it as an ordinary object.
 * <p>
 * The copy operation uses the given key converter for map keys and property names, and the given value converter for
 * property values and map values. Both converters receive the copy options; copy-specific options are defined by
 * {@link BeanOption}, and converter options are defined by {@link ConvertOption}. Each converter merges its own
 * {@link ObjectConverter#defaultOptions()} with the received options. The current source and destination metadata is
 * also passed to the converters through {@link ConvertOption} options.
 * <p>
 * A {@link BeanCopier} can have default options. The parameter options of a copy method are merged with the copier's
 * default options, and parameter options override default options with the same key. Options are passed to converters
 * without filtering, except that the metadata options are replaced for the current conversion.
 * <p>
 * The default options and the converters supplied to a copier must be safe for concurrent use.
 *
 * @author sunqian
 */
@ThreadSafe
public interface BeanCopier {

    /**
     * Returns the default {@link BeanCopier}.
     *
     * @return the default {@link BeanCopier}
     */
    static @Nonnull BeanCopier defaultCopier() {
        return BeanCopierBack.defaultCopier();
    }

    /**
     * Returns the default options of this {@link BeanCopier}.
     *
     * @return the default options of this {@link BeanCopier}
     */
    @Nonnull
    @Immutable
    default List<@Nonnull Option<?, ?>> defaultOptions() {
        return Collections.emptyList();
    }

    /**
     * Returns a new {@link BeanCopier} whose default options are the given options.
     *
     * @param defaultOptions the default options
     * @return a new {@link BeanCopier} whose default options are the given options
     */
    default @Nonnull BeanCopier withDefaultOptions(@Nonnull Option<?, ?> @Nonnull ... defaultOptions) {
        return BeanCopierBack.withDefaultOptions(this, ArrayKit.list(defaultOptions));
    }

    /**
     * Copies properties from the given source object to the given destination object using the default
     * {@link ObjectConverter} as both the key converter and the value converter.
     *
     * @param src     the given source object
     * @param dst     the given destination object
     * @param options the copy options
     * @throws BeanCopyException if an error occurs during copying properties
     */
    default void copyProperties(
        @Nonnull Object src, @Nonnull Object dst, @Nonnull Option<?, ?> @Nonnull ... options
    ) throws BeanCopyException {
        copyProperties(
            src, src.getClass(), dst, dst.getClass(),
            ObjectConverter.defaultConverter(), ObjectConverter.defaultConverter(), options
        );
    }

    /**
     * Copies properties from the given source object to the given destination object using the default
     * {@link ObjectConverter} for types, if a type is not a {@link Class}.
     *
     * @param src     the given source object
     * @param srcType the type of the given source object
     * @param dst     the given destination object
     * @param dstType the type of the given destination object
     * @param options the copy options
     * @throws BeanCopyException if an error occurs during copying properties
     */
    default void copyProperties(
        @Nonnull Object src,
        @Nonnull Type srcType,
        @Nonnull Object dst,
        @Nonnull Type dstType,
        @Nonnull Option<?, ?> @Nonnull ... options
    ) throws BeanCopyException {
        copyProperties(
            src, srcType, dst, dstType,
            ObjectConverter.defaultConverter(), ObjectConverter.defaultConverter(), options
        );
    }

    /**
     * Copies properties from the given source object to the given destination object using separate key and value
     * converters.
     *
     * @param src            the given source object
     * @param dst            the given destination object
     * @param keyConverter   the converter for map keys and property names
     * @param valueConverter the converter for property values and map values
     * @param options        the copy options
     * @throws BeanCopyException if an error occurs during copying properties
     */
    default void copyProperties(
        @Nonnull Object src,
        @Nonnull Object dst,
        @Nonnull ObjectConverter keyConverter,
        @Nonnull ObjectConverter valueConverter,
        @Nonnull Option<?, ?> @Nonnull ... options
    ) throws BeanCopyException {
        copyProperties(
            src, src.getClass(), dst, dst.getClass(),
            keyConverter, valueConverter, options
        );
    }

    /**
     * Copies properties from the given source object to the given destination object using separate key and value
     * converters.
     *
     * @param src            the given source object
     * @param srcType        the type of the given source object
     * @param dst            the given destination object
     * @param dstType        the type of the given destination object
     * @param keyConverter   the converter for map keys and property names
     * @param valueConverter the converter for property values and map values
     * @param options        the copy options
     * @throws BeanCopyException if an error occurs during copying properties
     */
    void copyProperties(
        @Nonnull Object src,
        @Nonnull Type srcType,
        @Nonnull Object dst,
        @Nonnull Type dstType,
        @Nonnull ObjectConverter keyConverter,
        @Nonnull ObjectConverter valueConverter,
        @Nonnull Option<?, ?> @Nonnull ... options
    ) throws BeanCopyException;

    /**
     * Copies properties from the given source object to the given {@link BeanBuilder} using the default
     * {@link ObjectConverter} as both the key converter and the value converter.
     *
     * @param src     the given source object
     * @param dst     the given destination builder
     * @param options the copy options
     * @throws BeanCopyException if an error occurs during copying properties
     */
    default void copyProperties(
        @Nonnull Object src,
        @Nonnull BeanBuilder dst,
        @Nonnull Option<?, ?> @Nonnull ... options
    ) throws BeanCopyException {
        copyProperties(src, src.getClass(), dst, options);
    }

    /**
     * Copies properties from the given source object to the given {@link BeanBuilder} using the default
     * {@link ObjectConverter} for types, if a type is not a {@link Class}.
     *
     * @param src     the given source object
     * @param srcType the type of the given source object
     * @param dst     the given destination builder
     * @param options the copy options
     * @throws BeanCopyException if an error occurs during copying properties
     */
    default void copyProperties(
        @Nonnull Object src,
        @Nonnull Type srcType,
        @Nonnull BeanBuilder dst,
        @Nonnull Option<?, ?> @Nonnull ... options
    ) throws BeanCopyException {
        copyProperties(
            src, srcType, dst,
            ObjectConverter.defaultConverter(), ObjectConverter.defaultConverter(), options
        );
    }

    /**
     * Copies properties from the given source object to the given {@link BeanBuilder} using separate key and value
     * converters.
     *
     * @param src            the given source object
     * @param dst            the given destination builder
     * @param keyConverter   the converter for map keys and property names
     * @param valueConverter the converter for property values and map values
     * @param options        the copy options
     * @throws BeanCopyException if an error occurs during copying properties
     */
    default void copyProperties(
        @Nonnull Object src,
        @Nonnull BeanBuilder dst,
        @Nonnull ObjectConverter keyConverter,
        @Nonnull ObjectConverter valueConverter,
        @Nonnull Option<?, ?> @Nonnull ... options
    ) throws BeanCopyException {
        copyProperties(src, src.getClass(), dst, keyConverter, valueConverter, options);
    }

    /**
     * Copies properties from the given source object to the given {@link BeanBuilder} using separate key and value
     * converters.
     *
     * @param src            the given source object
     * @param srcType        the type of the given source object
     * @param dst            the given destination builder
     * @param keyConverter   the converter for map keys and property names
     * @param valueConverter the converter for property values and map values
     * @param options        the copy options
     * @throws BeanCopyException if an error occurs during copying properties
     */
    void copyProperties(
        @Nonnull Object src,
        @Nonnull Type srcType,
        @Nonnull BeanBuilder dst,
        @Nonnull ObjectConverter keyConverter,
        @Nonnull ObjectConverter valueConverter,
        @Nonnull Option<?, ?> @Nonnull ... options
    ) throws BeanCopyException;
}
