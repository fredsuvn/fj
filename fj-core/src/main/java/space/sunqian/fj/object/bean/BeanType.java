package space.sunqian.fj.object.bean;

import space.sunqian.annotation.Immutable;
import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.fj.object.annotation.AnnotationGroup;

import java.beans.BeanInfo;
import java.lang.reflect.Type;
import java.util.Map;

/**
 * This interface represents the meta info of non-map object, provides meta info about the object's properties, and
 * introspected by a {@link BeanIntrospector}.
 * <p>
 * It is very similar to the {@link BeanInfo} used to describe
 * <a href="https://www.oracle.com/java/technologies/javase/javabeans-spec.html">JavaBeans</a>, but it only includes
 * simple properties, without indexed properties, events, methods, or other more complex components. And the rules for
 * introspecting properties are defined by the implementation of {@link BeanIntrospector}, rather than a public
 * rules.
 * <p>
 * Two {@link BeanType}s are considered equal if, and only if both object types and result from
 * {@link #introspector()} are equal.
 *
 * @author sunqian
 */
@Immutable
public interface BeanType extends DataMeta {

    /**
     * Introspects the given type and returns the {@link BeanType} using
     * {@link BeanIntrospector#defaultIntrospector()}.
     * <p>
     * Note this method never caches the introspected results.
     *
     * @param type the given type
     * @return the {@link BeanType} introspected from the given type using
     * {@link BeanIntrospector#defaultIntrospector()}
     * @throws BeanException if any problem occurs
     */
    static @Nonnull BeanType of(@Nonnull Type type) throws BeanException {
        return BeanIntrospector.defaultIntrospector().introspect(type);
    }

    /**
     * Returns the {@link BeanIntrospector} where this {@link BeanType} is introspected.
     *
     * @return the {@link BeanIntrospector} where this {@link BeanType} is introspected
     */
    @Nonnull
    BeanIntrospector introspector();

    /**
     * Returns an immutable map contains all properties meta infos of this {@link BeanType}.
     *
     * @return an immutable map contains all properties meta infos of this {@link BeanType}
     */
    @Immutable
    @Nonnull
    Map<@Nonnull String, @Nonnull PropertyType> properties();

    /**
     * Returns the specified property meta info with the specified name in this {@link BeanType}.
     *
     * @param name the specified name
     * @return the specified property meta info with the specified name in this {@link BeanType}, or {@code null} if
     * not found
     */
    default @Nullable PropertyType getProperty(String name) {
        return properties().get(name);
    }

    /**
     * Returns the {@link AnnotationGroup} annotated on the type described by this {@link BeanType}.
     *
     * @return the {@link AnnotationGroup} annotated on the type described by this {@link BeanType}
     */
    @Nonnull
    @Immutable
    AnnotationGroup annotations();

    @Override
    default boolean isMapMeta() {
        return false;
    }

    @Override
    default boolean isObjectMeta() {
        return true;
    }

    /**
     * Returns whether this {@link BeanType} is equal to the other {@link BeanType}. They are considered equal if,
     * and only if both object types and result from {@link #introspector()} are equal.
     *
     * @param other the other {@link BeanType}
     * @return whether this {@link BeanType} is equal to the other {@link BeanType}
     */
    boolean equals(Object other);

    /**
     * Returns the hash code of this {@link BeanType}. The hash code is generated via {@link #genericType()} and
     * {@link #introspector()} like following codes:
     * <pre>{@code
     * int result = 1;
     * result = 31 * result + genericType().hashCode();
     * result = 31 * result + introspector().hashCode();
     * return result;
     * }</pre>
     *
     * @return the hash code of this {@link BeanType}
     */
    int hashCode();

    /**
     * Returns a string representation of this {@link BeanType}. The string is generated like following codes:
     * <pre>{@code
     * return genericType().getTypeName() + "[" +
     *     properties().values().stream()
     *         .map(DataProperty::toString)
     *         .collect(Collectors.joining(", "))
     *     + "]";
     * }</pre>
     *
     * @return a string representation of this {@link BeanType}
     */
    @Nonnull
    String toString();
}
