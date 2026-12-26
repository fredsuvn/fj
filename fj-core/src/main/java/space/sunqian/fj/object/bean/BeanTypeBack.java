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
import space.sunqian.fj.object.bean.processors.CommonBeanProcessor;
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

final class BeanTypeBack {

    static @Nonnull BeanIntrospector defaultIntrospector() {
        return BeanIntrospectorImpl.DEFAULT;
    }

    static @Nonnull BeanIntrospector newIntrospector(
        @Nonnull CacheFunction<@Nonnull Type, @Nonnull BeanType> cache,
        @Nonnull List<BeanIntrospector.@Nonnull Processor> processors
    ) {
        return new BeanIntrospectorImpl(cache, processors);
    }

    @ThreadSafe
    private static final class BeanIntrospectorImpl
        implements BeanIntrospector, BeanIntrospector.Processor {

        private static final @Nonnull SimpleCache<@Nonnull Type, @Nonnull BeanType> GLOBAL_CACHE =
            SimpleCache.ofSoft();

        static {
            Fj.registerGlobalCache(GLOBAL_CACHE);
        }

        private static final @Nonnull BeanTypeBack.BeanIntrospectorImpl DEFAULT =
            new BeanIntrospectorImpl(
                GLOBAL_CACHE,
                FjLoader.loadInstances(
                    FjLoader.tryLoadClass(
                        ThirdKit.thirdClassName("protobuf", "ProtobufMetaProcessor"),
                        "com.google.protobuf.Message"
                    ),
                    FjLoader.tryLoadClass(
                        "space.sunqian.fj.object.bean.processors.CommonRecordProcessor", 16
                    ),
                    CommonBeanProcessor.getInstance()
                )
            );

        private final @Nonnull CacheFunction<@Nonnull Type, @Nonnull BeanType> cache;
        private final @Nonnull List<@Nonnull Processor> processors;

        private BeanIntrospectorImpl(
            @Nonnull CacheFunction<@Nonnull Type, @Nonnull BeanType> cache,
            @Nonnull List<@Nonnull Processor> processors
        ) {
            this.processors = Collections.unmodifiableList(new ArrayList<>(processors));
            this.cache = cache;
        }

        @Override
        public @Nonnull BeanType introspect(@Nonnull Type type) throws BeanException {
            return cache.get(type, this::introspect0);
        }

        private @Nonnull BeanType introspect0(@Nonnull Type type) throws BeanException {
            return BeanIntrospector.super.introspect(type);
        }

        @Override
        public @Nonnull @Immutable List<@Nonnull Processor> processors() {
            return processors;
        }

        @Override
        public @Nonnull Processor asProcessor() {
            return this;
        }

        @Override
        public boolean process(@Nonnull Context context) throws Exception {
            for (Processor processor : processors) {
                if (!processor.process(context)) {
                    return false;
                }
            }
            return true;
        }
    }

    static final class MetaBuilder implements BeanIntrospector.Context {

        private final @Nonnull Type type;
        private final @Nonnull Map<@Nonnull String, @Nonnull PropertyTypeInfo> properties = new LinkedHashMap<>();
        private final @Nonnull List<@Nonnull AnnotationEntry<?>> annotations = new ArrayList<>();

        MetaBuilder(@Nonnull Type type) {
            this.type = type;
        }

        @Override
        public @Nonnull Type objectType() {
            return type;
        }

        @Override
        public @Nonnull Map<@Nonnull String, @Nonnull PropertyTypeInfo> propertyTypeInfoMap() {
            return properties;
        }

        @Override
        public @Nonnull List<@Nonnull AnnotationEntry<?>> annotations() {
            return annotations;
        }

        @Nonnull
        BeanType build(@Nonnull BeanIntrospector introspector) {
            return new BeanTypeImpl(introspector, type, properties, annotations);
        }

        @Immutable
        private static final class BeanTypeImpl implements BeanType {

            private final @Nonnull BeanIntrospector introspector;
            private final @Nonnull Type type;
            private final @Nonnull Map<@Nonnull String, @Nonnull PropertyType> properties;
            private final @Nonnull List<@Nonnull AnnotationEntry<?>> annotations;

            private BeanTypeImpl(
                @Nonnull BeanIntrospector introspector,
                @Nonnull Type type,
                @Nonnull Map<@Nonnull String, @Nonnull PropertyTypeInfo> propInfos,
                @Nonnull List<@Nonnull AnnotationEntry<?>> annotations
            ) {
                this.introspector = introspector;
                this.type = type;
                Map<@Nonnull String, @Nonnull PropertyType> props = new LinkedHashMap<>();
                propInfos.forEach((name, propBase) -> props.put(name, new PropertyTypeImpl(propBase)));
                this.properties = Collections.unmodifiableMap(props);
                this.annotations = Collections.unmodifiableList(new ArrayList<>(annotations));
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

                private PropertyTypeImpl(@Nonnull PropertyTypeInfo propertyInfo) {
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
    }

    private BeanTypeBack() {
    }
}
