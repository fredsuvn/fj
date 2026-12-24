package space.sunqian.fj.object.annotation;

import space.sunqian.annotation.Immutable;
import space.sunqian.annotation.Nonnull;
import space.sunqian.fj.base.lang.Option;
import space.sunqian.fj.base.number.NumberFormatter;
import space.sunqian.fj.base.number.NumberPattern;
import space.sunqian.fj.object.convert.ConvertOption;

import java.util.Locale;

/**
 * The detail info of the {@link NumberPattern} annotation.
 *
 * @author sunqian
 */
@Immutable
public final class NumberPatternDetail implements AnnotationDetail<NumberPattern> {

    private final @Nonnull NumberPattern pattern;
    private final @Nonnull NumberFormatter formatter;
    private final @Nonnull Option<?, ?> option;

    /**
     * Constructs with the specified instance of the {@link NumberPattern} annotation.
     *
     * @param pattern the specified instance of the {@link NumberPattern} annotation
     */
    public NumberPatternDetail(@Nonnull NumberPattern pattern) {
        this.pattern = pattern;
        this.formatter = pattern.locale().isEmpty()
            ? NumberFormatter.ofPattern(pattern.value())
            : NumberFormatter.ofPattern(pattern.value(), Locale.forLanguageTag(pattern.locale()));
        this.option = Option.of(ConvertOption.NUMBER_FORMATTER, formatter);
    }

    /**
     * Returns the instance of the {@link NumberPattern} annotation.
     *
     * @return the instance of the {@link NumberPattern} annotation
     */
    @Override
    public @Nonnull NumberPattern annotation() {
        return pattern;
    }

    /**
     * Returns the formatter parsed from the {@link NumberPattern} annotation.
     *
     * @return the formatter parsed from the {@link NumberPattern} annotation
     */
    public @Nonnull NumberFormatter formatter() {
        return formatter;
    }

    /**
     * Returns an {@link Option} instance of which key is {@link ConvertOption#NUMBER_FORMATTER}, and value is
     * {@link #formatter()}.
     *
     * @return an {@link Option} instance of which key is {@link ConvertOption#NUMBER_FORMATTER}, and value is
     * {@link #formatter()}
     */
    public @Nonnull Option<?, ?> option() {
        return option;
    }
}
