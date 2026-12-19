package tests.core.base.random;

import org.junit.jupiter.api.Test;
import space.sunqian.fj.base.random.Randomizer;

import java.nio.ByteBuffer;
import java.util.Random;
import java.util.function.DoubleSupplier;
import java.util.function.IntSupplier;
import java.util.function.LongSupplier;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class RandomizerTest {

    private static final long PATTERN_LONG = 0x0102030405060708L;

    @Test
    public void testOf() {
        {
            // a seeded randomizer matches a Random with the same seed
            Random expected = new Random(42L);
            Randomizer randomizer = Randomizer.of(42L);
            assertEquals(expected.nextLong(), randomizer.nextLong());
            assertEquals(expected.nextInt(), randomizer.nextInt());
            assertEquals(expected.nextFloat(), randomizer.nextFloat(), 0.0f);
            assertEquals(expected.nextDouble(), randomizer.nextDouble(), 0.0);
        }
        {
            // an existing Random supplies the values
            Random expected = new Random(7L);
            Randomizer randomizer = Randomizer.of(new Random(7L));
            assertEquals(expected.nextLong(), randomizer.nextLong());
            assertEquals(expected.nextInt(), randomizer.nextInt());
            assertEquals(expected.nextFloat(), randomizer.nextFloat(), 0.0f);
            assertEquals(expected.nextDouble(), randomizer.nextDouble(), 0.0);
        }
    }

    @Test
    public void testReset() {
        {
            // no-argument reset uses the next long
            Random expected = new Random(42L);
            long seed = expected.nextLong();
            expected.setSeed(seed);
            Randomizer randomizer = Randomizer.of(42L);
            randomizer.reset();
            assertEquals(expected.nextLong(), randomizer.nextLong());
        }
        {
            // long seed
            Randomizer randomizer = Randomizer.of();
            randomizer.reset(42L);
            Random expected = new Random(42L);
            assertEquals(expected.nextLong(), randomizer.nextLong());
            assertEquals(expected.nextDouble(), randomizer.nextDouble(), 0.0);
        }
        {
            // bytes use their last eight bytes
            Randomizer randomizer = Randomizer.of();
            {
                // nine bytes: only the last eight bytes are used, in big-endian order
                randomizer.reset(new byte[]{1, 2, 3, 4, 5, 6, 7, 8, 9});
                assertEquals(Randomizer.of(0x0203040506070809L).nextLong(), randomizer.nextLong());
            }
            {
                // fewer than eight bytes: the missing high-order bytes are zero
                randomizer.reset(new byte[]{1, 2});
                assertEquals(Randomizer.of(0x0102L).nextLong(), randomizer.nextLong());
            }
            {
                // an empty array is equivalent to the seed zero
                randomizer.reset(new byte[0]);
                assertEquals(Randomizer.of(0L).nextLong(), randomizer.nextLong());
            }
        }
    }

    @Test
    public void testThreadLocal() {
        Randomizer randomizer = Randomizer.threadLocal();
        randomizer.reset();
        randomizer.reset(1L);
        randomizer.reset(new byte[]{1, 2, 3});
        assertEquals(5, randomizer.nextInt(5, 5));
        assertEquals(5L, randomizer.nextLong(5L, 5L));
        assertEquals(2.5f, randomizer.nextFloat(2.5f, 2.5f), 0.0f);
        assertEquals(2.5, randomizer.nextDouble(2.5, 2.5), 0.0);
        for (int i = 0; i < 64; i++) {
            int intValue = randomizer.nextInt(-3, 4);
            long longValue = randomizer.nextLong(-3L, 4L);
            float floatValue = randomizer.nextFloat(-3.0f, 4.0f);
            double doubleValue = randomizer.nextDouble(-3.0, 4.0);
            assertTrue(intValue >= -3 && intValue < 4);
            assertTrue(longValue >= -3L && longValue < 4L);
            assertTrue(floatValue >= -3.0f && floatValue < 4.0f);
            assertTrue(doubleValue >= -3.0 && doubleValue < 4.0);
        }
    }

    @Test
    public void testSecure() {
        {
            // the default algorithm supports resets and ranges
            Randomizer randomizer = Randomizer.secure();
            randomizer.reset(1L);
            randomizer.reset(new byte[]{1, 2, 3});
            int value = randomizer.nextInt(0, 2);
            assertTrue(value >= 0 && value < 2);
        }
        {
            // an unknown algorithm is rejected
            assertThrows(UnsupportedOperationException.class, () -> Randomizer.secure(""));
        }
        {
            // supported algorithms and resets
            Randomizer randomizer = Randomizer.secure("SHA1PRNG");
            randomizer.reset(1L);
            randomizer.reset(new byte[]{1, 2, 3});
            int value = randomizer.nextInt(0, 2);
            assertTrue(value >= 0 && value < 2);
        }
    }

    @Test
    public void testRangeValidation() {
        {
            // equal bounds return the start value without drawing
            Randomizer randomizer = Randomizer.of(new Random() {

                @Override
                public int nextInt() {
                    throw new AssertionError("unexpected draw");
                }

                @Override
                public long nextLong() {
                    throw new AssertionError("unexpected draw");
                }

                @Override
                public float nextFloat() {
                    throw new AssertionError("unexpected draw");
                }

                @Override
                public double nextDouble() {
                    throw new AssertionError("unexpected draw");
                }

                @Override
                public void nextBytes(byte[] bytes) {
                    throw new AssertionError("unexpected draw");
                }
            });
            assertEquals(5, randomizer.nextInt(5, 5));
            assertEquals(5L, randomizer.nextLong(5L, 5L));
            assertEquals(2.5f, randomizer.nextFloat(2.5f, 2.5f), 0.0f);
            assertEquals(2.5, randomizer.nextDouble(2.5, 2.5), 0.0);
            assertEquals(5, randomizer.intSupplier(5, 5).getAsInt());
            assertEquals(5L, randomizer.longSupplier(5L, 5L).getAsLong());
            assertEquals(2.5, randomizer.doubleSupplier(2.5, 2.5).getAsDouble(), 0.0);
            assertArrayEquals(new int[]{5, 5, 5}, randomizer.ints(3, 5, 5).toArray());
            assertArrayEquals(new long[]{5L, 5L, 5L}, randomizer.longs(3, 5L, 5L).toArray());
            assertArrayEquals(new double[]{2.5, 2.5, 2.5}, randomizer.doubles(3, 2.5, 2.5).toArray(), 0.0);
        }
        {
            // invalid int and long ranges are rejected
            Randomizer randomizer = Randomizer.of(1L);
            assertThrows(IllegalArgumentException.class, () -> randomizer.nextInt(1, 0));
            assertThrows(IllegalArgumentException.class, () -> randomizer.intSupplier(1, 0));
            assertThrows(IllegalArgumentException.class, () -> randomizer.ints(1, 0));
            assertThrows(IllegalArgumentException.class, () -> randomizer.ints(1L, 1, 0));
            assertThrows(IllegalArgumentException.class, () -> randomizer.nextLong(1L, 0L));
            assertThrows(IllegalArgumentException.class, () -> randomizer.longSupplier(1L, 0L));
            assertThrows(IllegalArgumentException.class, () -> randomizer.longs(1L, 0L));
            assertThrows(IllegalArgumentException.class, () -> randomizer.longs(1L, 1L, 0L));
        }
        {
            // invalid float and double ranges are rejected
            Randomizer randomizer = Randomizer.of(1L);
            assertThrows(IllegalArgumentException.class, () -> randomizer.nextFloat(1.0f, 0.0f));
            assertThrows(IllegalArgumentException.class, () -> randomizer.nextDouble(1.0, 0.0));
            assertThrows(IllegalArgumentException.class, () -> randomizer.doubles(1.0, 0.0));
            assertThrows(IllegalArgumentException.class, () -> randomizer.doubles(1L, 1.0, 0.0));
            assertThrows(IllegalArgumentException.class, () -> randomizer.doubleSupplier(1.0, 0.0));
        }
        {
            // non-finite float bounds are rejected
            Randomizer randomizer = Randomizer.of(1L);
            assertThrows(IllegalArgumentException.class, () -> randomizer.nextFloat(Float.NaN, 1.0f));
            assertThrows(IllegalArgumentException.class, () -> randomizer.nextFloat(0.0f, Float.NaN));
            assertThrows(IllegalArgumentException.class, () -> randomizer.nextFloat(Float.NEGATIVE_INFINITY, 1.0f));
            assertThrows(IllegalArgumentException.class, () -> randomizer.nextFloat(0.0f, Float.POSITIVE_INFINITY));
            assertThrows(IllegalArgumentException.class, () -> randomizer.nextFloat(
                Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY
            ));
        }
        {
            // non-finite double bounds are rejected
            Randomizer randomizer = Randomizer.of(1L);
            assertThrows(IllegalArgumentException.class, () -> randomizer.nextDouble(Double.NaN, 1.0));
            assertThrows(IllegalArgumentException.class, () -> randomizer.nextDouble(0.0, Double.NaN));
            assertThrows(IllegalArgumentException.class, () -> randomizer.nextDouble(Double.NEGATIVE_INFINITY, 1.0));
            assertThrows(IllegalArgumentException.class, () -> randomizer.nextDouble(0.0, Double.POSITIVE_INFINITY));
            assertThrows(IllegalArgumentException.class, () -> randomizer.doubles(Double.NaN, 1.0));
            assertThrows(IllegalArgumentException.class, () -> randomizer.doubles(1L, 0.0, Double.POSITIVE_INFINITY));
            assertThrows(IllegalArgumentException.class,
                () -> randomizer.doubleSupplier(Double.NEGATIVE_INFINITY, 0.0));
            assertThrows(IllegalArgumentException.class, () -> randomizer.nextDouble(
                Double.POSITIVE_INFINITY, Double.POSITIVE_INFINITY
            ));
        }
        {
            // negative stream sizes are rejected
            Randomizer randomizer = Randomizer.of(4L);
            assertThrows(IllegalArgumentException.class, () -> randomizer.ints(-1));
            assertThrows(IllegalArgumentException.class, () -> randomizer.ints(-1, 0, 4));
            assertThrows(IllegalArgumentException.class, () -> randomizer.longs(-1));
            assertThrows(IllegalArgumentException.class, () -> randomizer.longs(-1, 0L, 4L));
            assertThrows(IllegalArgumentException.class, () -> randomizer.doubles(-1));
            assertThrows(IllegalArgumentException.class, () -> randomizer.doubles(-1, 0.0, 1.0));
        }
        {
            // invalid nextBytes bounds are rejected
            Randomizer randomizer = patternRandomizer();
            byte[] bytes = new byte[8];
            assertThrows(IndexOutOfBoundsException.class, () -> randomizer.nextBytes(bytes, -1, 1));
            assertThrows(IndexOutOfBoundsException.class, () -> randomizer.nextBytes(bytes, 0, -1));
            assertThrows(IndexOutOfBoundsException.class, () -> randomizer.nextBytes(bytes, 5, 4));
            assertThrows(IndexOutOfBoundsException.class, () -> randomizer.nextBytes(bytes, Integer.MAX_VALUE, 1));
            assertThrows(IndexOutOfBoundsException.class, () -> randomizer.nextBytes(bytes, 1, Integer.MAX_VALUE));
        }
    }

    @Test
    public void testSupplierViews() {
        {
            // nextBoolean uses the sign of the next int
            Randomizer randomizer = randomizerReturningInts(Integer.MIN_VALUE, -1, 0, 1, Integer.MAX_VALUE);
            assertTrue(randomizer.nextBoolean());
            assertTrue(randomizer.nextBoolean());
            assertFalse(randomizer.nextBoolean());
            assertFalse(randomizer.nextBoolean());
            assertFalse(randomizer.nextBoolean());
        }
        {
            // getAs methods return the next value
            Randomizer expected = Randomizer.of(42L);
            Randomizer randomizer = Randomizer.of(42L);
            assertEquals(expected.nextInt(), randomizer.getAsInt());
            assertEquals(expected.nextLong(), randomizer.getAsLong());
            assertEquals(expected.nextDouble(), randomizer.getAsDouble(), 0.0);
        }
    }

    @Test
    public void testBoundedFloating() {
        {
            // full finite float range
            Randomizer randomizer = randomizerReturningFloats(0.0f, 0.25f, 0.5f, 0.75f);
            float[] values = new float[4];
            for (int i = 0; i < values.length; i++) {
                float value = randomizer.nextFloat(-Float.MAX_VALUE, Float.MAX_VALUE);
                assertTrue(value >= -Float.MAX_VALUE && value < Float.MAX_VALUE);
                values[i] = value;
            }
            assertTrue(values[0] < 0.0f);
            assertTrue(values[1] < 0.0f);
            assertEquals(0.0f, values[2], 0.0f);
            assertTrue(values[3] > 0.0f);
        }
        {
            // full finite double range
            Randomizer randomizer = randomizerReturningDoubles(0.0, 0.25, 0.5, 0.75);
            double[] values = new double[4];
            for (int i = 0; i < values.length; i++) {
                double value = randomizer.nextDouble(-Double.MAX_VALUE, Double.MAX_VALUE);
                assertTrue(value >= -Double.MAX_VALUE && value < Double.MAX_VALUE);
                values[i] = value;
            }
            assertTrue(values[0] < 0.0);
            assertTrue(values[1] < 0.0);
            assertEquals(0.0, values[2], 0.0);
            assertTrue(values[3] > 0.0);
        }
        {
            // float results are clamped into the range
            Randomizer high = randomizerReturningFloats(1.0f);
            assertEquals(Math.nextDown(1.0f), high.nextFloat(0.0f, 1.0f), 0.0f);
            Randomizer low = randomizerReturningFloats(-1.0f);
            assertEquals(0.0f, low.nextFloat(0.0f, 1.0f), 0.0f);
        }
        {
            // double results are clamped into the range
            Randomizer high = randomizerReturningDoubles(1.0);
            assertEquals(Math.nextDown(1.0), high.nextDouble(0.0, 1.0), 0.0);
            Randomizer low = randomizerReturningDoubles(-1.0);
            assertEquals(0.0, low.nextDouble(0.0, 1.0), 0.0);
        }
        {
            // bounded double streams and suppliers support the full finite range
            double[] streamValues = randomizerReturningDoubles(0.0, 0.25, 0.5, 0.75)
                .doubles(-Double.MAX_VALUE, Double.MAX_VALUE)
                .limit(4)
                .toArray();
            assertEquals(4, streamValues.length);
            for (double value : streamValues) {
                assertTrue(value >= -Double.MAX_VALUE && value < Double.MAX_VALUE);
            }
            assertTrue(streamValues[1] < 0.0);
            assertTrue(streamValues[3] > 0.0);

            double[] sizedValues = randomizerReturningDoubles(0.0, 0.25, 0.5, 0.75)
                .doubles(4, -Double.MAX_VALUE, Double.MAX_VALUE)
                .toArray();
            assertEquals(4, sizedValues.length);
            for (double value : sizedValues) {
                assertTrue(value >= -Double.MAX_VALUE && value < Double.MAX_VALUE);
            }
            assertTrue(sizedValues[1] < 0.0);
            assertTrue(sizedValues[3] > 0.0);

            DoubleSupplier supplier = randomizerReturningDoubles(0.0, 0.25, 0.5, 0.75)
                .doubleSupplier(-Double.MAX_VALUE, Double.MAX_VALUE);
            assertTrue(supplier.getAsDouble() < 0.0);
            assertTrue(supplier.getAsDouble() < 0.0);
            assertEquals(0.0, supplier.getAsDouble(), 0.0);
            assertTrue(supplier.getAsDouble() > 0.0);
        }
    }

    @Test
    public void testBoundedIntAndLongExtremeRanges() {
        Randomizer randomizer = Randomizer.of(5L);
        assertEquals(Integer.MIN_VALUE, randomizer.nextInt(Integer.MIN_VALUE, Integer.MIN_VALUE + 1));
        assertEquals(Integer.MAX_VALUE - 1, randomizer.nextInt(Integer.MAX_VALUE - 1, Integer.MAX_VALUE));
        assertEquals(Long.MIN_VALUE, randomizer.nextLong(Long.MIN_VALUE, Long.MIN_VALUE + 1));
        assertEquals(Long.MAX_VALUE - 1, randomizer.nextLong(Long.MAX_VALUE - 1, Long.MAX_VALUE));
        for (int i = 0; i < 32; i++) {
            int intValue = randomizer.nextInt(Integer.MIN_VALUE, Integer.MAX_VALUE);
            long longValue = randomizer.nextLong(Long.MIN_VALUE, Long.MAX_VALUE);
            assertTrue(intValue < Integer.MAX_VALUE);
            assertTrue(longValue < Long.MAX_VALUE);
        }
    }

    @Test
    public void testStreamsAndSuppliers() {
        {
            // int streams and suppliers respect the range
            Randomizer randomizer = Randomizer.of(1L);
            assertEquals(4, randomizer.ints().limit(4).count());
            assertEquals(4, randomizer.ints(4).count());
            for (int value : randomizer.ints(-3, 4).limit(8).toArray()) {
                assertTrue(value >= -3 && value < 4);
            }
            int[] sized = randomizer.ints(8, -3, 4).toArray();
            assertEquals(8, sized.length);
            for (int value : sized) {
                assertTrue(value >= -3 && value < 4);
            }
            IntSupplier unbounded = randomizer.intSupplier();
            IntSupplier bounded = randomizer.intSupplier(-3, 4);
            unbounded.getAsInt();
            for (int i = 0; i < 8; i++) {
                int value = bounded.getAsInt();
                assertTrue(value >= -3 && value < 4);
            }
        }
        {
            // long streams and suppliers respect the range
            Randomizer randomizer = Randomizer.of(2L);
            assertEquals(4, randomizer.longs().limit(4).count());
            assertEquals(4, randomizer.longs(4).count());
            for (long value : randomizer.longs(-3L, 4L).limit(8).toArray()) {
                assertTrue(value >= -3L && value < 4L);
            }
            long[] sized = randomizer.longs(8, -3L, 4L).toArray();
            assertEquals(8, sized.length);
            for (long value : sized) {
                assertTrue(value >= -3L && value < 4L);
            }
            LongSupplier unbounded = randomizer.longSupplier();
            LongSupplier bounded = randomizer.longSupplier(-3L, 4L);
            unbounded.getAsLong();
            for (int i = 0; i < 8; i++) {
                long value = bounded.getAsLong();
                assertTrue(value >= -3L && value < 4L);
            }
        }
        {
            // double streams and suppliers respect the range
            Randomizer randomizer = Randomizer.of(3L);
            assertEquals(4, randomizer.doubles().limit(4).count());
            assertEquals(4, randomizer.doubles(4).count());
            for (double value : randomizer.doubles(1.5, 2.5).limit(8).toArray()) {
                assertTrue(value >= 1.5 && value < 2.5);
            }
            double[] sized = randomizer.doubles(8, 1.5, 2.5).toArray();
            assertEquals(8, sized.length);
            for (double value : sized) {
                assertTrue(value >= 1.5 && value < 2.5);
            }
            DoubleSupplier unbounded = randomizer.doubleSupplier();
            DoubleSupplier bounded = randomizer.doubleSupplier(1.5, 2.5);
            double unboundedValue = unbounded.getAsDouble();
            assertTrue(unboundedValue >= 0.0 && unboundedValue < 1.0);
            for (int i = 0; i < 8; i++) {
                double value = bounded.getAsDouble();
                assertTrue(value >= 1.5 && value < 2.5);
            }
        }
    }

    @Test
    public void testNextBytes() {
        {
            // creates an array of the requested length
            Randomizer randomizer = patternRandomizer();
            assertArrayEquals(new byte[]{8, 7, 6, 5}, randomizer.nextBytes(4));
            assertArrayEquals(new byte[0], randomizer.nextBytes(0));
            assertThrows(NegativeArraySizeException.class, () -> randomizer.nextBytes(-1));
        }
        {
            // fills an array or a partial array
            {
                // fills the whole array
                byte[] bytes = new byte[4];
                patternRandomizer().nextBytes(bytes);
                assertArrayEquals(new byte[]{8, 7, 6, 5}, bytes);
            }
            {
                // fills a partial range
                byte[] bytes = new byte[6];
                patternRandomizer().nextBytes(bytes, 1, 3);
                assertArrayEquals(new byte[]{0, 8, 7, 6, 0, 0}, bytes);
            }
            {
                // zero-length range
                byte[] bytes = new byte[4];
                patternRandomizer().nextBytes(bytes, 4, 0);
                assertArrayEquals(new byte[4], bytes);
            }
        }
        {
            // a partial range consumes full longs
            byte[] bytes = new byte[20];
            patternRandomizer().nextBytes(bytes, 2, 16);
            assertArrayEquals(
                new byte[]{0, 0, 8, 7, 6, 5, 4, 3, 2, 1, 8, 7, 6, 5, 4, 3, 2, 1, 0, 0},
                bytes
            );

            byte[] prefix = new byte[20];
            patternRandomizer().nextBytes(prefix, 0, 8);
            assertArrayEquals(
                new byte[]{8, 7, 6, 5, 4, 3, 2, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0},
                prefix
            );
        }
    }

    @Test
    public void testNextBytesBuffers() {
        {
            // fills a heap buffer
            ByteBuffer buffer = ByteBuffer.allocate(8);
            buffer.position(2);
            buffer.limit(6);
            patternRandomizer().nextBytes(buffer);
            assertEquals(6, buffer.position());
            assertEquals(0, buffer.remaining());
            assertEquals(6, buffer.limit());
            assertArrayEquals(new byte[]{0, 0, 8, 7, 6, 5, 0, 0}, buffer.array());
        }
        {
            // fills a sliced heap buffer
            ByteBuffer parent = ByteBuffer.allocate(10);
            parent.position(2);
            parent.limit(8);
            ByteBuffer slice = parent.slice();
            patternRandomizer().nextBytes(slice);
            assertEquals(2, parent.position());
            assertEquals(6, slice.position());
            assertEquals(0, slice.remaining());
            assertEquals(6, slice.limit());
            assertArrayEquals(new byte[]{0, 0, 8, 7, 6, 5, 4, 3, 0, 0}, parent.array());
        }
        {
            // fills a direct buffer
            ByteBuffer buffer = ByteBuffer.allocateDirect(4);
            patternRandomizer().nextBytes(buffer);
            assertEquals(4, buffer.position());
            assertEquals(0, buffer.remaining());
            assertEquals(4, buffer.limit());
            ByteBuffer read = buffer.duplicate();
            read.flip();
            byte[] actual = new byte[read.remaining()];
            read.get(actual);
            assertArrayEquals(new byte[]{8, 7, 6, 5}, actual);
        }
        {
            // ignores an empty buffer
            ByteBuffer heap = ByteBuffer.allocate(0);
            patternRandomizer().nextBytes(heap);
            assertEquals(0, heap.position());
            assertEquals(0, heap.remaining());
            ByteBuffer direct = ByteBuffer.allocateDirect(0);
            patternRandomizer().nextBytes(direct);
            assertEquals(0, direct.position());
            assertEquals(0, direct.remaining());
        }
    }

    @Test
    public void testSelection() {
        {
            // score boundaries select the matching weighted entry
            Supplier<String> picker = randomizer(0, 9, 10, 29, 30, 59, 60, 61)
                .<String>newPickerBuilder()
                .weight(10, "a")
                .weight(20, "b")
                .weight(30, "c")
                .build();
            assertEquals("a", picker.get());
            assertEquals("a", picker.get());
            assertEquals("b", picker.get());
            assertEquals("b", picker.get());
            assertEquals("c", picker.get());
            assertEquals("c", picker.get());
            assertEquals("a", picker.get());
            assertEquals("a", picker.get());
        }
        {
            // negative scores are mapped with floorMod
            Supplier<String> picker = randomizer(-1, -10, -60, Long.MIN_VALUE)
                .<String>newPickerBuilder()
                .weight(10, "a")
                .weight(20, "b")
                .weight(30, "c")
                .build();
            assertEquals("c", picker.get());
            assertEquals("c", picker.get());
            assertEquals("a", picker.get());
            assertEquals("c", picker.get());
        }
        {
            // only the selected supplier is called
            int[] calls = new int[2];
            Supplier<String> a = () -> {
                calls[0]++;
                return "a";
            };
            Supplier<String> b = () -> {
                calls[1]++;
                return "b";
            };
            Supplier<String> picker = randomizer(0, 10, 29, 30, 59)
                .<String>newPickerBuilder()
                .weight(10, a)
                .weight(20, b)
                .weight(30, "c")
                .build();
            assertEquals("a", picker.get());
            assertEquals("b", picker.get());
            assertEquals("b", picker.get());
            assertEquals("c", picker.get());
            assertEquals("c", picker.get());
            assertArrayEquals(new int[]{1, 2}, calls);
        }
        {
            // a zero-weight entry is never selected
            int[] calls = new int[1];
            Supplier<String> picker = randomizer(0, 9, 10, 19)
                .<String>newPickerBuilder()
                .weight(10, "a")
                .weight(0, () -> {
                    calls[0]++;
                    return "zero";
                })
                .weight(10, "b")
                .build();
            assertEquals("a", picker.get());
            assertEquals("a", picker.get());
            assertEquals("b", picker.get());
            assertEquals("b", picker.get());
            assertEquals(0, calls[0]);

            Supplier<String> leadingZero = randomizer(0, 9)
                .<String>newPickerBuilder()
                .weight(0, () -> {
                    calls[0]++;
                    return "zero";
                })
                .weight(10, "a")
                .build();
            assertEquals("a", leadingZero.get());
            assertEquals("a", leadingZero.get());
            assertEquals(0, calls[0]);
        }
        {
            // a supplier may return a subtype
            Supplier<CharSequence> picker = randomizer(0, 10)
                .<CharSequence>newPickerBuilder()
                .weight(10, "a")
                .weight(10, () -> new StringBuilder("b"))
                .build();
            assertEquals("a", picker.get());
            assertEquals("b", picker.get().toString());
        }
        {
            // the maximum total weight is accepted
            Supplier<String> picker = randomizer(
                0, Long.MAX_VALUE - 2, Long.MAX_VALUE - 1, Long.MAX_VALUE, Long.MIN_VALUE
            ).<String>newPickerBuilder()
                .weight(Long.MAX_VALUE - 1, "a")
                .weight(1L, "b")
                .build();
            assertEquals("a", picker.get());
            assertEquals("a", picker.get());
            assertEquals("b", picker.get());
            assertEquals("a", picker.get());
            assertEquals("b", picker.get());
        }
    }

    @Test
    public void testBuilderIsTargetTyped() {
        Randomizer.PickerBuilder<String> builder = randomizer(0, 10).newPickerBuilder();
        Supplier<String> picker = builder
            .weight(10, "a")
            .weight(10, () -> "b")
            .build();
        assertEquals("a", picker.get());
        assertEquals("b", picker.get());
    }

    @Test
    public void testRejectsInvalidWeights() {
        {
            // negative weights are rejected for both overloads
            Randomizer randomizer = randomizer(0);
            assertThrows(IllegalArgumentException.class, () -> randomizer.<String>newPickerBuilder()
                .weight(-1, "a"));
            assertThrows(IllegalArgumentException.class, () -> randomizer.<String>newPickerBuilder()
                .weight(-1, () -> "a"));
        }
        {
            // no weight
            Randomizer randomizer = randomizer(0);
            assertThrows(IllegalArgumentException.class, () -> randomizer.<String>newPickerBuilder().build());
        }
        {
            // all weights are zero
            Randomizer randomizer = randomizer(0);
            assertThrows(IllegalArgumentException.class,
                () -> randomizer.<String>newPickerBuilder()
                    .weight(0, "a")
                    .weight(0, () -> "b")
                    .build());
        }
        {
            // weight sum overflows long
            Randomizer randomizer = randomizer(0);
            assertThrows(ArithmeticException.class,
                () -> randomizer.<String>newPickerBuilder()
                    .weight(Long.MAX_VALUE, "a")
                    .weight(1L, "b")
                    .build());
        }
    }

    private static Randomizer patternRandomizer() {
        return Randomizer.of(new Random() {

            @Override
            public long nextLong() {
                return PATTERN_LONG;
            }

            @Override
            public void nextBytes(byte[] bytes) {
                for (int i = 0; i < bytes.length; i++) {
                    bytes[i] = (byte) (8 - (i & 7));
                }
            }
        });
    }

    private static Randomizer randomizerReturningInts(int... values) {
        return Randomizer.of(new Random() {

            private int index;

            @Override
            public int nextInt() {
                return values[index++];
            }
        });
    }

    private static Randomizer randomizerReturningFloats(float... values) {
        return Randomizer.of(new Random() {

            private int index;

            @Override
            public float nextFloat() {
                return values[index++];
            }
        });
    }

    private static Randomizer randomizerReturningDoubles(double... values) {
        return Randomizer.of(new Random() {

            private int index;

            @Override
            public double nextDouble() {
                return values[index++];
            }
        });
    }

    private static Randomizer randomizer(long... values) {
        return Randomizer.of(new Random() {

            private int index;

            @Override
            public long nextLong() {
                return values[index++];
            }
        });
    }
}
