package space.sunqian.fj.base.number;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;

import java.math.BigDecimal;
import java.math.BigInteger;

/**
 * Utilities for numbers. This class is backed by {@link NumberFormatter#common()}, which has no pattern and formats
 * numbers with {@link Number#toString()}. The {@link NumberPattern#DEFAULT_PATTERN default number pattern}
 * ({@value NumberPattern#DEFAULT_PATTERN}) applies to {@link NumberPattern} annotations.
 *
 * @author sunqian
 */
public final class NumberKit {

    private static final @Nonnull NumberFormatter defaultFormatter = NumberFormatter.common();

    /**
     * Formats the given number by the default formatter.
     *
     * @param num the given number to format
     * @return the formatted string
     * @throws NumberException if formatting fails
     */
    public static @Nonnull String format(@Nonnull Number num) throws NumberException {
        return defaultFormatter.format(num);
    }

    /**
     * Formats the given number by the default formatter. If the given number is {@code null}, or an exception is thrown
     * during formatting, returns {@code null}.
     *
     * @param num the given number to format, can be {@code null}
     * @return the formatted string, or {@code null} if the given number is {@code null} or an exception is thrown
     * during formatting
     */
    public static @Nullable String formatSafe(@Nullable Number num) {
        return defaultFormatter.formatSafe(num);
    }

    /**
     * Parses the given string to an instance of the specified number type by the default formatter.
     *
     * @param str     the given string
     * @param numType the specified number type
     * @param <T>     the number type
     * @return the parsed number
     * @throws NumberException if parsing fails or the number type is unsupported
     */
    public static <T> @Nonnull T parse(
        @Nonnull CharSequence str, @Nonnull Class<T> numType
    ) throws NumberException {
        return defaultFormatter.parse(str, numType);
    }

    /**
     * Parses the given string to an instance of the specified number type by the default formatter. If the given string
     * is {@code null}, or an exception is thrown during parsing, returns {@code null}.
     *
     * @param str     the given string, can be {@code null}
     * @param numType the specified number type
     * @param <T>     the number type
     * @return the parsed number, or {@code null} if the given string is {@code null} or an exception is thrown during
     * parsing
     */
    public static <T> @Nullable T parseSafe(
        @Nullable CharSequence str, @Nonnull Class<T> numType
    ) {
        return defaultFormatter.parseSafe(str, numType);
    }

    /**
     * Parses the given char sequence to a new {@link Number} by the default formatter. The concrete type is
     * {@link BigDecimal} when the text contains a decimal point or an exponent, otherwise it is {@link Integer} for at
     * most 9 digits, {@link Long} for at most 18 digits, and {@link BigInteger} for more digits. A leading sign is not
     * counted as a digit.
     *
     * @param cs the given char sequence
     * @return a new {@link Number} parsed from the given char sequence
     * @throws NumberException if any error occurs during parsing
     */
    public static @Nonnull Number parseNumber(@Nonnull CharSequence cs) throws NumberException {
        return defaultFormatter.parseNumber(cs);
    }

    /**
     * Parses the given char sequence from the specified start index inclusive to the specified end index exclusive.
     * Only the characters in the slice are parsed, with the same type-selection rules as
     * {@link #parseNumber(CharSequence)} applied to the slice.
     *
     * @param cs    the given char sequence
     * @param start the specified start index, inclusive
     * @param end   the specified end index, exclusive
     * @return a new {@link Number} parsed from the given char sequence slice
     * @throws NumberException if any error occurs during parsing
     */
    public static @Nonnull Number parseNumber(
        @Nonnull CharSequence cs, int start, int end
    ) throws NumberException {
        return defaultFormatter.parseNumber(cs, start, end);
    }

    /**
     * Parses the given string to a {@code byte} by the default formatter.
     *
     * @param str the given string
     * @return the parsed byte
     * @throws NumberException if parsing fails
     */
    public static byte parseByte(@Nonnull CharSequence str) throws NumberException {
        return defaultFormatter.parseByte(str);
    }

    /**
     * Parses the given string to a {@code short} by the default formatter.
     *
     * @param str the given string
     * @return the parsed short
     * @throws NumberException if parsing fails
     */
    public static short parseShort(@Nonnull CharSequence str) throws NumberException {
        return defaultFormatter.parseShort(str);
    }

    /**
     * Parses the given string to a {@code char} by the default formatter.
     *
     * @param str the given string
     * @return the parsed char
     * @throws NumberException if parsing fails
     */
    public static char parseChar(@Nonnull CharSequence str) throws NumberException {
        return defaultFormatter.parseChar(str);
    }

    /**
     * Parses the given string to an {@code int} by the default formatter.
     *
     * @param str the given string
     * @return the parsed int
     * @throws NumberException if parsing fails
     */
    public static int parseInt(@Nonnull CharSequence str) throws NumberException {
        return defaultFormatter.parseInt(str);
    }

