package tests.core.base.string;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import space.sunqian.fj.base.chars.CharsKit;
import space.sunqian.fj.base.string.StringKit;
import space.sunqian.fj.base.string.StringView;

import java.nio.CharBuffer;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Objects;
import java.util.stream.Stream;

import static internal.test.FjTester.randomChars;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class StringTest {

    private static final String TEXT = "123";
    private static final String LONGER_TEXT = "1234";
    private static final StringView VIEW = StringView.of(TEXT);
    private static final char[] RANDOM_CHARS = randomChars(20, 'a', 'z');
    private static final String CHARSET_TEXT = "abc中";
    private static final Charset CHARSET = StandardCharsets.UTF_16BE;

    @ParameterizedTest
    @MethodSource("searchSources")
    public void testIndexOfSubstring(CharSequence chars, CharSequence subChars) {
        assertIndexOfSubstring(chars, subChars);
    }

    private static Stream<Arguments> searchSources() {
        return Stream.of(
            Arguments.of(TEXT, TEXT),
            Arguments.of(TEXT, LONGER_TEXT),
            Arguments.of(VIEW, TEXT),
            Arguments.of(VIEW, LONGER_TEXT),
            Arguments.of(TEXT, StringView.of("2")),
            Arguments.of(TEXT, StringView.of("12", "3"))
        );
    }

    private static void assertIndexOfSubstring(CharSequence chars, CharSequence subChars) {
        String expected = chars.toString();
        assertEquals(expected.indexOf(subChars.toString()), StringKit.indexOf(chars, subChars),
            "chars=" + chars + ", sub=" + subChars);
        for (int i = 0; i < subChars.length(); i++) {
            for (int j = i; j < subChars.length() + 1; j++) {
                CharSequence sub = subChars.subSequence(i, j);
                assertEquals(expected.indexOf(sub.toString()), StringKit.indexOf(chars, sub),
                    "chars=" + chars + ", sub=" + sub);
            }
        }
    }

    @ParameterizedTest
    @MethodSource("searchSources")
    public void testIndexOfSubstringFromIndex(CharSequence chars, CharSequence subChars) {
        assertIndexOfSubstringFromIndex(chars, subChars);
    }

    private static void assertIndexOfSubstringFromIndex(CharSequence chars, CharSequence subChars) {
        String expected = chars.toString();
        for (int k = -1; k <= chars.length() + 1; k++) {
            assertEquals(expected.indexOf(subChars.toString(), k),
                StringKit.indexOf(chars, subChars, k),
                "chars=" + chars + ", sub=" + subChars + ", k=" + k);
            for (int i = 0; i < subChars.length(); i++) {
                for (int j = i; j < subChars.length() + 1; j++) {
                    CharSequence sub = subChars.subSequence(i, j);
                    assertEquals(expected.indexOf(sub.toString(), k), StringKit.indexOf(chars, sub, k),
                        "chars=" + chars + ", sub=" + sub + ", k=" + k);
                }
            }
        }
    }

    @ParameterizedTest
    @MethodSource("searchSources")
    public void testIndexOfChar(CharSequence chars, CharSequence subChars) {
        String expected = chars.toString();
        for (int i = 0; i < subChars.length(); i++) {
            char c = subChars.charAt(i);
            assertEquals(expected.indexOf(c), StringKit.indexOf(chars, c),
                "chars=" + chars + ", c=" + c);
        }
    }

    @ParameterizedTest
    @MethodSource("searchSources")
    public void testIndexOfCharFromIndex(CharSequence chars, CharSequence subChars) {
        String expected = chars.toString();
        for (int k = -1; k <= chars.length() + 1; k++) {
            for (int i = 0; i < subChars.length(); i++) {
                char c = subChars.charAt(i);
                assertEquals(expected.indexOf(c, k), StringKit.indexOf(chars, c, k),
                    "chars=" + chars + ", c=" + c + ", k=" + k);
            }
        }
    }

    @ParameterizedTest
    @MethodSource("searchSources")
    public void testLastIndexOfSubstring(CharSequence chars, CharSequence subChars) {
        assertLastIndexOfSubstring(chars, subChars);
    }

    private static void assertLastIndexOfSubstring(CharSequence chars, CharSequence subChars) {
        String expected = chars.toString();
        assertEquals(expected.lastIndexOf(subChars.toString()), StringKit.lastIndexOf(chars, subChars),
            "chars=" + chars + ", sub=" + subChars);
        for (int i = 0; i < subChars.length(); i++) {
            for (int j = i; j < subChars.length() + 1; j++) {
                CharSequence sub = subChars.subSequence(i, j);
                assertEquals(expected.lastIndexOf(sub.toString()), StringKit.lastIndexOf(chars, sub),
                    "chars=" + chars + ", sub=" + sub);
            }
        }
    }

    @ParameterizedTest
    @MethodSource("searchSources")
    public void testLastIndexOfSubstringFromIndex(CharSequence chars, CharSequence subChars) {
        assertLastIndexOfSubstringFromIndex(chars, subChars);
    }

    private static void assertLastIndexOfSubstringFromIndex(CharSequence chars, CharSequence subChars) {
        String expected = chars.toString();
        for (int k = -1; k <= chars.length() + 1; k++) {
            assertEquals(expected.lastIndexOf(subChars.toString(), k),
                StringKit.lastIndexOf(chars, subChars, k),
                "chars=" + chars + ", sub=" + subChars + ", k=" + k);
            for (int i = 0; i < subChars.length(); i++) {
                for (int j = i; j < subChars.length() + 1; j++) {
                    CharSequence sub = subChars.subSequence(i, j);
                    assertEquals(expected.lastIndexOf(sub.toString(), k),
                        StringKit.lastIndexOf(chars, sub, k),
                        "chars=" + chars + ", sub=" + sub + ", k=" + k);
                }
            }
        }
    }

    @ParameterizedTest
    @MethodSource("searchSources")
    public void testLastIndexOfChar(CharSequence chars, CharSequence subChars) {
        String expected = chars.toString();
        for (int i = 0; i < subChars.length(); i++) {
            char c = subChars.charAt(i);
            assertEquals(expected.lastIndexOf(c), StringKit.lastIndexOf(chars, c),
                "chars=" + chars + ", c=" + c);
        }
    }

    @ParameterizedTest
    @MethodSource("searchSources")
    public void testLastIndexOfCharFromIndex(CharSequence chars, CharSequence subChars) {
        String expected = chars.toString();
        for (int k = -1; k <= chars.length() + 1; k++) {
            for (int i = 0; i < subChars.length(); i++) {
                char c = subChars.charAt(i);
                assertEquals(expected.lastIndexOf(c, k), StringKit.lastIndexOf(chars, c, k),
                    "chars=" + chars + ", c=" + c + ", k=" + k);
            }
        }
    }

    @ParameterizedTest
    @MethodSource("searchSources")
    public void testStartsWith(CharSequence chars, CharSequence subChars) {
        assertStartsWith(chars, subChars);
    }

    private static void assertStartsWith(CharSequence chars, CharSequence subChars) {
        String expected = chars.toString();
        assertEquals(expected.startsWith(subChars.toString()), StringKit.startsWith(chars, subChars),
            "chars=" + chars + ", sub=" + subChars);
        for (int i = 0; i < subChars.length(); i++) {
            for (int j = i; j < subChars.length() + 1; j++) {
                CharSequence sub = subChars.subSequence(i, j);
                assertEquals(expected.startsWith(sub.toString()), StringKit.startsWith(chars, sub),
                    "chars=" + chars + ", sub=" + sub);
            }
        }
    }

    @ParameterizedTest
    @MethodSource("searchSources")
    public void testStartsWithFromIndex(CharSequence chars, CharSequence subChars) {
        assertStartsWithFromIndex(chars, subChars);
    }

    private static void assertStartsWithFromIndex(CharSequence chars, CharSequence subChars) {
        String expected = chars.toString();
        for (int k = -1; k <= chars.length() + 1; k++) {
            assertEquals(expected.startsWith(subChars.toString(), k),
                StringKit.startsWith(chars, subChars, k),
                "chars=" + chars + ", sub=" + subChars + ", k=" + k);
            for (int i = 0; i < subChars.length(); i++) {
                for (int j = i; j < subChars.length() + 1; j++) {
                    CharSequence sub = subChars.subSequence(i, j);
                    assertEquals(expected.startsWith(sub.toString(), k),
                        StringKit.startsWith(chars, sub, k),
                        "chars=" + chars + ", sub=" + sub + ", k=" + k);
                }
            }
        }
    }

    @ParameterizedTest
    @MethodSource("searchSources")
    public void testEndsWith(CharSequence chars, CharSequence subChars) {
        String expected = chars.toString();
        assertEquals(expected.endsWith(subChars.toString()), StringKit.endsWith(chars, subChars),
            "chars=" + chars + ", sub=" + subChars);
        for (int i = 0; i < subChars.length(); i++) {
            for (int j = i; j < subChars.length() + 1; j++) {
                CharSequence sub = subChars.subSequence(i, j);
                assertEquals(expected.endsWith(sub.toString()), StringKit.endsWith(chars, sub),
                    "chars=" + chars + ", sub=" + sub);
            }
        }
    }

    @ParameterizedTest
    @MethodSource("indexOfEmptySubstringCases")
    public void testIndexOfEmptySubstring(CharSequence chars, int expected) {
        assertEquals(expected, StringKit.indexOf(chars, ""));
    }

    private static Stream<Arguments> indexOfEmptySubstringCases() {
        return Stream.of(
            Arguments.of(TEXT, 0),
            Arguments.of(VIEW, 0)
        );
    }

    @ParameterizedTest
    @MethodSource("indexOfEmptySubstringFromIndexCases")
    public void testIndexOfEmptySubstringFromIndex(CharSequence chars, int index, int expected) {
        assertEquals(expected, StringKit.indexOf(chars, "", index));
    }

    private static Stream<Arguments> indexOfEmptySubstringFromIndexCases() {
        return Stream.of(
            Arguments.of(TEXT, 3, 3),
            Arguments.of(TEXT, -1, 0),
            Arguments.of(TEXT, 100, 3),
            Arguments.of(VIEW, 100, 3)
        );
    }

    @ParameterizedTest
    @MethodSource("lastIndexOfEmptySubstringCases")
    public void testLastIndexOfEmptySubstring(CharSequence chars, int expected) {
        assertEquals(expected, StringKit.lastIndexOf(chars, ""));
    }

    private static Stream<Arguments> lastIndexOfEmptySubstringCases() {
        return Stream.of(
            Arguments.of(TEXT, 3),
            Arguments.of(VIEW, 3)
        );
    }

    @ParameterizedTest
    @MethodSource("lastIndexOfEmptySubstringFromIndexCases")
    public void testLastIndexOfEmptySubstringFromIndex(CharSequence chars, int index, int expected) {
        assertEquals(expected, StringKit.lastIndexOf(chars, "", index));
    }

    private static Stream<Arguments> lastIndexOfEmptySubstringFromIndexCases() {
        return Stream.of(
            Arguments.of(TEXT, 100, 3),
            Arguments.of(TEXT, 2, 2),
            Arguments.of(TEXT, -1, -1),
            Arguments.of(VIEW, 100, 3),
            Arguments.of(VIEW, 2, 2),
            Arguments.of(VIEW, -1, -1)
        );
    }

    @ParameterizedTest
    @MethodSource("indexOfCharOutOfRangeIndexCases")
    public void testIndexOfCharOutOfRangeIndex(CharSequence chars, char c, int index, int expected) {
        assertEquals(expected, StringKit.indexOf(chars, c, index));
    }

    private static Stream<Arguments> indexOfCharOutOfRangeIndexCases() {
        return Stream.of(
            Arguments.of(TEXT, '1', 100, -1),
            Arguments.of(TEXT, '1', -5, 0),
            Arguments.of(VIEW, '1', -5, 0)
        );
    }

    @ParameterizedTest
    @MethodSource("lastIndexOfCharOutOfRangeIndexCases")
    public void testLastIndexOfCharOutOfRangeIndex(
        CharSequence chars, char c, int index, int expected
    ) {
        assertEquals(expected, StringKit.lastIndexOf(chars, c, index));
    }

    private static Stream<Arguments> lastIndexOfCharOutOfRangeIndexCases() {
        return Stream.of(
            Arguments.of(TEXT, '3', 100, 2),
            Arguments.of(TEXT, '3', -5, -1),
            Arguments.of(VIEW, '3', 100, 2),
            Arguments.of(VIEW, '3', -5, -1)
        );
    }

    @ParameterizedTest
    @MethodSource("indexOfSubstringOutOfRangeIndexCases")
    public void testIndexOfSubstringOutOfRangeIndex(
        CharSequence chars, CharSequence sub, int index, int expected
    ) {
        assertEquals(expected, StringKit.indexOf(chars, sub, index));
    }

    private static Stream<Arguments> indexOfSubstringOutOfRangeIndexCases() {
        return Stream.of(
            Arguments.of(TEXT, "1", 100, -1),
            Arguments.of(TEXT, "1", -5, 0),
            Arguments.of(VIEW, "1", 100, -1),
            Arguments.of(VIEW, "1", -5, 0)
        );
    }

    @ParameterizedTest
    @MethodSource("lastIndexOfSubstringOutOfRangeIndexCases")
    public void testLastIndexOfSubstringOutOfRangeIndex(
        CharSequence chars, CharSequence sub, int index, int expected
    ) {
        assertEquals(expected, StringKit.lastIndexOf(chars, sub, index));
    }

    private static Stream<Arguments> lastIndexOfSubstringOutOfRangeIndexCases() {
        return Stream.of(
            Arguments.of(TEXT, "2", 100, 1),
            Arguments.of(VIEW, "2", 100, 1)
        );
    }

    @ParameterizedTest
    @MethodSource("toStringCases")
    public void testToString(Object obj, String expected) {
        assertEquals(expected, StringKit.toString(obj));
    }

    private static Stream<Arguments> toStringCases() {
        Object[] strs = {"str1", "str2"};
        Object[][] strss = {{"str1", "str2"}, {"str3", "str4"}};
        return Stream.of(
            Arguments.of("str", Objects.toString("str")),
            Arguments.of((Object) null, "null"),
            Arguments.of(strs, Arrays.toString(strs)),
            Arguments.of(strss, Arrays.deepToString(strss)),
            Arguments.of(new boolean[]{true, false}, Arrays.toString(new boolean[]{true, false})),
            Arguments.of(new byte[]{6, 66}, Arrays.toString(new byte[]{6, 66})),
            Arguments.of(new short[]{6, 66}, Arrays.toString(new short[]{6, 66})),
            Arguments.of(new char[]{6, 66}, Arrays.toString(new char[]{6, 66})),
            Arguments.of(new int[]{6, 66}, Arrays.toString(new int[]{6, 66})),
            Arguments.of(new long[]{6, 66}, Arrays.toString(new long[]{6, 66})),
            Arguments.of(new float[]{6, 66}, Arrays.toString(new float[]{6, 66})),
            Arguments.of(new double[]{6, 66}, Arrays.toString(new double[]{6, 66}))
        );
    }

    @Test
    public void testToStringAll() {
        assertEquals(
            Arrays.deepToString(new Object[]{null, "str"}),
            StringKit.toStringAll(new Object[]{null, "str"})
        );
    }

    @ParameterizedTest
    @MethodSource("toStringWithCases")
    public void testToStringWith(Object obj, boolean arrayToString, boolean deep, String expected) {
        assertEquals(expected, StringKit.toStringWith(obj, arrayToString, deep));
    }

    private static Stream<Arguments> toStringWithCases() {
        Object[][] nested = {{"str1", "str2"}, {"str3", "str4"}};
        return Stream.of(
            Arguments.of(nested, true, false, Arrays.toString(nested)),
            Arguments.of(nested, false, false, Objects.toString(nested)),
            Arguments.of(nested, false, true, Objects.toString(nested)),
            Arguments.of("str", true, true, "str"),
            Arguments.of((Object) null, true, true, "null"),
            Arguments.of((Object) null, false, false, "null"),
            Arguments.of(
                new Object[]{nested},
                true,
                true,
                Arrays.deepToString(new Object[]{nested})
            ),
            Arguments.of(new int[]{1, 2}, true, false, Arrays.toString(new int[]{1, 2})),
            Arguments.of(new int[]{1, 2}, true, true, Arrays.toString(new int[]{1, 2}))
        );
    }

    @ParameterizedTest
    @MethodSource("charEqualsCases")
    public void testCharEquals(CharSequence cs1, CharSequence cs2, boolean expected) {
        assertEquals(expected, StringKit.charEquals(cs1, cs2));
    }

    private static Stream<Arguments> charEqualsCases() {
        return Stream.of(
            Arguments.of("", "", true),
            Arguments.of("123", "123", true),
            Arguments.of("123", StringView.of("123"), true),
            Arguments.of("123", "124", false),
            Arguments.of("123", StringView.of("124"), false),
            Arguments.of("123", "12", false),
            Arguments.of("1", "", false),
            Arguments.of("", "1", false)
        );
    }

    @ParameterizedTest
    @MethodSource("copySources")
    public void testCharsCopyRange(CharSequence chars) {
        assertCharsCopyRange(chars);
    }

    @ParameterizedTest
    @MethodSource("copySources")
    public void testCharsCopyLength(CharSequence chars) {
        assertCharsCopyLength(chars);
    }

    private static Stream<CharSequence> copySources() {
        return Stream.<CharSequence>of("12345", StringView.of("12345"));
    }

    private static void assertCharsCopyRange(CharSequence chars) {
        String str = chars.toString();
        for (int i = 0; i <= chars.length(); i++) {
            for (int j = i; j <= chars.length(); j++) {
                for (int k = 0; k < 3; k++) {
                    char[] expected = new char[j - i + k];
                    str.getChars(i, j, expected, k);
                    char[] dst = new char[j - i + k];
                    StringKit.charsCopy(chars, i, j, dst, k);
                    assertArrayEquals(expected, dst);
                }
            }
        }
    }

    private static void assertCharsCopyLength(CharSequence chars) {
        String str = chars.toString();
        for (int i = 0; i <= chars.length(); i++) {
            for (int j = i; j <= chars.length(); j++) {
                for (int k = 0; k < 3; k++) {
                    char[] expected = new char[j - i + k];
                    str.getChars(i, j, expected, k);
                    char[] dst = new char[j - i + k];
                    StringKit.charsCopy(chars, i, dst, k, j - i);
                    assertArrayEquals(expected, dst);
                }
            }
        }
    }

    @ParameterizedTest
    @MethodSource("charsCopyErrorCases")
    public void testCharsCopyRejectsInvalidBounds(Executable copy) {
        assertThrows(IndexOutOfBoundsException.class, copy);
    }

    private static Stream<Executable> charsCopyErrorCases() {
        return Stream.<CharSequence>of("12345", StringView.of("12345"))
            .flatMap(chars -> Stream.<Executable>of(
                () -> StringKit.charsCopy(chars, 0, 6, new char[5], 0),
                () -> StringKit.charsCopy(chars, 0, 5, new char[5], 1),
                () -> StringKit.charsCopy(chars, 5, 0, new char[5], 0),
                () -> StringKit.charsCopy(chars, -1, 1, new char[5], 0),
                () -> StringKit.charsCopy(chars, 0, 2, new char[5], -1),
                () -> StringKit.charsCopy(chars, 0, new char[1], 0, 5),
                () -> StringKit.charsCopy(chars, 8, new char[5], 0, 5),
                () -> StringKit.charsCopy(chars, 0, new char[5], 0, 6),
                () -> StringKit.charsCopy(chars, 0, new char[5], 6, 0),
                () -> StringKit.charsCopy(chars, 6, new char[5], 0, 0),
                () -> StringKit.charsCopy(chars, -1, new char[5], 0, 1),
                () -> StringKit.charsCopy(chars, 0, new char[5], -1, 1),
                () -> StringKit.charsCopy(chars, 0, new char[5], 0, -1)
            ));
    }

    @ParameterizedTest
    @MethodSource("isEmptyCases")
    public void testIsEmpty(CharSequence str, boolean expected) {
        assertEquals(expected, StringKit.isEmpty(str));
    }

    private static Stream<Arguments> isEmptyCases() {
        return Stream.of(
            Arguments.of("", true),
            Arguments.of((CharSequence) null, true),
            Arguments.of(" ", false)
        );
    }

    @ParameterizedTest
    @MethodSource("isNonEmptyCases")
    public void testIsNonEmpty(CharSequence str, boolean expected) {
        assertEquals(expected, StringKit.isNonEmpty(str));
    }

    private static Stream<Arguments> isNonEmptyCases() {
        return Stream.of(
            Arguments.of("", false),
            Arguments.of((CharSequence) null, false),
            Arguments.of(" a ", true)
        );
    }

    @ParameterizedTest
    @MethodSource("isBlankCases")
    public void testIsBlank(CharSequence str, boolean expected) {
        assertEquals(expected, StringKit.isBlank(str));
    }

    private static Stream<Arguments> isBlankCases() {
        return Stream.of(
            Arguments.of("", true),
            Arguments.of(" ", true),
            Arguments.of(" \t\n", true),
            Arguments.of((CharSequence) null, true),
            Arguments.of(" a ", false)
        );
    }

    @ParameterizedTest
    @MethodSource("isNonBlankCases")
    public void testIsNonBlank(CharSequence str, boolean expected) {
        assertEquals(expected, StringKit.isNonBlank(str));
    }

    private static Stream<Arguments> isNonBlankCases() {
        return Stream.of(
            Arguments.of("", false),
            Arguments.of(" ", false),
            Arguments.of((CharSequence) null, false),
            Arguments.of(" a ", true)
        );
    }

    @ParameterizedTest
    @MethodSource("anyEmptyCases")
    public void testAnyEmpty(CharSequence[] strings, boolean expected) {
        assertEquals(expected, StringKit.anyEmpty(strings));
    }

    private static Stream<Arguments> anyEmptyCases() {
        return Stream.of(
            Arguments.of(new CharSequence[]{" ", ""}, true),
            Arguments.of(new CharSequence[]{null, "x"}, true),
            Arguments.of(new CharSequence[]{" ", " "}, false),
            Arguments.of(new CharSequence[0], false)
        );
    }

    @ParameterizedTest
    @MethodSource("allEmptyCases")
    public void testAllEmpty(CharSequence[] strings, boolean expected) {
        assertEquals(expected, StringKit.allEmpty(strings));
    }

    private static Stream<Arguments> allEmptyCases() {
        return Stream.of(
            Arguments.of(new CharSequence[]{"", ""}, true),
            Arguments.of(new CharSequence[]{null, ""}, true),
            Arguments.of(new CharSequence[]{"", " "}, false),
            Arguments.of(new CharSequence[0], true)
        );
    }

    @ParameterizedTest
    @MethodSource("anyBlankCases")
    public void testAnyBlank(CharSequence[] strings, boolean expected) {
        assertEquals(expected, StringKit.anyBlank(strings));
    }

    private static Stream<Arguments> anyBlankCases() {
        return Stream.of(
            Arguments.of(new CharSequence[]{"a", ""}, true),
            Arguments.of(new CharSequence[]{null, "x"}, true),
            Arguments.of(new CharSequence[]{"a", "a"}, false),
            Arguments.of(new CharSequence[0], false)
        );
    }

    @ParameterizedTest
    @MethodSource("allBlankCases")
    public void testAllBlank(CharSequence[] strings, boolean expected) {
        assertEquals(expected, StringKit.allBlank(strings));
    }

    private static Stream<Arguments> allBlankCases() {
        return Stream.of(
            Arguments.of(new CharSequence[]{" ", ""}, true),
            Arguments.of(new CharSequence[]{null, " "}, true),
            Arguments.of(new CharSequence[]{"", "a"}, false),
            Arguments.of(new CharSequence[0], true)
        );
    }

    @Test
    public void testToBytesFromChars() {
        byte[] expected = new String(RANDOM_CHARS).getBytes(CharsKit.defaultCharset());
        assertArrayEquals(expected, StringKit.toBytes(RANDOM_CHARS));
    }

    @Test
    public void testToBytesFromCharSequence() {
        byte[] expected = new String(RANDOM_CHARS).getBytes(CharsKit.defaultCharset());
        assertArrayEquals(expected, StringKit.toBytes(CharBuffer.wrap(RANDOM_CHARS)));
    }

    @Test
    public void testToBytesFromCharsWithCharset() {
        byte[] expected = CHARSET_TEXT.getBytes(CHARSET);
        assertArrayEquals(expected, StringKit.toBytes(CHARSET_TEXT.toCharArray(), CHARSET));
    }

    @Test
    public void testToBytesFromCharSequenceWithCharset() {
        byte[] expected = CHARSET_TEXT.getBytes(CHARSET);
        assertArrayEquals(expected, StringKit.toBytes(CHARSET_TEXT, CHARSET));
    }

    @ParameterizedTest
    @MethodSource("allUpperCaseCases")
    public void testAllUpperCase(CharSequence str, boolean expected) {
        assertEquals(expected, StringKit.allUpperCase(str));
    }

    private static Stream<Arguments> allUpperCaseCases() {
        return Stream.of(
            Arguments.of("ABC", true),
            Arguments.of("ABc", false),
            Arguments.of("AB中", false),
            Arguments.of("A1", false),
            Arguments.of("", true)
        );
    }

    @ParameterizedTest
    @MethodSource("allLowerCaseCases")
    public void testAllLowerCase(CharSequence str, boolean expected) {
        assertEquals(expected, StringKit.allLowerCase(str));
    }

    private static Stream<Arguments> allLowerCaseCases() {
        return Stream.of(
            Arguments.of("abc", true),
            Arguments.of("ABc", false),
            Arguments.of("ab中", false),
            Arguments.of("a1", false),
            Arguments.of("", true)
        );
    }

    @ParameterizedTest
    @MethodSource("upperCaseCases")
    public void testUpperCase(CharSequence str, String expected) {
        assertEquals(expected, StringKit.upperCase(str));
    }

    private static Stream<Arguments> upperCaseCases() {
        return Stream.of(
            Arguments.of("abc", "ABC"),
            Arguments.of("aBc", "ABC"),
            Arguments.of("abc中", "ABC中"),
            Arguments.of("éclair", "ÉCLAIR"),
            Arguments.of("", "")
        );
    }

    @ParameterizedTest
    @MethodSource("lowerCaseCases")
    public void testLowerCase(CharSequence str, String expected) {
        assertEquals(expected, StringKit.lowerCase(str));
    }

    private static Stream<Arguments> lowerCaseCases() {
        return Stream.of(
            Arguments.of("ABC", "abc"),
            Arguments.of("aBc", "abc"),
            Arguments.of("aBc中", "abc中"),
            Arguments.of("ÉCLAIR", "éclair"),
            Arguments.of("", "")
        );
    }

    @ParameterizedTest
    @MethodSource("capitalizeCases")
    public void testCapitalize(CharSequence str, String expected) {
        assertEquals(expected, StringKit.capitalize(str));
    }

    private static Stream<Arguments> capitalizeCases() {
        return Stream.of(
            Arguments.of("abc", "Abc"),
            Arguments.of("a", "A"),
            Arguments.of("A", "A"),
            Arguments.of("", ""),
            Arguments.of("ABc", "ABc"),
            Arguments.of("1abc", "1abc"),
            Arguments.of("中abc", "中abc"),
            Arguments.of("éclair", "Éclair")
        );
    }

    @ParameterizedTest
    @MethodSource("uncapitalizeCases")
    public void testUncapitalize(CharSequence str, String expected) {
        assertEquals(expected, StringKit.uncapitalize(str));
    }

    private static Stream<Arguments> uncapitalizeCases() {
        return Stream.of(
            Arguments.of("Abc", "abc"),
            Arguments.of("A", "a"),
            Arguments.of("a", "a"),
            Arguments.of("", ""),
            Arguments.of("ABc", "aBc"),
            Arguments.of("ABC", "ABC"),
            Arguments.of("A1", "a1"),
            Arguments.of("AB1", "aB1"),
            Arguments.of("Éclair", "éclair"),
            Arguments.of("1ABC", "1ABC")
        );
    }

    @ParameterizedTest
    @MethodSource("enabledCases")
    public void testEnabled(String str, boolean expected) {
        assertEquals(expected, StringKit.isEnabled(str));
    }

    private static Stream<Arguments> enabledCases() {
        return Stream.of(
            Arguments.of("true", true),
            Arguments.of("True", true),
            Arguments.of("on", true),
            Arguments.of("On", true),
            Arguments.of("enabled", true),
            Arguments.of("Enabled", true),
            Arguments.of("yes", true),
            Arguments.of("Yes", true),
            Arguments.of("y", true),
            Arguments.of("Y", true),
            Arguments.of("1", true),
            Arguments.of("false", false),
            Arguments.of("off", false),
            Arguments.of("disabled", false),
            Arguments.of("no", false),
            Arguments.of("0", false),
            Arguments.of("", false)
        );
    }
}
