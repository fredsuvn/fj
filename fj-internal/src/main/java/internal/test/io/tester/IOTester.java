package internal.test.io.tester;

import space.sunqian.annotation.Nonnull;

import java.io.InputStream;
import java.io.OutputStream;
import java.io.Reader;
import java.io.Writer;
import java.util.EnumSet;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Contract test entry points for the JDK I/O types.
 * <p>
 * Each entry point runs the whole contract of the corresponding type. Parameters default to:
 * <ul>
 *     <li>data size: 256;</li>
 *     <li>chunk sizes: 1, 2, 3, 7 and 64;</li>
 *     <li>offsets: 1, 3 and 7;</li>
 *     <li>exact available: {@code false};</li>
 *     <li>exact ready: {@code false};</li>
 *     <li>closeable: {@code true};</li>
 *     <li>reset without mark throws: {@code true};</li>
 *     <li>negative skip throws: {@code false};</li>
 *     <li>null string write throws: {@code false}.</li>
 * </ul>
 * Pass {@link Option} values to override them, for example:
 * <pre>{@code
 * IOTester.testInputStream(factory, dataSize(1024), chunkSizes(128), exactAvailable(true));
 * }</pre>
 * Options may be passed in any order; when the same option is passed more than once, the last one wins. An option that
 * does not apply to the entry point is rejected with an {@link IllegalArgumentException}.
 *
 * @author sunqian
 */
public final class IOTester {

    private static final Set<Settings.Key> INPUT_KEYS = EnumSet.of(
        Settings.Key.DATA_SIZE,
        Settings.Key.CHUNK_SIZES,
        Settings.Key.OFFSETS,
        Settings.Key.EXACT_AVAILABLE,
        Settings.Key.CLOSEABLE,
        Settings.Key.RESET_WITHOUT_MARK_THROWS
    );

    private static final Set<Settings.Key> READER_KEYS = EnumSet.of(
        Settings.Key.DATA_SIZE,
        Settings.Key.CHUNK_SIZES,
        Settings.Key.OFFSETS,
        Settings.Key.EXACT_READY,
        Settings.Key.CLOSEABLE,
        Settings.Key.RESET_WITHOUT_MARK_THROWS,
        Settings.Key.NEGATIVE_SKIP_THROWS
    );

    private static final Set<Settings.Key> OUTPUT_KEYS = EnumSet.of(
        Settings.Key.DATA_SIZE,
        Settings.Key.CHUNK_SIZES,
        Settings.Key.OFFSETS,
        Settings.Key.CLOSEABLE
    );

    private static final Set<Settings.Key> WRITER_KEYS = EnumSet.of(
        Settings.Key.DATA_SIZE,
        Settings.Key.CHUNK_SIZES,
        Settings.Key.OFFSETS,
        Settings.Key.CLOSEABLE,
        Settings.Key.NULL_STRING_WRITE_THROWS
    );

    private static final @Nonnull Option EXACT_AVAILABLE_TRUE = new Option(Settings.Key.EXACT_AVAILABLE, true);
    private static final @Nonnull Option EXACT_AVAILABLE_FALSE = new Option(Settings.Key.EXACT_AVAILABLE, false);
    private static final @Nonnull Option EXACT_READY_TRUE = new Option(Settings.Key.EXACT_READY, true);
    private static final @Nonnull Option EXACT_READY_FALSE = new Option(Settings.Key.EXACT_READY, false);
    private static final @Nonnull Option CLOSEABLE_TRUE = new Option(Settings.Key.CLOSEABLE, true);
    private static final @Nonnull Option CLOSEABLE_FALSE = new Option(Settings.Key.CLOSEABLE, false);
    private static final @Nonnull Option RESET_WITHOUT_MARK_THROWS_TRUE =
        new Option(Settings.Key.RESET_WITHOUT_MARK_THROWS, true);
    private static final @Nonnull Option RESET_WITHOUT_MARK_THROWS_FALSE =
        new Option(Settings.Key.RESET_WITHOUT_MARK_THROWS, false);
    private static final @Nonnull Option NEGATIVE_SKIP_THROWS_TRUE =
        new Option(Settings.Key.NEGATIVE_SKIP_THROWS, true);
    private static final @Nonnull Option NEGATIVE_SKIP_THROWS_FALSE =
        new Option(Settings.Key.NEGATIVE_SKIP_THROWS, false);
    private static final @Nonnull Option NULL_STRING_WRITE_THROWS_TRUE =
        new Option(Settings.Key.NULL_STRING_WRITE_THROWS, true);
    private static final @Nonnull Option NULL_STRING_WRITE_THROWS_FALSE =
        new Option(Settings.Key.NULL_STRING_WRITE_THROWS, false);

