package space.sunqian.fj.base.random;

import space.sunqian.annotation.CachedResult;
import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.OutParam;
import space.sunqian.annotation.RetainedParam;
import space.sunqian.fj.base.CheckKit;
import space.sunqian.fj.base.bytes.BytesKit;

import java.nio.ByteBuffer;
import java.security.SecureRandom;
import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.DoubleSupplier;
import java.util.function.IntSupplier;
import java.util.function.LongSupplier;
import java.util.function.Supplier;
import java.util.stream.DoubleStream;
import java.util.stream.IntStream;
import java.util.stream.LongStream;

/**
 * A random value generator that supplies random {@code int}, {@code long} and {@code double} values. It extends the
 * {@link IntSupplier}, {@link LongSupplier} and {@link DoubleSupplier}, to supply those values.
 * <p>
 * The bounded {@code float} and {@code double} methods support every finite range and reject NaN and infinite bounds
 * with {@link IllegalArgumentException}.
 *
 * @author sunqian
 */
public interface Randomizer extends IntSupplier, LongSupplier, DoubleSupplier {

    /**
     * Returns a new {@link Randomizer} instance backed by a new {@link Random} created with its no-argument
     * constructor.
     *
     * @return a new {@link Randomizer} instance backed by a new {@link Random}
     */
    static @Nonnull Randomizer of() {
        return RandomizerBack.of();
    }

    /**
     * Returns a new {@link Randomizer} instance backed by a new {@link Random} with the specified seed.
     *
     * @param seed the specified seed
     * @return a new {@link Randomizer} instance backed by a new {@link Random} with the specified seed
     */
    static @Nonnull Randomizer of(long seed) {
        return RandomizerBack.of(seed);
    }

    /**
     * Returns a new {@link Randomizer} based on the specified {@link Random}.
     *
     * @param random the specified random generator
     * @return a new {@link Randomizer} based on the specified random generator
     */
    static @Nonnull Randomizer of(@Nonnull @RetainedParam Random random) {
        return RandomizerBack.of(random);
    }

    /**
     * Returns an instance of {@link Randomizer} based on the {@link ThreadLocalRandom}, and it is thread-safe and
     * its {@link #reset()}, {@link #reset(long)} and {@link #reset(byte[])} have no effect.
     *
     * @return an instance of {@link Randomizer} based on the {@link ThreadLocalRandom}
     */
    @CachedResult
    static @Nonnull Randomizer threadLocal() {
        return RandomizerBack.threadLocal();
    }

    /**
     * Returns a new {@link Randomizer} instance backed by a new {@link SecureRandom} created with its no-argument
     * constructor.
     *
     * @return a new {@link Randomizer} instance backed by a new {@link SecureRandom}
     * @see SecureRandom#SecureRandom()
     */
    static @Nonnull Randomizer secure() {
        return RandomizerBack.secure();
    }

    /**
     * Returns a new {@link Randomizer} based on the {@link SecureRandom} with the specified random algorithm. This
     * method is equivalent to:
     * <pre>{@code
     * try {
     *     SecureRandom secureRandom = SecureRandom.getInstance(algorithm);
     *     return Randomizer.of(secureRandom);
     * } catch (NoSuchAlgorithmException e) {
     *     throw new UnsupportedOperationException(e);
     * }
     * }</pre>
     *
     * @param algorithm the specified random algorithm
     * @return a new {@link Randomizer} based on the {@link SecureRandom} with the specified random algorithm
     * @throws UnsupportedOperationException if the specified algorithm is unsupported
     * @see SecureRandom#getInstance(String)
     */
    static @Nonnull Randomizer secure(@Nonnull String algorithm) throws UnsupportedOperationException {
        return RandomizerBack.secure(algorithm);
    }

