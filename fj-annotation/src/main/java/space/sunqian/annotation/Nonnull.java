package space.sunqian.annotation;

import javax.annotation.meta.TypeQualifierNickname;
import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Declares that the annotated element must not be null.
 * <p>
 * This annotation is a JSR-305 type qualifier nickname for {@link javax.annotation.Nonnull}, so tools that understand
 * JSR-305 treat the two as equivalent.
 *
 * @author sunqian
 */
@Documented
@javax.annotation.Nonnull
@Retention(RetentionPolicy.RUNTIME)
@TypeQualifierNickname
@Target({
    ElementType.METHOD,
    ElementType.FIELD,
    ElementType.PARAMETER,
    ElementType.LOCAL_VARIABLE,
    ElementType.TYPE_PARAMETER,
    ElementType.TYPE_USE,
})
public @interface Nonnull {
}
