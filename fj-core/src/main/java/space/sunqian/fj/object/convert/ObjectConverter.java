package space.sunqian.fj.object.convert;

import space.sunqian.annotation.Immutable;
import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.annotation.RetainedParam;
import space.sunqian.annotation.ThreadSafe;
import space.sunqian.fj.Fj;
import space.sunqian.fj.base.lang.Option;
import space.sunqian.fj.collect.ArrayKit;
import space.sunqian.fj.object.builder.BuilderFactoryResolver;
import space.sunqian.fj.object.convert.handlers.AssignableConvertHandler;
import space.sunqian.fj.object.convert.handlers.CommonConvertHandler;
import space.sunqian.fj.reflect.TypeRef;

import java.lang.reflect.Type;
import java.util.Collections;
import java.util.List;

/**
 * This interface is used to convert an object from the specified type to the target type.
 * <p>
 * A {@link ObjectConverter} contains a list of {@link Handler}s to sequentially attempt conversion. The conversion
 * logic iterates over each handler in the {@link #handlers()} and, based on its return value, decides whether to
 * complete the conversion. A {@link Handler} can return {@link Status#HANDLER_CONTINUE}, {@link Status#HANDLER_BREAK}
 * or a normal value as the final result. The conversion logic is as follows:
 * <pre>{@code
 * for (Handler handler : handlers()) {
 *     Object ret;
 *     try {
 *         ret = handler.convert(src, srcType, target, this, options);
 *     } catch (Exception e) {
 *         throw new ObjectConvertException(e);
 *     }
 *     if (ret == Status.HANDLER_CONTINUE) {
 *         continue;
 *     }
 *     if (ret == Status.HANDLER_BREAK) {
 *         throw new UnsupportedObjectConvertException(src, srcType, target, this, options);
 *     }
 *     return ret;
 * }
 * throw new UnsupportedObjectConvertException(src, srcType, target, this, options);
 * }</pre>
 * <p>
 * A {@link ObjectConverter} can have a list of default options. The parameter options of a conversion method (such as
 * {@link #convert(Object, Type, Type, Option...)}) will be merged with the default options when the method is called,
 * and any parameter option with the same key as a default option will override it. The supported built-in options are
 * defined in {@link ConvertOption}.
 * <p>
 * The thread safety of the methods in this interface is determined by its dependent option objects, such as
 * {@link BuilderFactoryResolver}, {@link ObjectCopier}, and other objects. By default, they are all thread-safe.
 * <p>
 * The handlers and default options supplied to a converter must be safe for concurrent use.
 *
 * @author sunqian
 * @implNote The default implementations of {@link ObjectConverter} support annotations defined in
 * {@link space.sunqian.fj.object.annotation}.
 */
@ThreadSafe
public interface ObjectConverter {

    /**
     * Returns the default {@link ObjectConverter}. Here are handlers in the default converter:
     * <ul>
     *     <li>{@link AssignableConvertHandler#getInstance()};</li>
     *     <li>{@link CommonConvertHandler#getInstance()};</li>
     * </ul>
     *
     * @return the default converter
     * @see AssignableConvertHandler
     * @see CommonConvertHandler
     */
    static @Nonnull ObjectConverter defaultConverter() {
        return ObjectConverterBack.DEFAULT;
    }

    /**
     * Creates and returns a new {@link ObjectConverter} with the given handlers.
     *
     * @param handlers the given handlers
     * @return a new {@link ObjectConverter} with the given handlers
     */
    static @Nonnull ObjectConverter newConverter(@Nonnull @RetainedParam Handler @Nonnull ... handlers) {
        return newConverter(ArrayKit.list(handlers));
    }

    /**
     * Creates and returns a new {@link ObjectConverter} with given handlers.
     *
     * @param handlers given handlers
     * @return a new {@link ObjectConverter} with given handlers
     */
    static @Nonnull ObjectConverter newConverter(@Nonnull @RetainedParam List<@Nonnull Handler> handlers) {
        return newConverter(handlers, Collections.emptyList());
    }

