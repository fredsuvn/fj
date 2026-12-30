package space.sunqian.fj.data.properties;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.fj.Fj;
import space.sunqian.fj.base.string.StringKit;
import space.sunqian.fj.data.DataMap;

import java.util.Map;
import java.util.Properties;

/**
 * The interface represents properties data.
 *
 * @author sunqian
 */
public interface PropertiesData {

    /**
     * Wraps the given {@link Properties} object into a {@link PropertiesData} object.
     *
     * @param properties the given {@link Properties} object
     * @return the wrapped {@link PropertiesData} object
     */
    static @Nonnull PropertiesData wrap(@Nonnull Properties properties) {
        return new PropertiesData() {

            @Override
            public @Nonnull Properties asProperties() {
                return properties;
            }

            @Override
            public @Nonnull String toString() {
                return properties.toString();
            }

            @Override
            public int hashCode() {
                return properties.hashCode();
            }

            @Override
            public boolean equals(@Nullable Object obj) {
                if (this == obj) {
                    return true;
                }
                if (obj instanceof PropertiesData) {
                    return properties.equals(((PropertiesData) obj).asProperties());
                }
                return false;
            }
        };
    }

    /**
     * Gets the string value of the property, or {@code null} if not found.
     *
     * @param name the name of the property
     * @return the string value of the property, or {@code null} if not found
     */
    default @Nullable String getString(@Nonnull String name) {
        Object value = asMap().get(name);
        return value == null ? null : value.toString();
    }

    /**
     * Gets the string value of the property, or {@code defaultValue} if not found.
     *
     * @param name         the name of the property
     * @param defaultValue the default value
     * @return the string value of the property, or {@code defaultValue} if not found
     */
    default String getString(@Nonnull String name, String defaultValue) {
        String value = getString(name);
        return value == null ? defaultValue : value;
    }

    /**
     * Gets the int value of the property, or {@code 0} if not found.
     *
     * @param name the name of the property
     * @return the int value of the property, or {@code 0} if not found
     */
    default int getInt(@Nonnull String name) {
        return getInt(name, 0);
    }

    /**
     * Gets the int value of the property, or {@code defaultValue} if not found.
     *
     * @param name         the name of the property
     * @param defaultValue the default value
     * @return the int value of the property, or {@code defaultValue} if not found
     */
    default int getInt(@Nonnull String name, int defaultValue) {
        String value = getString(name);
        return value == null ? defaultValue : Integer.parseInt(value);
    }

    /**
     * Gets the long value of the property, or {@code 0} if not found.
     *
     * @param name the name of the property
     * @return the long value of the property, or {@code 0} if not found
     */
    default long getLong(@Nonnull String name) {
        return getLong(name, 0);
    }

    /**
     * Gets the long value of the property, or {@code defaultValue} if not found.
     *
     * @param name         the name of the property
     * @param defaultValue the default value
     * @return the long value of the property, or {@code defaultValue} if not found
     */
    default long getLong(@Nonnull String name, long defaultValue) {
        String value = getString(name);
        return value == null ? defaultValue : Long.parseLong(value);
    }

    /**
     * Gets the float value of the property, or {@code 0.0f} if not found.
     *
     * @param name the name of the property
     * @return the float value of the property, or {@code 0.0f} if not found
     */
    default float getFloat(@Nonnull String name) {
        return getFloat(name, 0.0f);
    }

    /**
     * Gets the float value of the property, or {@code defaultValue} if not found.
     *
     * @param name         the name of the property
     * @param defaultValue the default value
     * @return the float value of the property, or {@code defaultValue} if not found
     */
    default float getFloat(@Nonnull String name, float defaultValue) {
        String value = getString(name);
        return value == null ? defaultValue : Float.parseFloat(value);
    }

    /**
     * Gets the double value of the property, or {@code 0.0} if not found.
     *
     * @param name the name of the property
     * @return the double value of the property, or {@code 0.0} if not found
     */
    default double getDouble(@Nonnull String name) {
        return getDouble(name, 0.0);
    }

    /**
     * Gets the double value of the property, or {@code defaultValue} if not found.
     *
     * @param name         the name of the property
     * @param defaultValue the default value
     * @return the double value of the property, or {@code defaultValue} if not found
     */
    default double getDouble(@Nonnull String name, double defaultValue) {
        String value = getString(name);
        return value == null ? defaultValue : Double.parseDouble(value);
    }

    /**
     * Returns {@code true} if the property value is enabled checked by {@link StringKit#isEnabled(CharSequence)},
     * otherwise {@code false}.
     *
     * @param name the name of the property
     * @return {@code true} if the property value is enabled checked by {@link StringKit#isEnabled(CharSequence)},
     * otherwise {@code false}.
     */
    default boolean getBoolean(@Nonnull String name) {
        String value = getString(name);
        return value != null && StringKit.isEnabled(value);
    }

    /**
     * Sets the value of the property.
     *
     * @param name  the name of the property
     * @param value the value to set
     */
    default void set(@Nonnull String name, @Nonnull String value) {
        asMap().put(name, value);
    }

    /**
     * Removes the property.
     *
     * @param name the name of the property
     */
    default void remove(@Nonnull String name) {
        asMap().remove(name);
    }

    /**
     * Returns a properties view of the properties, any changes to the properties will be reflected in the map, and vice
     * versa.
     *
     * @return a properties view of the properties
     */
    @Nonnull
    Properties asProperties();

    /**
     * Returns a map view of the properties, any changes to the map will be reflected in the properties, and vice
     * versa.
     *
     * @return a map view of the properties
     */
    default @Nonnull Map<@Nonnull String, @Nonnull Object> asMap() {
        return Fj.as(asProperties());
    }

    /**
     * Returns a {@link DataMap} view of the properties, any changes to the map will be reflected in the properties, and
     * vice versa.
     *
     * @return a {@link DataMap} view of the properties
     */
    default @Nonnull DataMap asDataMap() {
        return DataMap.wrap(asMap());
    }

    /**
     * Returns {@code true} if the given object is an instance of {@link PropertiesData} and their contents are equal,
     * otherwise {@code false}. It is typically equivalent to:
     * <pre>{@code
     * return asProperties().equals(that.asProperties());
     * }</pre>
     *
     * @param that the given object to compare.
     * @return {@code true} if the given object is an instance of {@link PropertiesData} and their contents are equal,
     * otherwise {@code false}
     */
    boolean equals(@Nullable Object that);

    /**
     * Returns the hash code value for the current properties. It is typically equivalent to:
     * <pre>{@code
     * return asProperties().hashCode();
     * }</pre>
     *
     * @return the hash code value for the current properties
     */
    int hashCode();

    /**
     * Returns a string representation of the current properties.
     *
     * @return a string representation of the current properties
     */
    @Nonnull
    String toString();
}
