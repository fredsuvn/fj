package space.sunqian.fj.base.lang;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;

/**
 * Utilities for {@link Enum} types.
 *
 * @author sunqian
 */
public final class EnumKit {

    /**
     * Returns the enum constant of the given type with the given name, or {@code null} if no such constant exists.
     *
     * @param enumType the enum type
     * @param name     the name of the constant
     * @param <T>      the type of the enum
     * @return the constant with the given name, or {@code null}
     */
    public static <T extends Enum<T>> @Nullable T findEnum(@Nonnull Class<T> enumType, @Nonnull String name) {
        try {
            return Enum.valueOf(enumType, name);
        } catch (Exception e) {
            // The constant does not exist, or the name is not valid for the type.
            return null;
        }
    }

    /**
     * Returns the enum constant of the given type at the given index, starting at {@code 0}, or {@code null} if the
     * index is out of bounds.
     *
     * @param enumType the enum type
     * @param index    the index of the constant
     * @param <T>      the type of the enum
     * @return the constant at the given index, or {@code null}
     */
    public static <T extends Enum<T>> @Nullable T findEnum(@Nonnull Class<T> enumType, int index) {
        T[] enums = enumType.getEnumConstants();
        if (enums == null || index < 0 || index >= enums.length) {
            return null;
        }
        return enums[index];
    }

    private EnumKit() {
    }
}