    /**
     * Runs the whole contract of an {@link InputStream} implementation.
     *
     * @param factory the factory creating a new stream from the given data
     * @param options the parameter overrides
     * @throws Exception if a test fails or the stream throws an exception
     */
    public static void testInputStream(
        @Nonnull Function<byte @Nonnull [], @Nonnull InputStream> factory, @Nonnull Option @Nonnull ... options
    ) throws Exception {
        new InputStreamTester(
            factory, Settings.resolve(options, INPUT_KEYS, InputStream.class.getSimpleName())
        ).runAll();
    }

    /**
     * Runs the whole contract of a {@link Reader} implementation.
     *
     * @param factory the factory creating a new reader from the given data
     * @param options the parameter overrides
     * @throws Exception if a test fails or the reader throws an exception
     */
    public static void testReader(
        @Nonnull Function<char @Nonnull [], @Nonnull Reader> factory, @Nonnull Option @Nonnull ... options
    ) throws Exception {
        new ReaderTester(
            factory, Settings.resolve(options, READER_KEYS, Reader.class.getSimpleName())
        ).runAll();
    }

    /**
     * Runs the whole contract of an {@link OutputStream} implementation.
     *
     * @param factory the factory creating a new stream
     * @param content the supplier returning the bytes written by the most recently created stream
     * @param options the parameter overrides
     * @throws Exception if a test fails or the stream throws an exception
     */
    public static void testOutputStream(
        @Nonnull Supplier<@Nonnull OutputStream> factory,
        @Nonnull Supplier<byte @Nonnull []> content,
        @Nonnull Option @Nonnull ... options
    ) throws Exception {
        new OutputStreamTester(
            factory, content, Settings.resolve(options, OUTPUT_KEYS, OutputStream.class.getSimpleName())
        ).runAll();
    }

    /**
     * Runs the whole contract of a {@link Writer} implementation.
     *
     * @param factory the factory creating a new writer
     * @param content the supplier returning the characters written by the most recently created writer
     * @param options the parameter overrides
     * @throws Exception if a test fails or the writer throws an exception
     */
    public static void testWriter(
        @Nonnull Supplier<@Nonnull Writer> factory,
        @Nonnull Supplier<@Nonnull String> content,
        @Nonnull Option @Nonnull ... options
    ) throws Exception {
        new WriterTester(
            factory, content, Settings.resolve(options, WRITER_KEYS, Writer.class.getSimpleName())
        ).runAll();
    }

    /**
     * Returns the data size override.
     *
     * @param dataSize the data size, must be {@code > 0}
     * @return the option
     * @throws IllegalArgumentException if {@code dataSize <= 0}
     */
    public static @Nonnull Option dataSize(int dataSize) throws IllegalArgumentException {
        if (dataSize <= 0) {
            throw new IllegalArgumentException("dataSize must be positive");
        }
        return new Option(Settings.Key.DATA_SIZE, dataSize);
    }

