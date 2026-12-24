package space.sunqian.fj.object.bean;

import space.sunqian.annotation.CachedResult;
import space.sunqian.annotation.Immutable;
import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.fj.Fj;
import space.sunqian.fj.cache.SimpleCache;
import space.sunqian.fj.invoke.Invocable;
import space.sunqian.fj.reflect.TypeKit;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Type;
import java.util.Collections;
import java.util.LinkedHashMap;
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
        private final @Nonnull Map<@Nonnull String, @Nonnull PropertyTypeBase> propertyTypes;

        private MapTypeImpl(@Nonnull Type genericType, @Nonnull Type keyType, @Nonnull Type valueType) {
            this.genericType = genericType;
            this.keyType = keyType;
            this.valueType = valueType;
            Map<String, PropertyTypeBase> propertyTypes = new LinkedHashMap<>(2);
            propertyTypes.put("key", new MapPropertyType("key", keyType));
            propertyTypes.put("value", new MapPropertyType("value", valueType));
            this.propertyTypes = Collections.unmodifiableMap(propertyTypes);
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

        @Override
        public @Nonnull @Immutable Map<@Nonnull String, @Nonnull PropertyTypeBase> propertyTypes() {
            return propertyTypes;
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

    @Immutable
    private static final class MapPropertyType implements PropertyTypeBase {

        private final @Nonnull String name;
        private final @Nonnull Type genericType;

        private MapPropertyType(@Nonnull String name, @Nonnull Type genericType) {
            this.name = name;
            this.genericType = genericType;
        }

        @Override
        public @Nonnull String name() {
            return name;
        }

        @Override
        public @Nonnull Type genericType() {
            return genericType;
        }

        @Override
        public @Nullable Method getterMethod() {
            return null;
        }

        @Override
        public @Nullable Method setterMethod() {
            return null;
        }

        @Override
        public @Nullable Field field() {
            return null;
        }

        @Override
        public @Nullable Invocable getter() {
            return null;
        }

        @Override
        public @Nullable Invocable setter() {
            return null;
        }
    }

    private MapTypeBack() {
    }
}
