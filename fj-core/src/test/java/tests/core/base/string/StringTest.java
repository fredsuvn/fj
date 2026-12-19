package tests.core.base.string;

import org.junit.jupiter.api.Test;
import space.sunqian.fj.base.chars.CharsKit;
import space.sunqian.fj.base.string.StringKit;
import space.sunqian.fj.base.string.StringView;

import java.nio.CharBuffer;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Objects;

import static internal.test.FjTester.randomChars;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class StringTest {

    @Test
    public void testSearch() {
        {
            // indexOf and lastIndexOf across substrings and characters
            assertIndexOf("123", "123");
            assertIndexOf(StringView.of("123"), "123");
            assertIndexOf(StringView.of("123"), "1234");
            assertEquals(3, StringKit.indexOf(StringView.of("123"), "", 100));
            assertEquals("123".indexOf("2"), StringKit.indexOf("123", StringView.of("2")));
            assertEquals("123".lastIndexOf("2"), StringKit.lastIndexOf("123", StringView.of("2")));
        }
        {
            // empty substring lookup
            assertEquals(0, StringKit.indexOf("123", ""));
            assertEquals(3, StringKit.indexOf("123", "", 3));
            assertEquals(0, StringKit.indexOf("123", "", -1));
            assertEquals(3, StringKit.indexOf("123", "", 100));
            assertEquals(0, StringKit.indexOf(StringView.of("123"), ""));
            assertEquals(3, StringKit.indexOf(StringView.of("123"), "", 100));
            assertEquals(3, StringKit.lastIndexOf("123", ""));
            assertEquals(3, StringKit.lastIndexOf("123", "", 100));
            assertEquals(2, StringKit.lastIndexOf("123", "", 2));
            assertEquals(-1, StringKit.lastIndexOf("123", "", -1));
            assertEquals(3, StringKit.lastIndexOf(StringView.of("123"), ""));
            assertEquals(3, StringKit.lastIndexOf(StringView.of("123"), "", 100));
            assertEquals(2, StringKit.lastIndexOf(StringView.of("123"), "", 2));
            assertEquals(-1, StringKit.lastIndexOf(StringView.of("123"), "", -1));
        }
        {
            // indexes beyond the string length
            assertEquals(-1, StringKit.indexOf("123", '1', 100));
            assertEquals(0, StringKit.indexOf("123", '1', -5));
            assertEquals(2, StringKit.lastIndexOf("123", '3', 100));
            assertEquals(-1, StringKit.lastIndexOf("123", '3', -5));
            assertEquals(-1, StringKit.indexOf("123", "1", 100));
            assertEquals(1, StringKit.lastIndexOf("123", "2", 100));
            assertEquals(0, StringKit.indexOf("123", "1", -5));
            assertEquals(0, StringKit.indexOf(StringView.of("123"), '1', -5));
            assertEquals(2, StringKit.lastIndexOf(StringView.of("123"), '3', 100));
            assertEquals(-1, StringKit.lastIndexOf(StringView.of("123"), '3', -5));
            assertEquals(-1, StringKit.indexOf(StringView.of("123"), "1", 100));
            assertEquals(1, StringKit.lastIndexOf(StringView.of("123"), "2", 100));
            assertEquals(0, StringKit.indexOf(StringView.of("123"), "1", -5));
        }
        {
            // startsWith and endsWith
            assertStartsEndsWith("123", "123");
            assertStartsEndsWith("123", "1234");
            assertStartsEndsWith(StringView.of("123"), "123");
            assertStartsEndsWith(StringView.of("123"), "1234");
        }
    }

    @Test
    public void testToString() {
        {
            // default formatting of nulls, arrays and simple values
            String str = "str";
            assertEquals(Objects.toString(str), StringKit.toString(str));
            assertEquals("null", StringKit.toString(null));
            Object[] strs = {"str1", "str2"};
            assertEquals(Arrays.toString(strs), StringKit.toString(strs));
            assertEquals(Arrays.deepToString(new Object[]{null, "str"}),
                StringKit.toStringAll(new Object[]{null, "str"}));
            Object[][] strss = {{"str1", "str2"}, {"str3", "str4"}};
            assertEquals(Arrays.deepToString(strss), StringKit.toString(strss));
            assertEquals(Arrays.toString(new boolean[]{true, false}), StringKit.toString(new boolean[]{true, false}));
            assertEquals(Arrays.toString(new byte[]{6, 66}), StringKit.toString(new byte[]{6, 66}));
            assertEquals(Arrays.toString(new short[]{6, 66}), StringKit.toString(new short[]{6, 66}));
            assertEquals(Arrays.toString(new char[]{6, 66}), StringKit.toString(new char[]{6, 66}));
            assertEquals(Arrays.toString(new int[]{6, 66}), StringKit.toString(new int[]{6, 66}));
            assertEquals(Arrays.toString(new long[]{6, 66}), StringKit.toString(new long[]{6, 66}));
            assertEquals(Arrays.toString(new float[]{6, 66}), StringKit.toString(new float[]{6, 66}));
            assertEquals(Arrays.toString(new double[]{6, 66}), StringKit.toString(new double[]{6, 66}));
        }
        {
            // arrayToString and deep options
            Object[][] nested = {{"str1", "str2"}, {"str3", "str4"}};
            assertEquals(Arrays.toString(nested), StringKit.toStringWith(nested, true, false));
            assertEquals(Objects.toString(nested), StringKit.toStringWith(nested, false, false));
            assertEquals(Objects.toString(nested), StringKit.toStringWith(nested, false, true));
            assertEquals("str", StringKit.toStringWith("str", true, true));
            assertEquals("null", StringKit.toStringWith(null, true, true));
            assertEquals("null", StringKit.toStringWith(null, false, false));
            assertEquals(Arrays.deepToString(new Object[]{nested}),
                StringKit.toStringWith(new Object[]{nested}, true, true));
            assertEquals(Arrays.toString(new int[]{1, 2}), StringKit.toStringWith(new int[]{1, 2}, true, false));
            assertEquals(Arrays.toString(new int[]{1, 2}), StringKit.toStringWith(new int[]{1, 2}, true, true));
        }
    }

    @Test
    public void testCharEquals() {
        assertTrue(StringKit.charEquals("", ""));
        assertTrue(StringKit.charEquals("123", "123"));
        assertTrue(StringKit.charEquals("123", StringView.of("123")));
        assertFalse(StringKit.charEquals("123", "124"));
        assertFalse(StringKit.charEquals("123", StringView.of("124")));
        assertFalse(StringKit.charEquals("123", "12"));
        assertFalse(StringKit.charEquals("1", ""));
        assertFalse(StringKit.charEquals("", "1"));
    }

    @Test
    public void testCharsCopy() {
        assertCharsCopy("12345");
        assertCharsCopy(StringView.of("12345"));
        assertCharsCopyErrorCases("12345");
        assertCharsCopyErrorCases(StringView.of("12345"));
    }

    @Test
    public void testEmptiness() {
        {
            // isEmpty and isNonEmpty
            assertTrue(StringKit.isEmpty(""));
            assertTrue(StringKit.isEmpty(null));
            assertFalse(StringKit.isEmpty(" "));
            assertFalse(StringKit.isNonEmpty(""));
            assertFalse(StringKit.isNonEmpty(null));
            assertTrue(StringKit.isNonEmpty(" a "));
        }
        {
            // isBlank and isNonBlank
            assertTrue(StringKit.isBlank(""));
            assertTrue(StringKit.isBlank(" "));
            assertTrue(StringKit.isBlank(" \t\n"));
            assertTrue(StringKit.isBlank(null));
            assertFalse(StringKit.isBlank(" a "));
            assertFalse(StringKit.isNonBlank(""));
            assertFalse(StringKit.isNonBlank(" "));
            assertFalse(StringKit.isNonBlank(null));
            assertTrue(StringKit.isNonBlank(" a "));
        }
    }

    @Test
    public void testAnyAll() {
        {
            // anyEmpty and allEmpty
            assertTrue(StringKit.anyEmpty(" ", ""));
            assertTrue(StringKit.anyEmpty((CharSequence) null, "x"));
            assertFalse(StringKit.anyEmpty(" ", " "));
            assertFalse(StringKit.anyEmpty());
            assertTrue(StringKit.allEmpty("", ""));
            assertTrue(StringKit.allEmpty(null, ""));
            assertFalse(StringKit.allEmpty("", " "));
            assertTrue(StringKit.allEmpty());
        }
        {
            // anyBlank and allBlank
            assertTrue(StringKit.anyBlank("a", ""));
            assertTrue(StringKit.anyBlank((CharSequence) null, "x"));
            assertFalse(StringKit.anyBlank("a", "a"));
            assertFalse(StringKit.anyBlank());
            assertTrue(StringKit.allBlank(" ", ""));
            assertTrue(StringKit.allBlank(null, " "));
            assertFalse(StringKit.allBlank("", "a"));
            assertTrue(StringKit.allBlank());
        }
    }

    @Test
    public void testToBytes() {
        char[] chars = randomChars(20, 'a', 'z');
        byte[] en = new String(chars).getBytes(CharsKit.defaultCharset());
        assertArrayEquals(en, StringKit.toBytes(chars));
        assertArrayEquals(en, StringKit.toBytes(CharBuffer.wrap(chars)));

        Charset charset = StandardCharsets.UTF_16BE;
        String text = "abc中";
        byte[] expected = text.getBytes(charset);
        assertArrayEquals(expected, StringKit.toBytes(text.toCharArray(), charset));
        assertArrayEquals(expected, StringKit.toBytes(text, charset));
    }

    @Test
    public void testCaseConversion() {
        {
            // allUpperCase and allLowerCase
            assertTrue(StringKit.allUpperCase("ABC"));
            assertFalse(StringKit.allUpperCase("ABc"));
            assertFalse(StringKit.allUpperCase("AB中"));
            assertFalse(StringKit.allUpperCase("A1"));
            assertTrue(StringKit.allUpperCase(""));
            assertTrue(StringKit.allLowerCase("abc"));
            assertFalse(StringKit.allLowerCase("ABc"));
            assertFalse(StringKit.allLowerCase("ab中"));
            assertFalse(StringKit.allLowerCase("a1"));
            assertTrue(StringKit.allLowerCase(""));
        }
        {
            // upperCase and lowerCase
            assertEquals("ABC", StringKit.upperCase("abc"));
            assertEquals("ABC", StringKit.upperCase("aBc"));
            assertEquals("ABC中", StringKit.upperCase("abc中"));
            assertEquals("ÉCLAIR", StringKit.upperCase("éclair"));
            assertEquals("", StringKit.upperCase(""));
            assertEquals("abc", StringKit.lowerCase("ABC"));
            assertEquals("abc", StringKit.lowerCase("aBc"));
            assertEquals("abc中", StringKit.lowerCase("aBc中"));
            assertEquals("éclair", StringKit.lowerCase("ÉCLAIR"));
            assertEquals("", StringKit.lowerCase(""));
        }
        {
            // capitalize
            assertEquals("Abc", StringKit.capitalize("abc"));
            assertEquals("A", StringKit.capitalize("a"));
            assertEquals("A", StringKit.capitalize("A"));
            assertEquals("", StringKit.capitalize(""));
            assertEquals("ABc", StringKit.capitalize("ABc"));
            assertEquals("1abc", StringKit.capitalize("1abc"));
            assertEquals("中abc", StringKit.capitalize("中abc"));
            assertEquals("Éclair", StringKit.capitalize("éclair"));
        }
        {
            // uncapitalize
            assertEquals("abc", StringKit.uncapitalize("Abc"));
            assertEquals("a", StringKit.uncapitalize("A"));
            assertEquals("a", StringKit.uncapitalize("a"));
            assertEquals("", StringKit.uncapitalize(""));
            assertEquals("aBc", StringKit.uncapitalize("ABc"));
            assertEquals("ABC", StringKit.uncapitalize("ABC"));
            assertEquals("a1", StringKit.uncapitalize("A1"));
            assertEquals("aB1", StringKit.uncapitalize("AB1"));
            assertEquals("éclair", StringKit.uncapitalize("Éclair"));
            assertEquals("1ABC", StringKit.uncapitalize("1ABC"));
        }
    }

    @Test
    public void testEnabled() {
        assertTrue(StringKit.isEnabled("true"));
        assertTrue(StringKit.isEnabled("True"));
        assertTrue(StringKit.isEnabled("on"));
        assertTrue(StringKit.isEnabled("On"));
        assertTrue(StringKit.isEnabled("enabled"));
        assertTrue(StringKit.isEnabled("Enabled"));
        assertTrue(StringKit.isEnabled("yes"));
        assertTrue(StringKit.isEnabled("Yes"));
        assertTrue(StringKit.isEnabled("y"));
        assertTrue(StringKit.isEnabled("Y"));
        assertTrue(StringKit.isEnabled("1"));
        assertFalse(StringKit.isEnabled("false"));
        assertFalse(StringKit.isEnabled("off"));
        assertFalse(StringKit.isEnabled("disabled"));
        assertFalse(StringKit.isEnabled("no"));
        assertFalse(StringKit.isEnabled("0"));
        assertFalse(StringKit.isEnabled(""));
    }

    private void assertIndexOf(CharSequence chars, CharSequence subChars) {
        String expected = chars.toString();
        for (int i = 0; i < subChars.length(); i++) {
            for (int j = i; j < subChars.length() + 1; j++) {
                CharSequence sub = subChars.subSequence(i, j);
                assertEquals(expected.indexOf(sub.toString()), StringKit.indexOf(chars, sub),
                    "chars=" + chars + ", sub=" + sub);
                assertEquals(expected.lastIndexOf(sub.toString()), StringKit.lastIndexOf(chars, sub),
                    "chars=" + chars + ", sub=" + sub);
                if (sub.length() == 1) {
                    char c = sub.charAt(0);
                    assertEquals(expected.indexOf(c), StringKit.indexOf(chars, c),
                        "chars=" + chars + ", sub=" + sub);
                    assertEquals(expected.lastIndexOf(c), StringKit.lastIndexOf(chars, c),
                        "chars=" + chars + ", sub=" + sub);
                }
                for (int k = -1; k <= chars.length() + 1; k++) {
                    assertEquals(expected.indexOf(sub.toString(), k), StringKit.indexOf(chars, sub, k),
                        "chars=" + chars + ", sub=" + sub + ", k=" + k);
                    assertEquals(expected.lastIndexOf(sub.toString(), k), StringKit.lastIndexOf(chars, sub, k),
                        "chars=" + chars + ", sub=" + sub + ", k=" + k);
                    if (sub.length() == 1) {
                        char c = sub.charAt(0);
                        assertEquals(expected.indexOf(c, k), StringKit.indexOf(chars, c, k),
                            "chars=" + chars + ", sub=" + sub + ", k=" + k);
                        assertEquals(expected.lastIndexOf(c, k), StringKit.lastIndexOf(chars, c, k),
                            "chars=" + chars + ", sub=" + sub + ", k=" + k);
                    }
                }
            }
        }
    }

    private void assertStartsEndsWith(CharSequence chars, CharSequence subChars) {
        String expected = chars.toString();
        for (int i = 0; i < subChars.length(); i++) {
            for (int j = i; j < subChars.length() + 1; j++) {
                CharSequence sub = subChars.subSequence(i, j);
                assertEquals(expected.startsWith(sub.toString()), StringKit.startsWith(chars, sub),
                    "chars=" + chars + ", sub=" + sub);
                assertEquals(expected.endsWith(sub.toString()), StringKit.endsWith(chars, sub),
                    "chars=" + chars + ", sub=" + sub);
                for (int k = -1; k <= chars.length() + 1; k++) {
                    assertEquals(expected.startsWith(sub.toString(), k), StringKit.startsWith(chars, sub, k),
                        "chars=" + chars + ", sub=" + sub + ", k=" + k);
                }
            }
        }
    }

    private void assertCharsCopyErrorCases(CharSequence chars) {
        assertThrows(IndexOutOfBoundsException.class, () ->
            StringKit.charsCopy(chars, 0, 6, new char[5], 0));
        assertThrows(IndexOutOfBoundsException.class, () ->
            StringKit.charsCopy(chars, 0, 5, new char[5], 1));
        assertThrows(IndexOutOfBoundsException.class, () ->
            StringKit.charsCopy(chars, 5, 0, new char[5], 0));
        assertThrows(IndexOutOfBoundsException.class, () ->
            StringKit.charsCopy(chars, -1, 1, new char[5], 0));
        assertThrows(IndexOutOfBoundsException.class, () ->
            StringKit.charsCopy(chars, 0, 2, new char[5], -1));
        assertThrows(IndexOutOfBoundsException.class, () ->
            StringKit.charsCopy(chars, 0, new char[1], 0, 5));
        assertThrows(IndexOutOfBoundsException.class, () ->
            StringKit.charsCopy(chars, 8, new char[5], 0, 5));
        assertThrows(IndexOutOfBoundsException.class, () ->
            StringKit.charsCopy(chars, 0, new char[5], 0, 6));
        assertThrows(IndexOutOfBoundsException.class, () ->
            StringKit.charsCopy(chars, 0, new char[5], 6, 0));
        assertThrows(IndexOutOfBoundsException.class, () ->
            StringKit.charsCopy(chars, 6, new char[5], 0, 0));
        assertThrows(IndexOutOfBoundsException.class, () ->
            StringKit.charsCopy(chars, 0, new char[5], 0, 6));
    }

    private void assertCharsCopy(CharSequence chars) {
        String str = chars.toString();
        for (int i = 0; i <= chars.length(); i++) {
            for (int j = i; j <= chars.length(); j++) {
                for (int k = 0; k < 3; k++) {
                    char[] expected = new char[j - i + k];
                    str.getChars(i, j, expected, k);
                    char[] dst1 = new char[j - i + k];
                    StringKit.charsCopy(chars, i, j, dst1, k);
                    assertArrayEquals(expected, dst1);
                    char[] dst2 = new char[j - i + k];
                    StringKit.charsCopy(chars, i, dst2, k, j - i);
                    assertArrayEquals(expected, dst2);
                }
            }
        }
    }
}
