package tests.core.base;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import space.sunqian.fj.base.CheckKit;
import space.sunqian.fj.base.exception.UnreachableCodeException;

import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class CheckTest {

    @Test
    public void testCheckOffLen() {
        CheckKit.checkOffLen(0, 0, 0);
        CheckKit.checkOffLen(0, 0, 1);
        CheckKit.checkOffLen(0, 1, 1);
        CheckKit.checkOffLen(0, 1, 2);
        CheckKit.checkOffLen(1, 2, 3);
        CheckKit.checkOffLen(1, 2, 4);
        CheckKit.checkOffLen(Integer.MAX_VALUE, 0, Integer.MAX_VALUE);
        CheckKit.checkOffLen(0, Integer.MAX_VALUE, Integer.MAX_VALUE);
        CheckKit.checkOffLen(Long.MAX_VALUE, 0, Long.MAX_VALUE);
        CheckKit.checkOffLen(0, Long.MAX_VALUE, Long.MAX_VALUE);

        assertOffLenThrows(0, 1, 0);
        assertOffLenThrows(1, 1, 1);
        assertOffLenThrows(-1, 1, 1);
        assertOffLenThrows(0, -1, 1);
        assertOffLenThrows(0, 0, -1);
        assertOffLenThrows(1, Integer.MAX_VALUE, 1);
        assertOffLenThrows(0, 0, Long.MIN_VALUE);
        assertOffLenThrows(1, 0, Long.MIN_VALUE);
        assertOffLenThrows(0, Long.MAX_VALUE, 1);
        IndexOutOfBoundsException intException = assertThrows(
            IndexOutOfBoundsException.class, () -> CheckKit.checkOffLen(1, 1, 1)
        );
        assertEquals("off=1, len=1, capacity=1", intException.getMessage());
    }

    @Test
    public void testCheckStartEnd() {
        CheckKit.checkStartEnd(0, 0, 0);
        CheckKit.checkStartEnd(0, 0, 1);
        CheckKit.checkStartEnd(0, 1, 1);
        CheckKit.checkStartEnd(0, 1, 2);
        CheckKit.checkStartEnd(1, 2, 2);
        CheckKit.checkStartEnd(1, 2, 3);
        CheckKit.checkStartEnd(Long.MAX_VALUE - 1, Long.MAX_VALUE - 1, Long.MAX_VALUE);

        assertStartEndThrows(0, 1, 0);
        assertStartEndThrows(1, 0, 1);
        assertStartEndThrows(-1, 1, 1);
        assertStartEndThrows(0, -1, 1);
        assertStartEndThrows(0, 0, -1);
        assertStartEndThrows(0L, 1L, 0L);
        assertStartEndThrows(1L, 0L, 1L);
        assertStartEndThrows(-1L, 1L, 1L);
        assertStartEndThrows(0L, -1L, 1L);
        assertStartEndThrows(0L, 0L, -1L);
        IndexOutOfBoundsException intException = assertThrows(
            IndexOutOfBoundsException.class, () -> CheckKit.checkStartEnd(0, 1, 0)
        );
        assertEquals("start=0, end=1, capacity=0", intException.getMessage());
    }

    @Nested
    public class BooleanChecksTest {

        @Test
        public void testCheckArgument() {
            CheckKit.checkArgument(true, "ok");
            assertEquals("bad", assertThrows(
                IllegalArgumentException.class, () -> CheckKit.checkArgument(false, "bad")
            ).getMessage());
        }

        @Test
        public void testCheckState() {
            CheckKit.checkState(true, "ok");
            assertEquals("bad", assertThrows(
                IllegalStateException.class, () -> CheckKit.checkState(false, "bad")
            ).getMessage());
        }

        @Test
        public void testCheckSupported() {
            CheckKit.checkSupported(true, "ok");
            assertEquals("bad", assertThrows(
                UnsupportedOperationException.class, () -> CheckKit.checkSupported(false, "bad")
            ).getMessage());
        }

        @Test
        public void testCheckElement() {
            CheckKit.checkElement(true, "ok");
            assertEquals("bad", assertThrows(
                NoSuchElementException.class, () -> CheckKit.checkElement(false, "bad")
            ).getMessage());
        }

        @Test
        public void testCheckReachable() {
            CheckKit.checkReachable(true, "ok");
            assertEquals("bad", assertThrows(
                UnreachableCodeException.class, () -> CheckKit.checkReachable(false, "bad")
            ).getMessage());
        }
    }

    @Test
    public void testIsInBounds() {
        assertTrue(CheckKit.isInBounds(0, 0, 1));
        assertTrue(CheckKit.isInBounds(1, 0, 2));
        assertTrue(CheckKit.isInBounds(1, 1, 2));
        assertFalse(CheckKit.isInBounds(0, 0, 0));
        assertFalse(CheckKit.isInBounds(1, 1, 1));
        assertFalse(CheckKit.isInBounds(0, 1, 0));
        assertFalse(CheckKit.isInBounds(1, 0, 1));

        assertTrue(CheckKit.isInBounds(0L, 0L, 1L));
        assertTrue(CheckKit.isInBounds(1L, 1L, 2L));
        assertTrue(CheckKit.isInBounds(Long.MAX_VALUE - 1, Long.MAX_VALUE - 1, Long.MAX_VALUE));
        assertFalse(CheckKit.isInBounds(0L, 0L, 0L));
        assertFalse(CheckKit.isInBounds(1L, 1L, 1L));
        assertFalse(CheckKit.isInBounds(0L, 1L, 2L));

        assertTrue(CheckKit.isInBounds(0, 0, 0, 0));
        assertTrue(CheckKit.isInBounds(0, 0, 0, 1));
        assertTrue(CheckKit.isInBounds(1, 2, 0, 2));
        assertTrue(CheckKit.isInBounds(1, 2, 0, 3));
        assertFalse(CheckKit.isInBounds(0, 1, 0, 0));
        assertFalse(CheckKit.isInBounds(0, 1, 1, 2));
        assertFalse(CheckKit.isInBounds(2, 1, 0, 3));

        assertTrue(CheckKit.isInBounds(0L, 0L, 0L, 0L));
        assertTrue(CheckKit.isInBounds(1L, 2L, 0L, 2L));
        assertFalse(CheckKit.isInBounds(0L, 1L, 0L, 0L));
        assertFalse(CheckKit.isInBounds(0L, 1L, 1L, 2L));
        assertFalse(CheckKit.isInBounds(2L, 1L, 0L, 3L));
    }

    @Test
    public void testCheckInBounds() {
        CheckKit.checkInBounds(0, 0, 1);
        CheckKit.checkInBounds(1, 0, 2);
        CheckKit.checkInBounds(1, 1, 2);
        assertInBoundsThrows(0, 0, 0);
        assertInBoundsThrows(1, 1, 1);
        assertInBoundsThrows(0, 1, 0);
        assertInBoundsThrows(1, 0, 1);

        CheckKit.checkInBounds(0L, 0L, 1L);
        CheckKit.checkInBounds(1L, 1L, 2L);
        assertInBoundsThrows(0L, 0L, 0L);
        assertInBoundsThrows(1L, 1L, 1L);

        CheckKit.checkInBounds(0, 0, 0, 0);
        CheckKit.checkInBounds(0, 1, 0, 2);
        CheckKit.checkInBounds(1, 2, 0, 2);
        CheckKit.checkInBounds(1, 2, 0, 3);
        assertInBoundsThrows(0, 1, 0, 0);
        assertInBoundsThrows(0, 1, 1, 1);
        assertInBoundsThrows(1, 2, 2, 3);
        assertInBoundsThrows(2, 1, 0, 3);

        CheckKit.checkInBounds(0L, 0L, 0L, 0L);
        CheckKit.checkInBounds(1L, 2L, 0L, 2L);
        assertInBoundsThrows(0L, 1L, 0L, 0L);
        assertInBoundsThrows(2L, 1L, 0L, 3L);
        IndexOutOfBoundsException positionException = assertThrows(
            IndexOutOfBoundsException.class, () -> CheckKit.checkInBounds(0, 0, 0)
        );
        assertEquals("Out of bounds for 0 in [0, 0).", positionException.getMessage());
        IndexOutOfBoundsException rangeException = assertThrows(
            IndexOutOfBoundsException.class, () -> CheckKit.checkInBounds(0, 1, 0, 0)
        );
        assertEquals("Out of bounds for [0, 1) in [0, 0).", rangeException.getMessage());
    }

    private static void assertOffLenThrows(long off, long len, long capacity) {
        IndexOutOfBoundsException exception = assertThrows(IndexOutOfBoundsException.class,
            () -> CheckKit.checkOffLen(off, len, capacity));
        assertEquals("off=" + off + ", len=" + len + ", capacity=" + capacity, exception.getMessage());
    }

    private static void assertStartEndThrows(long start, long end, long capacity) {
        IndexOutOfBoundsException exception = assertThrows(IndexOutOfBoundsException.class,
            () -> CheckKit.checkStartEnd(start, end, capacity));
        assertEquals("start=" + start + ", end=" + end + ", capacity=" + capacity, exception.getMessage());
    }

    private static void assertInBoundsThrows(long pos, long startBound, long endBound) {
        IndexOutOfBoundsException exception = assertThrows(IndexOutOfBoundsException.class,
            () -> CheckKit.checkInBounds(pos, startBound, endBound));
        assertEquals(
            "Out of bounds for " + pos + " in [" + startBound + ", " + endBound + ").",
            exception.getMessage()
        );
    }

    private static void assertInBoundsThrows(long start, long end, long startBound, long endBound) {
        IndexOutOfBoundsException exception = assertThrows(IndexOutOfBoundsException.class,
            () -> CheckKit.checkInBounds(start, end, startBound, endBound));
        assertEquals(
            "Out of bounds for [" + start + ", " + end + ") in [" + startBound + ", " + endBound + ").",
            exception.getMessage()
        );
    }
}
