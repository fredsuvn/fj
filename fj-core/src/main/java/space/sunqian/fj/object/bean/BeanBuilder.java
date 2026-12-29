package space.sunqian.fj.object.bean;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;

import java.util.Map;

/**
 * A single-use session for setting bean properties and building the target object.
 * <p>
 * A {@link BeanBuilder} is stateful and is not thread-safe. A new session is created by
 * {@link BeanType#newBuilder()} for each build.
 *
 * @author sunqian
 */
public interface BeanBuilder {

    /**
     * Returns the target {@link BeanType} built by this builder.
     *
     * @return the target {@link BeanType} built by this builder
     */
    @Nonnull
    BeanType beanType();

    /**
     * Sets the property with the given name to the given value.
     *
     * @param propertyName the given property name
     * @param value        the given property value
     * @return this builder
     * @throws BeanBuilderException if the property is not writable or an error occurs during setting
     */
    @Nonnull
    BeanBuilder set(@Nonnull String propertyName, @Nullable Object value) throws BeanBuilderException;

    /**
     * Sets all properties from the given map in iteration order.
     *
     * @param properties the given properties
     * @return this builder
     * @throws BeanBuilderException if any property is not writable or an error occurs during setting
     */
    default @Nonnull BeanBuilder set(@Nonnull Map<@Nonnull String, ?> properties) throws BeanBuilderException {
        for (Map.Entry<@Nonnull String, ?> entry : properties.entrySet()) {
            set(entry.getKey(), entry.getValue());
        }
        return this;
    }

    /**
     * Builds and returns the target object.
     *
     * @return the target object
     * @throws BeanBuilderException if an error occurs during building
     */
    @Nonnull
    Object build() throws BeanBuilderException;
}
