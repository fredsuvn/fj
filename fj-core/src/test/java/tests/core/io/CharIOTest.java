package tests.core.io;

import internal.test.io.scripted.ScriptedOp;
import internal.test.io.scripted.ScriptedReader;
import internal.test.throwing.ThrowingAppender;
import org.junit.jupiter.api.Test;
import space.sunqian.annotation.Nonnull;
import space.sunqian.fj.io.BufferKit;
import space.sunqian.fj.io.CharIO;
import space.sunqian.fj.io.IOKit;
import space.sunqian.fj.io.IORuntimeException;

import java.io.CharArrayReader;
import java.io.CharArrayWriter;
import java.io.Reader;
import java.nio.CharBuffer;
import java.util.Arrays;

import static internal.test.FjTester.randomChars;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class CharIOTest {

    @Test
    public void testReadChars() throws Exception {
        testReadChars(64);
        testReadChars(128);
        testReadChars(256);
        testReadChars(1024);
        testReadChars(IOKit.bufferSize());
        testReadChars(IOKit.bufferSize() - 1);
        testReadChars(IOKit.bufferSize() + 1);
        testReadChars(IOKit.bufferSize() - 5);
        testReadChars(IOKit.bufferSize() + 5);
        testReadChars(IOKit.bufferSize() * 2);
        testReadChars(IOKit.bufferSize() * 2 - 1);
        testReadChars(IOKit.bufferSize() * 2 + 1);
        testReadChars(IOKit.bufferSize() * 2 - 5);
        testReadChars(IOKit.bufferSize() * 2 + 5);
        testReadChars(IOKit.bufferSize() * 3);
        testReadChars(IOKit.bufferSize() * 3 - 1);
        testReadChars(IOKit.bufferSize() * 3 + 1);
        testReadChars(IOKit.bufferSize() * 3 - 5);
        testReadChars(IOKit.bufferSize() * 3 + 5);

        {
            // read stream
            assertNull(IOKit.read(new CharArrayReader(new char[0])));
            assertNull(IOKit.read(new CharArrayReader(new char[0]), 66));
            assertNull(IOKit.string(new CharArrayReader(new char[0])));
            assertNull(IOKit.string(new CharArrayReader(new char[0]), 66));
        }

        {
            // error
            ScriptedReader tin = new ScriptedReader(new char[0]);
            tin.nextOp(ScriptedOp.ioException(), 99);
            assertThrows(IORuntimeException.class, () -> IOKit.read(tin));
            assertThrows(IORuntimeException.class, () -> IOKit.read(tin, 1));
            assertThrows(IllegalArgumentException.class, () -> IOKit.read(tin, -1));
        }
    }

    private void testReadChars(int totalSize) throws Exception {
        testReadChars(CharIO.defaultIO(), totalSize);
        // testReadChars(CharIO.of(IOKit.bufferSize()), totalSize);
        testReadChars(CharIO.of(1), totalSize);
        testReadChars(CharIO.of(2), totalSize);
        testReadChars(CharIO.of(IOKit.bufferSize() - 1), totalSize);
        testReadChars(CharIO.of(IOKit.bufferSize() + 1), totalSize);
        testReadChars(CharIO.of(IOKit.bufferSize() * 2), totalSize);
    }

    private void testReadChars(CharIO reader, int totalSize) throws Exception {
        testReadChars(reader, totalSize, totalSize);
        testReadChars(reader, totalSize, 0);
        testReadChars(reader, totalSize, 1);
        testReadChars(reader, totalSize, totalSize / 2);
        testReadChars(reader, totalSize, totalSize - 1);
        testReadChars(reader, totalSize, totalSize + 1);
        testReadChars(reader, totalSize, totalSize * 2);
    }

    private void testReadChars(CharIO reader, int totalSize, int readSize) throws Exception {
        {
            // reader
            char[] data = randomChars(totalSize);
            assertArrayEquals(reader.read(new CharArrayReader(data)), data);
            assertEquals(reader.string(new CharArrayReader(data)), new String(data));
            assertArrayEquals(
                reader.read(new CharArrayReader(data), readSize < 0 ? totalSize : readSize),
                (readSize < 0 || readSize > totalSize) ? data : Arrays.copyOf(data, readSize)
            );
            assertEquals(
                reader.string(new CharArrayReader(data), readSize < 0 ? totalSize : readSize),
                new String((readSize < 0 || readSize > totalSize) ? data : Arrays.copyOf(data, readSize))
            );
            assertArrayEquals(reader.read(new ScriptedReader(data).maxReadSize(1)), data);
            assertEquals(reader.string(new ScriptedReader(data).maxReadSize(1)), new String(data));
            assertArrayEquals(
                reader.read(new ScriptedReader(data).maxReadSize(1), readSize < 0 ? totalSize : readSize),
                (readSize < 0 || readSize > totalSize) ? data : Arrays.copyOf(data, readSize)
            );
            assertEquals(
                reader.string(new ScriptedReader(data).maxReadSize(1), readSize < 0 ? totalSize : readSize),
                new String((readSize < 0 || readSize > totalSize) ? data : Arrays.copyOf(data, readSize))
            );
        }
    }

    @Test
    public void testReadCharsTo() throws Exception {
        testReadCharsTo(64);
        testReadCharsTo(128);
        testReadCharsTo(IOKit.bufferSize());
        testReadCharsTo(IOKit.bufferSize() - 1);
        testReadCharsTo(IOKit.bufferSize() + 1);
        testReadCharsTo(IOKit.bufferSize() - 5);
        testReadCharsTo(IOKit.bufferSize() + 5);
        testReadCharsTo(IOKit.bufferSize() * 3);
        testReadCharsTo(IOKit.bufferSize() * 3 - 1);
        testReadCharsTo(IOKit.bufferSize() * 3 + 1);
        testReadCharsTo(IOKit.bufferSize() * 3 - 5);
        testReadCharsTo(IOKit.bufferSize() * 3 + 5);

        {
            // size 0: reader to appender
            char[] data = new char[0];
            CharArrayWriter bb = new CharArrayWriter();
            assertEquals(
                -1,
                IOKit.readTo(new CharArrayReader(data), bb)
            );
            assertEquals(0, bb.size());
            assertEquals(
                0,
                IOKit.readTo(new CharArrayReader(data), bb, 0)
            );
            assertEquals(0, bb.size());
            assertEquals(
                -1,
                IOKit.readTo(new CharArrayReader(data), bb, 11)
            );
            assertEquals(0, bb.size());
        }
        {
            // size 0: reader to array
            char[] data = new char[0];
            char[] aar = new char[64];
            Arrays.fill(aar, (char) 7);
            assertEquals(
                -1,
                IOKit.readTo(new CharArrayReader(data), aar)
            );
            assertEquals((char) 7, aar[0]);
            assertEquals(
                0,
                IOKit.readTo(new CharArrayReader(data), new char[0])
            );
            assertEquals((char) 7, aar[0]);
        }
        {
            // size 0: reader to heap buffer
            char[] data = new char[0];
            CharBuffer dst1 = CharBuffer.allocate(1);
            assertEquals(
                -1,
                IOKit.readTo(new CharArrayReader(data), dst1)
            );
            assertEquals(0, dst1.position());
            assertEquals(
                0,
                IOKit.readTo(new CharArrayReader(data), CharBuffer.allocate(0))
            );
            assertEquals(0, dst1.position());
            assertEquals(
                -1,
                IOKit.readTo(new CharArrayReader(data), dst1, 1)
            );
            assertEquals(0, dst1.position());
            assertEquals(
                0,
                IOKit.readTo(new CharArrayReader(data), dst1, 0)
            );
            assertEquals(0, dst1.position());
            CharBuffer dst2 = CharBuffer.allocate(0);
            assertEquals(
                0,
                IOKit.readTo(new CharArrayReader(data), dst2)
            );
            assertEquals(0, dst2.position());
            assertEquals(
                0,
                IOKit.readTo(new CharArrayReader(data), dst2, 1)
            );
            assertEquals(0, dst2.position());
        }
        {
            // size 0: reader to direct buffer
            char[] data = new char[0];
            CharBuffer dst1 = BufferKit.directCharBuffer(1);
            assertEquals(
                -1,
                IOKit.readTo(new CharArrayReader(data), dst1)
            );
            assertEquals(0, dst1.position());
            assertEquals(
                -1,
                IOKit.readTo(new CharArrayReader(data), dst1, 1)
            );
            assertEquals(0, dst1.position());
            assertEquals(
                0,
                IOKit.readTo(new CharArrayReader(data), dst1, 0)
            );
            assertEquals(0, dst1.position());
            CharBuffer dst2 = BufferKit.directCharBuffer(0);
            assertEquals(
                0,
                IOKit.readTo(new CharArrayReader(data), dst2)
            );
            assertEquals(0, dst2.position());
            assertEquals(
                0,
                IOKit.readTo(new CharArrayReader(data), dst2, 1)
            );
            assertEquals(0, dst2.position());
        }

        {
            // error
            ScriptedReader tin = new ScriptedReader(new char[0]);
            tin.nextOp(ScriptedOp.ioException(), 99);
            ThrowingAppender errOut = new ThrowingAppender();
            // read stream
            assertThrows(IORuntimeException.class, () -> IOKit.readTo(tin, errOut));
            assertThrows(IORuntimeException.class, () -> IOKit.readTo(tin, errOut, 1));
            assertThrows(IllegalArgumentException.class, () -> IOKit.readTo(tin, errOut, -1));
            assertThrows(IORuntimeException.class, () -> IOKit.readTo(tin, new char[1], 0, 1));
            assertThrows(IndexOutOfBoundsException.class, () -> IOKit.readTo(tin, new char[0], 1, 0));
            assertThrows(IndexOutOfBoundsException.class, () -> IOKit.readTo(tin, new char[0], 0, 1));
            assertThrows(IORuntimeException.class, () -> IOKit.readTo(tin, CharBuffer.allocate(1)));
            assertThrows(IllegalArgumentException.class, () -> IOKit.readTo(tin, CharBuffer.allocate(1), -1));
            assertThrows(IORuntimeException.class, () ->
                IOKit.readTo(new CharArrayReader(new char[1]), CharBuffer.allocate(1).asReadOnlyBuffer())
            );
        }
    }

    private void testReadCharsTo(int totalSize) throws Exception {
        testReadCharsTo(CharIO.of(IOKit.bufferSize()), totalSize);
        testReadCharsTo(CharIO.of(1), totalSize);
        testReadCharsTo(CharIO.of(2), totalSize);
        testReadCharsTo(CharIO.of(IOKit.bufferSize() - 1), totalSize);
        testReadCharsTo(CharIO.of(IOKit.bufferSize() + 1), totalSize);
        testReadCharsTo(CharIO.of(IOKit.bufferSize() * 2), totalSize);
    }

    private void testReadCharsTo(CharIO reader, int totalSize) throws Exception {
        testReadCharsTo(reader, totalSize, totalSize);
        testReadCharsTo(reader, totalSize, 0);
        testReadCharsTo(reader, totalSize, 1);
        testReadCharsTo(reader, totalSize, totalSize / 2);
        testReadCharsTo(reader, totalSize, totalSize - 1);
        testReadCharsTo(reader, totalSize, totalSize + 1);
        testReadCharsTo(reader, totalSize, totalSize * 2);
    }

    private void testReadCharsTo(CharIO reader, int totalSize, int readSize) throws Exception {
        // reader to appender
        testReadCharsToReaderToAppender(reader, totalSize, readSize);
        // reader to array
        testReadCharsToReaderToArray(reader, totalSize, readSize);
        // reader to heap buffer
        testReadCharsToReaderToHeapBuffer(reader, totalSize, readSize);
        // reader to direct buffer
        testReadCharsToReaderToDirectBuffer(reader, totalSize, readSize);
    }

    private void testReadCharsToReaderToAppender(CharIO reader, int totalSize, int readSize) throws Exception {
        char[] data = randomChars(totalSize);
        CharArrayWriter builder = new CharArrayWriter();
        assertEquals(
            reader.readTo(new CharArrayReader(data), builder),
            totalSize
        );
        assertArrayEquals(builder.toCharArray(), data);
        builder.reset();
        assertEquals(
            reader.readTo(new CharArrayReader(data), builder, readSize < 0 ? totalSize : readSize),
            actualReadSize(totalSize, readSize)
        );
        assertArrayEquals(
            builder.toCharArray(),
            (readSize < 0 || readSize > totalSize) ? data : Arrays.copyOf(data, readSize)
        );
        builder.reset();
        assertEquals(
            reader.readTo(new ScriptedReader(data).maxReadSize(1), builder),
            totalSize
        );
        assertArrayEquals(builder.toCharArray(), data);
        builder.reset();
        assertEquals(
            reader.readTo(new ScriptedReader(data).maxReadSize(1), builder, readSize < 0 ? totalSize : readSize),
            actualReadSize(totalSize, readSize)
        );
        assertArrayEquals(
            builder.toCharArray(),
            (readSize < 0 || readSize > totalSize) ? data : Arrays.copyOf(data, readSize)
        );
        builder.reset();
    }

    private void testReadCharsToReaderToArray(CharIO reader, int totalSize, int readSize) throws Exception {
        char[] data = randomChars(totalSize);
        char[] dst = new char[data.length];
        assertEquals(
            reader.readTo(new CharArrayReader(data), dst),
            totalSize
        );
        assertArrayEquals(dst, data);
        if (readSize >= 0 && readSize <= totalSize) {
            dst = new char[data.length];
            assertEquals(
                reader.readTo(new CharArrayReader(data), dst, 0, readSize),
                readSize
            );
            assertArrayEquals(
                Arrays.copyOf(dst, readSize),
                Arrays.copyOf(data, readSize)
            );
            if (readSize <= totalSize - 1) {
                dst = new char[data.length];
                assertEquals(
                    reader.readTo(new CharArrayReader(data), dst, 1, readSize),
                    readSize
                );
                assertArrayEquals(
                    Arrays.copyOfRange(dst, 1, 1 + readSize),
                    Arrays.copyOf(data, readSize)
                );
            }
        }
        if (readSize > totalSize) {
            dst = new char[readSize];
            assertEquals(
                reader.readTo(new CharArrayReader(data), dst, 0, readSize),
                totalSize
            );
            assertArrayEquals(
                Arrays.copyOf(dst, totalSize),
                data
            );
            dst = new char[readSize + 1];
            assertEquals(
                reader.readTo(new CharArrayReader(data), dst, 1, readSize),
                totalSize
            );
            assertArrayEquals(
                Arrays.copyOfRange(dst, 1, 1 + totalSize),
                data
            );
        }
    }

    private void testReadCharsToReaderToHeapBuffer(CharIO reader, int totalSize, int readSize) throws Exception {
        char[] data = randomChars(totalSize);
        CharBuffer dst = CharBuffer.allocate(data.length);
        assertEquals(
            reader.readTo(new CharArrayReader(data), dst),
            totalSize
        );
        assertEquals(dst.flip(), CharBuffer.wrap(data));
        dst = CharBuffer.allocate(data.length);
        assertEquals(
            reader.readTo(new CharArrayReader(data), dst, readSize < 0 ? totalSize : readSize),
            actualReadSize(totalSize, readSize)
        );
        assertEquals(dst.flip(), CharBuffer.wrap(
            (readSize < 0 || readSize > totalSize) ? data : Arrays.copyOf(data, readSize)
        ));
    }

    private void testReadCharsToReaderToDirectBuffer(CharIO reader, int totalSize, int readSize) throws Exception {
        char[] data = randomChars(totalSize);
        CharBuffer dst = BufferKit.directCharBuffer(data.length * 2);
        assertEquals(
            reader.readTo(new CharArrayReader(data), dst),
            totalSize
        );
        assertEquals(dst.flip(), CharBuffer.wrap(data));
        dst = BufferKit.directCharBuffer(data.length * 2);
        assertEquals(
            reader.readTo(new CharArrayReader(data), dst, readSize < 0 ? totalSize : readSize),
            actualReadSize(totalSize, readSize)
        );
        assertEquals(dst.flip(), CharBuffer.wrap(
            (readSize < 0 || readSize > totalSize) ? data : Arrays.copyOf(data, readSize)
        ));
    }

    @Test
    public void testAvailableChars() throws Exception {
        testAvailableChars(16);
        testAvailableChars(32);
        {
            // read 0
            CharArrayReader empty = new CharArrayReader(new char[0]);
            assertNull(IOKit.available(empty));
            assertNull(IOKit.available(empty, 1));
            assertNull(IOKit.availableString(empty));
            assertNull(IOKit.availableString(empty, 1));
            CharArrayWriter builder = new CharArrayWriter();
            assertEquals(-1, IOKit.availableTo(empty, builder));
            assertEquals(-1, IOKit.availableTo(empty, builder, 1));
            assertEquals(-1, IOKit.availableTo(empty, new char[1]));
            assertEquals(-1, IOKit.availableTo(empty, new char[1], 0, 1));
            assertEquals(-1, IOKit.availableTo(empty, CharBuffer.allocate(1)));
            assertEquals(-1, IOKit.availableTo(empty, CharBuffer.allocate(1), 1));
            assertEquals(0, IOKit.availableTo(empty, CharBuffer.allocate(0)));
            assertEquals(0, IOKit.availableTo(empty, CharBuffer.allocate(0), 1));
            assertEquals(0, IOKit.availableTo(empty, CharBuffer.allocate(1), 0));
        }
    }

    public void testAvailableChars(int size) throws Exception {
        char[] src = randomChars(size);
        char[] empty = new char[0];
        String emptyStr = "";
        CharBuffer emptyBuf = CharBuffer.allocate(0);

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

        {
            // available chars
            In in1 = new In();
            CharArrayWriter builder = new CharArrayWriter();
            char[] s1 = IOKit.available(in1);
            assertArrayEquals(s1, empty);
            while (true) {
                char[] b = IOKit.available(in1);
                if (b == null) {
                    break;
                }
                builder.write(b);
            }
            assertArrayEquals(builder.toCharArray(), src);
            builder.reset();
            In in2 = new In();
            String s2 = IOKit.availableString(in2);
            assertEquals(emptyStr, s2);
            while (true) {
                String b = IOKit.availableString(in2);
                if (b == null) {
                    break;
                }
                builder.append(b);
            }
            assertArrayEquals(builder.toCharArray(), src);
            builder.reset();
            In in3 = new In();
            char[] s3 = IOKit.available(in3, size * 2);
            assertArrayEquals(s3, empty);
            while (true) {
                char[] b = IOKit.available(in3);
                if (b == null) {
                    break;
                }
                builder.write(b);
            }
            assertArrayEquals(builder.toCharArray(), src);
            builder.reset();
            In in4 = new In();
            String s4 = IOKit.availableString(in4, size * 2);
            assertEquals(emptyStr, s4);
            while (true) {
                String b = IOKit.availableString(in4);
                if (b == null) {
                    break;
                }
                builder.append(b);
            }
            assertArrayEquals(builder.toCharArray(), src);
            builder.reset();
        }
        {
            // available to Appender
            In in1 = new In();
            CharArrayWriter builder = new CharArrayWriter();
            assertEquals(0, IOKit.availableTo(in1, builder));
            while (true) {
                long readSize = IOKit.availableTo(in1, builder);
                if (readSize < 0) {
                    break;
                }
            }
            assertArrayEquals(builder.toCharArray(), src);
            builder.reset();
            In in2 = new In();
            assertEquals(0, IOKit.availableTo(in2, builder, size * 2L));
            while (true) {
                long readSize = IOKit.availableTo(in2, builder, size * 2L);
                if (readSize < 0) {
                    break;
                }
            }
            assertArrayEquals(builder.toCharArray(), src);
            builder.reset();
        }
        {
            // available to array
            In in1 = new In();
            char[] dst = new char[size * 2];
            int c = 0;
            assertEquals(0, IOKit.availableTo(in1, dst));
            while (c < size) {
                long readSize = IOKit.availableTo(in1, dst, c, size - c);
                if (readSize < 0) {
                    break;
                }
                c += (int) readSize;
            }
            assertArrayEquals(Arrays.copyOf(dst, size), src);
        }
        {
            // available to buffer
            In in1 = new In();
            CharBuffer dst = CharBuffer.allocate(size * 2);
            int c = 0;
            assertEquals(0, IOKit.availableTo(in1, dst));
            while (c < size) {
                long readSize = IOKit.availableTo(in1, dst, size * 2);
                if (readSize < 0) {
                    break;
                }
                c += (int) readSize;
            }
            dst.flip();
            assertArrayEquals(BufferKit.read(dst), src);
        }
    }


    private int actualReadSize(int totalSize, int readSize) {
        if (readSize == 0) {
            return 0;
        }
        if (totalSize == 0) {
            return -1;
        }
        return Math.min(readSize, totalSize);
    }

    @Test
    public void testOther() {
        {
            // get operator
            assertSame(CharIO.of(IOKit.bufferSize()), CharIO.of(IOKit.bufferSize()));
            assertEquals(666, CharIO.of(666).bufferSize());
        }
        {
            // error
            assertThrows(IllegalArgumentException.class, () -> CharIO.of(0));
            assertThrows(IllegalArgumentException.class, () -> CharIO.of(-1));
        }
    }
}
