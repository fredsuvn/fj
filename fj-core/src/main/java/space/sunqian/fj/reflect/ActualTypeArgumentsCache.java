package space.sunqian.fj.reflect;

import space.sunqian.annotation.CachedResult;
import space.sunqian.annotation.Immutable;
import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.fj.Fj;
import space.sunqian.fj.base.lang.Tuple2;
import space.sunqian.fj.cache.SimpleCache;

import java.lang.reflect.Type;
import java.util.List;
import java.util.function.Function;

final class ActualTypeArgumentsCache {

    private static final @Nonnull SimpleCache<
        @Nonnull Tuple2<@Nonnull Type, @Nonnull Class<?>>,
        @Nullable @Immutable List<@Nonnull Type>
        > CACHE = SimpleCache.ofSoft();

    static {
        Fj.registerGlobalCache(CACHE);
    }

    @CachedResult
    static @Nullable @Immutable List<@Nonnull Type> get(
        @Nonnull Tuple2<@Nonnull Type, @Nonnull Class<?>> key,
        @Nonnull Function<
            @Nonnull Tuple2<@Nonnull Type, @Nonnull Class<?>>,
            @Nullable @Immutable List<@Nonnull Type>
            > function
    ) {
        return CACHE.get(key, function);
    }

    private ActualTypeArgumentsCache() {
    }
}
