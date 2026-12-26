package space.sunqian.fj.reflect;

import space.sunqian.annotation.Immutable;
import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;

import java.lang.annotation.Annotation;
import java.lang.reflect.AnnotatedElement;
import java.util.List;

/**
 * Represents an annotation instance and the element on which the annotation is declared.
 *
 * @param <A> the annotation type
 * @author sunqian
 */
@Immutable
public interface AnnotationEntry<A extends Annotation> {

    /**
     * Returns a new {@link AnnotationEntry} with the given annotation and element.
     *
     * @param annotation the given annotation
     * @param element    the element on which the annotation is declared
     * @param <A>        the annotation type
     * @return a new {@link AnnotationEntry} with the given annotation and element
     */
    static <A extends Annotation> @Nonnull AnnotationEntry<A> of(
        @Nonnull A annotation, @Nonnull AnnotatedElement element
    ) {
        return AnnotationEntryBack.of(annotation, element);
    }

    /**
     * Returns the entries for the annotations declared on the given element.
     *
     * @param element the given element
     * @return the entries for the annotations declared on the given element
     */
    static @Nonnull @Immutable List<@Nonnull AnnotationEntry<?>> from(@Nonnull AnnotatedElement element) {
        return AnnotationEntryBack.from(element);
    }

    /**
     * Returns the first entry in the given entries whose annotation has the given annotation type, or {@code null} if
     * not found.
     *
     * @param entries        the given annotation entries
     * @param annotationType the annotation type to find
     * @param <A>            the annotation type
     * @return the first entry with the given annotation type, or {@code null} if not found
     */
    static <A extends Annotation> @Nullable AnnotationEntry<A> find(
        @Nonnull List<@Nonnull AnnotationEntry<?>> entries,
        @Nonnull Class<A> annotationType
    ) {
        return AnnotationEntryBack.find(entries, annotationType);
    }

    /**
     * Returns all entries in the given entries whose annotation has the given annotation type, in their original order.
     *
     * @param entries        the given annotation entries
     * @param annotationType the annotation type to find
     * @param <A>            the annotation type
     * @return all entries with the given annotation type, in their original order
     */
    static <A extends Annotation> @Nonnull @Immutable List<@Nonnull AnnotationEntry<A>> findAll(
        @Nonnull List<@Nonnull AnnotationEntry<?>> entries,
        @Nonnull Class<A> annotationType
    ) {
        return AnnotationEntryBack.findAll(entries, annotationType);
    }

    /**
     * Returns the annotation instance.
     *
     * @return the annotation instance
     */
    @Nonnull
    A annotation();

    /**
     * Returns the element on which the annotation is declared.
     *
     * @return the element on which the annotation is declared
     */
    @Nonnull
    AnnotatedElement element();
}
