package space.sunqian.fj.reflect;

import space.sunqian.annotation.CachedResult;
import space.sunqian.annotation.Immutable;
import space.sunqian.annotation.Nonnull;
import space.sunqian.fj.Fj;
import space.sunqian.fj.cache.SimpleCache;

import java.lang.reflect.Type;
import java.lang.reflect.TypeVariable;
import java.util.Map;
import java.util.function.Function;

final class TypeParametersMappingCache {

    private static final @Nonnull SimpleCache<
        @Nonnull Type, @Nonnull Map<@Nonnull TypeVariable<?>, @Nonnull Type>
        > CACHE = SimpleCache.ofSoft();

    static {
        Fj.registerGlobalCache(CACHE);
    }

    @CachedResult
    static @Nonnull @Immutable Map<@Nonnull TypeVariable<?>, @Nonnull Type> get(
        @Nonnull Type type,
        @Nonnull Function<@Nonnull Type, @Nonnull @Immutable Map<@Nonnull TypeVariable<?>, @Nonnull Type>> function
    ) {
        return CACHE.get(type, function);
    }

    private TypeParametersMappingCache() {
    }
}