    /**
     * Returns the chunk sizes override.
     *
     * @param chunkSizes the chunk sizes, must not be empty and every size must be {@code > 0}
     * @return the option
     * @throws IllegalArgumentException if the given sizes are empty or contain a non-positive size
     */
    public static @Nonnull Option chunkSizes(int @Nonnull ... chunkSizes) throws IllegalArgumentException {
        if (chunkSizes.length == 0) {
            throw new IllegalArgumentException("chunkSizes must not be empty");
        }
        for (int chunkSize : chunkSizes) {
            if (chunkSize <= 0) {
                throw new IllegalArgumentException("chunkSizes must be positive");
            }
        }
        return new Option(Settings.Key.CHUNK_SIZES, chunkSizes.clone());
    }

    /**
     * Returns the offsets override.
     *
     * @param offsets the offsets, must not be empty and every offset must be {@code >= 0}
     * @return the option
     * @throws IllegalArgumentException if the given offsets are empty or contain a negative offset
     */
    public static @Nonnull Option offsets(int @Nonnull ... offsets) throws IllegalArgumentException {
        if (offsets.length == 0) {
            throw new IllegalArgumentException("offsets must not be empty");
        }
        for (int offset : offsets) {
            if (offset < 0) {
                throw new IllegalArgumentException("offsets must not be negative");
            }
        }
        return new Option(Settings.Key.OFFSETS, offsets.clone());
    }

    /**
     * Returns the exact-available override.
     *
     * @param exactAvailable whether {@link InputStream#available()} returns exactly the remaining bytes
     * @return the option
     */
    public static @Nonnull Option exactAvailable(boolean exactAvailable) {
        return exactAvailable ? EXACT_AVAILABLE_TRUE : EXACT_AVAILABLE_FALSE;
    }

    /**
     * Returns the exact-ready override.
     *
     * @param exactReady whether {@link Reader#ready()} is {@code true} exactly while data remains
     * @return the option
     */
    public static @Nonnull Option exactReady(boolean exactReady) {
        return exactReady ? EXACT_READY_TRUE : EXACT_READY_FALSE;
    }

    /**
     * Returns the closeable override.
     *
     * @param closeable whether operations after {@link java.io.Closeable#close()} throw {@link java.io.IOException}
     * @return the option
     */
    public static @Nonnull Option closeable(boolean closeable) {
        return closeable ? CLOSEABLE_TRUE : CLOSEABLE_FALSE;
    }

    /**
     * Returns the reset-without-mark override.
     *
     * @param resetWithoutMarkThrows whether {@link Reader#reset()} throws before a mark has been set
     * @return the option
     */
    public static @Nonnull Option resetWithoutMarkThrows(boolean resetWithoutMarkThrows) {
        return resetWithoutMarkThrows ? RESET_WITHOUT_MARK_THROWS_TRUE : RESET_WITHOUT_MARK_THROWS_FALSE;
    }

    /**
     * Returns the negative-skip override.
     *
     * @param negativeSkipThrows whether {@link Reader#skip(long)} throws {@link IllegalArgumentException} for a
     *                           negative count
     * @return the option
     */
    public static @Nonnull Option negativeSkipThrows(boolean negativeSkipThrows) {
        return negativeSkipThrows ? NEGATIVE_SKIP_THROWS_TRUE : NEGATIVE_SKIP_THROWS_FALSE;
    }

    /**
     * Returns the null-string-write override.
     *
     * @param nullStringWriteThrows whether {@link Writer#write(String)} throws {@link NullPointerException} for a null
     *                              string
     * @return the option
     */
    public static @Nonnull Option nullStringWriteThrows(boolean nullStringWriteThrows) {
        return nullStringWriteThrows ? NULL_STRING_WRITE_THROWS_TRUE : NULL_STRING_WRITE_THROWS_FALSE;
    }

    /**
     * One parameter override. Obtain instances from the static factories of {@link IOTester}.
     *
     * @author sunqian
     */
    public static final class Option {

        private final @Nonnull Settings.Key key;
        private final @Nonnull Object value;

        private Option(@Nonnull Settings.Key key, @Nonnull Object value) {
            this.key = key;
            this.value = value;
        }

        @Nonnull
        Settings.Key key() {
            return key;
        }

        @Nonnull
        Object value() {
            return value;
        }
    }

    private IOTester() {
    }
}