    /**
     * Returns a new builder for weighted random choices using this randomizer. The returned builder is target-typed,
     * for example: {@code Randomizer.PickerBuilder<String> builder = randomizer.newPickerBuilder();}. When the builder
     * is chained directly, supply the type argument, as in {@code randomizer.<String>newPickerBuilder()}.
     *
     * @param <T> the type of the random objects
     * @return a new builder for weighted random choices using this randomizer
     */
    default <T> @Nonnull PickerBuilder<T> newPickerBuilder() {
        return RandomizerBack.newPickerBuilder(this);
    }

    /**
     * Resets this {@link Randomizer} using a seed produced by {@link #nextLong()}; it is equivalent to
     * {@code reset(nextLong())}.
     */
    default void reset() {
        reset(nextLong());
    }

    /**
     * Resets this {@link Randomizer} via the specified seed.
     * <p>
     * If this {@link Randomizer} is backed by an instance of {@link SecureRandom}, the seed supplements the existing
     * seed rather than replacing it.
     *
     * @param seed the specified seed
     */
    void reset(long seed);

    /**
     * Resets this {@link Randomizer} via the specified seed.
     * <p>
     * If this {@link Randomizer} is backed by an instance of {@link SecureRandom}, the bytes are passed to
     * {@link SecureRandom#setSeed(byte[])}, which supplements the existing seed rather than replacing it. For any other
     * {@link Random}-backed {@link Randomizer}, the bytes are converted with {@link BytesKit#bytesToLong(byte[])}: only
     * the last up to eight bytes are used, in big-endian order, and an empty array is equivalent to the seed {@code 0}.
     * The {@link Randomizer} from {@link #threadLocal()} ignores this call.
     *
     * @param seed the specified seed
     */
    void reset(byte @Nonnull [] seed);

    /**
     * Returns the next random boolean value.
     *
     * @return the next random boolean value
     */
    default boolean nextBoolean() {
        return nextInt() < 0;
    }

    /**
     * Returns the next random int value.
     *
     * @return the next random int value
     */
    int nextInt();

    /**
     * Returns the next random int value in the range {@code [startInclusive, endExclusive)}. If
     * {@code startInclusive == endExclusive}, then {@code startInclusive} is returned.
     * <p>
     * Note that if this method needs to be invoked multiple times, it is recommended to use {@code ints} or
     * {@code intSupplier} to reduce overhead.
     *
     * @param startInclusive the start value inclusive
     * @param endExclusive   the end value exclusive
     * @return the next random int value in the range {@code [startInclusive, endExclusive)}
     * @throws IllegalArgumentException if {@code startInclusive > endExclusive}
     */
    int nextInt(int startInclusive, int endExclusive) throws IllegalArgumentException;

    /**
     * Returns the next random long value.
     *
     * @return the next random long value
     */
    long nextLong();

    /**
     * Returns the next random long value in the range {@code [startInclusive, endExclusive)}. If
     * {@code startInclusive == endExclusive}, then {@code startInclusive} is returned.
     * <p>
     * Note that if this method needs to be invoked multiple times, it is recommended to use {@code longs} or
     * {@code longSupplier} to reduce overhead.
     *
     * @param startInclusive the start value inclusive
     * @param endExclusive   the end value exclusive
     * @return the next random long value in the range {@code [startInclusive, endExclusive)}
     * @throws IllegalArgumentException if {@code startInclusive > endExclusive}
     */
    long nextLong(long startInclusive, long endExclusive) throws IllegalArgumentException;

    /**
     * Returns the next random float value in the range {@code [0.0, 1.0)}.
     *
     * @return the next random float value in the range {@code [0.0, 1.0)}
     */
    float nextFloat();

    /**
     * Returns the next random float value in the range {@code [startInclusive, endExclusive)}. If
     * {@code startInclusive == endExclusive}, then {@code startInclusive} is returned. Both bounds must be finite;
     * every finite range is supported, including the full finite float range.
     *
     * @param startInclusive the start value inclusive
     * @param endExclusive   the end value exclusive
     * @return the next random float value in the range {@code [startInclusive, endExclusive)}
     * @throws IllegalArgumentException if {@code startInclusive > endExclusive} or either bound is not finite
     */
    float nextFloat(float startInclusive, float endExclusive) throws IllegalArgumentException;

