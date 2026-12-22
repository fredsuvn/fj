package tests.core.base.string;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import space.sunqian.fj.base.string.StringView;
import space.sunqian.fj.collect.ArrayKit;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class StringViewTest {

    private static final String FULL_STRING = "0123456789";
    private static final StringView MULTI_VIEW = StringView.of("012", "345", "678", "9");
    private static final StringView BOUNDS_VIEW = StringView.of("012", "345");

    private static StringView arrayView() {
        return StringView.of("012345".toCharArray());
    }

    @ParameterizedTest
    @MethodSource("views")
    public void testViewContent(StringView view, String expected) {
        assertViewContent(view, expected);
    }

    private static Stream<Arguments> views() {
        char[] charArray = new char[FULL_STRING.length() + 2];
        System.arraycopy(FULL_STRING.toCharArray(), 0, charArray, 1, FULL_STRING.length());
        return Stream.of(
            Arguments.of(StringView.of(ArrayKit.list("012", "345", "678", "9")), FULL_STRING),
            Arguments.of(StringView.of(ArrayKit.list("01", "23", "45", "67", "89")), FULL_STRING),
            Arguments.of(StringView.of(ArrayKit.list(
                "0", "1", "2", "3", "4", "5", "6", "7", "8", "9")), FULL_STRING),
            Arguments.of(StringView.of(ArrayKit.list(
                "0", "1", "2", "3", "", "4", "", "5", "", "6", "7", "8", "9")), FULL_STRING),
            Arguments.of(StringView.of(ArrayKit.list(
                "0", "1", "2", "3", "", "4", "", "5678", "", "", "9", "", "")), FULL_STRING),
            Arguments.of(StringView.of(FULL_STRING.toCharArray()), FULL_STRING),
            Arguments.of(StringView.of(charArray, 1, FULL_STRING.length() + 1), FULL_STRING)
        );
    }

    @ParameterizedTest
    @MethodSource("emptySubsequences")
    public void testEmptySubsequence(StringView view, int start, int end) {
        CharSequence sub = view.subSequence(start, end);
        assertEquals("", sub.toString());
        assertEquals(0, sub.length());
    }

    private static Stream<Arguments> emptySubsequences() {
        return Stream.of(
            Arguments.of(MULTI_VIEW, FULL_STRING.length(), FULL_STRING.length()),
            Arguments.of(MULTI_VIEW, 0, 0),
            Arguments.of(MULTI_VIEW, 4, 4),
            Arguments.of(StringView.of("abc".toCharArray()), 3, 3)
        );
    }

    @ParameterizedTest
    @MethodSource("emptyViews")
    public void testEmptyView(StringView view) {
        assertEquals(0, view.length());
        assertEquals("", view.toString());
        assertEquals("", view.subSequence(0, 0).toString());
    }

    private static Stream<StringView> emptyViews() {
        return Stream.of(
            StringView.of(),
            StringView.of(""),
            StringView.of(new char[0]),
            StringView.of("", "")
        );
    }

    @ParameterizedTest
    @MethodSource("outOfBoundsChars")
    public void testCharAtRejectsOutOfBounds(StringView view, int index) {
        assertThrows(IndexOutOfBoundsException.class, () -> view.charAt(index));
    }

    private static Stream<Arguments> outOfBoundsChars() {
        return Stream.concat(
            Stream.of(
                Arguments.of(BOUNDS_VIEW, -1),
                Arguments.of(BOUNDS_VIEW, 6),
                Arguments.of(arrayView(), -1),
                Arguments.of(arrayView(), 6)
            ),
            emptyViews().map(view -> Arguments.of(view, 0))
        );
    }

    @ParameterizedTest
    @MethodSource("outOfBoundsSubSequences")
    public void testSubSequenceRejectsOutOfBounds(StringView view, int start, int end) {
        assertThrows(IndexOutOfBoundsException.class, () -> view.subSequence(start, end));
    }

    private static Stream<Arguments> outOfBoundsSubSequences() {
        return Stream.concat(
            Stream.of(
                Arguments.of(BOUNDS_VIEW, -1, 5),
                Arguments.of(BOUNDS_VIEW, 0, 7),
                Arguments.of(BOUNDS_VIEW, 4, 3),
                Arguments.of(BOUNDS_VIEW, 7, 7),
                Arguments.of(arrayView(), -1, 2),
                Arguments.of(arrayView(), 0, 7),
                Arguments.of(arrayView(), 3, 2)
            ),
            emptyViews().map(view -> Arguments.of(view, 0, 1))
        );
    }

    @Test
    public void testArrayViewRejectsInvalidBounds() {
        char[] chars = "012345".toCharArray();
        assertThrows(IndexOutOfBoundsException.class, () -> StringView.of(chars, -1, 2));
        assertThrows(IndexOutOfBoundsException.class, () -> StringView.of(chars, 0, 7));
        assertThrows(IndexOutOfBoundsException.class, () -> StringView.of(chars, 4, 3));
    }

    @Test
    public void testMutableCharSequenceSource() {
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

    @Test
    public void testMutableCharArraySource() {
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

    @Test
    public void testSourceLengthChanges() {
        StringBuilder source = new StringBuilder("abc");
        StringView view = StringView.of(source);
        assertEquals(3, view.length());
        assertEquals("abc", view.toString());

        source.append("de");
        assertEquals(5, view.length());
        assertEquals('e', view.charAt(4));

        source.insert(0, "z");
        assertEquals(6, view.length());
        assertEquals("zabcde", view.toString());
        assertEquals("zab", view.subSequence(0, 3).toString());

        source.delete(2, 5);
        assertEquals(3, view.length());
        assertEquals("zae", view.toString());
    }

    private static void assertViewContent(StringView view, String expected) {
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
