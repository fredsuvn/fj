package space.sunqian.fj.base.number;

import space.sunqian.annotation.Nonnull;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * This annotation is used to specify the number pattern to be used:
 * <pre>{@code
 * @NumberPattern("#.000")
 * private BigDecimal number;
 * }</pre>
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
    ElementType.TYPE_USE,
})
public @interface NumberPattern {

    /**
     * Default number pattern: "#.00".
     */
    @Nonnull
    String DEFAULT_PATTERN = "#.00";

    /**
     * The number pattern to be used, default is {@link #DEFAULT_PATTERN}.
     *
     * @return the number pattern to be used, default is {@link #DEFAULT_PATTERN}
     */
    @Nonnull String value() default DEFAULT_PATTERN;

    /**
     * The locale to be used, default is the default format locale.
     *
     * @return the locale language tag to be used
     */
    @Nonnull String locale() default "";
}
