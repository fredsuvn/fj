package space.sunqian.fj.object.bean.introspectors;

import space.sunqian.annotation.Immutable;
import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.annotation.ThreadSafe;
import space.sunqian.fj.Fj;
import space.sunqian.fj.collect.MapKit;
import space.sunqian.fj.invoke.Invocable;
import space.sunqian.fj.object.bean.BeanBuilder;
import space.sunqian.fj.object.bean.BeanException;
import space.sunqian.fj.object.bean.BeanIntrospector;
import space.sunqian.fj.object.bean.BeanType;
import space.sunqian.fj.object.bean.BeanTypeBuilder;
import space.sunqian.fj.object.bean.BuilderException;
import space.sunqian.fj.object.bean.PropertyTypeInfo;
import space.sunqian.fj.reflect.AnnotationEntry;
import space.sunqian.fj.reflect.TypeKit;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.GenericArrayType;
import java.lang.reflect.Method;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.lang.reflect.TypeVariable;
import java.lang.reflect.WildcardType;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * This is a skeletal implementation of {@link BeanIntrospector} to minimize the effort required to implement the
 * interface.
 * <p>
 * This class uses {@link Class#getMethods()} to find out all accessible methods without synthetic methods, passes each
 * of them to {@link #introspectAccessor(Method, Type)} to introspect property meta info. It also uses
 * {@link #introspectAnnotations(Class)} to introspect the annotations on the type declaration. The subclasses only
 * need to implement {@link #introspectAccessor(Method, Type)}.
 * <p>
 * The returned {@link BeanType} supports building with a public no-arg constructor and the setters of the collected
 * properties.
 *
 * @author sunqian
 */
@ThreadSafe
public abstract class AbstractBeanIntrospector implements BeanIntrospector {

    static @Nullable Type resolveType(
        @Nonnull Type type,
        @Nonnull Map<@Nonnull TypeVariable<?>, @Nonnull Type> typeParameterMapping
    ) {
        if (type instanceof TypeVariable) {
            Type resolved = MapKit.resolveChain(typeParameterMapping, type);
            return resolved == null ? type : resolveType(resolved, typeParameterMapping);
        }
        if (type instanceof ParameterizedType) {
            ParameterizedType parameterizedType = (ParameterizedType) type;
            Type[] actualTypeArguments = parameterizedType.getActualTypeArguments();
            Type[] resolvedTypeArguments = new Type[actualTypeArguments.length];
            boolean changed = false;
            for (int i = 0; i < actualTypeArguments.length; i++) {
                Type actualTypeArgument = actualTypeArguments[i];
                Type resolvedTypeArgument = resolveType(actualTypeArgument, typeParameterMapping);
                resolvedTypeArguments[i] = resolvedTypeArgument;
                if (!Objects.equals(actualTypeArgument, resolvedTypeArgument)) {
                    changed = true;
                }
            }
            Type ownerType = parameterizedType.getOwnerType();
            Type resolvedOwnerType = ownerType == null ? null : resolveType(ownerType, typeParameterMapping);
            if (!Objects.equals(ownerType, resolvedOwnerType)) {
                changed = true;
            }
            if (!changed) {
                return type;
            }
            return TypeKit.parameterizedType(
                (Class<?>) parameterizedType.getRawType(), resolvedTypeArguments, resolvedOwnerType);
        }
        if (type instanceof WildcardType) {
            WildcardType wildcardType = (WildcardType) type;
            Type[] upperBounds = wildcardType.getUpperBounds();
            Type[] lowerBounds = wildcardType.getLowerBounds();
            Type[] resolvedUpperBounds = resolveTypes(upperBounds, typeParameterMapping);
            Type[] resolvedLowerBounds = resolveTypes(lowerBounds, typeParameterMapping);
            if (Arrays.equals(upperBounds, resolvedUpperBounds)
                && Arrays.equals(lowerBounds, resolvedLowerBounds)) {
                return type;
            }
            return TypeKit.wildcardType(resolvedUpperBounds, resolvedLowerBounds);
        }
        if (type instanceof GenericArrayType) {
            Type componentType = ((GenericArrayType) type).getGenericComponentType();
            Type resolvedComponentType = resolveType(componentType, typeParameterMapping);
            return Objects.equals(componentType, resolvedComponentType)
                ? type
                : TypeKit.arrayType(resolvedComponentType);
        }
        return type;
    }

    private static @Nonnull Type[] resolveTypes(
        @Nonnull Type[] types,
        @Nonnull Map<@Nonnull TypeVariable<?>, @Nonnull Type> typeParameterMapping
    ) {
        Type[] resolvedTypes = new Type[types.length];
        for (int i = 0; i < types.length; i++) {
            resolvedTypes[i] = resolveType(types[i], typeParameterMapping);
        }
        return resolvedTypes;
    }

    @Override
    public @Nullable BeanType introspect(@Nonnull Type type) throws BeanException {
        Class<?> rawType = TypeKit.getRawClass(type);
        if (rawType == null) {
            return null;
        }
        try {
            Method[] methods = rawType.getMethods();
            Map<String, PropertyAccessors> accessorsMap = new LinkedHashMap<>();

            // Builds property info for each method.
            for (Method method : methods) {
                if (method.isSynthetic()) {
                    continue;
                }
                AccessorInfo accessorInfo = introspectAccessor(method, type);
                if (accessorInfo == null) {
                    continue;
                }
                String propertyName = accessorInfo.propertyName();
                PropertyAccessors accessors =
                    accessorsMap.computeIfAbsent(propertyName, name -> new PropertyAccessors());
                if (accessorInfo.isGetter()) {
                    accessors.getterMethod = method;
                    accessors.getter = accessorInfo.accessor();
                } else {
                    accessors.setterMethod = method;
                    accessors.setter = accessorInfo.accessor();
                }
            }

            // Builds property info for each property.
            Map<TypeVariable<?>, Type> typeParameterMapping = TypeKit.typeParametersMapping(type);
            BeanTypeBuilder builder = BeanTypeBuilder.of(type);
            Map<String, Invocable> setters = new LinkedHashMap<>();
            accessorsMap.forEach((propertyName, accessors) -> {
                Method getterMethod = accessors.getterMethod;
                Type propertyType = getterMethod == null ? null :
                    resolveType(getterMethod.getGenericReturnType(), typeParameterMapping);
                Method setterMethod = accessors.setterMethod;
                if (propertyType == null) {
                    propertyType = resolveType(
                        Fj.asNonnull(setterMethod).getGenericParameterTypes()[0], typeParameterMapping);
                }
                /*
                The property's type is the return type of the getter, or the parameter type of the setter when the
                property has no getter. If the getter and setter types are not equal, the getter's return type is used
                as the property type, while the setter still writes the property.
                 */
                Field field = BeanAnnotationBack.findField(propertyName, rawType);
                List<AnnotationEntry<?>> annotations = BeanAnnotationBack.propertyAnnotations(
                    rawType, getterMethod, setterMethod, field
                );
                builder.property(new PropertyTypeInfoImpl(
                    propertyName,
                    propertyType,
                    accessors.getterMethod,
                    accessors.getter,
                    accessors.setterMethod,
                    accessors.setter,
                    field,
                    annotations
                ));
                if (accessors.setter != null) {
                    setters.put(propertyName, accessors.setter);
                }
            });

            // Finds all annotations on the type.
            builder.annotations(introspectAnnotations(rawType));

            // Adds creation strategy based on public no-arg constructor and setters.
            Invocable constructor = noArgConstructor(rawType);
            if (constructor != null) {
                Map<String, Invocable> immutableSetters = Collections.unmodifiableMap(
                    new LinkedHashMap<>(setters)
                );
                builder.builder(() -> new SetterBeanBuilder(
                    Fj.uncheck(() -> constructor.invoke(null), BuilderException::new),
                    immutableSetters
                ));
            }
            return builder.build(this);
        } catch (Exception e) {
            throw new BeanException(type, e);
        }
    }

    private static @Nullable Invocable noArgConstructor(@Nonnull Class<?> rawType) {
        try {
            Constructor<?> constructor = rawType.getConstructor();
            return Invocable.of(constructor);
        } catch (NoSuchMethodException e) {
            return null;
        }
    }

    /**
     * Introspects and returns the given method to an accessor info, or {@code null} if the given method is not a data
     * property.
     * <p>
     * Subclasses must implement this method.
     *
     * @param method the given method
     * @param type   the type being introspected
     * @return the accessor info introspected from the given method, or {@code null} if the given method is not a data
     * property
     */
    protected abstract @Nullable AccessorInfo introspectAccessor(
        @Nonnull Method method,
        @Nonnull Type type
    );

    /**
     * Introspects and returns the annotation entries on the type declaration of the object to be introspected, or an
     * empty list if the type has no annotation.
     * <p>
     * By default, this method collects the declared annotations of the given raw type first, then recursively collects
     * the declared annotations of its superclasses from the nearest to the farthest, and finally recursively collects
     * the declared annotations of its interfaces in declaration order.
     *
     * @param rawType the raw type of the object to be introspected
     * @return the annotation entries on the type declaration of the object to be introspected
     */
    protected @Nonnull List<@Nonnull AnnotationEntry<?>> introspectAnnotations(
        @Nonnull Class<?> rawType
    ) {
        return BeanAnnotationBack.typeAnnotations(rawType);
    }

    /**
     * Property accessor info, introspected from the specified {@link Method}.
     *
     * @author sunqian
     */
    public interface AccessorInfo {

        /**
         * Returns the property name.
         *
         * @return the property name
         */
        @Nonnull
        String propertyName();

        /**
         * Returns the accessor for the specified {@link Method}.
         *
         * @return the accessor for the specified {@link Method}
         */
        @Nonnull
        Invocable accessor();

        /**
         * Returns {@code true} if the specified {@link Method} is a getter method, {@code false} for setter.
         *
         * @return {@code true} if the specified {@link Method} is a getter method, {@code false} for setter.
         */
        boolean isGetter();
    }

    @Immutable
    private static final class PropertyTypeInfoImpl implements PropertyTypeInfo {

        private final @Nonnull String name;
        private final @Nonnull Type type;
        private final @Nullable Field field;
        private final @Nullable Method getterMethod;
        private final @Nullable Invocable getter;
        private final @Nullable Method setterMethod;
        private final @Nullable Invocable setter;
        private final @Nonnull List<@Nonnull AnnotationEntry<?>> annotations;

        private PropertyTypeInfoImpl(
            @Nonnull String name,
            @Nonnull Type type,
            @Nullable Method getterMethod,
            @Nullable Invocable getter,
            @Nullable Method setterMethod,
            @Nullable Invocable setter,
            @Nullable Field field,
            @Nonnull List<@Nonnull AnnotationEntry<?>> annotations
        ) {
            this.name = name;
            this.type = type;
            this.getterMethod = getterMethod;
            this.getter = getter;
            this.setterMethod = setterMethod;
            this.setter = setter;
            this.field = field;
            this.annotations = annotations;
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
    }

    private static final class PropertyAccessors {

        private @Nullable Method getterMethod;
        private @Nullable Invocable getter;
        private @Nullable Method setterMethod;
        private @Nullable Invocable setter;
    }

    private static final class SetterBeanBuilder implements BeanBuilder {

        private final @Nonnull Object target;
        private final @Nonnull Map<@Nonnull String, @Nonnull Invocable> setters;

        private SetterBeanBuilder(
            @Nonnull Object target,
            @Nonnull Map<@Nonnull String, @Nonnull Invocable> setters
        ) {
            this.target = target;
            this.setters = setters;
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
                setter.invoke(target, value);
                return null;
            }, BuilderException::new);
        }

        @Override
        public @Nonnull Object build() {
            return target;
        }
    }
}
