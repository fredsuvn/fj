package tests.core.io;

import internal.test.io.scripted.ScriptedOp;
import internal.test.io.scripted.ScriptedReader;
import internal.test.throwing.ThrowingAppender;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import space.sunqian.annotation.Nonnull;
import space.sunqian.fj.base.chars.CharsKit;
import space.sunqian.fj.io.BufferKit;
import space.sunqian.fj.io.CharChunk;
import space.sunqian.fj.io.CharReader;
import space.sunqian.fj.io.IOKit;
import space.sunqian.fj.io.IORuntimeException;

import java.io.CharArrayReader;
import java.io.CharArrayWriter;
import java.io.IOException;
import java.io.Reader;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.util.Arrays;
import java.util.function.Function;
import java.util.stream.Stream;

import static internal.test.FjTester.randomChars;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class CharReaderTest {

    private static final int DST_SIZE = 256;

    @ParameterizedTest
    @MethodSource("readArgs")
    public void testRead(int dataSize, int readSize, Source source) {
        char[] data = randomChars(dataSize);
        char[] expected = source.expected(data);
        CharReader reader = source.create(data);
        assertFalse(reader.read(0).end());
        assertFalse(reader.read(0).data().hasRemaining());
        int hasRead = 0;
        while (hasRead < expected.length) {
            CharChunk segment = reader.read(readSize);
            int actualLen = Math.min(readSize, expected.length - hasRead);
            assertArrayEquals(
                Arrays.copyOfRange(expected, hasRead, hasRead + actualLen),
                BufferKit.copyContent(segment.data())
            );
            hasRead += actualLen;
            if (hasRead >= expected.length) {
                if (actualLen < readSize) {
                    assertTrue(segment.end());
                } else {
                    assertEquals(source.preKnown(), segment.end());
                }
            }
        }
        assertFalse(reader.read(0).end());
        assertFalse(reader.read(0).data().hasRemaining());
        assertTrue(reader.read(1).end());
        assertFalse(reader.read(1).data().hasRemaining());
    }

    @ParameterizedTest
    @MethodSource("readArgs")
    public void testSkip(int dataSize, int readSize, Source source) {
        char[] data = randomChars(dataSize);
        char[] expected = source.expected(data);
        CharReader reader = source.create(data);
        assertEquals(0, reader.skip(0));
        int hasRead = 0;
        while (hasRead < expected.length) {
            long skipped = reader.skip(readSize);
            int actualLen = Math.min(readSize, expected.length - hasRead);
            assertEquals(actualLen, skipped);
            hasRead += actualLen;
        }
        assertEquals(0, reader.skip(0));
        assertEquals(0, reader.skip(1));
    }

    @Test
    public void testSkipWhenReaderSkipReturnsZero() {
        char[] data = randomChars(10);
        ScriptedReader reader = new ScriptedReader(data);
        reader.nextOp(ScriptedOp.readZero());
        assertEquals(data.length, CharReader.from(reader).skip(data.length));
    }

    @Test
    public void testSkipError() {
        ScriptedReader reader = errorReader();
        assertThrows(IORuntimeException.class, () -> CharReader.from(reader).skip(100));
    }

    @ParameterizedTest
    @MethodSource("sourceArgs")
    public void testMarkReset(Source source) {
        char[] data = randomChars(32);
        char[] expected = source.expected(data);
        CharReader reader = source.create(data);
        if (!reader.markSupported()) {
            assertThrows(IORuntimeException.class, reader::mark);
            assertThrows(IORuntimeException.class, reader::reset);
            return;
        }
        reader.mark();
        long skipped = Math.min(5, expected.length);
        if (skipped > 0) {
            assertEquals(skipped, reader.skip(skipped));
        }
        reader.reset();
        CharChunk chunk = reader.read(expected.length * 2 + 1);
        assertArrayEquals(expected, BufferKit.copyContent(chunk.data()));
        assertTrue(chunk.end());
    }

    @ParameterizedTest
    @MethodSource("readToAllArgs")
    public void testReadToAppendable(int dataSize, Source source) {
        char[] data = randomChars(dataSize);
        char[] expected = source.expected(data);
        CharArrayWriter builder = new CharArrayWriter();
        CharReader reader = source.create(data);
        if (expected.length == 0) {
            assertEquals(-1, reader.readTo(builder));
        } else {
            assertEquals(expected.length, reader.readTo(builder));
            assertArrayEquals(expected, builder.toCharArray());
            assertEquals(-1, reader.readTo(builder));
        }
    }

    @ParameterizedTest
    @MethodSource("readToArgs")
    public void testReadToAppendableWithLen(int dataSize, int readSize, Source source) {
        char[] data = randomChars(dataSize);
        char[] expected = source.expected(data);
        CharArrayWriter builder = new CharArrayWriter();
        CharReader reader = source.create(data);
        if (expected.length == 0) {
            assertEquals(0, reader.readTo(builder, 0));
            reader.close();
            assertEquals(0, reader.readTo(builder, 0));
        } else {
            assertEquals(0, reader.readTo(builder, 0));
            long hasRead = reader.readTo(builder, readSize);
            assertEquals(Math.min(readSize, expected.length), hasRead);
            long restLen = expected.length - hasRead;
            assertEquals(restLen == 0 ? -1 : restLen, reader.readTo(builder));
            assertArrayEquals(expected, builder.toCharArray());
            assertEquals(-1, reader.readTo(builder));
            assertEquals(-1, reader.readTo(builder, 66));
            reader.close();
            assertEquals(0, reader.readTo(builder, 0));
        }
    }

    @ParameterizedTest
    @MethodSource("sourceArgs")
    public void testReadToAppendableError(Source source) {
        char[] data = randomChars(16);
        assertThrows(IllegalArgumentException.class, () ->
            source.create(data).readTo(new CharArrayWriter(), -1));
        assertThrows(IORuntimeException.class, () -> source.create(data).readTo(new ThrowingAppender()));
        assertThrows(IORuntimeException.class, () -> source.create(data).readTo(new ThrowingAppender(), 1));
    }

    @ParameterizedTest
    @MethodSource("readToAllArgs")
    public void testReadToCharArray(int dataSize, Source source) {
        char[] data = randomChars(dataSize);
        char[] expected = source.expected(data);
        CharReader reader = source.create(data);
        if (expected.length == 0) {
            assertEquals(0, reader.readTo(new char[0]));
            assertEquals(-1, reader.readTo(new char[1]));
            reader.close();
            assertEquals(0, reader.readTo(new char[0]));
        } else {
            assertEquals(0, reader.readTo(new char[0]));
            char[] dst = new char[DST_SIZE];
            int actualLen = reader.readTo(dst);
            assertEquals(Math.min(expected.length, DST_SIZE), actualLen);
            assertArrayEquals(Arrays.copyOf(expected, actualLen), Arrays.copyOf(dst, actualLen));
            CharReader allReader = source.create(data);
            char[] allDst = new char[expected.length];
            assertEquals(expected.length, allReader.readTo(allDst));
            assertArrayEquals(expected, allDst);
            assertEquals(-1, allReader.readTo(new char[1]));
            allReader.close();
            assertEquals(0, allReader.readTo(new char[0]));
        }
    }

    @ParameterizedTest
    @MethodSource("readToArgs")
    public void testReadToCharArrayWithOffset(int dataSize, int readSize, Source source) {
        char[] data = randomChars(dataSize);
        char[] expected = source.expected(data);
        CharReader reader = source.create(data);
        if (expected.length == 0) {
            assertEquals(0, reader.readTo(new char[0], 0, 0));
            assertEquals(-1, reader.readTo(new char[1], 0, 1));
            reader.close();
            assertEquals(0, reader.readTo(new char[0], 0, 0));
        } else {
            assertEquals(0, reader.readTo(new char[0], 0, 0));
            char[] dst = new char[DST_SIZE + 6];
            int actualLen = reader.readTo(dst, 3, Math.min(readSize, DST_SIZE));
            assertEquals(minSize(expected.length, readSize, DST_SIZE), actualLen);
            assertArrayEquals(
                Arrays.copyOf(expected, actualLen),
                Arrays.copyOfRange(dst, 3, 3 + actualLen)
            );
            CharReader allReader = source.create(data);
            char[] allDst = new char[expected.length + 2];
            assertEquals(expected.length, allReader.readTo(allDst, 1, expected.length));
            assertArrayEquals(expected, Arrays.copyOfRange(allDst, 1, 1 + expected.length));
            assertEquals(-1, allReader.readTo(new char[1], 0, 1));
            allReader.close();
            assertEquals(0, allReader.readTo(new char[0], 0, 0));
        }
    }

    @ParameterizedTest
    @MethodSource("bufferArgs")
    public void testReadToCharBuffer(
        int dataSize, int readSize, Source source, boolean direct
    ) {
        char[] data = randomChars(dataSize);
        char[] expected = source.expected(data);
        CharBuffer empty = direct ? BufferKit.directCharBuffer(0) : CharBuffer.allocate(0);
        CharBuffer one = direct ? BufferKit.directCharBuffer(1) : CharBuffer.allocate(1);
        CharReader reader = source.create(data);
        if (expected.length == 0) {
            assertEquals(0, reader.readTo(empty));
            assertEquals(-1, reader.readTo(one));
            reader.close();
            assertEquals(0, reader.readTo(empty));
        } else {
            assertEquals(0, reader.readTo(empty));
            CharBuffer dst = direct ? BufferKit.directCharBuffer(DST_SIZE) : CharBuffer.allocate(DST_SIZE);
            int actualLen = reader.readTo(dst);
            assertEquals(Math.min(expected.length, DST_SIZE), actualLen);
            dst.flip();
            assertArrayEquals(Arrays.copyOf(expected, actualLen), BufferKit.copyContent(dst));
            CharReader allReader = source.create(data);
            CharBuffer allDst = direct
                ? BufferKit.directCharBuffer(expected.length)
                : CharBuffer.allocate(expected.length);
            assertEquals(expected.length, allReader.readTo(allDst));
            allDst.flip();
            assertArrayEquals(expected, BufferKit.copyContent(allDst));
            assertEquals(-1, allReader.readTo(one));
            allReader.close();
            assertEquals(0, allReader.readTo(empty));
        }
    }

    @ParameterizedTest
    @MethodSource("bufferArgs")
    public void testReadToCharBufferWithLen(
        int dataSize, int readSize, Source source, boolean direct
    ) {
        char[] data = randomChars(dataSize);
        char[] expected = source.expected(data);
        CharBuffer empty = direct ? BufferKit.directCharBuffer(0) : CharBuffer.allocate(0);
        CharBuffer one = direct ? BufferKit.directCharBuffer(1) : CharBuffer.allocate(1);
        CharReader reader = source.create(data);
        if (expected.length == 0) {
            assertEquals(0, reader.readTo(one, 0));
            assertEquals(0, reader.readTo(empty, 1));
            assertEquals(-1, reader.readTo(one, 1));
            reader.close();
            assertEquals(0, reader.readTo(one, 0));
            assertEquals(0, reader.readTo(empty, 1));
        } else {
            assertEquals(0, reader.readTo(one, 0));
            assertEquals(0, reader.readTo(empty, 1));
            CharBuffer dst = direct ? BufferKit.directCharBuffer(DST_SIZE) : CharBuffer.allocate(DST_SIZE);
            int actualLen = reader.readTo(dst, readSize);
            assertEquals(minSize(expected.length, readSize, DST_SIZE), actualLen);
            dst.flip();
            assertArrayEquals(Arrays.copyOf(expected, actualLen), BufferKit.copyContent(dst));
            CharReader allReader = source.create(data);
            CharBuffer allDst = direct
                ? BufferKit.directCharBuffer(expected.length)
                : CharBuffer.allocate(expected.length);
            assertEquals(expected.length, allReader.readTo(allDst, expected.length));
            allDst.flip();
            assertArrayEquals(expected, BufferKit.copyContent(allDst));
            assertEquals(-1, allReader.readTo(one, 1));
            allReader.close();
            assertEquals(0, allReader.readTo(one, 0));
            assertEquals(0, allReader.readTo(empty, 1));
        }
    }

    @ParameterizedTest
    @MethodSource("sourceArgs")
    public void testReadToCharArrayError(Source source) {
        char[] data = randomChars(0);
        assertThrows(IndexOutOfBoundsException.class, () ->
            source.create(data).readTo(new char[0], 0, -1));
        assertThrows(IndexOutOfBoundsException.class, () ->
            source.create(data).readTo(new char[0], 0, 1));
    }

    @ParameterizedTest
    @MethodSource("bufferErrorArgs")
    public void testReadToCharBufferError(Source source, boolean direct) {
        char[] data = randomChars(16);
        CharBuffer readOnly = direct
            ? BufferKit.directCharBuffer(1).asReadOnlyBuffer()
            : CharBuffer.allocate(1).asReadOnlyBuffer();
        assertThrows(IllegalArgumentException.class, () ->
            source.create(data).readTo(CharBuffer.allocate(1), -1));
        assertThrows(IORuntimeException.class, () -> source.create(data).readTo(readOnly));
        assertThrows(IORuntimeException.class, () -> source.create(data).readTo(readOnly, 1));
    }

    @Test
    public void testLimitedReadAvailableAtEnd() {
        CharReader reader = CharReader.from(new char[]{'a'}).limited(1);
        assertEquals(1, reader.read(1).data().remaining());
        CharChunk chunk = reader.readAvailable();
        assertTrue(chunk.end());
        assertFalse(chunk.data().hasRemaining());
    }

    @ParameterizedTest
    @MethodSource("availableArgs")
    public void testReadAvailable(int size, AvailableSource source) {
        char[] src = randomChars(size);
        char[] expected = source.expected(src);
        CharReader reader = source.create(src);
        assertFalse(reader.readAvailable(0).end());
        assertFalse(reader.readAvailable(0).data().hasRemaining());
        if (source.preKnown()) {
            CharChunk s = reader.readAvailable();
            assertTrue(s.end());
            assertArrayEquals(expected, BufferKit.copyContent(s.data()));
            assertTrue(reader.readAvailable(1).end());
        } else {
            CharChunk s0 = reader.readAvailable();
            assertFalse(s0.end());
            assertEquals(0, BufferKit.copyContent(s0.data()).length);
            CharArrayWriter builder = new CharArrayWriter();
            while (true) {
                CharChunk s1 = reader.readAvailable();
                builder.append(s1.data());
                CharChunk s2 = reader.readAvailable(expected.length);
                builder.append(s2.data());
                if (s2.end()) {
                    break;
                }
            }
            assertArrayEquals(expected, builder.toCharArray());
            CharChunk se = reader.readAvailable(expected.length);
            assertTrue(se.end());
            assertFalse(se.data().hasRemaining());
        }
    }

    @ParameterizedTest
    @MethodSource("availableArgs")
    public void testAvailableToAppendable(int size, AvailableSource source) {
        char[] src = randomChars(size);
        char[] expected = source.expected(src);
        CharArrayWriter builder = new CharArrayWriter();
        CharReader reader = source.create(src);
        assertEquals(source.preKnown() ? expected.length : 0, reader.availableTo(builder));
        while (true) {
            long readSize = reader.availableTo(builder);
            if (readSize < 0) {
                break;
            }
        }
        assertArrayEquals(expected, builder.toCharArray());
    }

    @ParameterizedTest
    @MethodSource("availableArgs")
    public void testAvailableToAppendableWithLen(int size, AvailableSource source) {
        char[] src = randomChars(size);
        char[] expected = source.expected(src);
        CharArrayWriter builder = new CharArrayWriter();
        CharReader reader = source.create(src);
        long limit = expected.length;
        assertEquals(source.preKnown() ? expected.length : 0, reader.availableTo(builder, limit));
        while (true) {
            long readSize = reader.availableTo(builder, limit);
            if (readSize < 0) {
                break;
            }
        }
        assertArrayEquals(expected, builder.toCharArray());
    }

    @ParameterizedTest
    @MethodSource("availableArgs")
    public void testAvailableToCharArray(int size, AvailableSource source) {
        char[] src = randomChars(size);
        char[] expected = source.expected(src);
        char[] dst = new char[expected.length * 2];
        CharReader reader = source.create(src);
        if (source.preKnown()) {
            assertEquals(expected.length, reader.availableTo(dst));
            assertArrayEquals(expected, Arrays.copyOf(dst, expected.length));
            assertEquals(-1, reader.availableTo(dst));
        } else {
            assertEquals(0, reader.availableTo(dst));
        }
    }

    @ParameterizedTest
    @MethodSource("availableArgs")
    public void testAvailableToCharArrayWithOffset(int size, AvailableSource source) {
        char[] src = randomChars(size);
        char[] expected = source.expected(src);
        char[] dst = new char[expected.length * 2];
        CharReader reader = source.create(src);
        int c = 0;
        while (c < expected.length) {
            long readSize = reader.availableTo(dst, c, expected.length - c);
            if (readSize < 0) {
                break;
            }
            c += (int) readSize;
        }
        assertArrayEquals(expected, Arrays.copyOf(dst, expected.length));
    }

    @ParameterizedTest
    @MethodSource("availableArgs")
    public void testAvailableToCharBuffer(int size, AvailableSource source) {
        char[] src = randomChars(size);
        char[] expected = source.expected(src);
        CharBuffer dst = CharBuffer.allocate(expected.length * 2);
        CharReader reader = source.create(src);
        if (source.preKnown()) {
            assertEquals(expected.length, reader.availableTo(dst));
            dst.flip();
            assertArrayEquals(expected, BufferKit.copyContent(dst));
        } else {
            assertEquals(0, reader.availableTo(dst));
        }
    }

    @ParameterizedTest
    @MethodSource("availableArgs")
    public void testAvailableToCharBufferWithLen(int size, AvailableSource source) {
        char[] src = randomChars(size);
        char[] expected = source.expected(src);
        CharBuffer dst = CharBuffer.allocate(expected.length * 2);
        CharReader reader = source.create(src);
        int c = 0;
        while (c < expected.length) {
            long readSize = reader.availableTo(dst, expected.length);
            if (readSize < 0) {
                break;
            }
            c += (int) readSize;
        }
        dst.flip();
        assertArrayEquals(expected, BufferKit.copyContent(dst));
    }

    @ParameterizedTest
    @MethodSource("availableToStopsAtLengthCalls")
    public void testAvailableToStopsAtRequestedLength(Executable call) throws Throwable {
        call.execute();
    }

    @ParameterizedTest
    @MethodSource("zeroAvailableToCalls")
    public void testAvailableToWhenNoDataAvailable(Executable call) throws Throwable {
        call.execute();
    }

    @ParameterizedTest
    @MethodSource("availableToAtEndCalls")
    public void testAvailableToAtEnd(Executable call) throws Throwable {
        call.execute();
    }

    @ParameterizedTest
    @MethodSource("availableToZeroLengthCalls")
    public void testAvailableToZeroLength(Executable call) throws Throwable {
        call.execute();
    }

    @ParameterizedTest
    @MethodSource("availableToReadOnlyBufferCalls")
    public void testAvailableToReadOnlyBufferError(Executable call) throws Throwable {
        call.execute();
    }

    @Test
    public void testAvailableToCharArrayPartialEnd() {
        Reader src = partialEndReader();
        assertEquals(2, CharReader.from(src).availableTo(new char[10]));
    }

    @Test
    public void testAvailableToCharBufferPartialEnd() {
        Reader src = partialEndReader();
        CharBuffer dst = CharBuffer.allocate(10);
        assertEquals(2, CharReader.from(src).availableTo(dst));
        dst.flip();
        assertArrayEquals(new char[]{'a', 'b'}, BufferKit.copyContent(dst));
    }

    private static Reader partialEndReader() {
        return new Reader() {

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
    }

    @ParameterizedTest
    @MethodSource("readAllArgs")
    public void testReadAll(int size, Source source) {
        char[] data = randomChars(size);
        char[] expected = source.expected(data);
        CharReader reader = source.create(data);
        CharBuffer buffer = reader.readAll();
        if (expected.length == 0) {
            assertNull(buffer);
        } else {
            assertNotNull(buffer);
            assertEquals(0, buffer.position());
            assertEquals(expected.length, buffer.limit());
            assertArrayEquals(expected, BufferKit.copyContent(buffer));
        }
        assertNull(reader.readAll());
    }

    @Test
    public void testReadAllReturnsSharedSliceWithZeroPosition() {
        char[] data = {'a', 'b', 'c', 'd', 'e', 'f'};
        CharReader reader = CharReader.from(data, 1, 4);
        reader.read(1);
        CharBuffer buffer = reader.readAll();
        assertNotNull(buffer);
        assertEquals(0, buffer.position());
        assertEquals(3, buffer.limit());
        assertArrayEquals(new char[]{'c', 'd', 'e'}, BufferKit.copyContent(buffer));
        data[2] = 'x';
        assertEquals('x', buffer.get(0));
        assertNull(reader.readAll());
        assertEquals(0, buffer.position());
        assertEquals(3, buffer.limit());

        char[] limitedData = {'a', 'b', 'c'};
        CharBuffer limitedBuffer = CharReader.from(limitedData).limited(2).readAll();
        assertNotNull(limitedBuffer);
        assertEquals(0, limitedBuffer.position());
        assertEquals(2, limitedBuffer.limit());
        limitedData[0] = 'x';
        assertEquals('x', limitedBuffer.get(0));
    }

    @Test
    public void testReadAllFromBufferHasIndependentPosition() {
        char[] data = {'a', 'b', 'c', 'd', 'e'};
        CharBuffer source = CharBuffer.wrap(data);
        CharReader reader = CharReader.from(source);
        reader.skip(1);
        CharBuffer buffer = reader.readAll();
        assertNotNull(buffer);
        assertEquals(0, buffer.position());
        assertEquals(4, buffer.limit());
        assertEquals(5, source.position());
        source.position(0);
        assertEquals(0, buffer.position());
        assertEquals(4, buffer.limit());
        source.put(1, 'x');
        assertEquals('x', buffer.get(0));
    }

    @Test
    public void testReadAllFromCharSequenceReturnsSliceWithZeroPosition() {
        StringBuilder source = new StringBuilder("abcdef");
        CharReader reader = CharReader.from(source, 1, 5);
        reader.read(1);
        CharBuffer buffer = reader.readAll();
        assertNotNull(buffer);
        assertEquals(0, buffer.position());
        assertEquals(3, buffer.limit());
        assertArrayEquals(new char[]{'c', 'd', 'e'}, BufferKit.copyContent(buffer));
        source.setCharAt(2, 'x');
        assertEquals('x', buffer.get(0));
        assertNull(reader.readAll());
    }

    @ParameterizedTest
    @MethodSource("copyingReadAllSourceFactories")
    public void testReadAllDoesNotShareSourceContent(Function<char[], CharReader> factory) {
        char[] data = {'a', 'b', 'c'};
        CharBuffer buffer = factory.apply(data).readAll();
        assertNotNull(buffer);
        assertEquals(0, buffer.position());
        assertEquals(3, buffer.limit());
        data[0] = 'x';
        assertEquals('a', buffer.get(0));
    }

    @Test
    public void testReadAvailableWithoutLenSharing() {
        char[] data = {'a', 'b', 'c'};
        CharChunk chunk = CharReader.from(data).readAvailable();
        data[0] = 'x';
        assertEquals('x', chunk.data().get(chunk.data().position()));

        char[] limitedData = {'a', 'b', 'c'};
        CharChunk limitedChunk = CharReader.from(limitedData).limited(limitedData.length).readAvailable();
        limitedData[0] = 'x';
        assertEquals('x', limitedChunk.data().get(limitedChunk.data().position()));
    }

    @Test
    public void testReadAndAvailableToDoNotFlushDestination() {
        boolean[] flushed = {false};
        CharArrayWriter out = new CharArrayWriter() {
            @Override
            public void flush() {
                flushed[0] = true;
            }
        };
        CharReader.from(new char[]{'a', 'b'}).readTo(out);
        assertFalse(flushed[0]);
        CharReader.from(new char[]{'a', 'b'}).availableTo(out);
        assertFalse(flushed[0]);
    }

    private static Stream<Function<char[], CharReader>> copyingReadAllSourceFactories() {
        return Stream.of(
            data -> CharReader.from(new CharArrayReader(data)),
            data -> CharReader.from(new CharArrayReader(data)).limited(data.length)
        );
    }

    @ParameterizedTest
    @MethodSource("shareArgs")
    public void testShareChars(ShareKind kind, boolean limited) {
        int dataSize = 1024;
        int limit = limited ? dataSize / 2 : dataSize;
        char[] data = randomChars(dataSize);
        ShareSetup setup = kind.create(data, limited, limit);
        CharChunk segment = setup.reader.read(setup.expected.remaining() * 2);
        CharBuffer readBuf = segment.data();
        assertEquals(setup.expected, readBuf);
        assertTrue(segment.end());
        if (kind.sharedReaderToData) {
            int readPos = readBuf.position();
            for (int i = 0; i < readBuf.remaining(); i++) {
                readBuf.put(readPos + i, (char) (readBuf.get(readPos + i) + 1));
            }
            assertEquals(readBuf, setup.expected);
        }
        if (kind.sharedDataToReader) {
            int dataPos = setup.expected.position();
            for (int i = 0; i < setup.expected.remaining(); i++) {
                setup.expected.put(dataPos + i, (char) (setup.expected.get(dataPos + i) + 100));
            }
            assertEquals(setup.expected, readBuf);
        }
    }

    @ParameterizedTest
    @MethodSource("shareArgs")
    public void testShareCharsOnReadAvailable(ShareKind kind, boolean limited) {
        int dataSize = 1024;
        int limit = limited ? dataSize / 2 : dataSize;
        char[] data = randomChars(dataSize);
        ShareSetup setup = kind.create(data, limited, limit);
        CharChunk segment = setup.reader.readAvailable(setup.expected.remaining() * 2);
        CharBuffer readBuf = segment.data();
        assertEquals(setup.expected, readBuf);
        if (kind.sharedReaderToData) {
            int readPos = readBuf.position();
            for (int i = 0; i < readBuf.remaining(); i++) {
                readBuf.put(readPos + i, (char) (readBuf.get(readPos + i) + 1));
            }
            assertEquals(readBuf, setup.expected);
        }
        if (kind.sharedDataToReader) {
            int dataPos = setup.expected.position();
            for (int i = 0; i < setup.expected.remaining(); i++) {
                setup.expected.put(dataPos + i, (char) (setup.expected.get(dataPos + i) + 100));
            }
            assertEquals(setup.expected, readBuf);
        }
    }

    @Test
    public void testCharChunkSharesArray() {
        char[] chars = randomChars(64);
        CharChunk segment = CharReader.from(chars).read(chars.length * 2);
        assertSame(chars, segment.data().array());
        assertTrue(segment.end());
        CharChunk segmentCopy = segment.clone();
        assertEquals(CharBuffer.wrap(chars), segmentCopy.data());
        assertTrue(segmentCopy.end());
        assertNotSame(chars, segmentCopy.data().array());
        assertArrayEquals(chars, segment.copyArray());
        assertNotSame(chars, segment.copyArray());
        assertSame(chars, segment.array());
    }

    @Test
    public void testCharChunkReadArray() {
        char[] chars = randomChars(64);
        CharChunk segment = CharReader.from(chars).read(chars.length * 2);
        assertArrayEquals(chars, segment.readArray());
        assertSame(chars, segment.array());
    }

    @Test
    public void testCharChunkEquality() {
        char[] chars = randomChars(64);
        CharChunk segment = CharReader.from(chars).read(chars.length * 2);
        assertEquals(segment, CharChunk.of(CharBuffer.wrap(chars.clone()), segment.end()));
        assertEquals(
            CharChunk.of(CharBuffer.wrap(chars.clone()), segment.end()).hashCode(),
            segment.hashCode()
        );
        assertNotEquals(segment, CharChunk.of(CharBuffer.wrap(chars.clone()), !segment.end()));
        assertEquals(segment, segment);
        assertNotEquals(segment, CharChunk.of(CharBuffer.wrap(new char[0]), segment.end()));
        assertFalse(CharChunk.empty(false).equals(CharChunk.empty(true)));
        assertFalse(segment.equals(""));
    }

    @Test
    public void testCharChunkEmptyAndDirect() {
        assertArrayEquals(new char[0], CharChunk.empty(false).readArray());
        assertArrayEquals(new char[0], CharChunk.empty(false).array());
        assertNull(CharChunk.of(ByteBuffer.allocateDirect(2).asCharBuffer(), false).array());
    }

    @ParameterizedTest
    @MethodSource("asReaderArgs")
    public void testAsReader(int size, AsReaderSource source) throws Exception {
        char[] data = randomChars(size, 'a', 'z');
        byte[] bytes = new String(data).getBytes(CharsKit.defaultCharset());
        IOImplsTest.testReader(
            source.create(data, bytes).asReader(),
            source.expected(data),
            source.ready,
            source.close,
            source.resetFirst
        );
    }

    @ParameterizedTest
    @MethodSource("asReaderArgs")
    public void testAsReaderSharesPosition(int size, AsReaderSource source) throws Exception {
        char[] data = randomChars(size, 'a', 'z');
        char[] expected = source.expected(data);
        CharArrayWriter builder = new CharArrayWriter(size);
        CharReader reader = source.createForShare(data);
        Reader asReader = reader.asReader();
        reader.readTo(builder, 1);
        IOKit.readTo(asReader, builder);
        assertArrayEquals(expected, builder.toCharArray());
    }

    @ParameterizedTest
    @MethodSource("availableTestArgs")
    public void testAvailable(int size, Source source) {
        char[] data = randomChars(size);
        CharReader reader = source.create(data);
        assertEquals(source.available(data), reader.available());
        reader.readAll();
        assertEquals(0, reader.available());
    }

    @Test
    public void testMarkResetCloseErrors() {
        assertThrows(IORuntimeException.class, () -> CharReader.from(errorReader()).mark());
        assertThrows(IORuntimeException.class, () -> CharReader.from(errorReader()).reset());
        assertThrows(IORuntimeException.class, () -> CharReader.from(errorReader()).close());
    }

    @Test
    public void testResetWithoutMark() {
        assertThrows(IORuntimeException.class, () -> CharReader.from(CharBuffer.allocate(1)).reset());
    }

    @ParameterizedTest
    @MethodSource("asReaderErrorCalls")
    public void testAsReaderErrors(Executable call) throws Throwable {
        assertThrows(IOException.class, call);
    }

    private enum Source {
        READER(false) {
            @Override
            CharReader create(char[] data) {
                return CharReader.from(new CharArrayReader(data));
            }
        },
        SCRIPTED_READER(false) {
            @Override
            CharReader create(char[] data) {
                return CharReader.from(new ScriptedReader(data).maxReadSize(1));
            }
        },
        CHAR_ARRAY(true) {
            @Override
            CharReader create(char[] data) {
                return CharReader.from(data);
            }
        },
        CHAR_ARRAY_OFFSET(true) {
            @Override
            CharReader create(char[] data) {
                char[] padded = new char[data.length + 66];
                System.arraycopy(data, 0, padded, 33, data.length);
                return CharReader.from(padded, 33, data.length);
            }
        },
        CHAR_SEQUENCE(true) {
            @Override
            CharReader create(char[] data) {
                return CharReader.from(new String(data));
            }
        },
        CHAR_SEQUENCE_OFFSET(true) {
            @Override
            CharReader create(char[] data) {
                char[] padded = new char[data.length + 66];
                System.arraycopy(data, 0, padded, 33, data.length);
                return CharReader.from(new String(padded), 33, 33 + data.length);
            }
        },
        CHAR_BUFFER(true) {
            @Override
            CharReader create(char[] data) {
                return CharReader.from(CharBuffer.wrap(data));
            }
        },
        DIRECT_BUFFER(true) {
            @Override
            CharReader create(char[] data) {
                return CharReader.from(BufferKit.copyDirect(data));
            }
        },
        LIMITED_EXACT(true) {
            @Override
            CharReader create(char[] data) {
                return CharReader.from(data).limited(data.length);
            }
        },
        LIMITED_LARGER(true) {
            @Override
            CharReader create(char[] data) {
                return CharReader.from(data).limited(data.length + 5);
            }
        },
        LIMITED_READER_EXACT(true) {
            @Override
            CharReader create(char[] data) {
                return CharReader.from(new CharArrayReader(data)).limited(data.length);
            }
        },
        LIMITED_READER_LARGER(false) {
            @Override
            CharReader create(char[] data) {
                return CharReader.from(new CharArrayReader(data)).limited(data.length + 5);
            }
        },
        LIMITED_READER_SMALLER(true) {
            @Override
            CharReader create(char[] data) {
                return CharReader.from(new CharArrayReader(data)).limited(expected(data).length);
            }
        },
        LIMITED_SMALLER(true) {
            @Override
            CharReader create(char[] data) {
                return CharReader.from(data).limited(expected(data).length);
            }
        };

        private final boolean preKnown;

        Source(boolean preKnown) {
            this.preKnown = preKnown;
        }

        abstract CharReader create(char[] data);

        boolean preKnown() {
            return preKnown;
        }

        char[] expected(char[] data) {
            if (this == LIMITED_SMALLER || this == LIMITED_READER_SMALLER) {
                return Arrays.copyOf(data, Math.max(0, data.length - 5));
            }
            return data;
        }

        int available(char[] data) {
            if (this == READER || this == SCRIPTED_READER || this == LIMITED_READER_EXACT
                || this == LIMITED_READER_LARGER || this == LIMITED_READER_SMALLER) {
                return 0;
            }
            return expected(data).length;
        }
    }

    private enum AvailableSource {
        ZERO_READER(false) {
            @Override
            CharReader create(char[] src) {
                return CharReader.from(new ZeroAwareReader(src));
            }
        },
        ARRAY(true) {
            @Override
            CharReader create(char[] src) {
                return CharReader.from(src);
            }
        },
        SEQUENCE(true) {
            @Override
            CharReader create(char[] src) {
                return CharReader.from(new String(src));
            }
        },
        BUFFER(true) {
            @Override
            CharReader create(char[] src) {
                return CharReader.from(CharBuffer.wrap(src));
            }
        },
        LIMITED_ZERO_READER_EXACT(false) {
            @Override
            CharReader create(char[] src) {
                return CharReader.from(new ZeroAwareReader(src)).limited(src.length);
            }
        },
        LIMITED_ZERO_READER_LARGER(false) {
            @Override
            CharReader create(char[] src) {
                return CharReader.from(new ZeroAwareReader(src)).limited(src.length + 1);
            }
        },
        LIMITED_ZERO_READER_SMALLER(false) {
            @Override
            CharReader create(char[] src) {
                return CharReader.from(new ZeroAwareReader(src)).limited(src.length - 1);
            }
        },
        LIMITED_ARRAY_EXACT(true) {
            @Override
            CharReader create(char[] src) {
                return CharReader.from(src).limited(src.length);
            }
        },
        LIMITED_ARRAY_LARGER(true) {
            @Override
            CharReader create(char[] src) {
                return CharReader.from(src).limited(src.length + 1);
            }
        },
        LIMITED_ARRAY_SMALLER(true) {
            @Override
            CharReader create(char[] src) {
                return CharReader.from(src).limited(src.length - 1);
            }
        };

        private final boolean preKnown;

        AvailableSource(boolean preKnown) {
            this.preKnown = preKnown;
        }

        abstract CharReader create(char[] src);

        boolean preKnown() {
            return preKnown;
        }

        char[] expected(char[] src) {
            if (this == LIMITED_ZERO_READER_SMALLER || this == LIMITED_ARRAY_SMALLER) {
                return Arrays.copyOf(src, src.length - 1);
            }
            return src;
        }
    }

    private enum ShareKind {
        READER(false, false) {
            @Override
            ShareSetup create(char[] data, boolean limited, int limit) {
                CharReader reader = CharReader.from(new CharArrayReader(data));
                if (limited) {
                    reader = reader.limited(limit);
                }
                return new ShareSetup(reader, CharBuffer.wrap(data, 0, limit));
            }
        },
        CHAR_ARRAY(true, true) {
            @Override
            ShareSetup create(char[] data, boolean limited, int limit) {
                CharReader reader = CharReader.from(data);
                if (limited) {
                    reader = reader.limited(limit);
                }
                return new ShareSetup(reader, CharBuffer.wrap(data, 0, limit));
            }
        },
        CHAR_ARRAY_OFFSET(true, true) {
            @Override
            ShareSetup create(char[] data, boolean limited, int limit) {
                char[] padded = new char[data.length + 66];
                System.arraycopy(data, 0, padded, 33, data.length);
                CharReader reader = CharReader.from(padded, 33, data.length);
                if (limited) {
                    reader = reader.limited(limit);
                }
                return new ShareSetup(reader, CharBuffer.wrap(padded, 33, limit));
            }
        },
        CHAR_SEQUENCE(false, true) {
            @Override
            ShareSetup create(char[] data, boolean limited, int limit) {
                CharSequence sequence = CharBuffer.wrap(data);
                CharReader reader = CharReader.from(sequence);
                if (limited) {
                    reader = reader.limited(limit);
                }
                return new ShareSetup(reader, CharBuffer.wrap(data, 0, limit));
            }
        },
        CHAR_SEQUENCE_OFFSET(false, true) {
            @Override
            ShareSetup create(char[] data, boolean limited, int limit) {
                char[] padded = new char[data.length + 66];
                System.arraycopy(data, 0, padded, 33, data.length);
                CharReader reader = CharReader.from(CharBuffer.wrap(padded), 33, 33 + data.length);
                if (limited) {
                    reader = reader.limited(limit);
                }
                return new ShareSetup(reader, CharBuffer.wrap(padded, 33, limit));
            }
        },
        CHAR_BUFFER(true, true) {
            @Override
            ShareSetup create(char[] data, boolean limited, int limit) {
                CharReader reader = CharReader.from(CharBuffer.wrap(data));
                if (limited) {
                    reader = reader.limited(limit);
                }
                return new ShareSetup(reader, CharBuffer.wrap(data, 0, limit));
            }
        },
        DIRECT_BUFFER(true, true) {
            @Override
            ShareSetup create(char[] data, boolean limited, int limit) {
                CharBuffer direct = BufferKit.copyDirect(data);
                CharReader reader = CharReader.from(direct);
                if (limited) {
                    reader = reader.limited(limit);
                }
                CharBuffer expected = limited ? BufferKit.slice(direct, limit) : direct.slice();
                return new ShareSetup(reader, expected);
            }
        };

        private final boolean sharedReaderToData;
        private final boolean sharedDataToReader;

        ShareKind(boolean sharedReaderToData, boolean sharedDataToReader) {
            this.sharedReaderToData = sharedReaderToData;
            this.sharedDataToReader = sharedDataToReader;
        }

        abstract ShareSetup create(char[] data, boolean limited, int limit);
    }

    private static final class ShareSetup {

        private final CharReader reader;
        private final CharBuffer expected;

        private ShareSetup(CharReader reader, CharBuffer expected) {
            this.reader = reader;
            this.expected = expected;
        }
    }

    private enum AsReaderSource {
        READER(false, true, false) {
            @Override
            CharReader create(char[] data, byte[] bytes) throws Exception {
                return CharReader.from(IOKit.wrapReader(
                    IOKit.wrapInputStream(new FakeFile(bytes), 0),
                    CharsKit.defaultCharset()
                ));
            }

            @Override
            CharReader createForShare(char[] data) {
                return CharReader.from(new CharArrayReader(data));
            }
        },
        ARRAY(false, false, true) {
            @Override
            CharReader create(char[] data, byte[] bytes) {
                return CharReader.from(data);
            }
        },
        STRING(false, false, true) {
            @Override
            CharReader create(char[] data, byte[] bytes) {
                return CharReader.from(new String(data));
            }
        },
        BUFFER(false, false, false) {
            @Override
            CharReader create(char[] data, byte[] bytes) {
                return CharReader.from(CharBuffer.wrap(data));
            }
        },
        LIMITED_EXACT(false, false, true) {
            @Override
            CharReader create(char[] data, byte[] bytes) {
                return CharReader.from(data).limited(data.length);
            }
        },
        LIMITED_SMALLER(false, false, true) {
            @Override
            CharReader create(char[] data, byte[] bytes) {
                return CharReader.from(data).limited(data.length - 5);
            }
        },
        LIMITED_LARGER(false, false, true) {
            @Override
            CharReader create(char[] data, byte[] bytes) {
                return CharReader.from(data).limited(data.length + 5);
            }
        };

        private final boolean ready;
        private final boolean close;
        private final boolean resetFirst;

        AsReaderSource(boolean ready, boolean close, boolean resetFirst) {
            this.ready = ready;
            this.close = close;
            this.resetFirst = resetFirst;
        }

        abstract CharReader create(char[] data, byte[] bytes) throws Exception;

        CharReader createForShare(char[] data) throws Exception {
            return create(data, null);
        }

        char[] expected(char[] data) {
            if (this == LIMITED_SMALLER) {
                return Arrays.copyOf(data, data.length - 5);
            }
            return data;
        }
    }

    private static final class ZeroAwareReader extends Reader {

        private final char[] data;
        private int pos = 0;
        private boolean zero = true;

        private ZeroAwareReader(char[] data) {
            this.data = data;
        }

        private int available() {
            if (pos >= data.length) {
                return 0;
            }
            return zero ? 0 : 1;
        }

        @Override
        public int read() {
            return pos < data.length ? data[pos++] : -1;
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
            }
            zero = true;
            b[off] = data[pos++];
            return 1;
        }

        @Override
        public void close() {
        }
    }

    private static final class ZeroInReader extends Reader {

        @Override
        public int read() {
            return -1;
        }

        @Override
        public int read(char @Nonnull [] cbuf, int off, int len) {
            return 0;
        }

        @Override
        public void close() {
        }
    }

    private static Stream<Arguments> readArgs() {
        return Stream.of(
            Arguments.of(0, 1),
            Arguments.of(1, 1),
            Arguments.of(32, 1),
            Arguments.of(32, 16),
            Arguments.of(32, 32),
            Arguments.of(32, 64),
            Arguments.of(128, 16),
            Arguments.of(128, 33),
            Arguments.of(128, 111),
            Arguments.of(128, 128),
            Arguments.of(128, 129),
            Arguments.of(128, 1024)
        ).flatMap(args -> {
            Object[] values = args.get();
            return Stream.of(Source.values()).map(source ->
                Arguments.of(values[0], values[1], source)
            );
        });
    }

    private static Stream<Arguments> readToArgs() {
        return readArgs();
    }
    private static Stream<Arguments> readToAllArgs() {
        return Stream.of(0, 1, 32, 128).flatMap(dataSize ->
            Stream.of(Source.values()).map(source -> Arguments.of(dataSize, source))
        );
    }

    private static Stream<Arguments> bufferArgs() {
        return readToArgs().flatMap(args -> {
            Object[] values = args.get();
            return Stream.of(
                Arguments.of(values[0], values[1], values[2], false),
                Arguments.of(values[0], values[1], values[2], true)
            );
        });
    }

    private static Stream<Arguments> bufferErrorArgs() {
        return sourceArgs().flatMap(source -> Stream.of(
            Arguments.of(source, false),
            Arguments.of(source, true)
        ));
    }

    private static Stream<Source> sourceArgs() {
        return Stream.of(Source.values());
    }

    private static Stream<Arguments> availableArgs() {
        return Stream.of(16, 32, IOKit.bufferSize(), IOKit.bufferSize() + 1).flatMap(size ->
            Stream.of(AvailableSource.values()).map(source -> Arguments.of(size, source))
        );
    }

    private static Stream<Arguments> availableTestArgs() {
        return Stream.of(128, IOKit.bufferSize(), IOKit.bufferSize() + 1).flatMap(size ->
            Stream.of(Source.values()).map(source -> Arguments.of(size, source))
        );
    }

    private static Stream<Arguments> readAllArgs() {
        return Stream.of(0, 16, 32, IOKit.bufferSize(), IOKit.bufferSize() + 1).flatMap(size ->
            Stream.of(Source.values())
                .map(source -> Arguments.of(size, source))
        );
    }

    private static Stream<Arguments> shareArgs() {
        return Stream.of(ShareKind.values()).flatMap(kind -> Stream.of(
            Arguments.of(kind, false),
            Arguments.of(kind, true)
        ));
    }

    private static Stream<Arguments> asReaderArgs() {
        return Stream.of(128, IOKit.bufferSize(), IOKit.bufferSize() + 1).flatMap(size ->
            Stream.of(AsReaderSource.values()).map(source -> Arguments.of(size, source))
        );
    }

    private static Stream<Executable> asReaderErrorCalls() {
        return Stream.of(
            () -> CharReader.from(CharBuffer.allocate(1)).limited(1).asReader().reset(),
            () -> CharReader.from(errorReader()).limited(1).asReader().skip(1),
            () -> CharReader.from(errorReader()).limited(1).asReader().close(),
            () -> CharReader.from(errorReader()).limited(1).asReader().mark(1),
            () -> CharReader.from(errorReader()).limited(1).asReader().read(),
            () -> CharReader.from(errorReader()).limited(1).asReader().read(new char[2])
        );
    }

    private static Stream<Executable> availableToStopsAtLengthCalls() {
        return Stream.of(
            () -> {
                CharArrayWriter out = new CharArrayWriter();
                assertEquals(4, CharReader.from(new char[16]).availableTo(out, 4));
                assertEquals(4, out.size());
            },
            () -> assertEquals(4, CharReader.from(new char[16]).availableTo(new char[4])),
            () -> assertEquals(4, CharReader.from(new char[16]).availableTo(new char[4], 0, 4)),
            () -> {
                CharBuffer buf = CharBuffer.allocate(4);
                assertEquals(4, CharReader.from(new char[16]).availableTo(buf));
                assertEquals(4, buf.position());
            },
            () -> {
                CharBuffer buf = CharBuffer.allocate(4);
                assertEquals(4, CharReader.from(new char[16]).availableTo(buf, 4));
                assertEquals(4, buf.position());
            }
        );
    }

    private static Stream<Executable> zeroAvailableToCalls() {
        return Stream.of(
            () -> assertEquals(0, noAvailableReader().availableTo(IOKit.nullWriter())),
            () -> assertEquals(0, noAvailableReader().availableTo(IOKit.nullWriter(), 100)),
            () -> assertEquals(0, noAvailableReader().availableTo(new char[1])),
            () -> assertEquals(0, noAvailableReader().availableTo(new char[1], 0, 1)),
            () -> assertEquals(0, noAvailableReader().availableTo(CharBuffer.allocate(1))),
            () -> assertEquals(0, noAvailableReader().availableTo(CharBuffer.allocate(1), 1))
        );
    }

    private static Stream<Executable> availableToAtEndCalls() {
        return Stream.of(
            () -> assertEquals(-1, exhaustedLimitedReader().availableTo(IOKit.nullWriter())),
            () -> assertEquals(-1, exhaustedLimitedReader().availableTo(IOKit.nullWriter(), 1)),
            () -> assertEquals(-1, exhaustedLimitedReader().availableTo(new char[1])),
            () -> assertEquals(-1, exhaustedLimitedReader().availableTo(new char[1], 0, 1)),
            () -> assertEquals(-1, exhaustedLimitedReader().availableTo(CharBuffer.allocate(1))),
            () -> assertEquals(-1, exhaustedLimitedReader().availableTo(CharBuffer.allocate(1), 1))
        );
    }

    private static Stream<Executable> availableToZeroLengthCalls() {
        return Stream.of(
            () -> assertEquals(0, exhaustedLimitedReader().availableTo(IOKit.nullWriter(), 0)),
            () -> assertEquals(0, exhaustedLimitedReader().availableTo(new char[0])),
            () -> assertEquals(0, exhaustedLimitedReader().availableTo(new char[1], 0, 0)),
            () -> assertEquals(0, exhaustedLimitedReader().availableTo(CharBuffer.allocate(0))),
            () -> assertEquals(0, exhaustedLimitedReader().availableTo(CharBuffer.allocate(0), 1)),
            () -> assertEquals(0, exhaustedLimitedReader().availableTo(CharBuffer.allocate(1), 0))
        );
    }

    private static Stream<Executable> availableToReadOnlyBufferCalls() {
        return Stream.of(
            () -> assertThrows(IORuntimeException.class, () ->
                CharReader.from(new char[16]).availableTo(CharBuffer.allocate(1).asReadOnlyBuffer())),
            () -> assertThrows(IORuntimeException.class, () ->
                CharReader.from(new char[16]).availableTo(CharBuffer.allocate(1).asReadOnlyBuffer(), 1))
        );
    }

    private static ScriptedReader errorReader() {
        ScriptedReader reader = new ScriptedReader(new char[0]);
        reader.nextOp(ScriptedOp.ioException(), 99);
        return reader;
    }

    private static CharReader exhaustedLimitedReader() {
        CharReader reader = CharReader.from(new char[10]).limited(1);
        reader.skip(1);
        return reader;
    }

    private static CharReader noAvailableReader() {
        return CharReader.from(new ZeroInReader()).limited(11);
    }

    private static int minSize(int totalSize, int readSize, int remaining) {
        return Math.min(remaining, Math.min(totalSize, readSize));
    }
}
