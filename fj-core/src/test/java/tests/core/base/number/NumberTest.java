package tests.core.base.number;

import internal.test.throwing.ThrowingNumber;
import org.junit.jupiter.api.Test;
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
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class NumberTest {

    @Test
    public void testCommon() {
        NumberFormatter formatter = NumberFormatter.common();
        {
            // The common formatter is a singleton
            assertSame(formatter, NumberFormatter.common());
        }
        {
            // Formatting keeps the text representation
            assertEquals("123", formatter.format(123));
            BigDecimal number = new BigDecimal("123.123456123456123456123456123456123456123456123456");
            assertEquals(
                "123.123456123456123456123456123456123456123456123456",
                formatter.format(number)
            );
        }
        {
            // Parsing converts the number to the requested type
            assertEquals(123, formatter.parse("123", Integer.class));
            BigDecimal number = formatter.parse(
                "123.123456123456123456123456123456123456123456123456", BigDecimal.class
            );
            assertEquals(
                new BigDecimal("123.123456123456123456123456123456123456123456123456"),
                number
            );
        }
    }

    @Test
    public void testOfPattern() {
        {
            // Pattern formatting and parsing use the configured pattern
            NumberFormatter formatter = NumberFormatter.ofPattern("#.00", Locale.US);
            assertEquals("123.12", formatter.format(123.123456));
            Double number = formatter.parse("123.123456", Double.class);
            assertEquals(123.123456, number);
            BigDecimal decimal = formatter.parse("123.123456", BigDecimal.class);
            assertEquals(new BigDecimal("123.123456"), decimal);
        }
        {
            // The same pattern is cached
            assertSame(
                NumberFormatter.ofPattern(NumberPattern.DEFAULT_PATTERN),
                NumberFormatter.ofPattern(NumberPattern.DEFAULT_PATTERN)
            );
        }
        {
            // Invalid patterns are rejected
            assertThrows(IllegalArgumentException.class, () -> NumberFormatter.ofPattern("0.0.0"));
        }
    }

    @Test
    public void testNewFormatter() {
        {
            // A new formatter is created for each call with a pattern
            assertNotSame(
                NumberFormatter.newFormatter(NumberPattern.DEFAULT_PATTERN),
                NumberFormatter.newFormatter(NumberPattern.DEFAULT_PATTERN)
            );
        }
        {
            // A new formatter formats and parses with its pattern
            NumberFormatter formatter = NumberFormatter.newFormatter("#.00", Locale.US);
            assertEquals("123.12", formatter.format(123.123456));
            Double number = formatter.parse("123.123456", Double.class);
            assertEquals(123.123456, number);
        }
        {
            // Invalid patterns are rejected
            assertThrows(IllegalArgumentException.class, () -> NumberFormatter.newFormatter("0.0.0"));
        }
        {
            // A supplier creates a fresh format for each formatting or parsing call
            AtomicInteger calls = new AtomicInteger();
            Supplier<DecimalFormat> supplier = () -> {
                calls.incrementAndGet();
                return new DecimalFormat("#.00", DecimalFormatSymbols.getInstance(Locale.US));
            };
            NumberFormatter formatter = NumberFormatter.newFormatter(supplier);
            assertEquals("123.12", formatter.format(123.123456));
            assertEquals(1, calls.get());
            Double number = formatter.parse("123.123456", Double.class);
            assertEquals(123.123456, number);
            assertEquals(2, calls.get());
        }
    }

    @Test
    public void testLocale() {
        NumberFormatter german = NumberFormatter.ofPattern("#.00", Locale.GERMANY);
        assertEquals("123,46", german.format(123.456));
        assertEquals(new BigDecimal("123.45"), german.parse("123,45", BigDecimal.class));
        assertNotSame(
            NumberFormatter.ofPattern("#.00", Locale.GERMANY),
            NumberFormatter.ofPattern("#.00", Locale.US)
        );

        NumberFormatter newGerman = NumberFormatter.newFormatter("#.00", Locale.GERMANY);
        assertEquals("123,46", newGerman.format(123.456));
    }

    @Test
    public void testParseNumber() {
        NumberFormatter common = NumberFormatter.common();
        Number natural = common.parseNumber("123");
        assertInstanceOf(Integer.class, natural);
        assertEquals(123, natural.intValue());
        assertEquals(new BigDecimal("123.45"), common.parseNumber("123.45"));
        assertEquals(new BigDecimal("123.45"), common.parseNumber("xx123.45yy", 2, 8));

        NumberFormatter patterned = NumberFormatter.ofPattern("#.00", Locale.US);
        assertEquals(123.45, patterned.parseNumber("123.45").doubleValue(), 0.00001);
        assertEquals(123.45, patterned.parseNumber("xx123.45yy", 2, 8).doubleValue(), 0.00001);
        assertThrows(NumberException.class, () -> common.parseNumber("123", 2, 1));
        assertThrows(NumberException.class, () -> patterned.parseNumber("123.45junk"));
    }

    @Test
    public void testQuickMethods() {
        {
            // Quick parsing methods use the common formatter
            NumberFormatter formatter = NumberFormatter.common();
            assertEquals((byte) 123, formatter.parseByte("123"));
            assertEquals((short) 123, formatter.parseShort("123"));
            assertEquals((char) 65, formatter.parseChar("65"));
            assertEquals(123, formatter.parseInt("123"));
            assertEquals(123L, formatter.parseLong("123"));
            assertEquals(123f, formatter.parseFloat("123"));
            assertEquals(123.0, formatter.parseDouble("123"));
            assertEquals(
                new BigInteger("12345678901234567890"),
                formatter.parseBigInteger("12345678901234567890")
            );
            assertEquals(new BigDecimal("123.45"), formatter.parseBigDecimal("123.45"));
        }
        {
            // Quick conversion methods convert the number to fixed target types
            NumberFormatter formatter = NumberFormatter.ofPattern("#.00", Locale.US);
            assertEquals(123, formatter.toNumber(123, Integer.class));
            assertEquals((byte) 123, formatter.toByte(123));
            assertEquals((short) 123, formatter.toShort(123));
            assertEquals((char) 123, formatter.toChar(123));
            assertEquals(123, formatter.toInt(123));
            assertEquals(123L, formatter.toLong(123));
            assertEquals(123f, formatter.toFloat(123));
            assertEquals(123.0, formatter.toDouble(123));
            assertEquals(new BigInteger("123"), formatter.toBigInteger(123));
            assertEquals(new BigDecimal("123"), formatter.toBigDecimal(123));
        }
    }

    @Test
    public void testFailures() {
        {
            // Formatting failures throw NumberException
            NumberFormatter formatter = NumberFormatter.newFormatter("#.00", Locale.US);
            NumberException exception = assertThrows(
                NumberException.class, () -> formatter.format(new ThrowingNumber())
            );
            assertNotNull(exception.getCause());
        }
        {
            // Invalid text fails with NumberException
            NumberFormatter formatter = NumberFormatter.ofPattern("#.00", Locale.US);
            NumberException exception = assertThrows(
                NumberException.class, () -> formatter.parse("not a number", Double.class)
            );
            assertNotNull(exception.getCause());
        }
        {
            // Unsupported target types fail with NumberException
            NumberFormatter formatter = NumberFormatter.ofPattern("#.00", Locale.US);
            assertThrows(NumberException.class, () -> formatter.parse("123.12", String.class));
        }
        {
            // Trailing characters are rejected by every formatter kind
            {
                // common formatter
                NumberFormatter formatter = NumberFormatter.common();
                assertThrows(NumberException.class, () -> formatter.parse("123abc", Integer.class));
            }
            {
                // pattern formatter
                NumberFormatter formatter = NumberFormatter.ofPattern("#.00", Locale.US);
                assertThrows(NumberException.class, () -> formatter.parse("123.12junk", Double.class));
            }
            {
                // formatter created from a pattern
                NumberFormatter formatter = NumberFormatter.newFormatter("#.00", Locale.US);
                assertThrows(NumberException.class, () -> formatter.parse("123.12 ", Double.class));
            }
            {
                // formatter created from a DecimalFormat supplier
                NumberFormatter formatter = NumberFormatter.newFormatter(
                    () -> new DecimalFormat("#.00", DecimalFormatSymbols.getInstance(Locale.US))
                );
                assertThrows(NumberException.class, () -> formatter.parse("123.12.34", Double.class));
            }
        }
    }

    @Test
    public void testSafeMethods() {
        {
            // Formatting returns null for null input or failure
            NumberFormatter formatter = NumberFormatter.ofPattern("#.00", Locale.US);
            assertEquals("123.12", formatter.formatSafe(123.123456));
            assertNull(formatter.formatSafe(null));
            assertNull(formatter.formatSafe(new ThrowingNumber()));
        }
        {
            // Parsing returns the value for valid input and null for failures
            NumberFormatter formatter = NumberFormatter.ofPattern("#.00", Locale.US);
            Double number = formatter.parseSafe("123.123456", Double.class);
            assertEquals(123.123456, number);
            assertNull(formatter.parseSafe(null, Double.class));
            assertNull(formatter.parseSafe("not a number", Double.class));
            assertNull(formatter.parseSafe("123.12", String.class));
        }
    }

    @Test
    public void testFormattersWithThreadConfinedFormatsAreSafeForConcurrentUse() throws Exception {
        assertSafeForConcurrentUse(NumberFormatter.ofPattern(NumberPattern.DEFAULT_PATTERN, Locale.US));
        assertSafeForConcurrentUse(NumberFormatter.newFormatter(NumberPattern.DEFAULT_PATTERN, Locale.US));
        assertSafeForConcurrentUse(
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
    public void testFormat() {
        assertEquals("123", NumberKit.format(123));
        assertEquals("123", NumberKit.formatSafe(123));
        assertNull(NumberKit.formatSafe(null));
    }

    @Test
    public void testParse() {
        {
            // Primitive target types
            assertEquals((byte) -123, NumberKit.parse("-123", byte.class));
            assertEquals((short) -123, NumberKit.parse("-123", short.class));
            assertEquals((char) 65, NumberKit.parse("65", char.class));
            assertEquals(123, NumberKit.parse("123", int.class));
            assertEquals(123L, NumberKit.parse("123", long.class));
            assertEquals(123f, NumberKit.parse("123", float.class));
            assertEquals(123.0, NumberKit.parse("123", double.class));
        }
        {
            // Wrapper target types
            assertEquals((byte) -123, NumberKit.parse("-123", Byte.class));
            assertEquals((short) -123, NumberKit.parse("-123", Short.class));
            assertEquals((char) 65, NumberKit.parse("65", Character.class));
            assertEquals(123, NumberKit.parse("123", Integer.class));
            assertEquals(123L, NumberKit.parse("123", Long.class));
            assertEquals(123f, NumberKit.parse("123", Float.class));
            assertEquals(123.0, NumberKit.parse("123", Double.class));
        }
        {
            // Big number target types
            assertEquals(
                new BigInteger("1234567890123456789"),
                NumberKit.parse("1234567890123456789", BigInteger.class)
            );
            assertEquals(new BigDecimal("123.45"), NumberKit.parse("123.45", BigDecimal.class));
        }
        {
            // Quick parse methods use fixed target types
            assertEquals((byte) 123, NumberKit.parseByte("123"));
            assertEquals((short) 123, NumberKit.parseShort("123"));
            assertEquals((char) 65, NumberKit.parseChar("65"));
            assertEquals(123, NumberKit.parseInt("123"));
            assertEquals(123L, NumberKit.parseLong("123"));
            assertEquals(123f, NumberKit.parseFloat("123"));
            assertEquals(123.0, NumberKit.parseDouble("123"));
            assertEquals(new BigInteger("12345678901234567890"), NumberKit.parseBigInteger("12345678901234567890"));
            assertEquals(new BigDecimal("123.45"), NumberKit.parseBigDecimal("123.45"));
        }
        {
            // Safe parsing returns the same result as parsing
            assertEquals(123, NumberKit.parseSafe("123", Integer.class));
        }
    }

    @Test
    public void testKitParseNumber() {
        {
            // Whole character sequences keep their sign and natural type
            assertEquals(123, NumberKit.parseNumber("123"));
            assertEquals(123, NumberKit.parseNumber("+123"));
            assertEquals(-123, NumberKit.parseNumber("-123"));
            assertEquals(123456789, NumberKit.parseNumber("123456789"));
            assertEquals(1234567890L, NumberKit.parseNumber("1234567890"));
            assertEquals(1234567890L, NumberKit.parseNumber("+1234567890"));
            assertEquals(-1234567890L, NumberKit.parseNumber("-1234567890"));
            assertEquals(123456789012345678L, NumberKit.parseNumber("123456789012345678"));
            assertEquals(new BigInteger("1234567890123456789"), NumberKit.parseNumber("1234567890123456789"));
            assertEquals(new BigDecimal("1.1"), NumberKit.parseNumber("1.1"));
            assertEquals(new BigDecimal("-1.1e12"), NumberKit.parseNumber("-1.1e12"));
            assertEquals(new BigDecimal("2E12"), NumberKit.parseNumber("2E12"));
        }
        {
            // The runtime type depends on the magnitude and the presence of a fraction or exponent
            assertEquals(Integer.class, NumberKit.parseNumber("123456789").getClass());
            assertEquals(Long.class, NumberKit.parseNumber("1234567890").getClass());
            assertEquals(Long.class, NumberKit.parseNumber("123456789012345678").getClass());
            assertEquals(BigInteger.class, NumberKit.parseNumber("1234567890123456789").getClass());
            assertEquals(Integer.class, NumberKit.parseNumber("-123456789").getClass());
            assertEquals(Long.class, NumberKit.parseNumber("-1234567890").getClass());
            assertEquals(BigDecimal.class, NumberKit.parseNumber("1.1").getClass());
            assertEquals(BigDecimal.class, NumberKit.parseNumber("1e1").getClass());
        }
        {
            // Slices parse only the given range
            assertEquals(2, NumberKit.parseNumber("123", 1, 2));
            assertEquals(123, NumberKit.parseNumber("abc123def", 3, 6));
            assertEquals(-123, NumberKit.parseNumber("abc-123def", 3, 7));
            assertEquals(123, NumberKit.parseNumber("xx123.45yy", 2, 5));
            assertEquals(new BigDecimal("2.1"), NumberKit.parseNumber("12.1x", 1, 4));
            assertEquals(
                new BigInteger("1234567890123456789"),
                NumberKit.parseNumber("x1234567890123456789y", 1, 20)
            );
        }
        {
            // The slice length selects the runtime type
            assertEquals(Integer.class, NumberKit.parseNumber("xxx123456789yyy", 3, 12).getClass());
            assertEquals(Long.class, NumberKit.parseNumber("xxx1234567890yyy", 3, 13).getClass());
            assertEquals(Long.class, NumberKit.parseNumber("xxx123456789012345678yyy", 3, 21).getClass());
            assertEquals(BigInteger.class, NumberKit.parseNumber("xxx1234567890123456789yyy", 3, 22).getClass());
            assertEquals(Integer.class, NumberKit.parseNumber("xxx-123456789yyy", 3, 13).getClass());
            assertEquals(Long.class, NumberKit.parseNumber("xxx-1234567890yyy", 3, 14).getClass());
            assertEquals(BigDecimal.class, NumberKit.parseNumber("xxx1.5yyy", 3, 6).getClass());
        }
        {
            // Signs outside the slice are ignored
            assertEquals(123, NumberKit.parseNumber("-123", 1, 4));
            assertEquals(123, NumberKit.parseNumber("+123", 1, 4));
            assertEquals(123456789, NumberKit.parseNumber("-xxx123456789yyy", 4, 13));
            assertEquals(Integer.class, NumberKit.parseNumber("-xxx123456789yyy", 4, 13).getClass());
            assertEquals(1234567890L, NumberKit.parseNumber("+xxx1234567890yyy", 4, 14));
            assertEquals(Long.class, NumberKit.parseNumber("+xxx1234567890yyy", 4, 14).getClass());
        }
        {
            // Slices ignore surrounding text larger than the parsed range
            String prefix = repeat('x', 10000);
            String suffix = repeat('y', 10000);
            String text = prefix + "123456789" + suffix;
            assertEquals(123456789, NumberKit.parseNumber(text, prefix.length(), prefix.length() + 9));
            assertEquals(
                Integer.class,
                NumberKit.parseNumber(text, prefix.length(), prefix.length() + 9).getClass()
            );

            String negative = prefix + "-1234567890" + suffix;
            int start = prefix.length() + 1;
            int end = start + 10;
            assertEquals(1234567890L, NumberKit.parseNumber(negative, start, end));
            assertEquals(Long.class, NumberKit.parseNumber(negative, start, end).getClass());

            String decimal = prefix + "123.45" + suffix;
            int decimalStart = prefix.length();
            int decimalEnd = decimalStart + 6;
            assertEquals(new BigDecimal("123.45"), NumberKit.parseNumber(decimal, decimalStart, decimalEnd));
            assertEquals(BigDecimal.class, NumberKit.parseNumber(decimal, decimalStart, decimalEnd).getClass());
        }
    }

    @Test
    public void testConvertNumber() {
        {
            // Primitive target types
            assertPrimitiveConversions((byte) 123);
            assertPrimitiveConversions((short) 123);
            assertPrimitiveConversions(123);
            assertPrimitiveConversions(123L);
            assertPrimitiveConversions(123f);
            assertPrimitiveConversions(123d);
            assertPrimitiveConversions(new BigInteger("123"));
            assertPrimitiveConversions(new BigDecimal("123"));
        }
        {
            // Wrapper target types
            assertWrapperConversions((byte) 123);
            assertWrapperConversions((short) 123);
            assertWrapperConversions(123);
            assertWrapperConversions(123L);
            assertWrapperConversions(123f);
            assertWrapperConversions(123d);
            assertWrapperConversions(new BigInteger("123"));
            assertWrapperConversions(new BigDecimal("123"));
        }
        {
            // BigInteger conversions use integer conversion rules
            assertBigIntegerConversion((byte) 123, "123");
            assertBigIntegerConversion((short) 123, "123");
            assertBigIntegerConversion(123, "123");
            assertBigIntegerConversion(123L, "123");
            assertBigIntegerConversion(123f, "123");
            assertBigIntegerConversion(123d, "123");
            assertBigIntegerConversion(new BigInteger("123"), "123");
            assertBigIntegerConversion(new BigDecimal("123.0"), "123");
        }
        {
            // Floating-point values are truncated toward zero when converted to BigInteger
            assertEquals(new BigInteger("123"), NumberKit.toNumber(123.9d, BigInteger.class));
            assertEquals(new BigInteger("-123"), NumberKit.toNumber(-123.9d, BigInteger.class));
            assertEquals(BigInteger.ZERO, NumberKit.toNumber(0.9d, BigInteger.class));
            assertEquals(new BigInteger("123"), NumberKit.toNumber(123.9f, BigInteger.class));
            assertEquals(new BigInteger("-123"), NumberKit.toNumber(-123.9f, BigInteger.class));
            assertEquals(BigInteger.ZERO, NumberKit.toNumber(-0.9f, BigInteger.class));
            assertEquals(
                new BigInteger("100000000000000000000"),
                NumberKit.toNumber(1.0E20d, BigInteger.class)
            );
            assertEquals(
                new BigInteger("100000000000000000000"),
                NumberKit.toNumber(1.0E20f, BigInteger.class)
            );
            assertEquals(new BigInteger("-123"), NumberKit.toNumber(new BigDecimal("-123.9"), BigInteger.class));
        }
        {
            // BigDecimal conversions preserve the value within each source type
            assertEquals(new BigDecimal("123"), NumberKit.toNumber((byte) 123, BigDecimal.class));
            assertEquals(new BigDecimal("123"), NumberKit.toNumber((short) 123, BigDecimal.class));
            assertEquals(new BigDecimal("123"), NumberKit.toNumber(123, BigDecimal.class));
            assertEquals(new BigDecimal("123"), NumberKit.toNumber(123L, BigDecimal.class));
            assertEquals(new BigDecimal("123.0"), NumberKit.toNumber(123f, BigDecimal.class));
            assertEquals(new BigDecimal("123.0"), NumberKit.toNumber(123d, BigDecimal.class));
            assertEquals(new BigDecimal("123"), NumberKit.toNumber(new BigInteger("123"), BigDecimal.class));
            assertEquals(new BigDecimal("123.45"), NumberKit.toNumber(new BigDecimal("123.45"), BigDecimal.class));
        }
        {
            // An instance assignable to the target type is returned as is
            Integer number = 123456;
            assertSame(number, NumberKit.toNumber(number, Integer.class));
            assertSame(number, NumberKit.toNumber(number, Number.class));
        }
        {
            // Quick conversion methods use fixed target types
            assertEquals((byte) 123, NumberKit.toByte(123));
            assertEquals((short) 123, NumberKit.toShort(123));
            assertEquals((char) 123, NumberKit.toChar(123));
            assertEquals(123, NumberKit.toInt(123));
            assertEquals(123L, NumberKit.toLong(123));
            assertEquals(123f, NumberKit.toFloat(123));
            assertEquals(123.0, NumberKit.toDouble(123));
            assertEquals(new BigInteger("123"), NumberKit.toBigInteger(123));
            assertEquals(new BigDecimal("123"), NumberKit.toBigDecimal(123));
        }
    }

    @Test
    public void testParseFailures() {
        {
            // Invalid strings and unsupported target types fail parsing
            assertThrows(NumberException.class, () -> NumberKit.parse("kkk", Integer.class));
            assertThrows(NumberException.class, () -> NumberKit.parse("1.5", BigInteger.class));
            assertThrows(NumberException.class, () -> NumberKit.parse("123", String.class));
        }
        {
            // Safe parsing returns null for null input or failures
            assertNull(NumberKit.parseSafe(null, Integer.class));
            assertNull(NumberKit.parseSafe("123", String.class));
        }
        {
            // Invalid text and ranges fail parseNumber
            assertThrows(NumberException.class, () -> NumberKit.parseNumber("+"));
            assertThrows(NumberException.class, () -> NumberKit.parseNumber("-"));
            assertThrows(NumberException.class, () -> NumberKit.parseNumber(""));
            assertThrows(NumberException.class, () -> NumberKit.parseNumber("0x123"));
            assertThrows(NumberException.class, () -> NumberKit.parseNumber("0x123", 1, 2));
            assertThrows(NumberException.class, () -> NumberKit.parseNumber("123", 1, 1));
        }
    }

    @Test
    public void testConvertFailures() {
        {
            // Non-finite floating-point values cannot be converted to big number types
            assertThrows(NumberException.class, () -> NumberKit.toNumber(Double.NaN, BigInteger.class));
            assertThrows(NumberException.class, () -> NumberKit.toNumber(Double.POSITIVE_INFINITY, BigInteger.class));
            assertThrows(NumberException.class, () -> NumberKit.toNumber(Double.NEGATIVE_INFINITY, BigInteger.class));
            assertThrows(NumberException.class, () -> NumberKit.toNumber(Float.NaN, BigInteger.class));
            assertThrows(NumberException.class, () -> NumberKit.toNumber(Float.POSITIVE_INFINITY, BigInteger.class));
            assertThrows(NumberException.class, () -> NumberKit.toNumber(Float.NEGATIVE_INFINITY, BigInteger.class));
            assertThrows(NumberException.class, () -> NumberKit.toNumber(Double.NaN, BigDecimal.class));
            assertThrows(NumberException.class, () -> NumberKit.toNumber(Float.POSITIVE_INFINITY, BigDecimal.class));
        }
        {
            // Unsupported target types fail conversion
            assertThrows(NumberException.class, () -> NumberKit.toNumber(123, String.class));
        }
        {
            // Custom Number implementations cannot be converted
            assertThrows(NumberException.class, () -> NumberKit.toNumber(new ThrowingNumber(), BigInteger.class));
            assertThrows(NumberException.class, () -> NumberKit.toNumber(new ThrowingNumber(), int.class));
        }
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

    @Test
    public void testConstructors() {
        {
            // No-argument constructor
            NumberException exception = new NumberException();
            assertNull(exception.getMessage());
            assertNull(exception.getCause());
        }
        {
            // Message constructor
            NumberException exception = new NumberException("message");
            assertEquals("message", exception.getMessage());
            assertNull(exception.getCause());
        }
        {
            // Message and cause constructor
            RuntimeException cause = new RuntimeException("cause");
            NumberException exception = new NumberException("message", cause);
            assertEquals("message", exception.getMessage());
            assertSame(cause, exception.getCause());
        }
        {
            // Cause constructor
            RuntimeException cause = new RuntimeException("cause");
            NumberException exception = new NumberException(cause);
            assertNull(exception.getMessage());
            assertSame(cause, exception.getCause());
        }
    }
}
