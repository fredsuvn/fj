package space.sunqian.fj.object.convert;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.annotation.RetainedParam;
import space.sunqian.fj.base.lang.Option;
import space.sunqian.fj.base.lang.OptionKit;
import space.sunqian.fj.object.annotation.AnnotationDetail;
import space.sunqian.fj.object.annotation.DatePatternDetail;
import space.sunqian.fj.object.annotation.NumberPatternDetail;
import space.sunqian.fj.object.bean.PropertyType;
import space.sunqian.fj.reflect.AnnotationEntry;

import java.lang.annotation.Annotation;

/**
 * Utilities for object conversion.
 *
 * @author sunqian
 */
public final class ConvertKit {

    /**
     * Merges the default options with the date formatter and number formatter if they are not null.
     * <p>
     * If both date pattern and number pattern are {@code null}, the default options are returned. If the date pattern
     * is {@code null}, the number formatter is merged with the default options in a new array. If the number pattern is
     * {@code null}, the date formatter is merged with the default options in a new array. If both date pattern and
     * number pattern are not {@code null}, the date formatter and number formatter are merged with the default options
     * in a new array.
     *
     * @param defaultOptions the default options
     * @param datePattern    the date pattern
     * @param numberPattern  the number pattern
     * @return the merged options
     */
    public static @Nonnull Option<?, ?> @Nonnull [] mergeOptions(
        @Nonnull Option<?, ?> @Nonnull @RetainedParam [] defaultOptions,
        @Nullable DatePatternDetail datePattern,
        @Nullable NumberPatternDetail numberPattern
    ) {
        if (datePattern == null) {
            if (numberPattern == null) {
                return defaultOptions;
            } else {
                return OptionKit.mergeOption(defaultOptions, numberPattern.option());
            }
        } else {
            if (numberPattern == null) {
                return OptionKit.mergeOption(defaultOptions, datePattern.option());
            } else {
                return OptionKit.mergeOptions(defaultOptions, datePattern.option(), numberPattern.option());
            }
        }
    }

    /**
     * Returns the annotation detail for the given type from the source property if it exists, otherwise from the
     * destination property.
     *
     * @param annotationType the type of the annotation
     * @param srcProperty    the source property
     * @param dstProperty    the destination property
     * @param <A>            the type of the annotation
     * @param <S>            the type of the annotation detail
     * @return the annotation for the given type from the source property if it exists, otherwise from the destination
     * property
     */
    public static <A extends Annotation, S extends AnnotationDetail<A>> @Nullable S annotationDetailFor(
        @Nonnull Class<A> annotationType,
        @Nonnull PropertyType srcProperty,
        @Nonnull PropertyType dstProperty
    ) {
        AnnotationEntry<A> dstAnnotation = dstProperty.getAnnotation(annotationType);
        if (dstAnnotation != null) {
            return AnnotationDetail.newDetail(dstAnnotation.annotation());
        }
        AnnotationEntry<A> srcAnnotation = srcProperty.getAnnotation(annotationType);
        return srcAnnotation == null ? null : AnnotationDetail.newDetail(srcAnnotation.annotation());
    }

    private ConvertKit() {
    }
}