    /**
     * Returns the next random double value in the range {@code [0.0, 1.0)}.
     *
     * @return the next random double value in the range {@code [0.0, 1.0)}
     */
    double nextDouble();

    /**
     * Returns the next random double value in the range {@code [startInclusive, endExclusive)}. If
     * {@code startInclusive == endExclusive}, then {@code startInclusive} is returned. Both bounds must be finite;
     * every finite range is supported, including the full finite double range.
     *
     * @param startInclusive the start value inclusive
     * @param endExclusive   the end value exclusive
     * @return the next random double value in the range {@code [startInclusive, endExclusive)}
     * @throws IllegalArgumentException if {@code startInclusive > endExclusive} or either bound is not finite
     */
    double nextDouble(double startInclusive, double endExclusive) throws IllegalArgumentException;

    /**
     * Returns a new random byte array of the specified length.
     *
     * @param length the specified length of the array
     * @return a new random byte array of the specified length
     * @throws NegativeArraySizeException if {@code length < 0}
     */
    default byte @Nonnull [] nextBytes(int length) throws NegativeArraySizeException {
        byte[] bytes = new byte[length];
        nextBytes(bytes, 0, length);
        return bytes;
    }

    /**
     * Fills the specified byte array with random bytes.
     *
     * @param bytes the specified byte array to fill
     */
    default void nextBytes(byte @Nonnull @OutParam [] bytes) {
        nextBytes(bytes, 0, bytes.length);
    }

    /**
     * Fills the specified byte array with {@code len} random bytes, starting at the specified offset.
     *
     * @param bytes the specified byte array to fill
     * @param off   the specified offset
     * @param len   the number of bytes to fill
     * @throws IndexOutOfBoundsException if {@code off < 0} or {@code len < 0} or {@code off + len > bytes.length}
     */
    default void nextBytes(
        byte @Nonnull @OutParam [] bytes, int off, int len
    ) throws IndexOutOfBoundsException {
        CheckKit.checkOffLen(off, len, bytes.length);
        int i = off;
        int end = off + len;
        for (int words = len >> 3; words-- > 0; ) {
            long rnd = nextLong();
            for (int n = 8; n-- > 0; rnd >>>= Byte.SIZE) {
                bytes[i++] = (byte) rnd;
            }
        }
        if (i < end) {
            for (long rnd = nextLong(); i < end; rnd >>>= Byte.SIZE) {
                bytes[i++] = (byte) rnd;
            }
        }
    }

    /**
     * Fills the specified byte buffer with random bytes. The buffer must be writable. The buffer's position increments
     * by the actual filled number.
     *
     * @param bytes the specified writable byte buffer
     */
    default void nextBytes(@Nonnull @OutParam ByteBuffer bytes) {
        int remaining = bytes.remaining();
        if (bytes.hasArray()) {
            nextBytes(bytes.array(), bytes.arrayOffset() + bytes.position(), remaining);
            bytes.position(bytes.position() + remaining);
        } else {
            byte[] rd = new byte[remaining];
            nextBytes(rd);
            bytes.put(rd);
        }
    }

    /**
     * Returns a new unlimited {@link IntStream} that produces random int values.
     *
     * @return a new unlimited {@link IntStream} that produces random int values
     */
    default @Nonnull IntStream ints() {
        return IntStream.generate(this::nextInt);
    }

    /**
     * Returns a new unlimited {@link IntStream} that produces random int values in the range
     * {@code [startInclusive, endExclusive)}. If {@code startInclusive == endExclusive}, then {@code startInclusive} is
     * always produced.
     *
     * @param startInclusive the start value inclusive
     * @param endExclusive   the end value exclusive
     * @return a new unlimited {@link IntStream} that produces random int values in the range
     * {@code [startInclusive, endExclusive)}
     * @throws IllegalArgumentException if {@code startInclusive > endExclusive}
     */
    default @Nonnull IntStream ints(int startInclusive, int endExclusive) throws IllegalArgumentException {
        IntSupplier supplier = intSupplier(startInclusive, endExclusive);
        return IntStream.generate(supplier);
    }

