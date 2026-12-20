package tests.core.base.random;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import space.sunqian.fj.base.random.Randomizer;

import java.nio.ByteBuffer;
import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.DoublePredicate;
import java.util.function.DoubleSupplier;
import java.util.function.IntSupplier;
import java.util.function.LongSupplier;
import java.util.function.Supplier;
import java.util.stream.DoubleStream;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class RandomizerTest {

    private static final long PATTERN_LONG = 0x0102030405060708L;

    @Test
    public void testOfSeed() {
        Random expected = new Random(42L);
        Randomizer randomizer = Randomizer.of(42L);
        assertEquals(expected.nextLong(), randomizer.nextLong());
        assertEquals(expected.nextInt(), randomizer.nextInt());
        assertEquals(expected.nextFloat(), randomizer.nextFloat(), 0.0f);
        assertEquals(expected.nextDouble(), randomizer.nextDouble(), 0.0);
    }

    @Test
    public void testOfRandom() {
        Random expected = new Random(7L);
        Randomizer randomizer = Randomizer.of(new Random(7L));
        assertEquals(expected.nextLong(), randomizer.nextLong());
        assertEquals(expected.nextInt(), randomizer.nextInt());
        assertEquals(expected.nextFloat(), randomizer.nextFloat(), 0.0f);
        assertEquals(expected.nextDouble(), randomizer.nextDouble(), 0.0);
    }

    @Test
    public void testResetUsesNextLong() {
        Random expected = new Random(42L);
        long seed = expected.nextLong();
        expected.setSeed(seed);
        Randomizer randomizer = Randomizer.of(42L);
        randomizer.reset();
        assertEquals(expected.nextLong(), randomizer.nextLong());
    }

    @Test
    public void testResetLong() {
        Randomizer randomizer = Randomizer.of();
        randomizer.reset(42L);
        Random expected = new Random(42L);
        assertEquals(expected.nextLong(), randomizer.nextLong());
        assertEquals(expected.nextDouble(), randomizer.nextDouble(), 0.0);
    }

    @ParameterizedTest
    @MethodSource("byteSeeds")
    public void testResetBytes(byte[] seed, long expectedSeed) {
        Randomizer randomizer = Randomizer.of();
        randomizer.reset(seed);
        assertEquals(Randomizer.of(expectedSeed).nextLong(), randomizer.nextLong());
    }

    private static Stream<Arguments> byteSeeds() {
        return Stream.of(
            Arguments.of(new byte[]{1, 2, 3, 4, 5, 6, 7, 8, 9}, 0x0203040506070809L),
            Arguments.of(new byte[]{1, 2}, 0x0102L),
            Arguments.of(new byte[0], 0L)
        );
    }

    @Test
    public void testThreadLocalReset() {
        Randomizer randomizer = Randomizer.threadLocal();
        assertDoesNotThrow(() -> {
            randomizer.reset();
            randomizer.reset(1L);
            randomizer.reset(new byte[]{1, 2, 3});
        });
    }

    @Test
    public void testThreadLocalEqualBounds() {
        Randomizer randomizer = Randomizer.threadLocal();
        assertEquals(5, randomizer.nextInt(5, 5));
        assertEquals(5L, randomizer.nextLong(5L, 5L));
        assertEquals(2.5f, randomizer.nextFloat(2.5f, 2.5f), 0.0f);
        assertEquals(2.5, randomizer.nextDouble(2.5, 2.5), 0.0);
    }

    @Test
    public void testThreadLocalRange() {
        Randomizer randomizer = Randomizer.threadLocal();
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

    @ParameterizedTest
    @MethodSource("secureFactories")
    public void testSecureRandomizer(Supplier<Randomizer> factory) {
        Randomizer randomizer = factory.get();
        randomizer.reset(1L);
        randomizer.reset(new byte[]{1, 2, 3});
        int value = randomizer.nextInt(0, 2);
        assertTrue(value >= 0 && value < 2);
    }

    private static Stream<Supplier<Randomizer>> secureFactories() {
        return Stream.<Supplier<Randomizer>>of(
            () -> Randomizer.secure(),
            () -> Randomizer.secure("SHA1PRNG")
        );
    }

    @Test
    public void testSecureUnknownAlgorithm() {
        assertThrows(UnsupportedOperationException.class, () -> Randomizer.secure(""));
    }

    @Test
    public void testEqualBoundsReturnStartWithoutDrawing() {
        Randomizer randomizer = noDrawRandomizer();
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

    @ParameterizedTest
    @MethodSource("invalidRanges")
    public void testRejectsInvalidRanges(Executable call, Class<? extends Throwable> expected) {
        assertThrows(expected, call);
    }

    private static Stream<Arguments> invalidRanges() {
        Randomizer randomizer = Randomizer.of(1L);
        return Stream.of(
            rejected(() -> randomizer.nextInt(1, 0), IllegalArgumentException.class),
            rejected(() -> randomizer.intSupplier(1, 0), IllegalArgumentException.class),
            rejected(() -> randomizer.ints(1, 0), IllegalArgumentException.class),
            rejected(() -> randomizer.ints(1L, 1, 0), IllegalArgumentException.class),
            rejected(() -> randomizer.nextLong(1L, 0L), IllegalArgumentException.class),
            rejected(() -> randomizer.longSupplier(1L, 0L), IllegalArgumentException.class),
            rejected(() -> randomizer.longs(1L, 0L), IllegalArgumentException.class),
            rejected(() -> randomizer.longs(1L, 1L, 0L), IllegalArgumentException.class),
            rejected(() -> randomizer.nextFloat(1.0f, 0.0f), IllegalArgumentException.class),
            rejected(() -> randomizer.nextDouble(1.0, 0.0), IllegalArgumentException.class),
            rejected(() -> randomizer.doubles(1.0, 0.0), IllegalArgumentException.class),
            rejected(() -> randomizer.doubles(1L, 1.0, 0.0), IllegalArgumentException.class),
            rejected(() -> randomizer.doubleSupplier(1.0, 0.0), IllegalArgumentException.class)
        );
    }

    @ParameterizedTest
    @MethodSource("nonFiniteBounds")
    public void testRejectsNonFiniteBounds(Executable call, Class<? extends Throwable> expected) {
        assertThrows(expected, call);
    }

    private static Stream<Arguments> nonFiniteBounds() {
        Randomizer randomizer = Randomizer.of(1L);
        return Stream.of(
            rejected(() -> randomizer.nextFloat(Float.NaN, 1.0f), IllegalArgumentException.class),
            rejected(() -> randomizer.nextFloat(0.0f, Float.NaN), IllegalArgumentException.class),
            rejected(() -> randomizer.nextFloat(Float.NEGATIVE_INFINITY, 1.0f),
                IllegalArgumentException.class),
            rejected(() -> randomizer.nextFloat(0.0f, Float.POSITIVE_INFINITY),
                IllegalArgumentException.class),
            rejected(() -> randomizer.nextFloat(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY),
                IllegalArgumentException.class),
            rejected(() -> randomizer.nextDouble(Double.NaN, 1.0), IllegalArgumentException.class),
            rejected(() -> randomizer.nextDouble(0.0, Double.NaN), IllegalArgumentException.class),
            rejected(() -> randomizer.nextDouble(Double.NEGATIVE_INFINITY, 1.0),
                IllegalArgumentException.class),
            rejected(() -> randomizer.nextDouble(0.0, Double.POSITIVE_INFINITY),
                IllegalArgumentException.class),
            rejected(() -> randomizer.doubles(Double.NaN, 1.0), IllegalArgumentException.class),
            rejected(() -> randomizer.doubles(1L, 0.0, Double.POSITIVE_INFINITY),
                IllegalArgumentException.class),
            rejected(() -> randomizer.doubleSupplier(Double.NEGATIVE_INFINITY, 0.0),
                IllegalArgumentException.class),
            rejected(() -> randomizer.nextDouble(Double.POSITIVE_INFINITY, Double.POSITIVE_INFINITY),
                IllegalArgumentException.class)
        );
    }

    @ParameterizedTest
    @MethodSource("negativeStreamSizes")
    public void testRejectsNegativeStreamSizes(Executable call, Class<? extends Throwable> expected) {
        assertThrows(expected, call);
    }

    private static Stream<Arguments> negativeStreamSizes() {
        Randomizer randomizer = Randomizer.of(4L);
        return Stream.of(
            rejected(() -> randomizer.ints(-1), IllegalArgumentException.class),
            rejected(() -> randomizer.ints(-1, 0, 4), IllegalArgumentException.class),
            rejected(() -> randomizer.longs(-1), IllegalArgumentException.class),
            rejected(() -> randomizer.longs(-1, 0L, 4L), IllegalArgumentException.class),
            rejected(() -> randomizer.doubles(-1), IllegalArgumentException.class),
            rejected(() -> randomizer.doubles(-1, 0.0, 1.0), IllegalArgumentException.class)
        );
    }

    @ParameterizedTest
    @MethodSource("invalidByteRanges")
    public void testRejectsInvalidNextBytesBounds(Executable call, Class<? extends Throwable> expected) {
        assertThrows(expected, call);
    }

    private static Stream<Arguments> invalidByteRanges() {
        Randomizer randomizer = patternRandomizer();
        byte[] bytes = new byte[8];
        return Stream.of(
            rejected(() -> randomizer.nextBytes(bytes, -1, 1), IndexOutOfBoundsException.class),
            rejected(() -> randomizer.nextBytes(bytes, 0, -1), IndexOutOfBoundsException.class),
            rejected(() -> randomizer.nextBytes(bytes, 5, 4), IndexOutOfBoundsException.class),
            rejected(() -> randomizer.nextBytes(bytes, Integer.MAX_VALUE, 1),
                IndexOutOfBoundsException.class),
            rejected(() -> randomizer.nextBytes(bytes, 1, Integer.MAX_VALUE),
                IndexOutOfBoundsException.class)
        );
    }

    @ParameterizedTest
    @MethodSource("booleanIntValues")
    public void testNextBoolean(int value, boolean expected) {
        assertEquals(expected, randomizerReturningInts(value).nextBoolean());
    }

    private static Stream<Arguments> booleanIntValues() {
        return Stream.of(
            Arguments.of(Integer.MIN_VALUE, true),
            Arguments.of(-1, true),
            Arguments.of(0, false),
            Arguments.of(1, false),
            Arguments.of(Integer.MAX_VALUE, false)
        );
    }

    @Test
    public void testGetAs() {
        Randomizer expected = Randomizer.of(42L);
        Randomizer randomizer = Randomizer.of(42L);
        assertEquals(expected.nextInt(), randomizer.getAsInt());
        assertEquals(expected.nextLong(), randomizer.getAsLong());
        assertEquals(expected.nextDouble(), randomizer.getAsDouble(), 0.0);
    }

    @Test
    public void testNextFloatFullFiniteRange() {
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

    @Test
    public void testNextDoubleFullFiniteRange() {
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

    @ParameterizedTest
    @MethodSource("floatClampCases")
    public void testNextFloatClampsToRange(float ratio, float expected) {
        Randomizer randomizer = randomizerReturningFloats(ratio);
        assertEquals(expected, randomizer.nextFloat(0.0f, 1.0f), 0.0f);
    }

    private static Stream<Arguments> floatClampCases() {
        return Stream.of(
            Arguments.of(1.0f, Math.nextDown(1.0f)),
            Arguments.of(-1.0f, 0.0f)
        );
    }

    @ParameterizedTest
    @MethodSource("doubleClampCases")
    public void testNextDoubleClampsToRange(double ratio, double expected) {
        Randomizer randomizer = randomizerReturningDoubles(ratio);
        assertEquals(expected, randomizer.nextDouble(0.0, 1.0), 0.0);
    }

    private static Stream<Arguments> doubleClampCases() {
        return Stream.of(
            Arguments.of(1.0, Math.nextDown(1.0)),
            Arguments.of(-1.0, 0.0)
        );
    }

    @ParameterizedTest
    @MethodSource("boundedDoubleStreamFactories")
    public void testBoundedDoubleStreams(Supplier<DoubleStream> factory) {
        double[] values = factory.get().toArray();
        assertEquals(4, values.length);
        for (double value : values) {
            assertTrue(value >= -Double.MAX_VALUE && value < Double.MAX_VALUE);
        }
        assertTrue(values[1] < 0.0);
        assertTrue(values[3] > 0.0);
    }

    private static Stream<Supplier<DoubleStream>> boundedDoubleStreamFactories() {
        return Stream.<Supplier<DoubleStream>>of(
            () -> randomizerReturningDoubles(0.0, 0.25, 0.5, 0.75)
                .doubles(-Double.MAX_VALUE, Double.MAX_VALUE)
                .limit(4),
            () -> randomizerReturningDoubles(0.0, 0.25, 0.5, 0.75)
                .doubles(4, -Double.MAX_VALUE, Double.MAX_VALUE)
        );
    }

    @ParameterizedTest
    @MethodSource("fullRangeDoubleChecks")
    public void testBoundedDoubleSupplier(double ratio, DoublePredicate check) {
        DoubleSupplier supplier = randomizerReturningDoubles(ratio)
            .doubleSupplier(-Double.MAX_VALUE, Double.MAX_VALUE);
        assertTrue(check.test(supplier.getAsDouble()));
    }

    private static Stream<Arguments> fullRangeDoubleChecks() {
        DoublePredicate inRange = value -> value >= -Double.MAX_VALUE && value < Double.MAX_VALUE;
        return Stream.of(
            Arguments.of(0.0, inRange.and(value -> value < 0.0)),
            Arguments.of(0.25, inRange.and(value -> value < 0.0)),
            Arguments.of(0.5, inRange.and(value -> value == 0.0)),
            Arguments.of(0.75, inRange.and(value -> value > 0.0))
        );
    }

    @Test
    public void testExtremeSingleValueRanges() {
        Randomizer randomizer = Randomizer.of(5L);
        assertEquals(Integer.MIN_VALUE, randomizer.nextInt(Integer.MIN_VALUE, Integer.MIN_VALUE + 1));
        assertEquals(Integer.MAX_VALUE - 1, randomizer.nextInt(Integer.MAX_VALUE - 1, Integer.MAX_VALUE));
        assertEquals(Long.MIN_VALUE, randomizer.nextLong(Long.MIN_VALUE, Long.MIN_VALUE + 1));
        assertEquals(Long.MAX_VALUE - 1, randomizer.nextLong(Long.MAX_VALUE - 1, Long.MAX_VALUE));
    }

    @Test
    public void testFullIntAndLongRanges() {
        Randomizer randomizer = Randomizer.of(5L);
        for (int i = 0; i < 32; i++) {
            int intValue = randomizer.nextInt(Integer.MIN_VALUE, Integer.MAX_VALUE);
            long longValue = randomizer.nextLong(Long.MIN_VALUE, Long.MAX_VALUE);
            assertTrue(intValue >= Integer.MIN_VALUE && intValue < Integer.MAX_VALUE);
            assertTrue(longValue >= Long.MIN_VALUE && longValue < Long.MAX_VALUE);
        }
    }

    @Test
    public void testIntStreamsAndSuppliers() {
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

    @Test
    public void testLongStreamsAndSuppliers() {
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

    @Test
    public void testDoubleStreamsAndSuppliers() {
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

    @ParameterizedTest
    @MethodSource("byteLengths")
    public void testNextBytesLength(int length, byte[] expected) {
        assertArrayEquals(expected, patternRandomizer().nextBytes(length));
    }

    private static Stream<Arguments> byteLengths() {
        return Stream.of(
            Arguments.of(4, new byte[]{8, 7, 6, 5}),
            Arguments.of(0, new byte[0])
        );
    }

    @Test
    public void testNextBytesNegativeLength() {
        assertThrows(NegativeArraySizeException.class, () -> patternRandomizer().nextBytes(-1));
    }

    @Test
    public void testNextBytesArray() {
        byte[] bytes = new byte[4];
        patternRandomizer().nextBytes(bytes);
        assertArrayEquals(new byte[]{8, 7, 6, 5}, bytes);
    }

    @ParameterizedTest
    @MethodSource("byteRanges")
    public void testNextBytesRange(int length, int offset, int len, byte[] expected) {
        byte[] bytes = new byte[length];
        patternRandomizer().nextBytes(bytes, offset, len);
        assertArrayEquals(expected, bytes);
    }

    private static Stream<Arguments> byteRanges() {
        return Stream.of(
            Arguments.of(6, 1, 3, new byte[]{0, 8, 7, 6, 0, 0}),
            Arguments.of(4, 4, 0, new byte[4]),
            Arguments.of(
                20,
                2,
                16,
                new byte[]{0, 0, 8, 7, 6, 5, 4, 3, 2, 1, 8, 7, 6, 5, 4, 3, 2, 1, 0, 0}
            ),
            Arguments.of(
                20,
                0,
                8,
                new byte[]{8, 7, 6, 5, 4, 3, 2, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0}
            )
        );
    }

    @Test
    public void testNextBytesHeapBuffer() {
        ByteBuffer buffer = ByteBuffer.allocate(8);
        buffer.position(2);
        buffer.limit(6);
        patternRandomizer().nextBytes(buffer);
        assertEquals(6, buffer.position());
        assertEquals(0, buffer.remaining());
        assertEquals(6, buffer.limit());
        assertArrayEquals(new byte[]{0, 0, 8, 7, 6, 5, 0, 0}, buffer.array());
    }

    @Test
    public void testNextBytesSlicedHeapBuffer() {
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

    @Test
    public void testNextBytesDirectBuffer() {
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

    @ParameterizedTest
    @MethodSource("emptyBuffers")
    public void testNextBytesEmptyBuffer(ByteBuffer buffer) {
        patternRandomizer().nextBytes(buffer);
        assertEquals(0, buffer.position());
        assertEquals(0, buffer.remaining());
    }

    private static Stream<ByteBuffer> emptyBuffers() {
        return Stream.of(ByteBuffer.allocate(0), ByteBuffer.allocateDirect(0));
    }

    @ParameterizedTest
    @MethodSource("weightedScores")
    public void testSelectByScore(long score, String expected) {
        Supplier<String> picker = randomizer(score)
            .<String>newPickerBuilder()
            .weight(10, "a")
            .weight(20, "b")
            .weight(30, "c")
            .build();
        assertEquals(expected, picker.get());
    }

    private static Stream<Arguments> weightedScores() {
        return Stream.of(
            Arguments.of(0L, "a"),
            Arguments.of(9L, "a"),
            Arguments.of(10L, "b"),
            Arguments.of(29L, "b"),
            Arguments.of(30L, "c"),
            Arguments.of(59L, "c"),
            Arguments.of(60L, "a"),
            Arguments.of(61L, "a"),
            Arguments.of(-1L, "c"),
            Arguments.of(-10L, "c"),
            Arguments.of(-60L, "a"),
            Arguments.of(Long.MIN_VALUE, "c")
        );
    }

    @Test
    public void testSelectionCallsOnlySelectedSupplier() {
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

    @ParameterizedTest
    @MethodSource("zeroWeightCases")
    public void testZeroWeightEntryNeverSelected(
        Supplier<String> picker, String[] expected, AtomicInteger zeroCalls
    ) {
        for (String value : expected) {
            assertEquals(value, picker.get());
        }
        assertEquals(0, zeroCalls.get());
    }

    private static Stream<Arguments> zeroWeightCases() {
        AtomicInteger middleCalls = new AtomicInteger();
        Supplier<String> middle = randomizer(0, 9, 10, 19)
            .<String>newPickerBuilder()
            .weight(10, "a")
            .weight(0, () -> {
                middleCalls.incrementAndGet();
                return "zero";
            })
            .weight(10, "b")
            .build();
        AtomicInteger leadingCalls = new AtomicInteger();
        Supplier<String> leading = randomizer(0, 9)
            .<String>newPickerBuilder()
            .weight(0, () -> {
                leadingCalls.incrementAndGet();
                return "zero";
            })
            .weight(10, "a")
            .build();
        return Stream.of(
            Arguments.of(middle, new String[]{"a", "a", "b", "b"}, middleCalls),
            Arguments.of(leading, new String[]{"a", "a"}, leadingCalls)
        );
    }

    @Test
    public void testSelectionAcceptsSubtypeSupplier() {
        Supplier<CharSequence> picker = randomizer(0, 10)
            .<CharSequence>newPickerBuilder()
            .weight(10, "a")
            .weight(10, () -> new StringBuilder("b"))
            .build();
        assertEquals("a", picker.get());
        assertEquals("b", picker.get().toString());
    }

    @ParameterizedTest
    @MethodSource("maxWeightScores")
    public void testMaxTotalWeightSelection(long score, String expected) {
        Supplier<String> picker = randomizer(score)
            .<String>newPickerBuilder()
            .weight(Long.MAX_VALUE - 1, "a")
            .weight(1L, "b")
            .build();
        assertEquals(expected, picker.get());
    }

    private static Stream<Arguments> maxWeightScores() {
        return Stream.of(
            Arguments.of(0L, "a"),
            Arguments.of(Long.MAX_VALUE - 2, "a"),
            Arguments.of(Long.MAX_VALUE - 1, "b"),
            Arguments.of(Long.MAX_VALUE, "a"),
            Arguments.of(Long.MIN_VALUE, "b")
        );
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

    @ParameterizedTest
    @MethodSource("negativeWeights")
    public void testRejectsNegativeWeight(Executable call, Class<? extends Throwable> expected) {
        assertThrows(expected, call);
    }

    private static Stream<Arguments> negativeWeights() {
        Randomizer randomizer = randomizer(0);
        return Stream.of(
            rejected(() -> randomizer.<String>newPickerBuilder().weight(-1, "a"),
                IllegalArgumentException.class),
            rejected(() -> randomizer.<String>newPickerBuilder().weight(-1, () -> "a"),
                IllegalArgumentException.class)
        );
    }

    @ParameterizedTest
    @MethodSource("invalidWeightBuilds")
    public void testBuildRejectsInvalidWeights(Executable call, Class<? extends Throwable> expected) {
        assertThrows(expected, call);
    }

    private static Stream<Arguments> invalidWeightBuilds() {
        Randomizer randomizer = randomizer(0);
        return Stream.of(
            rejected(() -> randomizer.<String>newPickerBuilder().build(),
                IllegalArgumentException.class),
            rejected(() -> randomizer.<String>newPickerBuilder()
                .weight(0, "a")
                .weight(0, () -> "b")
                .build(), IllegalArgumentException.class),
            rejected(() -> randomizer.<String>newPickerBuilder()
                .weight(Long.MAX_VALUE, "a")
                .weight(1L, "b")
                .build(), ArithmeticException.class)
        );
    }

    private static Arguments rejected(Executable call, Class<? extends Throwable> expected) {
        return Arguments.of(call, expected);
    }

    private static Randomizer noDrawRandomizer() {
        return Randomizer.of(new Random() {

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
