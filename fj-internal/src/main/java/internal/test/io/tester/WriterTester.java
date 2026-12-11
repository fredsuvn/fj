package internal.test.io.tester;

import static internal.test.FjTester.*;

import space.sunqian.annotation.Nonnull;

import java.io.IOException;
import java.io.Writer;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Contract tester for {@link Writer} implementations.
 *
 * <p>The writer factory returns a new writer for every invocation, and the content supplier returns the characters
 * written by the most recently created writer. The capability flag of the {@link TesterConfig} describes the behavior
 * of the implementation under test: {@code closeable} means writing after {@link Writer#close()} throws
 * {@link IOException}.
 *
 * @author sunqian
 */
public class WriterTester {

    private final @Nonnull Supplier<@Nonnull Writer> factory;
    private final @Nonnull Supplier<@Nonnull String> content;
    private @Nonnull TesterConfig config = TesterConfig.defaults();

    /**
     * Creates a tester with the default configuration.
     *
     * @param factory the factory creating a new writer
     * @param content the supplier returning the characters written by the most recently created writer
     */
    public WriterTester(@Nonnull Supplier<@Nonnull Writer> factory, @Nonnull Supplier<@Nonnull String> content) {
        this.factory = factory;
        this.content = content;
    }

    /**
     * Sets the configuration used by the tests.
     *
     * @param config the configuration
     * @return this tester itself
     */
    public @Nonnull WriterTester config(@Nonnull TesterConfig config) {
        this.config = config;
        return this;
    }

    /**
     * Runs all contract tests.
     *
     * @throws Exception if a test fails or the writer throws an exception
     */
    public void testAll() throws Exception {
        testWriteChar();
        testWriteChars();
        testWriteCharsRange();
        testWriteString();
        testWriteStringRange();
        testAppend();
        testWriteEdgeCases();
        testFlush();
        testClose();
    }

    /**
     * Tests {@link Writer#write(int)}.
     *
     * @throws Exception if a test fails or the writer throws an exception
     */
    public void testWriteChar() throws Exception {
        char[] data = randomChars(config.dataSize());
        try (Writer out = factory.get()) {
            for (char value : data) {
                out.write(value);
            }
        }
        assertContent(data, 0, data.length);
    }

    /**
     * Tests {@link Writer#write(char[])}.
     *
     * @throws Exception if a test fails or the writer throws an exception
     */
    public void testWriteChars() throws Exception {
        char[] data = randomChars(config.dataSize());
        try (Writer out = factory.get()) {
            out.write(data);
        }
        assertContent(data, 0, data.length);
    }

    /**
     * Tests {@link Writer#write(char[], int, int)} with a non-zero offset.
     *
     * @throws Exception if a test fails or the writer throws an exception
     */
    public void testWriteCharsRange() throws Exception {
        char[] data = randomChars(config.dataSize());
        for (int offset : config.offsets()) {
            if (offset > data.length) {
                continue;
            }
            for (int chunkSize : config.chunkSizes()) {
                try (Writer out = factory.get()) {
                    int position = offset;
                    while (position < data.length) {
                        int length = Math.min(chunkSize, data.length - position);
                        out.write(data, position, length);
                        position += length;
                    }
                }
                assertContent(data, offset, data.length - offset);
            }
        }
    }

    /**
     * Tests {@link Writer#write(String)}.
     *
     * @throws Exception if a test fails or the writer throws an exception
     */
    public void testWriteString() throws Exception {
        char[] data = randomChars(config.dataSize());
        for (int chunkSize : config.chunkSizes()) {
            try (Writer out = factory.get()) {
                int position = 0;
                while (position < data.length) {
                    int length = Math.min(chunkSize, data.length - position);
                    out.write(new String(data, position, length));
                    position += length;
                }
            }
            assertContent(data, 0, data.length);
        }
    }

    /**
     * Tests {@link Writer#write(String, int, int)} with a non-zero offset.
     *
     * @throws Exception if a test fails or the writer throws an exception
     */
    public void testWriteStringRange() throws Exception {
        char[] data = randomChars(config.dataSize());
        for (int offset : config.offsets()) {
            if (offset > data.length) {
                continue;
            }
            for (int chunkSize : config.chunkSizes()) {
                String string = new String(data);
                try (Writer out = factory.get()) {
                    int position = offset;
                    while (position < data.length) {
                        int length = Math.min(chunkSize, data.length - position);
                        out.write(string, position, length);
                        position += length;
                    }
                }
                assertContent(data, offset, data.length - offset);
            }
        }
    }

    /**
     * Tests the append methods.
     *
     * @throws Exception if a test fails or the writer throws an exception
     */
    public void testAppend() throws Exception {
        try (Writer out = factory.get()) {
            StringBuilder expected = new StringBuilder();
            for (int i = 0; i < 16; i++) {
                out.append((char) ('a' + i));
                expected.append((char) ('a' + i));
                String value = "xy" + i + "zw";
                out.append(value);
                expected.append(value);
                out.append(value, 1, 3);
                expected.append(value, 1, 3);
            }
            assertEquals(expected.toString(), content.get());
        }
    }

    /**
     * Tests the edge cases of the write methods: zero length, null array and illegal bounds.
     *
     * @throws Exception if a test fails or the writer throws an exception
     */
    public void testWriteEdgeCases() throws Exception {
        try (Writer out = factory.get()) {
            out.write(new char[0]);
            out.write(new char[10], 0, 0);
            out.write("");
            out.write("", 0, 0);
            assertThrows(IndexOutOfBoundsException.class, () -> out.write(new char[10], 2, -1));
            assertThrows(IndexOutOfBoundsException.class, () -> out.write(new char[10], -2, 1));
            assertThrows(IndexOutOfBoundsException.class, () -> out.write(new char[1], 0, 2));
            assertThrows(NullPointerException.class, () -> out.write((char[]) null));
            assertThrows(NullPointerException.class, () -> out.write((String) null));
        }
        assertEquals("", content.get());
    }

    /**
     * Tests {@link Writer#flush()}.
     *
     * @throws Exception if a test fails or the writer throws an exception
     */
    public void testFlush() throws Exception {
        char[] data = randomChars(config.dataSize());
        int[] chunkSizes = config.chunkSizes();
        try (Writer out = factory.get()) {
            int position = 0;
            for (int i = 0; position < data.length; i++) {
                int length = Math.min(chunkSizes[i % chunkSizes.length], data.length - position);
                out.write(data, position, length);
                out.flush();
                position += length;
            }
        }
        assertContent(data, 0, data.length);
    }

    /**
     * Tests {@link Writer#close()}.
     *
     * @throws Exception if a test fails or the writer throws an exception
     */
    public void testClose() throws Exception {
        Writer out = factory.get();
        out.close();
        out.close();
        if (config.closeable()) {
            assertThrows(IOException.class, () -> out.write(1));
            assertThrows(IOException.class, () -> out.write("x"));
            assertThrows(IOException.class, () -> out.write(new char[1]));
            assertThrows(IOException.class, () -> out.write(new char[1], 0, 1));
        }
    }

    private void assertContent(char @Nonnull [] data, int offset, int length) {
        assertEquals(new String(data, offset, length), content.get());
    }
}
