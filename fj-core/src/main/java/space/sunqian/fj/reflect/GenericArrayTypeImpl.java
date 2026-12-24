package space.sunqian.fj.reflect;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.annotation.RetainedParam;

import java.lang.reflect.GenericArrayType;
import java.lang.reflect.Type;
import java.util.Objects;

final class GenericArrayTypeImpl implements GenericArrayType {

    private final @Nonnull Type componentType;

    GenericArrayTypeImpl(@Nonnull @RetainedParam Type componentType) {
        this.componentType = componentType;
    }

    @Override
    public @Nonnull Type getGenericComponentType() {
        return componentType;
    }

    @Override
    public boolean equals(@Nullable Object o) {
        if (this == o) {
            return true;
        }
        if (o == null) {
            return false;
        }
        if (o instanceof GenericArrayType) {
            @SuppressWarnings("PatternVariableCanBeUsed")
            GenericArrayType other = (GenericArrayType) o;
            return Objects.equals(componentType, other.getGenericComponentType());
        }
        return false;
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(componentType);
    }

    @Override
    public String toString() {
        return componentType.getTypeName() + "[]";
    }
}
