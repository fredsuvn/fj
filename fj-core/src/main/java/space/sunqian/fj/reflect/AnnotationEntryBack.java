package space.sunqian.fj.reflect;

import space.sunqian.annotation.Immutable;
import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.fj.Fj;

import java.lang.annotation.Annotation;
import java.lang.reflect.AnnotatedElement;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

final class AnnotationEntryBack {

    static <A extends Annotation> @Nonnull AnnotationEntry<A> of(
        @Nonnull A annotation, @Nonnull AnnotatedElement element
    ) {
        return new EntryImpl<>(annotation, element);
    }

    static @Nonnull List<@Nonnull AnnotationEntry<?>> from(@Nonnull AnnotatedElement element) {
        Annotation[] annotations = element.getDeclaredAnnotations();
        if (annotations.length == 0) {
            return Collections.emptyList();
        }
        List<AnnotationEntry<?>> entries = new ArrayList<>(annotations.length);
        for (Annotation annotation : annotations) {
            entries.add(of(annotation, element));
        }
        return Collections.unmodifiableList(entries);
    }

    static <A extends Annotation> @Nullable AnnotationEntry<A> find(
        @Nonnull List<@Nonnull AnnotationEntry<?>> entries, @Nonnull Class<A> annotationType
    ) {
        for (AnnotationEntry<?> entry : entries) {
            if (entry.annotation().annotationType().equals(annotationType)) {
                return Fj.as(entry);
            }
        }
        return null;
    }

    static <A extends Annotation> @Nonnull List<@Nonnull AnnotationEntry<A>> findAll(
        @Nonnull List<@Nonnull AnnotationEntry<?>> entries, @Nonnull Class<A> annotationType
    ) {
        List<AnnotationEntry<A>> matches = new ArrayList<>();
        for (AnnotationEntry<?> entry : entries) {
            if (entry.annotation().annotationType().equals(annotationType)) {
                matches.add(Fj.as(entry));
            }
        }
        if (matches.isEmpty()) {
            return Collections.emptyList();
        }
        return Collections.unmodifiableList(matches);
    }

    @Immutable
    private static final class EntryImpl<A extends Annotation> implements AnnotationEntry<A> {

        private final @Nonnull A annotation;
        private final @Nonnull AnnotatedElement element;

        private EntryImpl(@Nonnull A annotation, @Nonnull AnnotatedElement element) {
            this.annotation = annotation;
            this.element = element;
        }

        @Override
        public @Nonnull A annotation() {
            return annotation;
        }

        @Override
        public @Nonnull AnnotatedElement element() {
            return element;
        }
    }

    private AnnotationEntryBack() {
    }
}
