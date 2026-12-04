package space.sunqian.annotation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marks a type, method, or package as internal API.
 * <p>
 * Internal API is intended for use only by this library and related libraries. It is not part of the public API and may
 * change or be removed without notice.
 *
 * @author sunqian
 */
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target({
    ElementType.TYPE,
    ElementType.METHOD,
    ElementType.PACKAGE,
})
public @interface Internal {
}
