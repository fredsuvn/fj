package space.sunqian.fj.object.bean;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.fj.reflect.AnnotationEntry;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * A builder for custom {@link BeanIntrospector} implementations to construct a {@link BeanType}.
 *
 * @author sunqian
 */
public final class BeanTypeBuilder {

    private final @Nonnull Type type;
    private final @Nonnull Map<@Nonnull String, @Nonnull PropertyTypeBuilder> properties = new LinkedHashMap<>();
    private final @Nonnull List<@Nonnull AnnotationEntry<?>> annotations = new ArrayList<>();
    private @Nullable Function<@Nonnull BeanType, ? extends BeanBuilder> builderFactory;

    private BeanTypeBuilder(@Nonnull Type type) {
        this.type = type;
    }

    /**
     * Returns a new {@link BeanTypeBuilder} for the given type.
     *
     * @param type the given type
     * @return a new {@link BeanTypeBuilder} for the given type
     */
    public static @Nonnull BeanTypeBuilder of(@Nonnull Type type) {
        return new BeanTypeBuilder(type);
    }

    /**
     * Adds a property with the given name and generic type, and returns its builder. A property with the same name
     * will be replaced.
     *
     * @param name        the property name
     * @param genericType the generic type of the property
     * @return the builder for the added property
     */
    public @Nonnull PropertyTypeBuilder property(@Nonnull String name, @Nonnull Type genericType) {
        PropertyTypeBuilder property = new PropertyTypeBuilder(name, genericType);
        properties.put(name, property);
        return property;
    }

    /**
     * Adds the given annotation entry.
     *
     * @param annotation the given annotation entry
     * @return this builder
     */
    public @Nonnull BeanTypeBuilder annotation(@Nonnull AnnotationEntry<?> annotation) {
        annotations.add(annotation);
        return this;
    }

    /**
     * Adds all given annotation entries in order.
     *
     * @param annotations the given annotation entries
     * @return this builder
     */
    public @Nonnull BeanTypeBuilder annotations(@Nonnull List<? extends AnnotationEntry<?>> annotations) {
        this.annotations.addAll(annotations);
        return this;
    }

    /**
     * Sets the factory to create {@link BeanBuilder} sessions for the built {@link BeanType}.
     *
     * @param builderFactory the factory to create {@link BeanBuilder} sessions
     * @return this builder
     */
    public @Nonnull BeanTypeBuilder builder(
        @Nonnull Function<@Nonnull BeanType, ? extends BeanBuilder> builderFactory
    ) {
        this.builderFactory = builderFactory;
        return this;
    }

    /**
     * Builds and returns the {@link BeanType} with the given introspector.
     *
     * @param introspector the introspector which built this type
     * @return the {@link BeanType} with the given introspector
     */
    public @Nonnull BeanType build(@Nonnull BeanIntrospector introspector) {
        return BeanTypeBack.newBeanType(introspector, type, properties, annotations, builderFactory);
    }
}
