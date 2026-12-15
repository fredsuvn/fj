package space.sunqian.fj.object.bean;

import space.sunqian.annotation.Immutable;
import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.fj.Fj;
import space.sunqian.fj.invoke.Invocable;
import space.sunqian.fj.reflect.TypeKit;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Type;

/**
 * This interface provides the base info for {@link PropertyType}, typically used in the introspection process of
 * {@link BeanType}.
 *
 * @author sunqian
 */
@Immutable
public interface PropertyTypeBase {

    /**
     * Returns the name of this property.
     *
     * @return the name of this property
     */
    @Nonnull
    String name();

    /**
     * Returns the type of this property.
     *
     * @return the type of this property
     */
    @Nonnull
    Type genericType();

    /**
     * Returns the raw type of this property. The default implementation is:
     * <pre>{@code
     * return Kit.nonnull(TypeKit.getRawClass(genericType()), Object.class);
     * }</pre>
     *
     * @return the raw type of this property
     */
    default @Nonnull Class<?> rawType() {
        return Fj.nonnull(TypeKit.getRawClass(genericType()), Object.class);
    }

    /**
     * Returns the method backing the {@link #getter()}, or {@code null} if it doesn't have a getter.
     *
     * @return the method backing the {@link #getter()}, or {@code null} if it doesn't have a getter
     */
    @Nullable
    Method getterMethod();

    /**
     * Returns the method backing the {@link #setter()}, or {@code null} if it doesn't have a setter.
     *
     * @return the method backing the {@link #setter()}, or {@code null} if it doesn't have a setter
     */
    @Nullable
    Method setterMethod();

    /**
     * Returns the field backing this property, or {@code null} if it doesn't exist.
     *
     * @return the field backing this property, or {@code null} if it doesn't exist
     */
    @Nullable
    Field field();

    /**
     * Returns an invocable getter to read the value of this property, or {@code null} if it doesn't have a getter.
     *
     * @return an invocable getter to read the value of this property, or {@code null} if it doesn't have a getter
     */
    @Nullable
    Invocable getter();

    /**
     * Returns an invocable setter to write the value of this property, or {@code null} if it doesn't have a setter.
     *
     * @return an invocable setter to write the value of this property, or {@code null} if it doesn't have a setter
     */
    @Nullable
    Invocable setter();
}
