package space.sunqian.fj.object.bean;

import space.sunqian.fj.collect.ArrayKit;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.RetainedParam;
import space.sunqian.annotation.ThreadSafe;
import space.sunqian.fj.Fj;
import space.sunqian.fj.cache.CacheFunction;
import space.sunqian.fj.cache.SimpleCache;
import space.sunqian.fj.object.annotation.AnnotationGroup;
import space.sunqian.fj.object.bean.handlers.AbstractBeanHandler;
import space.sunqian.fj.object.bean.handlers.CommonBeanHandler;
import space.sunqian.fj.object.bean.handlers.RecordMetaHandler;

import java.lang.reflect.Type;
import java.util.List;
import java.util.Map;

/**
 * This interface is used to introspect {@link Type} to {@link BeanType}.
 * <p>
 * It uses a list of {@link Handler}s to execute the introspection operations, where each {@link Handler} possesses its
 * own specific introspection logic. And the default {@link BeanIntrospector} is based on
 * {@link CommonBeanHandler#getInstance()}.
 * <p>
 * There is a skeletal {@link Handler} implementation: {@link AbstractBeanHandler}.
 *
 * @author sunqian
 */
@ThreadSafe
public interface BeanIntrospector {

    /**
     * Returns the default {@link BeanIntrospector}. Here are handlers in the default
     * {@link BeanIntrospector}:
     * <ul>
     *     <li>
     *         {@link RecordMetaHandler#getInstance()}, if the current JVM version supports {@code record} classes
     *         ({@code >= 16});
     *     </li>
     *     <li>{@link CommonBeanHandler#getInstance()};</li>
     * </ul>
     * <p>
     * Note the default {@link BeanIntrospector} is singleton, and will cache the returned {@link BeanType}
     * instances by a {@link SimpleCache} registered in {@link Fj#registerGlobalCache(SimpleCache)}.
     *
     * @return the default {@link BeanIntrospector}
     * @see CommonBeanHandler
     * @see RecordMetaHandler
     */
    static @Nonnull BeanIntrospector defaultIntrospector() {
        return BeanTypeBack.defaultIntrospector();
    }

    /**
     * Creates and returns a new {@link BeanIntrospector} with given cache function and handlers.
     *
     * @param cacheFunction the cache function to cache the generated {@link BeanType} instances
     * @param handlers      the given handlers
     * @return a new {@link BeanIntrospector} with the given cache function and handlers
     */
    static @Nonnull BeanIntrospector newIntrospector(
        @Nonnull CacheFunction<@Nonnull Type, @Nonnull BeanType> cacheFunction,
        @Nonnull Handler @Nonnull @RetainedParam ... handlers
    ) {
        return newIntrospector(cacheFunction, ArrayKit.list(handlers));
    }

    /**
     * Creates and returns a new {@link BeanIntrospector} with given cache function and handlers.
     *
     * @param cacheFunction the cache function to cache the generated {@link BeanType} instances
     * @param handlers      the given handlers
     * @return a new {@link BeanIntrospector} with the given cache function and handlers
     */
    static @Nonnull BeanIntrospector newIntrospector(
        @Nonnull CacheFunction<@Nonnull Type, @Nonnull BeanType> cacheFunction,
        @Nonnull @RetainedParam List<@Nonnull Handler> handlers
    ) {
        return BeanTypeBack.newIntrospector(cacheFunction, handlers);
    }

    /**
     * Introspects the given type and returns the introspected {@link BeanType}.
     *
     * @param type the given type
     * @return the introspected {@link BeanType}
     * @throws BeanException if any problem occurs
     * @implNote The default implementation of this method invokes the
     * {@link Handler#introspect(BeanIntrospector.Context)} in the order of {@link #handlers()} until one of the
     * handlers returns {@code false}. The codes are similar to:
     * <pre>{@code
     * for (Handler handler : handlers()) {
     *     if (!handler.introspect(context)) {
     *         break;
     *     }
     * }
     * }</pre>
     */
    default @Nonnull BeanType introspect(@Nonnull Type type) throws BeanException {
        try {
            BeanTypeBack.MetaBuilder builder = new BeanTypeBack.MetaBuilder(type);
            for (Handler handler : handlers()) {
                if (!handler.introspect(builder)) {
                    break;
                }
            }
            return builder.build(this);
        } catch (Exception e) {
            throw new BeanException(type, e);
        }
    }

    /**
     * Returns all handlers of this {@link BeanIntrospector}.
     *
     * @return all handlers of this {@link BeanIntrospector}
     */
    @Nonnull
    List<@Nonnull Handler> handlers();

    /**
     * Returns this {@link BeanIntrospector} as a {@link Handler}.
     *
     * @return this {@link BeanIntrospector} as a {@link Handler}
     */
    @Nonnull
    Handler asHandler();

    /**
     * Handler for {@link BeanIntrospector}, provides the actual introspecting logic.
     *
     * @author sunqian
     */
    @ThreadSafe
    interface Handler {

        /**
         * Introspects the given type and returns the introspected {@link BeanType} using its specified introspecting
         * logic.
         * <p>
         * The given {@link Context} instance provides the introspected type via {@link Context#objectType()}. The
         * introspected properties and annotation sets should be stored in {@link Context#propertyBaseMap()} and
         * {@link Context#annotations()}. Subsequent handlers can read the property base info and annotation sets placed
         * by the previous handler and then replace or reprocess it.
         * <p>
         * Returns {@code false} to prevent subsequent handlers from introspecting further, or {@code true} to continue
         * introspecting.
         *
         * @param context the context for introspection
         * @return whether to continue introspecting further
         * @throws Exception for any error during introspection
         */
        boolean introspect(@Nonnull Context context) throws Exception;
    }

    /**
     * Context for introspecting the specified type.
     *
     * @author sunqian
     */
    interface Context {

        /**
         * Returns the type of the object to be introspected.
         *
         * @return the type of the object to be introspected
         */
        @Nonnull
        Type objectType();

        /**
         * Returns a mutable map for storing and reading property base info.
         * <p>
         * Throughout the whole introspection process, the map stores and shares property base info for all handlers.
         * Each handler can add, remove, or reprocess that info.
         *
         * @return a mutable map for storing and reading property base info
         */
        @Nonnull
        Map<@Nonnull String, @Nonnull PropertyTypeBase> propertyBaseMap();

        /**
         * Returns a mutable list for storing and reading annotation sets.
         * <p>
         * Throughout the whole introspection process, the list stores and shares annotation sets for all handlers. Each
         * handler can add, remove, or reprocess that annotation sets.
         *
         * @return a mutable list for storing and reading annotation sets
         */
        @Nonnull
        List<@Nonnull AnnotationGroup> annotations();
    }
}
