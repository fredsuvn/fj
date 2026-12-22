package tests.core.collect;

import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;

final class CollectTypeFixtures {

    static ParameterizedType parameterizedType(Class<?> rawType) {
        return new ParameterizedType() {
            @Override
            public Type[] getActualTypeArguments() {
                return new Type[0];
            }

            @Override
            public Type getRawType() {
                return rawType;
            }

            @Override
            public Type getOwnerType() {
                return null;
            }
        };
    }

    private CollectTypeFixtures() {
    }
}
