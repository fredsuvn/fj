package internal.test.io.tester;

import static internal.test.FjTester.*;

import space.sunqian.annotation.Nonnull;

import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Contract tester for {@link InputStream} implementations.
 *
 * <p>The factory receives the data that the created stream should provide, and must return a new stream positioned at
 * the beginning of that data for every invocation. The capability flags of the {@link TesterConfig} describe the
 * behavior of the implementation under test:
 * <ul>
 *     <li>{@code exactAvailable}: {@link InputStream#available()} returns exactly the remaining number of bytes;</li>
 *     <li>{@code closeable}: reading after {@link InputStream#close()} throws {@link IOException};</li>
 *     <li>{@code resetWithoutMarkThrows}: {@link InputStream#reset()} throws {@link IOException} if no mark was
 *     set.</li>
 * </ul>
 *
 * @author sunqian
 */
public class InputStreamTester {

    private static final byte SENTINEL = (byte) '?';

    private final @Nonnull Function<byte @Nonnull [], @Nonnull InputStream> factory;
    private @Nonnull TesterConfig config = TesterConfig.defaults();

    /**
     * Creates a tester with the default configuration.
     *
     * @param factory the factory creating a new stream from the given data
     */
    public InputStreamTester(@Nonnull Function<byte @Nonnull [], @Nonnull InputStream> factory) {
        this.factory = factory;
    }

    /**
     * Sets the configuration used by the tests.
     *
     * @param config the configuration
     * @return this tester itself
     */
    public @Nonnull InputStreamTester config(@Nonnull TesterConfig config) {
        this.config = config;
        return this;
    }

    /**
     * Runs all contract tests.
     *
     * @throws Exception if a test fails or the stream throws an exception
     */
    public void testAll() throws Exception {
        testReadSingle();
        testReadArray();
        testReadArrayRange();
        testReadEdgeCases();
        testEof();
        testSkip();
        testAvailable();
        testMarkReset();
        testMixedOperations();
        testClose();
    }

    /**
     * Tests {@link InputStream#read()} until the end of the stream.
     *
     * @throws Exception if a test fails or the stream throws an exception
     */
    public void testReadSingle() throws Exception {
        byte[] data = randomBytes(config.dataSize());
        try (InputStream in = factory.apply(data)) {
            for (byte value : data) {
                assertEquals(value & 0xFF, in.read());
            }
            assertEquals(-1, in.read());
            assertEquals(-1, in.read());
        }
    }

    /**
     * Tests {@link InputStream#read(byte[])} with several chunk sizes until the end of the stream.
     *
     * @throws Exception if a test fails or the stream throws an exception
     */
    public void testReadArray() throws Exception {
        byte[] data = randomBytes(config.dataSize());
        for (int chunkSize : config.chunkSizes()) {
            byte[] result = new byte[data.length];
            int position = 0;
            try (InputStream in = factory.apply(data)) {
                while (position < result.length) {
                    int length = Math.min(chunkSize, result.length - position);
                    int read = in.read(result, position, length);
                    assertTrue(read > 0);
                    position += read;
                }
                assertEquals(-1, in.read(result));
            }
            assertEquals(data.length, position);
            assertArrayEquals(data, result);
        }
    }

    /**
     * Tests {@link InputStream#read(byte[], int, int)} with several offsets and chunk sizes.
     *
     * @throws Exception if a test fails or the stream throws an exception
     */
    public void testReadArrayRange() throws Exception {
        byte[] data = randomBytes(config.dataSize());
        for (int offset : config.offsets()) {
            for (int chunkSize : config.chunkSizes()) {
                byte[] result = new byte[data.length + offset * 2];
                Arrays.fill(result, SENTINEL);
                int position = 0;
                try (InputStream in = factory.apply(data)) {
                    while (position < data.length) {
                        int length = Math.min(chunkSize, data.length - position);
                        int read = in.read(result, offset + position, length);
                        assertTrue(read > 0);
                        position += read;
                    }
                }
                assertEquals(data.length, position);
                assertArrayEquals(
                    data,
                    Arrays.copyOfRange(result, offset, offset + data.length)
                );
                for (int i = 0; i < offset; i++) {
                    assertEquals(SENTINEL, result[i]);
                }
                for (int i = offset + data.length; i < result.length; i++) {
                    assertEquals(SENTINEL, result[i]);
                }
            }
        }
    }

    /**
     * Tests the edge cases of the read methods: zero length, null array and illegal bounds.
     *
     * @throws Exception if a test fails or the stream throws an exception
     */
    public void testReadEdgeCases() throws Exception {
        try (InputStream in = factory.apply(randomBytes(16))) {
            assertEquals(0, in.read(new byte[0]));
            assertEquals(0, in.read(new byte[10], 0, 0));
            assertEquals(0, in.read(new byte[10], 10, 0));
            assertThrows(IndexOutOfBoundsException.class, () -> in.read(new byte[10], 2, -1));
            assertThrows(IndexOutOfBoundsException.class, () -> in.read(new byte[10], -2, 1));
            assertThrows(IndexOutOfBoundsException.class, () -> in.read(new byte[10], 9, 2));
            assertThrows(IndexOutOfBoundsException.class, () -> in.read(new byte[1], 0, 2));
            assertThrows(NullPointerException.class, () -> in.read(null));
            assertThrows(NullPointerException.class, () -> in.read(null, 0, 1));
        }
    }

    /**
     * Tests reading at the end of an empty stream.
     *
     * @throws Exception if a test fails or the stream throws an exception
     */
    public void testEof() throws Exception {
        try (InputStream in = factory.apply(new byte[0])) {
            assertEquals(-1, in.read());
            assertEquals(-1, in.read(new byte[1]));
            assertEquals(-1, in.read(new byte[1], 0, 1));
        }
    }

    /**
     * Tests {@link InputStream#skip(long)} with several step sizes.
     *
     * @throws Exception if a test fails or the stream throws an exception
     */
    public void testSkip() throws Exception {
        for (int step : config.chunkSizes()) {
            byte[] data = randomBytes(step * 3 + 5);
            try (InputStream in = factory.apply(data)) {
                assertEquals(0, in.skip(0));
                assertEquals(0, in.skip(-1));
                int position = 0;
                while (position < data.length) {
                    int toSkip = Math.min(step, data.length - position);
                    long skipped = in.skip(toSkip);
                    assertTrue(skipped >= 0);
                    assertTrue(skipped <= toSkip);
                    position += (int) skipped;
                    if (position < data.length) {
                        assertEquals(data[position] & 0xFF, in.read());
                        position++;
                    }
                }
                assertEquals(0, in.skip(1));
                assertEquals(-1, in.read());
            }
        }
    }

    /**
     * Tests {@link InputStream#available()} after every single read.
     *
     * @throws Exception if a test fails or the stream throws an exception
     */
    public void testAvailable() throws Exception {
        byte[] data = randomBytes(config.dataSize());
        try (InputStream in = factory.apply(data)) {
            int remaining = data.length;
            while (remaining > 0) {
                int available = in.available();
                if (config.exactAvailable()) {
                    assertEquals(remaining, available);
                } else {
                    assertTrue(available <= remaining);
                }
                assertEquals(data[data.length - remaining] & 0xFF, in.read());
                remaining--;
            }
            assertEquals(-1, in.read());
            int available = in.available();
            assertTrue(available >= 0);
        }
    }

    /**
     * Tests {@link InputStream#mark(int)} and {@link InputStream#reset()} with several distances.
     *
     * @throws Exception if a test fails or the stream throws an exception
     */
    public void testMarkReset() throws Exception {
        byte[] data = randomBytes(config.dataSize());
        if (!markSupported(data)) {
            if (config.resetWithoutMarkThrows()) {
                try (InputStream in = factory.apply(data)) {
                    assertThrows(IOException.class, in::reset);
                }
            }
            return;
        }
        try (InputStream in = factory.apply(data)) {
            int position = 0;
            for (int distance : new int[]{1, 2, 3, 7}) {
                if (distance > data.length - position) {
                    break;
                }
                in.mark(data.length);
                for (int i = 0; i < distance; i++) {
                    assertEquals(data[position + i] & 0xFF, in.read());
                }
                in.reset();
                for (int i = 0; i < distance; i++) {
                    assertEquals(data[position + i] & 0xFF, in.read());
                }
                position += distance;
            }
        }
    }

    /**
     * Tests interleaved read, skip, available and mark/reset operations.
     *
     * @throws Exception if a test fails or the stream throws an exception
     */
    public void testMixedOperations() throws Exception {
        byte[] data = randomBytes(config.dataSize());
        try (InputStream in = factory.apply(data)) {
            int position = 0;
            while (position + 4 < data.length) {
                assertEquals(data[position] & 0xFF, in.read());
                position++;
                assertEquals(data[position] & 0xFF, in.read());
                position++;
                long skipped = in.skip(2);
                assertTrue(skipped >= 0);
                assertTrue(skipped <= 2);
                position += (int) skipped;
                int available = in.available();
                assertTrue(available >= 0);
                assertTrue(available <= data.length - position);
                if (in.markSupported()) {
                    in.mark(data.length);
                    assertEquals(data[position] & 0xFF, in.read());
                    in.reset();
                    assertEquals(data[position] & 0xFF, in.read());
                } else {
                    assertEquals(data[position] & 0xFF, in.read());
                }
                position++;
            }
        }
    }

    /**
     * Tests {@link InputStream#close()}.
     *
     * @throws Exception if a test fails or the stream throws an exception
     */
    public void testClose() throws Exception {
        InputStream in = factory.apply(new byte[8]);
        in.close();
        in.close();
        if (config.closeable()) {
            assertThrows(IOException.class, in::read);
            assertThrows(IOException.class, () -> in.read(new byte[1]));
            assertThrows(IOException.class, () -> in.read(new byte[1], 0, 1));
        }
    }

    private boolean markSupported(byte @Nonnull [] data) throws IOException {
        try (InputStream in = factory.apply(data)) {
            return in.markSupported();
        }
    }
}