    /**
     * Returns a new {@link IntStream} that produces random int values, and the stream size is limited by the given
     * size.
     *
     * @param size the given stream size
     * @return a new {@link IntStream} that produces random int values, and the stream size is limited by the given size
     * @throws IllegalArgumentException if {@code size < 0}
     */
    default @Nonnull IntStream ints(long size) throws IllegalArgumentException {
        return ints().limit(size);
    }

    /**
     * Returns a new {@link IntStream} that produces random int values in the range
     * {@code [startInclusive, endExclusive)}, and the stream size is limited by the given size. If
     * {@code startInclusive == endExclusive}, then {@code startInclusive} is always produced.
     *
     * @param size           the given stream size
     * @param startInclusive the start value inclusive
     * @param endExclusive   the end value exclusive
     * @return a new {@link IntStream} that produces random int values in the range
     * {@code [startInclusive, endExclusive)}, and the stream size is limited by the given size
     * @throws IllegalArgumentException if {@code size < 0} or {@code startInclusive > endExclusive}
     */
    default @Nonnull IntStream ints(long size, int startInclusive, int endExclusive) throws IllegalArgumentException {
        return ints(startInclusive, endExclusive).limit(size);
    }

    /**
     * Returns a new {@link IntSupplier} that produces random int values.
     *
     * @return a new {@link IntSupplier} that produces random int values
     */
    default @Nonnull IntSupplier intSupplier() {
        return this::nextInt;
    }

    /**
     * Returns a new {@link IntSupplier} that produces random {@code int} value in the range:
     * {@code startInclusive <= value < endExclusive}. If {@code startInclusive == endExclusive}, then
     * {@code startInclusive} is always produced.
     *
     * @param startInclusive the start value inclusive
     * @param endExclusive   the end value exclusive
     * @return a new {@link IntSupplier} that produces random {@code int} value in the range:
     * {@code startInclusive <= value < endExclusive}
     * @throws IllegalArgumentException if {@code startInclusive > endExclusive}
     */
    @Nonnull
    IntSupplier intSupplier(int startInclusive, int endExclusive) throws IllegalArgumentException;

    /**
     * Returns a new unlimited {@link LongStream} that produces random long values.
     *
     * @return a new unlimited {@link LongStream} that produces random long values
     */
    default @Nonnull LongStream longs() {
        return LongStream.generate(this::nextLong);
    }

    /**
     * Returns a new unlimited {@link LongStream} that produces random long values in the range
     * {@code [startInclusive, endExclusive)}. If {@code startInclusive == endExclusive}, then {@code startInclusive} is
     * always produced.
     *
     * @param startInclusive the start value inclusive
     * @param endExclusive   the end value exclusive
     * @return a new unlimited {@link LongStream} that produces random long values in the range
     * {@code [startInclusive, endExclusive)}
     * @throws IllegalArgumentException if {@code startInclusive > endExclusive}
     */
    default @Nonnull LongStream longs(long startInclusive, long endExclusive) throws IllegalArgumentException {
        LongSupplier supplier = longSupplier(startInclusive, endExclusive);
        return LongStream.generate(supplier);
    }

    /**
     * Returns a new {@link LongStream} that produces random long values, and the stream size is limited by the given
     * size.
     *
     * @param size the given stream size
     * @return a new {@link LongStream} that produces random long values, and the stream size is limited by the given
     * size
     * @throws IllegalArgumentException if {@code size < 0}
     */
    default @Nonnull LongStream longs(long size) throws IllegalArgumentException {
        return longs().limit(size);
    }

