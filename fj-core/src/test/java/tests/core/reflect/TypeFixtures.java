package tests.core.reflect;

import space.sunqian.annotation.Nonnull;

import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;

public final class TypeFixtures {

    public static Type otherType() {
        return new Type() {
            @Override
            public String getTypeName() {
                return getClass().getName();
            }

            @Override
            public int hashCode() {
                return toString().hashCode();
            }

            @Override
            public String toString() {
                return getTypeName();
            }
        };
    }

    public static ParameterizedType errorParameterizedType() {
        return new ParameterizedType() {
            @Override
            public Type @Nonnull [] getActualTypeArguments() {
                return new Type[0];
            }

            @Override
            public @Nonnull Type getRawType() {
                return null;
            }

            @Override
            public Type getOwnerType() {
                return null;
            }
        };
    }

    private TypeFixtures() {
    }
}
