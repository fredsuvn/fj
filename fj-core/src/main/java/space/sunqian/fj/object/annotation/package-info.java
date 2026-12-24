/**
 * Provides annotation groups and typed annotation details for object processing.
 * <p>
 * {@link AnnotationGroup} collects the annotations on an {@link AnnotatedElement} or combines several groups so the
 * first group takes precedence. Each annotation is wrapped by an {@link AnnotationDetail}; {@link DetailType} selects
 * a custom detail class for an annotation, and {@link DatePatternDetail}, {@link NumberPatternDetail} and
 * {@link SimpleAnnotationDetail} are the built-in detail types.
 * <p>
 * {@link DatePattern} and {@link NumberPattern} in the date and number packages are handled by their dedicated
 * details. For other annotations, a missing or unusable {@link DetailType} falls back to
 * {@link SimpleAnnotationDetail}.
 *
 * @author sunqian
 */
package space.sunqian.fj.object.annotation;

import space.sunqian.fj.base.date.DatePattern;
import space.sunqian.fj.base.number.NumberPattern;

import java.lang.reflect.AnnotatedElement;
