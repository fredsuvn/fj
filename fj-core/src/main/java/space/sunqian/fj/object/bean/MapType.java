package space.sunqian.fj.object.bean;

import space.sunqian.annotation.CachedResult;
import space.sunqian.annotation.Immutable;
import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;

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
public interface MapType extends ModelType {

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
