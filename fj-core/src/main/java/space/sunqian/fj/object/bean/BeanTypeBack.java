package space.sunqian.fj.object.bean;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.annotation.RetainedParam;
import space.sunqian.fj.Fj;
import space.sunqian.fj.base.FjLoader;
import space.sunqian.fj.cache.CacheFunction;
import space.sunqian.fj.cache.SimpleCache;
import space.sunqian.fj.invoke.Invocable;
import space.sunqian.fj.object.annotation.AnnotationGroup;
import space.sunqian.fj.object.bean.handlers.CommonBeanHandler;
import space.sunqian.fj.object.bean.handlers.RecordMetaHandler;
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
        @Nonnull @RetainedParam List<BeanIntrospector.@Nonnull Handler> handlers
    ) {
        return new BeanIntrospectorImpl(cache, handlers);
    }

    private static final class BeanIntrospectorImpl
        implements BeanIntrospector, BeanIntrospector.Handler {

        private static final @Nonnull SimpleCache<@Nonnull Type, @Nonnull BeanType> GLOBAL_CACHE =
            SimpleCache.ofSoft();

        static {
            Fj.registerGlobalCache(GLOBAL_CACHE);
        }

        private static final @Nonnull BeanTypeBack.BeanIntrospectorImpl DEFAULT =
            new BeanIntrospectorImpl(
                GLOBAL_CACHE,
                FjLoader.loadInstances(
                    FjLoader.loadClassByDependent(
                        ThirdKit.thirdClassName("protobuf", "ProtobufMetaHandler"),
                        "com.google.protobuf.Message"
                    ),
                    FjLoader.supplyByDependent(
                        RecordMetaHandler::getInstance, RecordMetaHandler.class.getName() + "ImplByJ16"
                    ),
                    CommonBeanHandler.getInstance()
                )
            );

        private final @Nonnull CacheFunction<@Nonnull Type, @Nonnull BeanType> cache;
        private final @Nonnull List<@Nonnull Handler> handlers;

        private BeanIntrospectorImpl(
            @Nonnull CacheFunction<@Nonnull Type, @Nonnull BeanType> cache,
            @Nonnull @RetainedParam List<@Nonnull Handler> handlers
        ) {
            this.handlers = handlers;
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
        public @Nonnull List<@Nonnull Handler> handlers() {
            return handlers;
        }

        @Override
        public @Nonnull Handler asHandler() {
            return this;
        }

        @Override
        public boolean introspect(@Nonnull Context context) throws Exception {
            for (Handler handler : handlers) {
                if (!handler.introspect(context)) {
                    return false;
                }
            }
            return true;
        }
    }

    private BeanTypeBack() {
    }

    static final class MetaBuilder implements BeanIntrospector.Context {

        private final @Nonnull Type type;
        private final @Nonnull Map<@Nonnull String, @Nonnull PropertyTypeBase> properties = new LinkedHashMap<>();
        private final @Nonnull List<@Nonnull AnnotationGroup> annotations = new ArrayList<>();

        MetaBuilder(@Nonnull Type type) {
            this.type = type;
        }

        @Override
        public @Nonnull Type objectType() {
            return type;
        }

        @Override
        public @Nonnull Map<@Nonnull String, @Nonnull PropertyTypeBase> propertyBaseMap() {
            return properties;
        }

        @Override
        public @Nonnull List<@Nonnull AnnotationGroup> annotations() {
            return annotations;
        }

        @Nonnull
        BeanType build(@Nonnull BeanIntrospector introspector) {
            return new BeanTypeImpl(introspector, type, properties, annotations);
        }

        private static final class BeanTypeImpl implements BeanType {

            private final @Nonnull BeanIntrospector introspector;
            private final @Nonnull Type type;
            private final @Nonnull Map<@Nonnull String, @Nonnull PropertyType> properties;
            private final @Nonnull AnnotationGroup annotations;

            private BeanTypeImpl(
                @Nonnull BeanIntrospector introspector,
                @Nonnull Type type,
                @Nonnull Map<@Nonnull String, @Nonnull PropertyTypeBase> propBases,
                @Nonnull List<@Nonnull AnnotationGroup> annotations
            ) {
                this.introspector = introspector;
                this.type = type;
                Map<@Nonnull String, @Nonnull PropertyType> props = new LinkedHashMap<>();
                propBases.forEach((name, propBase) -> props.put(name, new PropertyTypeImpl(propBase)));
                this.properties = Collections.unmodifiableMap(props);
                this.annotations = AnnotationGroup.combine(annotations);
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
            public @Nonnull Map<@Nonnull String, @Nonnull PropertyType> properties() {
                return properties;
            }

            @Override
            public @Nonnull AnnotationGroup annotations() {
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

            private final class PropertyTypeImpl implements PropertyType {

                private final @Nonnull String name;
                private final @Nonnull Type type;
                private final @Nullable Method getterMethod;
                private final @Nullable Method setterMethod;
                private final @Nullable Field field;
                private final @Nullable Invocable getter;
                private final @Nullable Invocable setter;

                // annotations:
                private final @Nonnull AnnotationGroup getterAnnotations;
                private final @Nonnull AnnotationGroup setterAnnotations;
                private final @Nonnull AnnotationGroup fieldAnnotations;
                private final @Nonnull AnnotationGroup annotations;

                private PropertyTypeImpl(@Nonnull PropertyTypeBase propertyBase) {
                    this.name = propertyBase.name();
                    this.type = propertyBase.genericType();
                    this.getterMethod = propertyBase.getterMethod();
                    this.setterMethod = propertyBase.setterMethod();
                    this.field = propertyBase.field();
                    this.getter = propertyBase.getter();
                    this.setter = propertyBase.setter();
                    this.getterAnnotations = getterMethod == null ?
                        AnnotationGroup.empty() : AnnotationGroup.from(getterMethod);
                    this.setterAnnotations = setterMethod == null ?
                        AnnotationGroup.empty() : AnnotationGroup.from(setterMethod);
                    this.fieldAnnotations = field == null ?
                        AnnotationGroup.empty() : AnnotationGroup.from(field);
                    annotations = AnnotationGroup.combine(getterAnnotations, setterAnnotations, fieldAnnotations);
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
                public @Nonnull AnnotationGroup fieldAnnotations() {
                    return fieldAnnotations;
                }

                @Override
                public @Nonnull AnnotationGroup annotations() {
                    return annotations;
                }

                // @Override
                // public <T extends Annotation> @Nullable T getAnnotation(@Nonnull Class<T> annotationType) {
                //     return Fs.as(annotations.get(annotationType));
                // }

                @Override
                public @Nonnull AnnotationGroup getterAnnotations() {
                    return getterAnnotations;
                }

                @Override
                public @Nonnull AnnotationGroup setterAnnotations() {
                    return setterAnnotations;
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
}
