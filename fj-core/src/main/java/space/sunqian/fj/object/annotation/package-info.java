/**
 * Provides annotation groups and annotation details for object related operations, such as conversion and copying.
 * <p>
 * The package contains:
 * <ul>
 *     <li>annotation customization: {@link DetailType};</li>
 *     <li>annotation grouping: {@link AnnotationGroup};</li>
 *     <li>annotation details: {@link AnnotationDetail}, {@link DatePatternDetail}, {@link NumberPatternDetail} and
 *     {@link SimpleAnnotationDetail}.</li>
 * </ul>
 * The shared pattern annotations are {@link DatePattern} in the date package and {@link NumberPattern} in the number
 * package.
 *
 * <h2>Annotation groups and details</h2>
 * <p>
 * {@link AnnotationGroup} collects the annotations on an {@link java.lang.reflect.AnnotatedElement} or combines
 * several groups, while each annotation is wrapped by an {@link AnnotationDetail} that exposes its parsed values:
 * <pre>{@code
 * AnnotationGroup group = AnnotationGroup.from(field);
 * DatePatternDetail detail = group.detail(DatePatternDetail.class);
 * DateFormatter formatter = detail.formatter();
 * }</pre>
 *
 * @author sunqian
 */
package space.sunqian.fj.object.annotation;

import space.sunqian.fj.base.date.DatePattern;
import space.sunqian.fj.base.number.NumberPattern;
