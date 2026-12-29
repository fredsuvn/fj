package space.sunqian.fj.object.bean.introspectors;

import space.sunqian.annotation.Immutable;
import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.annotation.ThreadSafe;
import space.sunqian.fj.Fj;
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

import java.lang.annotation.Annotation;
import java.lang.reflect.AnnotatedElement;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.RecordComponent;
import java.lang.reflect.Type;
import java.lang.reflect.TypeVariable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * This implementation of {@link BeanIntrospector} is used to introspect {@code record} classes, and it is automatically
 * loaded if the current JVM version supports {@code record} classes (JDK 16 or higher).
 * <p>
 * The {@link #getInstance()} method returns the same instance.
 *
 * @author sunqian
 */
@ThreadSafe
public class CommonRecordIntrospector implements BeanIntrospector {

    private static final @Nonnull CommonRecordIntrospector INST = new CommonRecordIntrospector();

    /**
     * Returns the same instance of this introspector.
     *
     * @return the same instance of this introspector
     */
    public static @Nonnull CommonRecordIntrospector getInstance() {
        return INST;
    }

    @Override
    public @Nullable BeanType introspect(@Nonnull Type type) throws BeanException {
        Class<?> rawClass = TypeKit.getRawClass(type);
        if (rawClass == null) {
            return null;
        }
        RecordComponent[] components = rawClass.getRecordComponents();
        if (components == null) {
            return null;
        }
        return Fj.uncheck(() -> introspect0(type, rawClass, components), BeanException::new);
    }

    private @Nonnull BeanType introspect0(
        @Nonnull Type type,
        @Nonnull Class<?> rawClass,
        @Nonnull RecordComponent @Nonnull [] components
    ) throws Exception {
        BeanTypeBuilder builder = BeanTypeBuilder.of(type);
        builder.annotations(BeanAnnotationBack.typeAnnotations(rawClass));
        Map<TypeVariable<?>, Type> typeParameterMapping = TypeKit.typeParametersMapping(type);
        Map<String, Integer> indexes = new LinkedHashMap<>();
        Class<?>[] parameterTypes = new Class<?>[components.length];
        Object[] defaultValues = new Object[components.length];
        for (int i = 0; i < components.length; i++) {
            RecordComponent component = components[i];
            String componentName = component.getName();
            Type componentType = AbstractBeanIntrospector.resolveType(
                component.getGenericType(), typeParameterMapping
            );
            indexes.put(componentName, i);
            parameterTypes[i] = component.getType();
            defaultValues[i] = defaultValue(component.getType());
            Method getterMethod = component.getAccessor();
            Invocable getter = Invocable.of(getterMethod);
            builder.property(new RecordComponentInfo(
                componentName,
                componentType,
                getterMethod,
                getter,
                recordAnnotations(component)
            ));
        }
        Constructor<?> constructor = rawClass.getDeclaredConstructor(parameterTypes);
        constructor.setAccessible(true);
        Invocable constructorInvoker = Invocable.of(constructor);
        Map<String, Integer> immutableIndexes = Collections.unmodifiableMap(indexes);
        builder.builder(() -> new RecordBeanBuilder(constructorInvoker, immutableIndexes, defaultValues));
        return builder.build(this);
    }

    private static @Nullable Object defaultValue(@Nonnull Class<?> type) {
        if (!type.isPrimitive()) {
            return null;
        }
        if (type == boolean.class) {
            return false;
        }
        if (type == byte.class) {
            return (byte) 0;
        }
        if (type == short.class) {
            return (short) 0;
        }
        if (type == char.class) {
            return '\0';
        }
        if (type == int.class) {
            return 0;
        }
        if (type == long.class) {
            return 0L;
        }
        if (type == float.class) {
            return 0F;
        }
        return 0D;
    }

    private static @Nonnull List<@Nonnull AnnotationEntry<?>> recordAnnotations(@Nonnull RecordComponent component) {
        List<AnnotationEntry<?>> entries = new ArrayList<>();
        Set<Annotation> visited = new HashSet<>();
        addRecordAnnotations(component, component, entries, visited);
        addRecordAnnotations(component.getAnnotatedType(), component, entries, visited);
        addRecordAnnotations(component.getAccessor(), component, entries, visited);
        Field field = Fj.uncheck(
            () -> component.getDeclaringRecord().getDeclaredField(component.getName()),
            BeanException::new
        );
        addRecordAnnotations(field, component, entries, visited);
        return entries.isEmpty() ? Collections.emptyList() : Collections.unmodifiableList(entries);
    }

    private static void addRecordAnnotations(
        @Nonnull AnnotatedElement source,
        @Nonnull RecordComponent component,
        @Nonnull List<AnnotationEntry<?>> entries,
        @Nonnull Set<Annotation> visited
    ) {
        for (AnnotationEntry<?> entry : AnnotationEntry.from(source)) {
            if (visited.add(entry.annotation())) {
                entries.add(AnnotationEntry.of(entry.annotation(), component));
            }
        }
    }

    @Immutable
    private static final class RecordComponentInfo implements PropertyTypeInfo {

        private final @Nonnull String name;
        private final @Nonnull Type type;
        private final @Nonnull Method getterMethod;
        private final @Nonnull Invocable getter;
        private final @Nonnull List<@Nonnull AnnotationEntry<?>> annotations;

        private RecordComponentInfo(
            @Nonnull String name,
            @Nonnull Type type,
            @Nonnull Method getterMethod,
            @Nonnull Invocable getter,
            @Nonnull List<@Nonnull AnnotationEntry<?>> annotations
        ) {
            this.name = name;
            this.type = type;
            this.getterMethod = getterMethod;
            this.getter = getter;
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
            return null;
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
            return null;
        }

        @Override
        public @Nonnull @Immutable List<@Nonnull AnnotationEntry<?>> annotations() {
            return annotations;
        }
    }

    private static final class RecordBeanBuilder implements BeanBuilder {

        private final @Nonnull Invocable constructor;
        private final @Nonnull Map<@Nonnull String, @Nonnull Integer> indexes;
        private final @Nullable Object @Nonnull [] args;

        private RecordBeanBuilder(
            @Nonnull Invocable constructor,
            @Nonnull Map<@Nonnull String, @Nonnull Integer> indexes,
            @Nullable Object @Nonnull [] defaultValues
        ) {
            this.constructor = constructor;
            this.indexes = indexes;
            this.args = defaultValues.clone();
        }

        @Override
        public boolean isWritable(@Nonnull String propertyName) {
            return indexes.containsKey(propertyName);
        }

        @Override
        public void set(@Nonnull String propertyName, @Nullable Object value) throws BuilderException {
            Integer index = indexes.get(propertyName);
            if (index == null) {
                throw new BuilderException("The property is not writable: " + propertyName + ".");
            }
            args[index] = value;
        }

        @Override
        public @Nonnull Object build() throws BuilderException {
            return Fj.uncheck(() -> constructor.invoke(null, args), BuilderException::new);
        }
    }
}
