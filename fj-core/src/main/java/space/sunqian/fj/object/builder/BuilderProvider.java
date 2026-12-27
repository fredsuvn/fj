package space.sunqian.fj.object.builder;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.annotation.ThreadSafe;
import space.sunqian.fj.Fj;
import space.sunqian.fj.cache.CacheFunction;
import space.sunqian.fj.cache.SimpleCache;
import space.sunqian.fj.collect.ArrayKit;
import space.sunqian.fj.object.builder.providers.CommonBuilderProvider;

import java.lang.reflect.Type;

/**
 * Provides a {@link BuilderFactory} for a target type, or returns {@code null} if the target type is unsupported.
 * <p>
 * A provider can provide one kind of target type directly, or be a composite provider that delegates to other providers
 * in order. The default provider is a cached composite provider containing {@link CommonBuilderProvider} and, when
 * protobuf is available, the protobuf builder factory provider. Results are cached in a {@link SimpleCache} registered
 * in {@link Fj#registerGlobalCache(SimpleCache)}.
 *
 * @author sunqian
 */
@ThreadSafe
public interface BuilderProvider {

    /**
     * Returns the default {@link BuilderProvider}.
     *
     * @return the default {@link BuilderProvider}
     * @see CommonBuilderProvider
     */
    static @Nonnull BuilderProvider defaultProvider() {
        return BuilderProviderBack.defaultProvider();
    }

    /**
     * Returns a composite provider that invokes the given providers in order and returns the first non-{@code null}
     * {@link BuilderFactory}. The given providers are retained in a copied immutable list by the returned provider.
     *
     * @param providers the given providers
     * @return a composite provider containing the given providers
     */
    static @Nonnull BuilderProvider composite(
        @Nonnull BuilderProvider @Nonnull ... providers
    ) {
        return BuilderProviderBack.composite(ArrayKit.list(providers));
    }

    /**
     * Returns a provider that caches the results returned by the given provider using the given cache function.
     *
     * @param cacheFunction the cache function
     * @param provider      the provider whose results are cached
     * @return a provider that caches the results returned by the given provider
     */
    static @Nonnull BuilderProvider caching(
        @Nonnull CacheFunction<@Nonnull Type, @Nullable BuilderFactory> cacheFunction,
        @Nonnull BuilderProvider provider
    ) {
        return BuilderProviderBack.caching(cacheFunction, provider);
    }

    /**
     * Returns the {@link BuilderFactory} for the given target type, or {@code null} if the target type is unsupported.
     *
     * @param target the target type
     * @return the {@link BuilderFactory} for the target type, or {@code null} if the target type is unsupported
     * @throws BuilderException if an error occurs while providing the {@link BuilderFactory}
     */
    @Nullable
    BuilderFactory getFactory(@Nonnull Type target) throws BuilderException;
}
