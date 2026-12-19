package tests.core.base.date;

import org.junit.jupiter.api.Test;
import space.sunqian.fj.base.date.DateException;
import space.sunqian.fj.base.date.DateFormatter;
import space.sunqian.fj.base.date.DateKit;
import space.sunqian.fj.base.date.DatePattern;
import space.sunqian.fj.base.exception.FjRuntimeException;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAccessor;
import java.time.temporal.TemporalField;
import java.util.Date;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class DateTest {

    private static final ZoneId SHANGHAI = ZoneId.of("Asia/Shanghai");
    private static final ZoneId NEW_YORK = ZoneId.of("America/New_York");
    private static final ZoneId PARIS = ZoneId.of("Europe/Paris");
    private static final LocalDateTime LOCAL_DATE_TIME = LocalDateTime.of(2024, 3, 15, 10, 30, 45, 123_000_000);
    private static final ZoneOffset SHANGHAI_OFFSET = SHANGHAI.getRules().getOffset(LOCAL_DATE_TIME);
    private static final Instant INSTANT = LOCAL_DATE_TIME.atZone(SHANGHAI).toInstant();
    private static final Date DATE = Date.from(INSTANT);
    private static final ZonedDateTime ZONED_DATE_TIME = INSTANT.atZone(SHANGHAI);
    private static final OffsetDateTime OFFSET_DATE_TIME = LOCAL_DATE_TIME.atOffset(SHANGHAI_OFFSET);
    private static final LocalDate LOCAL_DATE = LOCAL_DATE_TIME.toLocalDate();
    private static final LocalTime LOCAL_TIME = LOCAL_DATE_TIME.toLocalTime();
    private static final String LOCAL_DATE_TIME_TEXT = "2024-03-15 10:30:45.123";
    private static final DateFormatter SHANGHAI_FORMATTER =
        DateFormatter.ofPattern(DatePattern.DEFAULT_PATTERN, SHANGHAI);

    @Test
    public void testNowOffset() {
        Instant before = Instant.now();
        ZoneOffset expectedBefore = ZoneId.systemDefault().getRules().getOffset(before);
        ZoneOffset actual = DateKit.nowOffset();
        Instant after = Instant.now();
        ZoneOffset expectedAfter = ZoneId.systemDefault().getRules().getOffset(after);
        assertTrue(expectedBefore.equals(actual) || expectedAfter.equals(actual));
    }

    @Test
    public void testFormatterConfiguration() {
        {
            // Pattern-based formatters expose their pattern
            DateFormatter patterned = DateFormatter.ofPattern("yyyy-MM-dd HH:mm:ss", SHANGHAI);
            assertEquals("yyyy-MM-dd HH:mm:ss", patterned.pattern());
            assertTrue(patterned.hasPattern());

            DateFormatter newPatterned = DateFormatter.newFormatter("yyyy-MM-dd HH:mm:ss", SHANGHAI);
            assertEquals("yyyy-MM-dd HH:mm:ss", newPatterned.pattern());
            assertTrue(newPatterned.hasPattern());

            DateTimeFormatter javaFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            DateFormatter formatted = DateFormatter.ofFormatter(javaFormatter);
            assertFalse(formatted.hasPattern());
            assertThrows(DateException.class, formatted::pattern);

            DateFormatter newFormatted = DateFormatter.newFormatter(javaFormatter);
            assertFalse(newFormatted.hasPattern());
            assertThrows(DateException.class, newFormatted::pattern);
        }
        {
            // Pattern-based formatters use the explicit zone or the system default
            assertEquals(ZoneId.systemDefault(), DateFormatter.ofPattern("yyyy-MM-dd HH:mm:ss").zoneId());
            assertEquals(SHANGHAI, DateFormatter.ofPattern("yyyy-MM-dd HH:mm:ss", SHANGHAI).zoneId());
            assertEquals(SHANGHAI, DateFormatter.newFormatter("yyyy-MM-dd HH:mm:ss", SHANGHAI).zoneId());
        }
        {
            // DateTimeFormatter supplies its own zone, or the system default when it has none
            DateTimeFormatter plain = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            DateTimeFormatter zoned = DateTimeFormatter.ISO_INSTANT.withZone(SHANGHAI);
            assertEquals(ZoneId.systemDefault(), DateFormatter.ofFormatter(plain).zoneId());
            assertEquals(SHANGHAI, DateFormatter.ofFormatter(zoned).zoneId());
            assertEquals(ZoneId.systemDefault(), DateFormatter.newFormatter(plain).zoneId());
            assertEquals(SHANGHAI, DateFormatter.newFormatter(zoned).zoneId());
        }
        {
            // The default formatter uses the annotation pattern and the system default zone
            DateFormatter formatter = DateFormatter.defaultFormatter();
            assertEquals(DatePattern.DEFAULT_PATTERN, formatter.pattern());
            assertEquals(ZoneId.systemDefault(), formatter.zoneId());
            assertSame(formatter, DateFormatter.ofPattern(DatePattern.DEFAULT_PATTERN));
        }
        {
            // Invalid patterns are rejected
            assertThrows(DateException.class, () -> DateFormatter.ofPattern("yyyy-MM-dd HH:mm:ss#"));
            assertThrows(DateException.class, () -> DateFormatter.ofPattern("yyyy-MM-dd HH:mm:ss#", SHANGHAI));
            assertThrows(
                DateException.class,
                () -> DateFormatter.newFormatter("yyyy-MM-dd HH:mm:ss#", SHANGHAI)
            );
        }
    }

    @Test
    public void testLocale() {
        Locale locale = Locale.FRANCE;
        DateFormatter formatter = DateFormatter.ofPattern("MMMM yyyy HH:mm", SHANGHAI, locale);
        assertEquals(locale, formatter.locale());
        String expected = DateTimeFormatter.ofPattern("MMMM yyyy HH:mm", locale)
            .withZone(SHANGHAI)
            .format(INSTANT);
        assertEquals(expected, formatter.format(INSTANT));

        DateFormatter localeOnly = DateFormatter.ofPattern("MMMM yyyy HH:mm", locale);
        assertEquals(locale, localeOnly.locale());
        DateFormatter newLocaleOnly = DateFormatter.newFormatter("MMMM yyyy HH:mm", locale);
        assertEquals(locale, newLocaleOnly.locale());
        DateFormatter newLocale = DateFormatter.newFormatter("MMMM yyyy HH:mm", SHANGHAI, locale);
        assertEquals(expected, newLocale.format(INSTANT));

        DateTimeFormatter javaFormatter = DateTimeFormatter.ofPattern("MMMM yyyy HH:mm", locale);
        assertEquals(locale, DateFormatter.ofFormatter(javaFormatter).locale());
        assertEquals(locale, DateFormatter.newFormatter(javaFormatter).locale());

        DateFormatter usFormatter = DateFormatter.ofPattern("MMMM yyyy HH:mm", SHANGHAI, Locale.US);
        assertNotEquals(formatter.format(INSTANT), usFormatter.format(INSTANT));
    }

    @Test
    public void testFormat() {
        {
            // Date values use the formatter's zone
            DateFormatter shanghai = DateFormatter.ofPattern(DatePattern.DEFAULT_PATTERN, SHANGHAI);
            DateFormatter utc = DateFormatter.ofPattern(DatePattern.DEFAULT_PATTERN, ZoneOffset.UTC);
            assertEquals("2024-03-15 10:30:45.123", shanghai.format(DATE));
            assertEquals("2024-03-15 02:30:45.123", utc.format(DATE));
        }
        {
            // Temporal accessors use the formatter's zone
            assertEquals(LOCAL_DATE_TIME_TEXT, SHANGHAI_FORMATTER.format(INSTANT));
            assertEquals(LOCAL_DATE_TIME_TEXT, SHANGHAI_FORMATTER.format(LOCAL_DATE_TIME));
            assertEquals(LOCAL_DATE_TIME_TEXT, SHANGHAI_FORMATTER.format(ZONED_DATE_TIME));
            assertEquals(LOCAL_DATE_TIME_TEXT, SHANGHAI_FORMATTER.format(OFFSET_DATE_TIME));
            assertEquals(
                DateTimeFormatter.ISO_DATE.format(LOCAL_DATE),
                DateFormatter.ofFormatter(DateTimeFormatter.ISO_DATE).format(LOCAL_DATE)
            );
            assertEquals(
                DateTimeFormatter.ISO_TIME.format(LOCAL_TIME),
                DateFormatter.ofFormatter(DateTimeFormatter.ISO_TIME).format(LOCAL_TIME)
            );
        }
        {
            // Zone rules apply to daylight saving time and historical offsets
            DateFormatter newYork = DateFormatter.ofPattern(DatePattern.DEFAULT_PATTERN, NEW_YORK);
            Instant summer = ZonedDateTime.of(2024, 7, 15, 12, 0, 0, 0, NEW_YORK).toInstant();
            Instant winter = ZonedDateTime.of(2024, 1, 15, 12, 0, 0, 0, NEW_YORK).toInstant();
            assertEquals("2024-07-15 12:00:00.000", newYork.format(Date.from(summer)));
            assertEquals("2024-01-15 12:00:00.000", newYork.format(Date.from(winter)));

            DateFormatter paris = DateFormatter.ofPattern(DatePattern.DEFAULT_PATTERN, PARIS);
            Instant historical = ZonedDateTime.of(1900, 1, 1, 0, 0, 0, 0, PARIS).toInstant();
            assertEquals("1900-01-01 00:00:00.000", paris.format(Date.from(historical)));
        }
        {
            // DateTimeFormatter delegates formatting
            DateTimeFormatter patternFormatter = DateTimeFormatter.ofPattern(DatePattern.DEFAULT_PATTERN);
            DateFormatter formatter = DateFormatter.ofFormatter(patternFormatter);
            String expected = patternFormatter.withZone(ZoneId.systemDefault()).format(INSTANT);
            assertEquals(expected, formatter.format(DATE));

            DateTimeFormatter zonedFormatter = DateTimeFormatter.ISO_ZONED_DATE_TIME.withZone(SHANGHAI);
            assertEquals(
                DateTimeFormatter.ISO_ZONED_DATE_TIME.format(ZONED_DATE_TIME),
                DateFormatter.ofFormatter(zonedFormatter).format(DATE)
            );

            DateFormatter instantFormatter = DateFormatter.ofFormatter(DateTimeFormatter.ISO_INSTANT);
            assertEquals(DateTimeFormatter.ISO_INSTANT.format(INSTANT), instantFormatter.format(DATE));
        }
        {
            // DateKit formats with the default formatter
            String expected = DateTimeFormatter.ofPattern(DatePattern.DEFAULT_PATTERN)
                .withZone(ZoneId.systemDefault())
                .format(INSTANT);
            assertEquals(expected, DateKit.format(DATE));
            assertEquals(expected, DateKit.format(INSTANT));
            assertEquals(LOCAL_DATE_TIME_TEXT, DateKit.format(LOCAL_DATE_TIME));
            assertEquals(LOCAL_DATE_TIME_TEXT, DateKit.format(ZONED_DATE_TIME));
            assertEquals(LOCAL_DATE_TIME_TEXT, DateKit.format(OFFSET_DATE_TIME));
        }
    }

    @Test
    public void testParse() {
        {
            // Formatter parses text as supported temporal and Date types
            assertEquals(DATE, SHANGHAI_FORMATTER.parse(LOCAL_DATE_TIME_TEXT, Date.class));
            assertEquals(INSTANT, SHANGHAI_FORMATTER.parse(LOCAL_DATE_TIME_TEXT, Instant.class));
            assertEquals(LOCAL_DATE_TIME, SHANGHAI_FORMATTER.parse(LOCAL_DATE_TIME_TEXT, LocalDateTime.class));
            assertEquals(ZONED_DATE_TIME, SHANGHAI_FORMATTER.parse(LOCAL_DATE_TIME_TEXT, ZonedDateTime.class));
            assertEquals(OFFSET_DATE_TIME, SHANGHAI_FORMATTER.parse(LOCAL_DATE_TIME_TEXT, OffsetDateTime.class));
            assertEquals(LOCAL_DATE, SHANGHAI_FORMATTER.parse(LOCAL_DATE_TIME_TEXT, LocalDate.class));
            assertEquals(LOCAL_TIME, SHANGHAI_FORMATTER.parse(LOCAL_DATE_TIME_TEXT, LocalTime.class));
            assertEquals(LOCAL_DATE_TIME, DateKit.parse(LOCAL_DATE_TIME_TEXT, LocalDateTime.class));
        }
        {
            // An offset in the text overrides the formatter zone
            DateFormatter formatter = DateFormatter.ofPattern("yyyy-MM-dd HH:mm:ssXXX", SHANGHAI);
            LocalDateTime local = LocalDateTime.of(2024, 3, 15, 4, 30, 45);
            ZoneOffset offset = ZoneOffset.ofHours(2);
            OffsetDateTime expectedOffset = local.atOffset(offset);
            Instant expectedInstant = expectedOffset.toInstant();
            String text = "2024-03-15 04:30:45+02:00";
            assertEquals(expectedInstant, formatter.parse(text, Instant.class));
            assertEquals(Date.from(expectedInstant), formatter.parse(text, Date.class));
            assertEquals(expectedOffset, formatter.parse(text, OffsetDateTime.class));
            assertEquals(expectedInstant.atZone(offset), formatter.parse(text, ZonedDateTime.class));
        }
        {
            // A zone in the text overrides the formatter zone
            DateFormatter formatter = DateFormatter.ofPattern("yyyy-MM-dd HH:mm:ss VV", SHANGHAI);
            LocalDateTime local = LocalDateTime.of(2024, 3, 15, 10, 30, 45);
            ZonedDateTime expected = local.atZone(NEW_YORK);
            String text = "2024-03-15 10:30:45 America/New_York";
            assertEquals(expected.toInstant(), formatter.parse(text, Instant.class));
            assertEquals(Date.from(expected.toInstant()), formatter.parse(text, Date.class));
            assertEquals(expected.toOffsetDateTime(), formatter.parse(text, OffsetDateTime.class));
            assertEquals(expected, formatter.parse(text, ZonedDateTime.class));
        }
        {
            // Zone rules apply to daylight saving time and historical offsets
            DateFormatter newYork = DateFormatter.ofPattern(DatePattern.DEFAULT_PATTERN, NEW_YORK);
            LocalDateTime winter = LocalDateTime.of(2024, 1, 15, 10, 30, 45);
            LocalDateTime summer = LocalDateTime.of(2024, 7, 15, 10, 30, 45);
            assertEquals(
                winter.atZone(NEW_YORK).toOffsetDateTime(),
                newYork.parse("2024-01-15 10:30:45.000", OffsetDateTime.class)
            );
            assertEquals(
                summer.atZone(NEW_YORK).toOffsetDateTime(),
                newYork.parse("2024-07-15 10:30:45.000", OffsetDateTime.class)
            );

            DateFormatter paris = DateFormatter.ofPattern(DatePattern.DEFAULT_PATTERN, PARIS);
            LocalDateTime historical = LocalDateTime.of(1900, 1, 1, 0, 0, 0);
            assertEquals(
                historical.atZone(PARIS).toOffsetDateTime(),
                paris.parse("1900-01-01 00:00:00.000", OffsetDateTime.class)
            );
        }
        {
            // DateTimeFormatter parses ISO instant and zoned text
            ZoneId defaultZone = ZoneId.systemDefault();
            DateFormatter instantFormatter = DateFormatter.ofFormatter(DateTimeFormatter.ISO_INSTANT);
            String instantText = DateTimeFormatter.ISO_INSTANT.format(INSTANT);
            assertEquals(INSTANT, instantFormatter.parse(instantText, Instant.class));
            assertEquals(DATE, instantFormatter.parse(instantText, Date.class));
            assertEquals(INSTANT.atZone(defaultZone), instantFormatter.parse(instantText, ZonedDateTime.class));
            assertEquals(
                OffsetDateTime.ofInstant(INSTANT, defaultZone),
                instantFormatter.parse(instantText, OffsetDateTime.class)
            );

            DateFormatter zonedFormatter = DateFormatter.ofFormatter(DateTimeFormatter.ISO_ZONED_DATE_TIME);
            String zonedText = DateTimeFormatter.ISO_ZONED_DATE_TIME.format(ZONED_DATE_TIME);
            assertEquals(ZONED_DATE_TIME, zonedFormatter.parseSafe(zonedText, ZonedDateTime.class));
            assertEquals(OFFSET_DATE_TIME, zonedFormatter.parseSafe(zonedText, OffsetDateTime.class));
        }
        {
            // Convenience methods parse fixed target types
            assertEquals(DATE, SHANGHAI_FORMATTER.parseDate(LOCAL_DATE_TIME_TEXT));
            assertEquals(INSTANT, SHANGHAI_FORMATTER.parseInstant(LOCAL_DATE_TIME_TEXT));
            assertEquals(LOCAL_DATE_TIME, SHANGHAI_FORMATTER.parseLocalDateTime(LOCAL_DATE_TIME_TEXT));
            assertEquals(ZONED_DATE_TIME, SHANGHAI_FORMATTER.parseZonedDateTime(LOCAL_DATE_TIME_TEXT));
            assertEquals(OFFSET_DATE_TIME, SHANGHAI_FORMATTER.parseOffsetDateTime(LOCAL_DATE_TIME_TEXT));
            assertEquals(LOCAL_DATE, SHANGHAI_FORMATTER.parseLocalDate(LOCAL_DATE_TIME_TEXT));
            assertEquals(LOCAL_TIME, SHANGHAI_FORMATTER.parseLocalTime(LOCAL_DATE_TIME_TEXT));

            DateFormatter formatter = DateFormatter.defaultFormatter();
            assertEquals(DATE, DateKit.parseDate(formatter.format(DATE)));
            assertEquals(INSTANT, DateKit.parseInstant(formatter.format(INSTANT)));
            assertEquals(LOCAL_DATE_TIME, DateKit.parseLocalDateTime(LOCAL_DATE_TIME_TEXT));
            assertEquals(INSTANT, DateKit.parseZonedDateTime(formatter.format(ZONED_DATE_TIME)).toInstant());
            assertEquals(INSTANT, DateKit.parseOffsetDateTime(formatter.format(OFFSET_DATE_TIME)).toInstant());
            assertEquals(LOCAL_DATE, DateKit.parseLocalDate(LOCAL_DATE_TIME_TEXT));
            assertEquals(LOCAL_TIME, DateKit.parseLocalTime(LOCAL_DATE_TIME_TEXT));
        }
    }

    @Test
    public void testConvert() {
        {
            // Date source converts to the requested generic target type
            assertSame(DATE, SHANGHAI_FORMATTER.toDate(DATE, Date.class));
            assertEquals(INSTANT, SHANGHAI_FORMATTER.toDate(DATE, Instant.class));
            assertEquals(LOCAL_DATE_TIME, SHANGHAI_FORMATTER.toDate(DATE, LocalDateTime.class));
            assertEquals(ZONED_DATE_TIME, SHANGHAI_FORMATTER.toDate(DATE, ZonedDateTime.class));
            assertEquals(OFFSET_DATE_TIME, SHANGHAI_FORMATTER.toDate(DATE, OffsetDateTime.class));
            assertEquals(LOCAL_DATE, SHANGHAI_FORMATTER.toDate(DATE, LocalDate.class));
            assertEquals(LOCAL_TIME, SHANGHAI_FORMATTER.toDate(DATE, LocalTime.class));
            assertSame(DATE, DateKit.toDate(DATE, Date.class));
            assertEquals(INSTANT, DateKit.toDate(DATE, Instant.class));
            assertEquals(DATE, DateKit.toDate(INSTANT, Date.class));
        }
        {
            // TemporalAccessor sources convert to the requested generic target type
            assertSame(LOCAL_DATE_TIME, SHANGHAI_FORMATTER.toDate(LOCAL_DATE_TIME, LocalDateTime.class));
            assertEquals(ZONED_DATE_TIME, SHANGHAI_FORMATTER.toDate(LOCAL_DATE_TIME, ZonedDateTime.class));
            assertEquals(OFFSET_DATE_TIME, SHANGHAI_FORMATTER.toDate(LOCAL_DATE_TIME, OffsetDateTime.class));
            assertEquals(LOCAL_DATE, SHANGHAI_FORMATTER.toDate(LOCAL_DATE_TIME, LocalDate.class));
            assertEquals(LOCAL_TIME, SHANGHAI_FORMATTER.toDate(LOCAL_DATE_TIME, LocalTime.class));
            assertSame(INSTANT, SHANGHAI_FORMATTER.toDate(INSTANT, Instant.class));
            assertEquals(ZONED_DATE_TIME, SHANGHAI_FORMATTER.toDate(INSTANT, ZonedDateTime.class));
            assertEquals(OFFSET_DATE_TIME, SHANGHAI_FORMATTER.toDate(INSTANT, OffsetDateTime.class));
            assertEquals(LOCAL_DATE_TIME, SHANGHAI_FORMATTER.toDate(INSTANT, LocalDateTime.class));
            assertEquals(DATE, SHANGHAI_FORMATTER.toDate(INSTANT, Date.class));
            assertEquals(LOCAL_DATE, SHANGHAI_FORMATTER.toDate(INSTANT, LocalDate.class));
            assertEquals(LOCAL_TIME, SHANGHAI_FORMATTER.toDate(INSTANT, LocalTime.class));
            assertSame(ZONED_DATE_TIME, SHANGHAI_FORMATTER.toDate(ZONED_DATE_TIME, ZonedDateTime.class));
            assertEquals(INSTANT, SHANGHAI_FORMATTER.toDate(ZONED_DATE_TIME, Instant.class));
            assertEquals(DATE, SHANGHAI_FORMATTER.toDate(ZONED_DATE_TIME, Date.class));
            assertEquals(OFFSET_DATE_TIME, SHANGHAI_FORMATTER.toDate(ZONED_DATE_TIME, OffsetDateTime.class));
            assertEquals(LOCAL_DATE_TIME, SHANGHAI_FORMATTER.toDate(ZONED_DATE_TIME, LocalDateTime.class));
        }
        {
            // Fixed-target conversions from Date
            assertSame(DATE, SHANGHAI_FORMATTER.toDate(DATE));
            assertEquals(LOCAL_DATE_TIME, SHANGHAI_FORMATTER.toLocalDateTime(DATE));
            assertEquals(INSTANT, SHANGHAI_FORMATTER.toInstant(DATE));
            assertEquals(ZONED_DATE_TIME, SHANGHAI_FORMATTER.toZonedDateTime(DATE));
            assertEquals(OFFSET_DATE_TIME, SHANGHAI_FORMATTER.toOffsetDateTime(DATE));
            assertEquals(LOCAL_DATE, SHANGHAI_FORMATTER.toLocalDate(DATE));
            assertEquals(LOCAL_TIME, SHANGHAI_FORMATTER.toLocalTime(DATE));
        }
        {
            // Fixed-target conversions from TemporalAccessor
            assertEquals(DATE, SHANGHAI_FORMATTER.toDate(LOCAL_DATE_TIME));
            assertEquals(INSTANT, SHANGHAI_FORMATTER.toInstant(LOCAL_DATE_TIME));
            assertEquals(ZONED_DATE_TIME, SHANGHAI_FORMATTER.toZonedDateTime(LOCAL_DATE_TIME));
            assertEquals(OFFSET_DATE_TIME, SHANGHAI_FORMATTER.toOffsetDateTime(LOCAL_DATE_TIME));
            assertEquals(LOCAL_DATE, SHANGHAI_FORMATTER.toLocalDate(LOCAL_DATE_TIME));
            assertEquals(LOCAL_TIME, SHANGHAI_FORMATTER.toLocalTime(LOCAL_DATE_TIME));
            assertEquals(LOCAL_DATE_TIME, SHANGHAI_FORMATTER.toLocalDateTime(LOCAL_DATE_TIME));
        }
        {
            // DateKit convenience methods delegate to the default formatter
            ZoneId defaultZone = ZoneId.systemDefault();
            ZonedDateTime zoned = INSTANT.atZone(defaultZone);
            assertSame(DATE, DateKit.toDate(DATE));
            assertEquals(INSTANT, DateKit.toInstant(DATE));
            assertEquals(zoned.toLocalDateTime(), DateKit.toLocalDateTime(DATE));
            assertEquals(zoned, DateKit.toZonedDateTime(DATE));
            assertEquals(zoned.toOffsetDateTime(), DateKit.toOffsetDateTime(DATE));
            assertEquals(zoned.toLocalDate(), DateKit.toLocalDate(DATE));
            assertEquals(zoned.toLocalTime(), DateKit.toLocalTime(DATE));
            assertEquals(
                Date.from(LOCAL_DATE_TIME.atZone(defaultZone).toInstant()),
                DateKit.toDate(LOCAL_DATE_TIME)
            );
            assertEquals(
                LOCAL_DATE_TIME.atZone(defaultZone).toInstant(),
                DateKit.toInstant(LOCAL_DATE_TIME)
            );
            assertEquals(LOCAL_DATE_TIME, DateKit.toLocalDateTime(LOCAL_DATE_TIME));
            assertEquals(LOCAL_DATE_TIME.atZone(defaultZone), DateKit.toZonedDateTime(LOCAL_DATE_TIME));
            assertEquals(
                LOCAL_DATE_TIME.atZone(defaultZone).toOffsetDateTime(),
                DateKit.toOffsetDateTime(LOCAL_DATE_TIME)
            );
            assertEquals(LOCAL_DATE, DateKit.toLocalDate(LOCAL_DATE_TIME));
            assertEquals(LOCAL_TIME, DateKit.toLocalTime(LOCAL_DATE_TIME));
        }
    }

    @Test
    public void testSafeOperations() {
        {
            // Formatting returns null for null input or failed formatting
            assertEquals(LOCAL_DATE_TIME_TEXT, SHANGHAI_FORMATTER.formatSafe(DATE));
            assertEquals(LOCAL_DATE_TIME_TEXT, SHANGHAI_FORMATTER.formatSafe(LOCAL_DATE_TIME));
            assertNull(DateKit.formatSafe((Date) null));
            assertNull(DateKit.formatSafe((TemporalAccessor) null));
            assertNull(DateKit.formatSafe(new ErrDate()));
            assertNull(DateKit.formatSafe(new ErrTime()));
            assertNull(SHANGHAI_FORMATTER.formatSafe(LOCAL_DATE));
        }
        {
            // Parsing returns the value for valid input and null for failures
            assertEquals(DATE, SHANGHAI_FORMATTER.parseSafe(LOCAL_DATE_TIME_TEXT, Date.class));
            assertEquals(INSTANT, SHANGHAI_FORMATTER.parseSafe(LOCAL_DATE_TIME_TEXT, Instant.class));
            assertEquals(LOCAL_DATE_TIME, SHANGHAI_FORMATTER.parseSafe(LOCAL_DATE_TIME_TEXT, LocalDateTime.class));
            assertEquals(ZONED_DATE_TIME, SHANGHAI_FORMATTER.parseSafe(LOCAL_DATE_TIME_TEXT, ZonedDateTime.class));
            assertEquals(OFFSET_DATE_TIME, SHANGHAI_FORMATTER.parseSafe(LOCAL_DATE_TIME_TEXT, OffsetDateTime.class));
            assertEquals(LOCAL_DATE, SHANGHAI_FORMATTER.parseSafe(LOCAL_DATE_TIME_TEXT, LocalDate.class));
            assertEquals(LOCAL_TIME, SHANGHAI_FORMATTER.parseSafe(LOCAL_DATE_TIME_TEXT, LocalTime.class));
            assertEquals(LOCAL_DATE, DateKit.parseSafe(LOCAL_DATE_TIME_TEXT, LocalDate.class));
            assertNull(DateKit.parseSafe("hahaha", Date.class));
            assertNull(DateKit.parseSafe(null, Date.class));
            assertNull(SHANGHAI_FORMATTER.parseSafe(LOCAL_DATE_TIME_TEXT, String.class));
            assertNull(SHANGHAI_FORMATTER.parseSafe(null, Date.class));
            DateFormatter instantFormatter = DateFormatter.ofFormatter(DateTimeFormatter.ISO_INSTANT);
            assertNull(instantFormatter.parseSafe(DateTimeFormatter.ISO_INSTANT.format(INSTANT), LocalDateTime.class));
        }
        {
            // Conversion returns the value for valid input and null for failures
            assertEquals(ZONED_DATE_TIME, SHANGHAI_FORMATTER.toDateSafe(LOCAL_DATE_TIME, ZonedDateTime.class));
            assertEquals(INSTANT, SHANGHAI_FORMATTER.toDateSafe(DATE, Instant.class));
            assertSame(LOCAL_DATE_TIME, DateKit.toDateSafe(LOCAL_DATE_TIME, LocalDateTime.class));
            assertNull(DateKit.toDateSafe((Date) null, ZonedDateTime.class));
            assertNull(DateKit.toDateSafe((TemporalAccessor) null, ZonedDateTime.class));
            assertNull(DateKit.toDateSafe(DATE, String.class));
            assertNull(DateKit.toDateSafe(INSTANT, String.class));
            assertNull(SHANGHAI_FORMATTER.toDateSafe(DATE, String.class));
            assertNull(SHANGHAI_FORMATTER.toDateSafe(INSTANT, String.class));
            assertNull(SHANGHAI_FORMATTER.toDateSafe(LOCAL_DATE, Instant.class));
        }
    }

    @Test
    public void testFailures() {
        {
            // Invalid input or an unsupported target type fails parsing
            DateException exception = assertThrows(DateException.class, () -> DateKit.parse("hahaha", Date.class));
            assertTrue(exception instanceof FjRuntimeException);
            assertThrows(DateException.class, () -> SHANGHAI_FORMATTER.parse(LOCAL_DATE_TIME_TEXT, String.class));
        }
        {
            // Unsupported or incompatible conversion targets fail
            assertThrows(DateException.class, () -> SHANGHAI_FORMATTER.toDate(DATE, String.class));
            assertThrows(DateException.class, () -> SHANGHAI_FORMATTER.toDate(INSTANT, String.class));
            assertThrows(DateException.class, () -> SHANGHAI_FORMATTER.toDate(LOCAL_DATE, Instant.class));
        }
    }

    @Test
    public void testExceptionConstructors() {
        {
            // No-argument constructor
            DateException exception = new DateException();
            assertNull(exception.getMessage());
            assertNull(exception.getCause());
        }
        {
            // Message constructor
            DateException exception = new DateException("message");
            assertEquals("message", exception.getMessage());
            assertNull(exception.getCause());
        }
        {
            // Message and cause constructor
            Throwable cause = new RuntimeException("cause");
            DateException exception = new DateException("message", cause);
            assertEquals("message", exception.getMessage());
            assertSame(cause, exception.getCause());
        }
        {
            // Cause constructor
            Throwable cause = new RuntimeException("cause");
            DateException exception = new DateException(cause);
            assertNull(exception.getMessage());
            assertSame(cause, exception.getCause());
        }
    }

    private static final class ErrDate extends Date {
        @Override
        public Instant toInstant() {
            throw new RuntimeException();
        }

        @Override
        public long getTime() {
            throw new RuntimeException();
        }
    }

    private static final class ErrTime implements TemporalAccessor {

        @Override
        public boolean isSupported(TemporalField field) {
            throw new RuntimeException();
        }

        @Override
        public long getLong(TemporalField field) {
            throw new RuntimeException();
        }
    }
}
