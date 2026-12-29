package space.sunqian.fj.object.bean;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.fj.invoke.Invocable;
import space.sunqian.fj.reflect.AnnotationEntry;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

/**
 * A builder for configuring a property while building a {@link BeanType} with {@link BeanTypeBuilder}.
 * <p>
 * A {@link PropertyTypeBuilder} is created and registered by {@link BeanTypeBuilder#property(String, Type)}. It is a
 * single-use, non-thread-safe builder whose values are frozen when the owning {@link BeanTypeBuilder} is built.
 *
 * @author sunqian
 */
public final class PropertyTypeBuilder {

    private final @Nonnull String name;
    private final @Nonnull Type genericType;
    private @Nullable Method getterMethod;
    private @Nullable Invocable getter;
    private @Nullable Method setterMethod;
    private @Nullable Invocable setter;
    private @Nullable Field field;
    private final @Nonnull List<@Nonnull AnnotationEntry<?>> annotations = new ArrayList<>();

    PropertyTypeBuilder(@Nonnull String name, @Nonnull Type genericType) {
        this.name = name;
        this.genericType = genericType;
    }

    /**
     * Sets the getter method and invocable of this property.
     *
     * @param getterMethod the getter method, may be {@code null}
     * @param getter       the getter invocable, may be {@code null}
     * @return this builder
     */
    public @Nonnull PropertyTypeBuilder getter(
        @Nullable Method getterMethod,
        @Nullable Invocable getter
    ) {
        this.getterMethod = getterMethod;
        this.getter = getter;
        return this;
    }

    /**
     * Sets the setter method and invocable of this property.
     *
     * @param setterMethod the setter method, may be {@code null}
     * @param setter       the setter invocable, may be {@code null}
     * @return this builder
     */
    public @Nonnull PropertyTypeBuilder setter(
        @Nullable Method setterMethod,
        @Nullable Invocable setter
    ) {
        this.setterMethod = setterMethod;
        this.setter = setter;
        return this;
    }

    /**
     * Sets the backing field of this property.
     *
     * @param field the backing field, may be {@code null}
     * @return this builder
     */
    public @Nonnull PropertyTypeBuilder field(@Nullable Field field) {
        this.field = field;
        return this;
    }

    /**
     * Adds the given annotation entry.
     *
     * @param annotation the given annotation entry
     * @return this builder
     */
    public @Nonnull PropertyTypeBuilder annotation(@Nonnull AnnotationEntry<?> annotation) {
        annotations.add(annotation);
        return this;
    }

    /**
     * Adds all given annotation entries in order.
     *
     * @param annotations the given annotation entries
     * @return this builder
     */
    public @Nonnull PropertyTypeBuilder annotations(
        @Nonnull List<? extends AnnotationEntry<?>> annotations
    ) {
        this.annotations.addAll(annotations);
        return this;
    }

    @Nonnull String name() {
        return name;
    }

    @Nonnull Type genericType() {
        return genericType;
    }

    @Nullable Method getterMethod() {
        return getterMethod;
    }

    @Nullable Invocable getter() {
        return getter;
    }

    @Nullable Method setterMethod() {
        return setterMethod;
    }

    @Nullable Invocable setter() {
        return setter;
    }

    @Nullable Field field() {
        return field;
    }

    @Nonnull List<@Nonnull AnnotationEntry<?>> annotations() {
        return annotations;
    }
}
