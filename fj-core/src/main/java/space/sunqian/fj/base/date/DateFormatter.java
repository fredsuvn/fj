package space.sunqian.fj.base.date;

import space.sunqian.annotation.CachedResult;
import space.sunqian.annotation.Immutable;
import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.annotation.ThreadSafe;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAccessor;
import java.util.Date;
import java.util.Locale;

/**
 * Formatter for time and date. It has a zone ({@link #zoneId()}), used as a fallback when a value does not contain
 * zone or offset information, and a locale ({@link #locale()}), used by the underlying formatter for localized text.
 * Its implementations are immutable and thread-safe.
 * The default formatter uses the {@link DatePattern#DEFAULT_PATTERN default date pattern}
 * ({@value DatePattern#DEFAULT_PATTERN}).
 *
 * @author sunqian
 */
@Immutable
@ThreadSafe
public interface DateFormatter {

    /**
     * Returns the default {@link DateFormatter}, whose pattern is the
     * {@link DatePattern#DEFAULT_PATTERN default date pattern} ({@value DatePattern#DEFAULT_PATTERN}), whose zone is
     * {@link ZoneId#systemDefault()}, and whose locale is the default format locale at initialization.
     *
     * @return the default {@link DateFormatter}
     */
    @CachedResult
    static @Nonnull DateFormatter defaultFormatter() {
        return DateBack.defaultFormatter();
    }

    /**
     * Returns an instance of {@link DateFormatter} based on the given pattern. The zone info of the returned instance
     * is {@link ZoneId#systemDefault()}, and its locale is the default format locale.
     * <p>
     * The returned instance supports {@link Date}, {@link Instant}, {@link LocalDateTime}, {@link ZonedDateTime},
     * {@link OffsetDateTime}, {@link LocalDate} and {@link LocalTime}. And its underlying formatter is from
     * {@link DateTimeFormatter#ofPattern(String)}.
     *
     * @param pattern the given pattern
     * @return an instance of {@link DateFormatter} based on the given pattern
     * @throws DateException if the pattern is invalid
     */
    @CachedResult
    static @Nonnull DateFormatter ofPattern(@Nonnull String pattern) throws DateException {
        return DateBack.ofPattern(pattern);
    }

    /**
     * Returns an instance of {@link DateFormatter} based on the given pattern.
     * The locale of the returned instance is the default format locale.
     * <p>
     * The returned instance supports {@link Date}, {@link Instant}, {@link LocalDateTime}, {@link ZonedDateTime},
     * {@link OffsetDateTime}, {@link LocalDate} and {@link LocalTime}. And its underlying formatter is from
     * {@link DateTimeFormatter#ofPattern(String)}.
     *
     * @param pattern the given pattern
     * @param zoneId  the zone info of the returned instance
     * @return an instance of {@link DateFormatter} based on the given pattern
     * @throws DateException if the pattern is invalid
     */
    @CachedResult
    static @Nonnull DateFormatter ofPattern(
        @Nonnull String pattern, @Nonnull ZoneId zoneId
    ) throws DateException {
        return DateBack.ofPattern(pattern, zoneId);
    }

    /**
     * Returns an instance of {@link DateFormatter} based on the given pattern and locale. The zone info of the returned
     * instance is {@link ZoneId#systemDefault()}.
     *
     * @param pattern the given pattern
     * @param locale  the locale of the returned instance
     * @return an instance of {@link DateFormatter} based on the given pattern and locale
     * @throws DateException if the pattern is invalid
     */
    @CachedResult
    static @Nonnull DateFormatter ofPattern(
        @Nonnull String pattern, @Nonnull Locale locale
    ) throws DateException {
        return DateBack.ofPattern(pattern, locale);
    }

    /**
     * Returns an instance of {@link DateFormatter} based on the given pattern, zone and locale.
     *
     * @param pattern the given pattern
     * @param zoneId  the zone info of the returned instance
     * @param locale  the locale of the returned instance
     * @return an instance of {@link DateFormatter} based on the given pattern, zone and locale
     * @throws DateException if the pattern is invalid
     */
    @CachedResult
    static @Nonnull DateFormatter ofPattern(
        @Nonnull String pattern, @Nonnull ZoneId zoneId, @Nonnull Locale locale
    ) throws DateException {
        return DateBack.ofPattern(pattern, zoneId, locale);
    }

