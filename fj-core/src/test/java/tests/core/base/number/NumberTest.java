package tests.core.base.number;

import internal.test.throwing.ThrowingNumber;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import space.sunqian.fj.base.number.NumberException;
import space.sunqian.fj.base.number.NumberFormatter;
import space.sunqian.fj.base.number.NumberKit;
import space.sunqian.fj.base.number.NumberPattern;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class NumberTest {

    private static final String DECIMAL_PATTERN = "#.00";
    private static final RuntimeException CAUSE = new RuntimeException("cause");

    @Test
    public void testCommonSingleton() {
        NumberFormatter formatter = NumberFormatter.common();
        assertSame(formatter, NumberFormatter.common());
    }

    @ParameterizedTest
    @MethodSource("commonFormats")
    public void testCommonFormat(Number number, String expected) {
        assertEquals(expected, NumberFormatter.common().format(number));
    }

    private static Stream<Arguments> commonFormats() {
        return Stream.of(
            Arguments.of(123, "123"),
            Arguments.of(
                new BigDecimal("123.123456123456123456123456123456123456123456123456"),
                "123.123456123456123456123456123456123456123456123456"
            )
        );
    }

    @ParameterizedTest
    @MethodSource("commonParses")
    public void testCommonParse(CharSequence text, Class<?> targetType, Object expected) {
        assertEquals(expected, NumberFormatter.common().parse(text, targetType));
    }

    private static Stream<Arguments> commonParses() {
        return Stream.of(
            Arguments.of("123", Integer.class, 123),
            Arguments.of(
                "123.123456123456123456123456123456123456123456123456",
                BigDecimal.class,
                new BigDecimal("123.123456123456123456123456123456123456123456123456")
            )
        );
    }

    @ParameterizedTest
    @MethodSource("patternFormatters")
    public void testPatternFormat(NumberFormatter formatter) {
        assertEquals("123.12", formatter.format(123.123456));
    }

    private static Stream<NumberFormatter> patternFormatters() {
        return Stream.of(
            NumberFormatter.ofPattern(DECIMAL_PATTERN, Locale.US),
            NumberFormatter.newFormatter(DECIMAL_PATTERN, Locale.US)
        );
    }

    @ParameterizedTest
    @MethodSource("patternParses")
    public void testPatternParse(NumberFormatter formatter, Class<?> targetType, Object expected) {
        assertEquals(expected, formatter.parse("123.123456", targetType));
    }

    private static Stream<Arguments> patternParses() {
        NumberFormatter cached = NumberFormatter.ofPattern(DECIMAL_PATTERN, Locale.US);
        NumberFormatter created = NumberFormatter.newFormatter(DECIMAL_PATTERN, Locale.US);
        return Stream.of(
            Arguments.of(cached, Double.class, 123.123456),
            Arguments.of(cached, BigDecimal.class, new BigDecimal("123.123456")),
            Arguments.of(created, Double.class, 123.123456)
        );
    }

    @Test
    public void testOfPatternCached() {
        assertSame(
            NumberFormatter.ofPattern(NumberPattern.DEFAULT_PATTERN),
            NumberFormatter.ofPattern(NumberPattern.DEFAULT_PATTERN)
        );
    }

    @ParameterizedTest
    @MethodSource("invalidPatternFactories")
    public void testPatternRejectsInvalidPattern(Executable factory) {
        assertThrows(IllegalArgumentException.class, factory);
    }

    private static Stream<Executable> invalidPatternFactories() {
        return Stream.of(
            () -> NumberFormatter.ofPattern("0.0.0"),
            () -> NumberFormatter.newFormatter("0.0.0")
        );
    }

    @Test
    public void testNewFormatterCreatesNewInstance() {
        assertNotSame(
            NumberFormatter.newFormatter(NumberPattern.DEFAULT_PATTERN),
            NumberFormatter.newFormatter(NumberPattern.DEFAULT_PATTERN)
        );
    }

    @Test
    public void testNewFormatterSupplier() {
        AtomicInteger calls = new AtomicInteger();
        Supplier<DecimalFormat> supplier = () -> {
            calls.incrementAndGet();
            return new DecimalFormat(DECIMAL_PATTERN, DecimalFormatSymbols.getInstance(Locale.US));
        };
        NumberFormatter formatter = NumberFormatter.newFormatter(supplier);
        assertEquals("123.12", formatter.format(123.123456));
        assertEquals(1, calls.get());
        Double number = formatter.parse("123.123456", Double.class);
        assertEquals(123.123456, number);
        assertEquals(2, calls.get());
    }

    @ParameterizedTest
    @MethodSource("germanFormatters")
    public void testLocaleFormat(NumberFormatter formatter) {
        assertEquals("123,46", formatter.format(123.456));
    }

    @ParameterizedTest
    @MethodSource("germanFormatters")
    public void testLocaleParse(NumberFormatter formatter) {
        assertEquals(new BigDecimal("123.45"), formatter.parse("123,45", BigDecimal.class));
    }

    private static Stream<NumberFormatter> germanFormatters() {
        return Stream.of(
            NumberFormatter.ofPattern(DECIMAL_PATTERN, Locale.GERMANY),
            NumberFormatter.newFormatter(DECIMAL_PATTERN, Locale.GERMANY)
        );
    }

    @Test
    public void testOfPatternDistinguishesLocales() {
        assertNotSame(
            NumberFormatter.ofPattern(DECIMAL_PATTERN, Locale.GERMANY),
            NumberFormatter.ofPattern(DECIMAL_PATTERN, Locale.US)
        );
    }

    @ParameterizedTest
    @MethodSource("commonParseNumbers")
    public void testCommonParseNumber(CharSequence text, Number expected, Class<?> expectedType) {
        Number actual = NumberFormatter.common().parseNumber(text);
        assertEquals(expected, actual);
        assertInstanceOf(expectedType, actual);
    }

    private static Stream<Arguments> commonParseNumbers() {
        return Stream.of(
            Arguments.of("123", 123, Integer.class),
            Arguments.of("123.45", new BigDecimal("123.45"), BigDecimal.class)
        );
    }

    @Test
    public void testCommonParseNumberRange() {
        assertEquals(
            new BigDecimal("123.45"),
            NumberFormatter.common().parseNumber("xx123.45yy", 2, 8)
        );
    }

    @ParameterizedTest
    @MethodSource("patternParseNumbers")
    public void testPatternFormatterParseNumber(Supplier<Number> parser, double expected) {
        assertEquals(expected, parser.get().doubleValue(), 0.00001);
    }

    private static Stream<Arguments> patternParseNumbers() {
        NumberFormatter patterned = NumberFormatter.ofPattern(DECIMAL_PATTERN, Locale.US);
        return Stream.of(
            Arguments.of((Supplier<Number>) () -> patterned.parseNumber("123.45"), 123.45),
            Arguments.of(
                (Supplier<Number>) () -> patterned.parseNumber("xx123.45yy", 2, 8),
                123.45
            )
        );
    }

    @ParameterizedTest
    @MethodSource("invalidParseNumbers")
    public void testParseNumberRejectsInvalidInput(Executable parser) {
        assertThrows(NumberException.class, parser);
    }

    private static Stream<Executable> invalidParseNumbers() {
        NumberFormatter common = NumberFormatter.common();
        NumberFormatter patterned = NumberFormatter.ofPattern(DECIMAL_PATTERN, Locale.US);
        return Stream.of(
            () -> common.parseNumber("123", 2, 1),
            () -> patterned.parseNumber("123.45junk")
        );
    }

    @ParameterizedTest
    @MethodSource("fractionalIntegralParses")
    public void testParseRejectsFractionalIntegralValues(Executable parse) {
        assertThrows(NumberException.class, parse);
    }

    private static Stream<Executable> fractionalIntegralParses() {
        NumberFormatter common = NumberFormatter.common();
        NumberFormatter patterned = NumberFormatter.ofPattern(DECIMAL_PATTERN, Locale.US);
        return Stream.of(
            () -> common.parse("1.5", int.class),
            () -> patterned.parse("1.5", int.class),
            () -> patterned.parse("1.5", Integer.class),
            () -> patterned.parse("1.5", BigInteger.class)
        );
    }

    @ParameterizedTest
    @MethodSource("outOfRangeIntegralParses")
    public void testParseRejectsOutOfRangeIntegralValues(Executable parse) {
        assertThrows(NumberException.class, parse);
    }

    private static Stream<Executable> outOfRangeIntegralParses() {
        NumberFormatter common = NumberFormatter.common();
        NumberFormatter patterned = NumberFormatter.ofPattern(DECIMAL_PATTERN, Locale.US);
        return Stream.of(
            () -> common.parse("300", byte.class),
            () -> patterned.parse("300", byte.class),
            () -> patterned.parse("300", Byte.class),
            () -> patterned.parse("32768", short.class),
            () -> patterned.parse("2147483648", int.class),
            () -> patterned.parse("2147483648", Integer.class),
            () -> common.parse("65536", char.class),
            () -> patterned.parse("65536", char.class),
            () -> common.parse("-1", char.class),
            () -> patterned.parse("-1", char.class)
        );
    }

    @ParameterizedTest
    @MethodSource("integralParses")
    public void testParseIntegralValues(CharSequence text, Class<?> targetType, Object expected) {
        NumberFormatter patterned = NumberFormatter.ofPattern(DECIMAL_PATTERN, Locale.US);
        assertEquals(expected, patterned.parse(text, targetType));
    }

    private static Stream<Arguments> integralParses() {
        return Stream.of(
            Arguments.of("127", byte.class, (byte) 127),
            Arguments.of("32767", short.class, (short) 32767),
            Arguments.of("65", char.class, 'A'),
            Arguments.of("123", int.class, 123),
            Arguments.of("123", long.class, 123L),
            Arguments.of("123", BigInteger.class, new BigInteger("123")),
            Arguments.of("123.0", int.class, 123)
        );
    }

    @ParameterizedTest
    @MethodSource("quickParsers")
    public void testQuickParse(Function<CharSequence, Object> parser, CharSequence text, Object expected) {
        assertEquals(expected, parser.apply(text));
    }

    private static Stream<Arguments> quickParsers() {
        NumberFormatter formatter = NumberFormatter.common();
        return Stream.of(
            Arguments.of((Function<CharSequence, Object>) text -> formatter.parseByte(text), "123", (byte) 123),
            Arguments.of((Function<CharSequence, Object>) text -> formatter.parseShort(text), "123", (short) 123),
            Arguments.of((Function<CharSequence, Object>) text -> formatter.parseChar(text), "65", 'A'),
            Arguments.of((Function<CharSequence, Object>) text -> formatter.parseInt(text), "123", 123),
            Arguments.of((Function<CharSequence, Object>) text -> formatter.parseLong(text), "123", 123L),
            Arguments.of((Function<CharSequence, Object>) text -> formatter.parseFloat(text), "123", 123f),
            Arguments.of((Function<CharSequence, Object>) text -> formatter.parseDouble(text), "123", 123.0),
            Arguments.of(
                (Function<CharSequence, Object>) text -> formatter.parseBigInteger(text),
                "12345678901234567890",
                new BigInteger("12345678901234567890")
            ),
            Arguments.of(
                (Function<CharSequence, Object>) text -> formatter.parseBigDecimal(text),
                "123.45",
                new BigDecimal("123.45")
            )
        );
    }

    @ParameterizedTest
    @MethodSource("quickConverters")
    public void testQuickConvert(Function<Number, Object> converter, Number number, Object expected) {
        assertEquals(expected, converter.apply(number));
    }

    private static Stream<Arguments> quickConverters() {
        NumberFormatter formatter = NumberFormatter.ofPattern(DECIMAL_PATTERN, Locale.US);
        return Stream.of(
            Arguments.of(
                (Function<Number, Object>) number -> formatter.toNumber(number, Integer.class),
                123,
                123
            ),
            Arguments.of((Function<Number, Object>) number -> formatter.toByte(number), 123, (byte) 123),
            Arguments.of((Function<Number, Object>) number -> formatter.toShort(number), 123, (short) 123),
            Arguments.of((Function<Number, Object>) number -> formatter.toChar(number), 123, (char) 123),
            Arguments.of((Function<Number, Object>) number -> formatter.toInt(number), 123, 123),
            Arguments.of((Function<Number, Object>) number -> formatter.toLong(number), 123, 123L),
            Arguments.of((Function<Number, Object>) number -> formatter.toFloat(number), 123, 123f),
            Arguments.of((Function<Number, Object>) number -> formatter.toDouble(number), 123, 123.0),
            Arguments.of(
                (Function<Number, Object>) number -> formatter.toBigInteger(number),
                123,
                new BigInteger("123")
            ),
            Arguments.of(
                (Function<Number, Object>) number -> formatter.toBigDecimal(number),
                123,
                new BigDecimal("123")
            )
        );
    }

    @ParameterizedTest
    @MethodSource("formatSafeCases")
    public void testFormatSafe(Supplier<String> operation, String expected) {
        assertEquals(expected, operation.get());
    }

    private static Stream<Arguments> formatSafeCases() {
        NumberFormatter formatter = NumberFormatter.ofPattern(DECIMAL_PATTERN, Locale.US);
        return Stream.of(
            Arguments.of((Supplier<String>) () -> formatter.formatSafe(123.123456), "123.12"),
            Arguments.of((Supplier<String>) () -> formatter.formatSafe(null), (String) null),
            Arguments.of(
                (Supplier<String>) () -> formatter.formatSafe(new ThrowingNumber()),
                (String) null
            )
        );
    }

    @ParameterizedTest
    @MethodSource("parseSafeCases")
    public void testParseSafe(Supplier<Object> operation, Object expected) {
        assertEquals(expected, operation.get());
    }

    private static Stream<Arguments> parseSafeCases() {
        NumberFormatter formatter = NumberFormatter.ofPattern(DECIMAL_PATTERN, Locale.US);
        return Stream.of(
            Arguments.of(
                (Supplier<Object>) () -> formatter.parseSafe("123.123456", Double.class),
                123.123456
            ),
            Arguments.of(
                (Supplier<Object>) () -> formatter.parseSafe(null, Double.class),
                (Object) null
            ),
            Arguments.of(
                (Supplier<Object>) () -> formatter.parseSafe("not a number", Double.class),
                (Object) null
            ),
            Arguments.of(
                (Supplier<Object>) () -> formatter.parseSafe("123.12", String.class),
                (Object) null
            )
        );
    }

    @ParameterizedTest
    @MethodSource("threadConfinedFormatters")
    public void testFormattersWithThreadConfinedFormatsAreSafeForConcurrentUse(
        NumberFormatter formatter
    ) throws Exception {
        assertSafeForConcurrentUse(formatter);
    }

    private static Stream<NumberFormatter> threadConfinedFormatters() {
        return Stream.of(
            NumberFormatter.ofPattern(NumberPattern.DEFAULT_PATTERN, Locale.US),
            NumberFormatter.newFormatter(NumberPattern.DEFAULT_PATTERN, Locale.US),
            NumberFormatter.newFormatter(
                () -> new DecimalFormat(
                    NumberPattern.DEFAULT_PATTERN, DecimalFormatSymbols.getInstance(Locale.US)
                )
            )
        );
    }

    private static void assertSafeForConcurrentUse(NumberFormatter formatter) throws Exception {
        int threadCount = 8;
        int iterations = 100;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch start = new CountDownLatch(1);
        List<Future<Boolean>> futures = new ArrayList<>();
        try {
            for (int i = 0; i < threadCount; i++) {
                Callable<Boolean> task = () -> {
                    start.await();
                    for (int j = 0; j < iterations; j++) {
                        if (!"123.12".equals(formatter.format(123.123456))) {
                            return false;
                        }
                        Double number = formatter.parse("123.123456", Double.class);
                        if (!Double.valueOf(123.123456).equals(number)) {
                            return false;
                        }
                    }
                    return true;
                };
                futures.add(executor.submit(task));
            }
            start.countDown();
            for (Future<Boolean> future : futures) {
                assertTrue(future.get(60, TimeUnit.SECONDS));
            }
        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    public void testKitFormat() {
        assertEquals("123", NumberKit.format(123));
    }

    @ParameterizedTest
    @MethodSource("kitFormatSafeCases")
    public void testKitFormatSafe(Number number, String expected) {
        assertEquals(expected, NumberKit.formatSafe(number));
    }

    private static Stream<Arguments> kitFormatSafeCases() {
        return Stream.of(
            Arguments.of(123, "123"),
            Arguments.of((Number) null, (String) null)
        );
    }

    @ParameterizedTest
    @MethodSource("kitParses")
    public void testKitParse(CharSequence text, Class<?> targetType, Object expected) {
        assertEquals(expected, NumberKit.parse(text, targetType));
    }

    private static Stream<Arguments> kitParses() {
        return Stream.of(
            Arguments.of("-123", byte.class, (byte) -123),
            Arguments.of("-123", Byte.class, (byte) -123),
            Arguments.of("-123", short.class, (short) -123),
            Arguments.of("-123", Short.class, (short) -123),
            Arguments.of("65", char.class, 'A'),
            Arguments.of("65", Character.class, 'A'),
            Arguments.of("123", int.class, 123),
            Arguments.of("123", Integer.class, 123),
            Arguments.of("123", long.class, 123L),
            Arguments.of("123", Long.class, 123L),
            Arguments.of("123", float.class, 123f),
            Arguments.of("123", Float.class, 123f),
            Arguments.of("123", double.class, 123.0),
            Arguments.of("123", Double.class, 123.0),
            Arguments.of(
                "1234567890123456789",
                BigInteger.class,
                new BigInteger("1234567890123456789")
            ),
            Arguments.of("123.45", BigDecimal.class, new BigDecimal("123.45"))
        );
    }

    @ParameterizedTest
    @MethodSource("kitQuickParsers")
    public void testKitParseConvenience(
        Function<CharSequence, Object> parser, CharSequence text, Object expected
    ) {
        assertEquals(expected, parser.apply(text));
    }

    private static Stream<Arguments> kitQuickParsers() {
        return Stream.of(
            Arguments.of((Function<CharSequence, Object>) text -> NumberKit.parseByte(text), "123", (byte) 123),
            Arguments.of((Function<CharSequence, Object>) text -> NumberKit.parseShort(text), "123", (short) 123),
            Arguments.of((Function<CharSequence, Object>) text -> NumberKit.parseChar(text), "65", 'A'),
            Arguments.of((Function<CharSequence, Object>) text -> NumberKit.parseInt(text), "123", 123),
            Arguments.of((Function<CharSequence, Object>) text -> NumberKit.parseLong(text), "123", 123L),
            Arguments.of((Function<CharSequence, Object>) text -> NumberKit.parseFloat(text), "123", 123f),
            Arguments.of((Function<CharSequence, Object>) text -> NumberKit.parseDouble(text), "123", 123.0),
            Arguments.of(
                (Function<CharSequence, Object>) text -> NumberKit.parseBigInteger(text),
                "12345678901234567890",
                new BigInteger("12345678901234567890")
            ),
            Arguments.of(
                (Function<CharSequence, Object>) text -> NumberKit.parseBigDecimal(text),
                "123.45",
                new BigDecimal("123.45")
            )
        );
    }

    @ParameterizedTest
    @MethodSource("kitParseSafeCases")
    public void testKitParseSafe(CharSequence text, Class<?> targetType, Object expected) {
        assertEquals(expected, NumberKit.parseSafe(text, targetType));
    }

    private static Stream<Arguments> kitParseSafeCases() {
        return Stream.of(
            Arguments.of("123", Integer.class, 123),
            Arguments.of((CharSequence) null, Integer.class, (Object) null),
            Arguments.of("123", String.class, (Object) null)
        );
    }

    @ParameterizedTest
    @MethodSource("kitParseNumbers")
    public void testKitParseNumber(CharSequence text, Number expected) {
        Number actual = NumberKit.parseNumber(text);
        assertEquals(expected, actual);
        assertEquals(expected.getClass(), actual.getClass());
    }

    private static Stream<Arguments> kitParseNumbers() {
        return Stream.of(
            Arguments.of("123", 123),
            Arguments.of("+123", 123),
            Arguments.of("-123", -123),
            Arguments.of("123456789", 123456789),
            Arguments.of("1234567890", 1234567890L),
            Arguments.of("+1234567890", 1234567890L),
            Arguments.of("-1234567890", -1234567890L),
            Arguments.of("-123456789", -123456789),
            Arguments.of("123456789012345678", 123456789012345678L),
            Arguments.of("1234567890123456789", new BigInteger("1234567890123456789")),
            Arguments.of("1.1", new BigDecimal("1.1")),
            Arguments.of("-1.1e12", new BigDecimal("-1.1e12")),
            Arguments.of("2E12", new BigDecimal("2E12")),
            Arguments.of("1e1", new BigDecimal("1e1"))
        );
    }

    @ParameterizedTest
    @MethodSource("kitParseNumberRanges")
    public void testKitParseNumberRange(
        CharSequence text, int start, int end, Number expected
    ) {
        Number actual = NumberKit.parseNumber(text, start, end);
        assertEquals(expected, actual);
        assertEquals(expected.getClass(), actual.getClass());
    }

    private static Stream<Arguments> kitParseNumberRanges() {
        return Stream.of(
            Arguments.of("123", 1, 2, 2),
            Arguments.of("abc123def", 3, 6, 123),
            Arguments.of("abc-123def", 3, 7, -123),
            Arguments.of("xx123.45yy", 2, 5, 123),
            Arguments.of("12.1x", 1, 4, new BigDecimal("2.1")),
            Arguments.of(
                "x1234567890123456789y",
                1,
                20,
                new BigInteger("1234567890123456789")
            ),
            Arguments.of("xxx123456789yyy", 3, 12, 123456789),
            Arguments.of("xxx1234567890yyy", 3, 13, 1234567890L),
            Arguments.of("xxx123456789012345678yyy", 3, 21, 123456789012345678L),
            Arguments.of(
                "xxx1234567890123456789yyy",
                3,
                22,
                new BigInteger("1234567890123456789")
            ),
            Arguments.of("xxx-123456789yyy", 3, 13, -123456789),
            Arguments.of("xxx-1234567890yyy", 3, 14, -1234567890L),
            Arguments.of("xxx1.5yyy", 3, 6, new BigDecimal("1.5"))
        );
    }

    @ParameterizedTest
    @MethodSource("kitParseNumberOuterSigns")
    public void testKitParseNumberRangeIgnoresOuterSign(
        CharSequence text, int start, int end, Number expected
    ) {
        Number actual = NumberKit.parseNumber(text, start, end);
        assertEquals(expected, actual);
        assertEquals(expected.getClass(), actual.getClass());
    }

    private static Stream<Arguments> kitParseNumberOuterSigns() {
        return Stream.of(
            Arguments.of("-123", 1, 4, 123),
            Arguments.of("+123", 1, 4, 123),
            Arguments.of("-xxx123456789yyy", 4, 13, 123456789),
            Arguments.of("+xxx1234567890yyy", 4, 14, 1234567890L)
        );
    }

    @ParameterizedTest
    @MethodSource("kitParseNumberLargeSurroundings")
    public void testKitParseNumberIgnoresLargeSurroundingText(
        CharSequence text, int start, int end, Number expected
    ) {
        Number actual = NumberKit.parseNumber(text, start, end);
        assertEquals(expected, actual);
        assertEquals(expected.getClass(), actual.getClass());
    }

    private static Stream<Arguments> kitParseNumberLargeSurroundings() {
        String prefix = repeat('x', 10000);
        String suffix = repeat('y', 10000);
        String positive = prefix + "123456789" + suffix;
        String negative = prefix + "-1234567890" + suffix;
        String decimal = prefix + "123.45" + suffix;
        int negativeStart = prefix.length() + 1;
        return Stream.of(
            Arguments.of(positive, prefix.length(), prefix.length() + 9, 123456789),
            Arguments.of(negative, negativeStart, negativeStart + 10, 1234567890L),
            Arguments.of(
                decimal,
                prefix.length(),
                prefix.length() + 6,
                new BigDecimal("123.45")
            )
        );
    }

    @ParameterizedTest
    @MethodSource("conversionSources")
    public void testConvertToPrimitiveTypes(Number number) {
        assertPrimitiveConversions(number);
    }

    @ParameterizedTest
    @MethodSource("conversionSources")
    public void testConvertToWrapperTypes(Number number) {
        assertWrapperConversions(number);
    }

    private static Stream<Number> conversionSources() {
        return Stream.<Number>of(
            (byte) 123,
            (short) 123,
            123,
            123L,
            123f,
            123d,
            new BigInteger("123"),
            new BigDecimal("123")
        );
    }

    @ParameterizedTest
    @MethodSource("bigIntegerConversions")
    public void testConvertToBigInteger(Number number, String expected) {
        assertBigIntegerConversion(number, expected);
    }

    private static Stream<Arguments> bigIntegerConversions() {
        return Stream.of(
            Arguments.of((byte) 123, "123"),
            Arguments.of((short) 123, "123"),
            Arguments.of(123, "123"),
            Arguments.of(123L, "123"),
            Arguments.of(123f, "123"),
            Arguments.of(123d, "123"),
            Arguments.of(new BigInteger("123"), "123"),
            Arguments.of(new BigDecimal("123.0"), "123")
        );
    }

    @ParameterizedTest
    @MethodSource("floatingPointToBigInteger")
    public void testConvertFloatingPointToBigInteger(Number number, BigInteger expected) {
        assertEquals(expected, NumberKit.toNumber(number, BigInteger.class));
    }

    private static Stream<Arguments> floatingPointToBigInteger() {
        return Stream.of(
            Arguments.of(123.9d, new BigInteger("123")),
            Arguments.of(-123.9d, new BigInteger("-123")),
            Arguments.of(0.9d, BigInteger.ZERO),
            Arguments.of(123.9f, new BigInteger("123")),
            Arguments.of(-123.9f, new BigInteger("-123")),
            Arguments.of(-0.9f, BigInteger.ZERO),
            Arguments.of(1.0E20d, new BigInteger("100000000000000000000")),
            Arguments.of(1.0E20f, new BigInteger("100000000000000000000")),
            Arguments.of(new BigDecimal("-123.9"), new BigInteger("-123"))
        );
    }

    @ParameterizedTest
    @MethodSource("toBigDecimalConversions")
    public void testConvertToBigDecimal(Number number, BigDecimal expected) {
        assertEquals(expected, NumberKit.toNumber(number, BigDecimal.class));
    }

    private static Stream<Arguments> toBigDecimalConversions() {
        return Stream.of(
            Arguments.of((byte) 123, new BigDecimal("123")),
            Arguments.of((short) 123, new BigDecimal("123")),
            Arguments.of(123, new BigDecimal("123")),
            Arguments.of(123L, new BigDecimal("123")),
            Arguments.of(123f, new BigDecimal("123.0")),
            Arguments.of(123d, new BigDecimal("123.0")),
            Arguments.of(new BigInteger("123"), new BigDecimal("123")),
            Arguments.of(new BigDecimal("123.45"), new BigDecimal("123.45"))
        );
    }

    @ParameterizedTest
    @MethodSource("assignableConversions")
    public void testConvertAssignableReturnsEqualValue(Number number, Class<?> targetType) {
        assertEquals(number, NumberKit.toNumber(number, targetType));
    }

    private static Stream<Arguments> assignableConversions() {
        Integer number = 123456;
        return Stream.of(
            Arguments.of(number, Integer.class),
            Arguments.of(number, Number.class)
        );
    }

    @ParameterizedTest
    @MethodSource("kitQuickConverters")
    public void testKitQuickConvert(Function<Number, Object> converter, Number number, Object expected) {
        assertEquals(expected, converter.apply(number));
    }

    private static Stream<Arguments> kitQuickConverters() {
        return Stream.of(
            Arguments.of((Function<Number, Object>) number -> NumberKit.toByte(number), 123, (byte) 123),
            Arguments.of((Function<Number, Object>) number -> NumberKit.toShort(number), 123, (short) 123),
            Arguments.of((Function<Number, Object>) number -> NumberKit.toChar(number), 123, (char) 123),
            Arguments.of((Function<Number, Object>) number -> NumberKit.toInt(number), 123, 123),
            Arguments.of((Function<Number, Object>) number -> NumberKit.toLong(number), 123, 123L),
            Arguments.of((Function<Number, Object>) number -> NumberKit.toFloat(number), 123, 123f),
            Arguments.of((Function<Number, Object>) number -> NumberKit.toDouble(number), 123, 123.0),
            Arguments.of(
                (Function<Number, Object>) number -> NumberKit.toBigInteger(number),
                123,
                new BigInteger("123")
            ),
            Arguments.of(
                (Function<Number, Object>) number -> NumberKit.toBigDecimal(number),
                123,
                new BigDecimal("123")
            )
        );
    }

    @Test
    public void testFormatRejectsThrowingNumber() {
        NumberFormatter formatter = NumberFormatter.newFormatter(DECIMAL_PATTERN, Locale.US);
        NumberException exception = assertThrows(
            NumberException.class, () -> formatter.format(new ThrowingNumber())
        );
        assertNotNull(exception.getCause());
    }

    @Test
    public void testParseRejectsInvalidText() {
        NumberFormatter formatter = NumberFormatter.ofPattern(DECIMAL_PATTERN, Locale.US);
        NumberException exception = assertThrows(
            NumberException.class, () -> formatter.parse("not a number", Double.class)
        );
        assertNotNull(exception.getCause());
    }

    @Test
    public void testParseRejectsUnsupportedTarget() {
        NumberFormatter formatter = NumberFormatter.ofPattern(DECIMAL_PATTERN, Locale.US);
        assertThrows(NumberException.class, () -> formatter.parse("123.12", String.class));
    }

    @ParameterizedTest
    @MethodSource("trailingCharacterParses")
    public void testParseRejectsTrailingCharacters(Executable parse) {
        assertThrows(NumberException.class, parse);
    }

    private static Stream<Executable> trailingCharacterParses() {
        NumberFormatter common = NumberFormatter.common();
        NumberFormatter patterned = NumberFormatter.ofPattern(DECIMAL_PATTERN, Locale.US);
        NumberFormatter created = NumberFormatter.newFormatter(DECIMAL_PATTERN, Locale.US);
        NumberFormatter supplied = NumberFormatter.newFormatter(
            () -> new DecimalFormat(DECIMAL_PATTERN, DecimalFormatSymbols.getInstance(Locale.US))
        );
        return Stream.of(
            () -> common.parse("123abc", Integer.class),
            () -> patterned.parse("123.12junk", Double.class),
            () -> created.parse("123.12 ", Double.class),
            () -> supplied.parse("123.12.34", Double.class)
        );
    }

    @ParameterizedTest
    @MethodSource("kitParseFailures")
    public void testKitParseRejectsInvalidInput(Executable parse) {
        assertThrows(NumberException.class, parse);
    }

    private static Stream<Executable> kitParseFailures() {
        return Stream.of(
            () -> NumberKit.parse("kkk", Integer.class),
            () -> NumberKit.parse("1.5", BigInteger.class),
            () -> NumberKit.parse("123", String.class)
        );
    }

    @ParameterizedTest
    @MethodSource("kitParseNumberFailures")
    public void testKitParseNumberRejectsInvalidInput(Executable parse) {
        assertThrows(NumberException.class, parse);
    }

    private static Stream<Executable> kitParseNumberFailures() {
        return Stream.of(
            () -> NumberKit.parseNumber("+"),
            () -> NumberKit.parseNumber("-"),
            () -> NumberKit.parseNumber(""),
            () -> NumberKit.parseNumber("0x123"),
            () -> NumberKit.parseNumber("0x123", 1, 2),
            () -> NumberKit.parseNumber("123", 1, 1)
        );
    }

    @ParameterizedTest
    @MethodSource("nonFiniteConversions")
    public void testConvertRejectsNonFiniteValue(Number number, Class<?> targetType) {
        assertThrows(NumberException.class, () -> NumberKit.toNumber(number, targetType));
    }

    private static Stream<Arguments> nonFiniteConversions() {
        return Stream.of(
            Arguments.of(Double.NaN, BigInteger.class),
            Arguments.of(Double.POSITIVE_INFINITY, BigInteger.class),
            Arguments.of(Double.NEGATIVE_INFINITY, BigInteger.class),
            Arguments.of(Float.NaN, BigInteger.class),
            Arguments.of(Float.POSITIVE_INFINITY, BigInteger.class),
            Arguments.of(Float.NEGATIVE_INFINITY, BigInteger.class),
            Arguments.of(Double.NaN, BigDecimal.class),
            Arguments.of(Float.POSITIVE_INFINITY, BigDecimal.class)
        );
    }

    @Test
    public void testConvertRejectsUnsupportedTarget() {
        assertThrows(NumberException.class, () -> NumberKit.toNumber(123, String.class));
    }

    @ParameterizedTest
    @MethodSource("customNumberConversions")
    public void testConvertRejectsCustomNumber(Number number, Class<?> targetType) {
        assertThrows(NumberException.class, () -> NumberKit.toNumber(number, targetType));
    }

    private static Stream<Arguments> customNumberConversions() {
        return Stream.of(
            Arguments.of(new ThrowingNumber(), BigInteger.class),
            Arguments.of(new ThrowingNumber(), int.class)
        );
    }

    @Test
    public void testDefaultConstructor() {
        NumberException exception = new NumberException();
        assertNull(exception.getMessage());
        assertNull(exception.getCause());
    }

    @Test
    public void testMessageConstructor() {
        NumberException exception = new NumberException("message");
        assertEquals("message", exception.getMessage());
        assertNull(exception.getCause());
    }

    @Test
    public void testMessageAndCauseConstructor() {
        NumberException exception = new NumberException("message", CAUSE);
        assertEquals("message", exception.getMessage());
        assertSame(CAUSE, exception.getCause());
    }

    @Test
    public void testCauseConstructor() {
        NumberException exception = new NumberException(CAUSE);
        assertNull(exception.getMessage());
        assertSame(CAUSE, exception.getCause());
    }

    private static void assertPrimitiveConversions(Number number) {
        assertEquals((byte) 123, NumberKit.toNumber(number, byte.class));
        assertEquals((short) 123, NumberKit.toNumber(number, short.class));
        assertEquals((char) 123, NumberKit.toNumber(number, char.class));
        assertEquals(123, NumberKit.toNumber(number, int.class));
        assertEquals(123L, NumberKit.toNumber(number, long.class));
        assertEquals(123f, NumberKit.toNumber(number, float.class));
        assertEquals(123.0, NumberKit.toNumber(number, double.class));
    }

    private static void assertWrapperConversions(Number number) {
        assertEquals((byte) 123, NumberKit.toNumber(number, Byte.class));
        assertEquals((short) 123, NumberKit.toNumber(number, Short.class));
        assertEquals((char) 123, NumberKit.toNumber(number, Character.class));
        assertEquals(123, NumberKit.toNumber(number, Integer.class));
        assertEquals(123L, NumberKit.toNumber(number, Long.class));
        assertEquals(123f, NumberKit.toNumber(number, Float.class));
        assertEquals(123.0, NumberKit.toNumber(number, Double.class));
    }

    private static void assertBigIntegerConversion(Number number, String expected) {
        assertEquals(new BigInteger(expected), NumberKit.toNumber(number, BigInteger.class));
    }

    private static String repeat(char ch, int count) {
        StringBuilder builder = new StringBuilder(count);
        for (int i = 0; i < count; i++) {
            builder.append(ch);
        }
        return builder.toString();
    }
}
