package space.sunqian.fj.base.date;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.temporal.TemporalAccessor;
import java.util.Date;

/**
 * Utilities for date and time. This class is backed by {@link DateFormatter#defaultFormatter()}, whose default
 * pattern is the {@link DatePattern#DEFAULT_PATTERN default date pattern} ({@value DatePattern#DEFAULT_PATTERN}).
 *
 * @author sunqian
 */
public final class DateKit {

    private static final @Nonnull DateFormatter defaultFormatter = DateFormatter.defaultFormatter();

    /**
     * Formats the given date by the default formatter.
     *
     * @param date the given date to format
     * @return the formatted string
     * @throws DateException if any error occurs during formatting
     */
    public static @Nonnull String format(@Nonnull Date date) throws DateException {
        return defaultFormatter.format(date);
    }

    /**
     * Formats the given date by the default formatter. If the given date is {@code null}, or an exception is thrown
     * during formatting, returns {@code null}.
     *
     * @param date the given date to format, can be {@code null}
     * @return the formatted string, or {@code null} if the given date is {@code null} or an exception is thrown during
     * formatting
     */
    public static @Nullable String formatSafe(@Nullable Date date) {
        return defaultFormatter.formatSafe(date);
    }

    /**
     * Formats the given time object by the default formatter.
     *
     * @param time the given time object to format
     * @return the formatted string
     * @throws DateException if any error occurs during formatting
     */
    public static @Nonnull String format(@Nonnull TemporalAccessor time) throws DateException {
        return defaultFormatter.format(time);
    }

    /**
     * Formats the given time object by the default formatter. If the given time object is {@code null}, or an exception
     * is thrown during formatting, returns {@code null}.
     *
     * @param time the given time object to format, can be {@code null}
     * @return the formatted string, or {@code null} if the given time object is {@code null} or an exception is thrown
     * during formatting
     */
    public static @Nullable String formatSafe(@Nullable TemporalAccessor time) {
        return defaultFormatter.formatSafe(time);
    }

    /**
     * Parses the given date string to an instance of the specified time type by the default formatter.
     *
     * @param date     the given date string to parse
     * @param timeType the specified time type
     * @param <T>      the time type
     * @return the parsed time instance
     * @throws DateException if parsing fails or the time type is unsupported
     */
    public static <T> @Nonnull T parse(
        @Nonnull CharSequence date, @Nonnull Class<T> timeType
    ) throws DateException {
        return defaultFormatter.parse(date, timeType);
    }

    /**
     * Parses the given date string to an instance of the specified time type by the default formatter. If the given
     * date string is {@code null}, or an exception is thrown during parsing, returns {@code null}.
     *
     * @param date     the given date string to parse, can be {@code null}
     * @param timeType the specified time type
     * @param <T>      the time type
     * @return the parsed time instance, or {@code null} if the given date string is {@code null} or an exception is
     * thrown during parsing
     */
    public static <T> @Nullable T parseSafe(
        @Nullable CharSequence date, @Nonnull Class<T> timeType
    ) {
        return defaultFormatter.parseSafe(date, timeType);
    }

    /**
     * Parses the given date string to a new {@link Date} by the default formatter.
     *
     * @param date the given date string to parse
     * @return the parsed date
     * @throws DateException if parsing fails
     */
    public static @Nonnull Date parseDate(@Nonnull CharSequence date) throws DateException {
        return defaultFormatter.parseDate(date);
    }

    /**
     * Parses the given date string to a new {@link Instant} by the default formatter.
     *
     * @param date the given date string to parse
     * @return the parsed instant
     * @throws DateException if parsing fails
     */
    public static @Nonnull Instant parseInstant(@Nonnull CharSequence date) throws DateException {
        return defaultFormatter.parseInstant(date);
    }

    /**
     * Parses the given date string to a new {@link LocalDateTime} by the default formatter.
     *
     * @param date the given date string to parse
     * @return the parsed local date-time
     * @throws DateException if parsing fails
     */
    public static @Nonnull LocalDateTime parseLocalDateTime(
        @Nonnull CharSequence date
    ) throws DateException {
        return defaultFormatter.parseLocalDateTime(date);
    }

    /**
     * Parses the given date string to a new {@link ZonedDateTime} by the default formatter.
     *
     * @param date the given date string to parse
     * @return the parsed zoned date-time
     * @throws DateException if parsing fails
     */
    public static @Nonnull ZonedDateTime parseZonedDateTime(
        @Nonnull CharSequence date
    ) throws DateException {
        return defaultFormatter.parseZonedDateTime(date);
    }

