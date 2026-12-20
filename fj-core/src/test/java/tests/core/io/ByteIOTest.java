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
import org.junit.jupiter.params.provider.ValueSource;
import space.sunqian.annotation.Nonnull;
import space.sunqian.fj.base.bytes.BytesBuilder;
import space.sunqian.fj.io.BufferKit;
import space.sunqian.fj.io.ByteIO;
import space.sunqian.fj.io.IOKit;
import space.sunqian.fj.io.IORuntimeException;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.channels.Channels;
import java.nio.channels.ReadableByteChannel;
import java.nio.channels.WritableByteChannel;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

import static internal.test.FjTester.randomBytes;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class ByteIOTest {

    private static final int BUFFER_SIZE = IOKit.bufferSize();

    @ParameterizedTest
    @MethodSource("readAllArgs")
    public void testReadStreamAll(ByteIO io, int totalSize, boolean scripted) {
        byte[] data = randomBytes(totalSize);
        assertArrayEquals(data, io.read(input(data, scripted)));
    }

    @ParameterizedTest
    @MethodSource("readLenArgs")
    public void testReadStreamLen(ByteIO io, int totalSize, int readSize, boolean scripted) {
        byte[] data = randomBytes(totalSize);
        assertArrayEquals(expectedData(data, totalSize, readSize), io.read(input(data, scripted), readSize));
    }

    @ParameterizedTest
    @MethodSource("readAllArgs")
    public void testReadChannelAll(ByteIO io, int totalSize, boolean scripted) {
        byte[] data = randomBytes(totalSize);
        assertEquals(ByteBuffer.wrap(data), io.read(inputChannel(data, scripted)));
    }

    @ParameterizedTest
    @MethodSource("readLenArgs")
    public void testReadChannelLen(ByteIO io, int totalSize, int readSize, boolean scripted) {
        byte[] data = randomBytes(totalSize);
        assertEquals(
            ByteBuffer.wrap(expectedData(data, totalSize, readSize)),
            io.read(inputChannel(data, scripted), readSize)
        );
    }

    @Test
    public void testReadEmptyStream() {
        assertNull(IOKit.read(new ByteArrayInputStream(new byte[0])));
        assertNull(IOKit.read(new ByteArrayInputStream(new byte[0]), 66));
    }

    @Test
    public void testReadEmptyChannel() {
        assertNull(IOKit.read(Channels.newChannel(new ByteArrayInputStream(new byte[0]))));
        assertNull(IOKit.read(Channels.newChannel(new ByteArrayInputStream(new byte[0])), 66));
    }

    @Test
    public void testReadStreamWithZeroAvailable() {
        byte[] data = randomBytes(16);
        assertArrayEquals(data, ByteIO.of(4).read(new AvailableInputStream(data)));
    }

    @ParameterizedTest
    @MethodSource("readIoErrorArgs")
    public void testReadIoError(Executable executable) {
        assertThrows(IORuntimeException.class, executable);
    }

    @ParameterizedTest
    @MethodSource("readInvalidLengthArgs")
    public void testReadInvalidLength(Executable executable) {
        assertThrows(IllegalArgumentException.class, executable);
    }

    @ParameterizedTest
    @MethodSource("streamToStreamAllArgs")
    public void testReadToStreamToStreamAll(ByteIO io, int totalSize, boolean scripted) {
        byte[] data = randomBytes(totalSize);
        BytesBuilder builder = new BytesBuilder();
        assertEquals(totalSize, io.readTo(input(data, scripted), builder));
        assertArrayEquals(data, builder.toByteArray());
    }

    @ParameterizedTest
    @MethodSource("streamToStreamLenArgs")
    public void testReadToStreamToStreamLen(ByteIO io, int totalSize, int readSize, boolean scripted) {
        byte[] data = randomBytes(totalSize);
        BytesBuilder builder = new BytesBuilder();
        assertEquals(actualReadSize(totalSize, readSize), io.readTo(input(data, scripted), builder, readSize));
        assertArrayEquals(expectedData(data, totalSize, readSize), builder.toByteArray());
    }

    @ParameterizedTest
    @MethodSource("streamToChannelAllArgs")
    public void testReadToStreamToChannelAll(
        ByteIO io, int totalSize, boolean scripted, boolean shortOut
    ) {
        byte[] data = randomBytes(totalSize);
        Sink sink = new Sink(shortOut);
        assertEquals(totalSize, io.readTo(input(data, scripted), sink.channel));
        assertArrayEquals(data, sink.bytes());
    }

    @ParameterizedTest
    @MethodSource("streamToChannelLenArgs")
    public void testReadToStreamToChannelLen(
        ByteIO io, int totalSize, int readSize, boolean scripted, boolean shortOut
    ) {
        byte[] data = randomBytes(totalSize);
        Sink sink = new Sink(shortOut);
        assertEquals(actualReadSize(totalSize, readSize), io.readTo(input(data, scripted), sink.channel, readSize));
        assertArrayEquals(expectedData(data, totalSize, readSize), sink.bytes());
    }

    @ParameterizedTest
    @MethodSource("readToAllArgs")
    public void testReadToStreamToArrayAll(ByteIO io, int totalSize) {
        byte[] data = randomBytes(totalSize);
        byte[] dst = new byte[data.length];
        assertEquals(totalSize, io.readTo(input(data, false), dst));
        assertArrayEquals(data, dst);
    }

    @ParameterizedTest
    @MethodSource("readToLenArgs")
    public void testReadToStreamToArrayLen(ByteIO io, int totalSize, int readSize) {
        byte[] data = randomBytes(totalSize);
        if (readSize >= 0 && readSize <= totalSize) {
            byte[] dst = new byte[data.length];
            assertEquals(readSize, io.readTo(input(data, false), dst, 0, readSize));
            assertArrayEquals(Arrays.copyOf(data, readSize), Arrays.copyOf(dst, readSize));
            if (readSize <= totalSize - 1) {
                dst = new byte[data.length];
                assertEquals(readSize, io.readTo(input(data, false), dst, 1, readSize));
                assertArrayEquals(Arrays.copyOf(data, readSize), Arrays.copyOfRange(dst, 1, 1 + readSize));
            }
        }
        if (readSize > totalSize) {
            byte[] dst = new byte[readSize];
            assertEquals(totalSize, io.readTo(input(data, false), dst, 0, readSize));
            assertArrayEquals(data, Arrays.copyOf(dst, totalSize));
            dst = new byte[readSize + 1];
            assertEquals(totalSize, io.readTo(input(data, false), dst, 1, readSize));
            assertArrayEquals(data, Arrays.copyOfRange(dst, 1, 1 + totalSize));
        }
    }

    @ParameterizedTest
    @MethodSource("readToAllArgs")
    public void testReadToStreamToHeapBufferAll(ByteIO io, int totalSize) {
        byte[] data = randomBytes(totalSize);
        ByteBuffer dst = ByteBuffer.allocate(data.length);
        assertEquals(totalSize, io.readTo(input(data, false), dst));
        assertEquals(ByteBuffer.wrap(data), dst.flip());
    }

    @ParameterizedTest
    @MethodSource("readToLenArgs")
    public void testReadToStreamToHeapBufferLen(ByteIO io, int totalSize, int readSize) {
        byte[] data = randomBytes(totalSize);
        ByteBuffer dst = ByteBuffer.allocate(data.length);
        assertEquals(actualReadSize(totalSize, readSize), io.readTo(input(data, false), dst, readSize));
        assertEquals(ByteBuffer.wrap(expectedData(data, totalSize, readSize)), dst.flip());
    }

    @ParameterizedTest
    @MethodSource("readToAllArgs")
    public void testReadToStreamToDirectBufferAll(ByteIO io, int totalSize) {
        byte[] data = randomBytes(totalSize);
        ByteBuffer dst = ByteBuffer.allocateDirect(data.length);
        assertEquals(totalSize, io.readTo(input(data, false), dst));
        assertEquals(ByteBuffer.wrap(data), dst.flip());
    }

    @ParameterizedTest
    @MethodSource("readToLenArgs")
    public void testReadToStreamToDirectBufferLen(ByteIO io, int totalSize, int readSize) {
        byte[] data = randomBytes(totalSize);
        ByteBuffer dst = ByteBuffer.allocateDirect(data.length);
        assertEquals(actualReadSize(totalSize, readSize), io.readTo(input(data, false), dst, readSize));
        assertEquals(ByteBuffer.wrap(expectedData(data, totalSize, readSize)), dst.flip());
    }

    @ParameterizedTest
    @MethodSource("channelToChannelAllArgs")
    public void testReadToChannelToChannelAll(
        ByteIO io, int totalSize, boolean scriptedIn, boolean shortOut
    ) {
        byte[] data = randomBytes(totalSize);
        Sink sink = new Sink(shortOut);
        assertEquals(totalSize, io.readTo(inputChannel(data, scriptedIn), sink.channel));
        assertArrayEquals(data, sink.bytes());
    }

    @ParameterizedTest
    @MethodSource("channelToChannelLenArgs")
    public void testReadToChannelToChannelLen(
        ByteIO io, int totalSize, int readSize, boolean scriptedIn, boolean shortOut
    ) {
        byte[] data = randomBytes(totalSize);
        Sink sink = new Sink(shortOut);
        assertEquals(
            actualReadSize(totalSize, readSize),
            io.readTo(inputChannel(data, scriptedIn), sink.channel, readSize)
        );
        assertArrayEquals(expectedData(data, totalSize, readSize), sink.bytes());
    }

    @ParameterizedTest
    @MethodSource("readToAllArgs")
    public void testReadToChannelToStreamAll(ByteIO io, int totalSize) {
        byte[] data = randomBytes(totalSize);
        BytesBuilder builder = new BytesBuilder();
        assertEquals(totalSize, io.readTo(inputChannel(data, false), builder));
        assertArrayEquals(data, builder.toByteArray());
    }

    @ParameterizedTest
    @MethodSource("readToLenArgs")
    public void testReadToChannelToStreamLen(ByteIO io, int totalSize, int readSize) {
        byte[] data = randomBytes(totalSize);
        BytesBuilder builder = new BytesBuilder();
        assertEquals(actualReadSize(totalSize, readSize), io.readTo(inputChannel(data, false), builder, readSize));
        assertArrayEquals(expectedData(data, totalSize, readSize), builder.toByteArray());
    }

    @ParameterizedTest
    @MethodSource("readToAllArgs")
    public void testReadToChannelToArrayAll(ByteIO io, int totalSize) {
        byte[] data = randomBytes(totalSize);
        byte[] dst = new byte[data.length];
        assertEquals(totalSize, io.readTo(inputChannel(data, false), dst));
        assertArrayEquals(data, dst);
    }

    @ParameterizedTest
    @MethodSource("readToLenArgs")
    public void testReadToChannelToArrayLen(ByteIO io, int totalSize, int readSize) {
        byte[] data = randomBytes(totalSize);
        if (readSize >= 0 && readSize <= totalSize) {
            byte[] dst = new byte[data.length];
            assertEquals(readSize, io.readTo(inputChannel(data, false), dst, 0, readSize));
            assertArrayEquals(Arrays.copyOf(data, readSize), Arrays.copyOf(dst, readSize));
            if (readSize <= totalSize - 1) {
                dst = new byte[data.length];
                assertEquals(readSize, io.readTo(inputChannel(data, false), dst, 1, readSize));
                assertArrayEquals(Arrays.copyOf(data, readSize), Arrays.copyOfRange(dst, 1, 1 + readSize));
            }
        }
        if (readSize > totalSize) {
            byte[] dst = new byte[readSize];
            assertEquals(totalSize, io.readTo(inputChannel(data, false), dst, 0, readSize));
            assertArrayEquals(data, Arrays.copyOf(dst, totalSize));
            dst = new byte[readSize + 1];
            assertEquals(totalSize, io.readTo(inputChannel(data, false), dst, 1, readSize));
            assertArrayEquals(data, Arrays.copyOfRange(dst, 1, 1 + totalSize));
        }
    }

    @ParameterizedTest
    @MethodSource("readToAllArgs")
    public void testReadToChannelToHeapBufferAll(ByteIO io, int totalSize) {
        byte[] data = randomBytes(totalSize);
        ByteBuffer dst = ByteBuffer.allocate(data.length);
        assertEquals(totalSize, io.readTo(inputChannel(data, false), dst));
        assertEquals(ByteBuffer.wrap(data), dst.flip());
    }

    @ParameterizedTest
    @MethodSource("readToLenArgs")
    public void testReadToChannelToHeapBufferLen(ByteIO io, int totalSize, int readSize) {
        byte[] data = randomBytes(totalSize);
        ByteBuffer dst = ByteBuffer.allocate(data.length);
        assertEquals(actualReadSize(totalSize, readSize), io.readTo(inputChannel(data, false), dst, readSize));
        assertEquals(ByteBuffer.wrap(expectedData(data, totalSize, readSize)), dst.flip());
    }

    @ParameterizedTest
    @MethodSource("readToAllArgs")
    public void testReadToChannelToDirectBufferAll(ByteIO io, int totalSize) {
        byte[] data = randomBytes(totalSize);
        ByteBuffer dst = ByteBuffer.allocateDirect(data.length);
        assertEquals(totalSize, io.readTo(inputChannel(data, false), dst));
        assertEquals(ByteBuffer.wrap(data), dst.flip());
    }

    @ParameterizedTest
    @MethodSource("readToLenArgs")
    public void testReadToChannelToDirectBufferLen(ByteIO io, int totalSize, int readSize) {
        byte[] data = randomBytes(totalSize);
        ByteBuffer dst = ByteBuffer.allocateDirect(data.length);
        assertEquals(actualReadSize(totalSize, readSize), io.readTo(inputChannel(data, false), dst, readSize));
        assertEquals(ByteBuffer.wrap(expectedData(data, totalSize, readSize)), dst.flip());
    }

    @Test
    public void testReadToEmptyStreamToStream() {
        byte[] data = new byte[0];
        BytesBuilder bb = new BytesBuilder();
        assertEquals(-1, IOKit.readTo(new ByteArrayInputStream(data), bb));
        assertEquals(0, bb.length());
        assertEquals(0, IOKit.readTo(new ByteArrayInputStream(data), bb, 0));
        assertEquals(0, bb.length());
        assertEquals(-1, IOKit.readTo(new ByteArrayInputStream(data), bb, 11));
        assertEquals(0, bb.length());
    }

    @Test
    public void testReadToEmptyStreamToChannel() {
        byte[] data = new byte[0];
        BytesBuilder bb = new BytesBuilder();
        WritableByteChannel channel = Channels.newChannel(bb);
        assertEquals(-1, IOKit.readTo(new ByteArrayInputStream(data), channel));
        assertEquals(0, bb.length());
        assertEquals(0, IOKit.readTo(new ByteArrayInputStream(data), channel, 0));
        assertEquals(0, bb.length());
        assertEquals(-1, IOKit.readTo(new ByteArrayInputStream(data), channel, 11));
        assertEquals(0, bb.length());
    }

    @Test
    public void testReadToEmptyStreamToArray() {
        byte[] data = new byte[0];
        byte[] aar = new byte[64];
        Arrays.fill(aar, (byte) 7);
        assertEquals(-1, IOKit.readTo(new ByteArrayInputStream(data), aar));
        assertEquals((byte) 7, aar[0]);
        assertEquals(0, IOKit.readTo(new ByteArrayInputStream(data), new byte[0]));
        assertEquals((byte) 7, aar[0]);
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    public void testReadToEmptyStreamToBuffer(boolean direct) {
        byte[] data = new byte[0];
        ByteBuffer dst1 = direct ? ByteBuffer.allocateDirect(1) : ByteBuffer.allocate(1);
        assertEquals(-1, IOKit.readTo(new ByteArrayInputStream(data), dst1));
        assertEquals(0, dst1.position());
        assertEquals(-1, IOKit.readTo(new ByteArrayInputStream(data), dst1, 1));
        assertEquals(0, dst1.position());
        assertEquals(0, IOKit.readTo(new ByteArrayInputStream(data), dst1, 0));
        assertEquals(0, dst1.position());
        ByteBuffer dst2 = direct ? ByteBuffer.allocateDirect(0) : ByteBuffer.allocate(0);
        assertEquals(0, IOKit.readTo(new ByteArrayInputStream(data), dst2));
        assertEquals(0, dst2.position());
        assertEquals(0, IOKit.readTo(new ByteArrayInputStream(data), dst2, 1));
        assertEquals(0, dst2.position());
    }

    @Test
    public void testReadToEmptyChannelToChannel() {
        byte[] data = new byte[0];
        BytesBuilder bb = new BytesBuilder();
        assertEquals(
            -1,
            IOKit.readTo(
                Channels.newChannel(new ByteArrayInputStream(data)),
                Channels.newChannel(bb)
            )
        );
        assertEquals(0, bb.length());
        assertEquals(
            0,
            IOKit.readTo(
                Channels.newChannel(new ByteArrayInputStream(data)),
                Channels.newChannel(bb),
                0
            )
        );
        assertEquals(0, bb.length());
        assertEquals(
            -1,
            IOKit.readTo(
                Channels.newChannel(new ByteArrayInputStream(data)),
                Channels.newChannel(bb),
                11
            )
        );
        assertEquals(0, bb.length());
    }

    @Test
    public void testReadToEmptyChannelToStream() {
        byte[] data = new byte[0];
        BytesBuilder bb = new BytesBuilder();
        ReadableByteChannel channel = Channels.newChannel(new ByteArrayInputStream(data));
        assertEquals(-1, IOKit.readTo(channel, bb));
        assertEquals(0, bb.length());
        assertEquals(0, IOKit.readTo(channel, bb, 0));
        assertEquals(0, bb.length());
        assertEquals(-1, IOKit.readTo(channel, bb, 11));
        assertEquals(0, bb.length());
    }

    @Test
    public void testReadToEmptyChannelToArray() {
        byte[] data = new byte[0];
        byte[] aar = new byte[64];
        Arrays.fill(aar, (byte) 7);
        assertEquals(
            -1,
            IOKit.readTo(Channels.newChannel(new ByteArrayInputStream(data)), aar)
        );
        assertEquals((byte) 7, aar[0]);
        assertEquals(
            0,
            IOKit.readTo(Channels.newChannel(new ByteArrayInputStream(data)), new byte[0])
        );
        assertEquals((byte) 7, aar[0]);
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    public void testReadToEmptyChannelToBuffer(boolean direct) {
        byte[] data = new byte[0];
        ByteBuffer buf = direct ? ByteBuffer.allocateDirect(1) : ByteBuffer.allocate(1);
        assertEquals(
            -1,
            IOKit.readTo(Channels.newChannel(new ByteArrayInputStream(data)), buf)
        );
        assertEquals(0, buf.position());
        assertEquals(
            -1,
            IOKit.readTo(Channels.newChannel(new ByteArrayInputStream(data)), buf, 1)
        );
        assertEquals(0, buf.position());
        assertEquals(
            0,
            IOKit.readTo(Channels.newChannel(new ByteArrayInputStream(data)), buf, 0)
        );
        assertEquals(0, buf.position());
        ByteBuffer dst2 = direct ? ByteBuffer.allocateDirect(0) : ByteBuffer.allocate(0);
        assertEquals(
            0,
            IOKit.readTo(Channels.newChannel(new ByteArrayInputStream(data)), dst2)
        );
        assertEquals(0, dst2.position());
        assertEquals(
            0,
            IOKit.readTo(Channels.newChannel(new ByteArrayInputStream(data)), dst2, 1)
        );
        assertEquals(0, dst2.position());
    }

    @ParameterizedTest
    @MethodSource("readToIoErrorArgs")
    public void testReadToIoError(Executable executable) {
        assertThrows(IORuntimeException.class, executable);
    }

    @ParameterizedTest
    @MethodSource("readToInvalidLengthArgs")
    public void testReadToInvalidLength(Executable executable) {
        assertThrows(IllegalArgumentException.class, executable);
    }

    @ParameterizedTest
    @MethodSource("readToInvalidBoundsArgs")
    public void testReadToInvalidBounds(Executable executable) {
        assertThrows(IndexOutOfBoundsException.class, executable);
    }

    @Test
    public void testAvailableEmptyRead() {
        ByteArrayInputStream empty = new ByteArrayInputStream(new byte[0]);
        ReadableByteChannel emptyCh = Channels.newChannel(new ByteArrayInputStream(new byte[0]));
        assertNull(IOKit.available(empty));
        assertNull(IOKit.available(empty, 1));
        assertNull(IOKit.available(emptyCh));
        assertNull(IOKit.available(emptyCh, 1));
    }

    @Test
    public void testAvailableEmptyToOutputStream() {
        ByteArrayInputStream empty = new ByteArrayInputStream(new byte[0]);
        ReadableByteChannel emptyCh = Channels.newChannel(new ByteArrayInputStream(new byte[0]));
        BytesBuilder builder = new BytesBuilder();
        assertEquals(-1, IOKit.availableTo(empty, builder));
        assertEquals(-1, IOKit.availableTo(empty, builder, 1));
        assertEquals(-1, IOKit.availableTo(emptyCh, builder));
        assertEquals(-1, IOKit.availableTo(emptyCh, builder, 1));
    }

    @Test
    public void testAvailableEmptyToChannel() {
        ByteArrayInputStream empty = new ByteArrayInputStream(new byte[0]);
        ReadableByteChannel emptyCh = Channels.newChannel(new ByteArrayInputStream(new byte[0]));
        BytesBuilder builder = new BytesBuilder();
        assertEquals(-1, IOKit.availableTo(empty, Channels.newChannel(builder)));
        assertEquals(-1, IOKit.availableTo(empty, Channels.newChannel(builder), 1));
        assertEquals(-1, IOKit.availableTo(emptyCh, Channels.newChannel(builder)));
        assertEquals(-1, IOKit.availableTo(emptyCh, Channels.newChannel(builder), 1));
    }

    @Test
    public void testAvailableEmptyToArray() {
        ByteArrayInputStream empty = new ByteArrayInputStream(new byte[0]);
        ReadableByteChannel emptyCh = Channels.newChannel(new ByteArrayInputStream(new byte[0]));
        assertEquals(-1, IOKit.availableTo(empty, new byte[1]));
        assertEquals(-1, IOKit.availableTo(empty, new byte[1], 0, 1));
        assertEquals(-1, IOKit.availableTo(emptyCh, new byte[1]));
        assertEquals(-1, IOKit.availableTo(emptyCh, new byte[1], 0, 1));
    }

    @Test
    public void testAvailableEmptyToBuffer() {
        ByteArrayInputStream empty = new ByteArrayInputStream(new byte[0]);
        ReadableByteChannel emptyCh = Channels.newChannel(new ByteArrayInputStream(new byte[0]));
        assertEquals(-1, IOKit.availableTo(empty, ByteBuffer.allocate(1)));
        assertEquals(-1, IOKit.availableTo(empty, ByteBuffer.allocate(1), 1));
        assertEquals(-1, IOKit.availableTo(emptyCh, ByteBuffer.allocate(1)));
        assertEquals(-1, IOKit.availableTo(emptyCh, ByteBuffer.allocate(1), 1));
        assertEquals(0, IOKit.availableTo(empty, ByteBuffer.allocate(0)));
        assertEquals(0, IOKit.availableTo(empty, ByteBuffer.allocate(0), 1));
        assertEquals(0, IOKit.availableTo(empty, ByteBuffer.allocate(1), 0));
        assertEquals(0, IOKit.availableTo(emptyCh, ByteBuffer.allocate(0)));
        assertEquals(0, IOKit.availableTo(emptyCh, ByteBuffer.allocate(0), 1));
        assertEquals(0, IOKit.availableTo(emptyCh, ByteBuffer.allocate(1), 0));
    }

    @ParameterizedTest
    @ValueSource(ints = {16, 32})
    public void testAvailableInputStream(int size) {
        byte[] src = randomBytes(size);
        byte[] empty = new byte[0];
        BytesBuilder builder = new BytesBuilder();
        AvailableInputStream in = new AvailableInputStream(src);
        assertArrayEquals(empty, IOKit.available(in));
        while (true) {
            byte[] b = IOKit.available(in);
            if (b == null) {
                break;
            }
            builder.append(b);
        }
        assertArrayEquals(src, builder.toByteArray());
    }

    @ParameterizedTest
    @ValueSource(ints = {16, 32})
    public void testAvailableInputStreamLen(int size) {
        byte[] src = randomBytes(size);
        byte[] empty = new byte[0];
        BytesBuilder builder = new BytesBuilder();
        AvailableInputStream in = new AvailableInputStream(src);
        assertArrayEquals(empty, IOKit.available(in, size * 2));
        while (true) {
            byte[] b = IOKit.available(in);
            if (b == null) {
                break;
            }
            builder.append(b);
        }
        assertArrayEquals(src, builder.toByteArray());
    }

    @ParameterizedTest
    @ValueSource(ints = {16, 32})
    public void testAvailableChannel(int size) {
        byte[] src = randomBytes(size);
        ByteBuffer emptyBuf = ByteBuffer.allocate(0);
        BytesBuilder builder = new BytesBuilder();
        AvailableByteChannel channel = new AvailableByteChannel(src);
        assertEquals(emptyBuf, IOKit.available(channel));
        while (true) {
            ByteBuffer b = IOKit.available(channel);
            if (b == null) {
                break;
            }
            builder.append(b);
        }
        assertArrayEquals(src, builder.toByteArray());
    }

    @ParameterizedTest
    @ValueSource(ints = {16, 32})
    public void testAvailableChannelLen(int size) {
        byte[] src = randomBytes(size);
        ByteBuffer emptyBuf = ByteBuffer.allocate(0);
        BytesBuilder builder = new BytesBuilder();
        AvailableByteChannel channel = new AvailableByteChannel(src);
        assertEquals(emptyBuf, IOKit.available(channel, size * 2));
        while (true) {
            ByteBuffer b = IOKit.available(channel);
            if (b == null) {
                break;
            }
            builder.append(b);
        }
        assertArrayEquals(src, builder.toByteArray());
    }

    @ParameterizedTest
    @ValueSource(ints = {16, 32})
    public void testAvailableToOutputStreamFromInputStream(int size) {
        byte[] src = randomBytes(size);
        BytesBuilder builder = new BytesBuilder();
        AvailableInputStream in = new AvailableInputStream(src);
        assertEquals(0, IOKit.availableTo(in, builder));
        while (true) {
            long readSize = IOKit.availableTo(in, builder);
            if (readSize < 0) {
                break;
            }
        }
        assertArrayEquals(src, builder.toByteArray());
    }

    @ParameterizedTest
    @ValueSource(ints = {16, 32})
    public void testAvailableToOutputStreamFromInputStreamLen(int size) {
        byte[] src = randomBytes(size);
        BytesBuilder builder = new BytesBuilder();
        AvailableInputStream in = new AvailableInputStream(src);
        assertEquals(0, IOKit.availableTo(in, builder, size * 2L));
        while (true) {
            long readSize = IOKit.availableTo(in, builder, size * 2L);
            if (readSize < 0) {
                break;
            }
        }
        assertArrayEquals(src, builder.toByteArray());
    }

    @ParameterizedTest
    @ValueSource(ints = {16, 32})
    public void testAvailableToOutputStreamFromChannel(int size) {
        byte[] src = randomBytes(size);
        BytesBuilder builder = new BytesBuilder();
        AvailableByteChannel channel = new AvailableByteChannel(src);
        assertEquals(0, IOKit.availableTo(channel, builder));
        while (true) {
            long readSize = IOKit.availableTo(channel, builder);
            if (readSize < 0) {
                break;
            }
        }
        assertArrayEquals(src, builder.toByteArray());
    }

    @ParameterizedTest
    @ValueSource(ints = {16, 32})
    public void testAvailableToOutputStreamFromChannelLen(int size) {
        byte[] src = randomBytes(size);
        BytesBuilder builder = new BytesBuilder();
        AvailableByteChannel channel = new AvailableByteChannel(src);
        assertEquals(0, IOKit.availableTo(channel, builder, size * 2L));
        while (true) {
            long readSize = IOKit.availableTo(channel, builder, size * 2L);
            if (readSize < 0) {
                break;
            }
        }
        assertArrayEquals(src, builder.toByteArray());
    }

    @ParameterizedTest
    @ValueSource(ints = {16, 32})
    public void testAvailableToChannelFromInputStream(int size) {
        byte[] src = randomBytes(size);
        BytesBuilder builder = new BytesBuilder();
        WritableByteChannel outChannel = Channels.newChannel(builder);
        AvailableInputStream in = new AvailableInputStream(src);
        assertEquals(0, IOKit.availableTo(in, outChannel));
        while (true) {
            long readSize = IOKit.availableTo(in, outChannel);
            if (readSize < 0) {
                break;
            }
        }
        assertArrayEquals(src, builder.toByteArray());
    }

    @ParameterizedTest
    @ValueSource(ints = {16, 32})
    public void testAvailableToChannelFromInputStreamLen(int size) {
        byte[] src = randomBytes(size);
        BytesBuilder builder = new BytesBuilder();
        WritableByteChannel outChannel = Channels.newChannel(builder);
        AvailableInputStream in = new AvailableInputStream(src);
        assertEquals(0, IOKit.availableTo(in, outChannel, size * 2L));
        while (true) {
            long readSize = IOKit.availableTo(in, outChannel, size * 2L);
            if (readSize < 0) {
                break;
            }
        }
        assertArrayEquals(src, builder.toByteArray());
    }

    @ParameterizedTest
    @ValueSource(ints = {16, 32})
    public void testAvailableToChannelFromChannel(int size) {
        byte[] src = randomBytes(size);
        BytesBuilder builder = new BytesBuilder();
        WritableByteChannel outChannel = Channels.newChannel(builder);
        AvailableByteChannel channel = new AvailableByteChannel(src);
        assertEquals(0, IOKit.availableTo(channel, outChannel));
        while (true) {
            long readSize = IOKit.availableTo(channel, outChannel);
            if (readSize < 0) {
                break;
            }
        }
        assertArrayEquals(src, builder.toByteArray());
    }

    @ParameterizedTest
    @ValueSource(ints = {16, 32})
    public void testAvailableToChannelFromChannelLen(int size) {
        byte[] src = randomBytes(size);
        BytesBuilder builder = new BytesBuilder();
        WritableByteChannel outChannel = Channels.newChannel(builder);
        AvailableByteChannel channel = new AvailableByteChannel(src);
        assertEquals(0, IOKit.availableTo(channel, outChannel, size * 2L));
        while (true) {
            long readSize = IOKit.availableTo(channel, outChannel, size * 2L);
            if (readSize < 0) {
                break;
            }
        }
        assertArrayEquals(src, builder.toByteArray());
    }

    @ParameterizedTest
    @ValueSource(ints = {16, 32})
    public void testAvailableToArrayFromInputStream(int size) {
        byte[] src = randomBytes(size);
        AvailableInputStream in = new AvailableInputStream(src);
        byte[] dst = new byte[size * 2];
        assertEquals(0, IOKit.availableTo(in, dst));
        assertArrayEquals(new byte[size * 2], dst);
    }

    @ParameterizedTest
    @ValueSource(ints = {16, 32})
    public void testAvailableToArrayFromInputStreamLen(int size) {
        byte[] src = randomBytes(size);
        AvailableInputStream in = new AvailableInputStream(src);
        byte[] dst = new byte[size * 2];
        int c = 0;
        while (c < size) {
            long readSize = IOKit.availableTo(in, dst, c, size - c);
            if (readSize < 0) {
                break;
            }
            c += (int) readSize;
        }
        assertArrayEquals(src, Arrays.copyOf(dst, size));
    }

    @ParameterizedTest
    @ValueSource(ints = {16, 32})
    public void testAvailableToArrayFromChannel(int size) {
        byte[] src = randomBytes(size);
        AvailableByteChannel channel = new AvailableByteChannel(src);
        byte[] dst = new byte[size * 2];
        assertEquals(0, IOKit.availableTo(channel, dst));
        assertArrayEquals(new byte[size * 2], dst);
    }

    @ParameterizedTest
    @ValueSource(ints = {16, 32})
    public void testAvailableToArrayFromChannelLen(int size) {
        byte[] src = randomBytes(size);
        AvailableByteChannel channel = new AvailableByteChannel(src);
        byte[] dst = new byte[size * 2];
        int c = 0;
        while (c < size) {
            long readSize = IOKit.availableTo(channel, dst, c, size - c);
            if (readSize < 0) {
                break;
            }
            c += (int) readSize;
        }
        assertArrayEquals(src, Arrays.copyOf(dst, size));
    }

    @ParameterizedTest
    @ValueSource(ints = {16, 32})
    public void testAvailableToBufferFromInputStream(int size) {
        byte[] src = randomBytes(size);
        AvailableInputStream in = new AvailableInputStream(src);
        ByteBuffer dst = ByteBuffer.allocate(size * 2);
        assertEquals(0, IOKit.availableTo(in, dst));
        assertEquals(0, dst.position());
    }

    @ParameterizedTest
    @ValueSource(ints = {16, 32})
    public void testAvailableToBufferFromInputStreamLen(int size) {
        byte[] src = randomBytes(size);
        AvailableInputStream in = new AvailableInputStream(src);
        ByteBuffer dst = ByteBuffer.allocate(size * 2);
        int c = 0;
        while (c < size) {
            long readSize = IOKit.availableTo(in, dst, size * 2);
            if (readSize < 0) {
                break;
            }
            c += (int) readSize;
        }
        dst.flip();
        assertArrayEquals(src, BufferKit.read(dst));
    }

    @ParameterizedTest
    @ValueSource(ints = {16, 32})
    public void testAvailableToBufferFromChannel(int size) {
        byte[] src = randomBytes(size);
        AvailableByteChannel channel = new AvailableByteChannel(src);
        ByteBuffer dst = ByteBuffer.allocate(size * 2);
        assertEquals(0, IOKit.availableTo(channel, dst));
        assertEquals(0, dst.position());
    }

    @ParameterizedTest
    @ValueSource(ints = {16, 32})
    public void testAvailableToBufferFromChannelLen(int size) {
        byte[] src = randomBytes(size);
        AvailableByteChannel channel = new AvailableByteChannel(src);
        ByteBuffer dst = ByteBuffer.allocate(size * 2);
        int c = 0;
        while (c < size) {
            long readSize = IOKit.availableTo(channel, dst, size * 2);
            if (readSize < 0) {
                break;
            }
            c += (int) readSize;
        }
        dst.flip();
        assertArrayEquals(src, BufferKit.read(dst));
    }

    @Test
    public void testOf() {
        assertSame(ByteIO.defaultIO(), ByteIO.of(IOKit.bufferSize()));
        assertSame(ByteIO.of(IOKit.bufferSize()), ByteIO.of(IOKit.bufferSize()));
        assertEquals(666, ByteIO.of(666).bufferSize());
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1})
    public void testOfInvalid(int bufferSize) {
        assertThrows(IllegalArgumentException.class, () -> ByteIO.of(bufferSize));
    }

    private static InputStream input(byte[] data, boolean scripted) {
        return scripted ? new ScriptedInputStream(data).maxReadSize(1) : new ByteArrayInputStream(data);
    }

    private static ReadableByteChannel inputChannel(byte[] data, boolean scripted) {
        return Channels.newChannel(input(data, scripted));
    }

    private static byte[] expectedData(byte[] data, int totalSize, int readSize) {
        return readSize > totalSize ? data : Arrays.copyOf(data, readSize);
    }

    private static ScriptedInputStream failingInput() {
        ScriptedInputStream in = new ScriptedInputStream(new byte[0]);
        in.nextOp(ScriptedOp.ioException(), 99);
        return in;
    }

    private static ReadableByteChannel failingChannel() {
        return Channels.newChannel(failingInput());
    }

    private static WritableByteChannel throwingChannel() {
        return Channels.newChannel(new ThrowingOutputStream());
    }

    private static Stream<Arguments> readAllArgs() {
        List<Arguments> args = new ArrayList<>();
        for (int bufferSize : bufferSizes()) {
            ByteIO io = ByteIO.of(bufferSize);
            for (int totalSize : readTotalSizes()) {
                args.add(Arguments.of(io, totalSize, false));
                args.add(Arguments.of(io, totalSize, true));
            }
        }
        return args.stream();
    }

    private static Stream<Arguments> readLenArgs() {
        List<Arguments> args = new ArrayList<>();
        for (int bufferSize : bufferSizes()) {
            ByteIO io = ByteIO.of(bufferSize);
            for (int totalSize : readTotalSizes()) {
                for (int readSize : readSizes(totalSize)) {
                    args.add(Arguments.of(io, totalSize, readSize, false));
                    args.add(Arguments.of(io, totalSize, readSize, true));
                }
            }
        }
        return args.stream();
    }

    private static Stream<Arguments> readToAllArgs() {
        List<Arguments> args = new ArrayList<>();
        for (int bufferSize : bufferSizes()) {
            ByteIO io = ByteIO.of(bufferSize);
            for (int totalSize : readToTotalSizes()) {
                args.add(Arguments.of(io, totalSize));
            }
        }
        return args.stream();
    }

    private static Stream<Arguments> readToLenArgs() {
        List<Arguments> args = new ArrayList<>();
        for (int bufferSize : bufferSizes()) {
            ByteIO io = ByteIO.of(bufferSize);
            for (int totalSize : readToTotalSizes()) {
                for (int readSize : readSizes(totalSize)) {
                    args.add(Arguments.of(io, totalSize, readSize));
                }
            }
        }
        return args.stream();
    }

    private static Stream<Arguments> streamToStreamAllArgs() {
        List<Arguments> args = new ArrayList<>();
        for (int bufferSize : bufferSizes()) {
            ByteIO io = ByteIO.of(bufferSize);
            for (int totalSize : readToTotalSizes()) {
                args.add(Arguments.of(io, totalSize, false));
                args.add(Arguments.of(io, totalSize, true));
            }
        }
        return args.stream();
    }

    private static Stream<Arguments> streamToStreamLenArgs() {
        List<Arguments> args = new ArrayList<>();
        for (int bufferSize : bufferSizes()) {
            ByteIO io = ByteIO.of(bufferSize);
            for (int totalSize : readToTotalSizes()) {
                for (int readSize : readSizes(totalSize)) {
                    args.add(Arguments.of(io, totalSize, readSize, false));
                    args.add(Arguments.of(io, totalSize, readSize, true));
                }
            }
        }
        return args.stream();
    }

    private static Stream<Arguments> streamToChannelAllArgs() {
        List<Arguments> args = new ArrayList<>();
        for (int bufferSize : bufferSizes()) {
            ByteIO io = ByteIO.of(bufferSize);
            for (int totalSize : readToTotalSizes()) {
                for (boolean scripted : new boolean[]{false, true}) {
                    args.add(Arguments.of(io, totalSize, scripted, false));
                    args.add(Arguments.of(io, totalSize, scripted, true));
                }
            }
        }
        return args.stream();
    }

    private static Stream<Arguments> streamToChannelLenArgs() {
        List<Arguments> args = new ArrayList<>();
        for (int bufferSize : bufferSizes()) {
            ByteIO io = ByteIO.of(bufferSize);
            for (int totalSize : readToTotalSizes()) {
                for (int readSize : readSizes(totalSize)) {
                    for (boolean scripted : new boolean[]{false, true}) {
                        args.add(Arguments.of(io, totalSize, readSize, scripted, false));
                        args.add(Arguments.of(io, totalSize, readSize, scripted, true));
                    }
                }
            }
        }
        return args.stream();
    }

    private static Stream<Arguments> channelToChannelAllArgs() {
        List<Arguments> args = new ArrayList<>();
        for (int bufferSize : bufferSizes()) {
            ByteIO io = ByteIO.of(bufferSize);
            for (int totalSize : readToTotalSizes()) {
                args.add(Arguments.of(io, totalSize, false, false));
                args.add(Arguments.of(io, totalSize, false, true));
                args.add(Arguments.of(io, totalSize, true, true));
            }
        }
        return args.stream();
    }

    private static Stream<Arguments> channelToChannelLenArgs() {
        List<Arguments> args = new ArrayList<>();
        for (int bufferSize : bufferSizes()) {
            ByteIO io = ByteIO.of(bufferSize);
            for (int totalSize : readToTotalSizes()) {
                for (int readSize : readSizes(totalSize)) {
                    args.add(Arguments.of(io, totalSize, readSize, false, false));
                    args.add(Arguments.of(io, totalSize, readSize, false, true));
                    args.add(Arguments.of(io, totalSize, readSize, true, true));
                }
            }
        }
        return args.stream();
    }

    private static Stream<Executable> readIoErrorArgs() {
        return Stream.of(
            () -> IOKit.read(failingInput()),
            () -> IOKit.read(failingInput(), 1),
            () -> IOKit.read(failingChannel()),
            () -> IOKit.read(failingChannel(), 1)
        );
    }

    private static Stream<Executable> readInvalidLengthArgs() {
        return Stream.of(
            () -> IOKit.read(failingInput(), -1),
            () -> IOKit.read(failingChannel(), -1)
        );
    }

    private static Stream<Executable> readToIoErrorArgs() {
        return Stream.of(
            () -> IOKit.readTo(failingInput(), new ThrowingOutputStream()),
            () -> IOKit.readTo(failingInput(), new ThrowingOutputStream(), 1),
            () -> IOKit.readTo(failingInput(), new byte[1], 0, 1),
            () -> IOKit.readTo(failingInput(), ByteBuffer.allocate(1)),
            () -> IOKit.readTo(failingInput(), throwingChannel()),
            () -> IOKit.readTo(failingInput(), throwingChannel(), 1),
            () -> IOKit.readTo(
                new ByteArrayInputStream(new byte[1]), ByteBuffer.allocate(1).asReadOnlyBuffer()),
            () -> IOKit.readTo(failingChannel(), throwingChannel()),
            () -> IOKit.readTo(failingChannel(), throwingChannel(), 1),
            () -> IOKit.readTo(failingChannel(), new byte[1], 0, 1),
            () -> IOKit.readTo(failingChannel(), ByteBuffer.allocate(1)),
            () -> IOKit.readTo(failingChannel(), new ThrowingOutputStream()),
            () -> IOKit.readTo(failingChannel(), new ThrowingOutputStream(), 1),
            () -> IOKit.readTo(
                Channels.newChannel(new ByteArrayInputStream(new byte[1])),
                ByteBuffer.allocate(1).asReadOnlyBuffer()
            )
        );
    }

    private static Stream<Executable> readToInvalidLengthArgs() {
        return Stream.of(
            () -> IOKit.readTo(failingInput(), new ThrowingOutputStream(), -1),
            () -> IOKit.readTo(failingInput(), ByteBuffer.allocate(1), -1),
            () -> IOKit.readTo(failingInput(), throwingChannel(), -1),
            () -> IOKit.readTo(failingChannel(), throwingChannel(), -1),
            () -> IOKit.readTo(failingChannel(), ByteBuffer.allocate(1), -1),
            () -> IOKit.readTo(failingChannel(), new ThrowingOutputStream(), -1)
        );
    }

    private static Stream<Executable> readToInvalidBoundsArgs() {
        return Stream.of(
            () -> IOKit.readTo(failingInput(), new byte[0], 1, 0),
            () -> IOKit.readTo(failingInput(), new byte[0], 0, 1),
            () -> IOKit.readTo(failingChannel(), new byte[0], 1, 0),
            () -> IOKit.readTo(failingChannel(), new byte[0], 0, 1)
        );
    }

    private static int[] bufferSizes() {
        return new int[]{
            BUFFER_SIZE, 1, 2, BUFFER_SIZE - 1, BUFFER_SIZE + 1, BUFFER_SIZE * 2
        };
    }

    private static int[] readTotalSizes() {
        return new int[]{
            64, 128, 256, 1024,
            BUFFER_SIZE, BUFFER_SIZE - 1, BUFFER_SIZE + 1, BUFFER_SIZE - 5, BUFFER_SIZE + 5,
            BUFFER_SIZE * 2, BUFFER_SIZE * 2 - 1, BUFFER_SIZE * 2 + 1,
            BUFFER_SIZE * 2 - 5, BUFFER_SIZE * 2 + 5,
            BUFFER_SIZE * 3, BUFFER_SIZE * 3 - 1, BUFFER_SIZE * 3 + 1,
            BUFFER_SIZE * 3 - 5, BUFFER_SIZE * 3 + 5
        };
    }

    private static int[] readToTotalSizes() {
        return new int[]{
            64, 128,
            BUFFER_SIZE, BUFFER_SIZE - 1, BUFFER_SIZE + 1, BUFFER_SIZE - 5, BUFFER_SIZE + 5,
            BUFFER_SIZE * 3, BUFFER_SIZE * 3 - 1, BUFFER_SIZE * 3 + 1,
            BUFFER_SIZE * 3 - 5, BUFFER_SIZE * 3 + 5
        };
    }

    private static int[] readSizes(int totalSize) {
        return new int[]{
            totalSize, 0, 1, totalSize / 2, totalSize - 1, totalSize + 1, totalSize * 2
        };
    }

    private static int actualReadSize(int totalSize, int readSize) {
        if (readSize == 0) {
            return 0;
        }
        if (totalSize == 0) {
            return -1;
        }
        return Math.min(readSize, totalSize);
    }

    private static final class Sink {

        private final BytesBuilder builder;
        private final ScriptedOutputStream scripted;
        private final WritableByteChannel channel;

        private Sink(boolean shortWrite) {
            if (shortWrite) {
                builder = null;
                scripted = new ScriptedOutputStream();
                channel = Channels.newChannel(scripted);
            } else {
                builder = new BytesBuilder();
                scripted = null;
                channel = Channels.newChannel(builder);
            }
        }

        private byte[] bytes() {
            return scripted != null ? scripted.toByteArray() : builder.toByteArray();
        }
    }

    private static final class AvailableInputStream extends InputStream {

        private final byte[] data;
        private int pos = 0;
        private boolean zero = true;

        private AvailableInputStream(byte[] data) {
            this.data = data;
        }

        @Override
        public int available() {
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

    private static final class AvailableByteChannel implements ReadableByteChannel {

        private final byte[] data;
        private int pos = 0;
        private boolean zero = true;

        private AvailableByteChannel(byte[] data) {
            this.data = data;
        }

        @Override
        public int read(ByteBuffer dst) throws IOException {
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
}