    /**
     * Parses the given string to a {@code long} by the default formatter.
     *
     * @param str the given string
     * @return the parsed long
     * @throws NumberException if parsing fails
     */
    public static long parseLong(@Nonnull CharSequence str) throws NumberException {
        return defaultFormatter.parseLong(str);
    }

    /**
     * Parses the given string to a {@code float} by the default formatter.
     *
     * @param str the given string
     * @return the parsed float
     * @throws NumberException if parsing fails
     */
    public static float parseFloat(@Nonnull CharSequence str) throws NumberException {
        return defaultFormatter.parseFloat(str);
    }

    /**
     * Parses the given string to a {@code double} by the default formatter.
     *
     * @param str the given string
     * @return the parsed double
     * @throws NumberException if parsing fails
     */
    public static double parseDouble(@Nonnull CharSequence str) throws NumberException {
        return defaultFormatter.parseDouble(str);
    }

    /**
     * Parses the given string to a new {@link BigInteger} by the default formatter.
     *
     * @param str the given string
     * @return the parsed big integer
     * @throws NumberException if parsing fails
     */
    public static @Nonnull BigInteger parseBigInteger(@Nonnull CharSequence str) throws NumberException {
        return defaultFormatter.parseBigInteger(str);
    }

    /**
     * Parses the given string to a new {@link BigDecimal} by the default formatter.
     *
     * @param str the given string
     * @return the parsed big decimal
     * @throws NumberException if parsing fails
     */
    public static @Nonnull BigDecimal parseBigDecimal(@Nonnull CharSequence str) throws NumberException {
        return defaultFormatter.parseBigDecimal(str);
    }

    /**
     * Converts the given number to an instance of the specified number type by the default formatter.
     *
     * @param num     the given number
     * @param numType the specified number type
     * @param <T>     the number type
     * @return the converted number
     * @throws NumberException if conversion fails
     */
    public static <T> @Nonnull T toNumber(
        @Nonnull Number num, @Nonnull Class<T> numType
    ) throws NumberException {
        return defaultFormatter.toNumber(num, numType);
    }

    /**
     * Converts the given number to a {@code byte} by the default formatter.
     *
     * @param num the given number
     * @return the converted byte
     * @throws NumberException if conversion fails
     */
    public static byte toByte(@Nonnull Number num) throws NumberException {
        return defaultFormatter.toByte(num);
    }

    /**
     * Converts the given number to a {@code short} by the default formatter.
     *
     * @param num the given number
     * @return the converted short
     * @throws NumberException if conversion fails
     */
    public static short toShort(@Nonnull Number num) throws NumberException {
        return defaultFormatter.toShort(num);
    }

    /**
     * Converts the given number to a {@code char} by the default formatter.
     *
     * @param num the given number
     * @return the converted char
     * @throws NumberException if conversion fails
     */
    public static char toChar(@Nonnull Number num) throws NumberException {
        return defaultFormatter.toChar(num);
    }

    /**
     * Converts the given number to an {@code int} by the default formatter.
     *
     * @param num the given number
     * @return the converted int
     * @throws NumberException if conversion fails
     */
    public static int toInt(@Nonnull Number num) throws NumberException {
        return defaultFormatter.toInt(num);
    }

    /**
     * Converts the given number to a {@code long} by the default formatter.
     *
     * @param num the given number
     * @return the converted long
     * @throws NumberException if conversion fails
     */
    public static long toLong(@Nonnull Number num) throws NumberException {
        return defaultFormatter.toLong(num);
    }

    /**
     * Converts the given number to a {@code float} by the default formatter.
     *
     * @param num the given number
     * @return the converted float
     * @throws NumberException if conversion fails
     */
    public static float toFloat(@Nonnull Number num) throws NumberException {
        return defaultFormatter.toFloat(num);
    }

    /**
     * Converts the given number to a {@code double} by the default formatter.
     *
     * @param num the given number
     * @return the converted double
     * @throws NumberException if conversion fails
     */
    public static double toDouble(@Nonnull Number num) throws NumberException {
        return defaultFormatter.toDouble(num);
    }

    /**
     * Converts the given number to an instance of {@link BigInteger} by the default formatter.
     *
     * @param num the given number
     * @return the converted big integer
     * @throws NumberException if conversion fails
     */
    public static @Nonnull BigInteger toBigInteger(@Nonnull Number num) throws NumberException {
        return defaultFormatter.toBigInteger(num);
    }

    /**
     * Converts the given number to an instance of {@link BigDecimal} by the default formatter.
     *
     * @param num the given number
     * @return the converted big decimal
     * @throws NumberException if conversion fails
     */
    public static @Nonnull BigDecimal toBigDecimal(@Nonnull Number num) throws NumberException {
        return defaultFormatter.toBigDecimal(num);
    }

    private NumberKit() {
    }
}
