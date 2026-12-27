package space.sunqian.fj.object.builder;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.annotation.ThreadSafe;
import space.sunqian.fj.Fj;
import space.sunqian.fj.base.FjLoader;
import space.sunqian.fj.cache.CacheFunction;
import space.sunqian.fj.cache.SimpleCache;
import space.sunqian.fj.object.builder.providers.CommonBuilderProvider;
import space.sunqian.fj.third.ThirdKit;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

final class BuilderProviderBack {

    private static final @Nonnull SimpleCache<@Nonnull Type, @Nullable BuilderFactory> DEFAULT_CACHE =
        SimpleCache.ofSoft();

    static {
        Fj.registerGlobalCache(DEFAULT_CACHE);
    }

    private static final @Nonnull List<@Nonnull BuilderProvider> DEFAULT_PROVIDERS =
        FjLoader.loadInstances(
            FjLoader.tryLoadClass(
                ThirdKit.thirdClassName("protobuf", "ProtobufBuilderProvider"),
                "com.google.protobuf.Message"
            ),
            CommonBuilderProvider.getInstance()
        );

    private static final @Nonnull BuilderProvider DEFAULT = new CachingProvider(
        DEFAULT_CACHE,
        new CompositeProvider(DEFAULT_PROVIDERS)
    );

    static @Nonnull BuilderProvider defaultProvider() {
        return DEFAULT;
    }

    static @Nonnull BuilderProvider composite(
        @Nonnull List<@Nonnull BuilderProvider> providers
    ) {
        return new CompositeProvider(providers);
    }

    static @Nonnull BuilderProvider caching(
        @Nonnull CacheFunction<@Nonnull Type, @Nullable BuilderFactory> cacheFunction,
        @Nonnull BuilderProvider provider
    ) {
        return new CachingProvider(cacheFunction, provider);
    }

    @ThreadSafe
    private static final class CompositeProvider implements BuilderProvider {

        private final @Nonnull List<@Nonnull BuilderProvider> providers;

        private CompositeProvider(@Nonnull List<@Nonnull BuilderProvider> providers) {
            this.providers = Collections.unmodifiableList(new ArrayList<>(providers));
        }

        @Override
        public @Nullable BuilderFactory getFactory(@Nonnull Type target) throws BuilderException {
            for (BuilderProvider provider : providers) {
                BuilderFactory factory = provider.getFactory(target);
                if (factory != null) {
                    return factory;
                }
            }
            return null;
        }
    }

    @ThreadSafe
    private static final class CachingProvider implements BuilderProvider {

        private final @Nonnull CacheFunction<@Nonnull Type, @Nullable BuilderFactory> cacheFunction;
        private final @Nonnull BuilderProvider provider;

        private CachingProvider(
            @Nonnull CacheFunction<@Nonnull Type, @Nullable BuilderFactory> cacheFunction,
            @Nonnull BuilderProvider provider
        ) {
            this.cacheFunction = cacheFunction;
            this.provider = provider;
        }

        @Override
        public @Nullable BuilderFactory getFactory(@Nonnull Type target) throws BuilderException {
            return cacheFunction.get(target, provider::getFactory);
        }
    }

    private BuilderProviderBack() {
    }
}
