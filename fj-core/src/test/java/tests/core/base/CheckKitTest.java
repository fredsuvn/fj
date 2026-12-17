package tests.core.base;

import org.junit.jupiter.api.Test;
import space.sunqian.fj.base.CheckKit;
import space.sunqian.fj.base.exception.UnreachableCodeException;

import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.assertThrows;

public class CheckKitTest {

    @Test
    public void testCheckOffLen() {
        testCheckOffLenInt();
        testCheckOffLenLong();
    }

    private void testCheckOffLenInt() {
        // int
        CheckKit.checkOffLen(0, 0, 0);
        CheckKit.checkOffLen(0, 0, 1);
        CheckKit.checkOffLen(0, 1, 1);
        CheckKit.checkOffLen(0, 1, 2);
        CheckKit.checkOffLen(1, 2, 3);
        CheckKit.checkOffLen(1, 2, 4);
        assertThrows(IndexOutOfBoundsException.class, () -> CheckKit.checkOffLen(0, 1, 0));
        assertThrows(IndexOutOfBoundsException.class, () -> CheckKit.checkOffLen(1, 1, 1));
        assertThrows(IndexOutOfBoundsException.class, () -> CheckKit.checkOffLen(-1, 1, 1));
        assertThrows(IndexOutOfBoundsException.class, () -> CheckKit.checkOffLen(0, -1, 1));
    }

    private void testCheckOffLenLong() {
        // long
        CheckKit.checkOffLen(0L, 0, 0);
        CheckKit.checkOffLen(0L, 0, 1);
        CheckKit.checkOffLen(0L, 1, 1);
        CheckKit.checkOffLen(0L, 1, 2);
        CheckKit.checkOffLen(1L, 2, 3);
        CheckKit.checkOffLen(1L, 2, 4);
        assertThrows(IndexOutOfBoundsException.class, () -> CheckKit.checkOffLen(0L, 1, 0));
        assertThrows(IndexOutOfBoundsException.class, () -> CheckKit.checkOffLen(1L, 1, 1));
        assertThrows(IndexOutOfBoundsException.class, () -> CheckKit.checkOffLen(-1L, 1, 1));
        assertThrows(IndexOutOfBoundsException.class, () -> CheckKit.checkOffLen(0L, -1, 1));
    }

    @Test
    public void testCheckStartEnd() {
        testCheckStartEndInt();
        testCheckStartEndLong();
    }

    private void testCheckStartEndInt() {
        // int
        CheckKit.checkStartEnd(0, 0, 0);
        CheckKit.checkStartEnd(0, 0, 1);
        CheckKit.checkStartEnd(0, 1, 1);
        CheckKit.checkStartEnd(0, 1, 2);
        CheckKit.checkStartEnd(1, 2, 2);
        CheckKit.checkStartEnd(1, 2, 3);
        assertThrows(IndexOutOfBoundsException.class, () -> CheckKit.checkStartEnd(0, 1, 0));
        assertThrows(IndexOutOfBoundsException.class, () -> CheckKit.checkStartEnd(1, 0, 1));
        assertThrows(IndexOutOfBoundsException.class, () -> CheckKit.checkStartEnd(-1, 1, 1));
        assertThrows(IndexOutOfBoundsException.class, () -> CheckKit.checkStartEnd(0, -1, 1));
    }

    private void testCheckStartEndLong() {
        // long
        CheckKit.checkStartEnd(0L, 0, 0);
        CheckKit.checkStartEnd(0L, 0, 1);
        CheckKit.checkStartEnd(0L, 1, 1);
        CheckKit.checkStartEnd(0L, 1, 2);
        CheckKit.checkStartEnd(1L, 2, 2);
        CheckKit.checkStartEnd(1L, 2, 3);
        assertThrows(IndexOutOfBoundsException.class, () -> CheckKit.checkStartEnd(0L, 1, 0));
        assertThrows(IndexOutOfBoundsException.class, () -> CheckKit.checkStartEnd(1L, 0, 1));
        assertThrows(IndexOutOfBoundsException.class, () -> CheckKit.checkStartEnd(-1L, 1, 1));
        assertThrows(IndexOutOfBoundsException.class, () -> CheckKit.checkStartEnd(0L, -1, 1));
    }

    @Test
    public void testCheckExpr() {
        testCheckArgument();
        testCheckState();
        testCheckSupported();
        testCheckElement();
        testCheckReachable();
    }

    private void testCheckArgument() {
        CheckKit.checkArgument(1 > 0, "1 > 0");
        assertThrows(IllegalArgumentException.class, () -> CheckKit.checkArgument(1 < 0, "1 < 0"));
    }