    /**
     * Returns a new {@link LongStream} that produces random long values in the range
     * {@code [startInclusive, endExclusive)}, and the stream size is limited by the given size. If
     * {@code startInclusive == endExclusive}, then {@code startInclusive} is always produced.
     *
     * @param size           the given stream size
     * @param startInclusive the start value inclusive
     * @param endExclusive   the end value exclusive
     * @return a new {@link LongStream} that produces random long values in the range
     * {@code [startInclusive, endExclusive)}, and the stream size is limited by the given size
     * @throws IllegalArgumentException if {@code size < 0} or {@code startInclusive > endExclusive}
     */
    default @Nonnull LongStream longs(
        long size, long startInclusive, long endExclusive
    ) throws IllegalArgumentException {
        return longs(startInclusive, endExclusive).limit(size);
    }

    /**
     * Returns a new {@link LongSupplier} that produces random long values.
     *
     * @return a new {@link LongSupplier} that produces random long values
     */
    default @Nonnull LongSupplier longSupplier() {
        return this::nextLong;
    }

    /**
     * Returns a new {@link LongSupplier} that produces random {@code long} value in the range:
     * {@code startInclusive <= value < endExclusive}. If {@code startInclusive == endExclusive}, then
     * {@code startInclusive} is always produced.
     *
     * @param startInclusive the start value inclusive
     * @param endExclusive   the end value exclusive
     * @return a new {@link LongSupplier} that produces random {@code long} value in the range:
     * {@code startInclusive <= value < endExclusive}
     * @throws IllegalArgumentException if {@code startInclusive > endExclusive}
     */
    LongSupplier longSupplier(long startInclusive, long endExclusive) throws IllegalArgumentException;

    /**
     * Returns a new unlimited {@link DoubleStream} that produces random double values in the range {@code [0.0, 1.0)}.
     *
     * @return a new unlimited {@link DoubleStream} that produces random double values in the range {@code [0.0, 1.0)}
     */
    default @Nonnull DoubleStream doubles() {
        return DoubleStream.generate(this::nextDouble);
    }

    /**
     * Returns a new unlimited {@link DoubleStream} that produces random double values in the range
     * {@code [startInclusive, endExclusive)}. If {@code startInclusive == endExclusive}, then {@code startInclusive} is
     * always produced. Both bounds must be finite; every finite range is supported.
     *
     * @param startInclusive the start value inclusive
     * @param endExclusive   the end value exclusive
     * @return a new unlimited {@link DoubleStream} that produces random double values in the range
     * {@code [startInclusive, endExclusive)}
     * @throws IllegalArgumentException if {@code startInclusive > endExclusive} or either bound is not finite
     */
    default @Nonnull DoubleStream doubles(double startInclusive, double endExclusive) throws IllegalArgumentException {
        DoubleSupplier supplier = doubleSupplier(startInclusive, endExclusive);
        return DoubleStream.generate(supplier);
    }

    /**
     * Returns a new {@link DoubleStream} that produces random double values in the range {@code [0.0, 1.0)}, and the
     * stream size is limited by the given size.
     *
     * @param size the given stream size
     * @return a new {@link DoubleStream} that produces random double values in the range {@code [0.0, 1.0)}, and the
     * stream size is limited by the given size
     * @throws IllegalArgumentException if {@code size < 0}
     */
    default @Nonnull DoubleStream doubles(long size) throws IllegalArgumentException {
        return doubles().limit(size);
    }

    /**
     * Returns a new {@link DoubleStream} that produces random double values in the range
     * {@code [startInclusive, endExclusive)}, and the stream size is limited by the given size. If
     * {@code startInclusive == endExclusive}, then {@code startInclusive} is always produced. Both bounds must be
     * finite; every finite range is supported.
     *
     * @param size           the given stream size
     * @param startInclusive the start value inclusive
     * @param endExclusive   the end value exclusive
     * @return a new {@link DoubleStream} that produces random double values in the range
     * {@code [startInclusive, endExclusive)}, and the stream size is limited by the given size
     * @throws IllegalArgumentException if {@code size < 0}, {@code startInclusive > endExclusive}, or either bound is
     *                                  not finite
     */
    default @Nonnull DoubleStream doubles(
        long size, double startInclusive, double endExclusive
    ) throws IllegalArgumentException {
        return doubles(startInclusive, endExclusive).limit(size);
    }

