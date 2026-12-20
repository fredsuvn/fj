package tests.core.base.math;

import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import space.sunqian.fj.base.math.MathKit;

import java.util.function.Supplier;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class MathTest {

    @ParameterizedTest
    @MethodSource("maxCases")
    public void testMax(Supplier<Number> max, Number expected) {
        assertEquals(expected, max.get());
    }

    private static Stream<Arguments> maxCases() {
        return Stream.of(
            // int inputs
            Arguments.of((Supplier<Number>) () -> MathKit.max(3, 1, 2), 3),
            Arguments.of((Supplier<Number>) () -> MathKit.max(1, 3, 2), 3),
            Arguments.of((Supplier<Number>) () -> MathKit.max(1, 2, 3), 3),
            Arguments.of((Supplier<Number>) () -> MathKit.max(1, 2, 2), 2),
            Arguments.of((Supplier<Number>) () -> MathKit.max(2, 1, 2), 2),
            Arguments.of((Supplier<Number>) () -> MathKit.max(2, 2, 1), 2),
            Arguments.of(
                (Supplier<Number>) () -> MathKit.max(
                    Integer.MAX_VALUE, Integer.MIN_VALUE, 0
                ),
                Integer.MAX_VALUE
            ),
            Arguments.of(
                (Supplier<Number>) () -> MathKit.max(
                    Integer.MIN_VALUE, Integer.MAX_VALUE, 0
                ),
                Integer.MAX_VALUE
            ),
            Arguments.of(
                (Supplier<Number>) () -> MathKit.max(
                    Integer.MIN_VALUE, 0, Integer.MAX_VALUE
                ),
                Integer.MAX_VALUE
            ),
            Arguments.of(
                (Supplier<Number>) () -> MathKit.max(
                    Integer.MIN_VALUE, Integer.MIN_VALUE, Integer.MIN_VALUE
                ),
                Integer.MIN_VALUE
            ),

            // long inputs
            Arguments.of((Supplier<Number>) () -> MathKit.max(3L, 1L, 2L), 3L),
            Arguments.of((Supplier<Number>) () -> MathKit.max(1L, 3L, 2L), 3L),
            Arguments.of((Supplier<Number>) () -> MathKit.max(1L, 2L, 3L), 3L),
            Arguments.of((Supplier<Number>) () -> MathKit.max(1L, 2L, 2L), 2L),
            Arguments.of((Supplier<Number>) () -> MathKit.max(2L, 1L, 2L), 2L),
            Arguments.of((Supplier<Number>) () -> MathKit.max(2L, 2L, 1L), 2L),
            Arguments.of(
                (Supplier<Number>) () -> MathKit.max(
                    Long.MAX_VALUE, Long.MIN_VALUE, 0L
                ),
                Long.MAX_VALUE
            ),
            Arguments.of(
                (Supplier<Number>) () -> MathKit.max(
                    Long.MIN_VALUE, Long.MAX_VALUE, 0L
                ),
                Long.MAX_VALUE
            ),
            Arguments.of(
                (Supplier<Number>) () -> MathKit.max(
                    Long.MIN_VALUE, 0L, Long.MAX_VALUE
                ),
                Long.MAX_VALUE
            ),
            Arguments.of(
                (Supplier<Number>) () -> MathKit.max(
                    Long.MIN_VALUE, Long.MIN_VALUE, Long.MIN_VALUE
                ),
                Long.MIN_VALUE
            )
        );
    }

    @ParameterizedTest
    @MethodSource("minCases")
    public void testMin(Supplier<Number> min, Number expected) {
        assertEquals(expected, min.get());
    }

    private static Stream<Arguments> minCases() {
        return Stream.of(
            // int inputs
            Arguments.of((Supplier<Number>) () -> MathKit.min(1, 2, 3), 1),
            Arguments.of((Supplier<Number>) () -> MathKit.min(2, 1, 3), 1),
            Arguments.of((Supplier<Number>) () -> MathKit.min(2, 3, 1), 1),
            Arguments.of((Supplier<Number>) () -> MathKit.min(2, 2, 3), 2),
            Arguments.of((Supplier<Number>) () -> MathKit.min(2, 3, 2), 2),
            Arguments.of((Supplier<Number>) () -> MathKit.min(3, 2, 2), 2),
            Arguments.of(
                (Supplier<Number>) () -> MathKit.min(
                    Integer.MIN_VALUE, Integer.MAX_VALUE, 0
                ),
                Integer.MIN_VALUE
            ),
            Arguments.of(
                (Supplier<Number>) () -> MathKit.min(
                    Integer.MAX_VALUE, Integer.MIN_VALUE, 0
                ),
                Integer.MIN_VALUE
            ),
            Arguments.of(
                (Supplier<Number>) () -> MathKit.min(
                    Integer.MAX_VALUE, 0, Integer.MIN_VALUE
                ),
                Integer.MIN_VALUE
            ),
            Arguments.of(
                (Supplier<Number>) () -> MathKit.min(
                    Integer.MAX_VALUE, Integer.MAX_VALUE, Integer.MAX_VALUE
                ),
                Integer.MAX_VALUE
            ),

            // long inputs
            Arguments.of((Supplier<Number>) () -> MathKit.min(1L, 2L, 3L), 1L),
            Arguments.of((Supplier<Number>) () -> MathKit.min(2L, 1L, 3L), 1L),
            Arguments.of((Supplier<Number>) () -> MathKit.min(2L, 3L, 1L), 1L),
            Arguments.of((Supplier<Number>) () -> MathKit.min(2L, 2L, 3L), 2L),
            Arguments.of((Supplier<Number>) () -> MathKit.min(2L, 3L, 2L), 2L),
            Arguments.of((Supplier<Number>) () -> MathKit.min(3L, 2L, 2L), 2L),
            Arguments.of(
                (Supplier<Number>) () -> MathKit.min(
                    Long.MIN_VALUE, Long.MAX_VALUE, 0L
                ),
                Long.MIN_VALUE
            ),
            Arguments.of(
                (Supplier<Number>) () -> MathKit.min(
                    Long.MAX_VALUE, Long.MIN_VALUE, 0L
                ),
                Long.MIN_VALUE
            ),
            Arguments.of(
                (Supplier<Number>) () -> MathKit.min(
                    Long.MAX_VALUE, 0L, Long.MIN_VALUE
                ),
                Long.MIN_VALUE
            ),
            Arguments.of(
                (Supplier<Number>) () -> MathKit.min(
                    Long.MAX_VALUE, Long.MAX_VALUE, Long.MAX_VALUE
                ),
                Long.MAX_VALUE
            )
        );
    }

    @ParameterizedTest
    @MethodSource("safeIntCases")
    public void testSafeInt(long value, int expected) {
        assertEquals(expected, MathKit.safeInt(value));
    }

    private static Stream<Arguments> safeIntCases() {
        return Stream.of(
            // normal values
            Arguments.of(0L, 0),
            Arguments.of(1L, 1),
            Arguments.of(-1L, -1),

            // int boundaries
            Arguments.of((long) Integer.MAX_VALUE, Integer.MAX_VALUE),
            Arguments.of((long) Integer.MIN_VALUE, Integer.MIN_VALUE),

            // values just outside the int range
            Arguments.of(Integer.MAX_VALUE + 1L, Integer.MAX_VALUE),
            Arguments.of(Integer.MIN_VALUE - 1L, Integer.MIN_VALUE),

            // long boundaries
            Arguments.of(Long.MAX_VALUE, Integer.MAX_VALUE),
            Arguments.of(Long.MIN_VALUE, Integer.MIN_VALUE)
        );
    }

    @ParameterizedTest
    @MethodSource("portionCountCases")
    public void testPortionCount(Supplier<Number> portionCount, Number expected) {
        assertEquals(expected, portionCount.get());
    }

    private static Stream<Arguments> portionCountCases() {
        return Stream.of(
            // int inputs
            Arguments.of((Supplier<Number>) () -> MathKit.portionCount(0, 1), 0),
            Arguments.of((Supplier<Number>) () -> MathKit.portionCount(0, Integer.MAX_VALUE), 0),
            Arguments.of((Supplier<Number>) () -> MathKit.portionCount(1, 2), 1),
            Arguments.of((Supplier<Number>) () -> MathKit.portionCount(4, 2), 2),
            Arguments.of((Supplier<Number>) () -> MathKit.portionCount(5, 2), 3),
            Arguments.of((Supplier<Number>) () -> MathKit.portionCount(6, 2), 3),
            Arguments.of((Supplier<Number>) () -> MathKit.portionCount(7, 2), 4),
            Arguments.of((Supplier<Number>) () -> MathKit.portionCount(7, 3), 3),
            Arguments.of((Supplier<Number>) () -> MathKit.portionCount(100, 1), 100),
            Arguments.of((Supplier<Number>) () -> MathKit.portionCount(100, 7), 15),
            Arguments.of(
                (Supplier<Number>) () -> MathKit.portionCount(
                    Integer.MAX_VALUE, Integer.MAX_VALUE
                ),
                1
            ),
            Arguments.of(
                (Supplier<Number>) () -> MathKit.portionCount(
                    Integer.MAX_VALUE, Integer.MAX_VALUE - 1
                ),
                2
            ),
            Arguments.of(
                (Supplier<Number>) () -> MathKit.portionCount(Integer.MAX_VALUE, 1),
                Integer.MAX_VALUE
            ),
            Arguments.of(
                (Supplier<Number>) () -> MathKit.portionCount(Integer.MAX_VALUE, 2),
                Integer.MAX_VALUE / 2 + 1
            ),
            Arguments.of(
                (Supplier<Number>) () -> MathKit.portionCount(Integer.MAX_VALUE, 3),
                Integer.MAX_VALUE / 3 + 1
            ),

            // long inputs
            Arguments.of((Supplier<Number>) () -> MathKit.portionCount(0L, 1L), 0L),
            Arguments.of((Supplier<Number>) () -> MathKit.portionCount(0L, Long.MAX_VALUE), 0L),
            Arguments.of((Supplier<Number>) () -> MathKit.portionCount(1L, 2L), 1L),
            Arguments.of((Supplier<Number>) () -> MathKit.portionCount(4L, 2L), 2L),
            Arguments.of((Supplier<Number>) () -> MathKit.portionCount(5L, 2L), 3L),
            Arguments.of((Supplier<Number>) () -> MathKit.portionCount(6L, 2L), 3L),
            Arguments.of((Supplier<Number>) () -> MathKit.portionCount(7L, 2L), 4L),
            Arguments.of((Supplier<Number>) () -> MathKit.portionCount(7L, 3L), 3L),
            Arguments.of((Supplier<Number>) () -> MathKit.portionCount(100L, 1L), 100L),
            Arguments.of((Supplier<Number>) () -> MathKit.portionCount(100L, 7L), 15L),
            Arguments.of(
                (Supplier<Number>) () -> MathKit.portionCount(
                    Long.MAX_VALUE, Long.MAX_VALUE
                ),
                1L
            ),
            Arguments.of(
                (Supplier<Number>) () -> MathKit.portionCount(
                    Long.MAX_VALUE, Long.MAX_VALUE - 1L
                ),
                2L
            ),
            Arguments.of(
                (Supplier<Number>) () -> MathKit.portionCount(Long.MAX_VALUE, 1L),
                Long.MAX_VALUE
            ),
            Arguments.of(
                (Supplier<Number>) () -> MathKit.portionCount(Long.MAX_VALUE, 2L),
                Long.MAX_VALUE / 2 + 1L
            ),
            Arguments.of(
                (Supplier<Number>) () -> MathKit.portionCount(Long.MAX_VALUE, 3L),
                Long.MAX_VALUE / 3 + 1L
            )
        );
    }

    @ParameterizedTest
    @MethodSource("invalidPortionCounts")
    public void testPortionCountRejectsInvalidArguments(Executable portionCount) {
        assertThrows(IllegalArgumentException.class, portionCount);
    }

    private static Stream<Executable> invalidPortionCounts() {
        return Stream.of(
            () -> MathKit.portionCount(-1, 2),
            () -> MathKit.portionCount(Integer.MIN_VALUE, 2),
            () -> MathKit.portionCount(1, 0),
            () -> MathKit.portionCount(0, 0),
            () -> MathKit.portionCount(1, -1),
            () -> MathKit.portionCount(-1L, 2L),
            () -> MathKit.portionCount(Long.MIN_VALUE, 2L),
            () -> MathKit.portionCount(1L, 0L),
            () -> MathKit.portionCount(0L, 0L),
            () -> MathKit.portionCount(1L, -1L)
        );
    }

    @ParameterizedTest
    @MethodSource("clampCases")
    public void testClamp(Supplier<Number> clamp, Number expected) {
        assertEquals(expected, clamp.get());
    }

    private static Stream<Arguments> clampCases() {
        float floatStart = 6.5f;
        float floatEnd = 6.8f;
        float floatUpper = Math.nextDown(floatEnd);
        double doubleStart = 6.5;
        double doubleEnd = 6.8;
        double doubleFine = Math.nextUp(6.6);
        double doubleUpper = Math.nextDown(doubleEnd);
        double doubleLower = Math.nextDown(doubleUpper);
        return Stream.of(
            // int inputs
            Arguments.of((Supplier<Number>) () -> MathKit.clamp(1, 0, 3), 1),
            Arguments.of((Supplier<Number>) () -> MathKit.clamp(-1, -3, 3), -1),
            Arguments.of((Supplier<Number>) () -> MathKit.clamp(0, 0, 3), 0),
            Arguments.of((Supplier<Number>) () -> MathKit.clamp(-3, 0, 3), 0),
            Arguments.of((Supplier<Number>) () -> MathKit.clamp(3, 0, 3), 2),
            Arguments.of((Supplier<Number>) () -> MathKit.clamp(4, 0, 3), 2),
            Arguments.of(
                (Supplier<Number>) () -> MathKit.clamp(
                    Integer.MIN_VALUE, Integer.MIN_VALUE, Integer.MIN_VALUE + 1
                ),
                Integer.MIN_VALUE
            ),
            Arguments.of(
                (Supplier<Number>) () -> MathKit.clamp(
                    Integer.MIN_VALUE + 1, Integer.MIN_VALUE, Integer.MIN_VALUE + 1
                ),
                Integer.MIN_VALUE
            ),
            Arguments.of(
                (Supplier<Number>) () -> MathKit.clamp(
                    Integer.MAX_VALUE, Integer.MIN_VALUE, Integer.MAX_VALUE
                ),
                Integer.MAX_VALUE - 1
            ),
            Arguments.of(
                (Supplier<Number>) () -> MathKit.clamp(
                    Integer.MAX_VALUE, Integer.MAX_VALUE - 1, Integer.MAX_VALUE
                ),
                Integer.MAX_VALUE - 1
            ),

            // long inputs
            Arguments.of((Supplier<Number>) () -> MathKit.clamp(1L, 0L, 3L), 1L),
            Arguments.of((Supplier<Number>) () -> MathKit.clamp(-1L, -3L, 3L), -1L),
            Arguments.of((Supplier<Number>) () -> MathKit.clamp(0L, 0L, 3L), 0L),
            Arguments.of((Supplier<Number>) () -> MathKit.clamp(-3L, 0L, 3L), 0L),
            Arguments.of((Supplier<Number>) () -> MathKit.clamp(3L, 0L, 3L), 2L),
            Arguments.of((Supplier<Number>) () -> MathKit.clamp(4L, 0L, 3L), 2L),
            Arguments.of(
                (Supplier<Number>) () -> MathKit.clamp(
                    Long.MIN_VALUE, Long.MIN_VALUE, Long.MIN_VALUE + 1L
                ),
                Long.MIN_VALUE
            ),
            Arguments.of(
                (Supplier<Number>) () -> MathKit.clamp(
                    Long.MIN_VALUE + 1L, Long.MIN_VALUE, Long.MIN_VALUE + 1L
                ),
                Long.MIN_VALUE
            ),
            Arguments.of(
                (Supplier<Number>) () -> MathKit.clamp(
                    Long.MAX_VALUE, Long.MIN_VALUE, Long.MAX_VALUE
                ),
                Long.MAX_VALUE - 1L
            ),
            Arguments.of(
                (Supplier<Number>) () -> MathKit.clamp(
                    Long.MAX_VALUE, Long.MAX_VALUE - 1L, Long.MAX_VALUE
                ),
                Long.MAX_VALUE - 1L
            ),

            // float inputs
            Arguments.of((Supplier<Number>) () -> MathKit.clamp(6.6f, floatStart, floatEnd), 6.6f),
            Arguments.of((Supplier<Number>) () -> MathKit.clamp(6.6f, 6.6f, floatEnd), 6.6f),
            Arguments.of((Supplier<Number>) () -> MathKit.clamp(6.4f, 6.6f, floatEnd), 6.6f),
            Arguments.of((Supplier<Number>) () -> MathKit.clamp(floatEnd, 6.7f, floatEnd), floatUpper),
            Arguments.of((Supplier<Number>) () -> MathKit.clamp(7.0f, 6.7f, floatEnd), floatUpper),
            Arguments.of(
                (Supplier<Number>) () -> MathKit.clamp(floatEnd, floatUpper, floatEnd),
                floatUpper
            ),
            Arguments.of(
                (Supplier<Number>) () -> MathKit.clamp(floatUpper, floatUpper, floatEnd),
                floatUpper
            ),

            // double inputs
            Arguments.of(
                (Supplier<Number>) () -> MathKit.clamp(6.6, doubleStart, doubleEnd),
                6.6
            ),
            Arguments.of(
                (Supplier<Number>) () -> MathKit.clamp(doubleFine, doubleStart, doubleEnd),
                doubleFine
            ),
            Arguments.of((Supplier<Number>) () -> MathKit.clamp(6.6, 6.6, doubleEnd), 6.6),
            Arguments.of((Supplier<Number>) () -> MathKit.clamp(6.4, 6.6, doubleEnd), 6.6),
            Arguments.of(
                (Supplier<Number>) () -> MathKit.clamp(doubleEnd, 6.7, doubleEnd),
                doubleUpper
            ),
            Arguments.of(
                (Supplier<Number>) () -> MathKit.clamp(7.0, 6.7, doubleEnd),
                doubleUpper
            ),
            Arguments.of(
                (Supplier<Number>) () -> MathKit.clamp(doubleEnd, doubleUpper, doubleEnd),
                doubleUpper
            ),
            Arguments.of(
                (Supplier<Number>) () -> MathKit.clamp(doubleEnd, doubleLower, doubleEnd),
                doubleUpper
            )
        );
    }

    @ParameterizedTest
    @MethodSource("invalidClamps")
    public void testClampRejectsInvalidArguments(Executable clamp) {
        assertThrows(IllegalArgumentException.class, clamp);
    }

    private static Stream<Executable> invalidClamps() {
        return Stream.of(
            () -> MathKit.clamp(0, 0, 0),
            () -> MathKit.clamp(0, 2, 1),
            () -> MathKit.clamp(0, Integer.MAX_VALUE, Integer.MIN_VALUE),
            () -> MathKit.clamp(0L, 0L, 0L),
            () -> MathKit.clamp(0L, 2L, 1L),
            () -> MathKit.clamp(0L, Long.MAX_VALUE, Long.MIN_VALUE),
            () -> MathKit.clamp(0.0f, 1.0f, 1.0f),
            () -> MathKit.clamp(0.0f, 2.0f, 1.0f),
            () -> MathKit.clamp(0.0f, Float.NaN, 1.0f),
            () -> MathKit.clamp(0.0f, 0.0f, Float.NaN),
            () -> MathKit.clamp(Float.NaN, 0.0f, 1.0f),
            () -> MathKit.clamp(0.0, 1.0, 1.0),
            () -> MathKit.clamp(0.0, 2.0, 1.0),
            () -> MathKit.clamp(0.0, Double.NaN, 1.0),
            () -> MathKit.clamp(0.0, 0.0, Double.NaN),
            () -> MathKit.clamp(Double.NaN, 0.0, 1.0)
        );
    }
}
