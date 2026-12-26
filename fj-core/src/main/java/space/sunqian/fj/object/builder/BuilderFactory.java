package space.sunqian.fj.object.builder;

import space.sunqian.annotation.CachedResult;
import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.annotation.ThreadSafe;

import java.lang.reflect.Type;

/**
 * This interface represents a factory that creates a builder for a target type and builds the final target object from
 * it.
 * <p>
 * The process has the following stages:
 * <ol>
 *     <li>
 *         Calls {@link #createBuilder()} to create a builder for the target type.
 *     </li>
 *     <li>
 *         Configures the builder elsewhere.
 *     </li>
 *     <li>
 *         Calls {@link #buildTarget(Object)} to build the final object from the given builder, maybe the final object
 *         is the same one as the given builder.
 *     </li>
 * </ol>
 *
 * @author sunqian
 */
@ThreadSafe
public interface BuilderFactory {

    /**
     * Returns a {@link BuilderFactory} for the target type, or {@code null} if the target type is unsupported, using
     * {@link BuilderFactoryResolver#defaultResolver()}.
     * <p>
     * The returned instance may be a previously cached instance.
     *
     * @param target the target type
     * @return a {@link BuilderFactory} for the target type, or {@code null} if the target type is unsupported via
     * {@link BuilderFactoryResolver#defaultResolver()}
     * @throws ObjectBuilderException if an error occurs while resolving the {@link BuilderFactory}
     */
    @CachedResult
    static @Nullable BuilderFactory of(@Nonnull Type target) throws ObjectBuilderException {
        return BuilderFactoryResolver.defaultResolver().resolve(target);
    }

    /**
     * Returns the builder type for the target type.
     *
     * @return the builder type for the target type
     */
    @Nonnull
    Type builderType();

    /**
     * Returns the target type of this {@link BuilderFactory}.
     *
     * @return the target type of this {@link BuilderFactory}
     */
    @Nonnull
    Type targetType();

    /**
     * Creates and returns a builder for the target type.
     *
     * @return a builder for the target type
     * @throws ObjectBuilderException if an error occurs during the creation of the builder
     */
    @Nonnull
    Object createBuilder() throws ObjectBuilderException;

    /**
     * Builds a target object from the given builder, maybe the final object is the same one as the given builder.
     *
     * @param builder the given builder
     * @return a target object from the given builder
     * @throws ObjectBuilderException if an error occurs during the creation of the target object
     */
    @Nonnull
    Object buildTarget(@Nonnull Object builder) throws ObjectBuilderException;
}
