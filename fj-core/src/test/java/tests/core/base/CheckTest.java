package tests.core.base;

import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import space.sunqian.fj.base.CheckKit;
import space.sunqian.fj.base.exception.UnreachableCodeException;

import java.util.NoSuchElementException;
import java.util.function.BooleanSupplier;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class CheckTest {

    @ParameterizedTest
    @MethodSource("validOffLens")
    public void testCheckOffLenAcceptsValidSlice(Executable check) {
        assertDoesNotThrow(check);
    }

    private static Stream<Executable> validOffLens() {
        return Stream.of(
            () -> CheckKit.checkOffLen(0, 0, 0),
            () -> CheckKit.checkOffLen(0, 0, 1),
            () -> CheckKit.checkOffLen(0, 1, 1),
            () -> CheckKit.checkOffLen(0, 1, 2),
            () -> CheckKit.checkOffLen(1, 2, 3),
            () -> CheckKit.checkOffLen(1, 2, 4),
            () -> CheckKit.checkOffLen(Integer.MAX_VALUE, 0, Integer.MAX_VALUE),
            () -> CheckKit.checkOffLen(0, Integer.MAX_VALUE, Integer.MAX_VALUE),
            () -> CheckKit.checkOffLen(Long.MAX_VALUE, 0, Long.MAX_VALUE),
            () -> CheckKit.checkOffLen(0, Long.MAX_VALUE, Long.MAX_VALUE)
        );
    }

    @ParameterizedTest
    @MethodSource("invalidOffLens")
    public void testCheckOffLenRejectsInvalidSlice(Executable check, String expectedMessage) {
        assertEquals(
            expectedMessage,
            assertThrows(IndexOutOfBoundsException.class, check).getMessage()
        );
    }

    private static Stream<Arguments> invalidOffLens() {
        return Stream.of(
            Arguments.of(
                (Executable) () -> CheckKit.checkOffLen(0L, 1L, 0L),
                "off=0, len=1, capacity=0"
            ),
            Arguments.of(
                (Executable) () -> CheckKit.checkOffLen(1L, 1L, 1L),
                "off=1, len=1, capacity=1"
            ),
            Arguments.of(
                (Executable) () -> CheckKit.checkOffLen(-1L, 1L, 1L),
                "off=-1, len=1, capacity=1"
            ),
            Arguments.of(
                (Executable) () -> CheckKit.checkOffLen(0L, -1L, 1L),
                "off=0, len=-1, capacity=1"
            ),
            Arguments.of(
                (Executable) () -> CheckKit.checkOffLen(0L, 0L, -1L),
                "off=0, len=0, capacity=-1"
            ),
            Arguments.of(
                (Executable) () -> CheckKit.checkOffLen(1L, Integer.MAX_VALUE, 1L),
                "off=1, len=2147483647, capacity=1"
            ),
            Arguments.of(
                (Executable) () -> CheckKit.checkOffLen(0L, 0L, Long.MIN_VALUE),
                "off=0, len=0, capacity=-9223372036854775808"
            ),
            Arguments.of(
                (Executable) () -> CheckKit.checkOffLen(1L, 0L, Long.MIN_VALUE),
                "off=1, len=0, capacity=-9223372036854775808"
            ),
            Arguments.of(
                (Executable) () -> CheckKit.checkOffLen(0L, Long.MAX_VALUE, 1L),
                "off=0, len=9223372036854775807, capacity=1"
            ),
            Arguments.of(
                (Executable) () -> CheckKit.checkOffLen(1, 1, 1),
                "off=1, len=1, capacity=1"
            )
        );
    }

    @ParameterizedTest
    @MethodSource("validStartEnds")
    public void testCheckStartEndAcceptsValidRange(Executable check) {
        assertDoesNotThrow(check);
    }

    private static Stream<Executable> validStartEnds() {
        return Stream.of(
            () -> CheckKit.checkStartEnd(0, 0, 0),
            () -> CheckKit.checkStartEnd(0, 0, 1),
            () -> CheckKit.checkStartEnd(0, 1, 1),
            () -> CheckKit.checkStartEnd(0, 1, 2),
            () -> CheckKit.checkStartEnd(1, 2, 2),
            () -> CheckKit.checkStartEnd(1, 2, 3),
            () -> CheckKit.checkStartEnd(
                Long.MAX_VALUE - 1, Long.MAX_VALUE - 1, Long.MAX_VALUE
            )
        );
    }

    @ParameterizedTest
    @MethodSource("invalidStartEnds")
    public void testCheckStartEndRejectsInvalidRange(Executable check, String expectedMessage) {
        assertEquals(
            expectedMessage,
            assertThrows(IndexOutOfBoundsException.class, check).getMessage()
        );
    }

    private static Stream<Arguments> invalidStartEnds() {
        return Stream.of(
            Arguments.of(
                (Executable) () -> CheckKit.checkStartEnd(0, 1, 0),
                "start=0, end=1, capacity=0"
            ),
            Arguments.of(
                (Executable) () -> CheckKit.checkStartEnd(0L, 1L, 0L),
                "start=0, end=1, capacity=0"
            ),
            Arguments.of(
                (Executable) () -> CheckKit.checkStartEnd(1L, 0L, 1L),
                "start=1, end=0, capacity=1"
            ),
            Arguments.of(
                (Executable) () -> CheckKit.checkStartEnd(-1L, 1L, 1L),
                "start=-1, end=1, capacity=1"
            ),
            Arguments.of(
                (Executable) () -> CheckKit.checkStartEnd(0L, -1L, 1L),
                "start=0, end=-1, capacity=1"
            ),
            Arguments.of(
                (Executable) () -> CheckKit.checkStartEnd(0L, 0L, -1L),
                "start=0, end=0, capacity=-1"
            )
        );
    }

    @ParameterizedTest
    @MethodSource("trueChecks")
    public void testBooleanChecksAcceptTrue(Executable check) {
        assertDoesNotThrow(check);
    }

    private static Stream<Executable> trueChecks() {
        return Stream.of(
            () -> CheckKit.checkArgument(true, "ok"),
            () -> CheckKit.checkState(true, "ok"),
            () -> CheckKit.checkSupported(true, "ok"),
            () -> CheckKit.checkElement(true, "ok"),
            () -> CheckKit.checkReachable(true, "ok")
        );
    }

    @ParameterizedTest
    @MethodSource("falseChecks")
    public void testBooleanChecksRejectFalse(
        Class<? extends Throwable> exceptionType, Executable check
    ) {
        assertEquals("bad", assertThrows(exceptionType, check).getMessage());
    }

    private static Stream<Arguments> falseChecks() {
        return Stream.of(
            Arguments.of(
                IllegalArgumentException.class,
                (Executable) () -> CheckKit.checkArgument(false, "bad")
            ),
            Arguments.of(
                IllegalStateException.class,
                (Executable) () -> CheckKit.checkState(false, "bad")
            ),
            Arguments.of(
                UnsupportedOperationException.class,
                (Executable) () -> CheckKit.checkSupported(false, "bad")
            ),
            Arguments.of(
                NoSuchElementException.class,
                (Executable) () -> CheckKit.checkElement(false, "bad")
            ),
            Arguments.of(
                UnreachableCodeException.class,
                (Executable) () -> CheckKit.checkReachable(false, "bad")
            )
        );
    }

    @ParameterizedTest
    @MethodSource("inBoundsCases")
    public void testIsInBounds(BooleanSupplier check, boolean expected) {
        assertEquals(expected, check.getAsBoolean());
    }

    private static Stream<Arguments> inBoundsCases() {
        return Stream.of(
            Arguments.of((BooleanSupplier) () -> CheckKit.isInBounds(0, 0, 1), true),
            Arguments.of((BooleanSupplier) () -> CheckKit.isInBounds(1, 0, 2), true),
            Arguments.of((BooleanSupplier) () -> CheckKit.isInBounds(1, 1, 2), true),
            Arguments.of((BooleanSupplier) () -> CheckKit.isInBounds(0, 0, 0), false),
            Arguments.of((BooleanSupplier) () -> CheckKit.isInBounds(1, 1, 1), false),
            Arguments.of((BooleanSupplier) () -> CheckKit.isInBounds(0, 1, 0), false),
            Arguments.of((BooleanSupplier) () -> CheckKit.isInBounds(1, 0, 1), false),
            Arguments.of((BooleanSupplier) () -> CheckKit.isInBounds(0L, 0L, 1L), true),
            Arguments.of((BooleanSupplier) () -> CheckKit.isInBounds(1L, 1L, 2L), true),
            Arguments.of(
                (BooleanSupplier) () -> CheckKit.isInBounds(
                    Long.MAX_VALUE - 1, Long.MAX_VALUE - 1, Long.MAX_VALUE
                ),
                true
            ),
            Arguments.of((BooleanSupplier) () -> CheckKit.isInBounds(0L, 0L, 0L), false),
            Arguments.of((BooleanSupplier) () -> CheckKit.isInBounds(1L, 1L, 1L), false),
            Arguments.of((BooleanSupplier) () -> CheckKit.isInBounds(0L, 1L, 2L), false),
            Arguments.of((BooleanSupplier) () -> CheckKit.isInBounds(0, 0, 0, 0), true),
            Arguments.of((BooleanSupplier) () -> CheckKit.isInBounds(0, 0, 0, 1), true),
            Arguments.of((BooleanSupplier) () -> CheckKit.isInBounds(1, 2, 0, 2), true),
            Arguments.of((BooleanSupplier) () -> CheckKit.isInBounds(1, 2, 0, 3), true),
            Arguments.of((BooleanSupplier) () -> CheckKit.isInBounds(0, 1, 0, 0), false),
            Arguments.of((BooleanSupplier) () -> CheckKit.isInBounds(0, 1, 1, 2), false),
            Arguments.of((BooleanSupplier) () -> CheckKit.isInBounds(2, 1, 0, 3), false),
            Arguments.of((BooleanSupplier) () -> CheckKit.isInBounds(0L, 0L, 0L, 0L), true),
            Arguments.of((BooleanSupplier) () -> CheckKit.isInBounds(1L, 2L, 0L, 2L), true),
            Arguments.of((BooleanSupplier) () -> CheckKit.isInBounds(0L, 1L, 0L, 0L), false),
            Arguments.of((BooleanSupplier) () -> CheckKit.isInBounds(0L, 1L, 1L, 2L), false),
            Arguments.of((BooleanSupplier) () -> CheckKit.isInBounds(2L, 1L, 0L, 3L), false)
        );
    }

    @ParameterizedTest
    @MethodSource("validInBounds")
    public void testCheckInBoundsAcceptsValidBounds(Executable check) {
        assertDoesNotThrow(check);
    }

    private static Stream<Executable> validInBounds() {
        return Stream.of(
            () -> CheckKit.checkInBounds(0, 0, 1),
            () -> CheckKit.checkInBounds(1, 0, 2),
            () -> CheckKit.checkInBounds(1, 1, 2),
            () -> CheckKit.checkInBounds(0L, 0L, 1L),
            () -> CheckKit.checkInBounds(1L, 1L, 2L),
            () -> CheckKit.checkInBounds(0, 0, 0, 0),
            () -> CheckKit.checkInBounds(0, 1, 0, 2),
            () -> CheckKit.checkInBounds(1, 2, 0, 2),
            () -> CheckKit.checkInBounds(1, 2, 0, 3),
            () -> CheckKit.checkInBounds(0L, 0L, 0L, 0L),
            () -> CheckKit.checkInBounds(1L, 2L, 0L, 2L)
        );
    }

    @ParameterizedTest
    @MethodSource("invalidInBounds")
    public void testCheckInBoundsRejectsInvalidBounds(Executable check, String expectedMessage) {
        assertEquals(
            expectedMessage,
            assertThrows(IndexOutOfBoundsException.class, check).getMessage()
        );
    }

    private static Stream<Arguments> invalidInBounds() {
        return Stream.of(
            Arguments.of(
                (Executable) () -> CheckKit.checkInBounds(0, 0, 0),
                "Out of bounds for 0 in [0, 0)."
            ),
            Arguments.of(
                (Executable) () -> CheckKit.checkInBounds(0L, 0L, 0L),
                "Out of bounds for 0 in [0, 0)."
            ),
            Arguments.of(
                (Executable) () -> CheckKit.checkInBounds(1L, 1L, 1L),
                "Out of bounds for 1 in [1, 1)."
            ),
            Arguments.of(
                (Executable) () -> CheckKit.checkInBounds(0L, 1L, 0L),
                "Out of bounds for 0 in [1, 0)."
            ),
            Arguments.of(
                (Executable) () -> CheckKit.checkInBounds(1L, 0L, 1L),
                "Out of bounds for 1 in [0, 1)."
            ),
            Arguments.of(
                (Executable) () -> CheckKit.checkInBounds(0, 1, 0, 0),
                "Out of bounds for [0, 1) in [0, 0)."
            ),
            Arguments.of(
                (Executable) () -> CheckKit.checkInBounds(0L, 1L, 0L, 0L),
                "Out of bounds for [0, 1) in [0, 0)."
            ),
            Arguments.of(
                (Executable) () -> CheckKit.checkInBounds(0L, 1L, 1L, 1L),
                "Out of bounds for [0, 1) in [1, 1)."
            ),
            Arguments.of(
                (Executable) () -> CheckKit.checkInBounds(1L, 2L, 2L, 3L),
                "Out of bounds for [1, 2) in [2, 3)."
            ),
            Arguments.of(
                (Executable) () -> CheckKit.checkInBounds(2L, 1L, 0L, 3L),
                "Out of bounds for [2, 1) in [0, 3)."
            )
        );
    }
}
