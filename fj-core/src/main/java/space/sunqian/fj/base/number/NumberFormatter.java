package space.sunqian.fj.base.number;

import space.sunqian.annotation.CachedResult;
import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.annotation.RetainedParam;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.function.Supplier;

/**
 * Formats numbers as strings, parses strings as numbers, and converts numbers between number types.
 * <p>
 * The {@link #common()} formatter has no pattern and formats numbers with {@link Number#toString()}. The
 * {@link NumberPattern#DEFAULT_PATTERN default number pattern} ({@value NumberPattern#DEFAULT_PATTERN}) applies to
 * {@link NumberPattern} annotations.
 * <p>
 * A formatter returned by {@link #ofPattern(String)} or {@link #newFormatter(String)} uses a separate
 * {@link DecimalFormat} for each thread and is safe for concurrent use. A formatter returned by
 * {@link #newFormatter(Supplier)} obtains its {@link NumberFormat} from its supplier for every operation; its thread
 * safety therefore depends on the supplier, which must provide a format confined to the calling thread or otherwise
 * safe for concurrent use.
 *
 * @author sunqian
 */
public interface NumberFormatter {

    /**
     * Returns the common {@link NumberFormatter}, a singleton. It formats a number with {@link Number#toString()},
     * parses a string to the requested numeric type with {@link #parse(CharSequence, Class)}, returns a naturally typed
     * {@link Number} with {@link #parseNumber(CharSequence)}, and converts numbers with
     * {@link NumberKit#toNumber(Number, Class)}.
     *
     * @return a common {@link NumberFormatter}
     */
    @CachedResult
    static @Nonnull NumberFormatter common() {
        return NumberBack.common();
    }

    /**
     * Returns the shared {@link NumberFormatter} for the given pattern, creating it if necessary. The returned
     * formatter uses a separate {@link DecimalFormat} for each thread and is safe for concurrent use.
     * The locale of the returned formatter is the default format locale.
     *
     * @param pattern the number format pattern
     * @return the shared {@link NumberFormatter} for the given pattern
     * @throws IllegalArgumentException if the pattern is invalid
     */
    @CachedResult
    static @Nonnull NumberFormatter ofPattern(@Nonnull String pattern) throws IllegalArgumentException {
        return NumberBack.getFormatter(pattern);
    }

    /**
     * Returns the shared {@link NumberFormatter} for the given pattern and locale, creating it if necessary. The
     * returned formatter uses a separate {@link DecimalFormat} for each thread and is safe for concurrent use.
     *
     * @param pattern the number format pattern
     * @param locale  the locale of the returned formatter
     * @return the shared {@link NumberFormatter} for the given pattern and locale
     * @throws IllegalArgumentException if the pattern is invalid
     */
    @CachedResult
    static @Nonnull NumberFormatter ofPattern(
        @Nonnull String pattern, @Nonnull Locale locale
    ) throws IllegalArgumentException {
        return NumberBack.getFormatter(pattern, locale);
    }

    /**
     * Returns a new {@link NumberFormatter} for the given pattern. The returned formatter uses a separate
     * {@link DecimalFormat} for each thread and is safe for concurrent use.
     * The locale of the returned formatter is the default format locale.
     *
     * @param pattern the number format pattern
     * @return a new {@link NumberFormatter} for the given pattern
     * @throws IllegalArgumentException if the pattern is invalid
     */
    static @Nonnull NumberFormatter newFormatter(@Nonnull String pattern) throws IllegalArgumentException {
        return NumberBack.newFormatter(pattern);
    }

    /**
     * Returns a new {@link NumberFormatter} for the given pattern and locale. The returned formatter uses a separate
     * {@link DecimalFormat} for each thread and is safe for concurrent use.
     *
     * @param pattern the number format pattern
     * @param locale  the locale of the returned formatter
     * @return a new {@link NumberFormatter} for the given pattern and locale
     * @throws IllegalArgumentException if the pattern is invalid
     */
    static @Nonnull NumberFormatter newFormatter(
        @Nonnull String pattern, @Nonnull Locale locale
    ) throws IllegalArgumentException {
        return NumberBack.newFormatter(pattern, locale);
    }

    /**
     * Returns a new {@link NumberFormatter} backed by the given supplier. The supplier is called for each operation
     * to obtain the format to use. The returned formatter is safe for concurrent use only if the supplier returns a
     * format confined to the calling thread or otherwise safe for concurrent use.
     *
     * @param supplier the supplier of the number format, called for each operation
     * @return a new {@link NumberFormatter} backed by the given supplier
     */
    static @Nonnull NumberFormatter newFormatter(
        @Nonnull @RetainedParam Supplier<? extends @Nonnull NumberFormat> supplier
    ) {
        return NumberBack.newFormatter(supplier);
    }

