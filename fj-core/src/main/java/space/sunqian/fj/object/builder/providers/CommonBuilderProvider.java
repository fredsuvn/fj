package space.sunqian.fj.object.builder.providers;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.annotation.ThreadSafe;
import space.sunqian.fj.invoke.Invocable;
import space.sunqian.fj.object.builder.BuilderFactory;
import space.sunqian.fj.object.builder.BuilderProvider;
import space.sunqian.fj.object.builder.BuilderException;
import space.sunqian.fj.reflect.TypeKit;

import java.lang.reflect.Constructor;
import java.lang.reflect.Type;

/**
 * This is the common implementation of {@link BuilderProvider}. The {@link BuilderFactory} returned by this
 * provider uses the public no-arg constructor of the target class to create the builder instance, and returns the
 * builder instance itself as the final target object.
 * <p>
 * The {@link #getInstance()} method returns the same instance of this provider.
 *
 * @author sunqian
 */
@ThreadSafe
public class CommonBuilderProvider implements BuilderProvider {

    private static final @Nonnull CommonBuilderProvider INST = new CommonBuilderProvider();

    /**
     * Returns the same instance of this provider.
     *
     * @return the same instance of this provider
     */
    public static @Nonnull CommonBuilderProvider getInstance() {
        return INST;
    }

    @Override
    public @Nullable BuilderFactory getFactory(@Nonnull Type target) throws BuilderException {
        Class<?> rawTarget = TypeKit.getRawClass(target);
        if (rawTarget == null) {
            return null;
        }
        Invocable invocable = getInvocable(rawTarget);
        if (invocable == null) {
            return null;
        }
        return new CommonBuilderFactory(target, invocable);
    }

    private @Nullable Invocable getInvocable(@Nonnull Class<?> rawTarget) {
        try {
            Constructor<?> cst = rawTarget.getConstructor();
            return Invocable.of(cst);
        } catch (NoSuchMethodException e) {
            return null;
        }
    }

    @ThreadSafe
    private static final class CommonBuilderFactory implements BuilderFactory {

        private final @Nonnull Type targetType;
        private final @Nonnull Invocable invocable;

        private CommonBuilderFactory(
            @Nonnull Type targetType,
            @Nonnull Invocable invocable
        ) {
            this.targetType = targetType;
            this.invocable = invocable;
        }

        @Override
        public @Nonnull Type builderType() {
            return targetType;
        }

        @Override
        public @Nonnull Type targetType() {
            return targetType;
        }

        @Override
        public @Nonnull Object createBuilder() throws BuilderException {
            try {
                return invocable.invoke(null);
            } catch (Exception e) {
                throw new BuilderException(e);
            }
        }

        @Override
        public @Nonnull Object buildTarget(@Nonnull Object builder) throws BuilderException {
            return builder;
        }
    }
}