    /**
     * Returns an instance of {@link DateFormatter} based on the given {@link DateTimeFormatter}. The zone info of the
     * returned instance is the zone of the given formatter if it has one, or {@link ZoneId#systemDefault()} otherwise.
     * Its locale is the locale of the given formatter if it has one, or the default format locale otherwise.
     * <p>
     * The returned instance supports {@link Date}, {@link Instant}, {@link LocalDateTime}, {@link ZonedDateTime},
     * {@link OffsetDateTime}, {@link LocalDate} and {@link LocalTime}. But doesn't support pattern methods.
     *
     * @param formatter the formatter to use
     * @return an instance of {@link DateFormatter} based on the given formatter
     */
    @CachedResult
    static @Nonnull DateFormatter ofFormatter(@Nonnull DateTimeFormatter formatter) {
        return DateBack.ofFormatter(formatter);
    }

    /**
     * Returns a new instance of {@link DateFormatter} based on the given pattern.
     * The locale of the returned instance is the default format locale.
     * <p>
     * The returned instance supports {@link Date}, {@link Instant}, {@link LocalDateTime}, {@link ZonedDateTime},
     * {@link OffsetDateTime}, {@link LocalDate} and {@link LocalTime}. And its underlying formatter is from
     * {@link DateTimeFormatter#ofPattern(String)}.
     *
     * @param pattern the given pattern
     * @param zoneId  the zone info of the returned instance
     * @return a new instance of {@link DateFormatter} based on the given pattern
     * @throws DateException if the pattern is invalid
     */
    static @Nonnull DateFormatter newFormatter(
        @Nonnull String pattern, @Nonnull ZoneId zoneId
    ) throws DateException {
        return DateBack.newFormatter(pattern, zoneId);
    }

    /**
     * Returns a new instance of {@link DateFormatter} based on the given pattern and locale. The zone info of the
     * returned instance is {@link ZoneId#systemDefault()}.
     *
     * @param pattern the given pattern
     * @param locale  the locale of the returned instance
     * @return a new instance of {@link DateFormatter} based on the given pattern and locale
     * @throws DateException if the pattern is invalid
     */
    static @Nonnull DateFormatter newFormatter(
        @Nonnull String pattern, @Nonnull Locale locale
    ) throws DateException {
        return DateBack.newFormatter(pattern, locale);
    }

    /**
     * Returns a new instance of {@link DateFormatter} based on the given pattern, zone and locale.
     *
     * @param pattern the given pattern
     * @param zoneId  the zone info of the returned instance
     * @param locale  the locale of the returned instance
     * @return a new instance of {@link DateFormatter} based on the given pattern, zone and locale
     * @throws DateException if the pattern is invalid
     */
    static @Nonnull DateFormatter newFormatter(
        @Nonnull String pattern, @Nonnull ZoneId zoneId, @Nonnull Locale locale
    ) throws DateException {
        return DateBack.newFormatter(pattern, zoneId, locale);
    }

    /**
     * Returns a new instance of {@link DateFormatter} based on the given {@link DateTimeFormatter}. The zone info
     * of the returned instance is the zone of the given formatter if it has one, or {@link ZoneId#systemDefault()}
     * otherwise. Its locale is the locale of the given formatter if it has one, or the default format locale otherwise.
     * <p>
     * The returned instance supports {@link Date}, {@link Instant}, {@link LocalDateTime}, {@link ZonedDateTime},
     * {@link OffsetDateTime}, {@link LocalDate} and {@link LocalTime}. But doesn't support pattern methods.
     *
     * @param formatter the formatter to use
     * @return a new instance of {@link DateFormatter} based on the given formatter
     */
    static @Nonnull DateFormatter newFormatter(
        @Nonnull DateTimeFormatter formatter
    ) {
        return DateBack.newFormatter(formatter);
    }

    /**
     * Returns the zone id of this formatter.
     *
     * @return the zone id of this formatter
     */
    @Nonnull
    ZoneId zoneId();

