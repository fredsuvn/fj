package space.sunqian.fj.object.builder;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.annotation.ThreadSafe;
import space.sunqian.fj.Fj;
import space.sunqian.fj.cache.CacheFunction;
import space.sunqian.fj.cache.SimpleCache;
import space.sunqian.fj.collect.ArrayKit;
import space.sunqian.fj.object.builder.resolvers.CommonBuilderFactoryResolver;

import java.lang.reflect.Type;

/**
 * Resolves a target type to a {@link BuilderFactory}, or returns {@code null} if the target type is unsupported.
 * <p>
 * A resolver can resolve one kind of target type directly, or be a composite resolver that delegates to other resolvers
 * in order. The default resolver is a cached composite resolver containing {@link CommonBuilderFactoryResolver} and,
 * when protobuf is available, the protobuf builder factory resolver. Results are cached in a {@link SimpleCache}
 * registered in {@link Fj#registerGlobalCache(SimpleCache)}.
 *
 * @author sunqian
 */
@ThreadSafe
public interface BuilderFactoryResolver {

    /**
     * Returns the default {@link BuilderFactoryResolver}.
     *
     * @return the default {@link BuilderFactoryResolver}
     * @see CommonBuilderFactoryResolver
     */
    static @Nonnull BuilderFactoryResolver defaultResolver() {
        return BuilderFactoryResolverBack.defaultResolver();
    }

    /**
     * Returns a composite resolver that invokes the given resolvers in order and returns the first non-{@code null}
     * {@link BuilderFactory}. The given resolvers are retained in a copied immutable list by the returned resolver.
     *
     * @param resolvers the given resolvers
     * @return a composite resolver containing the given resolvers
     */
    static @Nonnull BuilderFactoryResolver composite(
        @Nonnull BuilderFactoryResolver @Nonnull ... resolvers
    ) {
        return BuilderFactoryResolverBack.composite(ArrayKit.list(resolvers));
    }

    /**
     * Returns a resolver that caches the results resolved by the given resolver using the given cache function.
     *
     * @param cacheFunction the cache function
     * @param resolver      the resolver whose results are cached
     * @return a resolver that caches the results resolved by the given resolver
     */
    static @Nonnull BuilderFactoryResolver caching(
        @Nonnull CacheFunction<@Nonnull Type, @Nullable BuilderFactory> cacheFunction,
        @Nonnull BuilderFactoryResolver resolver
    ) {
        return BuilderFactoryResolverBack.caching(cacheFunction, resolver);
    }

    /**
     * Resolves the given target type to a {@link BuilderFactory}, or returns {@code null} if the target type is
     * unsupported.
     *
     * @param target the target type
     * @return the {@link BuilderFactory} for the target type, or {@code null} if the target type is unsupported
     * @throws ObjectBuilderException if an error occurs while resolving the {@link BuilderFactory}
     */
    @Nullable
    BuilderFactory resolve(@Nonnull Type target) throws ObjectBuilderException;
}
