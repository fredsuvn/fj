package tests.core.base.string;

import org.junit.jupiter.api.Test;
import space.sunqian.fj.base.exception.UnreachableCodeException;
import space.sunqian.fj.base.string.StringView;
import space.sunqian.fj.collect.ArrayKit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class StringViewTest {

    @Test
    public void testViewContent() {
        {
            // multi-sequence view
            String fullString = "0123456789";
            assertViewContent(StringView.of(ArrayKit.list("012", "345", "678", "9")), fullString);
            assertViewContent(StringView.of(ArrayKit.list("01", "23", "45", "67", "89")), fullString);
            assertViewContent(StringView.of(ArrayKit.list(
                "0", "1", "2", "3", "4", "5", "6", "7", "8", "9")), fullString);
            assertViewContent(StringView.of(ArrayKit.list(
                "0", "1", "2", "3", "", "4", "", "5", "", "6", "7", "8", "9")), fullString);
            assertViewContent(StringView.of(ArrayKit.list(
                "0", "1", "2", "3", "", "4", "", "5678", "", "", "9", "", "")), fullString);
        }
        {
            // char array view
            String fullString = "0123456789";
            assertViewContent(StringView.of(fullString.toCharArray()), fullString);
            char[] charArray = new char[fullString.length() + 2];
            System.arraycopy(fullString.toCharArray(), 0, charArray, 1, fullString.length());
            assertViewContent(StringView.of(charArray, 1, fullString.length() + 1), fullString);
        }
    }

    @Test
    public void testEmptyAndBounds() {
        {
            // empty subsequences
            String fullString = "0123456789";
            StringView view = StringView.of("012", "345", "678", "9");
            CharSequence end = view.subSequence(fullString.length(), fullString.length());
            assertEquals("", end.toString());
            assertEquals(0, end.length());
            assertEquals("", view.subSequence(0, 0).toString());
            assertEquals("", view.subSequence(4, 4).toString());

            StringView arrayView = StringView.of("abc".toCharArray());
            assertEquals("", arrayView.subSequence(3, 3).toString());
        }
        {
            // empty views
            {
                // no sources
                StringView view = StringView.of();
                assertEquals(0, view.length());
                assertEquals("", view.toString());
                assertEquals("", view.subSequence(0, 0).toString());
                assertThrows(IndexOutOfBoundsException.class, () -> view.charAt(0));
                assertThrows(IndexOutOfBoundsException.class, () -> view.subSequence(0, 1));
            }
            {
                // empty string source
                StringView view = StringView.of("");
                assertEquals(0, view.length());
                assertEquals("", view.toString());
                assertEquals("", view.subSequence(0, 0).toString());
                assertThrows(IndexOutOfBoundsException.class, () -> view.charAt(0));
            }
            {
                // empty char array source
                StringView view = StringView.of(new char[0]);
                assertEquals(0, view.length());
                assertEquals("", view.toString());
                assertEquals("", view.subSequence(0, 0).toString());
                assertThrows(IndexOutOfBoundsException.class, () -> view.charAt(0));
            }
            {
                // multiple empty string sources
                StringView view = StringView.of("", "");
                assertEquals(0, view.length());
                assertEquals("", view.toString());
                assertEquals("", view.subSequence(0, 0).toString());
                assertThrows(IndexOutOfBoundsException.class, () -> view.subSequence(0, 1));
            }
        }
        {
            // bounds checks
            StringView view = StringView.of("012", "345");
            assertThrows(IndexOutOfBoundsException.class, () -> view.charAt(-1));
            assertThrows(IndexOutOfBoundsException.class, () -> view.charAt(6));
            assertThrows(IndexOutOfBoundsException.class, () -> view.subSequence(-1, 5));
            assertThrows(IndexOutOfBoundsException.class, () -> view.subSequence(0, 7));
            assertThrows(IndexOutOfBoundsException.class, () -> view.subSequence(4, 3));
            assertThrows(IndexOutOfBoundsException.class, () -> view.subSequence(7, 7));

            StringView arrayView = StringView.of("012345".toCharArray());
            assertThrows(IndexOutOfBoundsException.class, () -> arrayView.charAt(-1));
            assertThrows(IndexOutOfBoundsException.class, () -> arrayView.charAt(6));
            assertThrows(IndexOutOfBoundsException.class, () -> arrayView.subSequence(-1, 2));
            assertThrows(IndexOutOfBoundsException.class, () -> arrayView.subSequence(0, 7));
            assertThrows(IndexOutOfBoundsException.class, () -> arrayView.subSequence(3, 2));
        }
    }

    @Test
    public void testMutableSources() {
        {
            // mutable CharSequence length
            StringBuilder middle = new StringBuilder("cd");
            StringView view = StringView.of("ab", middle, "ef");
            assertEquals(6, view.length());
            assertEquals("abcdef", view.toString());
            assertEquals('d', view.charAt(3));

            middle.append("XY");
            assertEquals(8, view.length());
            assertEquals("abcdXYef", view.toString());
            assertEquals('X', view.charAt(4));
            assertEquals('e', view.charAt(6));
            assertEquals("XYe", view.subSequence(4, 7).toString());

            middle.setLength(0);
            assertEquals(4, view.length());
            assertEquals("abef", view.toString());
            assertEquals("e", view.subSequence(2, 3).toString());
            assertEquals("", view.subSequence(2, 2).toString());
            assertThrows(IndexOutOfBoundsException.class, () -> view.charAt(4));
        }
        {
            // mutable char array
            char[] chars = {'a', 'b', 'c', 'd'};
            StringView view = StringView.of(chars, 1, 3);
            assertEquals("bc", view.toString());
            chars[1] = 'X';
            chars[2] = 'Y';
            assertEquals("XY", view.toString());
            assertEquals('X', view.charAt(0));
            CharSequence suffix = view.subSequence(1, 2);
            chars[2] = 'Z';
            assertEquals("Z", suffix.toString());
        }
        {
            // source shrinks during charAt lookup
            CharSequence shrinking = new CharSequence() {

                private int lengthCalls;

                @Override
                public int length() {
                    return lengthCalls++ == 0 ? 1 : 0;
                }

                @Override
                public char charAt(int index) {
                    return 'a';
                }

                @Override
                public CharSequence subSequence(int start, int end) {
                    return "";
                }

                @Override
                public String toString() {
                    return "a";
                }
            };
            StringView view = StringView.of(shrinking);
            assertThrows(UnreachableCodeException.class, () -> view.charAt(0));
        }
    }

    private void assertViewContent(StringView view, String expected) {
        assertEquals(expected.length(), view.length());
        assertEquals(expected, view.toString());
        for (int i = 0; i < expected.length(); i++) {
            assertEquals(expected.charAt(i), view.charAt(i));
        }
        for (int start = 0; start <= expected.length(); start++) {
            for (int end = start; end <= expected.length(); end++) {
                assertEquals(expected.substring(start, end), view.subSequence(start, end).toString());
            }
        }
    }
}
