package space.sunqian.fj.base;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.annotation.Internal;
import space.sunqian.fj.Fj;
import space.sunqian.fj.base.exception.UnknownTypeException;
import space.sunqian.fj.base.lang.EnumKit;
import space.sunqian.fj.base.system.JvmKit;
import space.sunqian.fj.reflect.ClassKit;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;

/**
 * Loader for various implementations of this lib.
 *
 * @author sunqian
 */
public final class FjLoader {

    /**
     * This method is used to load the corresponding version of service implementation based on the currently running
     * JVM platform for this lib.
     * <p>
     * This is a lib-internal method.
     *
     * @param serviceClass the service class
     * @param versions     the JDK feature versions that have a dedicated implementation
     * @param <T>          the service type
     * @return the corresponding version of service implementation
     */
    public static <T> @Nonnull T loadImplByJvm(
        @Nonnull Class<T> serviceClass, int @Nonnull ... versions
    ) throws UnknownTypeException {
        return loadImplByJvm(serviceClass, serviceClass, versions);
    }

    /**
     * Loads the implementation named after the given anchor class and checks it against the given service class.
     * <p>
     * This is a lib-internal method. It serves the case where the implementations are not named after their service
     * interface but after a class that represents it.
     *
     * @param anchorClass  the class whose name the implementation names are derived from
     * @param serviceClass the service class the implementation must be an instance of
     * @param versions     the JDK feature versions that have a dedicated implementation
     * @param <T>          the service type
     * @return the corresponding version of service implementation
     */
    public static <T> @Nonnull T loadImplByJvm(
        @Nonnull Class<?> anchorClass, @Nonnull Class<T> serviceClass, int @Nonnull ... versions
    ) throws UnknownTypeException {
        List<@Nonnull String> classNames = implClassNames(anchorClass, JvmKit.javaMajorVersion(), versions);
        for (String className : classNames) {
            T impl = loadImpl(serviceClass, className);
            if (impl != null) {
                return impl;
            }
        }
        throw new UnknownTypeException(String.join(", ", classNames));
    }

    /**
     * Returns the highest version in the given list that the given JVM can run, or {@code 8} when none applies.
     * <p>
     * This is a lib-internal method.
     *
     * @param majorVersion the major version of the running JVM
     * @param versions     the JDK feature versions that have a dedicated implementation
     * @return the selected version, {@code 8} for the unsuffixed implementation
     */
    @Internal
    public static int selectVersion(int majorVersion, int @Nonnull ... versions) {
        int selected = 8;
        for (int version : versions) {
            if (version > 8 && version <= majorVersion && version > selected) {
                selected = version;
            }
        }
        return selected;
    }

    private static <T> @Nonnull List<@Nonnull String> implClassNames(
        @Nonnull Class<?> anchorClass, int majorVersion, int @Nonnull ... versions
    ) {
        List<Integer> applicable = new ArrayList<>(versions.length);
        for (int version : versions) {
            if (version > 8 && version <= majorVersion) {
                applicable.add(version);
            }
        }
        Collections.sort(applicable, Collections.reverseOrder());
        List<String> classNames = new ArrayList<>(applicable.size() + 1);
        for (int version : applicable) {
            classNames.add(anchorClass.getName() + "ImplByJ" + version);
        }
        classNames.add(anchorClass.getName() + "Impl");
        return classNames;
    }

    private static <T> @Nullable T loadImpl(@Nonnull Class<T> serviceClass, @Nonnull String className) {
        Class<?> cls = ClassKit.classForName(className);
        if (cls == null) {
            return null;
        }
        Enum<?> enumObj = EnumKit.findEnum(Fj.as(cls), "INST");
        if (enumObj == null || !serviceClass.isInstance(enumObj)) {
            return null;
        }
        return serviceClass.cast(enumObj);
    }

    /**
     * This method is used to load a class that depends on another class. May return {@code null} if the dependent class
     * is not found.
     * <p>
     * This is a lib-internal method.
     *
     * @param className          the name of the class that needs to be loaded
     * @param dependentClassName the name of the dependent class
     * @return the loaded class, or {@code null} if the dependent class is not found
     */
    public static @Nullable Class<?> loadClassByDependent(
        @Nonnull String className, @Nonnull String dependentClassName
    ) {
        Class<?> dependentClass = ClassKit.classForName(dependentClassName);
        if (dependentClass == null) {
            return null;
        }
        return ClassKit.classForName(className);
    }

    /**
     * This method is used to load an instance from the supplier that depends on another class. May return {@code null}
     * if the dependent class is not found or failed to load.
     * <p>
     * This is a lib-internal method.
     *
     * @param supplier           the supplier that provides the instance that needs to be loaded
     * @param dependentClassName the name of the dependent class
     * @return the loaded instance, or {@code null} if the dependent class is not found or failed to load
     */
    public static <T> @Nullable T supplyByDependent(
        @Nonnull Supplier<T> supplier, @Nonnull String dependentClassName
    ) {
        try {
            Class<?> dependentClass = ClassKit.classForName(dependentClassName);
            if (dependentClass == null) {
                return null;
            }
            return supplier.get();
        } catch (Throwable e) {
            return null;
        }
    }

    /**
     * This method is used to load the given objects. If the object is {@link Class}, loads it to an instance, else
     * loads the object itself. The {@code null} elements and {@code null} instanced (if loading fails) will be
     * ignored.
     * <p>
     * This is a lib-internal method.
     *
     * @param classesOrInstances the objects array that need to be loaded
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
