package tests.core.base.lang;

import org.junit.jupiter.api.Test;
import space.sunqian.fj.base.lang.LRange;
import space.sunqian.fj.base.lang.Range;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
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
        assertTrue(Range.empty().isEmpty());
        assertEquals(0, Range.empty().startIndex());
        assertEquals("[1, 3)", range.toString());
        assertThrows(IllegalArgumentException.class, () -> Range.of(3, 1));
    }

    @Test
    public void testRangeEquality() {
        Range range = Range.of(1, 3);
        assertEquals(range, range);
        assertEquals(Range.of(1, 3), Range.of(1, 3));
        assertEquals(Range.of(1, 3).hashCode(), Range.of(1, 3).hashCode());
        assertNotEquals(Range.of(1, 3), Range.of(1, 4));
        assertNotEquals(Range.of(1, 3), Range.of(2, 3));
        assertNotEquals(Range.of(1, 3), "[1, 3)");
    }

    @Test
    public void testLRange() {
        LRange range = LRange.of(1L, 3L);
        assertEquals(1L, range.startIndex());
        assertEquals(3L, range.endIndex());
        assertEquals(2L, range.length());
        assertFalse(range.isEmpty());
        assertTrue(LRange.empty().isEmpty());
        assertEquals(0L, LRange.empty().startIndex());
        assertEquals("[1, 3)", range.toString());
        assertThrows(IllegalArgumentException.class, () -> LRange.of(3L, 1L));
    }

    @Test
    public void testLRangeEquality() {
        LRange range = LRange.of(1L, 3L);
        assertEquals(range, range);
        assertEquals(LRange.of(1L, 3L), LRange.of(1L, 3L));
        assertEquals(LRange.of(1L, 3L).hashCode(), LRange.of(1L, 3L).hashCode());
        assertNotEquals(LRange.of(1L, 3L), LRange.of(1L, 4L));
        assertNotEquals(LRange.of(1L, 3L), LRange.of(2L, 3L));
        assertNotEquals(LRange.of(1L, 3L), "[1, 3)");
    }
}
