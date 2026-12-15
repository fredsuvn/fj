package space.sunqian.fj.object.bean;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;

import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Utilities for object meta info, including map meta info ({@link MapType}) and non-map object meta info
 * ({@link BeanType}).
 *
 * @author sunqian
 */
public final class BeanKit {

    /**
     * The implementation of {@link BeanType#equals(Object)}, and it works in conjunction with
     * {@link #hashCode(BeanType)}.
     *
     * @param beanType the compared {@link BeanType}
     * @param other      the other {@link BeanType}
     * @return whether the compared {@link BeanType} is equal to other {@link BeanType}
     */
    public static boolean equals(@Nonnull BeanType beanType, @Nullable Object other) {
        if (beanType == other) {
            return true;
        }
        if (!(other instanceof BeanType)) {
            return false;
        }
        @SuppressWarnings("PatternVariableCanBeUsed")
        BeanType otherBeanType = (BeanType) other;
        return Objects.equals(beanType.genericType(), otherBeanType.genericType())
            && Objects.equals(beanType.introspector(), otherBeanType.introspector());
    }

    /**
     * The implementation of {@link PropertyType#equals(Object)}, and it works in conjunction with
     * {@link #hashCode(PropertyType)}.
     *
     * @param propertyType the compared {@link PropertyType}
     * @param other        the other {@link PropertyType}
     * @return whether the compared {@link PropertyType} is equal to other {@link PropertyType}
     */
    public static boolean equals(@Nonnull PropertyType propertyType, @Nullable Object other) {
        if (propertyType == other) {
            return true;
        }
        if (!(other instanceof PropertyType)) {
            return false;
        }
        @SuppressWarnings("PatternVariableCanBeUsed")
        PropertyType otherProperty = (PropertyType) other;
        return Objects.equals(propertyType.name(), otherProperty.name())
            && Objects.equals(propertyType.owner(), otherProperty.owner());
    }

    /**
     * The implementation of {@link MapType#equals(Object)}, and it works in conjunction with
     * {@link #hashCode(MapType)}.
     *
     * @param mapType the compared {@link MapType}
     * @param other   the other {@link MapType}
     * @return whether the compared {@link MapType} is equal to other {@link MapType}
     */
    public static boolean equals(@Nonnull MapType mapType, @Nullable Object other) {
        if (mapType == other) {
            return true;
        }
        if (!(other instanceof MapType)) {
            return false;
        }
        @SuppressWarnings("PatternVariableCanBeUsed")
        MapType otherMapType = (MapType) other;
        return Objects.equals(mapType.genericType(), otherMapType.genericType());
    }

    /**
     * The implementation of {@link BeanType#hashCode()}, and it works in conjunction with
     * {@link #equals(BeanType, Object)}.
     *
     * @param beanType the {@link BeanType} to be hashed
     * @return the hash code of the {@link BeanType}
     */
    public static int hashCode(@Nonnull BeanType beanType) {
        int result = 1;
        result = 31 * result + beanType.genericType().hashCode();
        result = 31 * result + beanType.introspector().hashCode();
        return result;
    }

    /**
     * The implementation of {@link PropertyType#hashCode()}, and it works in conjunction with
     * {@link #equals(PropertyType, Object)}.
     *
     * @param propertyType the {@link PropertyType} to be hashed
     * @return the hash code of the {@link PropertyType}
     */
    public static int hashCode(@Nonnull PropertyType propertyType) {
        int result = 1;
        result = 31 * result + propertyType.name().hashCode();
        result = 31 * result + propertyType.owner().hashCode();
        return result;
    }

    /**
     * The implementation of {@link MapType#hashCode()}, and it works in conjunction with
     * {@link #equals(MapType, Object)}.
     *
     * @param mapType the {@link MapType} to be hashed
     * @return the hash code of the {@link MapType}
     */
    public static int hashCode(@Nonnull MapType mapType) {
        return mapType.genericType().hashCode();
    }

    /**
     * The implementation of {@link BeanType#toString()}.
     *
     * @param beanType the {@link BeanType} to be string
     * @return a string representation of given {@link BeanType}
     */
    public static @Nonnull String toString(@Nonnull BeanType beanType) {
        return beanType.genericType().getTypeName() + "{" +
            beanType.properties().values().stream()
                .map(PropertyType::toString)
                .collect(Collectors.joining(", "))
            + "}";
    }

    /**
     * The implementation of {@link PropertyType#toString()}.
     *
     * @param property the {@link PropertyType} to be string
     * @return a string representation of given {@link PropertyType}
     */
    public static @Nonnull String toString(@Nonnull PropertyType property) {
        return property.name() + ": " + property.genericType().getTypeName();
    }

    /**
     * The implementation of {@link MapType#toString()}.
     *
     * @param mapType the {@link MapType} to be string
     * @return a string representation of given {@link MapType}
     */
    public static @Nonnull String toString(@Nonnull MapType mapType) {
        return mapType.genericType().getTypeName();
    }

    private BeanKit() {
    }
}
