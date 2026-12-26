package space.sunqian.fj.object.builder.resolvers;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.annotation.ThreadSafe;
import space.sunqian.fj.invoke.Invocable;
import space.sunqian.fj.object.builder.BuilderFactory;
import space.sunqian.fj.object.builder.BuilderFactoryResolver;
import space.sunqian.fj.object.builder.ObjectBuilderException;
import space.sunqian.fj.reflect.TypeKit;

import java.lang.reflect.Constructor;
import java.lang.reflect.Type;

/**
 * This is the common implementation of {@link BuilderFactoryResolver}. The {@link BuilderFactory} returned by this
 * resolver uses the public no-arg constructor of the target class to create the builder instance, and returns the
 * builder instance itself as the final target object.
 * <p>
 * The {@link #getInstance()} method returns the same instance of this resolver.
 *
 * @author sunqian
 */
@ThreadSafe
public class CommonBuilderFactoryResolver implements BuilderFactoryResolver {

    private static final @Nonnull CommonBuilderFactoryResolver INST = new CommonBuilderFactoryResolver();

    /**
     * Returns the same instance of this resolver.
     *
     * @return the same instance of this resolver
     */
    public static @Nonnull CommonBuilderFactoryResolver getInstance() {
        return INST;
    }

    @Override
    public @Nullable BuilderFactory resolve(@Nonnull Type target) throws ObjectBuilderException {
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
        public @Nonnull Object createBuilder() throws ObjectBuilderException {
            try {
                return invocable.invoke(null);
            } catch (Exception e) {
                throw new ObjectBuilderException(e);
            }
        }

        @Override
        public @Nonnull Object buildTarget(@Nonnull Object builder) throws ObjectBuilderException {
            return builder;
        }
    }
}
