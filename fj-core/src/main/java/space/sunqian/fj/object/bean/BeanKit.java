package space.sunqian.fj.object.bean;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;

import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Utilities for object meta info, including map meta info ({@link MapMeta}) and non-map object meta info
 * ({@link BeanType}).
 *
 * @author sunqian
 */
public final class BeanKit {

    /**
     * The implementation of {@link BeanType#equals(Object)}, and it works in conjunction with
     * {@link #hashCode(BeanType)}.
     *
     * @param objectMeta the compared {@link BeanType}
     * @param other      the other {@link BeanType}
     * @return whether the compared {@link BeanType} is equal to other {@link BeanType}
     */
    public static boolean equals(@Nonnull BeanType objectMeta, @Nullable Object other) {
        if (objectMeta == other) {
            return true;
        }
        if (!(other instanceof BeanType)) {
            return false;
        }
        @SuppressWarnings("PatternVariableCanBeUsed")
        BeanType otherMeta = (BeanType) other;
        return Objects.equals(objectMeta.genericType(), otherMeta.genericType())
            && Objects.equals(objectMeta.introspector(), otherMeta.introspector());
    }

    /**
     * The implementation of {@link PropertyType#equals(Object)}, and it works in conjunction with
     * {@link #hashCode(PropertyType)}.
     *
     * @param propertyMeta the compared {@link PropertyType}
     * @param other        the other {@link PropertyType}
     * @return whether the compared {@link PropertyType} is equal to other {@link PropertyType}
     */
    public static boolean equals(@Nonnull PropertyType propertyMeta, @Nullable Object other) {
        if (propertyMeta == other) {
            return true;
        }
        if (!(other instanceof PropertyType)) {
            return false;
        }
        @SuppressWarnings("PatternVariableCanBeUsed")
        PropertyType otherProperty = (PropertyType) other;
        return Objects.equals(propertyMeta.name(), otherProperty.name())
            && Objects.equals(propertyMeta.owner(), otherProperty.owner());
    }

    /**
     * The implementation of {@link MapMeta#equals(Object)}, and it works in conjunction with
     * {@link #hashCode(MapMeta)}.
     *
     * @param mapMeta the compared {@link MapMeta}
     * @param other   the other {@link MapMeta}
     * @return whether the compared {@link MapMeta} is equal to other {@link MapMeta}
     */
    public static boolean equals(@Nonnull MapMeta mapMeta, @Nullable Object other) {
        if (mapMeta == other) {
            return true;
        }
        if (!(other instanceof MapMeta)) {
            return false;
        }
        @SuppressWarnings("PatternVariableCanBeUsed")
        MapMeta otherMeta = (MapMeta) other;
        return Objects.equals(mapMeta.genericType(), otherMeta.genericType())
            && Objects.equals(mapMeta.introspector(), otherMeta.introspector());
    }

    /**
     * The implementation of {@link BeanType#hashCode()}, and it works in conjunction with
     * {@link #equals(BeanType, Object)}.
     *
     * @param objectMeta the {@link BeanType} to be hashed
     * @return the hash code of the {@link BeanType}
     */
    public static int hashCode(@Nonnull BeanType objectMeta) {
        int result = 1;
        result = 31 * result + objectMeta.genericType().hashCode();
        result = 31 * result + objectMeta.introspector().hashCode();
        return result;
    }

    /**
     * The implementation of {@link PropertyType#hashCode()}, and it works in conjunction with
     * {@link #equals(PropertyType, Object)}.
     *
     * @param propertyMeta the {@link PropertyType} to be hashed
     * @return the hash code of the {@link PropertyType}
     */
    public static int hashCode(@Nonnull PropertyType propertyMeta) {
        int result = 1;
        result = 31 * result + propertyMeta.name().hashCode();
        result = 31 * result + propertyMeta.owner().hashCode();
        return result;
    }

    /**
     * The implementation of {@link MapMeta#hashCode()}, and it works in conjunction with
     * {@link #equals(MapMeta, Object)}.
     *
     * @param mapMeta the {@link MapMeta} to be hashed
     * @return the hash code of the {@link MapMeta}
     */
    public static int hashCode(@Nonnull MapMeta mapMeta) {
        int result = 1;
        result = 31 * result + mapMeta.genericType().hashCode();
        result = 31 * result + mapMeta.introspector().hashCode();
        return result;
    }

    /**
     * The implementation of {@link BeanType#toString()}.
     *
     * @param objectMeta the {@link BeanType} to be string
     * @return a string representation of given {@link BeanType}
     */
    public static @Nonnull String toString(@Nonnull BeanType objectMeta) {
        return objectMeta.genericType().getTypeName() + "{" +
            objectMeta.properties().values().stream()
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
     * The implementation of {@link MapMeta#toString()}.
     *
     * @param mapMeta the {@link MapMeta} to be string
     * @return a string representation of given {@link MapMeta}
     */
    public static @Nonnull String toString(@Nonnull MapMeta mapMeta) {
        return mapMeta.genericType().getTypeName();
    }

    private BeanKit() {
    }
}
