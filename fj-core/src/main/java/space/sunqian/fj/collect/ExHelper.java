package space.sunqian.fj.collect;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.fj.Fj;
import space.sunqian.fj.object.convert.ObjectConverter;
import space.sunqian.fj.reflect.TypeRef;

import java.lang.reflect.Type;
import java.util.List;
import java.util.Map;

final class ExHelper {

    static final @Nonnull Type MAP_OBJECT_TYPE = new TypeRef<Map<Object, Object>>() {}.type();
    private static final @Nonnull Type LIST_OBJECT_TYPE = new TypeRef<List<Object>>() {}.type();

    static <T> @Nullable T convertValue(
        @Nullable Object value,
        @Nonnull Type type,
        @Nullable T defaultValue,
        @Nonnull ObjectConverter converter
    ) {
        if (value == null) {
            return defaultValue;
        }
        Type srcType = value instanceof Map<?, ?> ? MAP_OBJECT_TYPE
            : value instanceof List<?> ? LIST_OBJECT_TYPE : value.getClass();
        Object converted = converter.convert(value, srcType, type);
        return converted == null ? defaultValue : Fj.<T>as(converted);
    }

    private ExHelper() {
    }
}
