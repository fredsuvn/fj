package space.sunqian.fj.object.bean.handlers;

import space.sunqian.annotation.Immutable;
import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.annotation.ThreadSafe;
import space.sunqian.fj.invoke.Invocable;
import space.sunqian.fj.object.bean.BeanIntrospector;
import space.sunqian.fj.object.bean.PropertyTypeBase;
import space.sunqian.fj.reflect.TypeKit;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.RecordComponent;
import java.lang.reflect.Type;

/**
 * This implementation of {@link BeanIntrospector.Handler} is used to introspect {@code record} classes, and it is
 * automatically loaded if the current JVM version supports {@code record} classes (JDK 16 or higher).
 * <p>
 * Using {@link #getInstance()} method can obtain the same instance.
 *
 * @author sunqian
 */
@ThreadSafe
public class RecordMetaHandler implements BeanIntrospector.Handler {

    private static final @Nonnull RecordMetaHandler INST = new RecordMetaHandler();

    /**
     * Returns an instance of this handler. This method always returns the same instance.
     *
     * @return an instance of this handler
     */
    public static @Nonnull RecordMetaHandler getInstance() {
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
        for (RecordComponent component : components) {
            var componentName = component.getName();
            var componentType = component.getGenericType();
            var getterMethod = component.getAccessor();
            var getterInvocable = Invocable.of(getterMethod);
            Invocable getter = (inst, args) -> getterInvocable.invoke(inst);
            context.propertyBaseMap().put(
                componentName,
                new RecordMetaBase(componentName, componentType, getterMethod, getter)
            );
        }
        return false;
    }

    @Immutable
    private static final class RecordMetaBase implements PropertyTypeBase {

        private final @Nonnull String name;
        private final @Nonnull Type type;
        private final @Nonnull Method getterMethod;
        private final @Nonnull Invocable getter;

        private RecordMetaBase(
            @Nonnull String name,
            @Nonnull Type type,
            @Nonnull Method getterMethod,
            @Nonnull Invocable getter
        ) {
            this.name = name;
            this.type = type;
            this.getterMethod = getterMethod;
            this.getter = getter;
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
    }
}
