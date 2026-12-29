package space.sunqian.fj.object.bean.introspectors;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.annotation.ThreadSafe;
import space.sunqian.fj.invoke.Invocable;
import space.sunqian.fj.object.bean.BeanIntrospector;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Type;
import java.util.Objects;

/**
 * This is a common implementation of {@link BeanIntrospector} which basically follows the <a
 * href="https://www.oracle.com/java/technologies/javase/javabeans-spec.html">JavaBeans</a> style, inheriting from
 * {@link AbstractBeanIntrospector} and overriding the
 * {@link AbstractBeanIntrospector#introspectAccessor(Method, Type)} method.
 * <p>
 * This implementation resolves {@code getXxx} or {@code isXxx} methods as getters, and {@code setXxx} methods as
 * setters, according to lower camel case naming conventions. Static methods are ignored. It is the last fallback of
 * {@link BeanIntrospector#defaultIntrospector()}.
 * <p>
 * The {@link #getInstance()} method returns the same instance of this introspector.
 *
 * @author sunqian
 */
@ThreadSafe
public class CommonBeanIntrospector extends AbstractBeanIntrospector {

    private static final @Nonnull CommonBeanIntrospector INST = new CommonBeanIntrospector();

    /**
     * Returns the same instance of this introspector.
     *
     * @return the same instance of this introspector
     */
    public static @Nonnull CommonBeanIntrospector getInstance() {
        return INST;
    }

    @Override
    protected @Nullable AccessorInfo introspectAccessor(
        @Nonnull Method method,
        @Nonnull Type type
    ) {
        if (Modifier.isStatic(method.getModifiers())) {
            return null;
        }
        int parameterCount = method.getParameterCount();
        switch (parameterCount) {
            case 0: // maybe getter
                return tryGetter(method);
            case 1: // maybe setter
                return trySetter(method);
        }
        return null;
    }

    private @Nullable AccessorInfo tryGetter(@Nonnull Method method) {
        Class<?> returnType = method.getReturnType();
        if (Objects.equals(returnType, void.class)) {
            return null;
        }
        String propertyName = propertyNameFromGetter(method);
        if (propertyName == null) {
            return null;
        }
        return new AccessorInfoImpl(propertyName, Invocable.of(method), true);
    }

    private @Nullable String propertyNameFromGetter(@Nonnull Method method) {
        // getter's name should be getXxx or isXxx
        String methodName = method.getName();
        String propertyName = propertyNameFromAccessor(methodName, "get");
        return propertyName != null ? propertyName : propertyNameFromAccessor(methodName, "is");
    }

    private @Nullable AccessorInfo trySetter(@Nonnull Method method) {
        String propertyName = propertyNameFromSetter(method);
        if (propertyName == null) {
            return null;
        }
        return new AccessorInfoImpl(propertyName, Invocable.of(method), false);
    }

    private @Nullable String propertyNameFromSetter(@Nonnull Method method) {
        // setter's name should be setXxx
        return propertyNameFromAccessor(method.getName(), "set");
    }

    private @Nullable String propertyNameFromAccessor(@Nonnull String methodName, @Nonnull String prefix) {
        int prefixLength = prefix.length();
        if (methodName.length() <= prefixLength || !methodName.startsWith(prefix)) {
            return null;
        }
        if (!Character.isUpperCase(methodName.charAt(prefixLength))) {
            return null;
        }
        if (methodName.length() == prefixLength + 1) {
            return String.valueOf(Character.toLowerCase(methodName.charAt(prefixLength)));
        }
        if (Character.isUpperCase(methodName.charAt(prefixLength + 1))) {
            return methodName.substring(prefixLength);
        }
        return Character.toLowerCase(methodName.charAt(prefixLength))
            + methodName.substring(prefixLength + 1);
    }

    private static final class AccessorInfoImpl implements AccessorInfo {

        private final @Nonnull String name;
        private final @Nonnull Invocable accessor;
        private final boolean isGetter;

        private AccessorInfoImpl(@Nonnull String name, @Nonnull Invocable accessor, boolean isGetter) {
            this.name = name;
            this.accessor = accessor;
            this.isGetter = isGetter;
        }

        @Override
        public @Nonnull String propertyName() {
            return name;
        }

        @Override
        public @Nonnull Invocable accessor() {
            return accessor;
        }

        @Override
        public boolean isGetter() {
            return isGetter;
        }
    }
}
