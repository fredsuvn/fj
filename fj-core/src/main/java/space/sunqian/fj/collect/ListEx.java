package space.sunqian.fj.collect;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.annotation.RetainedParam;
import space.sunqian.fj.object.convert.ObjectConverter;
import space.sunqian.fj.reflect.TypeRef;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * This interface extends the {@link List} interface with methods to get and convert values to common types, such as
 * {@link #getString(int)}, {@link #getInt(int)}, etc. The original methods of {@link List} are also supported and
 * operate directly on the backing list without conversion.
 * <p>
 * A {@link ListEx} is a live view of an existing list, obtained through {@link #wrap(List, ObjectConverter)}. The
 * {@link #converter()} is used by the conversion methods in this interface. An out-of-range index or a {@code null}
 * value is treated as absent, and conversion failures are propagated directly.
 *
 * @param <T> the type of elements in this list
 * @author sunqian
 */
public interface ListEx<T> extends List<T> {

    /**
     * Wraps the given list to a {@link ListEx} backed by it, using the {@link ObjectConverter#defaultConverter()}.
     *
     * @param list the list to wrap
     * @param <T>  the type of elements in the given list
     * @return the wrapped {@link ListEx}
     */
    static <T> @Nonnull ListEx<T> wrap(@Nonnull @RetainedParam List<T> list) {
        return wrap(list, ObjectConverter.defaultConverter());
    }

    /**
     * Wraps the given list to a {@link ListEx} backed by it, using the given converter.
     *
     * @param list      the list to wrap
     * @param converter the converter used by conversion methods
     * @param <T>       the type of elements in the given list
     * @return the wrapped {@link ListEx}
     */
    static <T> @Nonnull ListEx<T> wrap(
        @Nonnull @RetainedParam List<T> list, @Nonnull @RetainedParam ObjectConverter converter
    ) {
        return ListExBack.wrap(list, converter);
    }

    /**
     * Returns the converter used by conversion methods of this list.
     *
     * @return the converter used by conversion methods of this list
     */
    @Nonnull
    ObjectConverter converter();

    /**
     * Gets the value at the specified index and converts it to the specified class.
     *
     * @param index the specified index
     * @param type  the target class
     * @param <E>   the target type
     * @return the converted value, or {@code null} if the index is out of range or the value is {@code null}
     */
    default <E> @Nullable E getObject(int index, @Nonnull Class<E> type) {
        return ExHelper.convertValue(ListExBack.valueAt(this, index), type, null, converter());
    }

    /**
     * Gets the value at the specified index and converts it to the specified class.
     *
     * @param index        the specified index
     * @param type         the target class
     * @param defaultValue the value returned if the index is out of range, the value is {@code null} or conversion
     *                     returns {@code null}
     * @param <E>          the target type
     * @return the converted value, or {@code defaultValue}
     */
    default <E> @Nullable E getObject(int index, @Nonnull Class<E> type, @Nullable E defaultValue) {
        return ExHelper.convertValue(ListExBack.valueAt(this, index), type, defaultValue, converter());
    }

    /**
     * Gets the value at the specified index and converts it to the specified type reference.
     *
     * @param index   the specified index
     * @param typeRef the target type reference
     * @param <E>     the target type
     * @return the converted value, or {@code null} if the index is out of range or the value is {@code null}
     */
    default <E> @Nullable E getObject(int index, @Nonnull TypeRef<E> typeRef) {
        return ExHelper.convertValue(ListExBack.valueAt(this, index), typeRef.type(), null, converter());
    }

    /**
     * Gets the value at the specified index and converts it to the specified type reference.
     *
     * @param index        the specified index
     * @param typeRef      the target type reference
     * @param defaultValue the value returned if the index is out of range, the value is {@code null} or conversion
     *                     returns {@code null}
     * @param <E>          the target type
     * @return the converted value, or {@code defaultValue}
     */
    default <E> @Nullable E getObject(
        int index, @Nonnull TypeRef<E> typeRef, @Nullable E defaultValue
    ) {
        return ExHelper.convertValue(ListExBack.valueAt(this, index), typeRef.type(), defaultValue, converter());
    }

    /**
     * Gets the value at the specified index and converts it to a {@link String}.
     *
     * @param index the specified index
     * @return the converted string, or {@code null} if the index is out of range or the value is {@code null}
     */
    default @Nullable String getString(int index) {
        return getString(index, null);
    }

    /**
     * Gets the value at the specified index and converts it to a {@link String}.
     *
     * @param index        the specified index
     * @param defaultValue the value returned if the index is out of range, the value is {@code null} or conversion
     *                     returns {@code null}
     * @return the converted string, or {@code defaultValue}
     */
    default @Nullable String getString(int index, @Nullable String defaultValue) {
        return getObject(index, String.class, defaultValue);
    }

    /**
     * Gets the value at the specified index and converts it to an {@code int}.
     *
     * @param index the specified index
     * @return the converted int, or {@code 0} if the index is out of range or the value is {@code null}
     */
    default int getInt(int index) {
        return getInt(index, 0);
    }

    /**
     * Gets the value at the specified index and converts it to an {@code int}.
     *
     * @param index        the specified index
     * @param defaultValue the value returned if the index is out of range, the value is {@code null} or conversion
     *                     returns {@code null}
     * @return the converted int, or {@code defaultValue}
     */
    default int getInt(int index, int defaultValue) {
        return getObject(index, int.class, defaultValue);
    }

    /**
     * Gets the value at the specified index and converts it to a {@code long}.
     *
     * @param index the specified index
     * @return the converted long, or {@code 0L} if the index is out of range or the value is {@code null}
     */
    default long getLong(int index) {
        return getLong(index, 0L);
    }

    /**
     * Gets the value at the specified index and converts it to a {@code long}.
     *
     * @param index        the specified index
     * @param defaultValue the value returned if the index is out of range, the value is {@code null} or conversion
     *                     returns {@code null}
     * @return the converted long, or {@code defaultValue}
     */
    default long getLong(int index, long defaultValue) {
        return getObject(index, long.class, defaultValue);
    }

    /**
     * Gets the value at the specified index and converts it to a {@code float}.
     *
     * @param index the specified index
     * @return the converted float, or {@code 0.0f} if the index is out of range or the value is {@code null}
     */
    default float getFloat(int index) {
        return getFloat(index, 0.0f);
    }

    /**
     * Gets the value at the specified index and converts it to a {@code float}.
     *
     * @param index        the specified index
     * @param defaultValue the value returned if the index is out of range, the value is {@code null} or conversion
     *                     returns {@code null}
     * @return the converted float, or {@code defaultValue}
     */
    default float getFloat(int index, float defaultValue) {
        return getObject(index, float.class, defaultValue);
    }

    /**
     * Gets the value at the specified index and converts it to a {@code double}.
     *
     * @param index the specified index
     * @return the converted double, or {@code 0.0} if the index is out of range or the value is {@code null}
     */
    default double getDouble(int index) {
        return getDouble(index, 0.0);
    }

    /**
     * Gets the value at the specified index and converts it to a {@code double}.
     *
     * @param index        the specified index
     * @param defaultValue the value returned if the index is out of range, the value is {@code null} or conversion
     *                     returns {@code null}
     * @return the converted double, or {@code defaultValue}
     */
    default double getDouble(int index, double defaultValue) {
        return getObject(index, double.class, defaultValue);
    }

    /**
     * Gets the value at the specified index and converts it to a {@link BigDecimal}.
     *
     * @param index the specified index
     * @return the converted BigDecimal, or {@code null} if the index is out of range or the value is {@code null}
     */
    default @Nullable BigDecimal getBigDecimal(int index) {
        return getBigDecimal(index, null);
    }

    /**
     * Gets the value at the specified index and converts it to a {@link BigDecimal}.
     *
     * @param index        the specified index
     * @param defaultValue the value returned if the index is out of range, the value is {@code null} or conversion
     *                     returns {@code null}
     * @return the converted BigDecimal, or {@code defaultValue}
     */
    default @Nullable BigDecimal getBigDecimal(int index, @Nullable BigDecimal defaultValue) {
        return getObject(index, BigDecimal.class, defaultValue);
    }

    /**
     * Gets the value at the specified index and converts it to a {@code boolean}.
     *
     * @param index the specified index
     * @return the converted boolean, or {@code false} if the index is out of range or the value is {@code null}
     */
    default boolean getBoolean(int index) {
        return getBoolean(index, false);
    }

    /**
     * Gets the value at the specified index and converts it to a {@code boolean}.
     *
     * @param index        the specified index
     * @param defaultValue the value returned if the index is out of range, the value is {@code null} or conversion
     *                     returns {@code null}
     * @return the converted boolean, or {@code defaultValue}
     */
    default boolean getBoolean(int index, boolean defaultValue) {
        return getObject(index, boolean.class, defaultValue);
    }

    /**
     * Gets the value at the specified index and converts it to a {@link MapEx}.
     *
     * @param index the specified index
     * @param type  the target map class
     * @param <K>   the key type of the target map
     * @param <V>   the value type of the target map
     * @return the converted map, or {@code null} if the index is out of range or the value is {@code null}
     */
    default <K, V> @Nullable MapEx<K, V> getMapEx(
        int index, @Nonnull Class<? extends Map<K, V>> type
    ) {
        return MapExBack.getTypedMapEx(ListExBack.valueAt(this, index), type, null, converter());
    }

    /**
     * Gets the value at the specified index and converts it to a {@link MapEx}.
     *
     * @param index        the specified index
     * @param type         the target map class
     * @param defaultValue the value returned if the index is out of range, the value is {@code null} or conversion
     *                     returns {@code null}
     * @param <K>          the key type of the target map
     * @param <V>          the value type of the target map
     * @return the converted map, or {@code defaultValue}
     */
    default <K, V> @Nullable MapEx<K, V> getMapEx(
        int index,
        @Nonnull Class<? extends Map<K, V>> type,
        @Nullable MapEx<K, V> defaultValue
    ) {
        return MapExBack.getTypedMapEx(ListExBack.valueAt(this, index), type, defaultValue, converter());
    }

    /**
     * Gets the value at the specified index and converts it to a typed {@link MapEx}.
     *
     * @param index   the specified index
     * @param typeRef the target map type reference
     * @param <K>     the key type of the target map
     * @param <V>     the value type of the target map
     * @return the converted map, or {@code null} if the index is out of range or the value is {@code null}
     */
    default <K, V> @Nullable MapEx<K, V> getMapEx(
        int index, @Nonnull TypeRef<Map<K, V>> typeRef
    ) {
        return getMapEx(index, typeRef, null);
    }

    /**
     * Gets the value at the specified index and converts it to a typed {@link MapEx}.
     *
     * @param index        the specified index
     * @param typeRef      the target map type reference
     * @param defaultValue the value returned if the index is out of range, the value is {@code null} or conversion
     *                     returns {@code null}
     * @param <K>          the key type of the target map
     * @param <V>          the value type of the target map
     * @return the converted map, or {@code defaultValue}
     */
    default <K, V> @Nullable MapEx<K, V> getMapEx(
        int index, @Nonnull TypeRef<Map<K, V>> typeRef, @Nullable MapEx<K, V> defaultValue
    ) {
        return MapExBack.getTypedMapEx(
            ListExBack.valueAt(this, index), typeRef.type(), defaultValue, converter()
        );
    }

    /**
     * Gets the value at the specified index and converts it to a {@link ListEx}.
     *
     * @param index the specified index
     * @param type  the target list class
     * @param <E>   the element type of the target list
     * @return the converted list, or {@code null} if the index is out of range or the value is {@code null}
     */
    default <E> @Nullable ListEx<E> getListEx(
        int index, @Nonnull Class<? extends List<E>> type
    ) {
        return ListExBack.getTypedListEx(ListExBack.valueAt(this, index), type, null, converter());
    }

    /**
     * Gets the value at the specified index and converts it to a {@link ListEx}.
     *
     * @param index        the specified index
     * @param type         the target list class
     * @param defaultValue the value returned if the index is out of range, the value is {@code null} or conversion
     *                     returns {@code null}
     * @param <E>          the element type of the target list
     * @return the converted list, or {@code defaultValue}
     */
    default <E> @Nullable ListEx<E> getListEx(
        int index,
        @Nonnull Class<? extends List<E>> type,
        @Nullable ListEx<E> defaultValue
    ) {
        return ListExBack.getTypedListEx(
            ListExBack.valueAt(this, index), type, defaultValue, converter()
        );
    }

    /**
     * Gets the value at the specified index and converts it to a typed {@link ListEx}.
     *
     * @param index   the specified index
     * @param typeRef the target list type reference
     * @param <E>     the element type of the target list
     * @return the converted list, or {@code null} if the index is out of range or the value is {@code null}
     */
    default <E> @Nullable ListEx<E> getListEx(int index, @Nonnull TypeRef<List<E>> typeRef) {
        return getListEx(index, typeRef, null);
    }

    /**
     * Gets the value at the specified index and converts it to a typed {@link ListEx}.
     *
     * @param index        the specified index
     * @param typeRef      the target list type reference
     * @param defaultValue the value returned if the index is out of range, the value is {@code null} or conversion
     *                     returns {@code null}
     * @param <E>          the element type of the target list
     * @return the converted list, or {@code defaultValue}
     */
    default <E> @Nullable ListEx<E> getListEx(
        int index, @Nonnull TypeRef<List<E>> typeRef, @Nullable ListEx<E> defaultValue
    ) {
        return ListExBack.getTypedListEx(
            ListExBack.valueAt(this, index), typeRef.type(), defaultValue, converter()
        );
    }

    /**
     * Converts this list to a new list whose elements are converted to the specified class.
     *
     * @param type the element target class
     * @param <E>  the element target type
     * @return a new list of converted elements
     */
    default <E> @Nonnull List<E> toTypedList(@Nonnull Class<E> type) {
        return ListExBack.toTypedList(this, type, converter());
    }

    /**
     * Converts this list to a new list whose elements are converted to the specified type reference.
     *
     * @param typeRef the element target type reference
     * @param <E>     the element target type
     * @return a new list of converted elements
     */
    default <E> @Nonnull List<E> toTypedList(@Nonnull TypeRef<E> typeRef) {
        return ListExBack.toTypedList(this, typeRef.type(), converter());
    }

    /**
     * Converts this list to a new array whose elements are converted to the specified class.
     *
     * @param type the element target class
     * @param <E>  the element target type
     * @return a new array of converted elements
     */
    default <E> @Nonnull E[] toTypedArray(@Nonnull Class<E> type) {
        return ListExBack.toTypedArray(this, type, converter());
    }

    /**
     * Converts this list to a new array whose elements are converted to the specified type reference.
     *
     * @param typeRef the element target type reference
     * @param <E>     the element target type
     * @return a new array of converted elements
     */
    default <E> @Nonnull E[] toTypedArray(@Nonnull TypeRef<E> typeRef) {
        return ListExBack.toTypedArray(this, typeRef.type(), converter());
    }
}