    /**
     * Formats the given number.
     *
     * @param num the given number to format
     * @return the formatted string
     * @throws NumberException if formatting fails
     */
    @Nonnull
    String format(@Nonnull Number num) throws NumberException;

    /**
     * Formats the given number. If the given number is {@code null}, or an exception is thrown during formatting,
     * returns {@code null}.
     *
     * @param num the given number to format, can be {@code null}
     * @return the formatted string, or {@code null} if the given number is {@code null} or an exception is thrown
     * during formatting
     */
    default @Nullable String formatSafe(@Nullable Number num) {
        if (num == null) {
            return null;
        }
        try {
            return format(num);
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Parses the given number string to an instance of the specified number type. The whole string must be consumed
     * as a number; otherwise an instance of {@link NumberException} is thrown.
     *
     * @param numStr  the given number string to parse
     * @param numType the specified number type
     * @param <T>     the number type
     * @return the parsed number instance
     * @throws NumberException if the string is not a complete number, the number type is unsupported, or the value
     *                          cannot be represented by the number type
     */
    <T> @Nonnull T parse(@Nonnull CharSequence numStr, @Nonnull Class<T> numType) throws NumberException;

    /**
     * Parses the given number string to an instance of the specified number type. If the given number string is
     * {@code null}, or an exception is thrown during parsing, returns {@code null}.
     *
     * @param numStr  the given number string to parse, can be {@code null}
     * @param numType the specified number type
     * @param <T>     the number type
     * @return the parsed number instance, or {@code null} if the given number string is {@code null} or an exception
     * is thrown during parsing
     */
    default <T> @Nullable T parseSafe(
        @Nullable CharSequence numStr, @Nonnull Class<T> numType
    ) {
        if (numStr == null) {
            return null;
        }
        try {
            return parse(numStr, numType);
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Parses the given number string to a new {@link Number}. The whole string must be consumed as a number;
     * otherwise an instance of {@link NumberException} is thrown. The concrete type of the returned number is
     * determined by this formatter.
     *
     * @param numStr the given number string to parse
     * @return the parsed number
     * @throws NumberException if the string is not a complete number
     */
    @Nonnull
    Number parseNumber(@Nonnull CharSequence numStr) throws NumberException;

    /**
     * Parses the given range of the given number string to a new {@link Number}. Only the characters from {@code start}
     * inclusive to {@code end} exclusive are parsed.
     *
     * @param numStr the given number string
     * @param start  the specified start index, inclusive
     * @param end    the specified end index, exclusive
     * @return the parsed number
     * @throws NumberException if the range is invalid or is not a complete number
     */
    default @Nonnull Number parseNumber(
        @Nonnull CharSequence numStr, int start, int end
    ) throws NumberException {
        try {
            return parseNumber(numStr.subSequence(start, end));
        } catch (NumberException e) {
            throw e;
        } catch (Exception e) {
            throw new NumberException(e);
        }
    }

    /**
     * Parses the given number string to a {@code byte}.
     *
     * @param numStr the given number string to parse
     * @return the parsed byte
     * @throws NumberException if parsing fails
     */
    default byte parseByte(@Nonnull CharSequence numStr) throws NumberException {
        return parse(numStr, byte.class);
    }

    /**
     * Parses the given number string to a {@code short}.
     *
     * @param numStr the given number string to parse
     * @return the parsed short
     * @throws NumberException if parsing fails
     */
    default short parseShort(@Nonnull CharSequence numStr) throws NumberException {
        return parse(numStr, short.class);
    }

    /**
     * Parses the given number string to a {@code char}.
     *
     * @param numStr the given number string to parse
     * @return the parsed char
     * @throws NumberException if parsing fails
     */
    default char parseChar(@Nonnull CharSequence numStr) throws NumberException {
        return parse(numStr, char.class);
    }

    /**
     * Parses the given number string to an {@code int}.
     *
     * @param numStr the given number string to parse
     * @return the parsed int
     * @throws NumberException if parsing fails
     */
    default int parseInt(@Nonnull CharSequence numStr) throws NumberException {
        return parse(numStr, int.class);
    }

    /**
     * Parses the given number string to a {@code long}.
     *
     * @param numStr the given number string to parse
     * @return the parsed long
     * @throws NumberException if parsing fails
     */
    default long parseLong(@Nonnull CharSequence numStr) throws NumberException {
        return parse(numStr, long.class);
    }

    /**
     * Parses the given number string to a {@code float}.
     *
     * @param numStr the given number string to parse
     * @return the parsed float
     * @throws NumberException if parsing fails
     */
    default float parseFloat(@Nonnull CharSequence numStr) throws NumberException {
        return parse(numStr, float.class);
    }

    /**
     * Parses the given number string to a {@code double}.
     *
     * @param numStr the given number string to parse
     * @return the parsed double
     * @throws NumberException if parsing fails
     */
    default double parseDouble(@Nonnull CharSequence numStr) throws NumberException {
        return parse(numStr, double.class);
    }

    /**
     * Parses the given number string to a new {@link BigInteger}.
     *
     * @param numStr the given number string to parse
     * @return the parsed big integer
     * @throws NumberException if parsing fails
     */
    default @Nonnull BigInteger parseBigInteger(
        @Nonnull CharSequence numStr
    ) throws NumberException {
        return parse(numStr, BigInteger.class);
    }

    /**
     * Parses the given number string to a new {@link BigDecimal}.
     *
     * @param numStr the given number string to parse
     * @return the parsed big decimal
     * @throws NumberException if parsing fails
     */
    default @Nonnull BigDecimal parseBigDecimal(
        @Nonnull CharSequence numStr
    ) throws NumberException {
        return parse(numStr, BigDecimal.class);
    }

    /**
     * Converts the given number to an instance of the specified number type.
     *
     * @param num     the given number to convert
     * @param numType the specified number type
     * @param <T>     the number type
     * @return the converted number
     * @throws NumberException if conversion fails
     */
    <T> @Nonnull T toNumber(
        @Nonnull Number num, @Nonnull Class<T> numType
    ) throws NumberException;

    /**
     * Converts the given number to a {@code byte}.
     *
     * @param num the given number to convert
     * @return the converted byte
     * @throws NumberException if conversion fails
     */
    default byte toByte(@Nonnull Number num) throws NumberException {
        return toNumber(num, byte.class);
    }

    /**
     * Converts the given number to a {@code short}.
     *
     * @param num the given number to convert
     * @return the converted short
     * @throws NumberException if conversion fails
     */
    default short toShort(@Nonnull Number num) throws NumberException {
        return toNumber(num, short.class);
    }

    /**
     * Converts the given number to a {@code char}.
     *
     * @param num the given number to convert
     * @return the converted char
     * @throws NumberException if conversion fails
     */
    default char toChar(@Nonnull Number num) throws NumberException {
        return toNumber(num, char.class);
    }

    /**
     * Converts the given number to an {@code int}.
     *
     * @param num the given number to convert
     * @return the converted int
     * @throws NumberException if conversion fails
     */
    default int toInt(@Nonnull Number num) throws NumberException {
        return toNumber(num, int.class);
    }

    /**
     * Converts the given number to a {@code long}.
     *
     * @param num the given number to convert
     * @return the converted long
     * @throws NumberException if conversion fails
     */
    default long toLong(@Nonnull Number num) throws NumberException {
        return toNumber(num, long.class);
    }

    /**
     * Converts the given number to a {@code float}.
     *
     * @param num the given number to convert
     * @return the converted float
     * @throws NumberException if conversion fails
     */
    default float toFloat(@Nonnull Number num) throws NumberException {
        return toNumber(num, float.class);
    }

    /**
     * Converts the given number to a {@code double}.
     *
     * @param num the given number to convert
     * @return the converted double
     * @throws NumberException if conversion fails
     */
    default double toDouble(@Nonnull Number num) throws NumberException {
        return toNumber(num, double.class);
    }

    /**
     * Converts the given number to an instance of {@link BigInteger}.
     *
     * @param num the given number to convert
     * @return the converted big integer
     * @throws NumberException if conversion fails
     */
    default @Nonnull BigInteger toBigInteger(@Nonnull Number num) throws NumberException {
        return toNumber(num, BigInteger.class);
    }

    /**
     * Converts the given number to an instance of {@link BigDecimal}.
     *
     * @param num the given number to convert
     * @return the converted big decimal
     * @throws NumberException if conversion fails
     */
    default @Nonnull BigDecimal toBigDecimal(@Nonnull Number num) throws NumberException {
        return toNumber(num, BigDecimal.class);
    }
}