    /**
     * Parses the given date string to a new {@link OffsetDateTime} by the default formatter.
     *
     * @param date the given date string to parse
     * @return the parsed offset date-time
     * @throws DateException if parsing fails
     */
    public static @Nonnull OffsetDateTime parseOffsetDateTime(
        @Nonnull CharSequence date
    ) throws DateException {
        return defaultFormatter.parseOffsetDateTime(date);
    }

    /**
     * Parses the given date string to a new {@link LocalDate} by the default formatter.
     *
     * @param date the given date string to parse
     * @return the parsed local date
     * @throws DateException if parsing fails
     */
    public static @Nonnull LocalDate parseLocalDate(@Nonnull CharSequence date) throws DateException {
        return defaultFormatter.parseLocalDate(date);
    }

    /**
     * Parses the given date string to a new {@link LocalTime} by the default formatter.
     *
     * @param date the given date string to parse
     * @return the parsed local time
     * @throws DateException if parsing fails
     */
    public static @Nonnull LocalTime parseLocalTime(@Nonnull CharSequence date) throws DateException {
        return defaultFormatter.parseLocalTime(date);
    }

    /**
     * Converts the given date to an instance of the specified time type by the default formatter.
     *
     * @param date     the given date to convert
     * @param timeType the specified time type
     * @param <T>      the time type
     * @return the converted time instance
     * @throws DateException if any error occurs during conversion
     */
    public static <T> @Nonnull T toDate(
        @Nonnull Date date, @Nonnull Class<T> timeType
    ) throws DateException {
        return defaultFormatter.toDate(date, timeType);
    }

    /**
     * Converts the given date to an instance of the specified time type by the default formatter. If the given date is
     * {@code null}, or an exception is thrown during conversion, returns {@code null}.
     *
     * @param date     the given date to convert, can be {@code null}
     * @param timeType the specified time type
     * @param <T>      the time type
     * @return the converted time instance, or {@code null} if the given date is {@code null} or an exception is thrown
     * during conversion
     */
    public static <T> @Nullable T toDateSafe(
        @Nullable Date date, @Nonnull Class<T> timeType
    ) {
        return defaultFormatter.toDateSafe(date, timeType);
    }

    /**
     * Converts the given time object to an instance of the specified time type by the default formatter.
     *
     * @param time     the given time object to convert
     * @param timeType the specified time type
     * @param <T>      the time type
     * @return the converted time instance
     * @throws DateException if any error occurs during conversion
     */
    public static <T> @Nonnull T toDate(
        @Nonnull TemporalAccessor time, @Nonnull Class<T> timeType
    ) throws DateException {
        return defaultFormatter.toDate(time, timeType);
    }

    /**
     * Converts the given time object to an instance of the specified time type by the default formatter. If the given
     * time object is {@code null}, or an exception is thrown during conversion, returns {@code null}.
     *
     * @param time     the given time object to convert, can be {@code null}
     * @param timeType the specified time type
     * @param <T>      the time type
     * @return the converted time instance, or {@code null} if the given time object is {@code null} or an exception is
     * thrown during conversion
     */
    public static <T> @Nullable T toDateSafe(
        @Nullable TemporalAccessor time, @Nonnull Class<T> timeType
    ) {
        return defaultFormatter.toDateSafe(time, timeType);
    }

    /**
     * Returns the given date itself.
     *
     * @param date the given date
     * @return the given date
     */
    public static @Nonnull Date toDate(@Nonnull Date date) {
        return defaultFormatter.toDate(date);
    }

    /**
     * Converts the given time object to a new {@link Date} by the default formatter.
     *
     * @param time the given time object to convert
     * @return the converted date
     * @throws DateException if any error occurs during conversion
     */
    public static @Nonnull Date toDate(@Nonnull TemporalAccessor time) throws DateException {
        return defaultFormatter.toDate(time);
    }

    /**
     * Converts the given date to a new {@link Instant} by the default formatter.
     *
     * @param date the given date to convert
     * @return the converted instant
     * @throws DateException if any error occurs during conversion
     */
    public static @Nonnull Instant toInstant(@Nonnull Date date) throws DateException {
        return defaultFormatter.toInstant(date);
    }

    /**
     * Converts the given time object to an instance of {@link Instant} by the default formatter.
     *
     * @param time the given time object to convert
     * @return the converted instant
     * @throws DateException if any error occurs during conversion
     */
    public static @Nonnull Instant toInstant(@Nonnull TemporalAccessor time) throws DateException {
        return defaultFormatter.toInstant(time);
    }

