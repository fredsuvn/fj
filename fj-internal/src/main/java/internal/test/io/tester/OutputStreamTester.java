package internal.test.io.tester;

import space.sunqian.annotation.Nonnull;

import java.io.IOException;
import java.io.OutputStream;
import java.util.Arrays;
import java.util.function.Supplier;

import static internal.test.FjTester.randomBytes;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Contract tester for {@link OutputStream} implementations.
 *
 * <p>The stream factory returns a new stream for every invocation, and the content supplier returns the bytes
 * written by the most recently created stream. The capability flag passed through {@link IOTester} describes the
 * behavior of the implementation under test: {@code closeable} means writing after {@link OutputStream#close()} throws
 * {@link IOException}.
 *
 * @author sunqian
 */
final class OutputStreamTester {

    private final @Nonnull Supplier<@Nonnull OutputStream> factory;
    private final @Nonnull Supplier<byte @Nonnull []> content;
    private final @Nonnull Settings settings;

    OutputStreamTester(
        @Nonnull Supplier<@Nonnull OutputStream> factory,
        @Nonnull Supplier<byte @Nonnull []> content,
        @Nonnull Settings settings
    ) {
        this.factory = factory;
        this.content = content;
        this.settings = settings;
    }

    void runAll() throws Exception {
        testWriteSingle();
        testWriteArray();
        testWriteArrayRange();
        testWriteEdgeCases();
        testFlush();
        testClose();
    }

    /**
     * Tests {@link OutputStream#write(int)}.
     *
     * @throws Exception if a test fails or the stream throws an exception
     */
    private void testWriteSingle() throws Exception {
        byte[] data = randomBytes(settings.dataSize());
        try (OutputStream out = factory.get()) {
            for (byte value : data) {
                out.write(value);
            }
        }
        assertArrayEquals(data, content.get());
    }

    /**
     * Tests {@link OutputStream#write(byte[])}.
     *
     * @throws Exception if a test fails or the stream throws an exception
     */
    private void testWriteArray() throws Exception {
        byte[] data = randomBytes(settings.dataSize());
        try (OutputStream out = factory.get()) {
            out.write(data);
        }
        assertArrayEquals(data, content.get());
    }

    /**
     * Tests {@link OutputStream#write(byte[], int, int)} with a non-zero offset.
     *
     * @throws Exception if a test fails or the stream throws an exception
     */
    private void testWriteArrayRange() throws Exception {
        byte[] data = randomBytes(settings.dataSize());
        for (int offset : settings.offsets()) {
            if (offset > data.length) {
                continue;
            }
            for (int chunkSize : settings.chunkSizes()) {
                try (OutputStream out = factory.get()) {
                    int position = offset;
                    while (position < data.length) {
                        int length = Math.min(chunkSize, data.length - position);
                        out.write(data, position, length);
                        position += length;
                    }
                }
                assertArrayEquals(
                    Arrays.copyOfRange(data, offset, data.length),
                    content.get()
                );
            }
        }
    }

    /**
     * Tests the edge cases of the write methods: zero length, null array and illegal bounds.
     *
     * @throws Exception if a test fails or the stream throws an exception
     */
    private void testWriteEdgeCases() throws Exception {
        try (OutputStream out = factory.get()) {
            out.write(new byte[0]);
            out.write(new byte[10], 0, 0);
            assertThrows(IndexOutOfBoundsException.class, () -> out.write(new byte[10], 2, -1));
            assertThrows(IndexOutOfBoundsException.class, () -> out.write(new byte[10], -2, 1));
            assertThrows(IndexOutOfBoundsException.class, () -> out.write(new byte[1], 0, 2));
            assertThrows(NullPointerException.class, () -> out.write(null));
            assertThrows(NullPointerException.class, () -> out.write(null, 0, 1));
        }
        assertEquals(0, content.get().length);
    }

    /**
     * Tests {@link OutputStream#flush()}.
     *
     * @throws Exception if a test fails or the stream throws an exception
     */
    private void testFlush() throws Exception {
        byte[] data = randomBytes(settings.dataSize());
        int[] chunkSizes = settings.chunkSizes();
        try (OutputStream out = factory.get()) {
            int position = 0;
            for (int i = 0; position < data.length; i++) {
                int length = Math.min(chunkSizes[i % chunkSizes.length], data.length - position);
                out.write(data, position, length);
                out.flush();
                position += length;
            }
        }
        assertArrayEquals(data, content.get());
    }

    /**
     * Tests {@link OutputStream#close()}.
     *
     * @throws Exception if a test fails or the stream throws an exception
     */
    private void testClose() throws Exception {
        OutputStream out = factory.get();
        out.close();
        out.close();
        if (settings.closeable()) {
            assertThrows(IOException.class, () -> out.write(1));
            assertThrows(IOException.class, () -> out.write(new byte[1]));
            assertThrows(IOException.class, () -> out.write(new byte[1], 0, 1));
        }
    }
}
