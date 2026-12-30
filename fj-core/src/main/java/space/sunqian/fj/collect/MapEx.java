package space.sunqian.fj.collect;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.annotation.RetainedParam;
import space.sunqian.fj.Fj;
import space.sunqian.fj.object.convert.ObjectConverter;
import space.sunqian.fj.reflect.TypeRef;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * This interface extends the {@link Map} interface with methods to get and convert values to common types, such as
 * {@link #getString(Object)}, {@link #getInt(Object)}, etc. The original methods of {@link Map} are also supported
 * and operate directly on the backing map without conversion.
 * <p>
 * A {@link MapEx} is a live view of an existing map, obtained through {@link #wrap(Map, ObjectConverter)}. The
 * {@link #converter()} is used by the conversion methods in this interface. A missing key or a {@code null} value is
 * treated as absent, and conversion failures are propagated directly.
 *
 * @param <K> the type of keys maintained by this map
 * @param <V> the type of mapped values
 * @author sunqian
 */
public interface MapEx<K, V> extends Map<K, V> {

    /**
     * Wraps the given map to a {@link MapEx} backed by it, using the {@link ObjectConverter#defaultConverter()}.
     *
     * @param map the map to wrap
     * @param <K> the type of keys maintained by the given map
     * @param <V> the type of mapped values of the given map
     * @return the wrapped {@link MapEx}
     */
    static <K, V> @Nonnull MapEx<K, V> wrap(@Nonnull @RetainedParam Map<K, V> map) {
        return wrap(map, ObjectConverter.defaultConverter());
    }

    /**
     * Wraps the given map to a {@link MapEx} backed by it, using the given converter.
     *
     * @param map       the map to wrap
     * @param converter the converter used by conversion methods
     * @param <K>       the type of keys maintained by the given map
     * @param <V>       the type of mapped values of the given map
     * @return the wrapped {@link MapEx}
     */
    static <K, V> @Nonnull MapEx<K, V> wrap(
        @Nonnull @RetainedParam Map<K, V> map, @Nonnull @RetainedParam ObjectConverter converter
    ) {
        return MapExBack.wrap(map, converter);
    }

    /**
     * Returns the converter used by conversion methods of this map.
     *
     * @return the converter used by conversion methods of this map
     */
    @Nonnull
    ObjectConverter converter();

    /**
     * Gets the value for the specified key and converts it to the specified class.
     *
     * @param key  the specified key
     * @param type the target class
     * @param <T>  the target type
     * @return the converted value, or {@code null} if the key is absent or its value is {@code null}
     */
    default <T> @Nullable T getObject(@Nonnull K key, @Nonnull Class<T> type) {
        return ExHelper.convertValue(get(key), type, null, converter());
    }

    /**
     * Gets the value for the specified key and converts it to the specified class.
     *
     * @param key          the specified key
     * @param type         the target class
     * @param defaultValue the value returned if the key is absent, its value is {@code null} or conversion returns
     *                     {@code null}
     * @param <T>          the target type
     * @return the converted value, or {@code defaultValue}
     */
    default <T> @Nullable T getObject(@Nonnull K key, @Nonnull Class<T> type, @Nullable T defaultValue) {
        return ExHelper.convertValue(get(key), type, defaultValue, converter());
    }

    /**
     * Gets the value for the specified key and converts it to the specified type reference.
     *
     * @param key     the specified key
     * @param typeRef the target type reference
     * @param <T>     the target type
     * @return the converted value, or {@code null} if the key is absent or its value is {@code null}
     */
    default <T> @Nullable T getObject(@Nonnull K key, @Nonnull TypeRef<T> typeRef) {
        return ExHelper.convertValue(get(key), typeRef.type(), null, converter());
    }

    /**
     * Gets the value for the specified key and converts it to the specified type reference.
     *
     * @param key          the specified key
     * @param typeRef      the target type reference
     * @param defaultValue the value returned if the key is absent, its value is {@code null} or conversion returns
     *                     {@code null}
     * @param <T>          the target type
     * @return the converted value, or {@code defaultValue}
     */
    default <T> @Nullable T getObject(
        @Nonnull K key, @Nonnull TypeRef<T> typeRef, @Nullable T defaultValue
    ) {
        return ExHelper.convertValue(get(key), typeRef.type(), defaultValue, converter());
    }

    /**
     * Gets the value for the specified key and converts it to a {@link String}.
     *
     * @param key the specified key
     * @return the converted string, or {@code null} if the key is absent or its value is {@code null}
     */
    default @Nullable String getString(@Nonnull K key) {
        return getString(key, null);
    }

    /**
     * Gets the value for the specified key and converts it to a {@link String}.
     *
     * @param key          the specified key
     * @param defaultValue the value returned if the key is absent, its value is {@code null} or conversion returns
     *                     {@code null}
     * @return the converted string, or {@code defaultValue}
     */
    default @Nullable String getString(@Nonnull K key, @Nullable String defaultValue) {
        return getObject(key, String.class, defaultValue);
    }

    /**
     * Gets the value for the specified key and converts it to an {@code int}.
     *
     * @param key the specified key
     * @return the converted int, or {@code 0} if the key is absent or its value is {@code null}
     */
    default int getInt(@Nonnull K key) {
        return getInt(key, 0);
    }

    /**
     * Gets the value for the specified key and converts it to an {@code int}.
     *
     * @param key          the specified key
     * @param defaultValue the value returned if the key is absent, its value is {@code null} or conversion returns
     *                     {@code null}
     * @return the converted int, or {@code defaultValue}
     */
    default int getInt(@Nonnull K key, int defaultValue) {
        return getObject(key, int.class, defaultValue);
    }

    /**
     * Gets the value for the specified key and converts it to a {@code long}.
     *
     * @param key the specified key
     * @return the converted long, or {@code 0L} if the key is absent or its value is {@code null}
     */
    default long getLong(@Nonnull K key) {
        return getLong(key, 0L);
    }

    /**
     * Gets the value for the specified key and converts it to a {@code long}.
     *
     * @param key          the specified key
     * @param defaultValue the value returned if the key is absent, its value is {@code null} or conversion returns
     *                     {@code null}
     * @return the converted long, or {@code defaultValue}
     */
    default long getLong(@Nonnull K key, long defaultValue) {
        return getObject(key, long.class, defaultValue);
    }

    /**
     * Gets the value for the specified key and converts it to a {@code float}.
     *
     * @param key the specified key
     * @return the converted float, or {@code 0.0f} if the key is absent or its value is {@code null}
     */
    default float getFloat(@Nonnull K key) {
        return getFloat(key, 0.0f);
    }

    /**
     * Gets the value for the specified key and converts it to a {@code float}.
     *
     * @param key          the specified key
     * @param defaultValue the value returned if the key is absent, its value is {@code null} or conversion returns
     *                     {@code null}
     * @return the converted float, or {@code defaultValue}
     */
    default float getFloat(@Nonnull K key, float defaultValue) {
        return getObject(key, float.class, defaultValue);
    }

    /**
     * Gets the value for the specified key and converts it to a {@code double}.
     *
     * @param key the specified key
     * @return the converted double, or {@code 0.0} if the key is absent or its value is {@code null}
     */
    default double getDouble(@Nonnull K key) {
        return getDouble(key, 0.0);
    }

    /**
     * Gets the value for the specified key and converts it to a {@code double}.
     *
     * @param key          the specified key
     * @param defaultValue the value returned if the key is absent, its value is {@code null} or conversion returns
     *                     {@code null}
     * @return the converted double, or {@code defaultValue}
     */
    default double getDouble(@Nonnull K key, double defaultValue) {
        return getObject(key, double.class, defaultValue);
    }

    /**
     * Gets the value for the specified key and converts it to a {@link BigDecimal}.
     *
     * @param key the specified key
     * @return the converted BigDecimal, or {@code null} if the key is absent or its value is {@code null}
     */
    default @Nullable BigDecimal getBigDecimal(@Nonnull K key) {
        return getBigDecimal(key, null);
    }

    /**
     * Gets the value for the specified key and converts it to a {@link BigDecimal}.
     *
     * @param key          the specified key
     * @param defaultValue the value returned if the key is absent, its value is {@code null} or conversion returns
     *                     {@code null}
     * @return the converted BigDecimal, or {@code defaultValue}
     */
    default @Nullable BigDecimal getBigDecimal(@Nonnull K key, @Nullable BigDecimal defaultValue) {
        return getObject(key, BigDecimal.class, defaultValue);
    }

    /**
     * Gets the value for the specified key and converts it to a {@code boolean}.
     *
     * @param key the specified key
     * @return the converted boolean, or {@code false} if the key is absent or its value is {@code null}
     */
    default boolean getBoolean(@Nonnull K key) {
        return getBoolean(key, false);
    }

    /**
     * Gets the value for the specified key and converts it to a {@code boolean}.
     *
     * @param key          the specified key
     * @param defaultValue the value returned if the key is absent, its value is {@code null} or conversion returns
     *                     {@code null}
     * @return the converted boolean, or {@code defaultValue}
     */
    default boolean getBoolean(@Nonnull K key, boolean defaultValue) {
        return getObject(key, boolean.class, defaultValue);
    }

    /**
     * Gets the value for the specified key and converts it to a {@link MapEx}.
     *
     * @param key  the specified key
     * @param type the target map class
     * @param <K2> the key type of the target map
     * @param <V2> the value type of the target map
     * @return the converted map, or {@code null} if the key is absent or its value is {@code null}
     */
    default <K2, V2> @Nullable MapEx<K2, V2> getMapEx(
        @Nonnull K key, @Nonnull Class<? extends Map<K2, V2>> type
    ) {
        return MapExBack.getTypedMapEx(get(key), type, null, converter());
    }

    /**
     * Gets the value for the specified key and converts it to a {@link MapEx}.
     *
     * @param key          the specified key
     * @param type         the target map class
     * @param defaultValue the value returned if the key is absent, its value is {@code null} or conversion returns
     *                     {@code null}
     * @param <K2>         the key type of the target map
     * @param <V2>         the value type of the target map
     * @return the converted map, or {@code defaultValue}
     */
    default <K2, V2> @Nullable MapEx<K2, V2> getMapEx(
        @Nonnull K key,
        @Nonnull Class<? extends Map<K2, V2>> type,
        @Nullable MapEx<K2, V2> defaultValue
    ) {
        return MapExBack.getTypedMapEx(get(key), type, defaultValue, converter());
    }

    /**
     * Gets the value for the specified key and converts it to a typed {@link MapEx}.
     *
     * @param key     the specified key
     * @param typeRef the target map type reference
     * @param <K2>    the key type of the target map
     * @param <V2>    the value type of the target map
     * @return the converted map, or {@code null} if the key is absent or its value is {@code null}
     */
    default <K2, V2> @Nullable MapEx<K2, V2> getMapEx(
        @Nonnull K key, @Nonnull TypeRef<Map<K2, V2>> typeRef
    ) {
        return getMapEx(key, typeRef, null);
    }

    /**
     * Gets the value for the specified key and converts it to a typed {@link MapEx}.
     *
     * @param key          the specified key
     * @param typeRef      the target map type reference
     * @param defaultValue the value returned if the key is absent, its value is {@code null} or conversion returns
     *                     {@code null}
     * @param <K2>         the key type of the target map
     * @param <V2>         the value type of the target map
     * @return the converted map, or {@code defaultValue}
     */
    default <K2, V2> @Nullable MapEx<K2, V2> getMapEx(
        @Nonnull K key, @Nonnull TypeRef<Map<K2, V2>> typeRef, @Nullable MapEx<K2, V2> defaultValue
    ) {
        return MapExBack.getTypedMapEx(get(key), typeRef.type(), defaultValue, converter());
    }

    /**
     * Gets the value for the specified key and converts it to a {@link ListEx}.
     *
     * @param key  the specified key
     * @param type the target list class
     * @param <E>  the element type of the target list
     * @return the converted list, or {@code null} if the key is absent or its value is {@code null}
     */
    default <E> @Nullable ListEx<E> getListEx(
        @Nonnull K key, @Nonnull Class<? extends List<E>> type
    ) {
        return ListExBack.getTypedListEx(get(key), type, null, converter());
    }

    /**
     * Gets the value for the specified key and converts it to a {@link ListEx}.
     *
     * @param key          the specified key
     * @param type         the target list class
     * @param defaultValue the value returned if the key is absent, its value is {@code null} or conversion returns
     *                     {@code null}
     * @param <E>          the element type of the target list
     * @return the converted list, or {@code defaultValue}
     */
    default <E> @Nullable ListEx<E> getListEx(
        @Nonnull K key,
        @Nonnull Class<? extends List<E>> type,
        @Nullable ListEx<E> defaultValue
    ) {
        return ListExBack.getTypedListEx(get(key), type, defaultValue, converter());
    }

    /**
     * Gets the value for the specified key and converts it to a typed {@link ListEx}.
     *
     * @param key     the specified key
     * @param typeRef the target list type reference
     * @param <E>     the element type of the target list
     * @return the converted list, or {@code null} if the key is absent or its value is {@code null}
     */
    default <E> @Nullable ListEx<E> getListEx(@Nonnull K key, @Nonnull TypeRef<List<E>> typeRef) {
        return getListEx(key, typeRef, null);
    }

    /**
     * Gets the value for the specified key and converts it to a typed {@link ListEx}.
     *
     * @param key          the specified key
     * @param typeRef      the target list type reference
     * @param defaultValue the value returned if the key is absent, its value is {@code null} or conversion returns
     *                     {@code null}
     * @param <E>          the element type of the target list
     * @return the converted list, or {@code defaultValue}
     */
    default <E> @Nullable ListEx<E> getListEx(
        @Nonnull K key, @Nonnull TypeRef<List<E>> typeRef, @Nullable ListEx<E> defaultValue
    ) {
        return ListExBack.getTypedListEx(get(key), typeRef.type(), defaultValue, converter());
    }

    /**
     * Converts this map to a new object of the specified class.
     *
     * @param cls the target class
     * @param <T> the target type
     * @return a new object of the specified class
     */
    default <T> @Nullable T toObject(@Nonnull Class<T> cls) {
        return MapExBack.toObject(this, cls, converter());
    }

    /**
     * Converts this map to a new object of the specified class using the given converter.
     *
     * @param cls       the target class
     * @param converter the converter to use
     * @param <T>       the target type
     * @return a new object of the specified class
     */
    default <T> @Nullable T toObject(@Nonnull Class<T> cls, @Nonnull ObjectConverter converter) {
        return MapExBack.toObject(this, cls, converter);
    }

    /**
     * Converts this map to a new object of the specified type reference.
     *
     * @param typeRef the target type reference
     * @param <T>     the target type
     * @return a new object of the specified type
     */
    default <T> @Nullable T toObject(@Nonnull TypeRef<T> typeRef) {
        return Fj.<T>as(MapExBack.toObject(this, typeRef.type(), converter()));
    }

    /**
     * Converts this map to a new object of the specified type reference using the given converter.
     *
     * @param typeRef   the target type reference
     * @param converter the converter to use
     * @param <T>       the target type
     * @return a new object of the specified type
     */
    default <T> @Nullable T toObject(@Nonnull TypeRef<T> typeRef, @Nonnull ObjectConverter converter) {
        return Fj.<T>as(MapExBack.toObject(this, typeRef.type(), converter));
    }
}
