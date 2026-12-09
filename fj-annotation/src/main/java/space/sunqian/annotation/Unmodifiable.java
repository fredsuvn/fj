package space.sunqian.annotation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Declares that the annotated element cannot be modified through this reference, while its content may still change:
 * the underlying data may be modified elsewhere, or another thread may modify it.
 * <p>
 * This is weaker than {@link Immutable}. An immutable value never changes; an unmodifiable one cannot be modified
 * through this reference, but may change through another one. A typical case is the unmodifiable view returned by
 * {@link java.util.Collections#unmodifiableList(java.util.List)}: the view rejects modifications, while the list it
 * wraps stays mutable.
 *
 * @author sunqian
 */
@Documented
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
public @interface Unmodifiable {
}
