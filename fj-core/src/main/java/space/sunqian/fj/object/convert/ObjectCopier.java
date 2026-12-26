package space.sunqian.fj.object.convert;

import space.sunqian.annotation.Immutable;
import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.annotation.RetainedParam;
import space.sunqian.annotation.ThreadSafe;
import space.sunqian.fj.base.lang.Option;
import space.sunqian.fj.collect.ArrayKit;
import space.sunqian.fj.base.date.DatePattern;
import space.sunqian.fj.base.number.NumberPattern;
import space.sunqian.fj.object.bean.BeanType;
import space.sunqian.fj.object.bean.MapType;
import space.sunqian.fj.object.bean.PropertyType;
import space.sunqian.fj.object.builder.BuilderFactoryResolver;
import space.sunqian.fj.object.convert.handlers.CommonCopierHandler;

import java.lang.reflect.Type;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * This interface is used to copy properties from one object to another. The properties can come from a {@link Map} or a
 * non-map object that can be introspected to {@link BeanType} or {@link MapType}.
 * <p>
 * A {@link ObjectCopier} contains a list of {@link Handler}s to sequentially attempt copy. The copy logic iterates over
 * each handler in the {@link #handlers()} and, based on its return value, decides whether to complete the copy.
 * <p>
 * A {@link ObjectCopier} can have a list of default options. The parameter options of a conversion method (such as
 * {@link #copyProperties(Object, Type, Object, Type, ObjectConverter, Option...)}) will be merged with the default
 * options when the method is called, and any parameter option with the same key as a default option will override it.
 * The supported built-in options are defined in {@link ConvertOption}.
 * <p>
 * The handlers and default options supplied to a copier must be safe for concurrent use.
 *
 * @author sunqian
 * @implNote The default implementations of {@link ObjectCopier} support adding annotations defined in
 * {@link space.sunqian.fj.object.annotation} on the source and destination properties (annotations on the destination
 * override those on the source):
 * <ul>
 *     <li>{@link DatePattern}</li>
 *     <li>{@link NumberPattern}</li>
 * </ul>
 */
@ThreadSafe
public interface ObjectCopier {

    /**
     * Returns the default {@link ObjectCopier}. Here are handlers in the default copier:
     * <ul>
     *     <li>{@link CommonCopierHandler#getInstance()};</li>
     * </ul>
     *
     * @return the default {@link ObjectCopier}
     * @see CommonCopierHandler
     */
    static @Nonnull ObjectCopier defaultCopier() {
        return ObjectCopierBack.DEFAULT;
    }

    /**
     * Creates and returns a default implementation of {@link ObjectCopier} with the given handlers, the default
     * implementation and the default handler ({@link CommonCopierHandler}) follow the options from
     * {@link ConvertOption}.
     *
     * @param handlers the given handlers
     * @return a default implementation of {@link ObjectCopier} with the given handlers
     */
    static @Nonnull ObjectCopier newCopier(@Nonnull @RetainedParam Handler @Nonnull ... handlers) {
        return newCopier(ArrayKit.list(handlers));
    }

    /**
     * Creates and returns a default implementation of {@link ObjectCopier} with the given handlers, the default
     * implementation and the default handler ({@link CommonCopierHandler}) follow the options from
     * {@link ConvertOption}.
     *
     * @param handlers given handlers
     * @return a default implementation of {@link ObjectCopier} with the given handlers
     */
    static @Nonnull ObjectCopier newCopier(@Nonnull @RetainedParam List<@Nonnull Handler> handlers) {
        return newCopier(handlers, Collections.emptyList());
    }

    /**
     * Creates and returns a default implementation of {@link ObjectCopier} with the given handlers and default options,
     * the default implementation and the default handler ({@link CommonCopierHandler}) follow the options from
     * {@link ConvertOption}.
     *
     * @param handlers       given handlers
     * @param defaultOptions given default options
     * @return a default implementation of {@link ObjectCopier} with the given handlers and default options
     */
    static @Nonnull ObjectCopier newCopier(
        @Nonnull @RetainedParam List<@Nonnull Handler> handlers,
        @Nonnull @RetainedParam List<@Nonnull Option<?, ?>> defaultOptions
    ) {
        return new ObjectCopierBack(handlers, defaultOptions);
    }

    /**
     * Copy properties from the given source object to the given destination object. The object can be a {@link Map} or
     * a non-map object which can be introspected to {@link BeanType}.
     * <p>
     * The copy options parameter can be empty, in which case the default options will be used. Otherwise, the copy
     * operation uses the options merged from the default and copy options, where copy options override defaults for the
     * same key.
     *
     * @param src     the given source object
     * @param dst     the given destination object
     * @param options the copy options
     * @throws ObjectCopyException if an error occurs during copying properties
     */
    default void copyProperties(
        @Nonnull Object src, @Nonnull Object dst, @Nonnull Option<?, ?> @Nonnull ... options
    ) throws ObjectCopyException {
        copyProperties(src, src.getClass(), dst, dst.getClass(), options);
    }

    /**
     * Copy properties from the given source object to the given destination object. The object can be a {@link Map} or
     * a non-map object which can be introspected to {@link BeanType}.
     * <p>
     * The copy options parameter can be empty, in which case the default options will be used. Otherwise, the copy
     * operation uses the options merged from the default and copy options, where copy options override defaults for the
     * same key.
     *
     * @param src       the given source object
     * @param dst       the given destination object
     * @param converter the converter for converting values of the properties if needed
     * @param options   the copy options
     * @throws ObjectCopyException if an error occurs during copying properties
     */
    default void copyProperties(
        @Nonnull Object src,
        @Nonnull Object dst,
        @Nonnull ObjectConverter converter,
        @Nonnull Option<?, ?> @Nonnull ... options
    ) throws ObjectCopyException {
        copyProperties(src, src.getClass(), dst, dst.getClass(), converter, options);
    }

    /**
     * Copy properties from the given source object to the given destination object. The object can be a {@link Map} or
     * a non-map object which can be introspected to {@link BeanType}.
     * <p>
     * The copy options parameter can be empty, in which case the default options will be used. Otherwise, the copy
     * operation uses the options merged from the default and copy options, where copy options override defaults for the
     * same key.
     *
     * @param src     the given source object
     * @param srcType specifies the type of the given source object
     * @param dst     the given destination object
     * @param dstType specifies the type of the given destination object
     * @param options the copy options
     * @throws ObjectCopyException if an error occurs during copying properties
     */
    default void copyProperties(
        @Nonnull Object src,
        @Nonnull Type srcType,
        @Nonnull Object dst,
        @Nonnull Type dstType,
        @Nonnull Option<?, ?> @Nonnull ... options
    ) throws ObjectCopyException {
        copyProperties(
            src,
            srcType,
            dst,
            dstType,
            ObjectConverter.defaultConverter(),
            options
        );
    }

    /**
     * Copy properties from the given source object to the given destination object. The object can be a {@link Map} or
     * a non-map object which can be introspected to {@link BeanType}.
     * <p>
     * The copy options parameter can be empty, in which case the default options will be used. Otherwise, the copy
     * operation uses the options merged from the default and copy options, where copy options override defaults for the
     * same key.
     *
     * @param src       the given source object
     * @param srcType   specifies the type of the given source object
     * @param dst       the given destination object
     * @param dstType   specifies the type of the given destination object
     * @param converter the converter for converting values of the properties if needed
     * @param options   the copy options
     * @throws ObjectCopyException if an error occurs during copying properties
     */
    void copyProperties(
        @Nonnull Object src,
        @Nonnull Type srcType,
        @Nonnull Object dst,
        @Nonnull Type dstType,
        @Nonnull ObjectConverter converter,
        @Nonnull Option<?, ?> @Nonnull ... options
    ) throws ObjectCopyException;

    /**
     * Returns all handlers of this {@link ObjectCopier}.
     *
     * @return all handlers of this {@link ObjectCopier}
     */
    @Nonnull
    @Immutable
    List<@Nonnull Handler> handlers();

    /**
     * Returns the default options of this {@link ObjectCopier}.
     *
     * @return the default options of this {@link ObjectCopier}
     */
    @Nonnull
    @Immutable
    List<@Nonnull Option<?, ?>> defaultOptions();

    /**
     * Returns a new {@link ObjectCopier} of which first handler is the given handler and the next handler is this
     * {@link ObjectCopier} as a {@link Handler}. This method is equivalent:
     * <pre>{@code
     * newCopier(firstHandler, this.asHandler())
     * }</pre>
     *
     * @param firstHandler the first handler
     * @return a new {@link ObjectCopier} of which first handler is the given handler and the next handler is this
     * {@link ObjectCopier} as a {@link Handler}
     */
    default @Nonnull ObjectCopier withFirstHandler(@Nonnull Handler firstHandler) {
        return newCopier(firstHandler, this.asHandler());
    }

    /**
     * Returns a new {@link ObjectCopier} of which default options are the given options.
     *
     * @param defaultOptions the default options
     * @return a new {@link ObjectCopier} of which default options are the given options
     */
    default @Nonnull ObjectCopier withDefaultOptions(@Nonnull Option<?, ?> @Nonnull ... defaultOptions) {
        return newCopier(handlers(), ArrayKit.list(defaultOptions));
    }

    /**
     * Returns this {@link ObjectCopier} as a {@link Handler}.
     *
     * @return this {@link ObjectCopier} as a {@link Handler}
     */
    @Nonnull
    Handler asHandler();

    /**
     * Handler for {@link ObjectCopier}, provides the specific copy logic for copying each object property to the
     * destination object. It has 4 methods:
     * <ul>
     *     <li>
     *         {@link #copyProperty(Object, Object, Map, MapType, Map, MapType, ObjectConverter, Option[])}:
     *         from source map entry to destination map entry;
     *     </li>
     *     <li>
     *         {@link #copyProperty(Object, Object, Map, MapType, Object, BeanType, ObjectConverter, Option[])}:
     *         from source map entry to destination object property;
     *     </li>
     *     <li>
     *         {@link #copyProperty(String, PropertyType, Object, BeanType, Map, MapType, ObjectConverter, Option[])}:
     *         from source object property to destination map entry;
     *     </li>
     *     <li>
     *         {@link #copyProperty(String, PropertyType, Object, BeanType, Object, BeanType,
     *         ObjectConverter, Option[])}:
     *         from source object property to destination object property;
     *     </li>
     * </ul>
     * All those methods have default implementations, which directly copy properties from the source object to the
     * target object, following the rules of the specified options defined in {@link ConvertOption}.
     * <p>
     * The thread safety of the methods in this interface is determined by its dependent {@link ObjectConverter},
     * {@link BuilderFactoryResolver}, and other objects. By default, they are all thread-safe.
     *
     * @author sunqian
     * @implNote The default implementations of {@link Handler} support annotations defined in
     * {@link space.sunqian.fj.object.annotation}.
     */
    interface Handler {

        /**
         * This method will be invoked when copy an entry from the source map to a destination map. Returns
         * {@code false} to prevent subsequent handlers to continue to copy, otherwise returns {@code true} to continue
         * to copy.
         *
         * @param srcKey    the key of the entry to be copied
         * @param srcValue  the value of the entry to be copied
         * @param src       the source map
         * @param srcMeta   the meta info of the source map
         * @param dst       the destination map
         * @param dstMeta   the meta info of the destination map
         * @param converter the converter used in the mapping process
         * @param options   the options used in the mapping process
         * @return whether to continue to copy
         * @throws Exception any exception can be thrown here
         */
        boolean copyProperty(
            @Nonnull Object srcKey,
            @Nullable Object srcValue,
            @Nonnull Map<Object, Object> src,
            @Nonnull MapType srcMeta,
            @Nonnull Map<Object, Object> dst,
            @Nonnull MapType dstMeta,
            @Nonnull ObjectConverter converter,
            @Nonnull Option<?, ?> @Nonnull ... options
        ) throws Exception;

        /**
         * This method will be invoked when copy an entry from the source map to a destination object. Returns
         * {@code false} to prevent subsequent handlers to continue to copy, otherwise returns {@code true} to continue
         * to copy.
         *
         * @param srcKey    the key of the entry to be copied
         * @param srcValue  the value of the entry to be copied
         * @param src       the source map
         * @param srcMeta   the meta info of the source map
         * @param dst       the destination object
         * @param dstMeta   the meta info of the destination object
         * @param converter the converter used in the mapping process
         * @param options   the options used in the mapping process
         * @return whether to continue to copy
         * @throws Exception any exception can be thrown here
         */
        boolean copyProperty(
            @Nonnull Object srcKey,
            @Nullable Object srcValue,
            @Nonnull Map<Object, Object> src,
            @Nonnull MapType srcMeta,
            @Nonnull Object dst,
            @Nonnull BeanType dstMeta,
            @Nonnull ObjectConverter converter,
            @Nonnull Option<?, ?> @Nonnull ... options
        ) throws Exception;

        /**
         * This method will be invoked when copy a property from the source object to a destination map. Returns
         * {@code false} to prevent subsequent handlers to continue to copy, otherwise returns {@code true} to continue
         * to copy.
         *
         * @param srcPropertyName the name of the property to be copied
         * @param srcProperty     the property to be copied
         * @param src             the source object
         * @param srcMeta         the meta info of the source object
         * @param dst             the destination map
         * @param dstMeta         the meta info of the destination map
         * @param converter       the converter used in the mapping process
         * @param options         the options used in the mapping process
         * @return whether to continue to copy
         * @throws Exception any exception can be thrown here
         */
        boolean copyProperty(
            @Nonnull String srcPropertyName,
            @Nonnull PropertyType srcProperty,
            @Nonnull Object src,
            @Nonnull BeanType srcMeta,
            @Nonnull Map<Object, Object> dst,
            @Nonnull MapType dstMeta,
            @Nonnull ObjectConverter converter,
            @Nonnull Option<?, ?> @Nonnull ... options
        ) throws Exception;

        /**
         * This method will be invoked when copy a property from the source object to a destination object. Returns
         * {@code false} to prevent subsequent handlers to continue to copy, otherwise returns {@code true} to continue
         * to copy.
         *
         * @param srcPropertyName the name of the property to be copied
         * @param srcProperty     the property to be copied
         * @param src             the source object
         * @param srcMeta         the meta info of the source object
         * @param dst             the destination object
         * @param dstMeta         the meta info of the destination object
         * @param converter       the converter used in the mapping process
         * @param options         the options used in the mapping process
         * @return whether to continue to copy
         * @throws Exception any exception can be thrown here
         */
        boolean copyProperty(
            @Nonnull String srcPropertyName,
            @Nonnull PropertyType srcProperty,
            @Nonnull Object src,
            @Nonnull BeanType srcMeta,
            @Nonnull Object dst,
            @Nonnull BeanType dstMeta,
            @Nonnull ObjectConverter converter,
            @Nonnull Option<?, ?> @Nonnull ... options
        ) throws Exception;
    }
}
