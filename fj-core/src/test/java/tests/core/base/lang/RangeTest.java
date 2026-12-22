package tests.core.base.lang;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import space.sunqian.fj.base.lang.LRange;
import space.sunqian.fj.base.lang.Range;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class RangeTest {

    @Test
    public void testRange() {
        Range range = Range.of(1, 3);
        assertEquals(1, range.startIndex());
        assertEquals(3, range.endIndex());
        assertEquals(2, range.length());
        assertFalse(range.isEmpty());
    }

    @Test
    public void testRangeLengthOverflow() {
        assertEquals(-1, Range.of(Integer.MIN_VALUE, Integer.MAX_VALUE).length());
    }

    @Test
    public void testEmptyRange() {
        assertTrue(Range.empty().isEmpty());
        assertEquals(0, Range.empty().startIndex());
    }

    @Test
    public void testRangeToString() {
        assertEquals("[1, 3)", Range.of(1, 3).toString());
    }

    @Test
    public void testRangeRejectsInvalidBounds() {
        assertThrows(IllegalArgumentException.class, () -> Range.of(3, 1));
    }

    @ParameterizedTest
    @MethodSource("rangeEqualityCases")
    public void testRangeEquals(Range range, Object other, boolean expected) {
        assertEquals(expected, range.equals(other));
    }

    private static Stream<Arguments> rangeEqualityCases() {
        Range range = Range.of(1, 3);
        return Stream.of(
            Arguments.of(range, range, true),
            Arguments.of(range, Range.of(1, 3), true),
            Arguments.of(range, Range.of(1, 4), false),
            Arguments.of(range, Range.of(2, 3), false),
            Arguments.of(range, "[1, 3)", false)
        );
    }

    @Test
    public void testRangeHashCode() {
        assertEquals(Range.of(1, 3).hashCode(), Range.of(1, 3).hashCode());
    }

    @Test
    public void testLRange() {
        LRange range = LRange.of(1L, 3L);
        assertEquals(1L, range.startIndex());
        assertEquals(3L, range.endIndex());
        assertEquals(2L, range.length());
        assertFalse(range.isEmpty());
    }

    @Test
    public void testLRangeLengthOverflow() {
        assertEquals(-1L, LRange.of(Long.MIN_VALUE, Long.MAX_VALUE).length());
    }

    @Test
    public void testEmptyLRange() {
        assertTrue(LRange.empty().isEmpty());
        assertEquals(0L, LRange.empty().startIndex());
    }

    @Test
    public void testLRangeToString() {
        assertEquals("[1, 3)", LRange.of(1L, 3L).toString());
    }

    @Test
    public void testLRangeRejectsInvalidBounds() {
        assertThrows(IllegalArgumentException.class, () -> LRange.of(3L, 1L));
    }

    @ParameterizedTest
    @MethodSource("lrangeEqualityCases")
    public void testLRangeEquals(LRange range, Object other, boolean expected) {
        assertEquals(expected, range.equals(other));
    }

    private static Stream<Arguments> lrangeEqualityCases() {
        LRange range = LRange.of(1L, 3L);
        return Stream.of(
            Arguments.of(range, range, true),
            Arguments.of(range, LRange.of(1L, 3L), true),
            Arguments.of(range, LRange.of(1L, 4L), false),
            Arguments.of(range, LRange.of(2L, 3L), false),
            Arguments.of(range, "[1, 3)", false)
        );
    }

    @Test
    public void testLRangeHashCode() {
        assertEquals(LRange.of(1L, 3L).hashCode(), LRange.of(1L, 3L).hashCode());
    }
}