    /**
     * Creates and returns a new {@link ObjectConverter} with given handlers and default options.
     *
     * @param handlers       given handlers
     * @param defaultOptions given default options
     * @return a new {@link ObjectConverter} with given handlers and default options
     */
    static @Nonnull ObjectConverter newConverter(
        @Nonnull @RetainedParam List<@Nonnull Handler> handlers,
        @Nonnull @RetainedParam List<@Nonnull Option<?, ?>> defaultOptions
    ) {
        return new ObjectConverterBack(handlers, defaultOptions);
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
    @Nullable Object convert(
        @Nullable Object src,
        @Nonnull Type srcType,
        @Nonnull Type targetType,
        @Nonnull Option<?, ?> @Nonnull ... options
    ) throws UnsupportedObjectConvertException, ObjectConvertException;

    /**
     * Returns all handlers of this {@link ObjectConverter}.
     *
     * @return all handlers of this {@link ObjectConverter}
     */
    @Nonnull
    @Immutable
    List<@Nonnull Handler> handlers();

    /**
     * Returns the default options of this {@link ObjectConverter}.
     *
     * @return the default options of this {@link ObjectConverter}
     */
    @Nonnull
    @Immutable
    List<@Nonnull Option<?, ?>> defaultOptions();

    /**
     * Returns a new {@link ObjectConverter} of which first handler is the given handler and the next handler is this
     * {@link ObjectConverter} as a {@link Handler}. This method is equivalent:
     * <pre>{@code
     * newConverter(firstHandler, this.asHandler())
     * }</pre>
     *
     * @param firstHandler the first handler
     * @return a new {@link ObjectConverter} of which first handler is the given handler and the next handler is this
     * {@link ObjectConverter} as a {@link Handler}
     */
    default @Nonnull ObjectConverter withFirstHandler(@Nonnull Handler firstHandler) {
        return newConverter(firstHandler, this.asHandler());
    }

    /**
     * Returns a new {@link ObjectConverter} of which default options are the given options.
     *
     * @param defaultOptions the default options
     * @return a new {@link ObjectConverter} of which default options are the given options
     */
    default @Nonnull ObjectConverter withDefaultOptions(@Nonnull Option<?, ?> @Nonnull ... defaultOptions) {
        return newConverter(handlers(), ArrayKit.list(defaultOptions));
    }

    /**
     * Returns this {@link ObjectConverter} as a {@link Handler}.
     *
     * @return this {@link ObjectConverter} as a {@link Handler}
     */
    @Nonnull
    Handler asHandler();

    /**
     * Handler for {@link ObjectConverter}, provides the specific conversion logic.
     * <p>
     * The thread safety of the methods in this interface is determined by its dependent {@link ObjectCopier},
     * {@link BuilderFactoryResolver}, and other objects. By default, they are all thread-safe.
     *
     * @author sunqian
     */
    interface Handler {

        /**
         * Converts the given source object to the given target type.
         *
         * @param src        the given source object
         * @param srcType    the specified type of the given source object
         * @param targetType the specified type of the target object
         * @param converter  the converter where this handler in
         * @param options    the other conversion options
         * @return the converted object, {@code null} is permitted, or {@link Status#HANDLER_CONTINUE} /
         * {@link Status#HANDLER_BREAK} if conversion failed
         * @throws Exception any exception can be thrown here
         */
        @Nullable Object convert(
            @Nullable Object src,
            @Nonnull Type srcType,
            @Nonnull Type targetType,
            @Nonnull ObjectConverter converter,
            @Nonnull Option<?, ?> @Nonnull ... options
        ) throws Exception;
    }

    /**
     * Represents the status of conversion.
     *
     * @author sunqian
     */
    enum Status {

        /**
         * This status is returned by a {@link Handler} in a conversion process, to indicate that the current handler
         * cannot convert but can continue to convert by the next handler.
         */
        HANDLER_CONTINUE,

        /**
         * This status is returned by a {@link Handler} in a conversion process, to indicate that the current handler
         * cannot convert and the conversion process needs to end in failure.
         */
        HANDLER_BREAK
    }
}
