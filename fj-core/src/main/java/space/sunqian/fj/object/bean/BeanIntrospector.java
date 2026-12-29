package space.sunqian.fj.object.bean;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.annotation.ThreadSafe;
import space.sunqian.fj.Fj;
import space.sunqian.fj.cache.CacheFunction;
import space.sunqian.fj.cache.SimpleCache;
import space.sunqian.fj.collect.ArrayKit;
import space.sunqian.fj.object.bean.introspectors.CommonBeanIntrospector;

import java.lang.reflect.Type;

/**
 * This interface is used to introspect a {@link Type} into a {@link BeanType}.
 * <p>
 * Each introspector is responsible for the types it supports. The {@link #introspect(Type)} method returns {@code null}
 * if this introspector does not support the given type, and returns the introspected {@link BeanType} if it supports
 * the type. An introspector that supports a type must build the complete {@link BeanType}, including its properties,
 * annotations and optional {@link BeanBuilder} creation strategy.
 * <p>
 * The default {@link BeanIntrospector} is a cached composite introspector. Its internal chain contains a protobuf
 * introspector if protobuf is available, a record introspector if the current JVM supports record classes, and
 * {@link CommonBeanIntrospector#getInstance()} as the last fallback. A composite introspector tries its child
 * introspectors in order and returns the first non-{@code null} result.
 * <p>
 * The child introspectors and cache function supplied to an introspector must be safe for concurrent use.
 *
 * @author sunqian
 * @see BeanType
 * @see BeanTypeBuilder
 */
@ThreadSafe
public interface BeanIntrospector {

    /**
     * Returns the default {@link BeanIntrospector}.
     * <p>
     * Note the default {@link BeanIntrospector} is a singleton, and will cache the returned {@link BeanType} instances
     * by a {@link SimpleCache} registered in {@link Fj#registerGlobalCache(SimpleCache)}.
     *
     * @return the default {@link BeanIntrospector}
     */
    static @Nonnull BeanIntrospector defaultIntrospector() {
        return BeanTypeBack.defaultIntrospector();
    }

    /**
     * Creates and returns a new composite {@link BeanIntrospector} with the given child introspectors.
     *
     * @param introspectors the given child introspectors
     * @return a new composite {@link BeanIntrospector} with the given child introspectors
     */
    static @Nonnull BeanIntrospector composite(@Nonnull BeanIntrospector @Nonnull ... introspectors) {
        return BeanTypeBack.composite(ArrayKit.list(introspectors));
    }

    /**
     * Creates and returns a new {@link BeanIntrospector} that caches the results returned by the given introspector
     * using the given cache function.
     *
     * @param cacheFunction the cache function
     * @param introspector  the introspector whose results are cached
     * @return a new {@link BeanIntrospector} that caches the results returned by the given introspector
     */
    static @Nonnull BeanIntrospector caching(
        @Nonnull CacheFunction<@Nonnull Type, @Nullable BeanType> cacheFunction,
        @Nonnull BeanIntrospector introspector
    ) {
        return BeanTypeBack.caching(cacheFunction, introspector);
    }

    /**
     * Creates and returns a new cached composite {@link BeanIntrospector} with the given cache function and child
     * introspectors.
     *
     * @param cacheFunction the cache function
     * @param introspectors the given child introspectors
     * @return a new cached composite {@link BeanIntrospector} with the given cache function and child introspectors
     */
    static @Nonnull BeanIntrospector newIntrospector(
        @Nonnull CacheFunction<@Nonnull Type, @Nullable BeanType> cacheFunction,
        @Nonnull BeanIntrospector @Nonnull ... introspectors
    ) {
        return BeanTypeBack.caching(cacheFunction, BeanTypeBack.composite(ArrayKit.list(introspectors)));
    }

    /**
     * Introspects the given type and returns the {@link BeanType}, or returns {@code null} if this introspector does
     * not support the given type.
     * <p>
     * Returning {@code null} means this introspector declines the type so that a composite introspector can try the
     * next one. If this introspector supports the type but fails during introspection, it throws
     * {@link BeanException}; a composite introspector does not catch this exception.
     *
     * @param type the given type
     * @return the introspected {@link BeanType}, or {@code null} if this introspector does not support the type
     * @throws BeanException if introspection fails
     */
    @Nullable
    BeanType introspect(@Nonnull Type type) throws BeanException;
}
