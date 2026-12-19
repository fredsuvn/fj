package tests.core.base.math;

import org.junit.jupiter.api.Test;
import space.sunqian.fj.base.math.MathKit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class MathTest {

    @Test
    public void testMax() {
        {
            // int inputs
            {
                // maximum in each argument position
                assertEquals(3, MathKit.max(3, 1, 2));
                assertEquals(3, MathKit.max(1, 3, 2));
                assertEquals(3, MathKit.max(1, 2, 3));
            }
            {
                // equal maxima
                assertEquals(2, MathKit.max(1, 2, 2));
                assertEquals(2, MathKit.max(2, 1, 2));
                assertEquals(2, MathKit.max(2, 2, 1));
            }
            {
                // int boundaries
                assertEquals(Integer.MAX_VALUE, MathKit.max(Integer.MAX_VALUE, Integer.MIN_VALUE, 0));
                assertEquals(Integer.MAX_VALUE, MathKit.max(Integer.MIN_VALUE, Integer.MAX_VALUE, 0));
                assertEquals(Integer.MAX_VALUE, MathKit.max(Integer.MIN_VALUE, 0, Integer.MAX_VALUE));
                assertEquals(Integer.MIN_VALUE, MathKit.max(Integer.MIN_VALUE, Integer.MIN_VALUE, Integer.MIN_VALUE));
            }
        }
        {
            // long inputs
            {
                // maximum in each argument position
                assertEquals(3L, MathKit.max(3L, 1L, 2L));
                assertEquals(3L, MathKit.max(1L, 3L, 2L));
                assertEquals(3L, MathKit.max(1L, 2L, 3L));
            }
            {
                // equal maxima
                assertEquals(2L, MathKit.max(1L, 2L, 2L));
                assertEquals(2L, MathKit.max(2L, 1L, 2L));
                assertEquals(2L, MathKit.max(2L, 2L, 1L));
            }
            {
                // long boundaries
                assertEquals(Long.MAX_VALUE, MathKit.max(Long.MAX_VALUE, Long.MIN_VALUE, 0L));
                assertEquals(Long.MAX_VALUE, MathKit.max(Long.MIN_VALUE, Long.MAX_VALUE, 0L));
                assertEquals(Long.MAX_VALUE, MathKit.max(Long.MIN_VALUE, 0L, Long.MAX_VALUE));
                assertEquals(Long.MIN_VALUE, MathKit.max(Long.MIN_VALUE, Long.MIN_VALUE, Long.MIN_VALUE));
            }
        }
    }

    @Test
    public void testMin() {
        {
            // int inputs
            {
                // minimum in each argument position
                assertEquals(1, MathKit.min(1, 2, 3));
                assertEquals(1, MathKit.min(2, 1, 3));
                assertEquals(1, MathKit.min(2, 3, 1));
            }
            {
                // equal minima
                assertEquals(2, MathKit.min(2, 2, 3));
                assertEquals(2, MathKit.min(2, 3, 2));
                assertEquals(2, MathKit.min(3, 2, 2));
            }
            {
                // int boundaries
                assertEquals(Integer.MIN_VALUE, MathKit.min(Integer.MIN_VALUE, Integer.MAX_VALUE, 0));
                assertEquals(Integer.MIN_VALUE, MathKit.min(Integer.MAX_VALUE, Integer.MIN_VALUE, 0));
                assertEquals(Integer.MIN_VALUE, MathKit.min(Integer.MAX_VALUE, 0, Integer.MIN_VALUE));
                assertEquals(Integer.MAX_VALUE, MathKit.min(Integer.MAX_VALUE, Integer.MAX_VALUE, Integer.MAX_VALUE));
            }
        }
        {
            // long inputs
            {
                // minimum in each argument position
                assertEquals(1L, MathKit.min(1L, 2L, 3L));
                assertEquals(1L, MathKit.min(2L, 1L, 3L));
                assertEquals(1L, MathKit.min(2L, 3L, 1L));
            }
            {
                // equal minima
                assertEquals(2L, MathKit.min(2L, 2L, 3L));
                assertEquals(2L, MathKit.min(2L, 3L, 2L));
                assertEquals(2L, MathKit.min(3L, 2L, 2L));
            }
            {
                // long boundaries
                assertEquals(Long.MIN_VALUE, MathKit.min(Long.MIN_VALUE, Long.MAX_VALUE, 0L));
                assertEquals(Long.MIN_VALUE, MathKit.min(Long.MAX_VALUE, Long.MIN_VALUE, 0L));
                assertEquals(Long.MIN_VALUE, MathKit.min(Long.MAX_VALUE, 0L, Long.MIN_VALUE));
                assertEquals(Long.MAX_VALUE, MathKit.min(Long.MAX_VALUE, Long.MAX_VALUE, Long.MAX_VALUE));
            }
        }
    }

    @Test
    public void testSafeInt() {
        // normal values
        assertEquals(0, MathKit.safeInt(0));
        assertEquals(1, MathKit.safeInt(1));
        assertEquals(-1, MathKit.safeInt(-1));

        // int boundaries
        assertEquals(Integer.MAX_VALUE, MathKit.safeInt(Integer.MAX_VALUE));
        assertEquals(Integer.MIN_VALUE, MathKit.safeInt(Integer.MIN_VALUE));

        // values just outside the int range
        assertEquals(Integer.MAX_VALUE, MathKit.safeInt(Integer.MAX_VALUE + 1L));
        assertEquals(Integer.MIN_VALUE, MathKit.safeInt(Integer.MIN_VALUE - 1L));

        // long boundaries
        assertEquals(Integer.MAX_VALUE, MathKit.safeInt(Long.MAX_VALUE));
        assertEquals(Integer.MIN_VALUE, MathKit.safeInt(Long.MIN_VALUE));
    }

    @Test
    public void testPortionCount() {
        {
            // int inputs
            assertEquals(0, MathKit.portionCount(0, 1));
            assertEquals(0, MathKit.portionCount(0, Integer.MAX_VALUE));
            assertEquals(1, MathKit.portionCount(1, 2));
            assertEquals(2, MathKit.portionCount(4, 2));
            assertEquals(3, MathKit.portionCount(5, 2));
            assertEquals(3, MathKit.portionCount(6, 2));
            assertEquals(4, MathKit.portionCount(7, 2));
            assertEquals(3, MathKit.portionCount(7, 3));
            assertEquals(100, MathKit.portionCount(100, 1));
            assertEquals(15, MathKit.portionCount(100, 7));
            assertEquals(1, MathKit.portionCount(Integer.MAX_VALUE, Integer.MAX_VALUE));
            assertEquals(2, MathKit.portionCount(Integer.MAX_VALUE, Integer.MAX_VALUE - 1));
            assertEquals(Integer.MAX_VALUE, MathKit.portionCount(Integer.MAX_VALUE, 1));
            assertEquals(Integer.MAX_VALUE / 2 + 1, MathKit.portionCount(Integer.MAX_VALUE, 2));
            assertEquals(Integer.MAX_VALUE / 3 + 1, MathKit.portionCount(Integer.MAX_VALUE, 3));
        }
        {
            // long inputs
            assertEquals(0L, MathKit.portionCount(0L, 1L));
            assertEquals(0L, MathKit.portionCount(0L, Long.MAX_VALUE));
            assertEquals(1L, MathKit.portionCount(1L, 2L));
            assertEquals(2L, MathKit.portionCount(4L, 2L));
            assertEquals(3L, MathKit.portionCount(5L, 2L));
            assertEquals(3L, MathKit.portionCount(6L, 2L));
            assertEquals(4L, MathKit.portionCount(7L, 2L));
            assertEquals(3L, MathKit.portionCount(7L, 3L));
            assertEquals(100L, MathKit.portionCount(100L, 1L));
            assertEquals(15L, MathKit.portionCount(100L, 7L));
            assertEquals(1L, MathKit.portionCount(Long.MAX_VALUE, Long.MAX_VALUE));
            assertEquals(2L, MathKit.portionCount(Long.MAX_VALUE, Long.MAX_VALUE - 1L));
            assertEquals(Long.MAX_VALUE, MathKit.portionCount(Long.MAX_VALUE, 1L));
            assertEquals(Long.MAX_VALUE / 2 + 1L, MathKit.portionCount(Long.MAX_VALUE, 2L));
            assertEquals(Long.MAX_VALUE / 3 + 1L, MathKit.portionCount(Long.MAX_VALUE, 3L));
        }
        // test portion count rejects with invalid arguments
        {
            // int inputs
            assertThrows(IllegalArgumentException.class, () -> MathKit.portionCount(-1, 2));
            assertThrows(IllegalArgumentException.class, () -> MathKit.portionCount(Integer.MIN_VALUE, 2));
            assertThrows(IllegalArgumentException.class, () -> MathKit.portionCount(1, 0));
            assertThrows(IllegalArgumentException.class, () -> MathKit.portionCount(0, 0));
            assertThrows(IllegalArgumentException.class, () -> MathKit.portionCount(1, -1));
        }
        {
            // long inputs
            assertThrows(IllegalArgumentException.class, () -> MathKit.portionCount(-1L, 2L));
            assertThrows(IllegalArgumentException.class, () -> MathKit.portionCount(Long.MIN_VALUE, 2L));
            assertThrows(IllegalArgumentException.class, () -> MathKit.portionCount(1L, 0L));
            assertThrows(IllegalArgumentException.class, () -> MathKit.portionCount(0L, 0L));
            assertThrows(IllegalArgumentException.class, () -> MathKit.portionCount(1L, -1L));
        }
    }

    @Test
    public void testClamp() {
        {
            // int inputs
            assertEquals(1, MathKit.clamp(1, 0, 3));
            assertEquals(-1, MathKit.clamp(-1, -3, 3));
            assertEquals(0, MathKit.clamp(0, 0, 3));
            assertEquals(0, MathKit.clamp(-3, 0, 3));
            assertEquals(2, MathKit.clamp(3, 0, 3));
            assertEquals(2, MathKit.clamp(4, 0, 3));

            // int boundaries
            assertEquals(
                Integer.MIN_VALUE,
                MathKit.clamp(Integer.MIN_VALUE, Integer.MIN_VALUE, Integer.MIN_VALUE + 1)
            );
            assertEquals(
                Integer.MIN_VALUE,
                MathKit.clamp(Integer.MIN_VALUE + 1, Integer.MIN_VALUE, Integer.MIN_VALUE + 1)
            );
            assertEquals(
                Integer.MAX_VALUE - 1,
                MathKit.clamp(Integer.MAX_VALUE, Integer.MIN_VALUE, Integer.MAX_VALUE)
            );
            assertEquals(
                Integer.MAX_VALUE - 1,
                MathKit.clamp(Integer.MAX_VALUE, Integer.MAX_VALUE - 1, Integer.MAX_VALUE)
            );
        }
        {
            // long inputs
            assertEquals(1L, MathKit.clamp(1L, 0L, 3L));
            assertEquals(-1L, MathKit.clamp(-1L, -3L, 3L));
            assertEquals(0L, MathKit.clamp(0L, 0L, 3L));
            assertEquals(0L, MathKit.clamp(-3L, 0L, 3L));
            assertEquals(2L, MathKit.clamp(3L, 0L, 3L));
            assertEquals(2L, MathKit.clamp(4L, 0L, 3L));

            // long boundaries
            assertEquals(
                Long.MIN_VALUE,
                MathKit.clamp(Long.MIN_VALUE, Long.MIN_VALUE, Long.MIN_VALUE + 1L)
            );
            assertEquals(
                Long.MIN_VALUE,
                MathKit.clamp(Long.MIN_VALUE + 1L, Long.MIN_VALUE, Long.MIN_VALUE + 1L)
            );
            assertEquals(
                Long.MAX_VALUE - 1L,
                MathKit.clamp(Long.MAX_VALUE, Long.MIN_VALUE, Long.MAX_VALUE)
            );
            assertEquals(
                Long.MAX_VALUE - 1L,
                MathKit.clamp(Long.MAX_VALUE, Long.MAX_VALUE - 1L, Long.MAX_VALUE)
            );
        }
        {
            // float inputs
            float start = 6.5f;
            float end = 6.8f;
            assertEquals(6.6f, MathKit.clamp(6.6f, start, end));
            assertEquals(6.6f, MathKit.clamp(6.6f, 6.6f, end));
            assertEquals(6.6f, MathKit.clamp(6.4f, 6.6f, end));
            assertEquals(Math.nextDown(end), MathKit.clamp(end, 6.7f, end));
            assertEquals(Math.nextDown(end), MathKit.clamp(7.0f, 6.7f, end));

            // adjacent float bounds
            float upper = Math.nextDown(end);
            assertEquals(upper, MathKit.clamp(end, upper, end));
            assertEquals(upper, MathKit.clamp(upper, upper, end));
        }
        {
            // double inputs
            double start = 6.5;
            double end = 6.8;
            double fine = Math.nextUp(6.6);
            assertEquals(6.6, MathKit.clamp(6.6, start, end));
            assertEquals(fine, MathKit.clamp(fine, start, end));
            assertEquals(6.6, MathKit.clamp(6.6, 6.6, end));
            assertEquals(6.6, MathKit.clamp(6.4, 6.6, end));
            assertEquals(Math.nextDown(end), MathKit.clamp(end, 6.7, end));
            assertEquals(Math.nextDown(end), MathKit.clamp(7.0, 6.7, end));

            // adjacent double bounds
            double upper = Math.nextDown(end);
            double lower = Math.nextDown(upper);
            assertEquals(upper, MathKit.clamp(end, upper, end));
            assertEquals(upper, MathKit.clamp(end, lower, end));
        }

        // test clamp rejects with invalid arguments
        {
            // int inputs
            assertThrows(IllegalArgumentException.class, () -> MathKit.clamp(0, 0, 0));
            assertThrows(IllegalArgumentException.class, () -> MathKit.clamp(0, 2, 1));
            assertThrows(IllegalArgumentException.class, () -> MathKit.clamp(0, Integer.MAX_VALUE, Integer.MIN_VALUE));
        }
        {
            // long inputs
            assertThrows(IllegalArgumentException.class, () -> MathKit.clamp(0L, 0L, 0L));
            assertThrows(IllegalArgumentException.class, () -> MathKit.clamp(0L, 2L, 1L));
            assertThrows(IllegalArgumentException.class, () -> MathKit.clamp(0L, Long.MAX_VALUE, Long.MIN_VALUE));
        }
        {
            // float inputs
            assertThrows(IllegalArgumentException.class, () -> MathKit.clamp(0.0f, 1.0f, 1.0f));
            assertThrows(IllegalArgumentException.class, () -> MathKit.clamp(0.0f, 2.0f, 1.0f));
            assertThrows(IllegalArgumentException.class, () -> MathKit.clamp(0.0f, Float.NaN, 1.0f));
            assertThrows(IllegalArgumentException.class, () -> MathKit.clamp(0.0f, 0.0f, Float.NaN));
            assertThrows(IllegalArgumentException.class, () -> MathKit.clamp(Float.NaN, 0.0f, 1.0f));
        }
        {
            // double inputs
            assertThrows(IllegalArgumentException.class, () -> MathKit.clamp(0.0, 1.0, 1.0));
            assertThrows(IllegalArgumentException.class, () -> MathKit.clamp(0.0, 2.0, 1.0));
            assertThrows(IllegalArgumentException.class, () -> MathKit.clamp(0.0, Double.NaN, 1.0));
            assertThrows(IllegalArgumentException.class, () -> MathKit.clamp(0.0, 0.0, Double.NaN));
            assertThrows(IllegalArgumentException.class, () -> MathKit.clamp(Double.NaN, 0.0, 1.0));
        }
    }
}
