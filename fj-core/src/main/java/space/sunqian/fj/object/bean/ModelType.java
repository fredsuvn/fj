package space.sunqian.fj.object.bean;

import space.sunqian.annotation.Immutable;
import space.sunqian.annotation.Nonnull;
import space.sunqian.fj.Fj;
import space.sunqian.fj.reflect.TypeKit;

import java.lang.reflect.Type;

/**
 * Represents a type description shared by bean types, property types and map types.
 *
 * @author sunqian
 */
@Immutable
public interface ModelType extends Type {

    /**
     * Returns the underlying reflection type described by this {@link ModelType}.
     *
     * @return the underlying reflection type described by this {@link ModelType}
     */
    @Nonnull
    Type genericType();

    /**
     * Returns the raw type of the {@link #genericType()}. The default implementation is:
     * <pre>{@code
     * return Fj.nonnull(TypeKit.toRuntimeClass(genericType()), Object.class);
     * }</pre>
     *
     * @return the raw type of the {@link #genericType()}
     */
    default @Nonnull Class<?> rawType() {
        return Fj.nonnull(TypeKit.toRuntimeClass(genericType()), Object.class);
    }

    /**
     * Returns the type name of this {@link ModelType}. The default implementation is:
     * <pre>{@code
     * return genericType().getTypeName();
     * }</pre>
     *
     * @return the type name of this {@link ModelType}
     */
    @Override
    default @Nonnull String getTypeName() {
        return genericType().getTypeName();
    }
}
