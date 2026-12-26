package space.sunqian.fj.object.bean.steps;

import space.sunqian.annotation.Immutable;
import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.annotation.ThreadSafe;
import space.sunqian.fj.Fj;
import space.sunqian.fj.invoke.Invocable;
import space.sunqian.fj.object.bean.BeanException;
import space.sunqian.fj.object.bean.BeanIntrospector;
import space.sunqian.fj.object.bean.PropertyTypeInfo;
import space.sunqian.fj.reflect.AnnotationEntry;
import space.sunqian.fj.reflect.TypeKit;

import java.lang.annotation.Annotation;
import java.lang.reflect.AnnotatedElement;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.RecordComponent;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * This implementation of {@link BeanIntrospector.Step} is used to introspect {@code record} classes, and it is
 * automatically loaded if the current JVM version supports {@code record} classes (JDK 16 or higher).
 * <p>
 * Using {@link #getInstance()} method can obtain the same instance.
 *
 * @author sunqian
 */
@ThreadSafe
public class CommonRecordStep implements BeanIntrospector.Step {

    private static final @Nonnull CommonRecordStep INST = new CommonRecordStep();

    /**
     * Returns the same instance of this step.
     *
     * @return the same instance of this step
     */
    public static @Nonnull CommonRecordStep getInstance() {
        return INST;
    }

    @Override
    public boolean introspect(BeanIntrospector.@Nonnull Context context) throws Exception {
        var type = context.objectType();
        var rawClass = TypeKit.getRawClass(type);
        if (rawClass == null) {
            return true;
        }
        var components = rawClass.getRecordComponents();
        if (components == null) {
            return true;
        }
        context.annotations().addAll(BeanAnnotationBack.typeAnnotations(rawClass));
        for (RecordComponent component : components) {
            var componentName = component.getName();
            var componentType = component.getGenericType();
            var getterMethod = component.getAccessor();
            var getterInvocable = Invocable.of(getterMethod);
            Invocable getter = (inst, args) -> getterInvocable.invoke(inst);
            context.propertyTypeInfoMap().put(
                componentName,
                new RecordComponentInfo(
                    componentName,
                    componentType,
                    getterMethod,
                    getter,
                    recordAnnotations(component)
                )
            );
        }
        return false;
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
        public @Nonnull Method getterMethod() {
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
}
