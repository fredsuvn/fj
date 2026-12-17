package tests.core.io;

import internal.test.io.scripted.ScriptedInputStream;
import internal.test.io.scripted.ScriptedOp;
import internal.test.io.scripted.ScriptedReader;
import internal.test.io.tester.IOTester;
import org.junit.jupiter.api.Test;
import space.sunqian.annotation.Nonnull;
import space.sunqian.fj.base.bytes.BytesBuilder;
import space.sunqian.fj.base.lang.Var;
import space.sunqian.fj.io.ByteInput;
import space.sunqian.fj.io.CharInput;
import space.sunqian.fj.io.AbstractReader;
import space.sunqian.fj.io.AbstractInputStream;
import space.sunqian.fj.io.AbstractOutputStream;
import space.sunqian.fj.io.AbstractWriter;
import space.sunqian.fj.io.IOKit;
import space.sunqian.fj.io.IORuntimeException;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.CharArrayReader;
import java.io.CharArrayWriter;
import java.io.FilterOutputStream;
import java.io.FilterWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.RandomAccessFile;
import java.io.Reader;
import java.io.Writer;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.Charset;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.CharsetEncoder;
import java.nio.charset.CoderResult;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.concurrent.atomic.AtomicReference;

import static internal.test.FjTester.randomBytes;
import static internal.test.FjTester.randomChars;
import static internal.test.io.tester.IOTester.closeable;
import static internal.test.io.tester.IOTester.dataSize;
import static internal.test.io.tester.IOTester.exactAvailable;
import static internal.test.io.tester.IOTester.exactReady;
import static internal.test.io.tester.IOTester.negativeSkipThrows;
import static internal.test.io.tester.IOTester.nullStringWriteThrows;
import static internal.test.io.tester.IOTester.offsets;
import static internal.test.io.tester.IOTester.resetWithoutMarkThrows;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class IOImplsTest {

    @Test
    public void testInputStream() throws Exception {
        testInputStream(128);
        testInputStream(256);
        testInputStream(512);
        testInputStream(1024);

        // empty
        testEmptyInputStream();

        // error
        testInputStreamError();

        // illegal argument
        testInputStreamIllegalArgument();

        // limited
        testLimitedInputStream();

        // ByteInput
        testByteInputAsInputStreamError();
    }

    private void testEmptyInputStream() throws Exception {
        testInputStream(IOKit.emptyInputStream(), new byte[0], true, false, false);
    }

    private void testInputStreamError() throws Exception {
        RandomAccessFile raf = new FakeFile(new byte[0]);
        raf.close();
        assertThrows(IllegalArgumentException.class, () -> IOKit.newInputStream(raf, -1));
        assertThrows(IORuntimeException.class, () -> IOKit.newInputStream(raf, 0));
    }

    private void testInputStreamIllegalArgument() throws Exception {
        assertThrows(IllegalArgumentException.class, () ->
            IOKit.limitedInputStream(new ByteArrayInputStream(new byte[0]), -1));
        assertThrows(IllegalArgumentException.class, () ->
            IOKit.limitedOutputStream(new ByteArrayOutputStream(), -1));
        assertThrows(IllegalArgumentException.class, () ->
            IOKit.limitedReader(new CharArrayReader(new char[0]), -1));
        assertThrows(IllegalArgumentException.class, () ->
            IOKit.limitedWriter(new CharArrayWriter(), -1));
    }

    private void testLimitedInputStream() throws Exception {
        assertEquals(
            -1,
            IOKit.limitedInputStream(new ByteArrayInputStream(new byte[100]), 0).read()
        );
        assertEquals(
            -1,
            IOKit.limitedInputStream(new ByteArrayInputStream(new byte[100]), 0).read(new byte[100])
        );
    }

    private void testByteInputAsInputStreamError() throws Exception {
        ScriptedInputStream tin = new ScriptedInputStream(new byte[0]);
        tin.nextOp(ScriptedOp.ioException(), 99);
        ByteInput reader = ByteInput.from(tin);
        InputStream in = reader.asInputStream();
        assertThrows(IOException.class, in::read);
        assertThrows(IOException.class, () -> in.read(new byte[10]));
        assertThrows(IOException.class, () -> in.skip(1));
        assertThrows(IOException.class, in::reset);
        assertThrows(IOException.class, in::close);
    }

    private void testInputStream(int dataSize) throws Exception {
        {
            // bytes
            IOTester.testInputStream(
                data -> IOKit.newInputStream(data),
                dataSize(dataSize), exactAvailable(true), closeable(false), resetWithoutMarkThrows(false)
            );
            assertThrows(IOException.class, () -> IOKit.newInputStream(new byte[1]).reset());
            byte[] data = randomBytes(dataSize + 12);
            testInputStream(
                IOKit.newInputStream(data, 6, dataSize),
                Arrays.copyOfRange(data, 6, data.length - 6),
                true, false, false
            );
        }
        {
            // buffer
            IOTester.testInputStream(
                data -> IOKit.newInputStream(ByteBuffer.wrap(data)),
                dataSize(dataSize), exactAvailable(true), closeable(false), resetWithoutMarkThrows(false)
            );
            assertThrows(IOException.class, () -> IOKit.newInputStream(ByteBuffer.wrap(new byte[1])).reset());
        }
        testInputStreamFile(dataSize);
        testInputStreamChars(dataSize);
        testInputStreamLimited(dataSize);
        testByteInputAsInputStream(dataSize);
    }

    private void testInputStreamFile(int dataSize) throws Exception {
        byte[] data = randomBytes(dataSize + 6);
        RandomAccessFile raf = new FakeFile(data);
        InputStream rafIn = IOKit.newInputStream(raf, 6);
        testInputStream(rafIn, Arrays.copyOfRange(data, 6, data.length), true, true, false);
        rafIn.mark(66);
        // assertThrows(IORuntimeException.class, () -> rafIn.mark(66));
    }

    private void testInputStreamChars(int dataSize) throws Exception {
        char[] chars = randomChars(dataSize, '0', '9');
        byte[] charBytes = new String(chars).getBytes(StandardCharsets.UTF_8);
        InputStream charsIn = IOKit.newInputStream(new CharArrayReader(chars));
        testInputStream(charsIn, charBytes, false, false, false);
        assertThrows(IOException.class, charsIn::read);
        // chinese: '\u4e00' - '\u9fff'
        chars = randomChars(dataSize, '\u4e00', '\u4e01');
        charBytes = new String(chars).getBytes(StandardCharsets.UTF_8);
        charsIn = IOKit.newInputStream(new CharArrayReader(chars));
        testInputStream(charsIn, charBytes, false, false, false);
        assertThrows(IOException.class, charsIn::read);
        // emoji: "\uD83D\uDD1E"
        for (int i = 0; i < chars.length; i += 2) {
            chars[i] = '\uD83D';
            chars[i + 1] = '\uDD1E';
        }
        charBytes = new String(chars).getBytes(StandardCharsets.UTF_8);
        charsIn = IOKit.newInputStream(new CharArrayReader(chars));
        testInputStream(charsIn, charBytes, false, false, false);
        assertThrows(IOException.class, charsIn::read);
        // error: U+DD88
        charsIn = IOKit.newInputStream(new CharArrayReader(chars), new ErrorCharset());
        assertThrows(IOException.class, charsIn::read);
    }

    private void testInputStreamLimited(int dataSize) throws Exception {
        byte[] data = randomBytes(dataSize);
        testInputStream(
            IOKit.limitedInputStream(IOKit.newInputStream(data), data.length), data,
            true, false, false
        );
        testInputStream(
            IOKit.limitedInputStream(
                IOKit.newInputStream(data), data.length * 2),
            data,
            true, false, false
        );
        testInputStream(
            IOKit.limitedInputStream(
                IOKit.newInputStream(data), data.length - 5),
            Arrays.copyOf(data, data.length - 5),
            true, false, false
        );
    }

    private void testByteInputAsInputStream(int dataSize) throws Exception {
        byte[] data = randomBytes(dataSize);
        ByteInput reader = ByteInput.from(data);
        testInputStream(reader.asInputStream(), data, false, false, true);
        data = randomBytes(dataSize + 12);
        reader = ByteInput.from(data, 6, dataSize);
        testInputStream(
            reader.asInputStream(),
            Arrays.copyOfRange(data, 6, data.length - 6),
            false, false, true
        );
    }

    public static void testInputStream(
        InputStream in, byte[] data, boolean available, boolean close, boolean resetFirst
    ) throws Exception {

        assertEquals(0, in.read(new byte[10], 0, 0));
        assertEquals(0, in.read(new byte[0]));
        assertEquals(0, in.skip(0));
        assertEquals(0, in.skip(-1));
        assertThrows(IndexOutOfBoundsException.class, () -> in.read(new byte[10], 2, -1));
        assertThrows(IndexOutOfBoundsException.class, () -> in.read(new byte[10], -2, 1));
        assertThrows(IndexOutOfBoundsException.class, () -> in.read(new byte[1], 0, 2));

        {
            // mark/reset
            if (resetFirst) {
                in.reset();
            } else {
                assertThrows(IOException.class, in::reset);
            }
            in.mark(0);
            if (in.markSupported()) {
                in.reset();
            } else {
                assertThrows(IOException.class, in::reset);
            }
        }

        if (data.length == 0) {
            testEndInputStream(in);
            in.close();
            in.mark(0);
            return;
        }

        int hasRead = 0;

        {
            // read()
            if (available) {
                assertEquals(in.available(), data.length - hasRead);
            } else {
                assertTrue(in.available() <= data.length - hasRead && in.available() >= 0);
            }
            in.mark(3);
            assertEquals((byte) in.read(), data[0]);
            assertEquals((byte) in.read(), data[1]);
            assertEquals((byte) in.read(), data[2]);
            if (in.markSupported()) {
                in.reset();
                assertEquals((byte) in.read(), data[0]);
                assertEquals((byte) in.read(), data[1]);
                assertEquals((byte) in.read(), data[2]);
            }
            hasRead += 3;
        }
        {
            // read(byte[])
            if (available) {
                assertEquals(in.available(), data.length - hasRead);
            } else {
                assertTrue(in.available() <= data.length - hasRead && in.available() >= 0);
            }
            byte[] dst = new byte[13];
            in.mark(dst.length);
            assertEquals(in.read(dst), dst.length);
            assertArrayEquals(dst, Arrays.copyOfRange(data, hasRead, hasRead + dst.length));
            if (in.markSupported()) {
                in.reset();
                dst = new byte[13];
                assertEquals(in.read(dst), dst.length);
                assertArrayEquals(dst, Arrays.copyOfRange(data, hasRead, hasRead + dst.length));
            }
            hasRead += dst.length;
        }
        {
            // read(byte[], int, int)
            if (available) {
                assertEquals(in.available(), data.length - hasRead);
            } else {
                assertTrue(in.available() <= data.length - hasRead && in.available() >= 0);
            }
            int readSize = 6;
            byte[] dst = new byte[readSize + 4];
            in.mark(readSize);
            assertEquals(readSize, in.read(dst, 2, readSize));
            assertArrayEquals(
                Arrays.copyOfRange(dst, 2, 2 + readSize),
                Arrays.copyOfRange(data, hasRead, hasRead + readSize)
            );
            if (in.markSupported()) {
                in.reset();
                dst = new byte[readSize + 4];
                assertEquals(readSize, in.read(dst, 2, readSize));
                assertArrayEquals(
                    Arrays.copyOfRange(dst, 2, 2 + readSize),
                    Arrays.copyOfRange(data, hasRead, hasRead + readSize)
                );
            }
            hasRead += readSize;
        }
        {
            // skip
            if (available) {
                assertEquals(in.available(), data.length - hasRead);
            } else {
                assertTrue(in.available() <= data.length - hasRead && in.available() >= 0);
            }
            int skip = 11;
            in.mark(skip);
            assertEquals(0, in.skip(0));
            assertEquals(0, in.skip(-1));
            assertEquals(skip, in.skip(skip));
            if (in.markSupported()) {
                in.reset();
                assertEquals(0, in.skip(0));
                assertEquals(0, in.skip(-1));
                assertEquals(skip, in.skip(skip));
            }
            hasRead += skip;
        }
        {
            // read all
            if (available) {
                assertEquals(in.available(), data.length - hasRead);
            } else {
                assertTrue(in.available() <= data.length - hasRead && in.available() >= 0);
            }
            in.mark(data.length - hasRead);
            int remainingSize = data.length - hasRead;
            byte[] remaining = new byte[remainingSize * 2];
            assertEquals(in.read(remaining), remainingSize);
            assertEquals(-1, in.read());
            assertArrayEquals(
                Arrays.copyOf(remaining, remainingSize),
                Arrays.copyOfRange(data, hasRead, data.length)
            );
            if (in.markSupported()) {
                in.reset();
                byte[] remaining2 = new byte[remainingSize * 2];
                assertEquals(in.read(remaining2), remainingSize);
                assertEquals(-1, in.read());
                assertArrayEquals(
                    Arrays.copyOf(remaining2, remainingSize),
                    Arrays.copyOfRange(data, hasRead, data.length)
                );
                assertArrayEquals(
                    remaining,
                    remaining2
                );
            }
            hasRead += remainingSize;
        }
        assertEquals(hasRead, data.length);
        testEndInputStream(in);

        // close
        in.close();
        in.close();
        in.mark(0);
        if (close) {
            assertThrows(IOException.class, () -> in.read());
            assertThrows(IOException.class, () -> in.read(new byte[1]));
            assertThrows(IOException.class, () -> in.read(new byte[1], 0, 1));
            in.close();
        }
    }

    private static void testEndInputStream(InputStream in) throws Exception {
        assertEquals(0, in.available());
        assertEquals(-1, in.read());
        assertEquals(-1, in.read(new byte[10]));
        assertEquals(-1, in.read(new byte[10], 0, 1));
        assertEquals(0, in.skip(999));
        assertEquals(0, in.skip(0));
        assertEquals(0, in.skip(-1));
    }

    @Test
    public void testReader() throws Exception {
        testReader(128);
        testReader(256);
        testReader(512);
        testReader(1024);
        {
            // empty
            testReader(IOKit.emptyReader(), new char[0], true, false, false);
        }
        {
            // limited
            assertEquals(
                -1,
                IOKit.limitedReader(new CharArrayReader(new char[100]), 0).read()
            );
            assertEquals(
                -1,
                IOKit.limitedReader(new CharArrayReader(new char[100]), 0).read(new char[100])
            );
        }
        {
            // CharInput
            ScriptedReader tin = new ScriptedReader(new char[0]);
            tin.nextOp(ScriptedOp.ioException(), 99);
            CharInput reader = CharInput.from(tin);
            Reader in = reader.asReader();
            assertThrows(IOException.class, in::read);
            assertThrows(IOException.class, () -> in.read(new char[10]));
            assertThrows(IOException.class, () -> in.skip(1));
            assertThrows(IOException.class, () -> in.mark(1));
            assertThrows(IOException.class, in::reset);
            assertThrows(IOException.class, in::close);
        }
    }

    private void testReader(int dataSize) throws Exception {
        {
            // chars
            IOTester.testReader(
                data -> IOKit.newReader(data),
                dataSize(dataSize), exactReady(false), closeable(false), resetWithoutMarkThrows(false),
                negativeSkipThrows(true)
            );
            assertThrows(IOException.class, () -> IOKit.newReader(new char[1]).reset());
            assertTrue(IOKit.newReader(new char[1]).ready());
            char[] data = randomChars(dataSize + 12);
            testReader(
                IOKit.newReader(data, 6, dataSize),
                Arrays.copyOfRange(data, 6, data.length - 6),
                true, false, false
            );
        }
        {
            // string
            IOTester.testReader(
                data -> IOKit.newReader(new String(data)),
                dataSize(dataSize), exactReady(false), closeable(false), resetWithoutMarkThrows(false),
                negativeSkipThrows(true)
            );
            assertThrows(IOException.class, () -> IOKit.newReader("1").reset());
            assertTrue(IOKit.newReader("1").ready());
            char[] data = randomChars(dataSize + 12);
            testReader(
                IOKit.newReader(new String(data), 6, data.length - 6),
                Arrays.copyOfRange(data, 6, data.length - 6),
                true, false, false
            );
        }
        {
            // buffer
            IOTester.testReader(
                data -> IOKit.newReader(CharBuffer.wrap(data)),
                dataSize(dataSize), exactReady(false), closeable(false), resetWithoutMarkThrows(false),
                negativeSkipThrows(true)
            );
            assertThrows(IOException.class, () -> IOKit.newReader(CharBuffer.wrap(new char[1])).reset());
            assertTrue(IOKit.newReader(CharBuffer.wrap(new char[1])).ready());
        }
        testReaderCharset(dataSize);
        testReaderLimited(dataSize);
        testCharInputAsReader(dataSize);
    }

    private void testReaderCharset(int dataSize) throws Exception {
        char[] chars = randomChars(dataSize, '0', '9');
        byte[] charBytes = new String(chars).getBytes(StandardCharsets.UTF_8);
        Reader charsIn = IOKit.newReader(IOKit.newInputStream(charBytes));
        testReader(charsIn, chars, false, false, false);
        assertThrows(IOException.class, charsIn::read);
        // chinese: '\u4e00' - '\u9fff'
        chars = randomChars(dataSize, '\u4e00', '\u4e01');
        charBytes = new String(chars).getBytes(StandardCharsets.UTF_8);
        charsIn = IOKit.newReader(IOKit.newInputStream(charBytes));
        testReader(charsIn, chars, false, false, false);
        assertThrows(IOException.class, charsIn::read);
        // emoji: "\uD83D\uDD1E"
        for (int i = 0; i < chars.length; i += 2) {
            chars[i] = '\uD83D';
            chars[i + 1] = '\uDD1E';
        }
        charBytes = new String(chars).getBytes(StandardCharsets.UTF_8);
        charsIn = IOKit.newReader(IOKit.newInputStream(charBytes));
        testReader(charsIn, chars, false, false, false);
        assertThrows(IOException.class, charsIn::read);
        // error: 0xC1
        charsIn = IOKit.newReader(IOKit.newInputStream(charBytes), new ErrorCharset());
        assertThrows(IOException.class, charsIn::read);
        // 1 byte -> 3 char
        byte[] fakeBytes = randomBytes(dataSize);
        char[] fakeChars = new char[fakeBytes.length * 3];
        for (int i = 0; i < fakeBytes.length; i++) {
            fakeChars[i * 3] = (char) fakeBytes[i];
            fakeChars[i * 3 + 1] = (char) fakeBytes[i];
            fakeChars[i * 3 + 2] = (char) fakeBytes[i];
        }
        charsIn = IOKit.newReader(IOKit.newInputStream(fakeBytes), new ByteToNCharCharset(3));
        testReader(charsIn, fakeChars, false, false, false);
        assertThrows(IOException.class, charsIn::read);
    }

    private void testReaderLimited(int dataSize) throws Exception {
        char[] data = randomChars(dataSize);
        testReader(
            IOKit.limitedReader(IOKit.newReader(data), data.length), data,
            true, false, false
        );
        testReader(
            IOKit.limitedReader(
                IOKit.newReader(data), data.length * 2),
            data,
            true, false, false
        );
        testReader(
            IOKit.limitedReader(
                IOKit.newReader(data), data.length - 5),
            Arrays.copyOf(data, data.length - 5),
            true, false, false
        );
    }

    private void testCharInputAsReader(int dataSize) throws Exception {
        char[] data = randomChars(dataSize);
        CharInput reader = CharInput.from(data);
        testReader(reader.asReader(), data, false, false, true);
        data = randomChars(dataSize + 12);
        reader = CharInput.from(data, 6, dataSize);
        testReader(
            reader.asReader(),
            Arrays.copyOfRange(data, 6, data.length - 6),
            false, false, true
        );
    }

    public static void testReader(
        Reader in, char[] data, boolean ready, boolean close, boolean resetFirst
    ) throws Exception {

        assertEquals(0, in.read(new char[10], 0, 0));
        assertEquals(0, in.read(new char[0]));
        if (data.length > 0) {
            assertEquals(0, in.read(CharBuffer.allocate(0)));
        }
        assertEquals(0, in.skip(0));
        assertThrows(IllegalArgumentException.class, () -> in.skip(-1));
        // assertEquals(in.skip(-1), 0);
        assertThrows(IndexOutOfBoundsException.class, () -> in.read(new char[10], 2, -1));
        assertThrows(IndexOutOfBoundsException.class, () -> in.read(new char[10], -2, 1));
        assertThrows(IndexOutOfBoundsException.class, () -> in.read(new char[1], 0, 2));

        if (ready) {
            assertTrue(in.ready());
        } else {
            in.ready();
        }

        {
            // mark/reset
            if (resetFirst) {
                in.reset();
            } else {
                assertThrows(IOException.class, in::reset);
            }
            if (in.markSupported()) {
                in.mark(0);
                in.reset();
            } else {
                assertThrows(IOException.class, in::reset);
            }
        }

        if (data.length == 0) {
            testEndReader(in);
            in.close();
            if (in.markSupported()) {
                in.mark(0);
            }
            return;
        }

        int hasRead = 0;

        {
            // read()
            if (in.markSupported()) {
                in.mark(3);
            }
            assertEquals((char) in.read(), data[0]);
            assertEquals((char) in.read(), data[1]);
            assertEquals((char) in.read(), data[2]);
            if (in.markSupported()) {
                in.reset();
                assertEquals((char) in.read(), data[0]);
                assertEquals((char) in.read(), data[1]);
                assertEquals((char) in.read(), data[2]);
            }
            hasRead += 3;
        }
        {
            // read(byte[])
            char[] dst = new char[13];
            if (in.markSupported()) {
                in.mark(dst.length);
            }
            assertEquals(in.read(dst), dst.length);
            assertArrayEquals(dst, Arrays.copyOfRange(data, hasRead, hasRead + dst.length));
            if (in.markSupported()) {
                in.reset();
                dst = new char[13];
                assertEquals(in.read(dst), dst.length);
                assertArrayEquals(dst, Arrays.copyOfRange(data, hasRead, hasRead + dst.length));
            }
            hasRead += dst.length;
        }
        {
            // read(byte[], int, int)
            int readSize = 6;
            char[] dst = new char[readSize + 4];
            if (in.markSupported()) {
                in.mark(readSize);
            }
            assertEquals(readSize, in.read(dst, 2, readSize));
            assertArrayEquals(
                Arrays.copyOfRange(dst, 2, 2 + readSize),
                Arrays.copyOfRange(data, hasRead, hasRead + readSize)
            );
            if (in.markSupported()) {
                in.reset();
                dst = new char[readSize + 4];
                assertEquals(readSize, in.read(dst, 2, readSize));
                assertArrayEquals(
                    Arrays.copyOfRange(dst, 2, 2 + readSize),
                    Arrays.copyOfRange(data, hasRead, hasRead + readSize)
                );
            }
            hasRead += readSize;
        }
        {
            // read(CharBuffer)
            CharBuffer dst = CharBuffer.allocate(6);
            if (in.markSupported()) {
                in.mark(dst.capacity());
            }
            assertEquals(in.read(dst), dst.capacity());
            assertEquals(dst.position(), dst.capacity());
            assertArrayEquals(dst.array(), Arrays.copyOfRange(data, hasRead, hasRead + dst.capacity()));
            if (in.markSupported()) {
                in.reset();
                dst = CharBuffer.allocate(6);
                assertEquals(in.read(dst), dst.capacity());
                assertEquals(dst.position(), dst.capacity());
                assertArrayEquals(dst.array(), Arrays.copyOfRange(data, hasRead, hasRead + dst.capacity()));
            }
            hasRead += dst.capacity();
        }
        {
            // skip
            int skip = 11;
            if (in.markSupported()) {
                in.mark(skip);
            }
            assertEquals(0, in.skip(0));
            assertThrows(IllegalArgumentException.class, () -> in.skip(-1));
            // assertEquals(in.skip(-1), 0);
            assertEquals(skip, in.skip(skip));
            if (in.markSupported()) {
                in.reset();
                assertEquals(0, in.skip(0));
                assertThrows(IllegalArgumentException.class, () -> in.skip(-1));
                // assertEquals(in.skip(-1), 0);
                assertEquals(skip, in.skip(skip));
            }
            hasRead += skip;
        }
        {
            // read all
            if (in.markSupported()) {
                in.mark(data.length - hasRead);
            }
            int remainingSize = data.length - hasRead;
            char[] remaining = new char[remainingSize * 2];
            assertEquals(in.read(remaining), remainingSize);
            assertEquals(-1, in.read());
            assertArrayEquals(
                Arrays.copyOf(remaining, remainingSize),
                Arrays.copyOfRange(data, hasRead, data.length)
            );
            if (in.markSupported()) {
                in.reset();
                char[] remaining2 = new char[remainingSize * 2];
                assertEquals(in.read(remaining2), remainingSize);
                assertEquals(-1, in.read());
                assertArrayEquals(
                    Arrays.copyOf(remaining2, remainingSize),
                    Arrays.copyOfRange(data, hasRead, data.length)
                );
                assertArrayEquals(
                    remaining,
                    remaining2
                );
            }
            hasRead += remainingSize;
        }
        assertEquals(hasRead, data.length);
        testEndReader(in);

        // close
        in.close();
        in.close();
        if (close) {
            assertThrows(IOException.class, () -> in.read());
            assertThrows(IOException.class, () -> in.read(new char[1]));
            assertThrows(IOException.class, () -> in.read(new char[1], 0, 1));
            assertThrows(IOException.class, () -> in.read(CharBuffer.allocate(1)));
            in.close();
        }
    }

    private static void testEndReader(Reader in) throws Exception {
        assertEquals(-1, in.read());
        assertEquals(-1, in.read(new char[10]));
        assertEquals(-1, in.read(new char[10], 0, 1));
        assertEquals(-1, in.read(CharBuffer.allocate(1)));
        assertEquals(0, in.skip(999));
        assertEquals(0, in.skip(0));
        assertThrows(IllegalArgumentException.class, () -> in.skip(-1));
        // assertEquals(in.skip(-1), 0);
    }

    @Test
    public void testOutputStream() throws Exception {
        testOutputStream(128);
        testOutputStream(256);
        testOutputStream(512);
        testOutputStream(1024);
        {
            // null
            testOutputStream(IOKit.nullOutputStream(), new byte[1024], false, false);
        }
        {
            // error
            RandomAccessFile raf = new FakeFile(new byte[0]);
            raf.close();
            assertThrows(IllegalArgumentException.class, () -> IOKit.newOutputStream(raf, -1));
            assertThrows(IORuntimeException.class, () -> IOKit.newOutputStream(raf, 0));
        }
        {
            // limited
            assertThrows(IOException.class, () ->
                IOKit.limitedOutputStream(new BytesBuilder(), 0).write(1));
            assertThrows(IOException.class, () ->
                IOKit.limitedOutputStream(new BytesBuilder(), 0).write(new byte[1]));
        }
    }

    private void testOutputStream(int dataSize) throws Exception {
        {
            // bytes
            testByteArrayOutputStream(dataSize);
            byte[] data = randomBytes(dataSize);
            byte[] dst = new byte[data.length + 10];
            OutputStream out = IOKit.newOutputStream(dst, 5, data.length);
            testOutputStream(out, data, true, false);
            assertArrayEquals(Arrays.copyOfRange(dst, 5, dst.length - 5), data);
        }
        {
            // buffer
            testByteBufferOutputStream(dataSize);
        }
        testOutputStreamFile(dataSize);
        testOutputStreamChars(dataSize);
        testOutputStreamLimited(dataSize);
    }

    private void testOutputStreamFile(int dataSize) throws Exception {
        byte[] data = randomBytes(dataSize);
        BytesBuilder builder = new BytesBuilder();
        RandomAccessFile raf = new FakeFile(builder);
        OutputStream out = IOKit.newOutputStream(raf, 6);
        testOutputStream(out, data, false, true);
        assertArrayEquals(builder.toByteArray(), data);
    }

    private void testOutputStreamChars(int dataSize) throws Exception {
        CharArrayWriter builder = new CharArrayWriter();
        char[] chars = randomChars(dataSize, '0', '9');
        byte[] charBytes = new String(chars).getBytes(StandardCharsets.UTF_8);
        OutputStream out = IOKit.newOutputStream(builder);
        testOutputStream(out, charBytes, false, true);
        assertArrayEquals(builder.toCharArray(), chars);
        // chinese: '\u4e00' - '\u9fff'
        builder.reset();
        chars = randomChars(dataSize, '\u4e00', '\u4e01');
        charBytes = new String(chars).getBytes(StandardCharsets.UTF_8);
        out = IOKit.newOutputStream(builder);
        testOutputStream(out, charBytes, false, true);
        assertArrayEquals(builder.toCharArray(), chars);
        // emoji: "\uD83D\uDD1E"
        builder.reset();
        for (int i = 0; i < chars.length; i += 2) {
            chars[i] = '\uD83D';
            chars[i + 1] = '\uDD1E';
        }
        charBytes = new String(chars).getBytes(StandardCharsets.UTF_8);
        out = IOKit.newOutputStream(builder);
        testOutputStream(out, charBytes, false, true);
        assertArrayEquals(builder.toCharArray(), chars);
        // fake charset
        builder.reset();
        byte[] fakeBytes = randomBytes(dataSize);
        char[] fakeChars = new char[fakeBytes.length * 2];
        for (int i = 0; i < fakeBytes.length; i++) {
            fakeChars[i * 2] = (char) fakeBytes[i];
            fakeChars[i * 2 + 1] = (char) fakeBytes[i];
        }
        out = IOKit.newOutputStream(builder, new ByteToNCharCharset(2));
        testOutputStream(out, fakeBytes, false, true);
        assertArrayEquals(builder.toCharArray(), fakeChars);
        // error: 0xC1
        builder.reset();
        OutputStream errOut = IOKit.newOutputStream(builder, new ErrorCharset());
        assertThrows(IOException.class, () -> errOut.write(new byte[10]));
    }

    @Test
    public void testAppenderOutputStreamWithoutFlushOrClose() throws Exception {
        StringBuilder builder = new StringBuilder();
        Appendable appender = new Appendable() {

            @Override
            public Appendable append(CharSequence csq) {
                builder.append(csq);
                return this;
            }

            @Override
            public Appendable append(CharSequence csq, int start, int end) {
                builder.append(csq, start, end);
                return this;
            }

            @Override
            public Appendable append(char c) {
                builder.append(c);
                return this;
            }
        };
        OutputStream out = IOKit.newOutputStream(appender, StandardCharsets.UTF_8);
        out.write("abc".getBytes(StandardCharsets.UTF_8));
        out.flush();
        out.close();
        assertEquals("abc", builder.toString());
    }

    private void testOutputStreamLimited(int dataSize) throws Exception {
        byte[] data = randomBytes(dataSize);
        BytesBuilder builder = new BytesBuilder();
        testOutputStream(
            IOKit.limitedOutputStream(builder, data.length),
            data,
            true, false
        );
        assertArrayEquals(builder.toByteArray(), data);
        builder.reset();
        testOutputStream(
            IOKit.limitedOutputStream(builder, data.length - 5),
            Arrays.copyOf(data, data.length - 5),
            true, false
        );
        assertArrayEquals(builder.toByteArray(), Arrays.copyOf(data, data.length - 5));
    }

    private void testOutputStream(OutputStream out, byte[] data, boolean limited, boolean close) throws Exception {

        assertThrows(IndexOutOfBoundsException.class, () -> out.write(new byte[10], 2, -1));
        assertThrows(IndexOutOfBoundsException.class, () -> out.write(new byte[10], -2, 1));
        assertThrows(IndexOutOfBoundsException.class, () -> out.write(new byte[1], 0, 2));

        int hasWritten = 0;

        {
            // write
            out.write(data[0]);
            out.write(data[1]);
            out.write(data[2]);
            out.flush();
            hasWritten += 3;
        }
        {
            // write(byte[])
            out.write(new byte[0]);
            out.write(Arrays.copyOfRange(data, hasWritten, hasWritten + 13));
            out.flush();
            hasWritten += 13;
        }
        {
            // write(byte[], int, int)
            out.write(new byte[1], 0, 0);
            byte[] subData = Arrays.copyOfRange(data, hasWritten - 5, data.length);
            out.write(subData, 5, data.length - hasWritten);
            out.flush();
        }

        if (limited) {
            assertThrows(IOException.class, () -> out.write(1));
            assertThrows(IOException.class, () -> out.write(new byte[1]));
            assertThrows(IOException.class, () -> out.write(new byte[1], 0, 1));
        }

        out.close();
        out.close();

        if (close) {
            assertThrows(IOException.class, () -> out.write(1));
            assertThrows(IOException.class, () -> out.write(new byte[1]));
            assertThrows(IOException.class, () -> out.write(new byte[1], 0, 1));
            assertThrows(IOException.class, out::flush);
            out.close();
        }
    }

    @Test
    public void testWriter() throws Exception {
        testWriter(256);
        testWriter(256);
        testWriter(512);
        testWriter(1024);

        // null
        testWriter(IOKit.nullWriter(), new char[1024], false, false);

        // limited
        assertThrows(IOException.class, () ->
            IOKit.limitedWriter(new CharArrayWriter(), 0).write(1));
        assertThrows(IOException.class, () ->
            IOKit.limitedWriter(new CharArrayWriter(), 0).write(new char[1]));
    }

    private void testWriter(int dataSize) throws Exception {
        {
            // chars
            testCharArrayWriter(dataSize);
            char[] data = randomChars(dataSize);
            char[] dst = new char[data.length + 10];
            Writer out = IOKit.newWriter(dst, 5, data.length);
            testWriter(out, data, true, false);
            assertArrayEquals(Arrays.copyOfRange(dst, 5, dst.length - 5), data);
        }
        {
            // buffer
            testCharBufferWriter(dataSize);
        }
        testWriterChars(dataSize);
        testWriterLimited(dataSize);
    }

    private void testWriterChars(int dataSize) throws Exception {
        BytesBuilder builder = new BytesBuilder();
        char[] chars = randomChars(dataSize, '0', '9');
        byte[] charBytes = new String(chars).getBytes(StandardCharsets.UTF_8);
        Writer out = IOKit.newWriter(builder);
        testWriter(out, chars, false, true);
        assertArrayEquals(builder.toByteArray(), charBytes);
        // chinese: '\u4e00' - '\u9fff'
        builder.reset();
        chars = randomChars(dataSize, '\u4e00', '\u4e01');
        charBytes = new String(chars).getBytes(StandardCharsets.UTF_8);
        out = IOKit.newWriter(builder);
        testWriter(out, chars, false, true);
        assertArrayEquals(builder.toByteArray(), charBytes);
        // emoji: "\uD83D\uDD1E"
        builder.reset();
        for (int i = 0; i < chars.length; i += 2) {
            chars[i] = '\uD83D';
            chars[i + 1] = '\uDD1E';
        }
        charBytes = new String(chars).getBytes(StandardCharsets.UTF_8);
        out = IOKit.newWriter(builder);
        testWriter(out, chars, false, true);
        assertArrayEquals(builder.toByteArray(), charBytes);
        // error: U+DD88
        builder.reset();
        Writer errOut = IOKit.newWriter(builder, new ErrorCharset());
        assertThrows(IOException.class, () -> errOut.write(new char[10]));
    }

    private void testWriterLimited(int dataSize) throws Exception {
        char[] data = randomChars(dataSize);
        CharArrayWriter builder = new CharArrayWriter();
        testWriter(
            IOKit.limitedWriter(builder, data.length),
            data,
            true, false
        );
        assertArrayEquals(builder.toCharArray(), data);
        builder.reset();
        testWriter(
            IOKit.limitedWriter(builder, data.length - 5),
            Arrays.copyOf(data, data.length - 5),
            true, false
        );
        assertArrayEquals(builder.toCharArray(), Arrays.copyOf(data, data.length - 5));
    }

    private void testWriter(Writer out, char[] data, boolean limited, boolean close) throws Exception {

        assertThrows(IndexOutOfBoundsException.class, () -> out.write(new char[10], 2, -1));
        assertThrows(IndexOutOfBoundsException.class, () -> out.write(new char[10], -2, 1));
        assertThrows(IndexOutOfBoundsException.class, () -> out.write(new char[1], 0, 2));

        int hasWritten = 0;

        {
            // write
            out.write(data[0]);
            out.write(data[1]);
            out.append(data[2]);
            out.append(data[3]);
            out.flush();
            hasWritten += 4;
        }
        {
            // write(char[])
            out.write(new char[0]);
            out.write(Arrays.copyOfRange(data, hasWritten, hasWritten + 13));
            out.flush();
            hasWritten += 13;
        }
        {
            // write(char[], int, int)
            out.write(new char[1], 0, 0);
            char[] subData = Arrays.copyOfRange(data, hasWritten - 5, hasWritten + 5);
            out.write(subData, 5, 5);
            out.flush();
            hasWritten += 5;
        }
        {
            // write(String)
            out.write("");
            out.write(new String(Arrays.copyOfRange(data, hasWritten, hasWritten + 3)));
            out.flush();
            hasWritten += 3;
        }
        {
            // write(String, int, int)
            out.write("", 0, 0);
            char[] subData = Arrays.copyOfRange(data, hasWritten - 5, hasWritten + 3);
            out.write(new String(subData), 5, 3);
            out.flush();
            hasWritten += 3;
        }
        {
            // append(CharSequence)
            out.append("");
            out.append(new String(Arrays.copyOfRange(data, hasWritten, hasWritten + 3)));
            out.flush();
            hasWritten += 3;
        }
        {
            // append(CharSequence, int, int)
            out.append("", 0, 0);
            char[] subData = Arrays.copyOfRange(data, hasWritten - 5, data.length);
            out.append(new String(subData), 5, subData.length);
            out.flush();
        }

        if (limited) {
            assertThrows(IOException.class, () -> out.write(1));
            assertThrows(IOException.class, () -> out.write(new char[1]));
            assertThrows(IOException.class, () -> out.write(new char[1], 0, 1));
            assertThrows(IOException.class, () -> out.append('1'));
            assertThrows(IOException.class, () -> out.append("1"));
            assertThrows(IOException.class, () -> out.append("1", 0, 1));
        }

        out.close();
        out.close();

        if (close) {
            assertThrows(IOException.class, () -> out.write(1));
            assertThrows(IOException.class, () -> out.write(new char[1]));
            assertThrows(IOException.class, () -> out.write(new char[1], 0, 1));
            assertThrows(IOException.class, () -> out.append('1'));
            assertThrows(IOException.class, () -> out.append("1"));
            assertThrows(IOException.class, () -> out.append("1", 0, 1));
            assertThrows(IOException.class, out::flush);
            out.close();
        }
    }

    private static void testByteArrayOutputStream(int size) throws Exception {
        AtomicReference<byte[]> target = new AtomicReference<>();
        AtomicReference<CountingOutputStream> counter = new AtomicReference<>();
        IOTester.testOutputStream(
            () -> {
                byte[] array = new byte[size];
                CountingOutputStream out = new CountingOutputStream(IOKit.newOutputStream(array));
                target.set(array);
                counter.set(out);
                return out;
            },
            () -> Arrays.copyOf(target.get(), counter.get().count()),
            dataSize(size), offsets(0), closeable(false)
        );
        OutputStream full = IOKit.newOutputStream(new byte[1]);
        full.write(1);
        assertThrows(IOException.class, () -> full.write(1));
    }

    private static void testByteBufferOutputStream(int size) throws Exception {
        AtomicReference<ByteBuffer> target = new AtomicReference<>();
        IOTester.testOutputStream(
            () -> {
                ByteBuffer buffer = ByteBuffer.allocate(size);
                target.set(buffer);
                return IOKit.newOutputStream(buffer);
            },
            () -> {
                ByteBuffer copy = target.get().duplicate();
                copy.flip();
                byte[] array = new byte[copy.remaining()];
                copy.get(array);
                return array;
            },
            dataSize(size), offsets(0), closeable(false)
        );
        OutputStream full = IOKit.newOutputStream(ByteBuffer.allocate(1));
        full.write(1);
        assertThrows(IOException.class, () -> full.write(1));
    }

    private static void testCharArrayWriter(int size) throws Exception {
        AtomicReference<char[]> target = new AtomicReference<>();
        AtomicReference<CountingWriter> counter = new AtomicReference<>();
        IOTester.testWriter(
            () -> {
                char[] array = new char[size];
                CountingWriter writer = new CountingWriter(IOKit.newWriter(array));
                target.set(array);
                counter.set(writer);
                return writer;
            },
            () -> new String(target.get(), 0, counter.get().count()),
            dataSize(size), offsets(0), closeable(false), nullStringWriteThrows(true)
        );
        Writer full = IOKit.newWriter(new char[1]);
        full.write('a');
        assertThrows(IOException.class, () -> full.write('b'));
    }

    private static void testCharBufferWriter(int size) throws Exception {
        AtomicReference<CharBuffer> target = new AtomicReference<>();
        IOTester.testWriter(
            () -> {
                CharBuffer buffer = CharBuffer.allocate(size);
                target.set(buffer);
                return IOKit.newWriter(buffer);
            },
            () -> {
                CharBuffer copy = target.get().duplicate();
                copy.flip();
                return copy.toString();
            },
            dataSize(size), offsets(0), closeable(false), nullStringWriteThrows(true)
        );
        Writer full = IOKit.newWriter(CharBuffer.allocate(1));
        full.write('a');
        assertThrows(IOException.class, () -> full.write('b'));
    }

    @Test
    public void testDoImplementations() throws Exception {
        {
            class In extends AbstractInputStream {

                @Override
                protected int doRead(byte @Nonnull [] b, int off, int len) {
                    return 8;
                }

                @Override
                public int read() {
                    return 0;
                }
            }
            assertEquals(8, new In().read(new byte[1]));
            assertEquals(8, new In().read(new byte[1], 0, 1));
            assertThrows(IndexOutOfBoundsException.class, () -> new In().read(new byte[1], 0, -1));
            assertThrows(IndexOutOfBoundsException.class, () -> new In().read(new byte[1], -1, 1));
            assertThrows(IndexOutOfBoundsException.class, () -> new In().read(new byte[1], 0, 2));
        }
        {
            class In extends AbstractReader {

                @Override
                protected int doRead(char @Nonnull [] b, int off, int len) {
                    return 8;
                }

                @Override
                public int read() {
                    return 0;
                }

                @Override
                public void close() {
                }
            }
            assertEquals(8, new In().read(new char[1]));
            assertEquals(8, new In().read(new char[1], 0, 1));
            assertThrows(IndexOutOfBoundsException.class, () -> new In().read(new char[1], 0, -1));
            assertThrows(IndexOutOfBoundsException.class, () -> new In().read(new char[1], -1, 1));
            assertThrows(IndexOutOfBoundsException.class, () -> new In().read(new char[1], 0, 2));
        }
        {
            Var<Integer> v = Var.of(0);
            class Out extends AbstractOutputStream {

                @Override
                protected void doWrite(byte @Nonnull [] b, int off, int len) {
                    v.set(8);
                }

                @Override
                public void write(int b) {
                }
            }
            new Out().write(new byte[1]);
            assertEquals(8, v.get());
            v.clear();
            new Out().write(new byte[1], 0, 1);
            assertEquals(8, v.get());
            assertThrows(IndexOutOfBoundsException.class, () -> new Out().write(new byte[1], 0, -1));
            assertThrows(IndexOutOfBoundsException.class, () -> new Out().write(new byte[1], -1, 1));
            assertThrows(IndexOutOfBoundsException.class, () -> new Out().write(new byte[1], 0, 2));
        }
        {
            Var<Integer> v = Var.of(0);
            class Out extends AbstractWriter {

                @Override
                protected void doWrite(char @Nonnull [] b, int off, int len) {
                    v.set(8);
                }

                @Override
                protected void doWrite(@Nonnull String str, int off, int len) {
                    v.set(8);
                }

                @Override
                public void write(int b) {
                }

                @Override
                public void flush() {
                }

                @Override
                public void close() {
                }
            }
            new Out().write(new char[1]);
            assertEquals(8, v.get());
            v.clear();
            new Out().write(new char[1], 0, 1);
            assertEquals(8, v.get());
            assertThrows(IndexOutOfBoundsException.class, () -> new Out().write(new char[1], 0, -1));
            assertThrows(IndexOutOfBoundsException.class, () -> new Out().write(new char[1], -1, 1));
            assertThrows(IndexOutOfBoundsException.class, () -> new Out().write(new char[1], 0, 2));
            v.clear();
            new Out().write("1");
            assertEquals(8, v.get());
            v.clear();
            new Out().write("1", 0, 1);
            assertEquals(8, v.get());
            assertThrows(IndexOutOfBoundsException.class, () -> new Out().write("1", 0, -1));
            assertThrows(IndexOutOfBoundsException.class, () -> new Out().write("1", -1, 1));
            assertThrows(IndexOutOfBoundsException.class, () -> new Out().write("1", 0, 2));
        }
    }

    @Test
    public void testSingletons() throws Exception {
        assertSame(IOKit.emptyInputStream(), IOKit.emptyInputStream());
        assertSame(IOKit.emptyReader(), IOKit.emptyReader());
        assertSame(IOKit.nullOutputStream(), IOKit.nullOutputStream());
        assertSame(IOKit.nullWriter(), IOKit.nullWriter());
    }

    private static final class CountingOutputStream extends FilterOutputStream {

        private int count;

        private CountingOutputStream(OutputStream out) {
            super(out);
        }

        @Override
        public void write(int b) throws IOException {
            out.write(b);
            count++;
        }

        @Override
        public void write(byte[] b, int off, int len) throws IOException {
            out.write(b, off, len);
            count += len;
        }

        private int count() {
            return count;
        }
    }

    private static final class CountingWriter extends FilterWriter {

        private int count;

        private CountingWriter(Writer out) {
            super(out);
        }

        @Override
        public void write(int c) throws IOException {
            super.write(c);
            count++;
        }

        @Override
        public void write(char[] cbuf, int off, int len) throws IOException {
            super.write(cbuf, off, len);
            count += len;
        }

        @Override
        public void write(String str, int off, int len) throws IOException {
            super.write(str, off, len);
            count += len;
        }

        private int count() {
            return count;
        }
    }

    private static final class ErrorCharset extends Charset {

        private ErrorCharset() {
            super("error", new String[0]);
        }

        @Override
        public boolean contains(Charset cs) {
            return false;
        }

        @Override
        public CharsetDecoder newDecoder() {
            return new CharsetDecoder(this, 1f, 1f) {
                @Override
                protected CoderResult decodeLoop(ByteBuffer in, CharBuffer out) {
                    return CoderResult.unmappableForLength(1);
                }
            };
        }

        @Override
        public CharsetEncoder newEncoder() {
            return new CharsetEncoder(this, 1f, 1f) {
                @Override
                protected CoderResult encodeLoop(CharBuffer in, ByteBuffer out) {
                    return CoderResult.unmappableForLength(1);
                }

                @Override
                public boolean isLegalReplacement(byte[] repl) {
                    return true;
                }
            };
        }
    }

    private static final class ByteToNCharCharset extends Charset {

        private final int byteToNChar;

        private ByteToNCharCharset(int byteToNChar) {
            super("ByteToNChar", new String[0]);
            this.byteToNChar = byteToNChar;
        }

        @Override
        public boolean contains(Charset cs) {
            return false;
        }

        @Override
        public CharsetDecoder newDecoder() {
            return new CharsetDecoder(
                this, 1f, 1f
            ) {
                @Override
                protected CoderResult decodeLoop(ByteBuffer in, CharBuffer out) {
                    while (in.hasRemaining()) {
                        if (out.remaining() >= byteToNChar) {
                            byte b = in.get();
                            for (int i = 0; i < byteToNChar; i++) {
                                out.put((char) b);
                            }
                        } else {
                            return CoderResult.OVERFLOW;
                        }
                    }
                    return CoderResult.UNDERFLOW;
                }
            };
        }

        @Override
        public CharsetEncoder newEncoder() {
            return new CharsetEncoder(this, 1f, 1f) {
                @Override
                protected CoderResult encodeLoop(CharBuffer in, ByteBuffer out) {
                    while (in.remaining() >= byteToNChar) {
                        if (out.hasRemaining()) {
                            char c = in.get();
                            for (int i = 0; i < byteToNChar - 1; i++) {
                                in.get();
                            }
                            out.put((byte) c);
                        } else {
                            return CoderResult.OVERFLOW;
                        }
                    }
                    return CoderResult.UNDERFLOW;
                }

                @Override
                public boolean isLegalReplacement(byte[] repl) {
                    return true;
                }
            };
        }
    }
}