    /**
     * Returns a new {@link DoubleSupplier} that produces random double values in the range {@code [0.0, 1.0)}.
     *
     * @return a new {@link DoubleSupplier} that produces random double values in the range {@code [0.0, 1.0)}
     */
    default @Nonnull DoubleSupplier doubleSupplier() {
        return this::nextDouble;
    }

    /**
     * Returns a new {@link DoubleSupplier} that produces random {@code double} value in the range:
     * {@code startInclusive <= value < endExclusive}. If {@code startInclusive == endExclusive}, then
     * {@code startInclusive} is always produced. Both bounds must be finite; every finite range is supported.
     *
     * @param startInclusive the start value inclusive
     * @param endExclusive   the end value exclusive
     * @return a new {@link DoubleSupplier} that produces random {@code double} value in the range:
     * {@code startInclusive <= value < endExclusive}
     * @throws IllegalArgumentException if {@code startInclusive > endExclusive} or either bound is not finite
     */
    @Nonnull
    DoubleSupplier doubleSupplier(double startInclusive, double endExclusive) throws IllegalArgumentException;

    /**
     * Returns the next random int value.
     *
     * @return the next random int value
     */
    @Override
    default int getAsInt() {
        return nextInt();
    }

    /**
     * Returns the next random long value.
     *
     * @return the next random long value
     */
    @Override
    default long getAsLong() {
        return nextLong();
    }

    /**
     * Returns the next random double value in the range {@code [0.0, 1.0)}.
     *
     * @return the next random double value in the range {@code [0.0, 1.0)}
     */
    @Override
    default double getAsDouble() {
        return nextDouble();
    }

    /**
     * Builder for a weighted random {@link Supplier}. A builder is created by {@link Randomizer#newPickerBuilder()};
     * for example:
     * <pre>{@code
     * Supplier<String> chooser = randomizer.<String>newPickerBuilder()
     *     .weight(20, "a")       // 20% to generate "a"
     *     .weight(80, () -> "b") // 80% to generate "b"
     *     .build();
     * }</pre>
     * <p>
     * The probability of hitting the object or supplier associated with each weight is given by:
     * {@code weight / sum(weights)}. The returned supplier takes a random long from the randomizer that created this
     * builder to select an entry.
     * <p>
     * A weight must be non-negative. An entry with a zero weight is allowed but is never selected, so its supplier is
     * never called. The sum of all weights is accumulated with {@link Math#addExact(long, long)}; it must be positive
     * and must not overflow {@code long}, otherwise {@link #build()} fails.
     *
     * @param <T> the type of the random objects
     * @author sunqian
     */
    interface PickerBuilder<T> {

        /**
         * Add a weight and its corresponding object. A zero weight is allowed; the object is never selected.
         *
         * @param weight the weight, cannot be negative
         * @param obj    the object corresponding to the weight
         * @return this builder
         * @throws IllegalArgumentException if {@code weight < 0}
         */
        @Nonnull
        PickerBuilder<T> weight(long weight, @RetainedParam T obj) throws IllegalArgumentException;

        /**
         * Add a weight and its corresponding supplier. A zero weight is allowed; the supplier is never called.
         *
         * @param weight   the weight, cannot be negative
         * @param supplier the supplier corresponding to the weight
         * @return this builder
         * @throws IllegalArgumentException if {@code weight < 0}
         */
        @Nonnull
        PickerBuilder<T> weight(
            long weight, @Nonnull @RetainedParam Supplier<? extends T> supplier
        ) throws IllegalArgumentException;

        /**
         * Builds and returns a new {@link Supplier} instance with the added weights, objects and suppliers.
         * <p>
         * At least one weight must be positive, and the sum of all weights must not overflow {@code long}.
         *
         * @return a new supplier with the added weights, objects and suppliers
         * @throws IllegalArgumentException if no weight has been added or all weights are zero
         * @throws ArithmeticException      if the sum of the weights overflows {@code long}
         */
        @Nonnull
        Supplier<T> build() throws IllegalArgumentException, ArithmeticException;
    }
}
