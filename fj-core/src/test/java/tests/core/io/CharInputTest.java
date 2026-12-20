package tests.core.io;

import internal.test.io.scripted.ScriptedOp;
import internal.test.io.scripted.ScriptedReader;
import internal.test.throwing.ThrowingAppender;
import org.junit.jupiter.api.Test;
import space.sunqian.annotation.Nonnull;
import space.sunqian.fj.base.chars.CharsKit;
import space.sunqian.fj.io.BufferKit;
import space.sunqian.fj.io.CharChunk;
import space.sunqian.fj.io.CharInput;
import space.sunqian.fj.io.IOKit;
import space.sunqian.fj.io.IORuntimeException;

import java.io.CharArrayReader;
import java.io.CharArrayWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.Reader;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.util.Arrays;
import java.util.function.Supplier;

import static internal.test.FjTester.randomChars;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class CharInputTest {

    private static final int DST_SIZE = 256;

    @Test
    public void testReadChars() throws Exception {
        testReadChars(0, 1);
        testReadChars(1, 1);
        testReadChars(32, 1);
        testReadChars(32, 16);
        testReadChars(32, 32);
        testReadChars(32, 64);
        testReadChars(128, 16);
        testReadChars(128, 33);
        testReadChars(128, 111);
        testReadChars(128, 128);
        testReadChars(128, 129);
        testReadChars(128, 1024);

        // error
        testReadCharsError();
    }

    private void testReadCharsError() throws Exception {
        ScriptedReader tr = new ScriptedReader(new char[10]);
        tr.nextOp(ScriptedOp.ioException(), 99);
        assertThrows(IORuntimeException.class, () -> CharInput.from(tr).skip(100));
    }

    private void testReadChars(int dataSize, int readSize) throws Exception {
        char[] data = randomChars(dataSize);

        // reader
        testCharInputFromReader(data, readSize);

        // char array
        testCharInputFromCharArray(data, readSize);

        // char sequence
        testCharInputFromCharSequence(data, readSize);

        // buffer
        testCharInputFromBuffer(data, readSize);

        // limited
        testCharInputWithLimit(data, readSize);
    }

    private void testCharInputFromReader(char[] data, int readSize) throws Exception {
        testReadChars(CharInput.from(new CharArrayReader(data)), data, readSize, false);
        testSkipChars(CharInput.from(new CharArrayReader(data)), data, readSize);
        testReadChars(CharInput.from(new ScriptedReader(data).maxReadSize(1)), data, readSize, false);
        testSkipChars(CharInput.from(new ScriptedReader(data).maxReadSize(1)), data, readSize);
        ScriptedReader tr = new ScriptedReader(data);
        tr.nextOp(ScriptedOp.readZero());
        testSkipChars(CharInput.from(tr), data, readSize);
    }

    private void testCharInputFromCharArray(char[] data, int readSize) throws Exception {
        testReadChars(CharInput.from(data), data, readSize, true);
        testSkipChars(CharInput.from(data), data, readSize);
        char[] dataPadding = new char[data.length + 66];
        System.arraycopy(data, 0, dataPadding, 33, data.length);
        testReadChars(
            CharInput.from(dataPadding, 33, data.length),
            Arrays.copyOfRange(dataPadding, 33, 33 + data.length),
            readSize, true
        );
        testSkipChars(CharInput.from(dataPadding, 33, data.length), data, readSize);
    }

    private void testCharInputFromCharSequence(char[] data, int readSize) throws Exception {
        String dataStr = new String(data);
        testReadChars(CharInput.from(dataStr), data, readSize, true);
        testSkipChars(CharInput.from(data), data, readSize);
        char[] dataPadding = new char[data.length + 66];
        System.arraycopy(data, 0, dataPadding, 33, data.length);
        String dataStrPadding = new String(dataPadding);
        testReadChars(
            CharInput.from(dataStrPadding, 33, 33 + data.length),
            Arrays.copyOfRange(dataPadding, 33, 33 + data.length),
            readSize, true
        );
        testSkipChars(CharInput.from(dataStrPadding, 33, 33 + data.length), data, readSize);
    }

    private void testCharInputFromBuffer(char[] data, int readSize) throws Exception {
        testReadChars(CharInput.from(CharBuffer.wrap(data)), data, readSize, true);
        testSkipChars(CharInput.from(CharBuffer.wrap(data)), data, readSize);
    }

    private void testCharInputWithLimit(char[] data, int readSize) throws Exception {
        testReadChars(
            CharInput.from(data).limited(data.length),
            data,
            readSize, true
        );
        testSkipChars(
            CharInput.from(data),
            data,
            readSize
        );
        testReadChars(
            CharInput.from(data).limited(data.length + 5),
            data,
            readSize, true
        );
        testSkipChars(
            CharInput.from(data).limited(data.length + 5),
            data,
            readSize
        );
        testReadChars(
            CharInput.from(new CharArrayReader(data)).limited(data.length + 5),
            data,
            readSize, false
        );
        testSkipChars(
            CharInput.from(new CharArrayReader(data)).limited(data.length + 5),
            data,
            readSize
        );
        if (data.length > 5) {
            testReadChars(
                CharInput.from(data).limited(data.length - 5),
                Arrays.copyOf(data, data.length - 5),
                readSize, true
            );
            testSkipChars(
                CharInput.from(data).limited(data.length - 5),
                Arrays.copyOf(data, data.length - 5),
                readSize
            );
        }
    }

    private void testReadChars(CharInput reader, char[] data, int readSize, boolean preKnown) {
        assertFalse(reader.read(0).end());
        assertFalse(reader.read(0).data().hasRemaining());
        int hasRead = 0;
        while (hasRead < data.length) {
            CharChunk segment = reader.read(readSize);
            int actualLen = Math.min(readSize, data.length - hasRead);
            assertArrayEquals(
                BufferKit.copyContent(segment.data()),
                Arrays.copyOfRange(data, hasRead, hasRead + actualLen)
            );
            hasRead += actualLen;
            if (hasRead >= data.length) {
                if (actualLen < readSize) {
                    assertTrue(segment.end());
                } else {
                    assertEquals(segment.end(), preKnown);
                }
            }
        }
        assertFalse(reader.read(0).end());
        assertFalse(reader.read(0).data().hasRemaining());
        assertTrue(reader.read(1).end());
        assertFalse(reader.read(1).data().hasRemaining());
    }

    private void testSkipChars(CharInput reader, char[] data, int readSize) {
        assertEquals(0, reader.skip(0));
        int hasRead = 0;
        while (hasRead < data.length) {
            long skipped = reader.skip(readSize);
            int actualLen = Math.min(readSize, data.length - hasRead);
            assertEquals(skipped, actualLen);
            hasRead += actualLen;
        }
        assertEquals(0, reader.skip(0));
        assertEquals(0, reader.skip(1));
    }

    @Test
    public void testReadCharsTo() {
        testReadCharsTo(0, 0);
        testReadCharsTo(0, 1);
        testReadCharsTo(1, 1);
        testReadCharsTo(2, 2);
        testReadCharsTo(64, 1);
        testReadCharsTo(64, 33);
        testReadCharsTo(64, 64);
        testReadCharsTo(64, 111);
        testReadCharsTo(111, 77);
        testReadCharsTo(111, 111);
        testReadCharsTo(111, 333);
        testReadCharsTo(DST_SIZE, DST_SIZE);
        testReadCharsTo(DST_SIZE, DST_SIZE + 6);
        testReadCharsTo(DST_SIZE, DST_SIZE - 6);
    }

    private void testReadCharsTo(int dataSize, int readSize) {
        char[] data = randomChars(dataSize);
        char[] dataPadding = new char[data.length + 66];
        System.arraycopy(data, 0, dataPadding, 33, data.length);
        {
            // reader
            testReadCharsTo(() -> CharInput.from(new CharArrayReader(data)), data, readSize);
            testReadCharsTo(() -> CharInput.from(new ScriptedReader(data).maxReadSize(1)), data, readSize);
        }
        {
            // char array
            testReadCharsTo(() -> CharInput.from(data), data, readSize);
            testReadCharsTo(() -> CharInput.from(dataPadding, 33, data.length), data, readSize);
        }
        {
            // char sequence
            testReadCharsTo(() -> CharInput.from(new String(data)), data, readSize);
            testReadCharsTo(() -> CharInput.from(new String(dataPadding), 33, 33 + data.length), data, readSize);
        }
        {
            // char buffer
            testReadCharsTo(() -> CharInput.from(CharBuffer.wrap(data)), data, readSize);
            testReadCharsTo(() -> CharInput.from(BufferKit.copyDirect(data)), data, readSize);
        }
        {
            // limited
            testReadCharsTo(() ->
                CharInput.from(new CharArrayReader(data)).limited(data.length), data, readSize);
            testReadCharsTo(() ->
                CharInput.from(new CharArrayReader(data)).limited(data.length + 5), data, readSize);
            if (data.length > 5) {
                testReadCharsTo(() ->
                        CharInput.from(new CharArrayReader(data)).limited(data.length - 5),
                    Arrays.copyOf(data, data.length - 5),
                    readSize
                );
            }
        }
    }

    private void testReadCharsTo(Supplier<CharInput> supplier, char[] data, int readSize) {
        {
            // to writer
            CharArrayWriter builder = new CharArrayWriter();
            if (data.length == 0) {
                CharInput reader = supplier.get();
                assertEquals(-1, reader.readTo(builder));
                assertEquals(0, reader.readTo(builder, 0));
                reader.close();
                assertEquals(0, reader.readTo(builder, 0));
            } else {
                CharInput reader = supplier.get();
                assertEquals(0, reader.readTo(builder, 0));
                if (reader.markSupported()) {
                    reader.mark();
                }
                long hasRead = reader.readTo(builder, readSize);
                assertEquals(hasRead, Math.min(readSize, data.length));
                long restLen = data.length - hasRead;
                assertEquals(reader.readTo(builder), restLen == 0 ? -1 : restLen);
                assertArrayEquals(builder.toCharArray(), data);
                if (reader.markSupported()) {
                    reader.reset();
                    builder.reset();
                    hasRead = reader.readTo(builder, readSize);
                    assertEquals(hasRead, Math.min(readSize, data.length));
                    restLen = data.length - hasRead;
                    assertEquals(reader.readTo(builder), restLen == 0 ? -1 : restLen);
                    assertArrayEquals(builder.toCharArray(), data);
                }
                assertEquals(-1, reader.readTo(builder));
                assertEquals(-1, reader.readTo(builder, 66));
                reader.close();
                assertEquals(0, reader.readTo(builder, 0));
            }
            // error
            assertThrows(IllegalArgumentException.class, () -> supplier.get().readTo(builder, -1));
            if (data.length > 0) {
                assertThrows(IORuntimeException.class, () -> supplier.get().readTo(new ThrowingAppender()));
                assertThrows(IORuntimeException.class, () -> supplier.get().readTo(new ThrowingAppender(), 1));
            }
        }
        {
            // to char array full
            if (data.length == 0) {
                CharInput reader = supplier.get();
                assertEquals(0, reader.readTo(new char[0]));
                assertEquals(-1, reader.readTo(new char[1]));
                reader.close();
                assertEquals(0, reader.readTo(new char[0]));
            } else {
                CharInput reader = supplier.get();
                assertEquals(0, reader.readTo(new char[0]));
                char[] dst = new char[DST_SIZE];
                if (reader.markSupported()) {
                    reader.mark();
                }
                int actualLen = reader.readTo(dst);
                assertEquals(actualLen, Math.min(data.length, DST_SIZE));
                assertArrayEquals(Arrays.copyOf(dst, actualLen), Arrays.copyOf(data, actualLen));
                if (reader.markSupported()) {
                    reader.reset();
                    dst = new char[DST_SIZE];
                    actualLen = reader.readTo(dst);
                    assertEquals(actualLen, Math.min(data.length, DST_SIZE));
                    assertArrayEquals(Arrays.copyOf(dst, actualLen), Arrays.copyOf(data, actualLen));
                }
                // read all
                reader = supplier.get();
                dst = new char[data.length];
                assertEquals(reader.readTo(dst), data.length);
                assertArrayEquals(dst, data);
                assertEquals(-1, reader.readTo(new char[1]));
                reader.close();
                assertEquals(0, reader.readTo(new char[0]));
            }
        }
        {
            // to char array offset
            if (data.length == 0) {
                CharInput reader = supplier.get();
                assertEquals(0, reader.readTo(new char[0], 0, 0));
                assertEquals(-1, reader.readTo(new char[1], 0, 1));
                reader.close();
                assertEquals(0, reader.readTo(new char[0], 0, 0));
            } else {
                CharInput reader = supplier.get();
                assertEquals(0, reader.readTo(new char[0], 0, 0));
                char[] dst = new char[DST_SIZE + 6];
                if (reader.markSupported()) {
                    reader.mark();
                }
                int actualLen = reader.readTo(dst, 3, Math.min(readSize, DST_SIZE));
                assertEquals(actualLen, minSize(data.length, readSize, DST_SIZE));
                assertArrayEquals(Arrays.copyOfRange(dst, 3, 3 + actualLen), Arrays.copyOf(data, actualLen));
                if (reader.markSupported()) {
                    reader.reset();
                    dst = new char[DST_SIZE + 6];
                    actualLen = reader.readTo(dst, 3, Math.min(readSize, DST_SIZE));
                    assertEquals(actualLen, minSize(data.length, readSize, DST_SIZE));
                    assertArrayEquals(Arrays.copyOfRange(dst, 3, 3 + actualLen), Arrays.copyOf(data, actualLen));
                }
                // read all
                reader = supplier.get();
                dst = new char[data.length + 2];
                assertEquals(reader.readTo(dst, 1, data.length), data.length);
                assertArrayEquals(Arrays.copyOfRange(dst, 1, 1 + data.length), data);
                assertEquals(-1, reader.readTo(new char[1], 0, 1));
                reader.close();
                assertEquals(0, reader.readTo(new char[0], 0, 0));
            }
            // error
            assertThrows(IndexOutOfBoundsException.class, () -> supplier.get().readTo(new char[0], 0, -1));
            assertThrows(IndexOutOfBoundsException.class, () -> supplier.get().readTo(new char[0], 0, 1));
        }
        {
            // to buffer full
            if (data.length == 0) {
                CharInput reader = supplier.get();
                assertEquals(0, reader.readTo(CharBuffer.allocate(0)));
                assertEquals(-1, reader.readTo(CharBuffer.allocate(1)));
                assertEquals(0, reader.readTo(BufferKit.directCharBuffer(0)));
                assertEquals(-1, reader.readTo(BufferKit.directCharBuffer(1)));
                reader.close();
                assertEquals(0, reader.readTo(CharBuffer.allocate(0)));
                assertEquals(0, reader.readTo(BufferKit.directCharBuffer(0)));
            } else {
                CharInput reader = supplier.get();
                assertEquals(0, reader.readTo(CharBuffer.allocate(0)));
                assertEquals(0, reader.readTo(BufferKit.directCharBuffer(0)));
                CharBuffer dst = CharBuffer.allocate(DST_SIZE);
                if (reader.markSupported()) {
                    reader.mark();
                }
                int actualLen = reader.readTo(dst);
                assertEquals(actualLen, Math.min(data.length, DST_SIZE));
                dst.flip();
                assertArrayEquals(BufferKit.copyContent(dst), Arrays.copyOf(data, actualLen));
                if (reader.markSupported()) {
                    reader.reset();
                    dst = BufferKit.directCharBuffer(DST_SIZE);
                    actualLen = reader.readTo(dst);
                    assertEquals(actualLen, Math.min(data.length, DST_SIZE));
                    dst.flip();
                    assertArrayEquals(BufferKit.copyContent(dst), Arrays.copyOf(data, actualLen));
                }
                // read all
                reader = supplier.get();
                dst = CharBuffer.allocate(data.length);
                assertEquals(reader.readTo(dst), data.length);
                dst.flip();
                assertArrayEquals(BufferKit.copyContent(dst), data);
                assertEquals(-1, reader.readTo(CharBuffer.allocate(1)));
                assertEquals(-1, reader.readTo(BufferKit.directCharBuffer(1)));
                reader.close();
                assertEquals(0, reader.readTo(CharBuffer.allocate(0)));
                assertEquals(0, reader.readTo(BufferKit.directCharBuffer(0)));
            }
            // error
            if (data.length > 0) {
                assertThrows(IORuntimeException.class, () ->
                    supplier.get().readTo(CharBuffer.allocate(1).asReadOnlyBuffer()));
                assertThrows(IORuntimeException.class, () ->
                    supplier.get().readTo(BufferKit.directCharBuffer(1).asReadOnlyBuffer()));
            }
        }
        {
            // to buffer offset
            if (data.length == 0) {
                CharInput reader = supplier.get();
                assertEquals(0, reader.readTo(CharBuffer.allocate(1), 0));
                assertEquals(0, reader.readTo(CharBuffer.allocate(0), 1));
                assertEquals(-1, reader.readTo(CharBuffer.allocate(1), 1));
                assertEquals(0, reader.readTo(BufferKit.directCharBuffer(1), 0));
                assertEquals(0, reader.readTo(BufferKit.directCharBuffer(0), 1));
                assertEquals(-1, reader.readTo(BufferKit.directCharBuffer(1), 1));
                reader.close();
                assertEquals(0, reader.readTo(CharBuffer.allocate(1), 0));
                assertEquals(0, reader.readTo(CharBuffer.allocate(0), 1));
                assertEquals(0, reader.readTo(BufferKit.directCharBuffer(1), 0));
                assertEquals(0, reader.readTo(BufferKit.directCharBuffer(0), 1));
            } else {
                CharInput reader = supplier.get();
                assertEquals(0, reader.readTo(CharBuffer.allocate(1), 0));
                assertEquals(0, reader.readTo(CharBuffer.allocate(0), 1));
                assertEquals(0, reader.readTo(BufferKit.directCharBuffer(1), 0));
                assertEquals(0, reader.readTo(BufferKit.directCharBuffer(0), 1));
                CharBuffer dst = CharBuffer.allocate(DST_SIZE);
                if (reader.markSupported()) {
                    reader.mark();
                }
                int actualLen = reader.readTo(dst, readSize);
                assertEquals(actualLen, minSize(data.length, readSize, DST_SIZE));
                dst.flip();
                assertArrayEquals(BufferKit.copyContent(dst), Arrays.copyOf(data, actualLen));
                if (reader.markSupported()) {
                    reader.reset();
                    dst = BufferKit.directCharBuffer(DST_SIZE);
                    actualLen = reader.readTo(dst, readSize);
                    assertEquals(actualLen, minSize(data.length, readSize, DST_SIZE));
                    dst.flip();
                    assertArrayEquals(BufferKit.copyContent(dst), Arrays.copyOf(data, actualLen));
                }
                // read all
                reader = supplier.get();
                dst = CharBuffer.allocate(data.length);
                assertEquals(reader.readTo(dst, data.length), data.length);
                dst.flip();
                assertArrayEquals(BufferKit.copyContent(dst), data);
                assertEquals(-1, reader.readTo(CharBuffer.allocate(1), 1));
                assertEquals(-1, reader.readTo(BufferKit.directCharBuffer(1), 1));
                reader.close();
                assertEquals(0, reader.readTo(CharBuffer.allocate(1), 0));
                assertEquals(0, reader.readTo(CharBuffer.allocate(0), 1));
                assertEquals(0, reader.readTo(BufferKit.directCharBuffer(1), 0));
                assertEquals(0, reader.readTo(BufferKit.directCharBuffer(0), 1));
            }
            // error
            assertThrows(IllegalArgumentException.class, () ->
                supplier.get().readTo(CharBuffer.allocate(1), -1));
            if (data.length > 0) {
                assertThrows(IORuntimeException.class, () ->
                    supplier.get().readTo(CharBuffer.allocate(1).asReadOnlyBuffer(), 1));
                assertThrows(IORuntimeException.class, () ->
                    supplier.get().readTo(BufferKit.directCharBuffer(1).asReadOnlyBuffer(), 1));
            }
        }
    }

    private int minSize(int totalSize, int readSize, int remaining) {
        return Math.min(remaining, Math.min(totalSize, readSize));
    }

    @Test
    public void testAvailable() throws Exception {
        testAvailable(16);
        testAvailable(32);
        testAvailable(IOKit.bufferSize());
        testAvailable(IOKit.bufferSize() + 1);

        class ZeroIn extends Reader {

            @Override
            public int read() {
                return -1;
            }

            @Override
            public int read(char @Nonnull [] b, int off, int len) {
                return 0;
            }

            @Override
            public void close() {
            }
        }

        {
            // limited
            CharInput reader1 = CharInput.from(new ZeroIn()).limited(11);
            assertEquals(0, reader1.drainTo(IOKit.nullWriter()));
            assertEquals(0, reader1.drainTo(IOKit.nullWriter(), 100));
            assertEquals(0, reader1.drainTo(new char[1]));
            assertEquals(0, reader1.drainTo(new char[1], 0, 1));
            assertEquals(0, reader1.drainTo(CharBuffer.allocate(1)));
            assertEquals(0, reader1.drainTo(CharBuffer.allocate(1), 1));
            // -1
            CharInput reader2 = CharInput.from(new CharArrayReader(new char[10])).limited(1);
            assertEquals(1, reader2.drainTo(IOKit.nullWriter()));
            assertEquals(-1, reader2.drainTo(IOKit.nullWriter()));
            assertEquals(-1, reader2.drainTo(IOKit.nullWriter(), 1));
            assertEquals(-1, reader2.drainTo(new char[1]));
            assertEquals(-1, reader2.drainTo(new char[1], 0, 1));
            assertEquals(-1, reader2.drainTo(CharBuffer.allocate(1)));
            assertEquals(-1, reader2.drainTo(CharBuffer.allocate(1), 1));
            // 0
            assertEquals(0, reader2.drainTo(IOKit.nullWriter(), 0));
            assertEquals(0, reader2.drainTo(new char[0]));
            assertEquals(0, reader2.drainTo(new char[1], 0, 0));
            assertEquals(0, reader2.drainTo(CharBuffer.allocate(0)));
            assertEquals(0, reader2.drainTo(CharBuffer.allocate(0), 1));
            assertEquals(0, reader2.drainTo(CharBuffer.allocate(1), 0));
        }
    }

    private void testAvailable(int size) throws Exception {
        char[] src = randomChars(size);

        class In extends Reader {

            private final char[] data = src;
            private int pos = 0;
            private boolean zero = true;

            private int available() {
                if (pos >= data.length) {
                    return 0;
                }
                if (zero) {
                    return 0;
                }
                return 1;
            }

            @Override
            public int read() {
                return pos < data.length ? data[pos++] & 0xFF : -1;
            }

            @Override
            public int read(char @Nonnull [] b, int off, int len) {
                if (pos >= data.length) {
                    return -1;
                }
                int readSize = available();
                if (readSize == 0) {
                    zero = false;
                    return 0;
                } else {
                    zero = true;
                    b[off] = data[pos++];
                    return 1;
                }
            }

            @Override
            public void close() {
            }
        }

        // input stream
        testAvailable(size, src, () -> CharInput.from(new In()), false);
        // char array
        testAvailable(size, src, () -> CharInput.from(src), true);
        // char sequence
        testAvailable(size, src, () -> CharInput.from(new String(src)), true);
        // char buffer
        testAvailable(size, src, () -> CharInput.from(CharBuffer.wrap(src)), true);
        // limited
        testAvailable(size, src, () -> CharInput.from(new In()).limited(size), false);
        testAvailable(size, src, () -> CharInput.from(new In()).limited(size + 1), false);
        testAvailable(
            size - 1,
            Arrays.copyOf(src, size - 1),
            () -> CharInput.from(new In()).limited(size - 1),
            false
        );
        testAvailable(size, src, () -> CharInput.from(src).limited(size), true);
        testAvailable(size, src, () -> CharInput.from(src).limited(size + 1), true);
        testAvailable(
            size - 1,
            Arrays.copyOf(src, size - 1),
            () -> CharInput.from(src).limited(size - 1),
            true
        );
    }

    private void testAvailable(
        int size, char[] src, Supplier<CharInput> supplier, boolean preKnown
    ) throws Exception {
        {
            // available
            CharInput reader = supplier.get();
            assertFalse(reader.readAvailable(0).end());
            assertFalse(reader.readAvailable(0).data().hasRemaining());
            if (preKnown) {
                CharChunk s = reader.readAvailable();
                assertTrue(s.end());
                assertArrayEquals(BufferKit.copyContent(s.data()), src);
                assertTrue(reader.readAvailable(1).end());
            } else {
                CharChunk s0 = reader.readAvailable();
                assertFalse(s0.end());
                assertEquals(0, BufferKit.copyContent(s0.data()).length);
                CharArrayWriter builder = new CharArrayWriter();
                while (true) {
                    CharChunk s1 = reader.readAvailable();
                    builder.append(s1.data());
                    CharChunk s2 = reader.readAvailable(size);
                    builder.append(s2.data());
                    if (s2.end()) {
                        break;
                    }
                }
                assertArrayEquals(builder.toCharArray(), src);
                CharChunk se = reader.readAvailable(size);
                assertTrue(se.end());
                assertFalse(se.data().hasRemaining());
            }
        }
        {
            // to output stream
            CharArrayWriter builder = new CharArrayWriter();
            CharInput reader1 = supplier.get();
            assertEquals(reader1.drainTo(builder), preKnown ? size : 0);
            while (true) {
                long readSize = reader1.drainTo(builder);
                if (readSize < 0) {
                    break;
                }
            }
            assertArrayEquals(builder.toCharArray(), src);
            builder.reset();
            CharInput reader2 = supplier.get();
            assertEquals(reader2.drainTo(builder, size * 2L), preKnown ? size : 0);
            while (true) {
                long readSize = reader2.drainTo(builder, size * 2L);
                if (readSize < 0) {
                    break;
                }
            }
            assertArrayEquals(builder.toCharArray(), src);
            builder.reset();
        }
        {
            // to array
            char[] dst = new char[size * 2];
            int c = 0;
            CharInput reader1 = supplier.get();
            assertEquals(reader1.drainTo(dst), preKnown ? size : 0);
            while (c < size) {
                long readSize = reader1.drainTo(dst, c, size - c);
                if (readSize < 0) {
                    break;
                }
                c += (int) readSize;
            }
            assertArrayEquals(Arrays.copyOf(dst, size), src);
            dst = new char[size * 2];
            c = 0;
            CharInput reader2 = supplier.get();
            assertEquals(reader2.drainTo(dst), preKnown ? size : 0);
            while (c < size) {
                long readSize = reader2.drainTo(dst, c, size - c);
                if (readSize < 0) {
                    break;
                }
                c += (int) readSize;
            }
            assertArrayEquals(Arrays.copyOf(dst, size), src);
        }
        {
            // to buffer
            CharBuffer dst = CharBuffer.allocate(size * 2);
            int c = 0;
            CharInput reader1 = supplier.get();
            assertEquals(reader1.drainTo(dst), preKnown ? size : 0);
            while (c < size) {
                long readSize = reader1.drainTo(dst, size * 2);
                if (readSize < 0) {
                    break;
                }
                c += (int) readSize;
            }
            dst.flip();
            assertArrayEquals(BufferKit.read(dst), src);
            dst = CharBuffer.allocate(size * 2);
            c = 0;
            CharInput reader2 = supplier.get();
            assertEquals(reader2.drainTo(dst), preKnown ? size : 0);
            while (c < size) {
                long readSize = reader2.drainTo(dst, size * 2);
                if (readSize < 0) {
                    break;
                }
                c += (int) readSize;
            }
            dst.flip();
            assertArrayEquals(BufferKit.read(dst), src);
        }
    }

    @Test
    public void testReadAll() throws Exception {
        testReadAll(0);
        testReadAll(16);
        testReadAll(32);
        testReadAll(IOKit.bufferSize());
        testReadAll(IOKit.bufferSize() + 1);
    }

    private void testReadAll(int size) throws Exception {
        char[] data = randomChars(size);
        {
            // input stream
            CharInput reader = CharInput.from(new CharArrayReader(data));
            CharBuffer buffer = reader.readAll();
            assertEquals(buffer == null, size == 0);
            if (buffer != null) {
                assertArrayEquals(buffer.array(), data);
            }
            assertNull(reader.readAll());
        }
        {
            // array
            CharInput reader = CharInput.from(data);
            CharBuffer buffer = reader.readAll();
            assertEquals(buffer == null, size == 0);
            if (buffer != null) {
                assertArrayEquals(buffer.array(), data);
            }
            assertNull(reader.readAll());
        }
        {
            // sequence
            CharInput reader = CharInput.from(new String(data));
            CharBuffer buffer = reader.readAll();
            assertEquals(buffer == null, size == 0);
            if (buffer != null) {
                assertArrayEquals(BufferKit.copyContent(buffer), data);
            }
            assertNull(reader.readAll());
        }
        {
            // buffer
            CharInput reader = CharInput.from(CharBuffer.wrap(data));
            CharBuffer buffer = reader.readAll();
            assertEquals(buffer == null, size == 0);
            if (buffer != null) {
                assertArrayEquals(buffer.array(), data);
            }
            assertNull(reader.readAll());
        }
        {
            // limited
            CharInput reader = CharInput.from(data).limited(size);
            CharBuffer buffer = reader.readAll();
            assertEquals(buffer == null, size == 0);
            if (buffer != null) {
                assertArrayEquals(buffer.array(), data);
            }
            assertNull(reader.readAll());
        }
    }

    @Test
    public void testShareChars() {
        int dataSize = 1024;
        int limitSize = dataSize / 2;
        {
            // reader
            char[] data = randomChars(dataSize);
            testShareChars(
                CharInput.from(new CharArrayReader(data)),
                CharBuffer.wrap(data),
                false, false
            );
            testShareChars(
                CharInput.from(new CharArrayReader(data)).limited(limitSize),
                CharBuffer.wrap(data, 0, limitSize),
                false, false
            );
        }
        {
            // char array
            char[] data = randomChars(dataSize);
            testShareChars(CharInput.from(data), CharBuffer.wrap(data), true, true);
            testShareChars(
                CharInput.from(data).limited(limitSize),
                CharBuffer.wrap(data, 0, limitSize),
                true, true
            );
            char[] dataPadding = new char[data.length + 66];
            System.arraycopy(data, 0, dataPadding, 33, data.length);
            testShareChars(
                CharInput.from(dataPadding, 33, data.length),
                CharBuffer.wrap(dataPadding, 33, data.length),
                true, true
            );
            testShareChars(
                CharInput.from(dataPadding, 33, data.length).limited(limitSize),
                CharBuffer.wrap(dataPadding, 33, limitSize),
                true, true
            );
        }
        {
            // char sequence
            char[] data = randomChars(dataSize);
            CharSequence dataStr = CharBuffer.wrap(data);
            testShareChars(CharInput.from(dataStr), CharBuffer.wrap(data), false, true);
            testShareChars(
                CharInput.from(dataStr).limited(limitSize),
                CharBuffer.wrap(data, 0, limitSize),
                false, true
            );
            char[] dataPadding = new char[data.length + 66];
            System.arraycopy(data, 0, dataPadding, 33, data.length);
            CharSequence dataStrPadding = CharBuffer.wrap(dataPadding);
            testShareChars(
                CharInput.from(dataStrPadding, 33, 33 + data.length),
                CharBuffer.wrap(dataPadding, 33, data.length),
                false, true
            );
            testShareChars(
                CharInput.from(dataStrPadding, 33, 33 + data.length).limited(limitSize),
                CharBuffer.wrap(dataPadding, 33, limitSize),
                false, true
            );
        }
        {
            // char buffer
            char[] data = randomChars(dataSize);
            testShareChars(
                CharInput.from(CharBuffer.wrap(data)),
                CharBuffer.wrap(data),
                true, true
            );
            testShareChars(
                CharInput.from(CharBuffer.wrap(data)).limited(limitSize),
                CharBuffer.wrap(data, 0, limitSize),
                true, true
            );
            CharBuffer direct = BufferKit.copyDirect(data);
            testShareChars(CharInput.from(direct), direct.slice(), true, true);
            direct.clear();
            testShareChars(
                CharInput.from(direct).limited(limitSize),
                BufferKit.slice(direct, limitSize),
                true, true
            );
        }
    }

    private void testShareChars(
        CharInput reader, CharBuffer data, boolean sharedReaderToData, boolean sharedDataToReader
    ) {
        CharChunk segment = reader.read(data.remaining() * 2);
        CharBuffer readBuf = segment.data();
        assertEquals(readBuf, data);
        assertTrue(segment.end());
        if (sharedReaderToData) {
            for (int i = 0; i < readBuf.remaining(); i++) {
                readBuf.put(i, (char) (readBuf.get(i) + 1));
            }
            assertEquals(readBuf, data);
        }
        if (sharedDataToReader) {
            for (int i = 0; i < data.remaining(); i++) {
                data.put(i, (char) (data.get(i) + 100));
            }
            assertEquals(data, readBuf);
        }
    }

    @Test
    public void testDrainToBranches() {
        char[] data = randomChars(16, 'a', 'z');
        {
            CharArrayWriter out = new CharArrayWriter();
            assertEquals(4, CharInput.from(data).drainTo(out, 4));
            assertEquals(4, out.size());
            CharBuffer buf = CharBuffer.allocate(4);
            assertEquals(4, CharInput.from(data).drainTo(buf, 4));
            assertEquals(4, buf.position());
            buf = CharBuffer.allocate(4);
            assertEquals(4, CharInput.from(data).drainTo(buf));
            assertEquals(4, buf.position());
        }
        {
            CharInput in1 = CharInput.from(data);
            assertThrows(
                IORuntimeException.class,
                () -> in1.drainTo(CharBuffer.allocate(1).asReadOnlyBuffer())
            );
            CharInput in2 = CharInput.from(data);
            assertThrows(
                IORuntimeException.class,
                () -> in2.drainTo(CharBuffer.allocate(1).asReadOnlyBuffer(), 1)
            );
        }
        {
            Reader src = new Reader() {

                private boolean data = true;

                @Override
                public int read(char @Nonnull [] cbuf, int off, int len) {
                    if (data) {
                        data = false;
                        cbuf[off] = 'a';
                        cbuf[off + 1] = 'b';
                        return 2;
                    }
                    return -1;
                }

                @Override
                public void close() {
                }
            };
            assertEquals(2, CharInput.from(src).drainTo(new char[10]));
        }
    }

    @Test
    public void testCharsSegment() throws Exception {
        char[] chars = randomChars(64);
        CharInput reader = CharInput.from(chars);
        CharChunk segment = reader.read(chars.length * 2);
        assertSame(segment.data().array(), chars);
        assertTrue(segment.end());
        CharChunk segmentCopy = segment.clone();
        assertEquals(segmentCopy.data(), CharBuffer.wrap(chars));
        assertTrue(segmentCopy.end());
        assertNotSame(segmentCopy.data().array(), chars);
        assertArrayEquals(segment.copyArray(), chars);
        assertNotSame(segment.copyArray(), chars);
        assertSame(segment.array(), chars);
        assertEquals(segment, CharChunk.of(CharBuffer.wrap(chars.clone()), segment.end()));
        assertEquals(segment.hashCode(), CharChunk.of(CharBuffer.wrap(chars.clone()), segment.end()).hashCode());
        assertNotEquals(segment, CharChunk.of(CharBuffer.wrap(chars.clone()), !segment.end()));
        assertTrue(segment.equals(segment));
        assertNotEquals(segment, CharChunk.of(CharBuffer.wrap(new char[0]), segment.end()));
        assertFalse(CharChunk.empty(false).equals(CharChunk.empty(true)));
        assertArrayEquals(new char[0], CharChunk.empty(false).readArray());
        assertFalse(segment.equals(""));
        assertArrayEquals(segment.readArray(), chars);
        assertSame(segment.array(), chars);
        assertArrayEquals(new char[0], CharChunk.empty(false).array());
        assertNull(CharChunk.of(ByteBuffer.allocateDirect(2).asCharBuffer(), false).array());
    }

    @Test
    public void testAsReader() throws Exception {
        testAsReader(128);
        testAsReader(IOKit.bufferSize());
        testAsReader(IOKit.bufferSize() + 1);
    }

    private void testAsReader(int size) throws Exception {
        char[] data = randomChars(size, 'a', 'z');
        byte[] bytes = new String(data).getBytes(CharsKit.defaultCharset());
        CharArrayWriter builder = new CharArrayWriter(size);
        {
            // reader
            FakeFile file = new FakeFile(bytes);
            InputStream in = IOKit.newInputStream(file, 0);
            IOImplsTest.testReader(
                CharInput.from(IOKit.newReader(in, CharsKit.defaultCharset())).asReader(),
                data,
                false,
                true,
                false
            );
            testReadToBuilder(CharInput.from(new CharArrayReader(data)), data, builder);
        }
        {
            // array
            IOImplsTest.testReader(
                CharInput.from(data).asReader(),
                data,
                false,
                false,
                true
            );
            testReadToBuilder(CharInput.from(data), data, builder);
        }
        {
            // string
            IOImplsTest.testReader(
                CharInput.from(new String(data)).asReader(),
                data,
                false,
                false,
                true
            );
            testReadToBuilder(CharInput.from(new String(data)), data, builder);
        }
        {
            // buffer
            IOImplsTest.testReader(
                CharInput.from(CharBuffer.wrap(data)).asReader(),
                data,
                false,
                false,
                false
            );
            testReadToBuilder(CharInput.from(CharBuffer.wrap(data)), data, builder);
        }
        {
            // limited
            IOImplsTest.testReader(
                CharInput.from(data).limited(size).asReader(),
                data,
                false,
                false,
                true
            );
            testReadToBuilder(CharInput.from(data).limited(size), data, builder);
            IOImplsTest.testReader(
                CharInput.from(data).limited(size - 5).asReader(),
                Arrays.copyOf(data, size - 5),
                false,
                false,
                true
            );
            testReadToBuilder(CharInput.from(data).limited(size - 5), Arrays.copyOf(data, size - 5), builder);
            IOImplsTest.testReader(
                CharInput.from(data).limited(size + 5).asReader(),
                data,
                false,
                false,
                true
            );
            testReadToBuilder(CharInput.from(data).limited(size + 5), data, builder);
        }
    }

    public static void testReadToBuilder(CharInput reader, char[] data, CharArrayWriter builder) {
        builder.reset();
        Reader asIn = reader.asReader();
        reader.readTo(builder, 1);
        IOKit.readTo(asIn, builder);
        assertArrayEquals(builder.toCharArray(), data);
    }

    @Test
    public void testReady() throws Exception {
        testReady(128);
        testReady(IOKit.bufferSize());
        testReady(IOKit.bufferSize() + 1);
    }

    private void testReady(int size) throws Exception {
        char[] data = randomChars(size);
        {
            // reader
            CharInput reader = CharInput.from(new CharArrayReader(data));
            assertEquals(0, reader.available());
            reader.readAll();
            assertEquals(0, reader.available());
        }
        {
            // array
            CharInput reader = CharInput.from(data);
            assertEquals(reader.available(), size);
            reader.readAll();
            assertEquals(0, reader.available());
        }
        {
            // string
            CharInput reader = CharInput.from(new String(data));
            assertEquals(reader.available(), size);
            reader.readAll();
            assertEquals(0, reader.available());
        }
        {
            // buffer
            CharInput reader = CharInput.from(CharBuffer.wrap(data));
            assertEquals(reader.available(), size);
            reader.readAll();
            assertEquals(0, reader.available());
        }
        {
            // limited
            CharInput reader1 = CharInput.from(data).limited(size);
            assertEquals(reader1.available(), size);
            reader1.readAll();
            assertEquals(0, reader1.available());
            CharInput reader2 = CharInput.from(data).limited(size - 5);
            assertEquals(reader2.available(), size - 5);
            reader2.readAll();
            assertEquals(0, reader2.available());
            CharInput reader3 = CharInput.from(data).limited(size + 5);
            assertEquals(reader3.available(), size);
            reader3.readAll();
            assertEquals(0, reader3.available());
            CharInput reader4 = CharInput.from(new CharArrayReader(data)).limited(size);
            assertEquals(0, reader4.available());
            reader4.readAll();
            assertEquals(0, reader4.available());
        }
    }

    @Test
    public void testOthers() throws Exception {
        ScriptedReader tin = new ScriptedReader(new char[0]);
        tin.nextOp(ScriptedOp.ioException(), 99);
        {
            // mark/reset error
            CharInput reader = CharInput.from(tin);
            assertThrows(IORuntimeException.class, reader::mark);
            assertThrows(IORuntimeException.class, reader::reset);
            assertThrows(IORuntimeException.class, reader::close);
            reader = CharInput.from(CharBuffer.allocate(1));
            assertThrows(IORuntimeException.class, reader::reset);
            Reader in1 = CharInput.from(CharBuffer.allocate(1)).limited(1).asReader();
            assertThrows(IOException.class, in1::reset);
        }
        {
            // asReader
            Reader in2 = CharInput.from(tin).limited(1).asReader();
            assertThrows(IOException.class, () -> in2.skip(1));
            Reader in3 = CharInput.from(tin).limited(1).asReader();
            assertThrows(IOException.class, () -> in3.close());
            Reader in4 = CharInput.from(tin).limited(1).asReader();
            assertThrows(IOException.class, () -> in4.mark(1));
            ScriptedReader errIn = new ScriptedReader(new char[0]);
            errIn.nextOp(ScriptedOp.ioException(), 99);
            assertThrows(IOException.class, () -> CharInput.from(errIn).limited(1).asReader().read());
            assertThrows(IOException.class, () -> CharInput.from(errIn).limited(1).asReader().read(new char[2]));
        }
    }
}