    /**
     * Returns the locale of this formatter.
     *
     * @return the locale of this formatter
     */
    @Nonnull
    Locale locale();

    /**
     * Returns the pattern of this formatter.
     *
     * @return the pattern
     * @throws DateException if this formatter has no pattern
     */
    @Nonnull
    String pattern() throws DateException;

    /**
     * Returns whether this formatter has a pattern.
     *
     * @return whether this formatter has a pattern
     */
    boolean hasPattern();

    /**
     * Formats the given date in the zone of this formatter.
     *
     * @param date the given date to format
     * @return the formatted string
     * @throws DateException if any error occurs during formatting
     */
    @Nonnull
    String format(@Nonnull Date date) throws DateException;

    /**
     * Formats the given date. If the given date is {@code null}, or an exception is thrown during formatting, returns
     * {@code null}.
     *
     * @param date the given date to format, can be {@code null}
     * @return the formatted string, or {@code null} if the given date is {@code null} or an exception is thrown during
     * formatting
     */
    default @Nullable String formatSafe(@Nullable Date date) {
        if (date == null) {
            return null;
        }
        try {
            return format(date);
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Formats the given time object. The zone of this formatter is used when the object is an instance of
     * {@link Instant} or {@link LocalDateTime}.
     *
     * @param time the given time object to format
     * @return the formatted string
     * @throws DateException if any error occurs during formatting
     */
    @Nonnull
    String format(@Nonnull TemporalAccessor time) throws DateException;

    /**
     * Formats the given time object. If the given time object is {@code null}, or an exception is thrown during
     * formatting, returns {@code null}.
     *
     * @param time the given time object to format, can be {@code null}
     * @return the formatted string, or {@code null} if the given time object is {@code null} or an exception is thrown
     * during formatting
     */
    default @Nullable String formatSafe(@Nullable TemporalAccessor time) {
        if (time == null) {
            return null;
        }
        try {
            return format(time);
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Parses the given date string to an instance of the specified time type. For {@link Instant}, {@link Date},
     * {@link ZonedDateTime} and {@link OffsetDateTime} results, a zone or offset in the input is used when present;
     * otherwise the zone of this formatter is used.
     *
     * @param dateString the given date string to parse
     * @param timeType   the specified time type
     * @param <T>        the time type
     * @return the parsed time instance
     * @throws DateException if parsing fails or the time type is unsupported
     */
    <T> @Nonnull T parse(@Nonnull CharSequence dateString, @Nonnull Class<T> timeType) throws DateException;

    /**
     * Parses the given date string to an instance of the specified time type. If the given date string is {@code null},
     * or an exception is thrown during parsing, returns {@code null}.
     *
     * @param dateString the given date string to parse, can be {@code null}
     * @param timeType   the specified time type
     * @param <T>        the time type
     * @return the parsed time instance, or {@code null} if the given date string is {@code null} or an exception is
     * thrown during parsing
     */
    default <T> @Nullable T parseSafe(
        @Nullable CharSequence dateString, @Nonnull Class<T> timeType
    ) {
        if (dateString == null) {
            return null;
        }
        try {
            return parse(dateString, timeType);
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Parses the given date string to a new {@link Date}.
     *
     * @param dateString the given date string to parse
     * @return the parsed date
     * @throws DateException if parsing fails
     */
    default @Nonnull Date parseDate(@Nonnull CharSequence dateString) throws DateException {
        return parse(dateString, Date.class);
    }

    /**
     * Parses the given date string to a new {@link Instant}.
     *
     * @param dateString the given date string to parse
     * @return the parsed instant
     * @throws DateException if parsing fails
     */
    default @Nonnull Instant parseInstant(@Nonnull CharSequence dateString) throws DateException {
        return parse(dateString, Instant.class);
    }

    /**
     * Parses the given date string to a new {@link LocalDateTime}.
     *
     * @param dateString the given date string to parse
     * @return the parsed local date-time
     * @throws DateException if parsing fails
     */
    default @Nonnull LocalDateTime parseLocalDateTime(
        @Nonnull CharSequence dateString
    ) throws DateException {
        return parse(dateString, LocalDateTime.class);
    }

    /**
     * Parses the given date string to a new {@link ZonedDateTime}.
     *
     * @param dateString the given date string to parse
     * @return the parsed zoned date-time
     * @throws DateException if parsing fails
     */
    default @Nonnull ZonedDateTime parseZonedDateTime(
        @Nonnull CharSequence dateString
    ) throws DateException {
        return parse(dateString, ZonedDateTime.class);
    }

    /**
     * Parses the given date string to a new {@link OffsetDateTime}.
     *
     * @param dateString the given date string to parse
     * @return the parsed offset date-time
     * @throws DateException if parsing fails
     */
    default @Nonnull OffsetDateTime parseOffsetDateTime(
        @Nonnull CharSequence dateString
    ) throws DateException {
        return parse(dateString, OffsetDateTime.class);
    }

    /**
     * Parses the given date string to a new {@link LocalDate}.
     *
     * @param dateString the given date string to parse
     * @return the parsed local date
     * @throws DateException if parsing fails
     */
    default @Nonnull LocalDate parseLocalDate(@Nonnull CharSequence dateString) throws DateException {
        return parse(dateString, LocalDate.class);
    }

    /**
     * Parses the given date string to a new {@link LocalTime}.
     *
     * @param dateString the given date string to parse
     * @return the parsed local time
     * @throws DateException if parsing fails
     */
    default @Nonnull LocalTime parseLocalTime(@Nonnull CharSequence dateString) throws DateException {
        return parse(dateString, LocalTime.class);
    }

    /**
     * Converts the given date to an instance of the specified time type.
     *
     * @param date     the given date to convert
     * @param timeType the specified time type
     * @param <T>      the time type
     * @return the converted time instance
     * @throws DateException if any error occurs during conversion
     */
    <T> @Nonnull T toDate(@Nonnull Date date, @Nonnull Class<T> timeType) throws DateException;

    /**
     * Converts the given date to an instance of the specified time type. If the given date is {@code null}, or an
     * exception is thrown during conversion, returns {@code null}.
     *
     * @param date     the given date to convert, can be {@code null}
     * @param timeType the specified time type
     * @param <T>      the time type
     * @return the converted time instance, or {@code null} if the given date is {@code null} or an exception is thrown
     * during conversion
     */
    default <T> @Nullable T toDateSafe(@Nullable Date date, @Nonnull Class<T> timeType) {
        if (date == null) {
            return null;
        }
        try {
            return toDate(date, timeType);
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Converts the given time object to an instance of the specified time type.
     *
     * @param time     the given time object to convert
     * @param timeType the specified time type
     * @param <T>      the time type
     * @return the converted time instance
     * @throws DateException if any error occurs during conversion
     */
    <T> @Nonnull T toDate(@Nonnull TemporalAccessor time, @Nonnull Class<T> timeType) throws DateException;

    /**
     * Converts the given time object to an instance of the specified time type. If the given time object is
     * {@code null}, or an exception is thrown during conversion, returns {@code null}.
     *
     * @param time     the given time object to convert, can be {@code null}
     * @param timeType the specified time type
     * @param <T>      the time type
     * @return the converted time instance, or {@code null} if the given time object is {@code null} or an exception is
     * thrown during conversion
     */
    default <T> @Nullable T toDateSafe(
        @Nullable TemporalAccessor time, @Nonnull Class<T> timeType
    ) {
        if (time == null) {
            return null;
        }
        try {
            return toDate(time, timeType);
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Returns the given date itself.
     *
     * @param date the given date
     * @return the given date
     */
    default @Nonnull Date toDate(@Nonnull Date date) {
        return date;
    }

    /**
     * Converts the given time object to a new {@link Date}.
     *
     * @param time the given time object to convert
     * @return the converted date
     * @throws DateException if any error occurs during conversion
     */
    default @Nonnull Date toDate(@Nonnull TemporalAccessor time) throws DateException {
        return toDate(time, Date.class);
    }

    /**
     * Converts the given date to a new {@link Instant}.
     *
     * @param date the given date to convert
     * @return the converted instant
     * @throws DateException if any error occurs during conversion
     */
    default @Nonnull Instant toInstant(@Nonnull Date date) throws DateException {
        return toDate(date, Instant.class);
    }

    /**
     * Converts the given time object to an instance of {@link Instant}.
     *
     * @param time the given time object to convert
     * @return the converted instant
     * @throws DateException if any error occurs during conversion
     */
    default @Nonnull Instant toInstant(@Nonnull TemporalAccessor time) throws DateException {
        return toDate(time, Instant.class);
    }

    /**
     * Converts the given date to a new {@link LocalDateTime}.
     *
     * @param date the given date to convert
     * @return the converted local date-time
     * @throws DateException if any error occurs during conversion
     */
    default @Nonnull LocalDateTime toLocalDateTime(@Nonnull Date date) throws DateException {
        return toDate(date, LocalDateTime.class);
    }

    /**
     * Converts the given time object to an instance of {@link LocalDateTime}.
     *
     * @param time the given time object to convert
     * @return the converted local date-time
     * @throws DateException if any error occurs during conversion
     */
    default @Nonnull LocalDateTime toLocalDateTime(
        @Nonnull TemporalAccessor time
    ) throws DateException {
        return toDate(time, LocalDateTime.class);
    }

    /**
     * Converts the given date to a new {@link ZonedDateTime}.
     *
     * @param date the given date to convert
     * @return the converted zoned date-time
     * @throws DateException if any error occurs during conversion
     */
    default @Nonnull ZonedDateTime toZonedDateTime(@Nonnull Date date) throws DateException {
        return toDate(date, ZonedDateTime.class);
    }

    /**
     * Converts the given time object to an instance of {@link ZonedDateTime}.
     *
     * @param time the given time object to convert
     * @return the converted zoned date-time
     * @throws DateException if any error occurs during conversion
     */
    default @Nonnull ZonedDateTime toZonedDateTime(
        @Nonnull TemporalAccessor time
    ) throws DateException {
        return toDate(time, ZonedDateTime.class);
    }

    /**
     * Converts the given date to a new {@link OffsetDateTime}.
     *
     * @param date the given date to convert
     * @return the converted offset date-time
     * @throws DateException if any error occurs during conversion
     */
    default @Nonnull OffsetDateTime toOffsetDateTime(@Nonnull Date date) throws DateException {
        return toDate(date, OffsetDateTime.class);
    }

    /**
     * Converts the given time object to an instance of {@link OffsetDateTime}.
     *
     * @param time the given time object to convert
     * @return the converted offset date-time
     * @throws DateException if any error occurs during conversion
     */
    default @Nonnull OffsetDateTime toOffsetDateTime(
        @Nonnull TemporalAccessor time
    ) throws DateException {
        return toDate(time, OffsetDateTime.class);
    }

    /**
     * Converts the given date to a new {@link LocalDate}.
     *
     * @param date the given date to convert
     * @return the converted local date
     * @throws DateException if any error occurs during conversion
     */
    default @Nonnull LocalDate toLocalDate(@Nonnull Date date) throws DateException {
        return toDate(date, LocalDate.class);
    }

    /**
     * Converts the given time object to an instance of {@link LocalDate}.
     *
     * @param time the given time object to convert
     * @return the converted local date
     * @throws DateException if any error occurs during conversion
     */
    default @Nonnull LocalDate toLocalDate(@Nonnull TemporalAccessor time) throws DateException {
        return toDate(time, LocalDate.class);
    }

    /**
     * Converts the given date to a new {@link LocalTime}.
     *
     * @param date the given date to convert
     * @return the converted local time
     * @throws DateException if any error occurs during conversion
     */
    default @Nonnull LocalTime toLocalTime(@Nonnull Date date) throws DateException {
        return toDate(date, LocalTime.class);
    }

    /**
     * Converts the given time object to an instance of {@link LocalTime}.
     *
     * @param time the given time object to convert
     * @return the converted local time
     * @throws DateException if any error occurs during conversion
     */
    default @Nonnull LocalTime toLocalTime(@Nonnull TemporalAccessor time) throws DateException {
        return toDate(time, LocalTime.class);
    }
}
