package internal.annotation;

import org.junit.jupiter.api.extension.ExtendWith;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marks a test that requires a minimum JDK version, such as {@code @RequireJdk(17)}. The test is skipped when the
 * runtime JDK is older.
 * <p>
 * The default and minimum version is {@code 8}. A value less than {@code 8} is clamped to {@code 8}. Tests without this
 * annotation are not gated.
 *
 * @author sunqian
 */
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target({
    ElementType.TYPE,
    ElementType.METHOD,
})
@ExtendWith(RequireJdkCondition.class)
public @interface RequireJdk {

    /**
     * Returns the minimum JDK feature version, such as {@code 17} or {@code 25}. The default and minimum version is
     * {@code 8}. A value less than {@code 8} is clamped to {@code 8}.
     *
     * @return the minimum JDK feature version
     */
    int value() default 8;
}
