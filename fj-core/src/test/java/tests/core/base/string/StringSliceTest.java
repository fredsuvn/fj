package tests.core.base.string;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import space.sunqian.fj.base.string.StringSlice;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class StringSliceTest {

    private static final String STRING = "abcde";
    private static final StringSlice SLICE = StringSlice.of(STRING, 1, 4);

    @Test
    public void testSourceAndRange() {
        {
            // source is the original string
            assertSame(STRING, SLICE.source());
        }
        {
            // range contains the slice bounds
            assertEquals(1, SLICE.range().startIndex());
            assertEquals(4, SLICE.range().endIndex());
        }
    }

    @ParameterizedTest
    @MethodSource("lengthCases")
    public void testLength(int startIndex, int endIndex, int expected) {
        assertEquals(expected, StringSlice.of(STRING, startIndex, endIndex).length());
    }

    private static Stream<Arguments> lengthCases() {
        return Stream.of(
            Arguments.of(1, 4, 3),
            Arguments.of(0, 5, 5),
            Arguments.of(2, 2, 0)
        );
    }

    @ParameterizedTest
    @MethodSource("charAtCases")
    public void testCharAt(int startIndex, int endIndex, int index, char expected) {
        assertEquals(expected, StringSlice.of(STRING, startIndex, endIndex).charAt(index));
    }

    private static Stream<Arguments> charAtCases() {
        return Stream.of(
            Arguments.of(1, 4, 0, 'b'),
            Arguments.of(1, 4, 1, 'c'),
            Arguments.of(1, 4, 2, 'd'),
            Arguments.of(0, 5, 0, 'a'),
            Arguments.of(0, 5, 4, 'e')
        );
    }

    @ParameterizedTest
    @MethodSource("asStringCases")
    public void testAsString(int startIndex, int endIndex, String expected) {
        assertEquals(expected, StringSlice.of(STRING, startIndex, endIndex).asString());
    }

    private static Stream<Arguments> asStringCases() {
        return Stream.of(
            Arguments.of(1, 4, "bcd"),
            Arguments.of(0, 5, "abcde"),
            Arguments.of(2, 2, "")
        );
    }

    @ParameterizedTest
    @MethodSource("toStringCases")
    public void testToString(int startIndex, int endIndex, String expected) {
        assertEquals(expected, StringSlice.of(STRING, startIndex, endIndex).toString());
    }

    private static Stream<Arguments> toStringCases() {
        return Stream.of(
            Arguments.of(1, 4, "[1, 4)"),
            Arguments.of(0, 5, "[0, 5)"),
            Arguments.of(2, 2, "[2, 2)"),
            Arguments.of(5, 5, "[5, 5)")
        );
    }

    @ParameterizedTest
    @MethodSource("invalidCharAtIndexes")
    public void testCharAtRejectsOutOfBounds(int index, Class<IndexOutOfBoundsException> expected) {
        assertThrows(expected, () -> SLICE.charAt(index));
    }

    private static Stream<Arguments> invalidCharAtIndexes() {
        return Stream.of(
            Arguments.of(-1, IndexOutOfBoundsException.class),
            Arguments.of(3, IndexOutOfBoundsException.class)
        );
    }

    @ParameterizedTest
    @MethodSource("invalidRanges")
    public void testOfRejectsOutOfBounds(
        int startIndex, int endIndex, Class<IndexOutOfBoundsException> expected
    ) {
        assertThrows(expected, () -> StringSlice.of(STRING, startIndex, endIndex));
    }

    private static Stream<Arguments> invalidRanges() {
        return Stream.of(
            Arguments.of(3, 2, IndexOutOfBoundsException.class),
            Arguments.of(1, 100, IndexOutOfBoundsException.class),
            Arguments.of(-1, 2, IndexOutOfBoundsException.class),
            Arguments.of(0, 6, IndexOutOfBoundsException.class)
        );
    }
}
