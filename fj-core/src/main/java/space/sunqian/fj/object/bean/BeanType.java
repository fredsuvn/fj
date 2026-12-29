package space.sunqian.fj.object.bean;

import space.sunqian.annotation.CachedResult;
import space.sunqian.annotation.Immutable;
import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.fj.reflect.AnnotationEntry;

import java.beans.BeanInfo;
import java.lang.annotation.Annotation;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.List;
import java.util.Map;

/**
 * This interface represents the meta info of a non-map object, provides meta info about the object's properties, and
 * is introspected by a {@link BeanIntrospector}.
 * <p>
 * It is very similar to the {@link BeanInfo} used to describe
 * <a href="https://www.oracle.com/java/technologies/javase/javabeans-spec.html">JavaBeans</a>, but it only includes
 * simple properties, without indexed properties, events, methods, or other more complex components. And the rules for
 * introspecting properties are defined by the implementation of {@link BeanIntrospector}, rather than public rules.
 * <p>
 * Two {@link BeanType}s are considered equal if, and only if both object types and result from {@link #introspector()}
 * are equal.
 *
 * @author sunqian
 */
@Immutable
public interface BeanType extends ModelType {

    /**
     * Introspects the given type and returns the {@link BeanType} using
     * {@link BeanIntrospector#defaultIntrospector()}.
     * <p>
     * Because the default introspector caches its results, this method may return a previously cached instance.
     *
     * @param type the given type
     * @return the {@link BeanType} introspected from the given type using
     * {@link BeanIntrospector#defaultIntrospector()}
     * @throws BeanException if any problem occurs
     */
    @CachedResult
    static @Nonnull BeanType of(@Nonnull Type type) throws BeanException {
        BeanType beanType = BeanIntrospector.defaultIntrospector().introspect(type);
        if (beanType == null) {
            throw new BeanException(type);
        }
        return beanType;
    }

    /**
     * Returns the type of the object described by this {@link BeanType}, typically an instance of {@link Class} or
     * {@link ParameterizedType}.
     *
     * @return the type of the object described by this {@link BeanType}
     */
    @Nonnull
    Type genericType();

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
     * @return the specified property meta info with the specified name in this {@link BeanType}, or {@code null} if not
     * found
     */
    default @Nullable PropertyType getProperty(@Nonnull String name) {
        return properties().get(name);
    }

    /**
     * Creates and returns a new {@link BeanBuilder} for building an instance of this type, or returns {@code null} if
     * this type does not support building.
     *
     * @return a new {@link BeanBuilder} for building an instance of this type, or {@code null} if this type does not
     * support building
     */
    @Nullable
    BeanBuilder newBuilder();

    /**
     * Returns the annotation entries on the type described by this {@link BeanType}, ordered by priority.
     * <p>
     * The default introspector collects declared annotations from the type itself, then its superclasses from the
     * nearest to the farthest, and finally its interfaces in declaration order.
     *
     * @return the annotation entries on the type described by this {@link BeanType}
     */
    @Nonnull
    @Immutable
    List<@Nonnull AnnotationEntry<?>> annotations();

    /**
     * Returns the first annotation entry of the given annotation type on this {@link BeanType}, or {@code null} if not
     * found.
     *
     * @param annotationType the annotation type to find
     * @param <A>            the annotation type
     * @return the first annotation entry of the given annotation type, or {@code null} if not found
     */
    default <A extends Annotation> @Nullable AnnotationEntry<A> getAnnotation(
        @Nonnull Class<A> annotationType
    ) {
        return AnnotationEntry.find(annotations(), annotationType);
    }

    /**
     * Returns all annotation entries of the given annotation type on this {@link BeanType}, in priority order.
     *
     * @param annotationType the annotation type to find
     * @param <A>            the annotation type
     * @return all annotation entries of the given annotation type, in priority order
     */
    default <A extends Annotation> @Nonnull @Immutable List<@Nonnull AnnotationEntry<A>> getAnnotations(
        @Nonnull Class<A> annotationType
    ) {
        return AnnotationEntry.findAll(annotations(), annotationType);
    }

    /**
     * Returns whether this {@link BeanType} is equal to the other {@link BeanType}. They are considered equal if, and
     * only if both object types and result from {@link #introspector()} are equal.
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
     * return getTypeName() + "{" +
     *     properties().values().stream()
     *         .map(PropertyType::toString)
     *         .collect(Collectors.joining(", "))
     *     + "}";
     * }</pre>
     *
     * @return a string representation of this {@link BeanType}
     */
    @Nonnull
    String toString();
}
