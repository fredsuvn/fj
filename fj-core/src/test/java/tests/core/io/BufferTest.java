package tests.core.io;

import internal.test.FjTester;
import internal.test.io.scripted.ScriptedOutputStream;
import internal.test.throwing.ThrowingAppender;
import internal.test.throwing.ThrowingOutputStream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import space.sunqian.fj.base.bytes.BytesBuilder;
import space.sunqian.fj.base.chars.CharsKit;
import space.sunqian.fj.collect.ArrayKit;
import space.sunqian.fj.io.BufferKit;
import space.sunqian.fj.io.ByteUpdater;
import space.sunqian.fj.io.CharUpdater;
import space.sunqian.fj.io.IORuntimeException;

import java.io.ByteArrayOutputStream;
import java.io.CharArrayWriter;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.channels.Channels;
import java.nio.channels.WritableByteChannel;
import java.util.Arrays;
import java.util.stream.Stream;

import static internal.test.FjTester.randomBytes;
import static internal.test.FjTester.randomChars;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class BufferTest {

    @Test
    public void testIndex() {
        byte[] bytes = new byte[100];
        ByteBuffer buffer = FjTester.copyWithPadding(bytes, 10);
        buffer.get();
        assertEquals(10, buffer.arrayOffset());
        assertEquals(1, buffer.position());
        assertEquals(99, buffer.remaining());
        assertEquals(11, BufferKit.arrayStartIndex(buffer));
        assertEquals(110, BufferKit.arrayEndIndex(buffer));
    }

    @Test
    public void testDirectCharBuffer() {
        char[] chars = randomChars(128);
        CharBuffer heapBuffer = CharBuffer.wrap(chars);
        CharBuffer directBuffer = BufferKit.directCharBuffer(chars.length);
        directBuffer.put(chars);
        directBuffer.flip();
        assertEquals(heapBuffer, directBuffer);
        assertTrue(directBuffer.isDirect());
        assertThrows(IllegalArgumentException.class, () -> BufferKit.directCharBuffer(-1));
    }

    @Test
    public void testCopyDirectBytes() {
        byte[] data = randomBytes(128);
        ByteBuffer buffer = BufferKit.copyDirect(data);
        assertEquals(ByteBuffer.wrap(data), buffer);
        assertEquals(0, buffer.position());
        assertEquals(data.length, buffer.limit());
        assertEquals(data.length, buffer.capacity());
        assertTrue(buffer.isDirect());
        buffer = BufferKit.copyDirect(data, 6, 66);
        assertEquals(ByteBuffer.wrap(data, 6, 66), buffer);
        assertEquals(0, buffer.position());
        assertEquals(66, buffer.limit());
        assertEquals(66, buffer.capacity());
        assertTrue(buffer.isDirect());
    }

    @Test
    public void testCopyDirectChars() {
        char[] data = randomChars(128);
        CharBuffer buffer = BufferKit.copyDirect(data);
        assertEquals(CharBuffer.wrap(data), buffer);
        assertEquals(0, buffer.position());
        assertEquals(data.length, buffer.limit());
        assertEquals(data.length, buffer.capacity());
        assertTrue(buffer.isDirect());
        buffer = BufferKit.copyDirect(data, 6, 66);
        assertEquals(CharBuffer.wrap(data, 6, 66), buffer);
        assertEquals(0, buffer.position());
        assertEquals(66, buffer.limit());
        assertEquals(66, buffer.capacity());
        assertTrue(buffer.isDirect());
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    public void testCopyBytes(boolean direct) {
        byte[] data = randomBytes(128);
        ByteBuffer source = direct
            ? BufferKit.copyDirect(data)
            : ByteBuffer.wrap(data, 6, 66);
        source.get(new byte[5]);
        ByteBuffer copy = BufferKit.copy(source);
        assertEquals(source, copy);
        assertEquals(direct, copy.isDirect());
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    public void testCopyChars(boolean direct) {
        char[] data = randomChars(128);
        CharBuffer source;
        if (direct) {
            source = BufferKit.copyDirect(data);
        } else {
            source = CharBuffer.wrap(data, 6, 66);
        }
        source.get(new char[5]);
        CharBuffer copy = BufferKit.copy(source);
        assertEquals(source, copy);
        assertEquals(direct, copy.isDirect());
    }

    @Test
    public void testCopyContentBytes() {
        byte[] data = randomBytes(128);
        ByteBuffer source = ByteBuffer.wrap(data, 6, 66);
        assertArrayEquals(Arrays.copyOfRange(data, 6, 72), BufferKit.copyContent(source));
        assertEquals(6, source.position());
        assertEquals(66, source.remaining());
    }

    @Test
    public void testCopyContentChars() {
        char[] data = randomChars(128);
        CharBuffer source = CharBuffer.wrap(data, 6, 66);
        assertArrayEquals(Arrays.copyOfRange(data, 6, 72), BufferKit.copyContent(source));
        assertEquals(6, source.position());
        assertEquals(66, source.remaining());
    }

    @ParameterizedTest
    @MethodSource("sliceLengthArgs")
    public void testByteSlice(int size, int length) {
        byte[] data = ArrayKit.fill(new byte[size], (byte) 6);
        ByteBuffer buffer = ByteBuffer.wrap(data);
        ByteBuffer slice = BufferKit.slice(buffer, length);
        assertEquals(0, buffer.position());
        assertEquals(size, buffer.limit());
        assertEquals(size, buffer.capacity());
        assertEquals(0, slice.position());
        assertEquals(length, slice.limit());
        assertEquals(length, slice.capacity());
        slice.put(ArrayKit.fill(new byte[length], (byte) 8));
        assertArrayEquals(
            ArrayKit.fill(new byte[length], (byte) 8),
            Arrays.copyOf(data, length)
        );
        assertArrayEquals(
            ArrayKit.fill(new byte[size - length], (byte) 6),
            Arrays.copyOfRange(data, length, data.length)
        );
    }

    @ParameterizedTest
    @MethodSource("sliceArgs")
    public void testByteSliceWithOffset(int size, int offset, int length) {
        byte[] data = ArrayKit.fill(new byte[size], (byte) 6);
        ByteBuffer buffer = ByteBuffer.wrap(data);
        ByteBuffer slice = BufferKit.slice(buffer, offset, length);
        assertEquals(0, buffer.position());
        assertEquals(size, buffer.limit());
        assertEquals(size, buffer.capacity());
        assertEquals(0, slice.position());
        assertEquals(length, slice.limit());
        assertEquals(length, slice.capacity());
        slice.put(ArrayKit.fill(new byte[length], (byte) 8));
        assertArrayEquals(
            ArrayKit.fill(new byte[length], (byte) 8),
            Arrays.copyOfRange(data, offset, offset + length)
        );
        assertArrayEquals(
            ArrayKit.fill(new byte[offset], (byte) 6),
            Arrays.copyOfRange(data, 0, offset)
        );
        assertArrayEquals(
            ArrayKit.fill(new byte[size - offset - length], (byte) 6),
            Arrays.copyOfRange(data, offset + length, data.length)
        );
    }

    @ParameterizedTest
    @MethodSource("sliceLengthArgs")
    public void testCharSlice(int size, int length) {
        char[] data = ArrayKit.fill(new char[size], (char) 6);
        CharBuffer buffer = CharBuffer.wrap(data);
        CharBuffer slice = BufferKit.slice(buffer, length);
        assertEquals(0, buffer.position());
        assertEquals(size, buffer.limit());
        assertEquals(size, buffer.capacity());
        assertEquals(0, slice.position());
        assertEquals(length, slice.limit());
        assertEquals(length, slice.capacity());
        slice.put(ArrayKit.fill(new char[length], (char) 8));
        assertArrayEquals(
            ArrayKit.fill(new char[length], (char) 8),
            Arrays.copyOf(data, length)
        );
        assertArrayEquals(
            ArrayKit.fill(new char[size - length], (char) 6),
            Arrays.copyOfRange(data, length, data.length)
        );
    }

    @ParameterizedTest
    @MethodSource("sliceArgs")
    public void testCharSliceWithOffset(int size, int offset, int length) {
        char[] data = ArrayKit.fill(new char[size], (char) 6);
        CharBuffer buffer = CharBuffer.wrap(data);
        CharBuffer slice = BufferKit.slice(buffer, offset, length);
        assertEquals(0, buffer.position());
        assertEquals(size, buffer.limit());
        assertEquals(size, buffer.capacity());
        assertEquals(0, slice.position());
        assertEquals(length, slice.limit());
        assertEquals(length, slice.capacity());
        slice.put(ArrayKit.fill(new char[length], (char) 8));
        assertArrayEquals(
            ArrayKit.fill(new char[length], (char) 8),
            Arrays.copyOfRange(data, offset, offset + length)
        );
        assertArrayEquals(
            ArrayKit.fill(new char[offset], (char) 6),
            Arrays.copyOfRange(data, 0, offset)
        );
        assertArrayEquals(
            ArrayKit.fill(new char[size - offset - length], (char) 6),
            Arrays.copyOfRange(data, offset + length, data.length)
        );
    }

    @ParameterizedTest
    @MethodSource("sliceInvalidLengthArgs")
    public void testSliceInvalidLength(Executable executable) {
        assertThrows(IllegalArgumentException.class, executable);
    }

    @ParameterizedTest
    @MethodSource("sliceInvalidBoundsArgs")
    public void testSliceInvalidBounds(Executable executable) {
        assertThrows(IndexOutOfBoundsException.class, executable);
    }

    @ParameterizedTest
    @MethodSource("readTotalArgs")
    public void testByteReadAll(int totalSize) {
        byte[] data = randomBytes(totalSize);
        ByteBuffer src = ByteBuffer.wrap(data);
        byte[] ret = BufferKit.read(src);
        if (totalSize == 0) {
            assertNull(ret);
        } else {
            assertArrayEquals(data, ret);
        }
        assertEquals(src.limit(), src.position());
    }

    @ParameterizedTest
    @MethodSource("readArgs")
    public void testByteRead(int totalSize, int readSize) {
        int actualLen = Math.min(totalSize, readSize);
        byte[] data = randomBytes(totalSize);
        ByteBuffer src = ByteBuffer.wrap(data);
        byte[] ret = BufferKit.read(src, readSize);
        if (totalSize == 0 && readSize != 0) {
            assertNull(ret);
        } else {
            assertArrayEquals(Arrays.copyOf(data, actualLen), ret);
        }
        assertEquals(actualLen, src.position());
    }

    @ParameterizedTest
    @MethodSource("readArgs")
    public void testByteReadToArray(int totalSize, int readSize) {
        int actualLen = Math.min(totalSize, readSize);
        byte[] data = randomBytes(totalSize);
        ByteBuffer src = ByteBuffer.wrap(data);
        byte[] dst = new byte[readSize];
        assertEquals(actualReadSize(totalSize, readSize), BufferKit.readTo(src, dst));
        assertArrayEquals(Arrays.copyOf(data, actualLen), Arrays.copyOf(dst, actualLen));
        assertEquals(actualLen, src.position());
        src.clear();
        dst = new byte[readSize];
        assertEquals(actualReadSize(totalSize, readSize), BufferKit.readTo(src, dst, 0, readSize));
        assertArrayEquals(Arrays.copyOf(data, actualLen), Arrays.copyOf(dst, actualLen));
        assertEquals(actualLen, src.position());
    }

    @ParameterizedTest
    @MethodSource("readArgs")
    public void testByteReadToBuffer(int totalSize, int readSize) {
        int actualLen = Math.min(totalSize, readSize);
        byte[] data = randomBytes(totalSize);
        ByteBuffer src = ByteBuffer.wrap(data);
        byte[] dstData = new byte[readSize];
        ByteBuffer dst = ByteBuffer.wrap(dstData);
        assertEquals(actualReadSize(totalSize, readSize), BufferKit.readTo(src, dst));
        assertArrayEquals(Arrays.copyOf(data, actualLen), Arrays.copyOf(dstData, actualLen));
        assertEquals(actualLen, src.position());
        assertEquals(actualLen, dst.position());
        src.clear();
        dstData = new byte[readSize];
        dst = ByteBuffer.wrap(dstData);
        assertEquals(actualReadSize(totalSize, readSize), BufferKit.readTo(src, dst, readSize));
        assertArrayEquals(Arrays.copyOf(data, actualLen), Arrays.copyOf(dstData, actualLen));
        assertEquals(actualLen, src.position());
        assertEquals(actualLen, dst.position());
        src.clear();
        dst = ByteBuffer.allocate(0);
        assertEquals(0, BufferKit.readTo(src, dst, readSize));
        assertEquals(0, src.position());
    }

    @ParameterizedTest
    @MethodSource("totalAndFlagArgs")
    public void testByteReadToChannelAll(int totalSize, boolean scripted) {
        byte[] data = randomBytes(totalSize);
        ByteBuffer src = ByteBuffer.wrap(data);
        ScriptedOutputStream shortOut = scripted ? new ScriptedOutputStream() : null;
        BytesBuilder builder = scripted ? null : new BytesBuilder();
        WritableByteChannel dst = scripted
            ? Channels.newChannel(shortOut)
            : Channels.newChannel(builder);
        assertEquals(totalSize == 0 ? -1 : totalSize, BufferKit.readTo(src, dst));
        assertArrayEquals(data, scripted ? shortOut.toByteArray() : builder.toByteArray());
        assertEquals(src.limit(), src.position());
    }

    @ParameterizedTest
    @MethodSource("channelReadArgs")
    public void testByteReadToChannel(int totalSize, int readSize, boolean scripted) {
        int actualLen = Math.min(totalSize, readSize);
        byte[] data = randomBytes(totalSize);
        ByteBuffer src = ByteBuffer.wrap(data);
        ScriptedOutputStream shortOut = scripted ? new ScriptedOutputStream() : null;
        BytesBuilder builder = scripted ? null : new BytesBuilder();
        WritableByteChannel dst = scripted
            ? Channels.newChannel(shortOut)
            : Channels.newChannel(builder);
        assertEquals(actualReadSize(totalSize, readSize), BufferKit.readTo(src, dst, readSize));
        assertArrayEquals(
            Arrays.copyOf(data, actualLen),
            scripted ? shortOut.toByteArray() : builder.toByteArray()
        );
        assertEquals(actualLen, src.position());
    }

    @Test
    public void testByteReadToChannelRestoresLimitOnError() {
        ByteBuffer src = ByteBuffer.allocate(10);
        src.position(2);
        src.limit(8);
        WritableByteChannel failing = new WritableByteChannel() {

            @Override
            public int write(ByteBuffer buffer) throws IOException {
                buffer.get();
                throw new IOException("test");
            }

            @Override
            public boolean isOpen() {
                return true;
            }

            @Override
            public void close() {
            }
        };
        assertThrows(IORuntimeException.class, () -> BufferKit.readTo(src, failing, 3));
        assertEquals(8, src.limit());
        assertEquals(3, src.position());
    }

    @ParameterizedTest
    @MethodSource("totalAndFlagArgs")
    public void testByteReadToStreamAll(int totalSize, boolean direct) {
        byte[] data = randomBytes(totalSize);
        BytesBuilder builder = new BytesBuilder();
        ByteBuffer src = direct ? BufferKit.copyDirect(data) : ByteBuffer.wrap(data);
        assertEquals(totalSize == 0 ? -1 : totalSize, BufferKit.readTo(src, builder));
        assertArrayEquals(data, builder.toByteArray());
        assertEquals(src.limit(), src.position());
    }

    @ParameterizedTest
    @MethodSource("streamReadArgs")
    public void testByteReadToStream(int totalSize, int readSize, boolean direct) {
        int actualLen = Math.min(totalSize, readSize);
        byte[] data = randomBytes(totalSize);
        BytesBuilder builder = new BytesBuilder();
        ByteBuffer src = direct ? BufferKit.copyDirect(data) : ByteBuffer.wrap(data);
        assertEquals(actualReadSize(totalSize, readSize), BufferKit.readTo(src, builder, readSize));
        assertArrayEquals(Arrays.copyOf(data, actualLen), builder.toByteArray());
        assertEquals(actualLen, src.position());
    }

    @Test
    public void testByteString() {
        String hello = "hello";
        byte[] bytes = hello.getBytes(CharsKit.defaultCharset());
        assertEquals(hello, BufferKit.string(ByteBuffer.wrap(bytes)));
        assertNull(BufferKit.string(ByteBuffer.allocate(0)));
    }

    @ParameterizedTest
    @MethodSource("byteReadInvalidLengthArgs")
    public void testByteReadInvalidLength(Executable executable) {
        assertThrows(IllegalArgumentException.class, executable);
    }

    @ParameterizedTest
    @MethodSource("byteReadIoErrorArgs")
    public void testByteReadIoError(Executable executable) {
        assertThrows(IORuntimeException.class, executable);
    }

    @ParameterizedTest
    @MethodSource("readTotalArgs")
    public void testCharReadAll(int totalSize) {
        char[] data = randomChars(totalSize);
        CharBuffer src = CharBuffer.wrap(data);
        char[] ret = BufferKit.read(src);
        if (totalSize == 0) {
            assertNull(ret);
        } else {
            assertArrayEquals(data, ret);
        }
        assertEquals(src.limit(), src.position());
    }

    @ParameterizedTest
    @MethodSource("readArgs")
    public void testCharRead(int totalSize, int readSize) {
        int actualLen = Math.min(totalSize, readSize);
        char[] data = randomChars(totalSize);
        CharBuffer src = CharBuffer.wrap(data);
        char[] ret = BufferKit.read(src, readSize);
        if (totalSize == 0 && readSize != 0) {
            assertNull(ret);
        } else {
            assertArrayEquals(Arrays.copyOf(data, actualLen), ret);
        }
        assertEquals(actualLen, src.position());
    }

    @ParameterizedTest
    @MethodSource("readArgs")
    public void testCharString(int totalSize, int readSize) {
        int actualLen = Math.min(totalSize, readSize);
        char[] data = randomChars(totalSize);
        CharBuffer src = CharBuffer.wrap(data);
        String str = BufferKit.string(src);
        if (totalSize == 0) {
            assertNull(str);
        } else {
            assertEquals(new String(data), str);
        }
        assertEquals(src.limit(), src.position());
        src.clear();
        str = BufferKit.string(src, readSize);
        if (totalSize == 0 && readSize != 0) {
            assertNull(str);
        } else {
            assertEquals(new String(Arrays.copyOf(data, actualLen)), str);
        }
        assertEquals(actualLen, src.position());
    }

    @ParameterizedTest
    @MethodSource("readArgs")
    public void testCharReadToArray(int totalSize, int readSize) {
        int actualLen = Math.min(totalSize, readSize);
        char[] data = randomChars(totalSize);
        CharBuffer src = CharBuffer.wrap(data);
        char[] dst = new char[readSize];
        assertEquals(actualReadSize(totalSize, readSize), BufferKit.readTo(src, dst));
        assertArrayEquals(Arrays.copyOf(data, actualLen), Arrays.copyOf(dst, actualLen));
        assertEquals(actualLen, src.position());
        src.clear();
        dst = new char[readSize];
        assertEquals(actualReadSize(totalSize, readSize), BufferKit.readTo(src, dst, 0, readSize));
        assertArrayEquals(Arrays.copyOf(data, actualLen), Arrays.copyOf(dst, actualLen));
        assertEquals(actualLen, src.position());
    }

    @ParameterizedTest
    @MethodSource("readArgs")
    public void testCharReadToBuffer(int totalSize, int readSize) {
        int actualLen = Math.min(totalSize, readSize);
        char[] data = randomChars(totalSize);
        CharBuffer src = CharBuffer.wrap(data);
        char[] dstData = new char[readSize];
        CharBuffer dst = CharBuffer.wrap(dstData);
        assertEquals(actualReadSize(totalSize, readSize), BufferKit.readTo(src, dst));
        assertArrayEquals(Arrays.copyOf(data, actualLen), Arrays.copyOf(dstData, actualLen));
        assertEquals(actualLen, src.position());
        assertEquals(actualLen, dst.position());
        src.clear();
        dstData = new char[readSize];
        dst = CharBuffer.wrap(dstData);
        assertEquals(actualReadSize(totalSize, readSize), BufferKit.readTo(src, dst, readSize));
        assertArrayEquals(Arrays.copyOf(data, actualLen), Arrays.copyOf(dstData, actualLen));
        assertEquals(actualLen, src.position());
        assertEquals(actualLen, dst.position());
        src.clear();
        dst = CharBuffer.allocate(0);
        assertEquals(0, BufferKit.readTo(src, dst, readSize));
        assertEquals(0, src.position());
    }

    @ParameterizedTest
    @MethodSource("totalAndFlagArgs")
    public void testCharReadToAppenderAll(int totalSize, boolean direct) {
        char[] data = randomChars(totalSize);
        CharArrayWriter builder = new CharArrayWriter();
        CharBuffer src = direct ? BufferKit.copyDirect(data) : CharBuffer.wrap(data);
        assertEquals(totalSize == 0 ? -1 : totalSize, BufferKit.readTo(src, builder));
        assertArrayEquals(data, builder.toCharArray());
        assertEquals(src.limit(), src.position());
    }

    @ParameterizedTest
    @MethodSource("charReadToAppenderArgs")
    public void testCharReadToAppender(int totalSize, int readSize, boolean direct) {
        int actualLen = Math.min(totalSize, readSize);
        char[] data = randomChars(totalSize);
        CharArrayWriter builder = new CharArrayWriter();
        CharBuffer src = direct ? BufferKit.copyDirect(data) : CharBuffer.wrap(data);
        assertEquals(actualReadSize(totalSize, readSize), BufferKit.readTo(src, builder, readSize));
        assertArrayEquals(Arrays.copyOf(data, actualLen), builder.toCharArray());
        assertEquals(actualLen, src.position());
    }

    @ParameterizedTest
    @MethodSource("charReadInvalidLengthArgs")
    public void testCharReadInvalidLength(Executable executable) {
        assertThrows(IllegalArgumentException.class, executable);
    }

    @ParameterizedTest
    @MethodSource("charReadIoErrorArgs")
    public void testCharReadIoError(Executable executable) {
        assertThrows(IORuntimeException.class, executable);
    }

    @Test
    public void testWrite() {
        String str = "hello world";
        byte[] strBytes = str.getBytes(CharsKit.defaultCharset());
        ByteBuffer dst = ByteBuffer.allocate(strBytes.length);
        BufferKit.write(str, dst);
        dst.flip();
        assertEquals(str, BufferKit.string(dst));
    }

    @Test
    public void testWriteError() {
        String str = "hello world";
        ByteBuffer dst = ByteBuffer.allocate(10);
        assertThrows(IORuntimeException.class, () -> BufferKit.write(str, dst));
    }

    @Test
    public void testByteUpdaterBufferUpdate() throws Exception {
        ByteUpdater updater = (src, srcOff, len, dst, dstOff) -> {
            System.arraycopy(src, srcOff, dst, dstOff, len);
            return len;
        };
        ByteBuffer src = ByteBuffer.wrap(new byte[]{1, 2, 3});
        ByteBuffer dst = ByteBuffer.allocate(3);
        assertEquals(3, updater.update(src, dst));
        assertArrayEquals(new byte[]{1, 2, 3}, dst.array());
        assertEquals(3, src.position());
        assertEquals(3, dst.position());
    }

    @Test
    public void testCharUpdaterBufferUpdate() throws Exception {
        CharUpdater updater = (src, srcOff, len, dst, dstOff) -> {
            System.arraycopy(src, srcOff, dst, dstOff, len);
            return len;
        };
        CharBuffer src = CharBuffer.wrap(new char[]{'a', 'b', 'c'});
        CharBuffer dst = CharBuffer.allocate(3);
        assertEquals(3, updater.update(src, dst));
        assertArrayEquals(new char[]{'a', 'b', 'c'}, dst.array());
        assertEquals(3, src.position());
        assertEquals(3, dst.position());
    }

    @ParameterizedTest
    @MethodSource("processArgs")
    public void testByteUpdate(int size, boolean srcDirect, boolean dstDirect) {
        ByteUpdater updater = (src, srcOff, len, dst, dstOff) -> {
            System.arraycopy(src, srcOff, dst, dstOff, len);
            System.arraycopy(src, srcOff, dst, dstOff + len, len);
            return len * 2;
        };
        byte[] data = randomBytes(size);
        byte[] expected = new byte[size * 2];
        System.arraycopy(data, 0, expected, 0, size);
        System.arraycopy(data, 0, expected, size, size);
        ByteBuffer src = srcDirect ? BufferKit.copyDirect(data) : ByteBuffer.wrap(data);
        ByteBuffer dst = dstDirect ? ByteBuffer.allocateDirect(size * 2) : ByteBuffer.allocate(size * 2);
        assertEquals(size * 2, BufferKit.update(src, dst, updater));
        assertEquals(size, src.position());
        assertEquals(size * 2, dst.position());
        dst.flip();
        assertArrayEquals(size == 0 ? null : expected, BufferKit.read(dst));
    }

    @ParameterizedTest
    @MethodSource("processArgs")
    public void testCharUpdate(int size, boolean srcDirect, boolean dstDirect) {
        CharUpdater updater = (src, srcOff, len, dst, dstOff) -> {
            System.arraycopy(src, srcOff, dst, dstOff, len);
            System.arraycopy(src, srcOff, dst, dstOff + len, len);
            return len * 2;
        };
        char[] data = randomChars(size);
        char[] expected = new char[size * 2];
        System.arraycopy(data, 0, expected, 0, size);
        System.arraycopy(data, 0, expected, size, size);
        CharBuffer src = srcDirect ? BufferKit.copyDirect(data) : CharBuffer.wrap(data);
        CharBuffer dst = dstDirect ? BufferKit.directCharBuffer(size * 2) : CharBuffer.allocate(size * 2);
        assertEquals(size * 2, BufferKit.update(src, dst, updater));
        assertEquals(size, src.position());
        assertEquals(size * 2, dst.position());
        dst.flip();
        assertArrayEquals(size == 0 ? null : expected, BufferKit.read(dst));
    }

    @Test
    public void testByteUpdateError() {
        ByteBuffer src = ByteBuffer.wrap(new byte[]{1});
        ByteBuffer dst = ByteBuffer.allocate(2);
        assertThrows(IORuntimeException.class, () ->
            BufferKit.update(src, dst, (s, srcOff, len, d, dstOff) -> {
                throw new Exception();
            })
        );
    }

    @Test
    public void testCharUpdateError() {
        CharBuffer src = CharBuffer.wrap(new char[]{'a'});
        CharBuffer dst = CharBuffer.allocate(2);
        assertThrows(IORuntimeException.class, () ->
            BufferKit.update(src, dst, (s, srcOff, len, d, dstOff) -> {
                throw new Exception();
            })
        );
    }

    private static Stream<Arguments> sliceArgs() {
        return Stream.of(
            Arguments.of(0, 0, 0),
            Arguments.of(1024, 0, 0),
            Arguments.of(1024, 111, 0),
            Arguments.of(1024, 0, 111),
            Arguments.of(1024, 111, 111),
            Arguments.of(1024, 111, 222)
        );
    }

    private static Stream<Arguments> sliceLengthArgs() {
        return Stream.of(
            Arguments.of(0, 0),
            Arguments.of(1024, 0),
            Arguments.of(1024, 111),
            Arguments.of(1024, 222)
        );
    }

    private static Stream<Arguments> readTotalArgs() {
        return Stream.of(
            Arguments.of(0),
            Arguments.of(64),
            Arguments.of(128)
        );
    }

    private static Stream<Arguments> totalAndFlagArgs() {
        return readTotalArgs().flatMap(args -> {
            Object[] values = args.get();
            return Stream.of(
                Arguments.of(values[0], false),
                Arguments.of(values[0], true)
            );
        });
    }

    private static Stream<Executable> sliceInvalidLengthArgs() {
        return Stream.of(
            () -> BufferKit.slice(ByteBuffer.allocate(100), -1),
            () -> BufferKit.slice(CharBuffer.allocate(100), -1),
            () -> {
                ByteBuffer buffer = ByteBuffer.allocate(10);
                buffer.limit(5);
                BufferKit.slice(buffer, 6);
            },
            () -> {
                CharBuffer buffer = CharBuffer.allocate(10);
                buffer.limit(5);
                BufferKit.slice(buffer, 6);
            }
        );
    }

    private static Stream<Executable> sliceInvalidBoundsArgs() {
        return Stream.of(
            () -> BufferKit.slice(ByteBuffer.allocate(100), 0, -1),
            () -> BufferKit.slice(ByteBuffer.allocate(100), -1, 0),
            () -> BufferKit.slice(ByteBuffer.allocate(100), 50, 51),
            () -> BufferKit.slice(CharBuffer.allocate(100), 0, -1),
            () -> BufferKit.slice(CharBuffer.allocate(100), -1, 0),
            () -> BufferKit.slice(CharBuffer.allocate(100), 50, 51)
        );
    }

    private static Stream<Arguments> readArgs() {
        return Stream.of(
            Arguments.of(0, 0),
            Arguments.of(64, 0),
            Arguments.of(0, 64),
            Arguments.of(64, 64),
            Arguments.of(128, 64),
            Arguments.of(64, 128)
        );
    }

    private static Stream<Arguments> channelReadArgs() {
        return readArgs().flatMap(args -> Stream.of(
            Arguments.of(args.get()[0], args.get()[1], false),
            Arguments.of(args.get()[0], args.get()[1], true)
        ));
    }

    private static Stream<Arguments> streamReadArgs() {
        return readArgs().flatMap(args -> Stream.of(
            Arguments.of(args.get()[0], args.get()[1], false),
            Arguments.of(args.get()[0], args.get()[1], true)
        ));
    }

    private static Stream<Arguments> charReadToAppenderArgs() {
        return readArgs().flatMap(args -> Stream.of(
            Arguments.of(args.get()[0], args.get()[1], false),
            Arguments.of(args.get()[0], args.get()[1], true)
        ));
    }

    private static Stream<Arguments> processArgs() {
        return Stream.of(0, 64, 111).flatMap(size -> Stream.of(
            Arguments.of(size, false, false),
            Arguments.of(size, false, true),
            Arguments.of(size, true, false),
            Arguments.of(size, true, true)
        ));
    }

    private static Stream<Executable> byteReadInvalidLengthArgs() {
        return Stream.of(
            () -> BufferKit.read(ByteBuffer.allocate(1), -1),
            () -> BufferKit.readTo(ByteBuffer.allocate(1), ByteBuffer.allocate(1), -1),
            () -> BufferKit.readTo(
                ByteBuffer.allocate(1), Channels.newChannel(new ByteArrayOutputStream()), -1),
            () -> BufferKit.readTo(ByteBuffer.allocate(1), new ByteArrayOutputStream(), -1)
        );
    }

    private static Stream<Executable> byteReadIoErrorArgs() {
        return Stream.of(
            () -> BufferKit.readTo(
                ByteBuffer.allocate(1), Channels.newChannel(new ThrowingOutputStream())),
            () -> BufferKit.readTo(
                ByteBuffer.allocate(1), Channels.newChannel(new ThrowingOutputStream()), 1),
            () -> BufferKit.readTo(ByteBuffer.allocate(1), new ThrowingOutputStream()),
            () -> BufferKit.readTo(ByteBuffer.allocate(1), ByteBuffer.allocate(1).asReadOnlyBuffer()),
            () -> BufferKit.readTo(
                ByteBuffer.allocate(1), ByteBuffer.allocate(1).asReadOnlyBuffer(), 1)
        );
    }

    private static Stream<Executable> charReadInvalidLengthArgs() {
        return Stream.of(
            () -> BufferKit.read(CharBuffer.allocate(1), -1),
            () -> BufferKit.readTo(CharBuffer.allocate(1), CharBuffer.allocate(1), -1),
            () -> BufferKit.readTo(CharBuffer.allocate(1), new CharArrayWriter(), -1)
        );
    }

    private static Stream<Executable> charReadIoErrorArgs() {
        return Stream.of(
            () -> BufferKit.readTo(CharBuffer.allocate(1), new ThrowingAppender()),
            () -> BufferKit.readTo(CharBuffer.allocate(1), CharBuffer.allocate(1).asReadOnlyBuffer()),
            () -> BufferKit.readTo(
                CharBuffer.allocate(1), CharBuffer.allocate(1).asReadOnlyBuffer(), 1)
        );
    }

    private static int actualReadSize(int totalSize, int readSize) {
        if (totalSize == 0) {
            return readSize == 0 ? 0 : -1;
        }
        return Math.min(totalSize, readSize);
    }
}
