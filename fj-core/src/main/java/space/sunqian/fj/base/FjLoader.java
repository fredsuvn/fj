package space.sunqian.fj.base;

import space.sunqian.annotation.Internal;
import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.fj.Fj;
import space.sunqian.fj.base.exception.UnknownTypeException;
import space.sunqian.fj.base.lang.EnumKit;
import space.sunqian.fj.base.system.JvmKit;
import space.sunqian.fj.reflect.ClassKit;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Loader for implementations of this library.
 *
 * @author sunqian
 */
@Internal
public final class FjLoader {

    private static final int BASE_VERSION = 8;

    /**
     * Loads the implementation of the service for the running JVM.
     * <p>
     * Selects the highest listed version that is not greater than the current JDK feature version, or the unsuffixed
     * implementation when none applies. Only the selected implementation is loaded; failure to load it does not fall
     * back to an older version.
     * <p>
     * This is a lib-internal method.
     *
     * @param serviceClass the service class
     * @param versions     the JDK feature versions that have a dedicated implementation
     * @param <T>          the service type
     * @return the selected implementation
     * @throws UnknownTypeException if the selected implementation cannot be loaded or is not a valid implementation
     */
    public static <T> @Nonnull T loadImpl(
        @Nonnull Class<T> serviceClass, int @Nonnull ... versions
    ) throws UnknownTypeException {
        int selectedVersion = selectVersion(JvmKit.javaMajorVersion(), versions);
        String className = serviceClass.getName()
            + (selectedVersion == BASE_VERSION ? "Impl" : "ImplByJ" + selectedVersion);
        T impl = loadEnumInstance(serviceClass, className);
        if (impl == null) {
            throw new UnknownTypeException(className);
        }
        return impl;
    }

    private static int selectVersion(int majorVersion, int @Nonnull ... versions) {
        int selectedVersion = BASE_VERSION;
        for (int version : versions) {
            if (version > selectedVersion && version <= majorVersion) {
                selectedVersion = version;
            }
        }
        return selectedVersion;
    }

    private static <T> @Nullable T loadEnumInstance(@Nonnull Class<T> serviceClass, @Nonnull String className) {
        Class<?> cls = ClassKit.classForName(className);
        if (cls == null) {
            return null;
        }
        Enum<?> enumObj = EnumKit.findEnum(Fj.as(cls), "INST");
        if (!serviceClass.isInstance(enumObj)) {
            return null;
        }
        return serviceClass.cast(enumObj);
    }

    /**
     * Loads a class only if its dependency class can be loaded. Returns {@code null} if the dependency or the class
     * cannot be loaded.
     * <p>
     * This is a lib-internal method.
     *
     * @param className           the name of the class that needs to be loaded
     * @param dependencyClassName the name of the class the loaded class depends on
     * @return the loaded class, or {@code null} if the dependency or the class cannot be loaded
     */
    public static @Nullable Class<?> tryLoadClass(
        @Nonnull String className, @Nonnull String dependencyClassName
    ) {
        if (ClassKit.classForName(dependencyClassName) == null) {
            return null;
        }
        return ClassKit.classForName(className);
    }

    /**
     * Loads a class only if the running JDK satisfies the minimum JDK feature version. Returns {@code null} if the
     * running JDK is too old or the class cannot be loaded.
     * <p>
     * This is a lib-internal method.
     *
     * @param className         the name of the class that needs to be loaded
     * @param minimumJdkVersion the minimum JDK feature version required by the class
     * @return the loaded class, or {@code null} if the running JDK is too old or the class cannot be loaded
     */
    public static @Nullable Class<?> tryLoadClass(
        @Nonnull String className, int minimumJdkVersion
    ) {
        if (JvmKit.javaMajorVersion() < minimumJdkVersion) {
            return null;
        }
        return ClassKit.classForName(className);
    }

    /**
     * This method is used to load the given objects. If the object is {@link Class}, loads it to an instance, else
     * loads the object itself. The {@code null} elements and {@code null} instances (when loading fails) will be
     * ignored.
     * <p>
     * This is a lib-internal method.
     *
     * @param classesOrInstances the array of classes or instances to load
     * @param <T>                the type of the instances
     * @return the instances
     */
    public static <T> @Nonnull List<@Nonnull T> loadInstances(@Nullable Object @Nonnull ... classesOrInstances) {
        ArrayList<T> list = new ArrayList<>(classesOrInstances.length);
        for (Object obj : classesOrInstances) {
            if (obj == null) {
                continue;
            }
            if (obj instanceof Class<?>) {
                @SuppressWarnings("PatternVariableCanBeUsed")
                Class<?> cls = (Class<?>) obj;
                Object o = ClassKit.newInstance(cls);
                if (o != null) {
                    list.add(Fj.as(o));
                }
            } else {
                list.add(Fj.as(obj));
            }
        }
        list.trimToSize();
        return Collections.unmodifiableList(list);
    }

    private FjLoader() {
    }
}
