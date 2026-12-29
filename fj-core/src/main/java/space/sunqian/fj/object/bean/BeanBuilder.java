package space.sunqian.fj.object.bean;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;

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
     * Returns whether the property with the given name can be set in this builder.
     *
     * @param propertyName the given property name
     * @return whether the property with the given name can be set in this builder
     */
    boolean isWritable(@Nonnull String propertyName);

    /**
     * Sets the property with the given name to the given value.
     *
     * @param propertyName the given property name
     * @param value        the given property value
     * @throws BuilderException if the property is not writable or an error occurs during setting
     */
    void set(@Nonnull String propertyName, @Nullable Object value) throws BuilderException;

    /**
     * Builds and returns the target object.
     *
     * @return the target object
     * @throws BuilderException if an error occurs during building
     */
    @Nonnull
    Object build() throws BuilderException;
}
