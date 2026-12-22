package tests.core.base.date;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import space.sunqian.fj.base.date.DateException;
import space.sunqian.fj.base.date.DateFormatter;
import space.sunqian.fj.base.date.DateKit;
import space.sunqian.fj.base.date.DatePattern;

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
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class DateTest {

    private static final ZoneId SHANGHAI = ZoneId.of("Asia/Shanghai");
    private static final ZoneId NEW_YORK = ZoneId.of("America/New_York");
    private static final ZoneId PARIS = ZoneId.of("Europe/Paris");
    private static final ZoneId DEFAULT_ZONE = ZoneId.systemDefault();
    private static final String PATTERN = "yyyy-MM-dd HH:mm:ss";
    private static final String INVALID_PATTERN = PATTERN + "#";
    private static final LocalDateTime LOCAL_DATE_TIME = LocalDateTime.of(2024, 3, 15, 10, 30, 45, 123_000_000);
    private static final ZoneOffset SHANGHAI_OFFSET = SHANGHAI.getRules().getOffset(LOCAL_DATE_TIME);
    private static final Instant INSTANT = LOCAL_DATE_TIME.atZone(SHANGHAI).toInstant();
    private static final ZonedDateTime ZONED_DATE_TIME = INSTANT.atZone(SHANGHAI);
    private static final OffsetDateTime OFFSET_DATE_TIME = LOCAL_DATE_TIME.atOffset(SHANGHAI_OFFSET);
    private static final LocalDate LOCAL_DATE = LOCAL_DATE_TIME.toLocalDate();
    private static final LocalTime LOCAL_TIME = LOCAL_DATE_TIME.toLocalTime();
    private static final String LOCAL_DATE_TIME_TEXT = "2024-03-15 10:30:45.123";
    private static final DateFormatter SHANGHAI_FORMATTER =
        DateFormatter.ofPattern(DatePattern.DEFAULT_PATTERN, SHANGHAI);
    private static final RuntimeException CAUSE = new RuntimeException("cause");

    private static Date date() {
        return Date.from(INSTANT);
    }

    @Test
    public void testNowOffset() {
        Instant before = Instant.now();
        ZoneOffset expectedBefore = DEFAULT_ZONE.getRules().getOffset(before);
        ZoneOffset actual = DateKit.nowOffset();
        Instant after = Instant.now();
        ZoneOffset expectedAfter = DEFAULT_ZONE.getRules().getOffset(after);
        assertTrue(expectedBefore.equals(actual) || expectedAfter.equals(actual));
    }

    @ParameterizedTest
    @MethodSource("patternFormatters")
    public void testPatternExposed(DateFormatter formatter, String expectedPattern) {
        assertEquals(expectedPattern, formatter.pattern());
        assertTrue(formatter.hasPattern());
    }

    private static Stream<Arguments> patternFormatters() {
        return Stream.of(
            Arguments.of(DateFormatter.ofPattern(PATTERN, SHANGHAI), PATTERN),
            Arguments.of(DateFormatter.newFormatter(PATTERN, SHANGHAI), PATTERN)
        );
    }

    @ParameterizedTest
    @MethodSource("formatterBasedFormatters")
    public void testNoPattern(DateFormatter formatter) {
        assertFalse(formatter.hasPattern());
        assertThrows(DateException.class, formatter::pattern);
    }

    private static Stream<DateFormatter> formatterBasedFormatters() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(PATTERN);
        return Stream.of(
            DateFormatter.ofFormatter(formatter),
            DateFormatter.newFormatter(formatter)
        );
    }

    @ParameterizedTest
    @MethodSource("formattersAndZones")
    public void testZoneId(DateFormatter formatter, ZoneId expectedZone) {
        assertEquals(expectedZone, formatter.zoneId());
    }

    private static Stream<Arguments> formattersAndZones() {
        DateTimeFormatter plain = DateTimeFormatter.ofPattern(PATTERN);
        DateTimeFormatter zoned = DateTimeFormatter.ISO_INSTANT.withZone(SHANGHAI);
        return Stream.of(
            Arguments.of(DateFormatter.ofPattern(PATTERN), DEFAULT_ZONE),
            Arguments.of(DateFormatter.ofPattern(PATTERN, SHANGHAI), SHANGHAI),
            Arguments.of(DateFormatter.newFormatter(PATTERN, SHANGHAI), SHANGHAI),
            Arguments.of(DateFormatter.ofFormatter(plain), DEFAULT_ZONE),
            Arguments.of(DateFormatter.ofFormatter(zoned), SHANGHAI),
            Arguments.of(DateFormatter.newFormatter(plain), DEFAULT_ZONE),
            Arguments.of(DateFormatter.newFormatter(zoned), SHANGHAI)
        );
    }

    @Test
    public void testDefaultFormatter() {
        DateFormatter formatter = DateFormatter.defaultFormatter();
        assertEquals(DatePattern.DEFAULT_PATTERN, formatter.pattern());
        assertEquals(DEFAULT_ZONE, formatter.zoneId());
        assertSame(formatter, DateFormatter.ofPattern(DatePattern.DEFAULT_PATTERN));
    }

    @ParameterizedTest
    @MethodSource("invalidPatternFormatters")
    public void testInvalidPattern(Executable factory) {
        assertThrows(DateException.class, factory);
    }

    private static Stream<Executable> invalidPatternFormatters() {
        return Stream.of(
            () -> DateFormatter.ofPattern(INVALID_PATTERN),
            () -> DateFormatter.ofPattern(INVALID_PATTERN, SHANGHAI),
            () -> DateFormatter.newFormatter(INVALID_PATTERN, SHANGHAI)
        );
    }

    @ParameterizedTest
    @MethodSource("formattersAndLocales")
    public void testLocale(Locale expectedLocale, DateFormatter formatter) {
        assertEquals(expectedLocale, formatter.locale());
    }

    private static Stream<Arguments> formattersAndLocales() {
        Locale locale = Locale.FRANCE;
        DateTimeFormatter javaFormatter = DateTimeFormatter.ofPattern("MMMM yyyy HH:mm", locale);
        return Stream.of(
            Arguments.of(locale, DateFormatter.ofPattern("MMMM yyyy HH:mm", locale)),
            Arguments.of(locale, DateFormatter.ofPattern("MMMM yyyy HH:mm", SHANGHAI, locale)),
            Arguments.of(locale, DateFormatter.newFormatter("MMMM yyyy HH:mm", locale)),
            Arguments.of(locale, DateFormatter.newFormatter("MMMM yyyy HH:mm", SHANGHAI, locale)),
            Arguments.of(locale, DateFormatter.ofFormatter(javaFormatter)),
            Arguments.of(locale, DateFormatter.newFormatter(javaFormatter))
        );
    }

    @ParameterizedTest
    @MethodSource("localeFormatters")
    public void testLocaleFormatting(DateFormatter formatter, Locale locale) {
        String expected = DateTimeFormatter.ofPattern("MMMM yyyy HH:mm", locale)
            .withZone(SHANGHAI)
            .format(INSTANT);
        assertEquals(expected, formatter.format(INSTANT));
    }

    private static Stream<Arguments> localeFormatters() {
        return Stream.of(
            Arguments.of(
                DateFormatter.ofPattern("MMMM yyyy HH:mm", SHANGHAI, Locale.FRANCE), Locale.FRANCE
            ),
            Arguments.of(
                DateFormatter.newFormatter("MMMM yyyy HH:mm", SHANGHAI, Locale.FRANCE), Locale.FRANCE
            ),
            Arguments.of(
                DateFormatter.ofPattern("MMMM yyyy HH:mm", SHANGHAI, Locale.US), Locale.US
            ),
            Arguments.of(
                DateFormatter.newFormatter("MMMM yyyy HH:mm", SHANGHAI, Locale.US), Locale.US
            )
        );
    }

    @ParameterizedTest
    @MethodSource("dateFormats")
    public void testFormatDate(DateFormatter formatter, Date date, String expected) {
        assertEquals(expected, formatter.format(date));
    }

    private static Stream<Arguments> dateFormats() {
        DateFormatter utc = DateFormatter.ofPattern(DatePattern.DEFAULT_PATTERN, ZoneOffset.UTC);
        return Stream.of(
            Arguments.of(SHANGHAI_FORMATTER, date(), "2024-03-15 10:30:45.123"),
            Arguments.of(utc, date(), "2024-03-15 02:30:45.123")
        );
    }

    @ParameterizedTest
    @MethodSource("zoneRuleDates")
    public void testFormatDateAppliesZoneRules(DateFormatter formatter, Date date, String expected) {
        assertEquals(expected, formatter.format(date));
    }

    private static Stream<Arguments> zoneRuleDates() {
        DateFormatter newYork = DateFormatter.ofPattern(DatePattern.DEFAULT_PATTERN, NEW_YORK);
        DateFormatter paris = DateFormatter.ofPattern(DatePattern.DEFAULT_PATTERN, PARIS);
        Instant summer = ZonedDateTime.of(2024, 7, 15, 12, 0, 0, 0, NEW_YORK).toInstant();
        Instant winter = ZonedDateTime.of(2024, 1, 15, 12, 0, 0, 0, NEW_YORK).toInstant();
        Instant historical = ZonedDateTime.of(1900, 1, 1, 0, 0, 0, 0, PARIS).toInstant();
        return Stream.of(
            Arguments.of(newYork, Date.from(summer), "2024-07-15 12:00:00.000"),
            Arguments.of(newYork, Date.from(winter), "2024-01-15 12:00:00.000"),
            Arguments.of(paris, Date.from(historical), "1900-01-01 00:00:00.000")
        );
    }

    @ParameterizedTest
    @MethodSource("temporalFormats")
    public void testFormatTemporalAccessor(DateFormatter formatter, TemporalAccessor time, String expected) {
        assertEquals(expected, formatter.format(time));
    }

    private static Stream<Arguments> temporalFormats() {
        return Stream.of(
            Arguments.of(SHANGHAI_FORMATTER, INSTANT, LOCAL_DATE_TIME_TEXT),
            Arguments.of(SHANGHAI_FORMATTER, LOCAL_DATE_TIME, LOCAL_DATE_TIME_TEXT),
            Arguments.of(SHANGHAI_FORMATTER, ZONED_DATE_TIME, LOCAL_DATE_TIME_TEXT),
            Arguments.of(SHANGHAI_FORMATTER, OFFSET_DATE_TIME, LOCAL_DATE_TIME_TEXT),
            Arguments.of(
                DateFormatter.ofFormatter(DateTimeFormatter.ISO_DATE),
                LOCAL_DATE,
                DateTimeFormatter.ISO_DATE.format(LOCAL_DATE)
            ),
            Arguments.of(
                DateFormatter.ofFormatter(DateTimeFormatter.ISO_TIME),
                LOCAL_TIME,
                DateTimeFormatter.ISO_TIME.format(LOCAL_TIME)
            )
        );
    }

    @ParameterizedTest
    @MethodSource("javaFormatterFormats")
    public void testFormatWithDateTimeFormatter(DateFormatter formatter, Date date, String expected) {
        assertEquals(expected, formatter.format(date));
    }

    private static Stream<Arguments> javaFormatterFormats() {
        DateTimeFormatter patternFormatter = DateTimeFormatter.ofPattern(DatePattern.DEFAULT_PATTERN);
        String patternExpected = patternFormatter.withZone(DEFAULT_ZONE).format(INSTANT);
        DateTimeFormatter zonedFormatter = DateTimeFormatter.ISO_ZONED_DATE_TIME.withZone(SHANGHAI);
        return Stream.of(
            Arguments.of(DateFormatter.ofFormatter(patternFormatter), date(), patternExpected),
            Arguments.of(
                DateFormatter.ofFormatter(zonedFormatter),
                date(),
                DateTimeFormatter.ISO_ZONED_DATE_TIME.format(ZONED_DATE_TIME)
            ),
            Arguments.of(
                DateFormatter.ofFormatter(DateTimeFormatter.ISO_INSTANT),
                date(),
                DateTimeFormatter.ISO_INSTANT.format(INSTANT)
            )
        );
    }

    @Test
    public void testKitFormatDate() {
        String expected = DateTimeFormatter.ofPattern(DatePattern.DEFAULT_PATTERN)
            .withZone(DEFAULT_ZONE)
            .format(INSTANT);
        assertEquals(expected, DateKit.format(date()));
    }

    @ParameterizedTest
    @MethodSource("kitTemporalFormats")
    public void testKitFormatTemporalAccessor(TemporalAccessor time, String expected) {
        assertEquals(expected, DateKit.format(time));
    }

    private static Stream<Arguments> kitTemporalFormats() {
        String instantExpected = DateTimeFormatter.ofPattern(DatePattern.DEFAULT_PATTERN)
            .withZone(DEFAULT_ZONE)
            .format(INSTANT);
        return Stream.of(
            Arguments.of(INSTANT, instantExpected),
            Arguments.of(LOCAL_DATE_TIME, LOCAL_DATE_TIME_TEXT),
            Arguments.of(ZONED_DATE_TIME, LOCAL_DATE_TIME_TEXT),
            Arguments.of(OFFSET_DATE_TIME, LOCAL_DATE_TIME_TEXT)
        );
    }

    @ParameterizedTest
    @MethodSource("parseTargets")
    public void testParseTargetTypes(Class<?> targetType, Object expected) {
        assertEquals(expected, SHANGHAI_FORMATTER.parse(LOCAL_DATE_TIME_TEXT, targetType));
    }

    private static Stream<Arguments> parseTargets() {
        return Stream.of(
            Arguments.of(Date.class, date()),
            Arguments.of(Instant.class, INSTANT),
            Arguments.of(LocalDateTime.class, LOCAL_DATE_TIME),
            Arguments.of(ZonedDateTime.class, ZONED_DATE_TIME),
            Arguments.of(OffsetDateTime.class, OFFSET_DATE_TIME),
            Arguments.of(LocalDate.class, LOCAL_DATE),
            Arguments.of(LocalTime.class, LOCAL_TIME)
        );
    }

    @Test
    public void testKitParse() {
        assertEquals(LOCAL_DATE_TIME, DateKit.parse(LOCAL_DATE_TIME_TEXT, LocalDateTime.class));
    }

    @ParameterizedTest
    @MethodSource("offsetParses")
    public void testParseOffsetOverridesZone(
        DateFormatter formatter, String text, Class<?> targetType, Object expected
    ) {
        assertEquals(expected, formatter.parse(text, targetType));
    }

    private static Stream<Arguments> offsetParses() {
        DateFormatter formatter = DateFormatter.ofPattern("yyyy-MM-dd HH:mm:ssXXX", SHANGHAI);
        LocalDateTime local = LocalDateTime.of(2024, 3, 15, 4, 30, 45);
        ZoneOffset offset = ZoneOffset.ofHours(2);
        OffsetDateTime expectedOffset = local.atOffset(offset);
        Instant expectedInstant = expectedOffset.toInstant();
        String text = "2024-03-15 04:30:45+02:00";
        return Stream.of(
            Arguments.of(formatter, text, Instant.class, expectedInstant),
            Arguments.of(formatter, text, Date.class, Date.from(expectedInstant)),
            Arguments.of(formatter, text, OffsetDateTime.class, expectedOffset),
            Arguments.of(formatter, text, ZonedDateTime.class, expectedInstant.atZone(offset))
        );
    }

    @ParameterizedTest
    @MethodSource("zoneParses")
    public void testParseZoneOverridesZone(
        DateFormatter formatter, String text, Class<?> targetType, Object expected
    ) {
        assertEquals(expected, formatter.parse(text, targetType));
    }

    private static Stream<Arguments> zoneParses() {
        DateFormatter formatter = DateFormatter.ofPattern("yyyy-MM-dd HH:mm:ss VV", SHANGHAI);
        LocalDateTime local = LocalDateTime.of(2024, 3, 15, 10, 30, 45);
        ZonedDateTime expected = local.atZone(NEW_YORK);
        String text = "2024-03-15 10:30:45 America/New_York";
        return Stream.of(
            Arguments.of(formatter, text, Instant.class, expected.toInstant()),
            Arguments.of(formatter, text, Date.class, Date.from(expected.toInstant())),
            Arguments.of(formatter, text, OffsetDateTime.class, expected.toOffsetDateTime()),
            Arguments.of(formatter, text, ZonedDateTime.class, expected)
        );
    }

    @ParameterizedTest
    @MethodSource("zoneRuleParses")
    public void testParseAppliesZoneRules(DateFormatter formatter, String text, OffsetDateTime expected) {
        assertEquals(expected, formatter.parse(text, OffsetDateTime.class));
    }

    private static Stream<Arguments> zoneRuleParses() {
        DateFormatter newYork = DateFormatter.ofPattern(DatePattern.DEFAULT_PATTERN, NEW_YORK);
        DateFormatter paris = DateFormatter.ofPattern(DatePattern.DEFAULT_PATTERN, PARIS);
        LocalDateTime winter = LocalDateTime.of(2024, 1, 15, 10, 30, 45);
        LocalDateTime summer = LocalDateTime.of(2024, 7, 15, 10, 30, 45);
        LocalDateTime historical = LocalDateTime.of(1900, 1, 1, 0, 0, 0);
        return Stream.of(
            Arguments.of(
                newYork,
                "2024-01-15 10:30:45.000",
                winter.atZone(NEW_YORK).toOffsetDateTime()
            ),
            Arguments.of(
                newYork,
                "2024-07-15 10:30:45.000",
                summer.atZone(NEW_YORK).toOffsetDateTime()
            ),
            Arguments.of(
                paris,
                "1900-01-01 00:00:00.000",
                historical.atZone(PARIS).toOffsetDateTime()
            )
        );
    }

    @ParameterizedTest
    @MethodSource("instantParses")
    public void testParseInstantText(Class<?> targetType, Object expected) {
        DateFormatter formatter = DateFormatter.ofFormatter(DateTimeFormatter.ISO_INSTANT);
        String text = DateTimeFormatter.ISO_INSTANT.format(INSTANT);
        assertEquals(expected, formatter.parse(text, targetType));
    }

    private static Stream<Arguments> instantParses() {
        return Stream.of(
            Arguments.of(Instant.class, INSTANT),
            Arguments.of(Date.class, date()),
            Arguments.of(ZonedDateTime.class, INSTANT.atZone(DEFAULT_ZONE)),
            Arguments.of(OffsetDateTime.class, OffsetDateTime.ofInstant(INSTANT, DEFAULT_ZONE))
        );
    }

    @ParameterizedTest
    @MethodSource("zonedParses")
    public void testParseSafeZonedText(Class<?> targetType, Object expected) {
        DateFormatter formatter = DateFormatter.ofFormatter(DateTimeFormatter.ISO_ZONED_DATE_TIME);
        String text = DateTimeFormatter.ISO_ZONED_DATE_TIME.format(ZONED_DATE_TIME);
        assertEquals(expected, formatter.parseSafe(text, targetType));
    }

    private static Stream<Arguments> zonedParses() {
        return Stream.of(
            Arguments.of(ZonedDateTime.class, ZONED_DATE_TIME),
            Arguments.of(OffsetDateTime.class, OFFSET_DATE_TIME)
        );
    }

    @ParameterizedTest
    @MethodSource("convenienceParsers")
    public void testParseConvenience(
        Function<CharSequence, Object> parser, CharSequence text, Object expected
    ) {
        assertEquals(expected, parser.apply(text));
    }

    private static Stream<Arguments> convenienceParsers() {
        return Stream.of(
            Arguments.of(
                (Function<CharSequence, Object>) SHANGHAI_FORMATTER::parseDate,
                LOCAL_DATE_TIME_TEXT,
                date()
            ),
            Arguments.of(
                (Function<CharSequence, Object>) SHANGHAI_FORMATTER::parseInstant,
                LOCAL_DATE_TIME_TEXT,
                INSTANT
            ),
            Arguments.of(
                (Function<CharSequence, Object>) SHANGHAI_FORMATTER::parseLocalDateTime,
                LOCAL_DATE_TIME_TEXT,
                LOCAL_DATE_TIME
            ),
            Arguments.of(
                (Function<CharSequence, Object>) SHANGHAI_FORMATTER::parseZonedDateTime,
                LOCAL_DATE_TIME_TEXT,
                ZONED_DATE_TIME
            ),
            Arguments.of(
                (Function<CharSequence, Object>) SHANGHAI_FORMATTER::parseOffsetDateTime,
                LOCAL_DATE_TIME_TEXT,
                OFFSET_DATE_TIME
            ),
            Arguments.of(
                (Function<CharSequence, Object>) SHANGHAI_FORMATTER::parseLocalDate,
                LOCAL_DATE_TIME_TEXT,
                LOCAL_DATE
            ),
            Arguments.of(
                (Function<CharSequence, Object>) SHANGHAI_FORMATTER::parseLocalTime,
                LOCAL_DATE_TIME_TEXT,
                LOCAL_TIME
            )
        );
    }

    @ParameterizedTest
    @MethodSource("kitConvenienceParsers")
    public void testKitParseConvenience(
        Function<CharSequence, Object> parser, CharSequence text, Object expected
    ) {
        assertEquals(expected, parser.apply(text));
    }

    private static Stream<Arguments> kitConvenienceParsers() {
        DateFormatter formatter = DateFormatter.defaultFormatter();
        String dateText = formatter.format(date());
        String instantText = formatter.format(INSTANT);
        ZonedDateTime zoned = INSTANT.atZone(DEFAULT_ZONE);
        OffsetDateTime offset = zoned.toOffsetDateTime();
        String zonedText = formatter.format(zoned);
        String offsetText = formatter.format(offset);
        return Stream.of(
            Arguments.of((Function<CharSequence, Object>) DateKit::parseDate, dateText, date()),
            Arguments.of((Function<CharSequence, Object>) DateKit::parseInstant, instantText, INSTANT),
            Arguments.of(
                (Function<CharSequence, Object>) DateKit::parseLocalDateTime,
                LOCAL_DATE_TIME_TEXT,
                LOCAL_DATE_TIME
            ),
            Arguments.of(
                (Function<CharSequence, Object>) text -> DateKit.parseZonedDateTime(text).toInstant(),
                zonedText,
                INSTANT
            ),
            Arguments.of(
                (Function<CharSequence, Object>) text -> DateKit.parseOffsetDateTime(text).toInstant(),
                offsetText,
                INSTANT
            ),
            Arguments.of(
                (Function<CharSequence, Object>) DateKit::parseLocalDate,
                LOCAL_DATE_TIME_TEXT,
                LOCAL_DATE
            ),
            Arguments.of(
                (Function<CharSequence, Object>) DateKit::parseLocalTime,
                LOCAL_DATE_TIME_TEXT,
                LOCAL_TIME
            )
        );
    }

    @ParameterizedTest
    @MethodSource("identityConversions")
    public void testConvertSameTypeReturnsEqualValue(
        Object source, Function<Object, Object> converter
    ) {
        assertEquals(source, converter.apply(source));
    }

    @Test
    public void testToDateReturnsSameDate() {
        Date source = date();
        assertSame(source, SHANGHAI_FORMATTER.toDate(source));
        assertSame(source, DateKit.toDate(source));
    }

    private static Stream<Arguments> identityConversions() {
        return Stream.of(
            Arguments.of(
                date(),
                (Function<Object, Object>) value ->
                    SHANGHAI_FORMATTER.toDate((Date) value, Date.class)
            ),
            Arguments.of(
                date(),
                (Function<Object, Object>) value -> SHANGHAI_FORMATTER.toDate((Date) value)
            ),
            Arguments.of(
                date(),
                (Function<Object, Object>) value -> DateKit.toDate((Date) value, Date.class)
            ),
            Arguments.of(
                date(),
                (Function<Object, Object>) value -> DateKit.toDate((Date) value)
            ),
            Arguments.of(
                LOCAL_DATE_TIME,
                (Function<Object, Object>) value ->
                    SHANGHAI_FORMATTER.toDate((TemporalAccessor) value, LocalDateTime.class)
            ),
            Arguments.of(
                LOCAL_DATE_TIME,
                (Function<Object, Object>) value ->
                    DateKit.toDateSafe((TemporalAccessor) value, LocalDateTime.class)
            ),
            Arguments.of(
                INSTANT,
                (Function<Object, Object>) value ->
                    SHANGHAI_FORMATTER.toDate((TemporalAccessor) value, Instant.class)
            ),
            Arguments.of(
                ZONED_DATE_TIME,
                (Function<Object, Object>) value ->
                    SHANGHAI_FORMATTER.toDate((TemporalAccessor) value, ZonedDateTime.class)
            )
        );
    }

    @ParameterizedTest
    @MethodSource("dateTargetConversions")
    public void testConvertDateToTarget(Class<?> targetType, Object expected) {
        assertEquals(expected, SHANGHAI_FORMATTER.toDate(date(), targetType));
    }

    private static Stream<Arguments> dateTargetConversions() {
        return Stream.of(
            Arguments.of(Instant.class, INSTANT),
            Arguments.of(LocalDateTime.class, LOCAL_DATE_TIME),
            Arguments.of(ZonedDateTime.class, ZONED_DATE_TIME),
            Arguments.of(OffsetDateTime.class, OFFSET_DATE_TIME),
            Arguments.of(LocalDate.class, LOCAL_DATE),
            Arguments.of(LocalTime.class, LOCAL_TIME)
        );
    }

    @ParameterizedTest
    @MethodSource("temporalTargetConversions")
    public void testConvertTemporalAccessorToTarget(
        TemporalAccessor source, Class<?> targetType, Object expected
    ) {
        assertEquals(expected, SHANGHAI_FORMATTER.toDate(source, targetType));
    }

    private static Stream<Arguments> temporalTargetConversions() {
        return Stream.of(
            Arguments.of(LOCAL_DATE_TIME, ZonedDateTime.class, ZONED_DATE_TIME),
            Arguments.of(LOCAL_DATE_TIME, OffsetDateTime.class, OFFSET_DATE_TIME),
            Arguments.of(LOCAL_DATE_TIME, LocalDate.class, LOCAL_DATE),
            Arguments.of(LOCAL_DATE_TIME, LocalTime.class, LOCAL_TIME),
            Arguments.of(INSTANT, ZonedDateTime.class, ZONED_DATE_TIME),
            Arguments.of(INSTANT, OffsetDateTime.class, OFFSET_DATE_TIME),
            Arguments.of(INSTANT, LocalDateTime.class, LOCAL_DATE_TIME),
            Arguments.of(INSTANT, Date.class, date()),
            Arguments.of(INSTANT, LocalDate.class, LOCAL_DATE),
            Arguments.of(INSTANT, LocalTime.class, LOCAL_TIME),
            Arguments.of(ZONED_DATE_TIME, Instant.class, INSTANT),
            Arguments.of(ZONED_DATE_TIME, Date.class, date()),
            Arguments.of(ZONED_DATE_TIME, OffsetDateTime.class, OFFSET_DATE_TIME),
            Arguments.of(ZONED_DATE_TIME, LocalDateTime.class, LOCAL_DATE_TIME)
        );
    }

    @ParameterizedTest
    @MethodSource("kitConversions")
    public void testKitConvert(Object source, Function<Object, Object> converter, Object expected) {
        assertEquals(expected, converter.apply(source));
    }

    private static Stream<Arguments> kitConversions() {
        return Stream.of(
            Arguments.of(
                date(),
                (Function<Object, Object>) value -> DateKit.toDate((Date) value, Instant.class),
                INSTANT
            ),
            Arguments.of(
                INSTANT,
                (Function<Object, Object>) value ->
                    DateKit.toDate((TemporalAccessor) value, Date.class),
                date()
            )
        );
    }

    @ParameterizedTest
    @MethodSource("dateFixedTargetConversions")
    public void testConvertDateFixedTarget(Function<Date, Object> converter, Object expected) {
        assertEquals(expected, converter.apply(date()));
    }

    private static Stream<Arguments> dateFixedTargetConversions() {
        return Stream.of(
            Arguments.of((Function<Date, Object>) SHANGHAI_FORMATTER::toLocalDateTime, LOCAL_DATE_TIME),
            Arguments.of((Function<Date, Object>) SHANGHAI_FORMATTER::toInstant, INSTANT),
            Arguments.of((Function<Date, Object>) SHANGHAI_FORMATTER::toZonedDateTime, ZONED_DATE_TIME),
            Arguments.of((Function<Date, Object>) SHANGHAI_FORMATTER::toOffsetDateTime, OFFSET_DATE_TIME),
            Arguments.of((Function<Date, Object>) SHANGHAI_FORMATTER::toLocalDate, LOCAL_DATE),
            Arguments.of((Function<Date, Object>) SHANGHAI_FORMATTER::toLocalTime, LOCAL_TIME)
        );
    }

    @ParameterizedTest
    @MethodSource("temporalFixedTargetConversions")
    public void testConvertTemporalFixedTarget(
        Function<TemporalAccessor, Object> converter, Object expected
    ) {
        assertEquals(expected, converter.apply(LOCAL_DATE_TIME));
    }

    private static Stream<Arguments> temporalFixedTargetConversions() {
        return Stream.of(
            Arguments.of((Function<TemporalAccessor, Object>) SHANGHAI_FORMATTER::toDate, date()),
            Arguments.of((Function<TemporalAccessor, Object>) SHANGHAI_FORMATTER::toInstant, INSTANT),
            Arguments.of(
                (Function<TemporalAccessor, Object>) SHANGHAI_FORMATTER::toZonedDateTime,
                ZONED_DATE_TIME
            ),
            Arguments.of(
                (Function<TemporalAccessor, Object>) SHANGHAI_FORMATTER::toOffsetDateTime,
                OFFSET_DATE_TIME
            ),
            Arguments.of(
                (Function<TemporalAccessor, Object>) SHANGHAI_FORMATTER::toLocalDate,
                LOCAL_DATE
            ),
            Arguments.of(
                (Function<TemporalAccessor, Object>) SHANGHAI_FORMATTER::toLocalTime,
                LOCAL_TIME
            ),
            Arguments.of(
                (Function<TemporalAccessor, Object>) SHANGHAI_FORMATTER::toLocalDateTime,
                LOCAL_DATE_TIME
            )
        );
    }

    @ParameterizedTest
    @MethodSource("kitDateFixedTargetConversions")
    public void testKitConvertDateFixedTarget(Function<Date, Object> converter, Object expected) {
        assertEquals(expected, converter.apply(date()));
    }

    private static Stream<Arguments> kitDateFixedTargetConversions() {
        ZonedDateTime zoned = INSTANT.atZone(DEFAULT_ZONE);
        return Stream.of(
            Arguments.of((Function<Date, Object>) DateKit::toInstant, INSTANT),
            Arguments.of((Function<Date, Object>) DateKit::toLocalDateTime, zoned.toLocalDateTime()),
            Arguments.of((Function<Date, Object>) DateKit::toZonedDateTime, zoned),
            Arguments.of((Function<Date, Object>) DateKit::toOffsetDateTime, zoned.toOffsetDateTime()),
            Arguments.of((Function<Date, Object>) DateKit::toLocalDate, zoned.toLocalDate()),
            Arguments.of((Function<Date, Object>) DateKit::toLocalTime, zoned.toLocalTime())
        );
    }

    @ParameterizedTest
    @MethodSource("kitTemporalFixedTargetConversions")
    public void testKitConvertTemporalFixedTarget(
        Function<TemporalAccessor, Object> converter, Object expected
    ) {
        assertEquals(expected, converter.apply(LOCAL_DATE_TIME));
    }

    private static Stream<Arguments> kitTemporalFixedTargetConversions() {
        ZonedDateTime zoned = LOCAL_DATE_TIME.atZone(DEFAULT_ZONE);
        return Stream.of(
            Arguments.of(
                (Function<TemporalAccessor, Object>) DateKit::toDate,
                Date.from(LOCAL_DATE_TIME.atZone(DEFAULT_ZONE).toInstant())
            ),
            Arguments.of(
                (Function<TemporalAccessor, Object>) DateKit::toInstant,
                LOCAL_DATE_TIME.atZone(DEFAULT_ZONE).toInstant()
            ),
            Arguments.of(
                (Function<TemporalAccessor, Object>) DateKit::toLocalDateTime,
                LOCAL_DATE_TIME
            ),
            Arguments.of((Function<TemporalAccessor, Object>) DateKit::toZonedDateTime, zoned),
            Arguments.of(
                (Function<TemporalAccessor, Object>) DateKit::toOffsetDateTime,
                zoned.toOffsetDateTime()
            ),
            Arguments.of((Function<TemporalAccessor, Object>) DateKit::toLocalDate, LOCAL_DATE),
            Arguments.of((Function<TemporalAccessor, Object>) DateKit::toLocalTime, LOCAL_TIME)
        );
    }

    @ParameterizedTest
    @MethodSource("formatSafeCases")
    public void testFormatSafe(Supplier<String> formatter, String expected) {
        assertEquals(expected, formatter.get());
    }

    private static Stream<Arguments> formatSafeCases() {
        return Stream.of(
            Arguments.of(
                (Supplier<String>) () -> SHANGHAI_FORMATTER.formatSafe(date()),
                LOCAL_DATE_TIME_TEXT
            ),
            Arguments.of(
                (Supplier<String>) () -> SHANGHAI_FORMATTER.formatSafe(LOCAL_DATE_TIME),
                LOCAL_DATE_TIME_TEXT
            ),
            Arguments.of((Supplier<String>) () -> DateKit.formatSafe((Date) null), (String) null),
            Arguments.of(
                (Supplier<String>) () -> DateKit.formatSafe((TemporalAccessor) null),
                (String) null
            ),
            Arguments.of((Supplier<String>) () -> DateKit.formatSafe(new ErrDate()), (String) null),
            Arguments.of((Supplier<String>) () -> DateKit.formatSafe(new ErrTime()), (String) null),
            Arguments.of(
                (Supplier<String>) () -> SHANGHAI_FORMATTER.formatSafe(LOCAL_DATE),
                (String) null
            )
        );
    }

    @ParameterizedTest
    @MethodSource("parseSafeCases")
    public void testParseSafe(Supplier<Object> parser, Object expected) {
        assertEquals(expected, parser.get());
    }

    private static Stream<Arguments> parseSafeCases() {
        DateFormatter instantFormatter = DateFormatter.ofFormatter(DateTimeFormatter.ISO_INSTANT);
        return Stream.of(
            Arguments.of(
                (Supplier<Object>) () -> SHANGHAI_FORMATTER.parseSafe(LOCAL_DATE_TIME_TEXT, Date.class),
                date()
            ),
            Arguments.of(
                (Supplier<Object>) () -> SHANGHAI_FORMATTER.parseSafe(LOCAL_DATE_TIME_TEXT, Instant.class),
                INSTANT
            ),
            Arguments.of(
                (Supplier<Object>) () -> SHANGHAI_FORMATTER.parseSafe(
                    LOCAL_DATE_TIME_TEXT, LocalDateTime.class
                ),
                LOCAL_DATE_TIME
            ),
            Arguments.of(
                (Supplier<Object>) () -> SHANGHAI_FORMATTER.parseSafe(
                    LOCAL_DATE_TIME_TEXT, ZonedDateTime.class
                ),
                ZONED_DATE_TIME
            ),
            Arguments.of(
                (Supplier<Object>) () -> SHANGHAI_FORMATTER.parseSafe(
                    LOCAL_DATE_TIME_TEXT, OffsetDateTime.class
                ),
                OFFSET_DATE_TIME
            ),
            Arguments.of(
                (Supplier<Object>) () -> SHANGHAI_FORMATTER.parseSafe(LOCAL_DATE_TIME_TEXT, LocalDate.class),
                LOCAL_DATE
            ),
            Arguments.of(
                (Supplier<Object>) () -> SHANGHAI_FORMATTER.parseSafe(LOCAL_DATE_TIME_TEXT, LocalTime.class),
                LOCAL_TIME
            ),
            Arguments.of(
                (Supplier<Object>) () -> DateKit.parseSafe(LOCAL_DATE_TIME_TEXT, LocalDate.class),
                LOCAL_DATE
            ),
            Arguments.of(
                (Supplier<Object>) () -> DateKit.parseSafe("hahaha", Date.class),
                (Object) null
            ),
            Arguments.of(
                (Supplier<Object>) () -> DateKit.parseSafe(null, Date.class),
                (Object) null
            ),
            Arguments.of(
                (Supplier<Object>) () -> SHANGHAI_FORMATTER.parseSafe(LOCAL_DATE_TIME_TEXT, String.class),
                (Object) null
            ),
            Arguments.of(
                (Supplier<Object>) () -> SHANGHAI_FORMATTER.parseSafe(null, Date.class),
                (Object) null
            ),
            Arguments.of(
                (Supplier<Object>) () -> instantFormatter.parseSafe(
                    DateTimeFormatter.ISO_INSTANT.format(INSTANT), LocalDateTime.class
                ),
                (Object) null
            )
        );
    }

    @ParameterizedTest
    @MethodSource("convertSafeCases")
    public void testConvertSafe(Supplier<Object> converter, Object expected) {
        assertEquals(expected, converter.get());
    }

    private static Stream<Arguments> convertSafeCases() {
        return Stream.of(
            Arguments.of(
                (Supplier<Object>) () -> SHANGHAI_FORMATTER.toDateSafe(
                    LOCAL_DATE_TIME, ZonedDateTime.class
                ),
                ZONED_DATE_TIME
            ),
            Arguments.of(
                (Supplier<Object>) () -> SHANGHAI_FORMATTER.toDateSafe(date(), Instant.class),
                INSTANT
            ),
            Arguments.of(
                (Supplier<Object>) () -> DateKit.toDateSafe(LOCAL_DATE_TIME, LocalDateTime.class),
                LOCAL_DATE_TIME
            ),
            Arguments.of(
                (Supplier<Object>) () -> DateKit.toDateSafe((Date) null, ZonedDateTime.class),
                (Object) null
            ),
            Arguments.of(
                (Supplier<Object>) () -> DateKit.toDateSafe((TemporalAccessor) null, ZonedDateTime.class),
                (Object) null
            ),
            Arguments.of(
                (Supplier<Object>) () -> DateKit.toDateSafe(date(), String.class),
                (Object) null
            ),
            Arguments.of(
                (Supplier<Object>) () -> DateKit.toDateSafe(INSTANT, String.class),
                (Object) null
            ),
            Arguments.of(
                (Supplier<Object>) () -> SHANGHAI_FORMATTER.toDateSafe(date(), String.class),
                (Object) null
            ),
            Arguments.of(
                (Supplier<Object>) () -> SHANGHAI_FORMATTER.toDateSafe(INSTANT, String.class),
                (Object) null
            ),
            Arguments.of(
                (Supplier<Object>) () -> SHANGHAI_FORMATTER.toDateSafe(LOCAL_DATE, Instant.class),
                (Object) null
            )
        );
    }

    @Test
    public void testParseRejectsInvalidInput() {
        assertThrows(DateException.class, () -> DateKit.parse("hahaha", Date.class));
    }

    @Test
    public void testParseRejectsUnsupportedTarget() {
        assertThrows(
            DateException.class, () -> SHANGHAI_FORMATTER.parse(LOCAL_DATE_TIME_TEXT, String.class)
        );
    }

    @ParameterizedTest
    @MethodSource("invalidConversions")
    public void testConvertRejectsInvalidTarget(Executable conversion) {
        assertThrows(DateException.class, conversion);
    }

    private static Stream<Executable> invalidConversions() {
        return Stream.of(
            () -> SHANGHAI_FORMATTER.toDate(date(), String.class),
            () -> SHANGHAI_FORMATTER.toDate(INSTANT, String.class),
            () -> SHANGHAI_FORMATTER.toDate(LOCAL_DATE, Instant.class)
        );
    }

    @Test
    public void testDefaultConstructor() {
        DateException exception = new DateException();
        assertNull(exception.getMessage());
        assertNull(exception.getCause());
    }

    @Test
    public void testMessageConstructor() {
        DateException exception = new DateException("message");
        assertEquals("message", exception.getMessage());
        assertNull(exception.getCause());
    }

    @Test
    public void testMessageAndCauseConstructor() {
        DateException exception = new DateException("message", CAUSE);
        assertEquals("message", exception.getMessage());
        assertSame(CAUSE, exception.getCause());
    }

    @Test
    public void testCauseConstructor() {
        DateException exception = new DateException(CAUSE);
        assertNull(exception.getMessage());
        assertSame(CAUSE, exception.getCause());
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
