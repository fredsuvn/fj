package space.sunqian.fj.object.bean;

import space.sunqian.annotation.Immutable;
import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.fj.invoke.Invocable;
import space.sunqian.fj.reflect.AnnotationEntry;

import java.lang.annotation.Annotation;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Type;
import java.util.List;

/**
 * This interface represents the property meta info of {@link BeanType}. It is very similar to the simple property of
 * <a href="https://www.oracle.com/java/technologies/javase/javabeans-spec.html">JavaBeans</a>.
 * <p>
 * Two {@link PropertyType}s are considered equal if, and only if both their names and owners are equal.
 *
 * @author sunqian
 */
@Immutable
public interface PropertyType extends ModelType {

    /**
     * Returns the name of this property.
     *
     * @return the name of this property
     */
    @Nonnull
    String name();

    /**
     * Returns the type of this property.
     *
     * @return the type of this property
     */
    @Nonnull
    Type genericType();

    /**
     * Returns the owner {@link BeanType} of this property.
     *
     * @return the owner {@link BeanType} of this property
     */
    @Nonnull
    BeanType owner();

    /**
     * Returns whether this property is readable.
     *
     * @return whether this property is readable
     */
    default boolean isReadable() {
        return getter() != null;
    }

    /**
     * Returns whether this property is writable.
     *
     * @return whether this property is writable
     */
    default boolean isWritable() {
        return setter() != null;
    }

    /**
     * Returns the annotation entries of this property, ordered by priority.
     * <p>
     * For a property discovered from methods and fields, getter annotations come first, then overridden getter
     * declarations, then setter annotations, overridden setter declarations, and finally the nearest backing field.
     *
     * @return the annotation entries of this property
     */
    @Nonnull
    @Immutable
    List<@Nonnull AnnotationEntry<?>> annotations();

    /**
     * Returns the first annotation entry of the given annotation type on this property, or {@code null} if not found.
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
     * Returns all annotation entries of the given annotation type on this property, in priority order.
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
     * Returns the method backing the {@link #getter()}, or {@code null} if it doesn't have a getter.
     *
     * @return the method backing the {@link #getter()}, or {@code null} if it doesn't have a getter
     */
    @Nullable
    Method getterMethod();

    /**
     * Returns the method backing the {@link #setter()}, or {@code null} if it doesn't have a setter.
     *
     * @return the method backing the {@link #setter()}, or {@code null} if it doesn't have a setter
     */
    @Nullable
    Method setterMethod();

    /**
     * Returns the field backing this property, or {@code null} if it doesn't exist.
     *
     * @return the field backing this property, or {@code null} if it doesn't exist
     */
    @Nullable
    Field field();

    /**
     * Returns an invocable getter to read the value of this property, or {@code null} if it doesn't have a getter.
     *
     * @return an invocable getter to read the value of this property, or {@code null} if it doesn't have a getter
     */
    @Nullable
    Invocable getter();

    /**
     * Returns an invocable setter to write the value of this property, or {@code null} if it doesn't have a setter.
     *
     * @return an invocable setter to write the value of this property, or {@code null} if it doesn't have a setter
     */
    @Nullable
    Invocable setter();

    /**
     * Returns the property value of the specified instance.
     *
     * @param inst the specified instance
     * @return the property value of the specified instance
     * @throws BeanException if this property is not readable
     */
    default @Nullable Object getValue(@Nonnull Object inst) throws BeanException {
        Invocable getter = getter();
        if (getter == null) {
            throw new BeanException("The property is not readable: " + name() + ".");
        }
        return getter.invoke(inst);
    }

    /**
     * Sets the property value of the specified instance.
     *
     * @param inst  the specified instance
     * @param value the property value
     * @throws BeanException if this property is not writable
     */
    default void setValue(@Nonnull Object inst, @Nullable Object value) throws BeanException {
        Invocable setter = setter();
        if (setter == null) {
            throw new BeanException("The property is not writable: " + name() + ".");
        }
        setter.invoke(inst, value);
    }

    /**
     * Returns whether this {@link PropertyType} is equal to the other {@link PropertyType}. They are considered equal
     * if, and only if both their names and owners are equal.
     *
     * @param other the other {@link PropertyType}
     * @return whether this {@link PropertyType} is equal to the other {@link PropertyType}
     */
    boolean equals(Object other);

    /**
     * Returns the hash code of this {@link PropertyType}. The hash code is generated via {@link #name()} and
     * {@link #owner()} like following codes:
     * <pre>{@code
     * int result = 1;
     * result = 31 * result + name().hashCode();
     * result = 31 * result + owner().hashCode();
     * return result;
     * }</pre>
     *
     * @return the hash code of this {@link PropertyType}
     */
    int hashCode();

    /**
     * Returns a string representation of this {@link PropertyType}. The string is generated like following codes:
     * <pre>{@code
     * return name() + ": " + genericType().getTypeName();
     * }</pre>
     *
     * @return a string representation of this {@link PropertyType}
     */
    @Nonnull
    String toString();
}
