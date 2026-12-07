package internal.test.io.tester;

import internal.test.FjTester;
import static internal.test.FjTester.*;

import space.sunqian.annotation.Nonnull;

import java.io.IOException;
import java.io.OutputStream;
import java.util.Arrays;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Contract tester for {@link OutputStream} implementations.
 *
 * <p>The stream factory returns a new stream for every invocation, and the content supplier returns the bytes written
 * by the most recently created stream. The capability flag describes the behavior of the implementation under test:
 * {@code closeable} means writing after {@link OutputStream#close()} throws {@link IOException}.
 *
 * @author sunqian
 */
public class OutputStreamTester {

    private final @Nonnull Supplier<@Nonnull OutputStream> factory;
    private final @Nonnull Supplier<byte @Nonnull []> content;
    private final boolean closeable;

    /**
     * Creates a tester with the default capability flag: {@code closeable = true}.
     *
     * @param factory the factory creating a new stream
     * @param content the supplier returning the bytes written by the most recently created stream
     */
    public OutputStreamTester(
        @Nonnull Supplier<@Nonnull OutputStream> factory, @Nonnull Supplier<byte @Nonnull []> content
    ) {
        this(factory, content, true);
    }

    /**
     * Creates a tester with the given capability flag.
     *
     * @param factory   the factory creating a new stream
     * @param content   the supplier returning the bytes written by the most recently created stream
     * @param closeable whether writing after close throws {@link IOException}
     */
    public OutputStreamTester(
        @Nonnull Supplier<@Nonnull OutputStream> factory,
        @Nonnull Supplier<byte @Nonnull []> content,
        boolean closeable
    ) {
        this.factory = factory;
        this.content = content;
        this.closeable = closeable;
    }

    /**
     * Runs all contract tests.
     *
     * @throws Exception if a test fails or the stream throws an exception
     */
    public void testAll() throws Exception {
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
    public void testWriteSingle() throws Exception {
        byte[] data = randomBytes(1024);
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
    public void testWriteArray() throws Exception {
        byte[] data = randomBytes(1024);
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
    public void testWriteArrayRange() throws Exception {
        byte[] data = randomBytes(256);
        for (int offset : new int[]{1, 3, 7}) {
            for (int chunkSize : new int[]{1, 5, 64}) {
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
    public void testWriteEdgeCases() throws Exception {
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
    public void testFlush() throws Exception {
        byte[] data = randomBytes(256);
        try (OutputStream out = factory.get()) {
            int position = 0;
            for (int chunkSize : new int[]{1, 2, 7, 64}) {
                while (position < data.length) {
                    int length = Math.min(chunkSize, data.length - position);
                    out.write(data, position, length);
                    out.flush();
                    position += length;
                }
            }
        }
        assertArrayEquals(data, content.get());
    }

    /**
     * Tests {@link OutputStream#close()}.
     *
     * @throws Exception if a test fails or the stream throws an exception
     */
    public void testClose() throws Exception {
        OutputStream out = factory.get();
        out.close();
        out.close();
        if (closeable) {
            assertThrows(IOException.class, () -> out.write(1));
            assertThrows(IOException.class, () -> out.write(new byte[1]));
            assertThrows(IOException.class, () -> out.write(new byte[1], 0, 1));
        }
    }
}
