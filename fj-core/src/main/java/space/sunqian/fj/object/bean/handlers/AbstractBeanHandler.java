package space.sunqian.fj.object.bean.handlers;

import space.sunqian.annotation.Immutable;
import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.annotation.ThreadSafe;
import space.sunqian.fj.Fj;
import space.sunqian.fj.collect.MapKit;
import space.sunqian.fj.invoke.Invocable;
import space.sunqian.fj.object.annotation.AnnotationGroup;
import space.sunqian.fj.object.bean.BeanIntrospector;
import space.sunqian.fj.reflect.TypeKit;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Type;
import java.lang.reflect.TypeVariable;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * This is a skeletal implementation of {@link BeanIntrospector.Handler} to minimize the effort required to implement
 * the interface.
 * <p>
 * This class uses {@link Class#getMethods()} to find out all accessible methods without synthetic methods, passes each
 * of them to {@link #introspectAccessor(Method, BeanIntrospector.Context)} to introspect property meta info. And, uses
 * {@link #introspectAnnotations(Class, BeanIntrospector.Context)} to introspect the annotations on the type
 * declaration. The subclasses only needs to implement the
 * {@link #introspectAccessor(Method, BeanIntrospector.Context)}.
 *
 * @author sunqian
 */
@ThreadSafe
public abstract class AbstractBeanHandler implements BeanIntrospector.Handler {

    private static @Nonnull Type findActualType(
        @Nonnull Type type,
        @Nonnull Map<@Nonnull TypeVariable<?>, @Nonnull Type> typeParameterMapping
    ) {
        if (type instanceof Class) {
            return type;
        }
        Type result = MapKit.resolveChain(typeParameterMapping, type);
        if (result != null) {
            return result;
        }
        return type;
    }

    private static @Nullable Field findField(@Nonnull String name, @Nonnull Class<?> type) {
        try {
            return type.getField(name);
        } catch (NoSuchFieldException e) {
            Class<?> cur = type;
            while (cur != null) {
                try {
                    return cur.getDeclaredField(name);
                } catch (NoSuchFieldException ex) {
                    cur = cur.getSuperclass();
                }
            }
        }
        return null;
    }

    @Override
    public boolean introspect(BeanIntrospector.@Nonnull Context context) throws Exception {
        Type type = context.objectType();
        Class<?> rawType = TypeKit.getRawClass(type);
        if (rawType == null) {
            throw new UnsupportedOperationException("Not a Class or ParameterizedType: " + type + ".");
        }
        Method[] methods = rawType.getMethods();
        Map<String, PropertyAccessors> accessorsMap = new LinkedHashMap<>();

        // Builds property info for each method.
        for (Method method : methods) {
            if (method.isSynthetic()) {
                continue;
            }
            AccessorInfo accessorInfo = introspectAccessor(method, context);
            if (accessorInfo == null) {
                continue;
            }
            String propertyName = accessorInfo.propertyName();
            PropertyAccessors accessors = accessorsMap.computeIfAbsent(propertyName, name -> new PropertyAccessors());
            if (accessorInfo.isGetter()) {
                accessors.getterMethod = method;
                accessors.getter = accessorInfo.accessor();
            } else {
                accessors.setterMethod = method;
                accessors.setter = accessorInfo.accessor();
            }
        }

        // Builds property base for each property info.
        Map<TypeVariable<?>, Type> typeParameterMapping = TypeKit.typeParametersMapping(context.objectType());
        accessorsMap.forEach((propertyName, accessors) -> {
            Method getterMethod = accessors.getterMethod;
            Type propertyType = getterMethod == null ? null :
                findActualType(getterMethod.getGenericReturnType(), typeParameterMapping);
            Method setterMethod = accessors.setterMethod;
            if (propertyType == null) {
                propertyType = findActualType(
                    Fj.asNonnull(setterMethod).getGenericParameterTypes()[0], typeParameterMapping);
            }
            /*
            The property's type is the return type of the getter, or the parameter type of the setter when the property
            has no getter. If the getter and setter types are not equal, the getter's return type is used as the
            property type, while the setter still writes the property.
             */
            Field field = findField(propertyName, rawType);
            context.propertyBaseMap().put(propertyName, new PropertyTypeBase(
                propertyName,
                propertyType,
                accessors.getterMethod,
                accessors.getter,
                accessors.setterMethod,
                accessors.setter,
                field
            ));
        });

        // find all annotations on the type.
        context.annotations().add(introspectAnnotations(rawType, context));

        return true;
    }

    /**
     * Introspects and returns the given method to an accessor info, or {@code null} if the given method is not a data
     * property.
     * <p>
     * By default, this method should be implemented.
     *
     * @param method  the given method
     * @param context the context for introspection
     * @return the accessor info introspected from the given method, or {@code null} if the given method is not a data
     * property
     */
    protected abstract @Nullable AccessorInfo introspectAccessor(
        @Nonnull Method method,
        BeanIntrospector.@Nonnull Context context
    );

    /**
     * Introspects and returns the annotations on the type declaration of the object to be introspected, or empty set if
     * the type has no annotation.
     * <p>
     * By default, this method collects the annotations of the given raw type first, then recursively collects the
     * annotations of its interfaces in declaration order, and finally recursively collects the annotations of its
     * superclass, and returns an {@link AnnotationGroup} containing all the annotations found on those types.
     *
     * @param rawType the raw type of the object to be introspected
     * @param context the context for introspection
     * @return the annotations on the type declaration of the object to be introspected, or empty set if the type has no
     * annotation
     */
    protected @Nonnull AnnotationGroup introspectAnnotations(
        Class<?> rawType,
        BeanIntrospector.@Nonnull Context context
    ) {
        List<AnnotationGroup> annotations = new ArrayList<>();
        searchAnnotations(rawType, annotations);
        return AnnotationGroup.combine(annotations);
    }

    private void searchAnnotations(@Nonnull Class<?> type, @Nonnull List<@Nonnull AnnotationGroup> annotations) {
        AnnotationGroup as = AnnotationGroup.from(type);
        if (!as.isEmpty()) {
            annotations.add(as);
        }
        for (Class<?> anInterface : type.getInterfaces()) {
            searchAnnotations(anInterface, annotations);
        }
        Class<?> superClass = type.getSuperclass();
        if (superClass != null) {
            searchAnnotations(superClass, annotations);
        }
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
    private static final class PropertyTypeBase implements space.sunqian.fj.object.bean.PropertyTypeBase {

        private final @Nonnull String name;
        private final @Nonnull Type type;
        private final @Nullable Field field;
        private final @Nullable Method getterMethod;
        private final @Nullable Invocable getter;
        private final @Nullable Method setterMethod;
        private final @Nullable Invocable setter;

        private PropertyTypeBase(
            @Nonnull String name,
            @Nonnull Type type,
            @Nullable Method getterMethod,
            @Nullable Invocable getter,
            @Nullable Method setterMethod,
            @Nullable Invocable setter,
            @Nullable Field field
        ) {
            this.name = name;
            this.type = type;
            this.getterMethod = getterMethod;
            this.getter = getter;
            this.setterMethod = setterMethod;
            this.setter = setter;
            this.field = field;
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
    }

    private static final class PropertyAccessors {

        private @Nullable Method getterMethod;
        private @Nullable Invocable getter;
        private @Nullable Method setterMethod;
        private @Nullable Invocable setter;
    }
}
