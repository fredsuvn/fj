package internal.test.io.tester;

import static internal.test.FjTester.*;

import space.sunqian.annotation.Nonnull;

import java.io.IOException;
import java.io.Reader;
import java.nio.CharBuffer;
import java.util.Arrays;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Contract tester for {@link Reader} implementations.
 *
 * <p>The factory receives the data that the created reader should provide, and must return a new reader positioned at
 * the beginning of that data for every invocation. The capability flags of the {@link TesterConfig} describe the
 * behavior of the implementation under test:
 * <ul>
 *     <li>{@code exactReady}: {@link Reader#ready()} returns {@code true} exactly while data remains;</li>
 *     <li>{@code closeable}: reading after {@link Reader#close()} throws {@link IOException};</li>
 *     <li>{@code resetWithoutMarkThrows}: {@link Reader#reset()} throws {@link IOException} if no mark was set.</li>
 * </ul>
 *
 * @author sunqian
 */
public class ReaderTester {

    private static final char SENTINEL = '?';

    private final @Nonnull Function<char @Nonnull [], @Nonnull Reader> factory;
    private @Nonnull TesterConfig config = TesterConfig.defaults();

    /**
     * Creates a tester with the default configuration.
     *
     * @param factory the factory creating a new reader from the given data
     */
    public ReaderTester(@Nonnull Function<char @Nonnull [], @Nonnull Reader> factory) {
        this.factory = factory;
    }

    /**
     * Sets the configuration used by the tests.
     *
     * @param config the configuration
     * @return this tester itself
     */
    public @Nonnull ReaderTester config(@Nonnull TesterConfig config) {
        this.config = config;
        return this;
    }

    /**
     * Runs all contract tests.
     *
     * @throws Exception if a test fails or the reader throws an exception
     */
    public void testAll() throws Exception {
        testReadSingle();
        testReadArray();
        testReadArrayRange();
        testReadIntoBuffer();
        testReadEdgeCases();
        testEof();
        testSkip();
        testReady();
        testMarkReset();
        testMixedOperations();
        testClose();
    }

    /**
     * Tests {@link Reader#read()} until the end of the data.
     *
     * @throws Exception if a test fails or the reader throws an exception
     */
    public void testReadSingle() throws Exception {
        char[] data = randomChars(config.dataSize());
        try (Reader in = factory.apply(data)) {
            for (char value : data) {
                assertEquals(value, in.read());
            }
            assertEquals(-1, in.read());
            assertEquals(-1, in.read());
        }
    }

    /**
     * Tests {@link Reader#read(char[])} with several chunk sizes until the end of the data.
     *
     * @throws Exception if a test fails or the reader throws an exception
     */
    public void testReadArray() throws Exception {
        char[] data = randomChars(config.dataSize());
        for (int chunkSize : config.chunkSizes()) {
            char[] result = new char[data.length];
            int position = 0;
            try (Reader in = factory.apply(data)) {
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
     * Tests {@link Reader#read(char[], int, int)} with several offsets and chunk sizes.
     *
     * @throws Exception if a test fails or the reader throws an exception
     */
    public void testReadArrayRange() throws Exception {
        char[] data = randomChars(config.dataSize());
        for (int offset : config.offsets()) {
            for (int chunkSize : config.chunkSizes()) {
                char[] result = new char[data.length + offset * 2];
                Arrays.fill(result, SENTINEL);
                int position = 0;
                try (Reader in = factory.apply(data)) {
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
     * Tests {@link Reader#read(CharBuffer)} with several buffer sizes and positions.
     *
     * @throws Exception if a test fails or the reader throws an exception
     */
    public void testReadIntoBuffer() throws Exception {
        char[] data = randomChars(config.dataSize());
        for (int capacity : config.chunkSizes()) {
            char[] buffer = new char[capacity];
            int position = 0;
            try (Reader in = factory.apply(data)) {
                while (position < data.length) {
                    Arrays.fill(buffer, SENTINEL);
                    CharBuffer target = CharBuffer.wrap(buffer);
                    int read = in.read(target);
                    assertTrue(read > 0);
                    assertEquals(read, target.position());
                    for (int i = 0; i < read; i++) {
                        assertEquals(data[position + i], buffer[i]);
                    }
                    for (int i = read; i < buffer.length; i++) {
                        assertEquals(SENTINEL, buffer[i]);
                    }
                    position += read;
                }
            }
            assertEquals(data.length, position);
        }
    }

    /**
     * Tests the edge cases of the read methods: zero length, null array and illegal bounds.
     *
     * @throws Exception if a test fails or the reader throws an exception
     */
    public void testReadEdgeCases() throws Exception {
        try (Reader in = factory.apply(randomChars(16))) {
            assertEquals(0, in.read(new char[0]));
            assertEquals(0, in.read(new char[10], 0, 0));
            assertEquals(0, in.read(new char[10], 10, 0));
            assertThrows(IndexOutOfBoundsException.class, () -> in.read(new char[10], 2, -1));
            assertThrows(IndexOutOfBoundsException.class, () -> in.read(new char[10], -2, 1));
            assertThrows(IndexOutOfBoundsException.class, () -> in.read(new char[10], 9, 2));
            assertThrows(IndexOutOfBoundsException.class, () -> in.read(new char[1], 0, 2));
            assertThrows(NullPointerException.class, () -> in.read((char[]) null));
            assertThrows(NullPointerException.class, () -> in.read((char[]) null, 0, 1));
        }
    }

    /**
     * Tests reading at the end of empty data.
     *
     * @throws Exception if a test fails or the reader throws an exception
     */
    public void testEof() throws Exception {
        try (Reader in = factory.apply(new char[0])) {
            assertEquals(-1, in.read());
            assertEquals(-1, in.read(new char[1]));
            assertEquals(-1, in.read(new char[1], 0, 1));
        }
    }

    /**
     * Tests {@link Reader#skip(long)} with several step sizes.
     *
     * @throws Exception if a test fails or the reader throws an exception
     */
    public void testSkip() throws Exception {
        for (int step : config.chunkSizes()) {
            char[] data = randomChars(step * 3 + 5);
            try (Reader in = factory.apply(data)) {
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
                        assertEquals(data[position], in.read());
                        position++;
                    }
                }
                assertEquals(0, in.skip(1));
                assertEquals(-1, in.read());
            }
        }
    }

    /**
     * Tests {@link Reader#ready()} after every single read.
     *
     * @throws Exception if a test fails or the reader throws an exception
     */
    public void testReady() throws Exception {
        char[] data = randomChars(config.dataSize());
        try (Reader in = factory.apply(data)) {
            int remaining = data.length;
            while (remaining > 0) {
                if (config.exactReady()) {
                    assertTrue(in.ready());
                } else {
                    assertDoesNotThrow(in::ready);
                }
                assertEquals(data[data.length - remaining], in.read());
                remaining--;
            }
            if (config.exactReady()) {
                assertFalse(in.ready());
            }
        }
    }

    /**
     * Tests {@link Reader#mark(int)} and {@link Reader#reset()} with several distances.
     *
     * @throws Exception if a test fails or the reader throws an exception
     */
    public void testMarkReset() throws Exception {
        char[] data = randomChars(config.dataSize());
        if (!markSupported(data)) {
            if (config.resetWithoutMarkThrows()) {
                try (Reader in = factory.apply(data)) {
                    assertThrows(IOException.class, in::reset);
                }
            }
            return;
        }
        try (Reader in = factory.apply(data)) {
            int position = 0;
            for (int distance : new int[]{1, 2, 3, 7}) {
                if (distance > data.length - position) {
                    break;
                }
                in.mark(data.length);
                for (int i = 0; i < distance; i++) {
                    assertEquals(data[position + i], in.read());
                }
                in.reset();
                for (int i = 0; i < distance; i++) {
                    assertEquals(data[position + i], in.read());
                }
                position += distance;
            }
        }
    }

    /**
     * Tests interleaved read, skip, ready and mark/reset operations.
     *
     * @throws Exception if a test fails or the reader throws an exception
     */
    public void testMixedOperations() throws Exception {
        char[] data = randomChars(config.dataSize());
        try (Reader in = factory.apply(data)) {
            int position = 0;
            while (position + 4 < data.length) {
                assertEquals(data[position], in.read());
                position++;
                assertEquals(data[position], in.read());
                position++;
                long skipped = in.skip(2);
                assertTrue(skipped >= 0);
                assertTrue(skipped <= 2);
                position += (int) skipped;
                assertDoesNotThrow(in::ready);
                if (in.markSupported()) {
                    in.mark(data.length);
                    assertEquals(data[position], in.read());
                    in.reset();
                    assertEquals(data[position], in.read());
                } else {
                    assertEquals(data[position], in.read());
                }
                position++;
            }
        }
    }

    /**
     * Tests {@link Reader#close()}.
     *
     * @throws Exception if a test fails or the reader throws an exception
     */
    public void testClose() throws Exception {
        Reader in = factory.apply(new char[8]);
        in.close();
        in.close();
        if (config.closeable()) {
            assertThrows(IOException.class, in::read);
            assertThrows(IOException.class, () -> in.read(new char[1]));
            assertThrows(IOException.class, () -> in.read(new char[1], 0, 1));
        }
    }

    private boolean markSupported(char @Nonnull [] data) throws IOException {
        try (Reader in = factory.apply(data)) {
            return in.markSupported();
        }
    }
}
