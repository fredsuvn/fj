package space.sunqian.fj.object.bean;

import space.sunqian.annotation.CachedResult;
import space.sunqian.annotation.Immutable;
import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.fj.Fj;
import space.sunqian.fj.reflect.TypeKit;

import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.Map;

/**
 * This interface represents the meta info of a {@link Map}: it provides the key type and the value type of the map, and
 * is created by {@link #of(Type)}.
 * <p>
 * A {@link MapType} has two property types: the key type named {@code key} and the value type named {@code value}.
 * <p>
 * Two {@link MapType}s are considered equal if, and only if their {@link #genericType()}s are equal.
 *
 * @author sunqian
 */
@Immutable
public interface MapType {

    /**
     * Returns the {@link MapType} for the given type.
     *
     * @param type the given type, must be a {@link Map} type
     * @return the {@link MapType} for the given type
     * @throws BeanException if the given type is not a {@link Map} type
     */
    @CachedResult
    static @Nonnull MapType of(@Nonnull Type type) throws BeanException {
        return MapTypeBack.of(type);
    }

    /**
     * Returns the type described by this {@link MapType}, typically an instance of {@link Class} or
     * {@link ParameterizedType}.
     *
     * @return the type described by this {@link MapType}
     */
    @Nonnull
    Type genericType();

    /**
     * Returns the raw type of the {@link #genericType()}. The default implementation is:
     * <pre>{@code
     * return Fj.nonnull(TypeKit.getRawClass(genericType()), Object.class);
     * }</pre>
     *
     * @return the raw type of the {@link #genericType()}
     */
    default @Nonnull Class<?> rawType() {
        return Fj.nonnull(TypeKit.getRawClass(genericType()), Object.class);
    }

    /**
     * Returns the key type of this map type.
     *
     * @return the key type of this map type
     */
    @Nonnull
    Type keyType();

    /**
     * Returns the value type of this map type.
     *
     * @return the value type of this map type
     */
    @Nonnull
    Type valueType();

    /**
     * Returns an immutable map containing the property types of this map type. The key type is named {@code key} and
     * the value type is named {@code value}.
     *
     * @return an immutable map containing the property types of this map type
     */
    @Nonnull
    @Immutable
    Map<@Nonnull String, @Nonnull PropertyTypeBase> propertyTypes();

    /**
     * Returns the property type with the specified name in this map type. The name is {@code key} or {@code value}.
     *
     * @param name the name of the property type, {@code key} or {@code value}
     * @return the property type with the specified name, or {@code null} if not found
     */
    default @Nullable PropertyTypeBase getPropertyType(@Nonnull String name) {
        return propertyTypes().get(name);
    }

    /**
     * Returns this instance as an instance of {@link BeanType}.
     *
     * @return this instance as an instance of {@link BeanType}
     * @throws ClassCastException if this instance is not an instance of {@link BeanType}
     */
    default @Nonnull BeanType asBeanType() throws ClassCastException {
        return (BeanType) this;
    }

    /**
     * Returns whether this {@link MapType} is equal to the other {@link MapType}. They are considered equal if, and
     * only if their {@link #genericType()}s are equal.
     *
     * @param other the other {@link MapType}
     * @return whether this {@link MapType} is equal to the other {@link MapType}
     */
    boolean equals(Object other);

    /**
     * Returns the hash code of this {@link MapType}. The hash code is generated via {@link #genericType()} like the
     * following code:
     * <pre>{@code
     * return genericType().hashCode();
     * }</pre>
     *
     * @return the hash code of this {@link MapType}
     */
    int hashCode();

    /**
     * Returns a string representation of this {@link MapType}. The string is generated like the following code:
     * <pre>{@code
     * return genericType().getTypeName();
     * }</pre>
     *
     * @return a string representation of this {@link MapType}
     */
    @Nonnull
    String toString();
}
