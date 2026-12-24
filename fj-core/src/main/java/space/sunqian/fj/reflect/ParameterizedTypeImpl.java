package space.sunqian.fj.reflect;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.annotation.RetainedParam;
import space.sunqian.fj.Fj;

import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.Arrays;
import java.util.Objects;
import java.util.stream.Collectors;

final class ParameterizedTypeImpl implements ParameterizedType {

    private final @Nonnull Class<?> rawType;
    private final @Nonnull Type @Nonnull [] actualTypeArguments;
    private final @Nullable Type ownerType;

    ParameterizedTypeImpl(
        @Nonnull Class<?> rawType,
        @Nonnull Type @Nonnull @RetainedParam [] actualTypeArguments,
        @Nullable @RetainedParam Type ownerType
    ) {
        this.rawType = rawType;
        this.actualTypeArguments = actualTypeArguments;
        this.ownerType = ownerType != null ? ownerType : rawType.getDeclaringClass();
    }

    @Override
    public @Nonnull Type @Nonnull [] getActualTypeArguments() {
        return actualTypeArguments.clone();
    }

    @Override
    public @Nonnull Type getRawType() {
        return rawType;
    }

    @Override
    public @Nullable Type getOwnerType() {
        return ownerType;
    }

    @Override
    public boolean equals(@Nullable Object o) {
        if (this == o) {
            return true;
        }
        if (o == null) {
            return false;
        }
        if (o instanceof ParameterizedTypeImpl) {
            @SuppressWarnings("PatternVariableCanBeUsed")
            ParameterizedTypeImpl that = (ParameterizedTypeImpl) o;
            return Objects.equals(ownerType, that.ownerType) &&
                Objects.equals(rawType, that.rawType) &&
                Arrays.equals(actualTypeArguments, that.actualTypeArguments);
        }
        if (o instanceof ParameterizedType) {
            @SuppressWarnings("PatternVariableCanBeUsed")
            ParameterizedType that = (ParameterizedType) o;
            return Objects.equals(ownerType, that.getOwnerType()) &&
                Objects.equals(rawType, that.getRawType()) &&
                Arrays.equals(actualTypeArguments, that.getActualTypeArguments());
        }
        return false;
    }

    @Override
    public int hashCode() {
        return Arrays.hashCode(actualTypeArguments) ^
            Objects.hashCode(ownerType) ^
            Objects.hashCode(rawType);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        if (ownerType != null) {
            // test.A<T>
            sb.append(ownerType.getTypeName());
            // test.A<T>$
            sb.append("$");
            // test.A<T>$B
            sb.append(rawType.getSimpleName());
        } else {
            // test.B
            sb.append(rawType.getTypeName());
        }
        // <...>
        sb.append("<");
        sb.append(Fj.stream(actualTypeArguments)
            .map(Type::getTypeName)
            .collect(Collectors.joining(", ")));
        sb.append(">");
        return sb.toString();
    }
}
