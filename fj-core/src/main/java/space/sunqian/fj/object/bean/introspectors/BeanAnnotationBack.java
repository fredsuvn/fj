package space.sunqian.fj.object.bean.introspectors;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.fj.reflect.AnnotationEntry;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

final class BeanAnnotationBack {

    static @Nonnull List<@Nonnull AnnotationEntry<?>> typeAnnotations(@Nonnull Class<?> rawType) {
        List<AnnotationEntry<?>> entries = new ArrayList<>();
        Set<Class<?>> visited = new HashSet<>();
        for (Class<?> type = rawType; type != null && type != Object.class; type = type.getSuperclass()) {
            visited.add(type);
            entries.addAll(AnnotationEntry.from(type));
        }
        for (Class<?> type = rawType; type != null && type != Object.class; type = type.getSuperclass()) {
            collectInterfaceAnnotations(type.getInterfaces(), entries, visited);
        }
        return entries.isEmpty() ? Collections.emptyList() : Collections.unmodifiableList(entries);
    }

    private static void collectInterfaceAnnotations(
        Class<?> @Nonnull [] interfaces,
        @Nonnull List<AnnotationEntry<?>> entries,
        @Nonnull Set<Class<?>> visited
    ) {
        for (Class<?> anInterface : interfaces) {
            if (!visited.add(anInterface)) {
                continue;
            }
            entries.addAll(AnnotationEntry.from(anInterface));
            collectInterfaceAnnotations(anInterface.getInterfaces(), entries, visited);
        }
    }

    static @Nonnull List<@Nonnull AnnotationEntry<?>> propertyAnnotations(
        @Nonnull Class<?> rawType,
        @Nullable Method getter,
        @Nullable Method setter,
        @Nullable Field field
    ) {
        List<AnnotationEntry<?>> entries = new ArrayList<>();
        if (getter != null) {
            collectMethodAnnotations(rawType, getter, entries);
        }
        if (setter != null) {
            collectMethodAnnotations(rawType, setter, entries);
        }
        if (field != null) {
            entries.addAll(AnnotationEntry.from(field));
        }
        return entries.isEmpty() ? Collections.emptyList() : Collections.unmodifiableList(entries);
    }

    private static void collectMethodAnnotations(
        @Nonnull Class<?> rawType,
        @Nonnull Method effectiveMethod,
        @Nonnull List<AnnotationEntry<?>> entries
    ) {
        entries.addAll(AnnotationEntry.from(effectiveMethod));
        for (Class<?> type = rawType; type != null && type != Object.class; type = type.getSuperclass()) {
            for (Method candidate : type.getDeclaredMethods()) {
                if (isOverriddenMethod(candidate, effectiveMethod)) {
                    entries.addAll(AnnotationEntry.from(candidate));
                }
            }
        }
        Set<Class<?>> visited = new HashSet<>();
        for (Class<?> type = rawType; type != null && type != Object.class; type = type.getSuperclass()) {
            collectInterfaceMethodAnnotations(type.getInterfaces(), effectiveMethod, entries, visited);
        }
    }

    private static void collectInterfaceMethodAnnotations(
        Class<?> @Nonnull [] interfaces,
        @Nonnull Method effectiveMethod,
        @Nonnull List<AnnotationEntry<?>> entries,
        @Nonnull Set<Class<?>> visited
    ) {
        for (Class<?> anInterface : interfaces) {
            if (!visited.add(anInterface)) {
                continue;
            }
            for (Method candidate : anInterface.getDeclaredMethods()) {
                if (isOverriddenMethod(candidate, effectiveMethod)) {
                    entries.addAll(AnnotationEntry.from(candidate));
                }
            }
            collectInterfaceMethodAnnotations(anInterface.getInterfaces(), effectiveMethod, entries, visited);
        }
    }

    private static boolean isOverriddenMethod(@Nonnull Method candidate, @Nonnull Method effectiveMethod) {
        if (candidate.isSynthetic()) {
            return false;
        }
        if (candidate.getDeclaringClass().equals(effectiveMethod.getDeclaringClass())
            && candidate.getName().equals(effectiveMethod.getName())
            && Arrays.equals(candidate.getParameterTypes(), effectiveMethod.getParameterTypes())) {
            return false;
        }
        int modifiers = candidate.getModifiers();
        if (Modifier.isStatic(modifiers) || Modifier.isPrivate(modifiers)) {
            return false;
        }
        return candidate.getName().equals(effectiveMethod.getName())
            && Arrays.equals(candidate.getParameterTypes(), effectiveMethod.getParameterTypes());
    }

    static @Nullable Field findField(@Nonnull String name, @Nonnull Class<?> type) {
        for (Class<?> current = type; current != null; current = current.getSuperclass()) {
            try {
                Field field = current.getDeclaredField(name);
                int modifiers = field.getModifiers();
                if (!Modifier.isStatic(modifiers) && !field.isSynthetic()) {
                    return field;
                }
            } catch (NoSuchFieldException ignored) {
                // Continue searching in the superclass.
            }
        }
        return null;
    }

    private BeanAnnotationBack() {
    }
}
