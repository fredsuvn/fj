package space.sunqian.fj.object.bean;

import space.sunqian.annotation.CachedResult;
import space.sunqian.annotation.Immutable;
import space.sunqian.annotation.Nonnull;
import space.sunqian.fj.Fj;
import space.sunqian.fj.cache.SimpleCache;
import space.sunqian.fj.reflect.TypeKit;

import java.lang.reflect.Type;
import java.util.List;
import java.util.Map;

final class MapTypeBack {

    private static final @Nonnull SimpleCache<@Nonnull Type, @Nonnull MapType> CACHE = SimpleCache.ofSoft();

    static {
        Fj.registerGlobalCache(CACHE);
    }

    @CachedResult
    static @Nonnull MapType of(@Nonnull Type type) throws BeanException {
        return CACHE.get(type, MapTypeBack::create);
    }

    private static @Nonnull MapType create(@Nonnull Type type) {
        try {
            List<Type> actualTypes = TypeKit.resolveActualTypeArguments(type, Map.class);
            return new MapTypeImpl(type, actualTypes.get(0), actualTypes.get(1));
        } catch (Exception e) {
            throw new BeanException(e);
        }
    }

    @Immutable
    private static final class MapTypeImpl implements MapType {

        private final @Nonnull Type genericType;
        private final @Nonnull Type keyType;
        private final @Nonnull Type valueType;

        private MapTypeImpl(@Nonnull Type genericType, @Nonnull Type keyType, @Nonnull Type valueType) {
            this.genericType = genericType;
            this.keyType = keyType;
            this.valueType = valueType;
        }

        @Override
        public @Nonnull Type genericType() {
            return genericType;
        }

        @Override
        public @Nonnull Type keyType() {
            return keyType;
        }

        @Override
        public @Nonnull Type valueType() {
            return valueType;
        }

        @SuppressWarnings("EqualsWhichDoesntCheckParameterClass")
        @Override
        public boolean equals(Object o) {
            return BeanKit.equals(this, o);
        }

        @Override
        public int hashCode() {
            return BeanKit.hashCode(this);
        }

        @Override
        public @Nonnull String toString() {
            return BeanKit.toString(this);
        }
    }

    private MapTypeBack() {
    }
}
