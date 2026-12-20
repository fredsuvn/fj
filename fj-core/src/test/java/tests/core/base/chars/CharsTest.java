package tests.core.base.chars;

import internal.test.throwing.ThrowingAppender;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.opentest4j.AssertionFailedError;
import space.sunqian.annotation.Nonnull;
import space.sunqian.fj.base.chars.CharsKit;
import space.sunqian.fj.base.system.SystemKeys;
import space.sunqian.fj.io.IORuntimeException;

import java.lang.reflect.Method;
import java.nio.CharBuffer;
import java.nio.InvalidMarkException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.stream.Stream;

import static internal.test.FjTester.invokeEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class CharsTest {

    private static final @Nonnull Method NATIVE_CHARSET_SEARCH;

    static {
        try {
            Class<?> nativesClass = Class.forName(CharsKit.class.getName() + "$Natives");
            NATIVE_CHARSET_SEARCH = nativesClass.getDeclaredMethod("search", String[].class);
        } catch (ClassNotFoundException | NoSuchMethodException e) {
            throw new AssertionFailedError(e.getMessage(), e);
        }
    }

    @ParameterizedTest
    @MethodSource("emptyBuffers")
    public void testIsEmpty(CharBuffer buffer, boolean expected) {
        assertEquals(expected, CharsKit.isEmpty(buffer));
    }

    private static Stream<Arguments> emptyBuffers() {
        return Stream.of(
            Arguments.of((CharBuffer) null, true),
            Arguments.of(CharBuffer.allocate(0), true),
            Arguments.of(CharBuffer.wrap(new char[10], 5, 0), true),
            Arguments.of(CharsKit.emptyBuffer(), true),
            Arguments.of(CharBuffer.wrap(CharsKit.empty()), true),
            Arguments.of(CharBuffer.allocate(1), false)
        );
    }

    @Test
    public void testEmptyBufferIndependence() {
        CharBuffer first = CharsKit.emptyBuffer();
        first.mark();
        CharBuffer second = CharsKit.emptyBuffer();
        assertNotSame(first, second);
        assertThrows(InvalidMarkException.class, () -> second.reset());
    }

    @Test
    public void testDefaultCharset() {
        assertEquals(StandardCharsets.UTF_8, CharsKit.defaultCharset());
    }

    @Test
    public void testLatin1Charset() {
        assertEquals(StandardCharsets.ISO_8859_1, CharsKit.latin1Charset());
    }

    @ParameterizedTest
    @MethodSource("charsetNames")
    public void testToCharset(String name, Charset expected) {
        assertEquals(expected, CharsKit.toCharset(name));
    }

    private static Stream<Arguments> charsetNames() {
        return Stream.of(
            Arguments.of(StandardCharsets.UTF_8.name(), StandardCharsets.UTF_8),
            Arguments.of("unknown-charset", (Charset) null)
        );
    }

    @Test
    public void testJvmCharset() {
        assertEquals(Charset.defaultCharset(), CharsKit.jvmCharset());
    }

    @Test
    public void testLocalCharset() {
        Charset expectedNative = expectedNativeCharset();
        assertEquals(
            expectedNative == null ? Charset.defaultCharset() : expectedNative,
            CharsKit.localCharset()
        );
        assertNotNull(CharsKit.localCharset());
    }

    @Test
    public void testNativeCharset() {
        assertEquals(expectedNativeCharset(), CharsKit.nativeCharset());
    }

    @ParameterizedTest
    @MethodSource("nativeCharsetSearches")
    public void testNativeCharsetSearch(String[] propertyNames, Charset expected) throws Exception {
        invokeEquals(expected, NATIVE_CHARSET_SEARCH, null, (Object) propertyNames);
    }

    private static Stream<Arguments> nativeCharsetSearches() {
        return Stream.of(
            Arguments.of(
                new String[]{"UTF888", SystemKeys.FILE_ENCODING},
                CharsKit.toCharset(System.getProperty(SystemKeys.FILE_ENCODING))
            ),
            Arguments.of(new String[]{"UTF888"}, (Charset) null)
        );
    }

    @ParameterizedTest
    @MethodSource("invalidPropertySearches")
    public void testNativeCharsetSearchSkipsInvalidProperty(
        boolean hasValidProperty, Charset expected
    ) throws Exception {
        String invalid = "fj.test.invalidCharset";
        String valid = "fj.test.validCharset";
        String previousInvalid = System.getProperty(invalid);
        String previousValid = System.getProperty(valid);
        try {
            System.setProperty(invalid, "invalid-charset");
            System.setProperty(valid, StandardCharsets.UTF_8.name());
            String[] propertyNames = hasValidProperty
                ? new String[]{invalid, valid}
                : new String[]{invalid};
            invokeEquals(expected, NATIVE_CHARSET_SEARCH, null, (Object) propertyNames);
        } finally {
            restoreProperty(invalid, previousInvalid);
            restoreProperty(valid, previousValid);
        }
    }

    private static Stream<Arguments> invalidPropertySearches() {
        return Stream.of(
            Arguments.of(true, StandardCharsets.UTF_8),
            Arguments.of(false, (Charset) null)
        );
    }

    private static void restoreProperty(String name, String previous) {
        if (previous == null) {
            System.clearProperty(name);
        } else {
            System.setProperty(name, previous);
        }
    }

    private static Charset expectedNativeCharset() {
        String[] propertyNames = {SystemKeys.NATIVE_ENCODING, "sun.jnu.encoding", SystemKeys.FILE_ENCODING};
        for (String propertyName : propertyNames) {
            String property = System.getProperty(propertyName);
            if (property == null) {
                continue;
            }
            try {
                return Charset.forName(property);
            } catch (RuntimeException ignored) {
                // an invalid property value falls through to the next key
            }
        }
        return null;
    }

    @ParameterizedTest
    @MethodSource("unicodeDefaults")
    public void testToUnicodeDefaultUppercase(char c, String expected) {
        assertEquals(expected, CharsKit.toUnicode(c));
    }

    private static Stream<Arguments> unicodeDefaults() {
        Stream.Builder<Arguments> builder = Stream.<Arguments>builder();
        for (int i = 0; i < 256; i++) {
            builder.add(Arguments.of((char) i, String.format("\\u%04X", i)));
        }
        builder.add(Arguments.of('中', "\\u4E2D"));
        return builder.build();
    }

    @ParameterizedTest
    @MethodSource("unicodeCases")
    public void testToUnicode(char c, boolean uppercase, String expected) {
        assertEquals(expected, CharsKit.toUnicode(c, uppercase));
    }

    @ParameterizedTest
    @MethodSource("unicodeCases")
    public void testToUnicodeToAppender(char c, boolean uppercase, String expected) {
        StringBuilder appender = new StringBuilder("prefix");
        CharsKit.toUnicode(c, uppercase, appender);
        assertEquals("prefix" + expected, appender.toString());
    }

    private static Stream<Arguments> unicodeCases() {
        Stream.Builder<Arguments> builder = Stream.<Arguments>builder();
        for (int i = 0; i < 256; i++) {
            builder.add(Arguments.of((char) i, false, String.format("\\u%04x", i)));
            builder.add(Arguments.of((char) i, true, String.format("\\u%04X", i)));
        }
        builder.add(Arguments.of('中', true, "\\u4E2D"));
        builder.add(Arguments.of('中', false, "\\u4e2d"));
        String emoji = "\uD83D\uDE00";
        builder.add(Arguments.of(emoji.charAt(0), true, "\\uD83D"));
        builder.add(Arguments.of(emoji.charAt(1), true, "\\uDE00"));
        return builder.build();
    }

    @Test
    public void testToUnicodeToAppenderReportsFailure() {
        assertThrows(
            IORuntimeException.class,
            () -> CharsKit.toUnicode('0', true, new ThrowingAppender())
        );
    }

    @ParameterizedTest
    @MethodSource("unicodeToCharCases")
    public void testUnicodeToChar(char c1, char c2, char c3, char c4, char expected) {
        assertEquals(expected, CharsKit.unicodeToChar(c1, c2, c3, c4));
    }

    private static Stream<Arguments> unicodeToCharCases() {
        Stream.Builder<Arguments> builder = Stream.<Arguments>builder();
        builder.add(Arguments.of('0', '0', '6', '1', 'a'));
        builder.add(Arguments.of('0', '0', '6', '8', 'h'));
        builder.add(Arguments.of('4', 'e', '2', 'd', '中'));
        builder.add(Arguments.of('4', 'E', '2', 'D', '中'));
        for (int i = 0; i < 256; i++) {
            String lower = String.format("\\u%04x", i);
            String higher = String.format("\\u%04X", i);
            builder.add(Arguments.of(
                lower.charAt(2), lower.charAt(3), lower.charAt(4), lower.charAt(5), (char) i
            ));
            builder.add(Arguments.of(
                higher.charAt(2), higher.charAt(3), higher.charAt(4), higher.charAt(5), (char) i
            ));
        }
        String emoji = "\uD83D\uDE00";
        builder.add(Arguments.of('D', '8', '3', 'D', emoji.charAt(0)));
        builder.add(Arguments.of('D', 'E', '0', '0', emoji.charAt(1)));
        return builder.build();
    }

    @ParameterizedTest
    @MethodSource("invalidUnicodeDigits")
    public void testUnicodeToCharRejectsInvalidDigits(char c1, char c2, char c3, char c4) {
        assertThrows(IllegalArgumentException.class, () -> CharsKit.unicodeToChar(c1, c2, c3, c4));
    }

    private static Stream<Arguments> invalidUnicodeDigits() {
        return Stream.of(
            Arguments.of('0', '0', '6', 'g'),
            Arguments.of((char) ('0' - 1), '0', '6', '1'),
            Arguments.of((char) ('a' - 1), '0', '6', '1'),
            Arguments.of((char) ('A' - 1), '0', '6', '1')
        );
    }
}
