package space.sunqian.fj.base.date;

import space.sunqian.annotation.Nonnull;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.time.ZoneId;

/**
 * This annotation is used to specify the date pattern to be used:
 * <pre>{@code
 * @DatePattern("yyyy-MM-dd HH:mm:ss")
 * private String date;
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
public @interface DatePattern {

    /**
     * Default date pattern: "yyyy-MM-dd HH:mm:ss.SSS".
     */
    @Nonnull
    String DEFAULT_PATTERN = "yyyy-MM-dd HH:mm:ss.SSS";

    /**
     * The date pattern to be used, default is {@link #DEFAULT_PATTERN}.
     *
     * @return the date pattern to be used, default is {@link #DEFAULT_PATTERN}
     */
    @Nonnull String value() default DEFAULT_PATTERN;

    /**
     * The zone id to be used, default is {@link ZoneId#systemDefault()}.
     *
     * @return the zone id to be used, default is {@link ZoneId#systemDefault()}
     */
    @Nonnull String zoneId() default "";

    /**
     * The locale to be used, default is the default format locale.
     *
     * @return the locale language tag to be used
     */
    @Nonnull String locale() default "";
}
