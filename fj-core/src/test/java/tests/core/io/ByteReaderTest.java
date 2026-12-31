package tests.core.io;

import internal.test.io.scripted.ScriptedInputStream;
import internal.test.io.scripted.ScriptedOp;
import internal.test.io.scripted.ScriptedOutputStream;
import internal.test.throwing.ThrowingOutputStream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import space.sunqian.annotation.Nonnull;
import space.sunqian.fj.base.bytes.BytesBuilder;
import space.sunqian.fj.io.BufferKit;
import space.sunqian.fj.io.ByteChunk;
import space.sunqian.fj.io.ByteReader;
import space.sunqian.fj.io.IOKit;
import space.sunqian.fj.io.IORuntimeException;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.channels.Channels;
import java.nio.channels.ReadableByteChannel;
import java.nio.channels.WritableByteChannel;
import java.util.Arrays;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Stream;

import static internal.test.FjTester.randomBytes;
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

public class ByteReaderTest {

    private static final int DST_SIZE = 256;

    @ParameterizedTest
    @MethodSource("readArgs")
    public void testRead(int dataSize, int readSize, Source source) {
        byte[] data = randomBytes(dataSize);
        byte[] expected = source.expected(data);
        ByteReader reader = source.create(data);
        assertFalse(reader.read(0).end());
        assertFalse(reader.read(0).data().hasRemaining());
        int hasRead = 0;
        while (hasRead < expected.length) {
            ByteChunk segment = reader.read(readSize);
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
        byte[] data = randomBytes(dataSize);
        byte[] expected = source.expected(data);
        ByteReader reader = source.create(data);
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
    public void testSkipWhenStreamSkipReturnsZero() {
        byte[] data = randomBytes(10);
        ScriptedInputStream in = new ScriptedInputStream(data);
        in.nextOp(ScriptedOp.readZero());
        assertEquals(data.length, ByteReader.from(in).skip(data.length));
    }

    @ParameterizedTest
    @MethodSource("errorReaders")
    public void testSkipError(Supplier<ByteReader> source) {
        assertThrows(IORuntimeException.class, () -> source.get().skip(100));
    }

    @ParameterizedTest
    @MethodSource("sourceArgs")
    public void testMarkReset(Source source) {
        byte[] data = randomBytes(32);
        byte[] expected = source.expected(data);
        ByteReader reader = source.create(data);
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
        ByteChunk chunk = reader.read(expected.length * 2 + 1);
        assertArrayEquals(expected, BufferKit.copyContent(chunk.data()));
        assertTrue(chunk.end());
    }

    @ParameterizedTest
    @MethodSource("readToAllArgs")
    public void testReadToOutputStream(int dataSize, Source source) {
        byte[] data = randomBytes(dataSize);
        byte[] expected = source.expected(data);
        BytesBuilder builder = new BytesBuilder();
        ByteReader reader = source.create(data);
        if (expected.length == 0) {
            assertEquals(-1, reader.readTo(builder));
        } else {
            assertEquals(expected.length, reader.readTo(builder));
            assertArrayEquals(expected, builder.toByteArray());
            assertEquals(-1, reader.readTo(builder));
        }
    }

    @ParameterizedTest
    @MethodSource("readToArgs")
    public void testReadToOutputStreamWithLen(int dataSize, int readSize, Source source) {
        byte[] data = randomBytes(dataSize);
        byte[] expected = source.expected(data);
        BytesBuilder builder = new BytesBuilder();
        ByteReader reader = source.create(data);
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
            assertArrayEquals(expected, builder.toByteArray());
            assertEquals(-1, reader.readTo(builder));
            assertEquals(-1, reader.readTo(builder, 66));
            reader.close();
            assertEquals(0, reader.readTo(builder, 0));
        }
    }

    @ParameterizedTest
    @MethodSource("channelReadToArgs")
    public void testReadToChannel(
        int dataSize, int readSize, Source source, boolean shortWrite
    ) {
        byte[] data = randomBytes(dataSize);
        byte[] expected = source.expected(data);
        BytesBuilder builder = new BytesBuilder();
        ScriptedOutputStream out = shortWrite ? new ScriptedOutputStream() : null;
        WritableByteChannel channel = Channels.newChannel(shortWrite ? out : builder);
        ByteReader reader = source.create(data);
        if (expected.length == 0) {
            assertEquals(-1, reader.readTo(channel));
        } else {
            assertEquals(expected.length, reader.readTo(channel));
            assertArrayEquals(expected, shortWrite ? out.toByteArray() : builder.toByteArray());
            assertEquals(-1, reader.readTo(channel));
        }
    }

    @ParameterizedTest
    @MethodSource("channelReadToArgs")
    public void testReadToChannelWithLen(
        int dataSize, int readSize, Source source, boolean shortWrite
    ) {
        byte[] data = randomBytes(dataSize);
        byte[] expected = source.expected(data);
        BytesBuilder builder = new BytesBuilder();
        ScriptedOutputStream out = shortWrite ? new ScriptedOutputStream() : null;
        WritableByteChannel channel = Channels.newChannel(shortWrite ? out : builder);
        ByteReader reader = source.create(data);
        if (expected.length == 0) {
            assertEquals(0, reader.readTo(channel, 0));
            reader.close();
            assertEquals(0, reader.readTo(channel, 0));
        } else {
            assertEquals(0, reader.readTo(channel, 0));
            long hasRead = reader.readTo(channel, readSize);
            assertEquals(Math.min(readSize, expected.length), hasRead);
            long restLen = expected.length - hasRead;
            assertEquals(restLen == 0 ? -1 : restLen, reader.readTo(channel));
            assertArrayEquals(expected, shortWrite ? out.toByteArray() : builder.toByteArray());
            assertEquals(-1, reader.readTo(channel));
            assertEquals(-1, reader.readTo(channel, 66));
            reader.close();
            assertEquals(0, reader.readTo(channel, 0));
        }
    }

    @ParameterizedTest
    @MethodSource("readToAllArgs")
    public void testReadToByteArray(int dataSize, Source source) {
        byte[] data = randomBytes(dataSize);
        byte[] expected = source.expected(data);
        ByteReader reader = source.create(data);
        if (expected.length == 0) {
            assertEquals(0, reader.readTo(new byte[0]));
            assertEquals(-1, reader.readTo(new byte[1]));
            reader.close();
            assertEquals(0, reader.readTo(new byte[0]));
        } else {
            assertEquals(0, reader.readTo(new byte[0]));
            byte[] dst = new byte[DST_SIZE];
            int actualLen = reader.readTo(dst);
            assertEquals(Math.min(expected.length, DST_SIZE), actualLen);
            assertArrayEquals(Arrays.copyOf(expected, actualLen), Arrays.copyOf(dst, actualLen));
            ByteReader allReader = source.create(data);
            byte[] allDst = new byte[expected.length];
            assertEquals(expected.length, allReader.readTo(allDst));
            assertArrayEquals(expected, allDst);
            assertEquals(-1, allReader.readTo(new byte[1]));
            allReader.close();
            assertEquals(0, allReader.readTo(new byte[0]));
        }
    }

    @ParameterizedTest
    @MethodSource("readToArgs")
    public void testReadToByteArrayWithOffset(int dataSize, int readSize, Source source) {
        byte[] data = randomBytes(dataSize);
        byte[] expected = source.expected(data);
        ByteReader reader = source.create(data);
        if (expected.length == 0) {
            assertEquals(0, reader.readTo(new byte[0], 0, 0));
            assertEquals(-1, reader.readTo(new byte[1], 0, 1));
            reader.close();
            assertEquals(0, reader.readTo(new byte[0], 0, 0));
        } else {
            assertEquals(0, reader.readTo(new byte[0], 0, 0));
            byte[] dst = new byte[DST_SIZE + 6];
            int actualLen = reader.readTo(dst, 3, Math.min(readSize, DST_SIZE));
            assertEquals(minSize(expected.length, readSize, DST_SIZE), actualLen);
            assertArrayEquals(
                Arrays.copyOf(expected, actualLen),
                Arrays.copyOfRange(dst, 3, 3 + actualLen)
            );
            ByteReader allReader = source.create(data);
            byte[] allDst = new byte[expected.length + 2];
            assertEquals(expected.length, allReader.readTo(allDst, 1, expected.length));
            assertArrayEquals(expected, Arrays.copyOfRange(allDst, 1, 1 + expected.length));
            assertEquals(-1, allReader.readTo(new byte[1], 0, 1));
            allReader.close();
            assertEquals(0, allReader.readTo(new byte[0], 0, 0));
        }
    }

    @ParameterizedTest
    @MethodSource("bufferArgs")
    public void testReadToByteBuffer(
        int dataSize, int readSize, Source source, boolean direct
    ) {
        byte[] data = randomBytes(dataSize);
        byte[] expected = source.expected(data);
        ByteBuffer empty = direct ? ByteBuffer.allocateDirect(0) : ByteBuffer.allocate(0);
        ByteBuffer one = direct ? ByteBuffer.allocateDirect(1) : ByteBuffer.allocate(1);
        ByteReader reader = source.create(data);
        if (expected.length == 0) {
            assertEquals(0, reader.readTo(empty));
            assertEquals(-1, reader.readTo(one));
            reader.close();
            assertEquals(0, reader.readTo(empty));
        } else {
            assertEquals(0, reader.readTo(empty));
            ByteBuffer dst = direct ? ByteBuffer.allocateDirect(DST_SIZE) : ByteBuffer.allocate(DST_SIZE);
            int actualLen = reader.readTo(dst);
            assertEquals(Math.min(expected.length, DST_SIZE), actualLen);
            dst.flip();
            assertArrayEquals(Arrays.copyOf(expected, actualLen), BufferKit.copyContent(dst));
            ByteReader allReader = source.create(data);
            ByteBuffer allDst = direct
                ? ByteBuffer.allocateDirect(expected.length)
                : ByteBuffer.allocate(expected.length);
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
    public void testReadToByteBufferWithLen(
        int dataSize, int readSize, Source source, boolean direct
    ) {
        byte[] data = randomBytes(dataSize);
        byte[] expected = source.expected(data);
        ByteBuffer empty = direct ? ByteBuffer.allocateDirect(0) : ByteBuffer.allocate(0);
        ByteBuffer one = direct ? ByteBuffer.allocateDirect(1) : ByteBuffer.allocate(1);
        ByteReader reader = source.create(data);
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
            ByteBuffer dst = direct ? ByteBuffer.allocateDirect(DST_SIZE) : ByteBuffer.allocate(DST_SIZE);
            int actualLen = reader.readTo(dst, readSize);
            assertEquals(minSize(expected.length, readSize, DST_SIZE), actualLen);
            dst.flip();
            assertArrayEquals(Arrays.copyOf(expected, actualLen), BufferKit.copyContent(dst));
            ByteReader allReader = source.create(data);
            ByteBuffer allDst = direct
                ? ByteBuffer.allocateDirect(expected.length)
                : ByteBuffer.allocate(expected.length);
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
    public void testReadToOutputStreamError(Source source) {
        byte[] data = randomBytes(16);
        assertThrows(IllegalArgumentException.class, () -> source.create(data).readTo(new BytesBuilder(), -1));
        assertThrows(IORuntimeException.class, () -> source.create(data).readTo(new ThrowingOutputStream()));
        assertThrows(IORuntimeException.class, () -> source.create(data).readTo(new ThrowingOutputStream(), 1));
    }

    @ParameterizedTest
    @MethodSource("sourceArgs")
    public void testReadToChannelError(Source source) {
        byte[] data = randomBytes(16);
        assertThrows(IORuntimeException.class, () ->
            source.create(data).readTo(Channels.newChannel(new ThrowingOutputStream())));
        assertThrows(IORuntimeException.class, () ->
            source.create(data).readTo(Channels.newChannel(new ThrowingOutputStream()), 1));
        assertThrows(IllegalArgumentException.class, () ->
            source.create(data).readTo(Channels.newChannel(new BytesBuilder()), -1));
    }

    @ParameterizedTest
    @MethodSource("sourceArgs")
    public void testReadToByteArrayError(Source source) {
        byte[] data = randomBytes(0);
        assertThrows(IndexOutOfBoundsException.class, () -> source.create(data).readTo(new byte[0], 0, -1));
        assertThrows(IndexOutOfBoundsException.class, () -> source.create(data).readTo(new byte[0], 0, 1));
    }

    @ParameterizedTest
    @MethodSource("bufferErrorArgs")
    public void testReadToByteBufferError(Source source, boolean direct) {
        byte[] data = randomBytes(16);
        ByteBuffer readOnly = direct
            ? ByteBuffer.allocateDirect(1).asReadOnlyBuffer()
            : ByteBuffer.allocate(1).asReadOnlyBuffer();
        assertThrows(IllegalArgumentException.class, () ->
            source.create(data).readTo(ByteBuffer.allocate(1), -1));
        assertThrows(IORuntimeException.class, () -> source.create(data).readTo(readOnly));
        assertThrows(IORuntimeException.class, () -> source.create(data).readTo(readOnly, 1));
    }

    @Test
    public void testLimitedReadAvailableAtEnd() {
        ByteReader reader = ByteReader.from(new byte[]{1}).limited(1);
        assertEquals(1, reader.read(1).data().remaining());
        ByteChunk chunk = reader.readAvailable();
        assertTrue(chunk.end());
        assertFalse(chunk.data().hasRemaining());
    }

    @ParameterizedTest
    @MethodSource("availableArgs")
    public void testReadAvailable(int size, AvailableSource source) {
        byte[] src = randomBytes(size);
        byte[] expected = source.expected(src);
        ByteReader reader = source.create(src);
        assertFalse(reader.readAvailable(0).end());
        assertFalse(reader.readAvailable(0).data().hasRemaining());
        if (source.preKnown()) {
            ByteChunk s = reader.readAvailable();
            assertTrue(s.end());
            assertArrayEquals(expected, BufferKit.copyContent(s.data()));
            assertTrue(reader.readAvailable(1).end());
        } else {
            ByteChunk s0 = reader.readAvailable();
            assertFalse(s0.end());
            assertEquals(0, BufferKit.copyContent(s0.data()).length);
            BytesBuilder builder = new BytesBuilder();
            while (true) {
                ByteChunk s1 = reader.readAvailable();
                builder.append(s1.data());
                ByteChunk s2 = reader.readAvailable(expected.length);
                builder.append(s2.data());
                if (s2.end()) {
                    break;
                }
            }
            assertArrayEquals(expected, builder.toByteArray());
            ByteChunk se = reader.readAvailable(expected.length);
            assertTrue(se.end());
            assertFalse(se.data().hasRemaining());
        }
    }

    @ParameterizedTest
    @MethodSource("availableArgs")
    public void testAvailableToOutputStream(int size, AvailableSource source) {
        byte[] src = randomBytes(size);
        byte[] expected = source.expected(src);
        BytesBuilder builder = new BytesBuilder();
        ByteReader reader = source.create(src);
        assertEquals(source.preKnown() ? expected.length : 0, reader.availableTo(builder));
        while (true) {
            long readSize = reader.availableTo(builder);
            if (readSize < 0) {
                break;
            }
        }
        assertArrayEquals(expected, builder.toByteArray());
    }

    @ParameterizedTest
    @MethodSource("availableArgs")
    public void testAvailableToOutputStreamWithLen(int size, AvailableSource source) {
        byte[] src = randomBytes(size);
        byte[] expected = source.expected(src);
        BytesBuilder builder = new BytesBuilder();
        ByteReader reader = source.create(src);
        long limit = expected.length;
        assertEquals(source.preKnown() ? expected.length : 0, reader.availableTo(builder, limit));
        while (true) {
            long readSize = reader.availableTo(builder, limit);
            if (readSize < 0) {
                break;
            }
        }
        assertArrayEquals(expected, builder.toByteArray());
    }

    @ParameterizedTest
    @MethodSource("availableArgs")
    public void testAvailableToChannel(int size, AvailableSource source) {
        byte[] src = randomBytes(size);
        byte[] expected = source.expected(src);
        BytesBuilder builder = new BytesBuilder();
        WritableByteChannel channel = Channels.newChannel(builder);
        ByteReader reader = source.create(src);
        assertEquals(source.preKnown() ? expected.length : 0, reader.availableTo(channel));
        while (true) {
            long readSize = reader.availableTo(channel);
            if (readSize < 0) {
                break;
            }
        }
        assertArrayEquals(expected, builder.toByteArray());
    }

    @ParameterizedTest
    @MethodSource("availableArgs")
    public void testAvailableToChannelWithLen(int size, AvailableSource source) {
        byte[] src = randomBytes(size);
        byte[] expected = source.expected(src);
        BytesBuilder builder = new BytesBuilder();
        WritableByteChannel channel = Channels.newChannel(builder);
        ByteReader reader = source.create(src);
        long limit = expected.length;
        assertEquals(source.preKnown() ? expected.length : 0, reader.availableTo(channel, limit));
        while (true) {
            long readSize = reader.availableTo(channel, limit);
            if (readSize < 0) {
                break;
            }
        }
        assertArrayEquals(expected, builder.toByteArray());
    }

    @ParameterizedTest
    @MethodSource("availableArgs")
    public void testAvailableToByteArray(int size, AvailableSource source) {
        byte[] src = randomBytes(size);
        byte[] expected = source.expected(src);
        byte[] dst = new byte[expected.length * 2];
        ByteReader reader = source.create(src);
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
    public void testAvailableToByteArrayWithOffset(int size, AvailableSource source) {
        byte[] src = randomBytes(size);
        byte[] expected = source.expected(src);
        byte[] dst = new byte[expected.length * 2];
        ByteReader reader = source.create(src);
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
    public void testAvailableToByteBuffer(int size, AvailableSource source) {
        byte[] src = randomBytes(size);
        byte[] expected = source.expected(src);
        ByteBuffer dst = ByteBuffer.allocate(expected.length * 2);
        ByteReader reader = source.create(src);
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
    public void testAvailableToByteBufferWithLen(int size, AvailableSource source) {
        byte[] src = randomBytes(size);
        byte[] expected = source.expected(src);
        ByteBuffer dst = ByteBuffer.allocate(expected.length * 2);
        ByteReader reader = source.create(src);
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
    public void testAvailableToByteArrayPartialEnd() {
        InputStream src = partialEndInputStream();
        assertEquals(2, ByteReader.from(src).availableTo(new byte[10]));
    }

    @Test
    public void testAvailableToByteBufferPartialEnd() {
        InputStream src = partialEndInputStream();
        ByteBuffer dst = ByteBuffer.allocate(10);
        assertEquals(2, ByteReader.from(src).availableTo(dst));
        dst.flip();
        assertArrayEquals(new byte[]{1, 2}, BufferKit.copyContent(dst));
    }

    private static InputStream partialEndInputStream() {
        return new InputStream() {

            private boolean data = true;

            @Override
            public int read() {
                return -1;
            }

            @Override
            public int available() {
                return 1;
            }

            @Override
            public int read(byte @Nonnull [] b, int off, int len) {
                if (data) {
                    data = false;
                    b[off] = 1;
                    b[off + 1] = 2;
                    return 2;
                }
                return -1;
            }
        };
    }

    @ParameterizedTest
    @MethodSource("readAllArgs")
    public void testReadAll(int size, Source source) {
        byte[] data = randomBytes(size);
        byte[] expected = source.expected(data);
        ByteReader reader = source.create(data);
        ByteBuffer buffer = reader.readAll();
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
        byte[] data = {1, 2, 3, 4, 5, 6};
        ByteReader reader = ByteReader.from(data, 1, 4);
        reader.read(1);
        ByteBuffer buffer = reader.readAll();
        assertNotNull(buffer);
        assertEquals(0, buffer.position());
        assertEquals(3, buffer.limit());
        assertArrayEquals(new byte[]{3, 4, 5}, BufferKit.copyContent(buffer));
        data[2] = 9;
        assertEquals((byte) 9, buffer.get(0));
        assertNull(reader.readAll());
        assertEquals(0, buffer.position());
        assertEquals(3, buffer.limit());

        byte[] limitedData = {1, 2, 3};
        ByteBuffer limitedBuffer = ByteReader.from(limitedData).limited(2).readAll();
        assertNotNull(limitedBuffer);
        assertEquals(0, limitedBuffer.position());
        assertEquals(2, limitedBuffer.limit());
        limitedData[0] = 9;
        assertEquals((byte) 9, limitedBuffer.get(0));
    }

    @Test
    public void testReadAllFromBufferHasIndependentPosition() {
        byte[] data = {1, 2, 3, 4, 5};
        ByteBuffer source = ByteBuffer.wrap(data);
        ByteReader reader = ByteReader.from(source);
        reader.skip(1);
        ByteBuffer buffer = reader.readAll();
        assertNotNull(buffer);
        assertEquals(0, buffer.position());
        assertEquals(4, buffer.limit());
        assertEquals(5, source.position());
        source.position(0);
        assertEquals(0, buffer.position());
        assertEquals(4, buffer.limit());
        source.put(1, (byte) 9);
        assertEquals((byte) 9, buffer.get(0));
    }

    @ParameterizedTest
    @MethodSource("copyingReadAllSourceFactories")
    public void testReadAllDoesNotShareSourceContent(Function<byte[], ByteReader> factory) {
        byte[] data = {1, 2, 3};
        ByteBuffer buffer = factory.apply(data).readAll();
        assertNotNull(buffer);
        assertEquals(0, buffer.position());
        assertEquals(3, buffer.limit());
        data[0] = 9;
        assertEquals((byte) 1, buffer.get(0));
    }

    @Test
    public void testReadAvailableWithoutLenSharing() {
        byte[] data = {1, 2, 3};
        ByteChunk chunk = ByteReader.from(data).readAvailable();
        data[0] = 9;
        assertEquals((byte) 9, chunk.data().get(chunk.data().position()));

        byte[] limitedData = {1, 2, 3};
        ByteChunk limitedChunk = ByteReader.from(limitedData).limited(limitedData.length).readAvailable();
        limitedData[0] = 9;
        assertEquals((byte) 9, limitedChunk.data().get(limitedChunk.data().position()));
    }

    @Test
    public void testReadAndAvailableToDoNotFlushDestination() {
        boolean[] flushed = {false};
        ByteArrayOutputStream out = new ByteArrayOutputStream() {
            @Override
            public void flush() {
                flushed[0] = true;
            }
        };
        ByteReader.from(new byte[]{1, 2}).readTo(out);
        assertFalse(flushed[0]);
        ByteReader.from(new byte[]{1, 2}).availableTo(out);
        assertFalse(flushed[0]);
    }

    private static Stream<Function<byte[], ByteReader>> copyingReadAllSourceFactories() {
        return Stream.of(
            data -> ByteReader.from(new ByteArrayInputStream(data)),
            data -> ByteReader.from(Channels.newChannel(new ByteArrayInputStream(data))),
            data -> ByteReader.from(new ByteArrayInputStream(data)).limited(data.length),
            data -> ByteReader.from(Channels.newChannel(new ByteArrayInputStream(data))).limited(data.length)
        );
    }

    @ParameterizedTest
    @MethodSource("shareArgs")
    public void testShareBytes(ShareKind kind, boolean limited) {
        int dataSize = 1024;
        int limit = limited ? dataSize / 2 : dataSize;
        byte[] data = randomBytes(dataSize);
        ShareSetup setup = kind.create(data, limited, limit);
        ByteChunk segment = setup.reader.read(setup.expected.remaining() * 2);
        ByteBuffer readBuf = segment.data();
        assertEquals(setup.expected, readBuf);
        assertTrue(segment.end());
        if (kind.sharedReaderToData) {
            int readPos = readBuf.position();
            for (int i = 0; i < readBuf.remaining(); i++) {
                readBuf.put(readPos + i, (byte) (readBuf.get(readPos + i) + 1));
            }
            assertEquals(readBuf, setup.expected);
        }
        if (kind.sharedDataToReader) {
            int dataPos = setup.expected.position();
            for (int i = 0; i < setup.expected.remaining(); i++) {
                setup.expected.put(dataPos + i, (byte) (setup.expected.get(dataPos + i) + 100));
            }
            assertEquals(setup.expected, readBuf);
        }
    }

    @ParameterizedTest
    @MethodSource("shareArgs")
    public void testShareBytesOnReadAvailable(ShareKind kind, boolean limited) {
        int dataSize = 1024;
        int limit = limited ? dataSize / 2 : dataSize;
        byte[] data = randomBytes(dataSize);
        ShareSetup setup = kind.create(data, limited, limit);
        ByteChunk segment = setup.reader.readAvailable(setup.expected.remaining() * 2);
        ByteBuffer readBuf = segment.data();
        assertEquals(setup.expected, readBuf);
        if (kind.sharedReaderToData) {
            int readPos = readBuf.position();
            for (int i = 0; i < readBuf.remaining(); i++) {
                readBuf.put(readPos + i, (byte) (readBuf.get(readPos + i) + 1));
            }
            assertEquals(readBuf, setup.expected);
        }
        if (kind.sharedDataToReader) {
            int dataPos = setup.expected.position();
            for (int i = 0; i < setup.expected.remaining(); i++) {
                setup.expected.put(dataPos + i, (byte) (setup.expected.get(dataPos + i) + 100));
            }
            assertEquals(setup.expected, readBuf);
        }
    }

    @Test
    public void testByteChunkSharesArray() {
        byte[] bytes = randomBytes(64);
        ByteChunk segment = ByteReader.from(bytes).read(bytes.length * 2);
        assertSame(bytes, segment.data().array());
        assertTrue(segment.end());
        ByteChunk segmentCopy = segment.clone();
        assertEquals(ByteBuffer.wrap(bytes), segmentCopy.data());
        assertTrue(segmentCopy.end());
        assertNotSame(bytes, segmentCopy.data().array());
        assertArrayEquals(bytes, segment.copyArray());
        assertNotSame(bytes, segment.copyArray());
        assertSame(bytes, segment.array());
    }

    @Test
    public void testByteChunkReadArray() {
        byte[] bytes = randomBytes(64);
        ByteChunk segment = ByteReader.from(bytes).read(bytes.length * 2);
        assertArrayEquals(bytes, segment.readArray());
        assertSame(bytes, segment.array());
    }

    @Test
    public void testByteChunkEquality() {
        byte[] bytes = randomBytes(64);
        ByteChunk segment = ByteReader.from(bytes).read(bytes.length * 2);
        assertEquals(segment, ByteChunk.of(ByteBuffer.wrap(bytes.clone()), segment.end()));
        assertEquals(
            ByteChunk.of(ByteBuffer.wrap(bytes.clone()), segment.end()).hashCode(),
            segment.hashCode()
        );
        assertNotEquals(segment, ByteChunk.of(ByteBuffer.wrap(bytes.clone()), !segment.end()));
        assertEquals(segment, segment);
        assertNotEquals(segment, ByteChunk.of(ByteBuffer.wrap(new byte[0]), segment.end()));
        assertFalse(ByteChunk.empty(false).equals(ByteChunk.empty(true)));
        assertFalse(segment.equals(""));
    }

    @Test
    public void testByteChunkEmptyAndDirect() {
        assertArrayEquals(new byte[0], ByteChunk.empty(false).readArray());
        assertArrayEquals(new byte[0], ByteChunk.empty(false).array());
        assertNull(ByteChunk.of(ByteBuffer.allocateDirect(1), false).array());
    }

    @ParameterizedTest
    @MethodSource("asInputStreamArgs")
    public void testAsInputStream(int size, AsInputStreamSource source) throws Exception {
        byte[] data = randomBytes(size);
        IOImplsTest.testInputStream(
            source.create(data).asInputStream(),
            source.expected(data),
            source.available,
            source.close,
            source.resetFirst
        );
    }

    @ParameterizedTest
    @MethodSource("asInputStreamArgs")
    public void testAsInputStreamSharesPosition(int size, AsInputStreamSource source) throws Exception {
        byte[] data = randomBytes(size);
        byte[] expected = source.expected(data);
        BytesBuilder builder = new BytesBuilder(size);
        ByteReader reader = source.createForShare(data);
        InputStream asIn = reader.asInputStream();
        reader.readTo(builder, 1);
        IOKit.readTo(asIn, builder);
        assertArrayEquals(expected, builder.toByteArray());
    }

    @ParameterizedTest
    @MethodSource("availableTestArgs")
    public void testAvailable(int size, Source source) {
        byte[] data = randomBytes(size);
        ByteReader reader = source.create(data);
        assertEquals(source.available(data), reader.available());
        reader.readAll();
        assertEquals(0, reader.available());
    }

    @ParameterizedTest
    @MethodSource("errorReaders")
    public void testMarkResetCloseErrors(Supplier<ByteReader> source) {
        assertThrows(IORuntimeException.class, () -> source.get().mark());
        assertThrows(IORuntimeException.class, () -> source.get().reset());
        assertThrows(IORuntimeException.class, () -> source.get().close());
    }

    @Test
    public void testResetWithoutMark() {
        assertThrows(IORuntimeException.class, () -> ByteReader.from(ByteBuffer.allocate(1)).reset());
    }

    @Test
    public void testAvailableError() {
        assertThrows(IORuntimeException.class, () -> ByteReader.from(errorInputStream()).available());
    }

    @ParameterizedTest
    @MethodSource("asInputStreamErrorCalls")
    public void testAsInputStreamErrors(Executable call) throws Throwable {
        assertThrows(IOException.class, call);
    }

    private enum Source {
        STREAM(false) {
            @Override
            ByteReader create(byte[] data) {
                return ByteReader.from(new ByteArrayInputStream(data));
            }
        },
        SCRIPTED_STREAM(false) {
            @Override
            ByteReader create(byte[] data) {
                return ByteReader.from(new ScriptedInputStream(data).maxReadSize(1));
            }
        },
        CHANNEL(false) {
            @Override
            ByteReader create(byte[] data) {
                return ByteReader.from(Channels.newChannel(new ByteArrayInputStream(data)));
            }
        },
        SCRIPTED_CHANNEL(false) {
            @Override
            ByteReader create(byte[] data) {
                return ByteReader.from(
                    Channels.newChannel(new ScriptedInputStream(data).maxReadSize(1))
                );
            }
        },
        ARRAY(true) {
            @Override
            ByteReader create(byte[] data) {
                return ByteReader.from(data);
            }
        },
        ARRAY_OFFSET(true) {
            @Override
            ByteReader create(byte[] data) {
                byte[] padded = new byte[data.length + 66];
                System.arraycopy(data, 0, padded, 33, data.length);
                return ByteReader.from(padded, 33, data.length);
            }
        },
        BUFFER(true) {
            @Override
            ByteReader create(byte[] data) {
                return ByteReader.from(ByteBuffer.wrap(data));
            }
        },
        DIRECT_BUFFER(true) {
            @Override
            ByteReader create(byte[] data) {
                return ByteReader.from(BufferKit.copyDirect(data));
            }
        },
        LIMITED_EXACT(true) {
            @Override
            ByteReader create(byte[] data) {
                return ByteReader.from(data).limited(data.length);
            }
        },
        LIMITED_LARGER(true) {
            @Override
            ByteReader create(byte[] data) {
                return ByteReader.from(data).limited(data.length + 5);
            }
        },
        LIMITED_STREAM_LARGER(false) {
            @Override
            ByteReader create(byte[] data) {
                return ByteReader.from(new ByteArrayInputStream(data)).limited(data.length + 5);
            }
        },
        LIMITED_CHANNEL(true) {
            @Override
            ByteReader create(byte[] data) {
                return ByteReader.from(Channels.newChannel(new ByteArrayInputStream(data)))
                    .limited(data.length);
            }
        },
        LIMITED_SMALLER(true) {
            @Override
            ByteReader create(byte[] data) {
                return ByteReader.from(data).limited(expected(data).length);
            }
        };

        private final boolean preKnown;

        Source(boolean preKnown) {
            this.preKnown = preKnown;
        }

        abstract ByteReader create(byte[] data);

        boolean preKnown() {
            return preKnown;
        }

        byte[] expected(byte[] data) {
            if (this == LIMITED_SMALLER) {
                return Arrays.copyOf(data, Math.max(0, data.length - 5));
            }
            return data;
        }

        int available(byte[] data) {
            if (this == CHANNEL || this == SCRIPTED_CHANNEL || this == LIMITED_CHANNEL) {
                return 0;
            }
            return expected(data).length;
        }
    }

    private enum AvailableSource {
        ZERO_STREAM(false) {
            @Override
            ByteReader create(byte[] src) {
                return ByteReader.from(new ZeroAwareInputStream(src));
            }
        },
        ZERO_CHANNEL(false) {
            @Override
            ByteReader create(byte[] src) {
                return ByteReader.from(new ZeroAwareChannel(src));
            }
        },
        ARRAY(true) {
            @Override
            ByteReader create(byte[] src) {
                return ByteReader.from(src);
            }
        },
        BUFFER(true) {
            @Override
            ByteReader create(byte[] src) {
                return ByteReader.from(ByteBuffer.wrap(src));
            }
        },
        LIMITED_ZERO_STREAM_EXACT(false) {
            @Override
            ByteReader create(byte[] src) {
                return ByteReader.from(new ZeroAwareInputStream(src)).limited(src.length);
            }
        },
        LIMITED_ZERO_STREAM_LARGER(false) {
            @Override
            ByteReader create(byte[] src) {
                return ByteReader.from(new ZeroAwareInputStream(src)).limited(src.length + 1);
            }
        },
        LIMITED_ZERO_STREAM_SMALLER(false) {
            @Override
            ByteReader create(byte[] src) {
                return ByteReader.from(new ZeroAwareInputStream(src)).limited(src.length - 1);
            }
        },
        LIMITED_ARRAY_EXACT(true) {
            @Override
            ByteReader create(byte[] src) {
                return ByteReader.from(src).limited(src.length);
            }
        },
        LIMITED_ARRAY_LARGER(true) {
            @Override
            ByteReader create(byte[] src) {
                return ByteReader.from(src).limited(src.length + 1);
            }
        },
        LIMITED_ARRAY_SMALLER(true) {
            @Override
            ByteReader create(byte[] src) {
                return ByteReader.from(src).limited(src.length - 1);
            }
        };

        private final boolean preKnown;

        AvailableSource(boolean preKnown) {
            this.preKnown = preKnown;
        }

        abstract ByteReader create(byte[] src);

        boolean preKnown() {
            return preKnown;
        }

        byte[] expected(byte[] src) {
            if (this == LIMITED_ZERO_STREAM_SMALLER || this == LIMITED_ARRAY_SMALLER) {
                return Arrays.copyOf(src, src.length - 1);
            }
            return src;
        }
    }

    private enum ShareKind {
        STREAM(false, false) {
            @Override
            ShareSetup create(byte[] data, boolean limited, int limit) {
                ByteReader reader = ByteReader.from(new ByteArrayInputStream(data));
                if (limited) {
                    reader = reader.limited(limit);
                }
                return new ShareSetup(reader, ByteBuffer.wrap(data, 0, limit));
            }
        },
        ARRAY(true, true) {
            @Override
            ShareSetup create(byte[] data, boolean limited, int limit) {
                ByteReader reader = ByteReader.from(data);
                if (limited) {
                    reader = reader.limited(limit);
                }
                return new ShareSetup(reader, ByteBuffer.wrap(data, 0, limit));
            }
        },
        ARRAY_OFFSET(true, true) {
            @Override
            ShareSetup create(byte[] data, boolean limited, int limit) {
                byte[] padded = new byte[data.length + 66];
                System.arraycopy(data, 0, padded, 33, data.length);
                ByteReader reader = ByteReader.from(padded, 33, data.length);
                if (limited) {
                    reader = reader.limited(limit);
                }
                return new ShareSetup(reader, ByteBuffer.wrap(padded, 33, limit));
            }
        },
        BUFFER(true, true) {
            @Override
            ShareSetup create(byte[] data, boolean limited, int limit) {
                ByteReader reader = ByteReader.from(ByteBuffer.wrap(data));
                if (limited) {
                    reader = reader.limited(limit);
                }
                return new ShareSetup(reader, ByteBuffer.wrap(data, 0, limit));
            }
        },
        DIRECT_BUFFER(true, true) {
            @Override
            ShareSetup create(byte[] data, boolean limited, int limit) {
                ByteBuffer direct = BufferKit.copyDirect(data);
                ByteReader reader = ByteReader.from(direct);
                if (limited) {
                    reader = reader.limited(limit);
                }
                ByteBuffer expected = limited ? BufferKit.slice(direct, limit) : direct.slice();
                return new ShareSetup(reader, expected);
            }
        };

        private final boolean sharedReaderToData;
        private final boolean sharedDataToReader;

        ShareKind(boolean sharedReaderToData, boolean sharedDataToReader) {
            this.sharedReaderToData = sharedReaderToData;
            this.sharedDataToReader = sharedDataToReader;
        }

        abstract ShareSetup create(byte[] data, boolean limited, int limit);
    }

    private static final class ShareSetup {

        private final ByteReader reader;
        private final ByteBuffer expected;

        private ShareSetup(ByteReader reader, ByteBuffer expected) {
            this.reader = reader;
            this.expected = expected;
        }
    }

    private enum AsInputStreamSource {
        STREAM(true, true, false) {
            @Override
            ByteReader create(byte[] data) throws Exception {
                return ByteReader.from(IOKit.wrapInputStream(new FakeFile(data), 0));
            }

            @Override
            ByteReader createForShare(byte[] data) {
                return ByteReader.from(new ByteArrayInputStream(data));
            }
        },
        CHANNEL(false, false, false) {
            @Override
            ByteReader create(byte[] data) throws Exception {
                return ByteReader.from(
                    Channels.newChannel(IOKit.wrapInputStream(new FakeFile(data), 0))
                );
            }

            @Override
            ByteReader createForShare(byte[] data) {
                return ByteReader.from(Channels.newChannel(new ByteArrayInputStream(data)));
            }
        },
        ARRAY(true, false, true) {
            @Override
            ByteReader create(byte[] data) {
                return ByteReader.from(data);
            }
        },
        BUFFER(true, false, false) {
            @Override
            ByteReader create(byte[] data) {
                return ByteReader.from(ByteBuffer.wrap(data));
            }
        },
        LIMITED_EXACT(false, false, true) {
            @Override
            ByteReader create(byte[] data) {
                return ByteReader.from(data).limited(data.length);
            }
        },
        LIMITED_SMALLER(false, false, true) {
            @Override
            ByteReader create(byte[] data) {
                return ByteReader.from(data).limited(data.length - 5);
            }
        },
        LIMITED_LARGER(false, false, true) {
            @Override
            ByteReader create(byte[] data) {
                return ByteReader.from(data).limited(data.length + 5);
            }
        };

        private final boolean available;
        private final boolean close;
        private final boolean resetFirst;

        AsInputStreamSource(boolean available, boolean close, boolean resetFirst) {
            this.available = available;
            this.close = close;
            this.resetFirst = resetFirst;
        }

        abstract ByteReader create(byte[] data) throws Exception;

        ByteReader createForShare(byte[] data) throws Exception {
            return create(data);
        }

        byte[] expected(byte[] data) {
            if (this == LIMITED_SMALLER) {
                return Arrays.copyOf(data, data.length - 5);
            }
            return data;
        }
    }

    private static final class ZeroAwareInputStream extends InputStream {

        private final byte[] data;
        private int pos = 0;
        private boolean zero = true;

        private ZeroAwareInputStream(byte[] data) {
            this.data = data;
        }

        @Override
        public int available() {
            if (pos >= data.length) {
                return 0;
            }
            return zero ? 0 : 1;
        }

        @Override
        public int read() {
            return pos < data.length ? data[pos++] & 0xFF : -1;
        }

        @Override
        public int read(byte @Nonnull [] b, int off, int len) {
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
    }

    private static final class ZeroAwareChannel implements ReadableByteChannel {

        private final byte[] data;
        private int pos = 0;
        private boolean zero = true;

        private ZeroAwareChannel(byte[] data) {
            this.data = data;
        }

        @Override
        public int read(ByteBuffer dst) {
            if (pos >= data.length) {
                return -1;
            }
            if (zero) {
                zero = false;
                return 0;
            }
            zero = true;
            dst.put(data[pos++]);
            return 1;
        }

        @Override
        public boolean isOpen() {
            return false;
        }

        @Override
        public void close() {
        }
    }

    private static final class ZeroInStream extends InputStream {

        @Override
        public int available() {
            return 0;
        }

        @Override
        public int read() {
            return -1;
        }

        @Override
        public int read(byte @Nonnull [] b, int off, int len) {
            return 0;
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

    private static Stream<Arguments> channelReadToArgs() {
        return readToArgs().flatMap(args -> {
            Object[] values = args.get();
            return Stream.of(
                Arguments.of(values[0], values[1], values[2], false),
                Arguments.of(values[0], values[1], values[2], true)
            );
        });
    }

    private static Stream<Arguments> bufferArgs() {
        return channelReadToArgs();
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

    private static Stream<Arguments> asInputStreamArgs() {
        return Stream.of(128, IOKit.bufferSize(), IOKit.bufferSize() + 1).flatMap(size ->
            Stream.of(AsInputStreamSource.values()).map(source -> Arguments.of(size, source))
        );
    }

    private static Stream<Supplier<ByteReader>> errorReaders() {
        return Stream.of(
            (Supplier<ByteReader>) () -> ByteReader.from(errorInputStream()),
            (Supplier<ByteReader>) () -> ByteReader.from(Channels.newChannel(errorInputStream()))
        );
    }

    private static Stream<Executable> asInputStreamErrorCalls() {
        return Stream.of(
            () -> ByteReader.from(ByteBuffer.allocate(1)).limited(1).asInputStream().reset(),
            () -> ByteReader.from(errorInputStream()).limited(1).asInputStream().skip(1),
            () -> ByteReader.from(errorInputStream()).limited(1).asInputStream().close(),
            () -> ByteReader.from(errorInputStream()).limited(1).asInputStream().read(),
            () -> ByteReader.from(errorInputStream()).limited(1).asInputStream().read(new byte[2])
        );
    }

    private static Stream<Executable> availableToStopsAtLengthCalls() {
        return Stream.of(
            () -> {
                BytesBuilder out = new BytesBuilder();
                assertEquals(4, ByteReader.from(new byte[16]).availableTo(out, 4));
                assertEquals(4, out.length());
            },
            () -> {
                BytesBuilder out = new BytesBuilder();
                assertEquals(4, ByteReader.from(new byte[16]).availableTo(Channels.newChannel(out), 4));
                assertEquals(4, out.length());
            },
            () -> assertEquals(4, ByteReader.from(new byte[16]).availableTo(new byte[4])),
            () -> assertEquals(4, ByteReader.from(new byte[16]).availableTo(new byte[4], 0, 4)),
            () -> {
                ByteBuffer buf = ByteBuffer.allocate(4);
                assertEquals(4, ByteReader.from(new byte[16]).availableTo(buf));
                assertEquals(4, buf.position());
            },
            () -> {
                ByteBuffer buf = ByteBuffer.allocate(4);
                assertEquals(4, ByteReader.from(new byte[16]).availableTo(buf, 4));
                assertEquals(4, buf.position());
            }
        );
    }

    private static Stream<Executable> zeroAvailableToCalls() {
        return Stream.of(
            () -> assertEquals(0, noAvailableReader().availableTo(IOKit.nullOutputStream())),
            () -> assertEquals(0, noAvailableReader().availableTo(IOKit.nullOutputStream(), 100)),
            () -> assertEquals(0, noAvailableReader().availableTo(
                Channels.newChannel(IOKit.nullOutputStream()))),
            () -> assertEquals(0, noAvailableReader().availableTo(
                Channels.newChannel(IOKit.nullOutputStream()), 100)),
            () -> assertEquals(0, noAvailableReader().availableTo(new byte[1])),
            () -> assertEquals(0, noAvailableReader().availableTo(new byte[1], 0, 1)),
            () -> assertEquals(0, noAvailableReader().availableTo(ByteBuffer.allocate(1))),
            () -> assertEquals(0, noAvailableReader().availableTo(ByteBuffer.allocate(1), 1))
        );
    }

    private static Stream<Executable> availableToAtEndCalls() {
        return Stream.of(
            () -> assertEquals(-1, exhaustedLimitedReader().availableTo(IOKit.nullOutputStream())),
            () -> assertEquals(-1, exhaustedLimitedReader().availableTo(IOKit.nullOutputStream(), 1)),
            () -> assertEquals(-1, exhaustedLimitedReader().availableTo(
                Channels.newChannel(IOKit.nullOutputStream()))),
            () -> assertEquals(-1, exhaustedLimitedReader().availableTo(
                Channels.newChannel(IOKit.nullOutputStream()), 1)),
            () -> assertEquals(-1, exhaustedLimitedReader().availableTo(new byte[1])),
            () -> assertEquals(-1, exhaustedLimitedReader().availableTo(new byte[1], 0, 1)),
            () -> assertEquals(-1, exhaustedLimitedReader().availableTo(ByteBuffer.allocate(1))),
            () -> assertEquals(-1, exhaustedLimitedReader().availableTo(ByteBuffer.allocate(1), 1))
        );
    }

    private static Stream<Executable> availableToZeroLengthCalls() {
        return Stream.of(
            () -> assertEquals(0, exhaustedLimitedReader().availableTo(IOKit.nullOutputStream(), 0)),
            () -> assertEquals(0, exhaustedLimitedReader().availableTo(
                Channels.newChannel(IOKit.nullOutputStream()), 0)),
            () -> assertEquals(0, exhaustedLimitedReader().availableTo(new byte[0])),
            () -> assertEquals(0, exhaustedLimitedReader().availableTo(new byte[1], 0, 0)),
            () -> assertEquals(0, exhaustedLimitedReader().availableTo(ByteBuffer.allocate(0))),
            () -> assertEquals(0, exhaustedLimitedReader().availableTo(ByteBuffer.allocate(0), 1)),
            () -> assertEquals(0, exhaustedLimitedReader().availableTo(ByteBuffer.allocate(1), 0))
        );
    }

    private static Stream<Executable> availableToReadOnlyBufferCalls() {
        return Stream.of(
            () -> assertThrows(IORuntimeException.class, () ->
                ByteReader.from(new byte[16]).availableTo(ByteBuffer.allocate(1).asReadOnlyBuffer())),
            () -> assertThrows(IORuntimeException.class, () ->
                ByteReader.from(new byte[16]).availableTo(ByteBuffer.allocate(1).asReadOnlyBuffer(), 1))
        );
    }

    private static ScriptedInputStream errorInputStream() {
        ScriptedInputStream in = new ScriptedInputStream(new byte[0]);
        in.nextOp(ScriptedOp.ioException(), 99);
        return in;
    }

    private static ByteReader exhaustedLimitedReader() {
        ByteReader reader = ByteReader.from(new byte[10]).limited(1);
        reader.skip(1);
        return reader;
    }

    private static ByteReader noAvailableReader() {
        return ByteReader.from(new ZeroInStream()).limited(11);
    }

    private static int minSize(int totalSize, int readSize, int remaining) {
        return Math.min(remaining, Math.min(totalSize, readSize));
    }
}
