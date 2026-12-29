package space.sunqian.fj.object.bean;

import space.sunqian.annotation.Immutable;
import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.annotation.ThreadSafe;
import space.sunqian.fj.Fj;
import space.sunqian.fj.base.FjLoader;
import space.sunqian.fj.cache.CacheFunction;
import space.sunqian.fj.cache.SimpleCache;
import space.sunqian.fj.invoke.Invocable;
import space.sunqian.fj.object.bean.introspectors.CommonBeanIntrospector;
import space.sunqian.fj.reflect.AnnotationEntry;
import space.sunqian.fj.third.ThirdKit;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

final class BeanTypeBack {

    private static final @Nonnull SimpleCache<@Nonnull Type, @Nullable BeanType> GLOBAL_CACHE =
        SimpleCache.ofSoft();

    static {
        Fj.registerGlobalCache(GLOBAL_CACHE);
    }

    private static final @Nonnull List<@Nonnull BeanIntrospector> DEFAULT_INTROSPECTORS =
        FjLoader.loadInstances(
            FjLoader.tryLoadClass(
                ThirdKit.thirdClassName("protobuf", "ProtobufBeanIntrospector"),
                "com.google.protobuf.Message"
            ),
            FjLoader.tryLoadClass(
                "space.sunqian.fj.object.bean.introspectors.RecordBeanIntrospector", 16
            ),
            CommonBeanIntrospector.getInstance()
        );

    private static final @Nonnull BeanIntrospector DEFAULT = new CachingIntrospector(
        GLOBAL_CACHE,
        new CompositeIntrospector(DEFAULT_INTROSPECTORS)
    );

    static @Nonnull BeanIntrospector defaultIntrospector() {
        return DEFAULT;
    }

    static @Nonnull BeanIntrospector composite(
        @Nonnull List<@Nonnull BeanIntrospector> introspectors
    ) {
        return new CompositeIntrospector(introspectors);
    }

    static @Nonnull BeanIntrospector caching(
        @Nonnull CacheFunction<@Nonnull Type, @Nullable BeanType> cacheFunction,
        @Nonnull BeanIntrospector introspector
    ) {
        return new CachingIntrospector(cacheFunction, introspector);
    }

    static @Nonnull BeanType newBeanType(
        @Nonnull BeanIntrospector introspector,
        @Nonnull Type type,
        @Nonnull Map<@Nonnull String, @Nonnull PropertyTypeBuilder> properties,
        @Nonnull List<@Nonnull AnnotationEntry<?>> annotations,
        @Nullable Function<@Nonnull BeanType, ? extends BeanBuilder> builderFactory
    ) {
        return new BeanTypeImpl(introspector, type, properties, annotations, builderFactory);
    }

    @ThreadSafe
    private static final class CompositeIntrospector implements BeanIntrospector {

        private final @Nonnull List<@Nonnull BeanIntrospector> introspectors;

        private CompositeIntrospector(@Nonnull List<@Nonnull BeanIntrospector> introspectors) {
            this.introspectors = Collections.unmodifiableList(new ArrayList<>(introspectors));
        }

        @Override
        public @Nullable BeanType introspect(@Nonnull Type type) throws BeanException {
            for (BeanIntrospector introspector : introspectors) {
                BeanType beanType = introspector.introspect(type);
                if (beanType != null) {
                    return beanType;
                }
            }
            return null;
        }
    }

    @ThreadSafe
    private static final class CachingIntrospector implements BeanIntrospector {

        private final @Nonnull CacheFunction<@Nonnull Type, @Nullable BeanType> cacheFunction;
        private final @Nonnull BeanIntrospector introspector;

        private CachingIntrospector(
            @Nonnull CacheFunction<@Nonnull Type, @Nullable BeanType> cacheFunction,
            @Nonnull BeanIntrospector introspector
        ) {
            this.cacheFunction = cacheFunction;
            this.introspector = introspector;
        }

        @Override
        public @Nullable BeanType introspect(@Nonnull Type type) throws BeanException {
            return cacheFunction.get(type, introspector::introspect);
        }
    }

    @Immutable
    private static final class BeanTypeImpl implements BeanType {

        private final @Nonnull BeanIntrospector introspector;
        private final @Nonnull Type type;
        private final @Nonnull Map<@Nonnull String, @Nonnull PropertyType> properties;
        private final @Nonnull List<@Nonnull AnnotationEntry<?>> annotations;
        private final @Nullable Function<@Nonnull BeanType, ? extends BeanBuilder> builderFactory;

        private BeanTypeImpl(
            @Nonnull BeanIntrospector introspector,
            @Nonnull Type type,
            @Nonnull Map<@Nonnull String, @Nonnull PropertyTypeBuilder> propInfos,
            @Nonnull List<@Nonnull AnnotationEntry<?>> annotations,
            @Nullable Function<@Nonnull BeanType, ? extends BeanBuilder> builderFactory
        ) {
            this.introspector = introspector;
            this.type = type;
            Map<@Nonnull String, @Nonnull PropertyType> props = new LinkedHashMap<>();
            propInfos.forEach((name, propBase) -> props.put(name, new PropertyTypeImpl(propBase)));
            this.properties = Collections.unmodifiableMap(props);
            this.annotations = Collections.unmodifiableList(new ArrayList<>(annotations));
            this.builderFactory = builderFactory;
        }

        @Override
        public @Nonnull BeanIntrospector introspector() {
            return introspector;
        }

        @Override
        public @Nonnull Type genericType() {
            return type;
        }

        @Override
        public @Nonnull @Immutable Map<@Nonnull String, @Nonnull PropertyType> properties() {
            return properties;
        }

        @Override
        public @Nullable BeanBuilder newBuilder() {
            return builderFactory == null ? null : builderFactory.apply(this);
        }

        @Override
        public @Nonnull @Immutable List<@Nonnull AnnotationEntry<?>> annotations() {
            return annotations;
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

        @Immutable
        private final class PropertyTypeImpl implements PropertyType {

            private final @Nonnull String name;
            private final @Nonnull Type type;
            private final @Nullable Method getterMethod;
            private final @Nullable Method setterMethod;
            private final @Nullable Field field;
            private final @Nullable Invocable getter;
            private final @Nullable Invocable setter;
            private final @Nonnull List<@Nonnull AnnotationEntry<?>> annotations;

            private PropertyTypeImpl(@Nonnull PropertyTypeBuilder propertyInfo) {
                this.name = propertyInfo.name();
                this.type = propertyInfo.genericType();
                this.getterMethod = propertyInfo.getterMethod();
                this.setterMethod = propertyInfo.setterMethod();
                this.field = propertyInfo.field();
                this.getter = propertyInfo.getter();
                this.setter = propertyInfo.setter();
                this.annotations = Collections.unmodifiableList(new ArrayList<>(propertyInfo.annotations()));
            }

            @Override
            public @Nonnull BeanType owner() {
                return BeanTypeImpl.this;
            }

            @Override
            public @Nonnull String name() {
                return name;
            }

            @Override
            public @Nonnull Type genericType() {
                return type;
            }

            @Override
            public @Nullable Method getterMethod() {
                return getterMethod;
            }

            @Override
            public @Nullable Method setterMethod() {
                return setterMethod;
            }

            @Override
            public @Nullable Field field() {
                return field;
            }

            @Override
            public @Nullable Invocable getter() {
                return getter;
            }

            @Override
            public @Nullable Invocable setter() {
                return setter;
            }

            @Override
            public @Nonnull @Immutable List<@Nonnull AnnotationEntry<?>> annotations() {
                return annotations;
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
    }

    private BeanTypeBack() {
    }
}
