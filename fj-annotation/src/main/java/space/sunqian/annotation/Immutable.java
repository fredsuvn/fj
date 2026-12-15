package space.sunqian.annotation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import javax.annotation.meta.TypeQualifierNickname;

/**
 * Declares that the annotated element is immutable: its observable state never changes after construction.
 * <p>
 * Immutable objects are inherently thread-safe and may be shared without synchronization.
 *
 * @author sunqian
 */
@Documented
@javax.annotation.concurrent.Immutable
@TypeQualifierNickname
@Retention(RetentionPolicy.RUNTIME)
@Target({
    ElementType.TYPE,
    ElementType.METHOD,
    ElementType.FIELD,
    ElementType.PARAMETER,
    ElementType.LOCAL_VARIABLE,
    ElementType.TYPE_PARAMETER,
    ElementType.TYPE_USE,
})
public @interface Immutable {
}