    private void testCheckState() {
        CheckKit.checkState(1 > 0, "1 > 0");
        assertThrows(IllegalStateException.class, () -> CheckKit.checkState(1 < 0, "1 < 0"));
    }

    private void testCheckSupported() {
        CheckKit.checkSupported(1 > 0, "1 > 0");
        assertThrows(UnsupportedOperationException.class, () -> CheckKit.checkSupported(1 < 0, "1 < 0"));
    }

    private void testCheckElement() {
        CheckKit.checkElement(1 > 0, "1 > 0");
        assertThrows(NoSuchElementException.class, () -> CheckKit.checkElement(1 < 0, "1 < 0"));
    }

    private void testCheckReachable() {
        CheckKit.checkReachable(1 > 0, "1 > 0");
        assertThrows(UnreachableCodeException.class, () -> CheckKit.checkReachable(1 < 0, "1 < 0"));
    }

    @Test
    public void testInBounds() {
        testInBoundsInt();
        testInBoundsLong();
    }

    private void testInBoundsInt() {
        // int
        CheckKit.checkInBounds(0, 0, 1);
        CheckKit.checkInBounds(1, 0, 2);
        CheckKit.checkInBounds(1, 1, 2);
        assertThrows(IndexOutOfBoundsException.class, () ->
            CheckKit.checkInBounds(0, 0, 0));
        assertThrows(IndexOutOfBoundsException.class, () ->
            CheckKit.checkInBounds(1, 1, 1));
        assertThrows(IndexOutOfBoundsException.class, () ->
            CheckKit.checkInBounds(0, 1, 0));
        assertThrows(IndexOutOfBoundsException.class, () ->
            CheckKit.checkInBounds(1, 0, 1));
        // int range
        testInBoundsIntRange();
    }

    private void testInBoundsIntRange() {
        CheckKit.checkInBounds(0, 0, 0, 0);
        CheckKit.checkInBounds(0, 0, 0, 1);
        CheckKit.checkInBounds(0, 1, 0, 2);
        CheckKit.checkInBounds(1, 1, 0, 2);
        CheckKit.checkInBounds(1, 2, 0, 2);
        CheckKit.checkInBounds(1, 2, 0, 3);
        assertThrows(IndexOutOfBoundsException.class, () ->
            CheckKit.checkInBounds(0, 1, 0, 0));
        assertThrows(IndexOutOfBoundsException.class, () ->
            CheckKit.checkInBounds(0, 1, 1, 1));
        assertThrows(IndexOutOfBoundsException.class, () ->
            CheckKit.checkInBounds(1, 2, 2, 3));
        assertThrows(IndexOutOfBoundsException.class, () ->
            CheckKit.checkInBounds(2, 1, 0, 3));
    }

    private void testInBoundsLong() {
        // long
        CheckKit.checkInBounds(0L, 0, 1);
        CheckKit.checkInBounds(1L, 0, 2);
        CheckKit.checkInBounds(1L, 1, 2);
        assertThrows(IndexOutOfBoundsException.class, () ->
            CheckKit.checkInBounds(0L, 0, 0));
        assertThrows(IndexOutOfBoundsException.class, () ->
            CheckKit.checkInBounds(1L, 1, 1));
        assertThrows(IndexOutOfBoundsException.class, () ->
            CheckKit.checkInBounds(0L, 1, 0));
        assertThrows(IndexOutOfBoundsException.class, () ->
            CheckKit.checkInBounds(1L, 0, 1));
        // long range
        testInBoundsLongRange();
    }

    private void testInBoundsLongRange() {
        CheckKit.checkInBounds(0L, 0, 0, 0);
        CheckKit.checkInBounds(0L, 0, 0, 1);
        CheckKit.checkInBounds(0L, 1, 0, 2);
        CheckKit.checkInBounds(1L, 1, 0, 2);
        CheckKit.checkInBounds(1L, 2, 0, 2);
        CheckKit.checkInBounds(1L, 2, 0, 3);
        assertThrows(IndexOutOfBoundsException.class, () ->
            CheckKit.checkInBounds(0L, 1, 0, 0));
        assertThrows(IndexOutOfBoundsException.class, () ->
            CheckKit.checkInBounds(0L, 1, 1, 1));
        assertThrows(IndexOutOfBoundsException.class, () ->
            CheckKit.checkInBounds(1L, 2, 2, 3));
        assertThrows(IndexOutOfBoundsException.class, () ->
            CheckKit.checkInBounds(2L, 1, 0, 3));
    }
}
