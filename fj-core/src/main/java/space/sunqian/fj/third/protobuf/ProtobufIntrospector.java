package space.sunqian.fj.third.protobuf;

import com.google.protobuf.Descriptors;
import com.google.protobuf.Message;
import com.google.protobuf.ProtocolStringList;
import space.sunqian.annotation.Immutable;
import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.annotation.ThreadSafe;
import space.sunqian.fj.Fj;
import space.sunqian.fj.base.exception.UnsupportedEnvException;
import space.sunqian.fj.base.string.StringKit;
import space.sunqian.fj.invoke.Invocable;
import space.sunqian.fj.object.bean.BeanBuilder;
import space.sunqian.fj.object.bean.BeanException;
import space.sunqian.fj.object.bean.BeanIntrospector;
import space.sunqian.fj.object.bean.BeanType;
import space.sunqian.fj.object.bean.BeanTypeBuilder;
import space.sunqian.fj.object.bean.BuilderException;
import space.sunqian.fj.object.bean.PropertyTypeInfo;
import space.sunqian.fj.reflect.TypeKit;
import space.sunqian.fj.reflect.TypeRef;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Type;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * {@link BeanIntrospector} implementation for
 * <a href="https://github.com/protocolbuffers/protobuf">Protocol Buffers</a>, which can be used as follows:
 * <pre>{@code
 * BeanIntrospector baseIntrospector = ...;
 * BeanIntrospector protoIntrospector = BeanIntrospector.composite(
 *     ProtobufIntrospector.getInstance(),
 *     baseIntrospector
 * );
 * }</pre>
 * To use this class, the {@code com.google.protobuf} package must be available in the runtime environment. In this
 * environment, the {@link BeanIntrospector#defaultIntrospector()} will automatically load this introspector.
 * <p>
 * Note:
 * <ul>
 *     <li>
 *         When {@link ProtocolStringList} is used as a property type, it will be mapped to {@code List<String>}, but
 *         the type of the instance returned by {@code PropertyType#getValue(Object)} is still
 *         {@link ProtocolStringList};
 *     </li>
 *     <li>
 *         For a Builder, the properties of {@code repeated} and {@code map} types do not have setter methods, but the
 *         setter (which is an {@link Invocable}) is not null.
 *     </li>
 * </ul>
 *
 * @author sunqian
 */
@ThreadSafe
public class ProtobufIntrospector implements BeanIntrospector {

    private static final @Nonnull ProtobufIntrospector INST = new ProtobufIntrospector();

    /**
     * Returns the same instance of this introspector.
     *
     * @return the same instance of this introspector
     */
    public static @Nonnull ProtobufIntrospector getInstance() {
        return INST;
    }

    static final class StringListTypeRef extends TypeRef<List<String>> {
        static final @Nonnull StringListTypeRef SINGLETON = new StringListTypeRef();
    }

    /**
     * Constructs a new introspector instance. This constructor will check whether the protobuf package is available in
     * the current environment.
     *
     * @throws UnsupportedEnvException if the protobuf package is not available in the current environment.
     */
    public ProtobufIntrospector() throws UnsupportedEnvException {
        Fj.uncheck(() -> Class.forName("com.google.protobuf.Message"), UnsupportedEnvException::new);
    }

    @Override
    public @Nullable BeanType introspect(@Nonnull Type type) throws BeanException {
        Class<?> rawType = TypeKit.getRawClass(type);
        if (rawType == null) {
            return null;
        }
        boolean isBuilder = Message.Builder.class.isAssignableFrom(rawType);
        boolean isMessage = Message.class.isAssignableFrom(rawType);
        if (!isBuilder && !isMessage) {
            return null;
        }
        return Fj.uncheck(
            () -> introspect0(type, rawType, isBuilder, isMessage),
            BeanException::new
        );
    }

    private @Nonnull BeanType introspect0(
        @Nonnull Type type,
        @Nonnull Class<?> rawType,
        boolean isBuilder,
        boolean isMessage
    ) throws Exception {
        Method getDescriptorMethod = rawType.getMethod("getDescriptor");
        Descriptors.Descriptor descriptor = (Descriptors.Descriptor) getDescriptorMethod.invoke(null);
        BeanTypeBuilder typeBuilder = BeanTypeBuilder.of(type);
        Map<String, Invocable> setters = new LinkedHashMap<>();
        for (Descriptors.FieldDescriptor field : descriptor.getFields()) {
            PropertyTypeInfo propertyInfo = buildProperty(field, rawType, isBuilder);
            typeBuilder.property(propertyInfo);
            if (propertyInfo.setter() != null) {
                setters.put(propertyInfo.name(), propertyInfo.setter());
            }
        }
        if (isBuilder) {
            Method buildMethod = rawType.getMethod("build");
            Class<?> messageType = buildMethod.getReturnType();
            Invocable newBuilderInvoker = Invocable.of(messageType.getMethod("newBuilder"));
            Map<String, Invocable> immutableSetters = Collections.unmodifiableMap(setters);
            typeBuilder.builder(
                () -> new ProtobufBeanBuilder(newBuilderInvoker, immutableSetters, null)
            );
        } else {
            Method newBuilderMethod = rawType.getMethod("newBuilder");
            Class<?> builderType = newBuilderMethod.getReturnType();
            Invocable newBuilderInvoker = Invocable.of(newBuilderMethod);
            Invocable buildInvoker = Invocable.of(builderType.getMethod("build"));
            Map<String, Invocable> builderSetters = new LinkedHashMap<>();
            for (Descriptors.FieldDescriptor field : descriptor.getFields()) {
                PropertyTypeInfo builderInfo = buildProperty(field, builderType, true);
                builderSetters.put(builderInfo.name(), Fj.asNonnull(builderInfo.setter()));
            }
            Map<String, Invocable> immutableBuilderSetters = Collections.unmodifiableMap(builderSetters);
            typeBuilder.builder(
                () -> new ProtobufBeanBuilder(newBuilderInvoker, immutableBuilderSetters, buildInvoker)
            );
        }
        return typeBuilder.build(this);
    }

    private @Nonnull PropertyTypeInfo buildProperty(
        @Nonnull Descriptors.FieldDescriptor field,
        @Nonnull Class<?> rawClass,
        boolean isBuilder
    ) throws Exception {

        String rawName = field.getName();

        // map
        if (field.isMapField()) {
            String name = rawName + "Map";
            Method getterMethod = rawClass.getMethod("get" + StringKit.capitalize(name));
            Invocable getter = Invocable.of(getterMethod);
            Invocable setter = null;
            if (isBuilder) {
                Method clearMethod = rawClass.getMethod("clear" + StringKit.capitalize(rawName));
                Method putAllMethod = rawClass.getMethod("putAll" + StringKit.capitalize(rawName), Map.class);
                setter = new MapSetter(clearMethod, putAllMethod);
            }
            return new PropertyTypeInfoImpl(
                rawName,
                getterMethod.getGenericReturnType(),
                getterMethod,
                null,
                getter,
                setter
            );
        }

        // repeated
        if (field.isRepeated()) {
            String name = rawName + "List";
            Method getterMethod = rawClass.getMethod("get" + StringKit.capitalize(name));
            Type type = getterMethod.getGenericReturnType();
            if (Objects.equals(type, ProtocolStringList.class)) {
                type = StringListTypeRef.SINGLETON.type();
            }
            Invocable getter = Invocable.of(getterMethod);
            Invocable setter = null;
            if (isBuilder) {
                Method clearMethod = rawClass.getMethod("clear" + StringKit.capitalize(rawName));
                Method addAllMethod = rawClass.getMethod("addAll" + StringKit.capitalize(rawName), Iterable.class);
                setter = new ListSetter(clearMethod, addAllMethod);
            }
            return new PropertyTypeInfoImpl(
                rawName,
                type,
                getterMethod,
                null,
                getter,
                setter
            );
        }

        // Simple object
        Method getterMethod = rawClass.getMethod("get" + StringKit.capitalize(rawName));
        Type type = getterMethod.getGenericReturnType();
        Invocable getter = Invocable.of(getterMethod);
        Method setterMethod = null;
        Invocable setter = null;
        if (isBuilder) {
            setterMethod = rawClass.getMethod("set" + StringKit.capitalize(rawName), TypeKit.getRawClass(type));
            setter = Invocable.of(setterMethod);
        }
        return new PropertyTypeInfoImpl(
            rawName,
            type,
            getterMethod,
            setterMethod,
            getter,
            setter
        );
    }

    private static final class MapSetter implements Invocable {

        private final @Nonnull MethodHandle clearHandle;
        private final @Nonnull MethodHandle putAllHandle;

        private MapSetter(@Nonnull Method clearMethod, @Nonnull Method putAllMethod) throws Exception {
            this.clearHandle = MethodHandles.lookup().unreflect(clearMethod);
            this.putAllHandle = MethodHandles.lookup().unreflect(putAllMethod);
        }

        @Override
        public @Nullable Object invokeDirectly(
            @Nullable Object inst, @Nullable Object @Nonnull ... args
        ) throws Throwable {
            clearHandle.invoke(inst);
            putAllHandle.invoke(inst, args[0]);
            return null;
        }
    }

    private static final class ListSetter implements Invocable {

        private final @Nonnull MethodHandle clearHandle;
        private final @Nonnull MethodHandle addAllHandle;

        private ListSetter(@Nonnull Method clearMethod, @Nonnull Method addAllMethod) throws Exception {
            this.clearHandle = MethodHandles.lookup().unreflect(clearMethod);
            this.addAllHandle = MethodHandles.lookup().unreflect(addAllMethod);
        }

        @Override
        public @Nullable Object invokeDirectly(
            @Nullable Object inst, @Nullable Object @Nonnull ... args
        ) throws Throwable {
            clearHandle.invoke(inst);
            addAllHandle.invoke(inst, args[0]);
            return null;
        }
    }

    private static final class ProtobufBeanBuilder implements BeanBuilder {

        private final @Nonnull Object builder;
        private final @Nonnull Map<@Nonnull String, @Nonnull Invocable> setters;
        private final @Nullable Invocable buildInvoker;

        private ProtobufBeanBuilder(
            @Nonnull Invocable newBuilderInvoker,
            @Nonnull Map<@Nonnull String, @Nonnull Invocable> setters,
            @Nullable Invocable buildInvoker
        ) {
            this.builder = Fj.uncheck(
                () -> newBuilderInvoker.invoke(null),
                BuilderException::new
            );
            this.setters = setters;
            this.buildInvoker = buildInvoker;
        }

        @Override
        public boolean isWritable(@Nonnull String propertyName) {
            return setters.containsKey(propertyName);
        }

        @Override
        public void set(@Nonnull String propertyName, @Nullable Object value) throws BuilderException {
            Invocable setter = setters.get(propertyName);
            if (setter == null) {
                throw new BuilderException("The property is not writable: " + propertyName + ".");
            }
            Fj.uncheck(() -> {
                setter.invoke(builder, value);
                return null;
            }, BuilderException::new);
        }

        @Override
        public @Nonnull Object build() throws BuilderException {
            if (buildInvoker == null) {
                return builder;
            }
            return Fj.uncheck(() -> buildInvoker.invoke(builder), BuilderException::new);
        }
    }

    @Immutable
    private static final class PropertyTypeInfoImpl implements PropertyTypeInfo {

        private final @Nonnull String name;
        private final @Nonnull Type type;
        private final @Nullable Method getterMethod;
        private final @Nullable Method setterMethod;
        private final @Nonnull Invocable getter;
        private final @Nullable Invocable setter;

        private PropertyTypeInfoImpl(
            @Nonnull String name,
            @Nonnull Type type,
            @Nullable Method getterMethod,
            @Nullable Method setterMethod,
            @Nonnull Invocable getter,
            @Nullable Invocable setter
        ) {
            this.name = name;
            this.type = type;
            this.getterMethod = getterMethod;
            this.setterMethod = setterMethod;
            this.getter = getter;
            this.setter = setter;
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
            return null;
        }

        @Override
        public @Nonnull Invocable getter() {
            return getter;
        }

        @Override
        public @Nullable Invocable setter() {
            return setter;
        }
    }
}
