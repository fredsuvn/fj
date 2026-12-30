package space.sunqian.fj.collect.generators;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.fj.Fj;
import space.sunqian.fj.collect.CollectionException;

import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;

final class GeneratorHelper {

    static <T> @Nullable T instantiate(
        @Nonnull Class<?> rawClass,
        @Nonnull Class<T> baseType,
        int initialCapacity,
        @Nonnull CapacityMode capacityMode
    ) throws CollectionException {
        if (!baseType.isAssignableFrom(rawClass)
            || rawClass.isInterface()
            || Modifier.isAbstract(rawClass.getModifiers())
            || !Modifier.isPublic(rawClass.getModifiers())) {
            return null;
        }
        Constructor<?> constructor = findConstructor(rawClass, capacityMode);
        if (constructor == null) {
            return null;
        }
        try {
            Object instance = constructor.getParameterCount() == 0
                ? constructor.newInstance() : constructor.newInstance(initialCapacity);
            return Fj.as(instance);
        } catch (ReflectiveOperationException e) {
            throw new CollectionException("Failed to instantiate " + rawClass.getName(), e);
        }
    }

    private static @Nullable Constructor<?> findConstructor(
        @Nonnull Class<?> rawClass, @Nonnull CapacityMode capacityMode
    ) {
        if (capacityMode == CapacityMode.INT_CONSTRUCTOR) {
            try {
                return rawClass.getConstructor(int.class);
            } catch (NoSuchMethodException ignored) {
                // fallback to the no-argument constructor
            }
        }
        try {
            return rawClass.getConstructor();
        } catch (NoSuchMethodException e) {
            return null;
        }
    }

    private GeneratorHelper() {
    }
}