    /**
     * Converts the given date to a new {@link LocalDateTime} by the default formatter.
     *
     * @param date the given date to convert
     * @return the converted local date-time
     * @throws DateException if any error occurs during conversion
     */
    public static @Nonnull LocalDateTime toLocalDateTime(@Nonnull Date date) throws DateException {
        return defaultFormatter.toLocalDateTime(date);
    }

    /**
     * Converts the given time object to an instance of {@link LocalDateTime} by the default formatter.
     *
     * @param time the given time object to convert
     * @return the converted local date-time
     * @throws DateException if any error occurs during conversion
     */
    public static @Nonnull LocalDateTime toLocalDateTime(
        @Nonnull TemporalAccessor time
    ) throws DateException {
        return defaultFormatter.toLocalDateTime(time);
    }

    /**
     * Converts the given date to a new {@link ZonedDateTime} by the default formatter.
     *
     * @param date the given date to convert
     * @return the converted zoned date-time
     * @throws DateException if any error occurs during conversion
     */
    public static @Nonnull ZonedDateTime toZonedDateTime(@Nonnull Date date) throws DateException {
        return defaultFormatter.toZonedDateTime(date);
    }

    /**
     * Converts the given time object to an instance of {@link ZonedDateTime} by the default formatter.
     *
     * @param time the given time object to convert
     * @return the converted zoned date-time
     * @throws DateException if any error occurs during conversion
     */
    public static @Nonnull ZonedDateTime toZonedDateTime(
        @Nonnull TemporalAccessor time
    ) throws DateException {
        return defaultFormatter.toZonedDateTime(time);
    }

    /**
     * Converts the given date to a new {@link OffsetDateTime} by the default formatter.
     *
     * @param date the given date to convert
     * @return the converted offset date-time
     * @throws DateException if any error occurs during conversion
     */
    public static @Nonnull OffsetDateTime toOffsetDateTime(@Nonnull Date date) throws DateException {
        return defaultFormatter.toOffsetDateTime(date);
    }

    /**
     * Converts the given time object to an instance of {@link OffsetDateTime} by the default formatter.
     *
     * @param time the given time object to convert
     * @return the converted offset date-time
     * @throws DateException if any error occurs during conversion
     */
    public static @Nonnull OffsetDateTime toOffsetDateTime(
        @Nonnull TemporalAccessor time
    ) throws DateException {
        return defaultFormatter.toOffsetDateTime(time);
    }

    /**
     * Converts the given date to a new {@link LocalDate} by the default formatter.
     *
     * @param date the given date to convert
     * @return the converted local date
     * @throws DateException if any error occurs during conversion
     */
    public static @Nonnull LocalDate toLocalDate(@Nonnull Date date) throws DateException {
        return defaultFormatter.toLocalDate(date);
    }

    /**
     * Converts the given time object to an instance of {@link LocalDate} by the default formatter.
     *
     * @param time the given time object to convert
     * @return the converted local date
     * @throws DateException if any error occurs during conversion
     */
    public static @Nonnull LocalDate toLocalDate(@Nonnull TemporalAccessor time) throws DateException {
        return defaultFormatter.toLocalDate(time);
    }

    /**
     * Converts the given date to a new {@link LocalTime} by the default formatter.
     *
     * @param date the given date to convert
     * @return the converted local time
     * @throws DateException if any error occurs during conversion
     */
    public static @Nonnull LocalTime toLocalTime(@Nonnull Date date) throws DateException {
        return defaultFormatter.toLocalTime(date);
    }

    /**
     * Converts the given time object to an instance of {@link LocalTime} by the default formatter.
     *
     * @param time the given time object to convert
     * @return the converted local time
     * @throws DateException if any error occurs during conversion
     */
    public static @Nonnull LocalTime toLocalTime(@Nonnull TemporalAccessor time) throws DateException {
        return defaultFormatter.toLocalTime(time);
    }

    /**
     * Returns the {@link ZoneOffset} at the current time, which is equivalent to:
     * {@code ZoneId.systemDefault().getRules().getOffset(Instant.now())}.
     *
     * @return the {@link ZoneOffset} at the current time
     */
    public static @Nonnull ZoneOffset nowOffset() {
        return ZoneId.systemDefault().getRules().getOffset(Instant.now());
    }

    private DateKit() {
    }
}
