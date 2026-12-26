package space.sunqian.fj.object.builder;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.annotation.ThreadSafe;
import space.sunqian.fj.Fj;
import space.sunqian.fj.base.FjLoader;
import space.sunqian.fj.cache.CacheFunction;
import space.sunqian.fj.cache.SimpleCache;
import space.sunqian.fj.object.builder.resolvers.CommonBuilderFactoryResolver;
import space.sunqian.fj.third.ThirdKit;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

final class BuilderFactoryResolverBack {

    private static final @Nonnull SimpleCache<@Nonnull Type, @Nullable BuilderFactory> DEFAULT_CACHE =
        SimpleCache.ofSoft();

    static {
        Fj.registerGlobalCache(DEFAULT_CACHE);
    }

    private static final @Nonnull List<@Nonnull BuilderFactoryResolver> DEFAULT_RESOLVERS =
        FjLoader.loadInstances(
            FjLoader.tryLoadClass(
                ThirdKit.thirdClassName("protobuf", "ProtobufBuilderFactoryResolver"),
                "com.google.protobuf.Message"
            ),
            CommonBuilderFactoryResolver.getInstance()
        );

    private static final @Nonnull BuilderFactoryResolver DEFAULT = new CachingResolver(
        DEFAULT_CACHE,
        new CompositeResolver(DEFAULT_RESOLVERS)
    );

    static @Nonnull BuilderFactoryResolver defaultResolver() {
        return DEFAULT;
    }

    static @Nonnull BuilderFactoryResolver composite(
        @Nonnull List<@Nonnull BuilderFactoryResolver> resolvers
    ) {
        return new CompositeResolver(resolvers);
    }

    static @Nonnull BuilderFactoryResolver caching(
        @Nonnull CacheFunction<@Nonnull Type, @Nullable BuilderFactory> cacheFunction,
        @Nonnull BuilderFactoryResolver resolver
    ) {
        return new CachingResolver(cacheFunction, resolver);
    }

    @ThreadSafe
    private static final class CompositeResolver implements BuilderFactoryResolver {

        private final @Nonnull List<@Nonnull BuilderFactoryResolver> resolvers;

        private CompositeResolver(@Nonnull List<@Nonnull BuilderFactoryResolver> resolvers) {
            this.resolvers = Collections.unmodifiableList(new ArrayList<>(resolvers));
        }

        @Override
        public @Nullable BuilderFactory resolve(@Nonnull Type target) throws ObjectBuilderException {
            for (BuilderFactoryResolver resolver : resolvers) {
                BuilderFactory factory = resolver.resolve(target);
                if (factory != null) {
                    return factory;
                }
            }
            return null;
        }
    }

    @ThreadSafe
    private static final class CachingResolver implements BuilderFactoryResolver {

        private final @Nonnull CacheFunction<@Nonnull Type, @Nullable BuilderFactory> cacheFunction;
        private final @Nonnull BuilderFactoryResolver resolver;

        private CachingResolver(
            @Nonnull CacheFunction<@Nonnull Type, @Nullable BuilderFactory> cacheFunction,
            @Nonnull BuilderFactoryResolver resolver
        ) {
            this.cacheFunction = cacheFunction;
            this.resolver = resolver;
        }

        @Override
        public @Nullable BuilderFactory resolve(@Nonnull Type target) throws ObjectBuilderException {
            return cacheFunction.get(target, resolver::resolve);
        }
    }

    private BuilderFactoryResolverBack() {
    }
}
