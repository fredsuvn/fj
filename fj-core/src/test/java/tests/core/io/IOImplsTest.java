package tests.core.io;

import internal.test.io.scripted.ScriptedInputStream;
import internal.test.io.scripted.ScriptedOp;
import internal.test.io.scripted.ScriptedReader;
import internal.test.io.tester.IOTester;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import space.sunqian.annotation.Nonnull;
import space.sunqian.fj.base.bytes.BytesBuilder;
import space.sunqian.fj.io.AbstractInputStream;
import space.sunqian.fj.io.AbstractOutputStream;
import space.sunqian.fj.io.AbstractReader;
import space.sunqian.fj.io.AbstractWriter;
import space.sunqian.fj.io.ByteReader;
import space.sunqian.fj.io.CharReader;
import space.sunqian.fj.io.IOKit;
import space.sunqian.fj.io.IORuntimeException;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.CharArrayReader;
import java.io.CharArrayWriter;
import java.io.FilterOutputStream;
import java.io.Flushable;
import java.io.FilterWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.RandomAccessFile;
import java.io.Reader;
import java.io.StringReader;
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
import java.util.stream.Stream;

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

    @ParameterizedTest
    @ValueSource(ints = {128, 256, 512, 1024})
    public void testNewInputStreamBytes(int dataSize) throws Exception {
        IOTester.testInputStream(
            data -> IOKit.wrapInputStream(data),
            dataSize(dataSize), exactAvailable(true), closeable(false), resetWithoutMarkThrows(false)
        );
        assertThrows(IOException.class, () -> IOKit.wrapInputStream(new byte[1]).reset());
    }

    @ParameterizedTest
    @ValueSource(ints = {128, 256, 512, 1024})
    public void testNewInputStreamBytesRange(int dataSize) throws Exception {
        byte[] data = randomBytes(dataSize + 12);
        testInputStream(
            IOKit.wrapInputStream(data, 6, dataSize),
            Arrays.copyOfRange(data, 6, data.length - 6),
            true, false, false
        );
    }

    @ParameterizedTest
    @ValueSource(ints = {128, 256, 512, 1024})
    public void testNewInputStreamBuffer(int dataSize) throws Exception {
        IOTester.testInputStream(
            data -> IOKit.wrapInputStream(ByteBuffer.wrap(data)),
            dataSize(dataSize), exactAvailable(true), closeable(false), resetWithoutMarkThrows(false)
        );
        assertThrows(IOException.class, () -> IOKit.wrapInputStream(ByteBuffer.wrap(new byte[1])).reset());
    }

    @ParameterizedTest
    @ValueSource(ints = {128, 256, 512, 1024})
    public void testNewInputStreamFile(int dataSize) throws Exception {
        byte[] data = randomBytes(dataSize + 6);
        RandomAccessFile raf = new FakeFile(data);
        InputStream rafIn = IOKit.wrapInputStream(raf, 6);
        testInputStream(rafIn, Arrays.copyOfRange(data, 6, data.length), true, true, false);
    }

    @Test
    public void testNewInputStreamFileOffsetBeyondEnd() throws Exception {
        RandomAccessFile raf = new FakeFile(randomBytes(4));
        try (InputStream in = IOKit.wrapInputStream(raf, 10)) {
            assertEquals(0, in.available());
            assertEquals(-1, in.read());
        }
    }

    @ParameterizedTest
    @MethodSource("dataSizesAndCharKinds")
    public void testNewInputStreamChars(int dataSize, int kind) throws Exception {
        char[] chars = chars(dataSize, kind);
        byte[] charBytes = new String(chars).getBytes(StandardCharsets.UTF_8);
        InputStream charsIn = IOKit.wrapInputStream(new CharArrayReader(chars));
        testInputStream(charsIn, charBytes, false, false, false);
        assertThrows(IOException.class, charsIn::read);
    }

    @Test
    public void testNewInputStreamCharsetError() throws Exception {
        char[] chars = randomChars(128, '\u4e00', '\u4e01');
        InputStream charsIn = IOKit.wrapInputStream(new CharArrayReader(chars), new ErrorCharset());
        assertThrows(IOException.class, charsIn::read);
    }

    @Test
    public void testEmptyInputStream() throws Exception {
        testInputStream(IOKit.emptyInputStream(), new byte[0], true, false, false);
    }

    @Test
    public void testNewInputStreamInvalidLength() throws Exception {
        RandomAccessFile raf = new FakeFile(new byte[0]);
        try {
            assertThrows(IllegalArgumentException.class, () -> IOKit.wrapInputStream(raf, -1));
        } finally {
            raf.close();
        }
    }

    @Test
    public void testNewInputStreamClosedFile() throws Exception {
        RandomAccessFile raf = new FakeFile(new byte[0]);
        raf.close();
        assertThrows(IORuntimeException.class, () -> IOKit.wrapInputStream(raf, 0));
    }

    @ParameterizedTest
    @MethodSource("limitedNegativeLengthArgs")
    public void testLimitedNegativeLength(Executable executable) {
        assertThrows(IllegalArgumentException.class, executable);
    }

    @Test
    public void testLimitedInputStreamZero() throws Exception {
        assertEquals(-1, IOKit.limitedInputStream(new ByteArrayInputStream(new byte[100]), 0).read());
        assertEquals(
            -1,
            IOKit.limitedInputStream(new ByteArrayInputStream(new byte[100]), 0).read(new byte[100])
        );
    }

    @Test
    public void testLimitedInputStreamZeroLengthAtLimit() throws Exception {
        InputStream in = IOKit.limitedInputStream(new ByteArrayInputStream(new byte[]{1}), 1);
        assertEquals(1, in.read());
        assertEquals(0, in.read(new byte[0]));
        assertEquals(0, in.read(new byte[10], 0, 0));
    }

    @ParameterizedTest
    @MethodSource("byteReaderAsInputStreamErrorArgs")
    public void testByteReaderAsInputStreamError(Executable executable) throws Exception {
        assertThrows(IOException.class, executable);
    }

    @ParameterizedTest
    @MethodSource("limitedArgs")
    public void testNewInputStreamLimited(int dataSize, int limit) throws Exception {
        byte[] data = randomBytes(dataSize);
        byte[] expected = Arrays.copyOf(data, Math.min(data.length, limit));
        testInputStream(
            IOKit.limitedInputStream(IOKit.wrapInputStream(data), limit), expected,
            true, false, false
        );
    }

    @ParameterizedTest
    @ValueSource(ints = {128, 256, 512, 1024})
    public void testByteReaderAsInputStream(int dataSize) throws Exception {
        byte[] data = randomBytes(dataSize);
        ByteReader reader = ByteReader.from(data);
        testInputStream(reader.asInputStream(), data, false, false, true);
    }

    @ParameterizedTest
    @ValueSource(ints = {128, 256, 512, 1024})
    public void testByteReaderAsInputStreamRange(int dataSize) throws Exception {
        byte[] data = randomBytes(dataSize + 12);
        ByteReader reader = ByteReader.from(data, 6, dataSize);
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
                assertEquals(data.length - hasRead, in.available());
            } else {
                assertTrue(in.available() <= data.length - hasRead && in.available() >= 0);
            }
            in.mark(3);
            assertEquals(data[0], (byte) in.read());
            assertEquals(data[1], (byte) in.read());
            assertEquals(data[2], (byte) in.read());
            if (in.markSupported()) {
                in.reset();
                assertEquals(data[0], (byte) in.read());
                assertEquals(data[1], (byte) in.read());
                assertEquals(data[2], (byte) in.read());
            }
            hasRead += 3;
        }
        {
            // read(byte[])
            if (available) {
                assertEquals(data.length - hasRead, in.available());
            } else {
                assertTrue(in.available() <= data.length - hasRead && in.available() >= 0);
            }
            byte[] dst = new byte[13];
            in.mark(dst.length);
            assertEquals(dst.length, in.read(dst));
            assertArrayEquals(Arrays.copyOfRange(data, hasRead, hasRead + dst.length), dst);
            if (in.markSupported()) {
                in.reset();
                dst = new byte[13];
                assertEquals(dst.length, in.read(dst));
                assertArrayEquals(Arrays.copyOfRange(data, hasRead, hasRead + dst.length), dst);
            }
            hasRead += dst.length;
        }
        {
            // read(byte[], int, int)
            if (available) {
                assertEquals(data.length - hasRead, in.available());
            } else {
                assertTrue(in.available() <= data.length - hasRead && in.available() >= 0);
            }
            int readSize = 6;
            byte[] dst = new byte[readSize + 4];
            in.mark(readSize);
            assertEquals(readSize, in.read(dst, 2, readSize));
            assertArrayEquals(
                Arrays.copyOfRange(data, hasRead, hasRead + readSize),
                Arrays.copyOfRange(dst, 2, 2 + readSize)
            );
            if (in.markSupported()) {
                in.reset();
                dst = new byte[readSize + 4];
                assertEquals(readSize, in.read(dst, 2, readSize));
                assertArrayEquals(
                    Arrays.copyOfRange(data, hasRead, hasRead + readSize),
                    Arrays.copyOfRange(dst, 2, 2 + readSize)
                );
            }
            hasRead += readSize;
        }
        {
            // skip
            if (available) {
                assertEquals(data.length - hasRead, in.available());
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
                assertEquals(data.length - hasRead, in.available());
            } else {
                assertTrue(in.available() <= data.length - hasRead && in.available() >= 0);
            }
            in.mark(data.length - hasRead);
            int remainingSize = data.length - hasRead;
            byte[] remaining = new byte[remainingSize * 2];
            assertEquals(remainingSize, in.read(remaining));
            assertEquals(-1, in.read());
            assertArrayEquals(
                Arrays.copyOfRange(data, hasRead, data.length),
                Arrays.copyOf(remaining, remainingSize)
            );
            if (in.markSupported()) {
                in.reset();
                byte[] remaining2 = new byte[remainingSize * 2];
                assertEquals(remainingSize, in.read(remaining2));
                assertEquals(-1, in.read());
                assertArrayEquals(
                    Arrays.copyOfRange(data, hasRead, data.length),
                    Arrays.copyOf(remaining2, remainingSize)
                );
                assertArrayEquals(remaining, remaining2);
            }
            hasRead += remainingSize;
        }
        assertEquals(data.length, hasRead);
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

    @ParameterizedTest
    @ValueSource(ints = {128, 256, 512, 1024})
    public void testNewReaderChars(int dataSize) throws Exception {
        IOTester.testReader(
            data -> IOKit.wrapReader(data),
            dataSize(dataSize), exactReady(false), closeable(false), resetWithoutMarkThrows(false),
            negativeSkipThrows(true)
        );
        assertThrows(IOException.class, () -> IOKit.wrapReader(new char[1]).reset());
        assertTrue(IOKit.wrapReader(new char[1]).ready());
    }

    @ParameterizedTest
    @ValueSource(ints = {128, 256, 512, 1024})
    public void testNewReaderCharsRange(int dataSize) throws Exception {
        char[] data = randomChars(dataSize + 12);
        testReader(
            IOKit.wrapReader(data, 6, dataSize),
            Arrays.copyOfRange(data, 6, data.length - 6),
            true, false, false
        );
    }

    @ParameterizedTest
    @ValueSource(ints = {128, 256, 512, 1024})
    public void testNewReaderString(int dataSize) throws Exception {
        IOTester.testReader(
            data -> IOKit.wrapReader(new String(data)),
            dataSize(dataSize), exactReady(false), closeable(false), resetWithoutMarkThrows(false),
            negativeSkipThrows(true)
        );
        assertThrows(IOException.class, () -> IOKit.wrapReader("1").reset());
        assertTrue(IOKit.wrapReader("1").ready());
    }

    @ParameterizedTest
    @ValueSource(ints = {128, 256, 512, 1024})
    public void testNewReaderStringRange(int dataSize) throws Exception {
        char[] data = randomChars(dataSize + 12);
        testReader(
            IOKit.wrapReader(new String(data), 6, data.length - 6),
            Arrays.copyOfRange(data, 6, data.length - 6),
            true, false, false
        );
    }

    @ParameterizedTest
    @ValueSource(ints = {128, 256, 512, 1024})
    public void testNewReaderBuffer(int dataSize) throws Exception {
        IOTester.testReader(
            data -> IOKit.wrapReader(CharBuffer.wrap(data)),
            dataSize(dataSize), exactReady(false), closeable(false), resetWithoutMarkThrows(false),
            negativeSkipThrows(true)
        );
        assertThrows(IOException.class, () -> IOKit.wrapReader(CharBuffer.wrap(new char[1])).reset());
        assertTrue(IOKit.wrapReader(CharBuffer.wrap(new char[1])).ready());
    }

    @Test
    public void testEmptyReader() throws Exception {
        testReader(IOKit.emptyReader(), new char[0], true, false, false);
    }

    @ParameterizedTest
    @MethodSource("emptyReaders")
    public void testReadEmptyBufferAtEof(Reader reader) throws Exception {
        try (Reader in = reader) {
            assertEquals(0, in.read(CharBuffer.allocate(0)));
        }
    }

    @Test
    public void testLimitedReaderZero() throws Exception {
        assertEquals(-1, IOKit.limitedReader(new CharArrayReader(new char[100]), 0).read());
        assertEquals(
            -1,
            IOKit.limitedReader(new CharArrayReader(new char[100]), 0).read(new char[100])
        );
    }

    @Test
    public void testLimitedReaderZeroLengthAtLimit() throws Exception {
        Reader in = IOKit.limitedReader(new CharArrayReader(new char[]{'a'}), 1);
        assertEquals('a', in.read());
        assertEquals(0, in.read(new char[0]));
        assertEquals(0, in.read(new char[10], 0, 0));
        assertEquals(0, in.read(CharBuffer.allocate(0)));
    }

    @ParameterizedTest
    @MethodSource("charReaderAsReaderErrorArgs")
    public void testCharReaderAsReaderError(Executable executable) throws Exception {
        assertThrows(IOException.class, executable);
    }

    @ParameterizedTest
    @MethodSource("dataSizesAndCharKinds")
    public void testNewReaderCharset(int dataSize, int kind) throws Exception {
        char[] chars = chars(dataSize, kind);
        byte[] charBytes = new String(chars).getBytes(StandardCharsets.UTF_8);
        Reader charsIn = IOKit.wrapReader(IOKit.wrapInputStream(charBytes));
        testReader(charsIn, chars, false, false, false);
        assertThrows(IOException.class, charsIn::read);
    }

    @Test
    public void testNewReaderCharsetError() throws Exception {
        char[] chars = randomChars(128, '\u4e00', '\u4e01');
        byte[] charBytes = new String(chars).getBytes(StandardCharsets.UTF_8);
        Reader charsIn = IOKit.wrapReader(IOKit.wrapInputStream(charBytes), new ErrorCharset());
        assertThrows(IOException.class, charsIn::read);
    }

    @ParameterizedTest
    @ValueSource(ints = {128, 256, 512, 1024})
    public void testNewReaderByteToNCharCharset(int dataSize) throws Exception {
        byte[] fakeBytes = randomBytes(dataSize);
        char[] fakeChars = new char[fakeBytes.length * 3];
        for (int i = 0; i < fakeBytes.length; i++) {
            fakeChars[i * 3] = (char) fakeBytes[i];
            fakeChars[i * 3 + 1] = (char) fakeBytes[i];
            fakeChars[i * 3 + 2] = (char) fakeBytes[i];
        }
        Reader charsIn = IOKit.wrapReader(
            IOKit.wrapInputStream(fakeBytes), new ByteToNCharCharset(3));
        testReader(charsIn, fakeChars, false, false, false);
        assertThrows(IOException.class, charsIn::read);
    }

    @ParameterizedTest
    @MethodSource("limitedArgs")
    public void testNewReaderLimited(int dataSize, int limit) throws Exception {
        char[] data = randomChars(dataSize);
        char[] expected = Arrays.copyOf(data, Math.min(data.length, limit));
        testReader(
            IOKit.limitedReader(IOKit.wrapReader(data), limit), expected,
            true, false, false
        );
    }

    @ParameterizedTest
    @ValueSource(ints = {128, 256, 512, 1024})
    public void testCharReaderAsReader(int dataSize) throws Exception {
        char[] data = randomChars(dataSize);
        CharReader reader = CharReader.from(data);
        testReader(reader.asReader(), data, false, false, true);
    }

    @ParameterizedTest
    @ValueSource(ints = {128, 256, 512, 1024})
    public void testCharReaderAsReaderRange(int dataSize) throws Exception {
        char[] data = randomChars(dataSize + 12);
        CharReader reader = CharReader.from(data, 6, dataSize);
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
            assertEquals(data[0], (char) in.read());
            assertEquals(data[1], (char) in.read());
            assertEquals(data[2], (char) in.read());
            if (in.markSupported()) {
                in.reset();
                assertEquals(data[0], (char) in.read());
                assertEquals(data[1], (char) in.read());
                assertEquals(data[2], (char) in.read());
            }
            hasRead += 3;
        }
        {
            // read(char[])
            char[] dst = new char[13];
            if (in.markSupported()) {
                in.mark(dst.length);
            }
            assertEquals(dst.length, in.read(dst));
            assertArrayEquals(Arrays.copyOfRange(data, hasRead, hasRead + dst.length), dst);
            if (in.markSupported()) {
                in.reset();
                dst = new char[13];
                assertEquals(dst.length, in.read(dst));
                assertArrayEquals(Arrays.copyOfRange(data, hasRead, hasRead + dst.length), dst);
            }
            hasRead += dst.length;
        }
        {
            // read(char[], int, int)
            int readSize = 6;
            char[] dst = new char[readSize + 4];
            if (in.markSupported()) {
                in.mark(readSize);
            }
            assertEquals(readSize, in.read(dst, 2, readSize));
            assertArrayEquals(
                Arrays.copyOfRange(data, hasRead, hasRead + readSize),
                Arrays.copyOfRange(dst, 2, 2 + readSize)
            );
            if (in.markSupported()) {
                in.reset();
                dst = new char[readSize + 4];
                assertEquals(readSize, in.read(dst, 2, readSize));
                assertArrayEquals(
                    Arrays.copyOfRange(data, hasRead, hasRead + readSize),
                    Arrays.copyOfRange(dst, 2, 2 + readSize)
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
            assertEquals(dst.capacity(), in.read(dst));
            assertEquals(dst.capacity(), dst.position());
            assertArrayEquals(Arrays.copyOfRange(data, hasRead, hasRead + dst.capacity()), dst.array());
            if (in.markSupported()) {
                in.reset();
                dst = CharBuffer.allocate(6);
                assertEquals(dst.capacity(), in.read(dst));
                assertEquals(dst.capacity(), dst.position());
                assertArrayEquals(
                    Arrays.copyOfRange(data, hasRead, hasRead + dst.capacity()), dst.array());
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
            assertEquals(skip, in.skip(skip));
            if (in.markSupported()) {
                in.reset();
                assertEquals(0, in.skip(0));
                assertThrows(IllegalArgumentException.class, () -> in.skip(-1));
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
            assertEquals(remainingSize, in.read(remaining));
            assertEquals(-1, in.read());
            assertArrayEquals(
                Arrays.copyOfRange(data, hasRead, data.length),
                Arrays.copyOf(remaining, remainingSize)
            );
            if (in.markSupported()) {
                in.reset();
                char[] remaining2 = new char[remainingSize * 2];
                assertEquals(remainingSize, in.read(remaining2));
                assertEquals(-1, in.read());
                assertArrayEquals(
                    Arrays.copyOfRange(data, hasRead, data.length),
                    Arrays.copyOf(remaining2, remainingSize)
                );
                assertArrayEquals(remaining, remaining2);
            }
            hasRead += remainingSize;
        }
        assertEquals(data.length, hasRead);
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
    }

    @ParameterizedTest
    @ValueSource(ints = {128, 256, 512, 1024})
    public void testNewOutputStreamBytes(int dataSize) throws Exception {
        testByteArrayOutputStream(dataSize);
    }

    @ParameterizedTest
    @ValueSource(ints = {128, 256, 512, 1024})
    public void testNewOutputStreamBytesRange(int dataSize) throws Exception {
        byte[] data = randomBytes(dataSize);
        byte[] dst = new byte[data.length + 10];
        OutputStream out = IOKit.wrapOutputStream(dst, 5, data.length);
        testOutputStream(out, data, true, false);
        assertArrayEquals(data, Arrays.copyOfRange(dst, 5, dst.length - 5));
    }

    @ParameterizedTest
    @ValueSource(ints = {128, 256, 512, 1024})
    public void testNewOutputStreamBuffer(int dataSize) throws Exception {
        testByteBufferOutputStream(dataSize);
    }

    @ParameterizedTest
    @ValueSource(ints = {128, 256, 512, 1024})
    public void testNewOutputStreamFile(int dataSize) throws Exception {
        byte[] data = randomBytes(dataSize);
        BytesBuilder builder = new BytesBuilder();
        RandomAccessFile raf = new FakeFile(builder);
        OutputStream out = IOKit.wrapOutputStream(raf, 6);
        testOutputStream(out, data, false, true);
        assertArrayEquals(data, builder.toByteArray());
    }

    @ParameterizedTest
    @MethodSource("dataSizesAndCharKinds")
    public void testNewOutputStreamChars(int dataSize, int kind) throws Exception {
        CharArrayWriter builder = new CharArrayWriter();
        char[] chars = chars(dataSize, kind);
        byte[] charBytes = new String(chars).getBytes(StandardCharsets.UTF_8);
        OutputStream out = IOKit.wrapOutputStream(builder);
        testOutputStream(out, charBytes, false, true);
        assertArrayEquals(chars, builder.toCharArray());
    }

    @ParameterizedTest
    @ValueSource(ints = {128, 256, 512, 1024})
    public void testNewOutputStreamByteToNCharCharset(int dataSize) throws Exception {
        CharArrayWriter builder = new CharArrayWriter();
        byte[] fakeBytes = randomBytes(dataSize);
        char[] fakeChars = new char[fakeBytes.length * 2];
        for (int i = 0; i < fakeBytes.length; i++) {
            fakeChars[i * 2] = (char) fakeBytes[i];
            fakeChars[i * 2 + 1] = (char) fakeBytes[i];
        }
        OutputStream out = IOKit.wrapOutputStream(builder, new ByteToNCharCharset(2));
        testOutputStream(out, fakeBytes, false, true);
        assertArrayEquals(fakeChars, builder.toCharArray());
    }

    @Test
    public void testNewOutputStreamCharsetError() throws Exception {
        CharArrayWriter builder = new CharArrayWriter();
        OutputStream errOut = IOKit.wrapOutputStream(builder, new ErrorCharset());
        assertThrows(IOException.class, () -> errOut.write(new byte[10]));
    }

    @Test
    public void testNewOutputStreamCloseCharsetError() throws Exception {
        StringBuilder builder = new StringBuilder();
        OutputStream out = IOKit.wrapOutputStream(builder, StandardCharsets.UTF_8);
        out.write(new byte[]{(byte) 0xE4, (byte) 0xB8});
        assertThrows(IOException.class, out::close);
    }

    @Test
    public void testNullOutputStream() throws Exception {
        testOutputStream(IOKit.nullOutputStream(), new byte[1024], false, false);
    }

    @Test
    public void testNewOutputStreamInvalidLength() throws Exception {
        RandomAccessFile raf = new FakeFile(new byte[0]);
        try {
            assertThrows(IllegalArgumentException.class, () -> IOKit.wrapOutputStream(raf, -1));
        } finally {
            raf.close();
        }
    }

    @Test
    public void testNewOutputStreamClosedFile() throws Exception {
        RandomAccessFile raf = new FakeFile(new byte[0]);
        raf.close();
        assertThrows(IORuntimeException.class, () -> IOKit.wrapOutputStream(raf, 0));
    }

    @Test
    public void testLimitedOutputStreamZero() {
        assertThrows(IOException.class, () ->
            IOKit.limitedOutputStream(new BytesBuilder(), 0).write(1));
        assertThrows(IOException.class, () ->
            IOKit.limitedOutputStream(new BytesBuilder(), 0).write(new byte[1]));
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
        OutputStream out = IOKit.wrapOutputStream(appender, StandardCharsets.UTF_8);
        out.write("abc".getBytes(StandardCharsets.UTF_8));
        out.flush();
        out.close();
        assertEquals("abc", builder.toString());
    }

    @Test
    public void testConversionStreamsWithCustomBufferSize() throws Exception {
        byte[] bytes = "abc".getBytes(StandardCharsets.UTF_8);
        assertArrayEquals(
            bytes,
            IOKit.read(IOKit.wrapInputStream(new StringReader("abc"), StandardCharsets.UTF_8, 1))
        );
        assertArrayEquals(
            "abc".toCharArray(),
            IOKit.read(IOKit.wrapReader(new ByteArrayInputStream(bytes), StandardCharsets.UTF_8, 1))
        );
        StringBuilder appender = new StringBuilder();
        OutputStream outputStream = IOKit.wrapOutputStream(appender, StandardCharsets.UTF_8, 1);
        outputStream.write(bytes);
        outputStream.close();
        assertEquals("abc", appender.toString());
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        Writer writer = IOKit.wrapWriter(output, StandardCharsets.UTF_8, 1);
        writer.write("abc");
        writer.close();
        assertArrayEquals(bytes, output.toByteArray());
    }

    @Test
    public void testConversionStreamsOverflowBuffers() throws Exception {
        byte[] emojiBytes = "😀".getBytes(StandardCharsets.UTF_8);
        StringBuilder appender = new StringBuilder();
        OutputStream outputStream = IOKit.wrapOutputStream(appender, StandardCharsets.UTF_8, 1);
        outputStream.write(emojiBytes);
        outputStream.close();
        assertEquals("😀", appender.toString());
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        Writer writer = IOKit.wrapWriter(output, StandardCharsets.UTF_8, 1);
        writer.write("😀");
        writer.close();
        assertArrayEquals(emojiBytes, output.toByteArray());
        byte[] ascii = "abcd".getBytes(StandardCharsets.UTF_8);
        StringBuilder asciiAppender = new StringBuilder();
        OutputStream asciiOutput = IOKit.wrapOutputStream(asciiAppender, StandardCharsets.UTF_8, 1);
        asciiOutput.write(ascii);
        asciiOutput.close();
        assertEquals("abcd", asciiAppender.toString());
        ByteArrayOutputStream asciiBytes = new ByteArrayOutputStream();
        Writer asciiWriter = IOKit.wrapWriter(asciiBytes, StandardCharsets.UTF_8, 1);
        asciiWriter.write("abcd");
        asciiWriter.close();
        assertArrayEquals(ascii, asciiBytes.toByteArray());
        assertArrayEquals(
            "😀".toCharArray(),
            IOKit.read(IOKit.wrapReader(new ByteArrayInputStream(emojiBytes), StandardCharsets.UTF_8, 1))
        );
        assertArrayEquals(
            emojiBytes,
            IOKit.read(IOKit.wrapInputStream(new StringReader("😀"), StandardCharsets.UTF_8, 1))
        );
        assertArrayEquals(
            ascii,
            IOKit.read(IOKit.wrapInputStream(new StringReader("abcd"), StandardCharsets.UTF_8, 1))
        );
        assertArrayEquals(
            "abcd".toCharArray(),
            IOKit.read(IOKit.wrapReader(new ByteArrayInputStream(ascii), StandardCharsets.UTF_8, 1))
        );
        assertEquals(
            "aa",
            new String(IOKit.read(IOKit.wrapReader(
                new ByteArrayInputStream(new byte[]{1, 2}), new LeftoverDecoderCharset(), 2
            )))
        );
        StringBuilder expanded = new StringBuilder();
        OutputStream expandedOut = IOKit.wrapOutputStream(
            expanded, new ByteToNCharCharset(2), 2
        );
        expandedOut.write(new byte[]{1, 2});
        expandedOut.close();
        assertEquals(new String(new char[]{1, 1, 2, 2}), expanded.toString());
        ByteArrayOutputStream chineseOut = new ByteArrayOutputStream();
        Writer chineseWriter = IOKit.wrapWriter(chineseOut, StandardCharsets.UTF_8, 3);
        chineseWriter.write("中中中");
        chineseWriter.close();
        assertArrayEquals("中中中".getBytes(StandardCharsets.UTF_8), chineseOut.toByteArray());
        assertArrayEquals(
            new byte[]{'a', 'a', 'a'},
            IOKit.read(IOKit.wrapInputStream(
                new CharArrayReader(new char[]{'x', 'y'}), new LeftoverEncoderCharset(), 2
            ))
        );
    }

    @Test
    public void testAppenderOutputStreamClosePreservesRuntimeFailure() throws Exception {
        RuntimeException failure = new RuntimeException("append");
        OutputStream out = IOKit.wrapOutputStream(
            new FailingAppender(failure, null, null), new DelayedDecoderCharset(), 1
        );
        out.write(new byte[]{1});
        assertSame(failure, assertThrows(RuntimeException.class, out::close));
    }

    @Test
    public void testAppenderOutputStreamClosePreservesError() throws Exception {
        AssertionError failure = new AssertionError("append");
        OutputStream out = IOKit.wrapOutputStream(
            new FailingAppender(failure, null, null), new DelayedDecoderCharset(), 1
        );
        out.write(new byte[]{1});
        assertSame(failure, assertThrows(AssertionError.class, out::close));
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 0})
    public void testConversionStreamsRejectInvalidBufferSize(int bufferSize) {
        byte[] bytes = new byte[0];
        assertThrows(IllegalArgumentException.class, () ->
            IOKit.wrapInputStream(new StringReader(""), StandardCharsets.UTF_8, bufferSize));
        assertThrows(IllegalArgumentException.class, () ->
            IOKit.wrapReader(new ByteArrayInputStream(bytes), StandardCharsets.UTF_8, bufferSize));
        assertThrows(IllegalArgumentException.class, () ->
            IOKit.wrapOutputStream(new StringBuilder(), StandardCharsets.UTF_8, bufferSize));
        assertThrows(IllegalArgumentException.class, () ->
            IOKit.wrapWriter(new ByteArrayOutputStream(), StandardCharsets.UTF_8, bufferSize));
    }

    @Test
    public void testAppenderOutputStreamFlushPropagatesIoException() throws Exception {
        IOException failure = new IOException("flush");
        OutputStream out = IOKit.wrapOutputStream(
            new FailingAppender(null, failure, null), StandardCharsets.UTF_8
        );
        assertSame(failure, assertThrows(IOException.class, out::flush));
    }

    @Test
    public void testAppenderOutputStreamClosePropagatesIoException() throws Exception {
        IOException failure = new IOException("close");
        OutputStream out = IOKit.wrapOutputStream(
            new FailingAppender(null, null, failure), StandardCharsets.UTF_8
        );
        assertSame(failure, assertThrows(IOException.class, out::close));
    }

    @Test
    public void testAppenderOutputStreamCloseConvertsCheckedException() throws Exception {
        Exception failure = new Exception("close");
        OutputStream out = IOKit.wrapOutputStream(
            new FailingAppender(null, null, failure), StandardCharsets.UTF_8
        );
        IOException thrown = assertThrows(IOException.class, out::close);
        assertSame(failure, thrown.getCause());
    }

    @Test
    public void testAppenderOutputStreamClosePreservesBothFailures() throws Exception {
        IOException closeFailure = new IOException("close");
        OutputStream out = IOKit.wrapOutputStream(
            new FailingAppender(null, null, closeFailure), StandardCharsets.UTF_8
        );
        out.write(new byte[]{(byte) 0xE4});
        IOException thrown = assertThrows(IOException.class, out::close);
        assertSame(closeFailure, thrown.getSuppressed()[0]);
        assertTrue(thrown != closeFailure);
    }

    @ParameterizedTest
    @MethodSource("limitedOutputArgs")
    public void testNewOutputStreamLimited(int dataSize, int limit) throws Exception {
        byte[] data = randomBytes(dataSize);
        byte[] expected = Arrays.copyOf(data, Math.min(data.length, limit));
        BytesBuilder builder = new BytesBuilder();
        testOutputStream(IOKit.limitedOutputStream(builder, limit), expected, true, false);
        assertArrayEquals(expected, builder.toByteArray());
    }

    private void testOutputStream(
        OutputStream out, byte[] data, boolean limited, boolean close
    ) throws Exception {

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

    @ParameterizedTest
    @ValueSource(ints = {256, 512, 1024})
    public void testNewWriterChars(int dataSize) throws Exception {
        testCharArrayWriter(dataSize);
    }

    @ParameterizedTest
    @ValueSource(ints = {256, 512, 1024})
    public void testNewWriterCharsRange(int dataSize) throws Exception {
        char[] data = randomChars(dataSize);
        char[] dst = new char[data.length + 10];
        Writer out = IOKit.wrapWriter(dst, 5, data.length);
        testWriter(out, data, true, false);
        assertArrayEquals(data, Arrays.copyOfRange(dst, 5, dst.length - 5));
    }

    @ParameterizedTest
    @ValueSource(ints = {256, 512, 1024})
    public void testNewWriterBuffer(int dataSize) throws Exception {
        testCharBufferWriter(dataSize);
    }

    @ParameterizedTest
    @MethodSource("writerDataSizesAndCharKinds")
    public void testNewWriterCharset(int dataSize, int kind) throws Exception {
        BytesBuilder builder = new BytesBuilder();
        char[] chars = chars(dataSize, kind);
        byte[] charBytes = new String(chars).getBytes(StandardCharsets.UTF_8);
        Writer out = IOKit.wrapWriter(builder);
        testWriter(out, chars, false, true);
        assertArrayEquals(charBytes, builder.toByteArray());
    }

    @Test
    public void testNewWriterCharsetError() throws Exception {
        BytesBuilder builder = new BytesBuilder();
        Writer errOut = IOKit.wrapWriter(builder, new ErrorCharset());
        assertThrows(IOException.class, () -> errOut.write(new char[10]));
    }

    @Test
    public void testNewWriterCloseCharsetError() throws Exception {
        BytesBuilder builder = new BytesBuilder();
        Writer out = IOKit.wrapWriter(builder, StandardCharsets.UTF_8);
        out.write('\uD83D');
        assertThrows(IOException.class, out::close);
    }

    @Test
    public void testNullWriter() throws Exception {
        testWriter(IOKit.nullWriter(), new char[1024], false, false);
    }

    @Test
    public void testNullWriterAppendNull() throws Exception {
        Writer writer = IOKit.nullWriter();
        assertSame(writer, writer.append(null));
        assertSame(writer, writer.append(null, 0, 4));
    }

    @Test
    public void testNullWriterAppendNullInvalidBounds() {
        assertThrows(IndexOutOfBoundsException.class, () -> IOKit.nullWriter().append(null, 0, 5));
    }

    @Test
    public void testLimitedWriterZero() {
        assertThrows(IOException.class, () ->
            IOKit.limitedWriter(new CharArrayWriter(), 0).write(1));
        assertThrows(IOException.class, () ->
            IOKit.limitedWriter(new CharArrayWriter(), 0).write(new char[1]));
    }

    @ParameterizedTest
    @MethodSource("limitedOutputArgs")
    public void testNewWriterLimited(int dataSize, int limit) throws Exception {
        char[] data = randomChars(dataSize);
        char[] expected = Arrays.copyOf(data, Math.min(data.length, limit));
        CharArrayWriter builder = new CharArrayWriter();
        testWriter(IOKit.limitedWriter(builder, limit), expected, true, false);
        assertArrayEquals(expected, builder.toCharArray());
    }

    private void testWriter(
        Writer out, char[] data, boolean limited, boolean close
    ) throws Exception {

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
                CountingOutputStream out = new CountingOutputStream(IOKit.wrapOutputStream(array));
                target.set(array);
                counter.set(out);
                return out;
            },
            () -> Arrays.copyOf(target.get(), counter.get().count()),
            dataSize(size), offsets(0), closeable(false)
        );
        OutputStream full = IOKit.wrapOutputStream(new byte[1]);
        full.write(1);
        assertThrows(IOException.class, () -> full.write(1));
    }

    private static void testByteBufferOutputStream(int size) throws Exception {
        AtomicReference<ByteBuffer> target = new AtomicReference<>();
        IOTester.testOutputStream(
            () -> {
                ByteBuffer buffer = ByteBuffer.allocate(size);
                target.set(buffer);
                return IOKit.wrapOutputStream(buffer);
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
        OutputStream full = IOKit.wrapOutputStream(ByteBuffer.allocate(1));
        full.write(1);
        assertThrows(IOException.class, () -> full.write(1));
    }

    private static void testCharArrayWriter(int size) throws Exception {
        AtomicReference<char[]> target = new AtomicReference<>();
        AtomicReference<CountingWriter> counter = new AtomicReference<>();
        IOTester.testWriter(
            () -> {
                char[] array = new char[size];
                CountingWriter writer = new CountingWriter(IOKit.wrapWriter(array));
                target.set(array);
                counter.set(writer);
                return writer;
            },
            () -> new String(target.get(), 0, counter.get().count()),
            dataSize(size), offsets(0), closeable(false), nullStringWriteThrows(true)
        );
        Writer full = IOKit.wrapWriter(new char[1]);
        full.write('a');
        assertThrows(IOException.class, () -> full.write('b'));
    }

    private static void testCharBufferWriter(int size) throws Exception {
        AtomicReference<CharBuffer> target = new AtomicReference<>();
        IOTester.testWriter(
            () -> {
                CharBuffer buffer = CharBuffer.allocate(size);
                target.set(buffer);
                return IOKit.wrapWriter(buffer);
            },
            () -> {
                CharBuffer copy = target.get().duplicate();
                copy.flip();
                return copy.toString();
            },
            dataSize(size), offsets(0), closeable(false), nullStringWriteThrows(true)
        );
        Writer full = IOKit.wrapWriter(CharBuffer.allocate(1));
        full.write('a');
        assertThrows(IOException.class, () -> full.write('b'));
    }

    @Test
    public void testAbstractInputStreamDoRead() throws Exception {
        DoInputStream in = new DoInputStream();
        assertEquals(8, in.read(new byte[1]));
        assertEquals(8, in.read(new byte[1], 0, 1));
    }

    @ParameterizedTest
    @MethodSource("invalidInputStreamReadArgs")
    public void testAbstractInputStreamInvalidBounds(Executable executable) {
        assertThrows(IndexOutOfBoundsException.class, executable);
    }

    @Test
    public void testAbstractReaderDoRead() throws Exception {
        DoReader in = new DoReader();
        assertEquals(8, in.read(new char[1]));
        assertEquals(8, in.read(new char[1], 0, 1));
    }

    @ParameterizedTest
    @MethodSource("invalidReaderReadArgs")
    public void testAbstractReaderInvalidBounds(Executable executable) {
        assertThrows(IndexOutOfBoundsException.class, executable);
    }

    @Test
    public void testAbstractOutputStreamDoWrite() throws Exception {
        DoOutputStream out = new DoOutputStream();
        out.write(new byte[1]);
        assertEquals(8, out.value);
        out.value = 0;
        out.write(new byte[1], 0, 1);
        assertEquals(8, out.value);
    }

    @ParameterizedTest
    @MethodSource("invalidOutputStreamWriteArgs")
    public void testAbstractOutputStreamInvalidBounds(Executable executable) {
        assertThrows(IndexOutOfBoundsException.class, executable);
    }

    @Test
    public void testAbstractWriterDoWriteChars() throws Exception {
        DoWriter out = new DoWriter();
        out.write(new char[1]);
        assertEquals(8, out.value);
        out.value = 0;
        out.write(new char[1], 0, 1);
        assertEquals(8, out.value);
    }

    @Test
    public void testAbstractWriterDoWriteString() throws Exception {
        DoWriter out = new DoWriter();
        out.write("1");
        assertEquals(8, out.value);
        out.value = 0;
        out.write("1", 0, 1);
        assertEquals(8, out.value);
    }

    @ParameterizedTest
    @MethodSource("invalidWriterWriteArgs")
    public void testAbstractWriterInvalidBounds(Executable executable) {
        assertThrows(IndexOutOfBoundsException.class, executable);
    }

    @Test
    public void testSingletons() throws Exception {
        assertSame(IOKit.emptyInputStream(), IOKit.emptyInputStream());
        assertSame(IOKit.emptyReader(), IOKit.emptyReader());
        assertSame(IOKit.nullOutputStream(), IOKit.nullOutputStream());
        assertSame(IOKit.nullWriter(), IOKit.nullWriter());
    }

    private static char[] chars(int dataSize, int kind) {
        if (kind == 0) {
            return randomChars(dataSize, '0', '9');
        }
        if (kind == 1) {
            return randomChars(dataSize, '\u4e00', '\u4e01');
        }
        char[] chars = new char[dataSize];
        for (int i = 0; i < chars.length; i += 2) {
            chars[i] = '\uD83D';
            chars[i + 1] = '\uDD1E';
        }
        return chars;
    }

    private static Stream<Arguments> dataSizesAndCharKinds() {
        return Stream.of(128, 256, 512, 1024).flatMap(size -> Stream.of(
            Arguments.of(size, 0),
            Arguments.of(size, 1),
            Arguments.of(size, 2)
        ));
    }

    private static Stream<Arguments> writerDataSizesAndCharKinds() {
        return Stream.of(256, 512, 1024).flatMap(size -> Stream.of(
            Arguments.of(size, 0),
            Arguments.of(size, 1),
            Arguments.of(size, 2)
        ));
    }

    private static Stream<Arguments> limitedArgs() {
        return Stream.of(128, 256, 512, 1024).flatMap(size -> Stream.of(
            Arguments.of(size, size),
            Arguments.of(size, size * 2),
            Arguments.of(size, size - 5)
        ));
    }

    private static Stream<Reader> emptyReaders() {
        return Stream.of(
            IOKit.wrapReader(new char[0]),
            IOKit.wrapReader(""),
            IOKit.emptyReader()
        );
    }

    private static Stream<Arguments> limitedOutputArgs() {
        return Stream.of(128, 256, 512, 1024).flatMap(size -> Stream.of(
            Arguments.of(size, size),
            Arguments.of(size, size - 5)
        ));
    }

    private static Stream<Executable> limitedNegativeLengthArgs() {
        return Stream.of(
            () -> IOKit.limitedInputStream(new ByteArrayInputStream(new byte[0]), -1),
            () -> IOKit.limitedOutputStream(new ByteArrayOutputStream(), -1),
            () -> IOKit.limitedReader(new CharArrayReader(new char[0]), -1),
            () -> IOKit.limitedWriter(new CharArrayWriter(), -1)
        );
    }

    private static Stream<Executable> byteReaderAsInputStreamErrorArgs() {
        ScriptedInputStream tin = new ScriptedInputStream(new byte[0]);
        tin.nextOp(ScriptedOp.ioException(), 99);
        InputStream in = ByteReader.from(tin).asInputStream();
        return Stream.of(
            (Executable) in::read,
            () -> in.read(new byte[10]),
            () -> in.skip(1),
            in::reset,
            in::close
        );
    }

    private static Stream<Executable> charReaderAsReaderErrorArgs() {
        ScriptedReader tin = new ScriptedReader(new char[0]);
        tin.nextOp(ScriptedOp.ioException(), 99);
        Reader in = CharReader.from(tin).asReader();
        return Stream.of(
            (Executable) in::read,
            () -> in.read(new char[10]),
            () -> in.skip(1),
            () -> in.mark(1),
            in::reset,
            in::close
        );
    }

    private static Stream<Executable> invalidInputStreamReadArgs() {
        DoInputStream in = new DoInputStream();
        return Stream.of(
            () -> in.read(new byte[1], 0, -1),
            () -> in.read(new byte[1], -1, 1),
            () -> in.read(new byte[1], 0, 2)
        );
    }

    private static Stream<Executable> invalidReaderReadArgs() {
        DoReader in = new DoReader();
        return Stream.of(
            () -> in.read(new char[1], 0, -1),
            () -> in.read(new char[1], -1, 1),
            () -> in.read(new char[1], 0, 2)
        );
    }

    private static Stream<Executable> invalidOutputStreamWriteArgs() {
        DoOutputStream out = new DoOutputStream();
        return Stream.of(
            () -> out.write(new byte[1], 0, -1),
            () -> out.write(new byte[1], -1, 1),
            () -> out.write(new byte[1], 0, 2)
        );
    }

    private static Stream<Executable> invalidWriterWriteArgs() {
        DoWriter out = new DoWriter();
        return Stream.of(
            () -> out.write(new char[1], 0, -1),
            () -> out.write(new char[1], -1, 1),
            () -> out.write(new char[1], 0, 2),
            () -> out.write("1", 0, -1),
            () -> out.write("1", -1, 1),
            () -> out.write("1", 0, 2)
        );
    }

    private static final class DoInputStream extends AbstractInputStream {

        @Override
        protected int doRead(byte @Nonnull [] b, int off, int len) {
            return 8;
        }

        @Override
        public int read() {
            return 0;
        }
    }

    private static final class DoReader extends AbstractReader {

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

    private static final class DoOutputStream extends AbstractOutputStream {

        private int value;

        @Override
        protected void doWrite(byte @Nonnull [] b, int off, int len) {
            value = 8;
        }

        @Override
        public void write(int b) {
        }
    }

    private static final class DoWriter extends AbstractWriter {

        private int value;

        @Override
        protected void doWrite(char @Nonnull [] b, int off, int len) {
            value = 8;
        }

        @Override
        protected void doWrite(@Nonnull String str, int off, int len) {
            value = 8;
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

    private static final class LeftoverEncoderCharset extends Charset {

        private LeftoverEncoderCharset() {
            super("leftover-encoder", new String[0]);
        }

        @Override
        public CharsetEncoder newEncoder() {
            return new CharsetEncoder(this, 1f, 1f) {
                private int calls;

                @Override
                protected CoderResult encodeLoop(CharBuffer in, ByteBuffer out) {
                    int call = calls++;
                    if (call == 0) {
                        return CoderResult.UNDERFLOW;
                    }
                    if (call == 1) {
                        out.put((byte) 'a');
                        return CoderResult.OVERFLOW;
                    }
                    if (in.hasRemaining()) {
                        in.get();
                        out.put((byte) 'a');
                        return in.hasRemaining() ? CoderResult.OVERFLOW : CoderResult.UNDERFLOW;
                    }
                    return CoderResult.UNDERFLOW;
                }

                @Override
                public boolean isLegalReplacement(byte[] repl) {
                    return true;
                }
            };
        }

        @Override
        public CharsetDecoder newDecoder() {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean contains(Charset cs) {
            return cs == this;
        }
    }

    private static final class LeftoverDecoderCharset extends Charset {

        private LeftoverDecoderCharset() {
            super("leftover-decoder", new String[0]);
        }

        @Override
        public CharsetEncoder newEncoder() {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean contains(Charset cs) {
            return cs == this;
        }

        @Override
        public CharsetDecoder newDecoder() {
            return new CharsetDecoder(this, 1f, 1f) {
                private int calls;

                @Override
                protected CoderResult decodeLoop(ByteBuffer in, CharBuffer out) {
                    int call = calls++;
                    if (call == 0) {
                        return CoderResult.UNDERFLOW;
                    }
                    if (call == 1) {
                        if (in.hasRemaining()) {
                            in.get();
                        }
                        out.put('a');
                        return CoderResult.OVERFLOW;
                    }
                    if (in.hasRemaining()) {
                        in.get();
                        out.put('a');
                        return in.hasRemaining() ? CoderResult.OVERFLOW : CoderResult.UNDERFLOW;
                    }
                    return CoderResult.UNDERFLOW;
                }
            };
        }
    }

    private static final class DelayedDecoderCharset extends Charset {

        private DelayedDecoderCharset() {
            super("delayed-decoder", new String[0]);
        }

        @Override
        public CharsetEncoder newEncoder() {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean contains(Charset cs) {
            return cs == this;
        }

        @Override
        public CharsetDecoder newDecoder() {
            return new CharsetDecoder(this, 1f, 1f) {
                private int calls;

                @Override
                protected CoderResult decodeLoop(ByteBuffer in, CharBuffer out) {
                    if (calls++ == 0) {
                        return CoderResult.UNDERFLOW;
                    }
                    if (in.hasRemaining()) {
                        in.get();
                        out.put('a');
                    }
                    return CoderResult.UNDERFLOW;
                }
            };
        }
    }

    private static final class FailingAppender implements Appendable, Flushable, AutoCloseable {

        private final Throwable appendFailure;
        private final IOException flushFailure;
        private final Exception closeFailure;

        private FailingAppender(
            Throwable appendFailure, IOException flushFailure, Exception closeFailure
        ) {
            this.appendFailure = appendFailure;
            this.flushFailure = flushFailure;
            this.closeFailure = closeFailure;
        }

        @Override
        public Appendable append(CharSequence csq) throws IOException {
            if (appendFailure instanceof IOException) {
                throw (IOException) appendFailure;
            }
            if (appendFailure instanceof RuntimeException) {
                throw (RuntimeException) appendFailure;
            }
            if (appendFailure instanceof Error) {
                throw (Error) appendFailure;
            }
            return this;
        }

        @Override
        public Appendable append(CharSequence csq, int start, int end) throws IOException {
            return append(csq);
        }

        @Override
        public Appendable append(char c) throws IOException {
            return append((CharSequence) null);
        }

        @Override
        public void flush() throws IOException {
            if (flushFailure != null) {
                throw flushFailure;
            }
        }

        @Override
        public void close() throws Exception {
            if (closeFailure != null) {
                throw closeFailure;
            }
        }
    }
}
