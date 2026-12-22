package tests.core.io;

import internal.test.io.scripted.ScriptedInputStream;
import internal.test.io.scripted.ScriptedOp;
import internal.test.throwing.ThrowingAppender;
import internal.test.throwing.ThrowingOutputStream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import space.sunqian.annotation.Nonnull;
import space.sunqian.fj.base.bytes.BytesBuilder;
import space.sunqian.fj.base.chars.CharsKit;
import space.sunqian.fj.io.AbstractWriter;
import space.sunqian.fj.io.ByteIO;
import space.sunqian.fj.io.CharIO;
import space.sunqian.fj.io.IOKit;
import space.sunqian.fj.io.IORuntimeException;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.CharArrayReader;
import java.io.CharArrayWriter;
import java.io.Closeable;
import java.io.Flushable;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.StringWriter;
import java.io.Writer;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.channels.Channels;
import java.nio.channels.ReadableByteChannel;
import java.nio.channels.WritableByteChannel;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.stream.Stream;

import static internal.test.FjTester.randomBytes;
import static internal.test.FjTester.randomChars;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class IOTest {

    private static final String READ_TEXT = new String(randomChars(1024));
    private static final String WRITE_BYTES_TEXT = new String(randomChars(16));
    private static final String WRITE_CHARS_TEXT = "abc";
    private static final String WRITE_STRING = "hello world";
    private static final String STRING_TEXT = new String(randomChars(16, 'a', 'z'));

    private static byte[] readData() {
        return READ_TEXT.getBytes(CharsKit.defaultCharset());
    }

    private static char[] readChars() {
        return READ_TEXT.toCharArray();
    }

    private static byte[] writeBytes() {
        return WRITE_BYTES_TEXT.getBytes(CharsKit.defaultCharset());
    }

    private static char[] writeChars() {
        return WRITE_CHARS_TEXT.toCharArray();
    }

    private static byte[] writeStringBytes() {
        return WRITE_STRING.getBytes(CharsKit.defaultCharset());
    }

    private static char[] stringChars() {
        return STRING_TEXT.toCharArray();
    }

    private static byte[] stringBytes() {
        return STRING_TEXT.getBytes(CharsKit.defaultCharset());
    }
    private static final ReadableByteChannel EMPTY_CHANNEL = new ReadableByteChannel() {

        @Override
        public int read(ByteBuffer dst) {
            return 0;
        }

        @Override
        public boolean isOpen() {
            return false;
        }

        @Override
        public void close() {
        }
    };

    @Test
    public void testReadBytesFromInputStream() throws Exception {
        assertArrayEquals(readData(), IOKit.read(new ByteArrayInputStream(readData())));
    }

    @Test
    public void testReadBytesLenFromInputStream() throws Exception {
        assertArrayEquals(
            Arrays.copyOf(readData(), 5),
            IOKit.read(new ByteArrayInputStream(readData()), 5)
        );
    }

    @Test
    public void testReadBytesFromChannel() throws Exception {
        assertEquals(
            ByteBuffer.wrap(readData()),
            IOKit.read(Channels.newChannel(new ByteArrayInputStream(readData())))
        );
    }

    @Test
    public void testReadBytesLenFromChannel() throws Exception {
        assertEquals(
            ByteBuffer.wrap(Arrays.copyOf(readData(), 5)),
            IOKit.read(Channels.newChannel(new ByteArrayInputStream(readData())), 5)
        );
    }

    @ParameterizedTest
    @MethodSource("byteReadToBuilderOps")
    public void testReadToBytesToBuilder(ByteReadToBuilderOp op) throws Exception {
        BytesBuilder builder = new BytesBuilder();
        assertEquals(readData().length, op.run(readData(), builder));
        assertArrayEquals(readData(), builder.toByteArray());
    }

    @ParameterizedTest
    @MethodSource("byteReadToArrayOps")
    public void testReadToBytesToArray(ByteReadToArrayOp op) throws Exception {
        byte[] dst = new byte[readData().length];
        assertEquals(readData().length, op.run(readData(), dst));
        assertArrayEquals(readData(), dst);
    }

    @ParameterizedTest
    @MethodSource("byteReadToBufferOps")
    public void testReadToBytesToBuffer(ByteReadToBufferOp op) throws Exception {
        ByteBuffer dst = ByteBuffer.allocate(readData().length);
        assertEquals(readData().length, op.run(readData(), dst));
        assertArrayEquals(readData(), dst.array());
    }

    @Test
    public void testReadCharsFromReader() throws Exception {
        assertArrayEquals(readChars(), IOKit.read(new CharArrayReader(readChars())));
    }

    @Test
    public void testReadCharsLenFromReader() throws Exception {
        assertArrayEquals(
            Arrays.copyOf(readChars(), 5),
            IOKit.read(new CharArrayReader(readChars()), 5)
        );
    }

    @Test
    public void testStringFromReader() throws Exception {
        assertEquals(new String(readChars()), IOKit.string(new CharArrayReader(readChars())));
    }

    @Test
    public void testStringLenFromReader() throws Exception {
        assertEquals(
            new String(Arrays.copyOf(readChars(), 5)),
            IOKit.string(new CharArrayReader(readChars()), 5)
        );
    }

    @ParameterizedTest
    @MethodSource("charReadToBuilderOps")
    public void testReadToCharsToBuilder(CharReadToBuilderOp op) throws Exception {
        CharArrayWriter builder = new CharArrayWriter();
        assertEquals(readChars().length, op.run(readChars(), builder));
        assertArrayEquals(readChars(), builder.toCharArray());
    }

    @ParameterizedTest
    @MethodSource("charReadToArrayOps")
    public void testReadToCharsToArray(CharReadToArrayOp op) throws Exception {
        char[] dst = new char[readChars().length];
        assertEquals(readChars().length, op.run(readChars(), dst));
        assertArrayEquals(readChars(), dst);
    }

    @ParameterizedTest
    @MethodSource("charReadToBufferOps")
    public void testReadToCharsToBuffer(CharReadToBufferOp op) throws Exception {
        CharBuffer dst = CharBuffer.allocate(readChars().length);
        assertEquals(readChars().length, op.run(readChars(), dst));
        assertArrayEquals(readChars(), dst.array());
    }

    @Test
    public void testWriteBytesToStream() throws Exception {
        ByteArrayOutputStream dst = new ByteArrayOutputStream();
        IOKit.write(writeBytes(), dst);
        assertArrayEquals(writeBytes(), dst.toByteArray());
    }

    @Test
    public void testWriteBytesRangeToStream() throws Exception {
        ByteArrayOutputStream dst = new ByteArrayOutputStream();
        IOKit.write(writeBytes(), 2, 10, dst);
        assertArrayEquals(Arrays.copyOfRange(writeBytes(), 2, 12), dst.toByteArray());
    }

    @Test
    public void testWriteBufferToStream() throws Exception {
        ByteArrayOutputStream dst = new ByteArrayOutputStream();
        IOKit.write(ByteBuffer.wrap(writeBytes()), dst);
        assertArrayEquals(writeBytes(), dst.toByteArray());
    }

    @Test
    public void testWriteBytesToChannel() throws Exception {
        ByteArrayOutputStream dst = new ByteArrayOutputStream();
        IOKit.write(writeBytes(), Channels.newChannel(dst));
        assertArrayEquals(writeBytes(), dst.toByteArray());
    }

    @Test
    public void testWriteBytesRangeToChannel() throws Exception {
        ByteArrayOutputStream dst = new ByteArrayOutputStream();
        IOKit.write(writeBytes(), 2, 10, Channels.newChannel(dst));
        assertArrayEquals(Arrays.copyOfRange(writeBytes(), 2, 12), dst.toByteArray());
    }

    @Test
    public void testWriteBufferToChannel() throws Exception {
        ByteArrayOutputStream dst = new ByteArrayOutputStream();
        IOKit.write(ByteBuffer.wrap(writeBytes()), Channels.newChannel(dst));
        assertArrayEquals(writeBytes(), dst.toByteArray());
    }

    @ParameterizedTest
    @MethodSource("writeBytesErrorArgs")
    public void testWriteBytesError(Executable executable) {
        assertThrows(IORuntimeException.class, executable);
    }

    @Test
    public void testWriteStringToStream() throws Exception {
        ByteArrayOutputStream dst = new ByteArrayOutputStream();
        IOKit.write(WRITE_STRING, dst);
        assertArrayEquals(writeStringBytes(), dst.toByteArray());
    }

    @Test
    public void testWriteStringCharsetToStream() throws Exception {
        ByteArrayOutputStream dst = new ByteArrayOutputStream();
        IOKit.write(WRITE_STRING, CharsKit.defaultCharset(), dst);
        assertArrayEquals(writeStringBytes(), dst.toByteArray());
    }

    @Test
    public void testWriteStringToChannel() throws Exception {
        ByteArrayOutputStream dst = new ByteArrayOutputStream();
        IOKit.write(WRITE_STRING, Channels.newChannel(dst));
        assertArrayEquals(writeStringBytes(), dst.toByteArray());
    }

    @Test
    public void testWriteStringCharsetToChannel() throws Exception {
        ByteArrayOutputStream dst = new ByteArrayOutputStream();
        IOKit.write(WRITE_STRING, CharsKit.defaultCharset(), Channels.newChannel(dst));
        assertArrayEquals(writeStringBytes(), dst.toByteArray());
    }

    @ParameterizedTest
    @MethodSource("writeStringErrorArgs")
    public void testWriteStringError(Executable executable) {
        assertThrows(IORuntimeException.class, executable);
    }

    @Test
    public void testWriteCharsToAppender() throws Exception {
        CharArrayWriter appender = new CharArrayWriter();
        IOKit.write(readChars(), appender);
        assertArrayEquals(readChars(), appender.toCharArray());
    }

    @Test
    public void testWriteCharsRangeToAppender() throws Exception {
        CharArrayWriter appender = new CharArrayWriter();
        IOKit.write(readChars(), 33, 99, appender);
        assertArrayEquals(Arrays.copyOfRange(readChars(), 33, 132), appender.toCharArray());
    }

    @Test
    public void testWriteCharsToCustomAppender() throws Exception {
        RecordingAppendable appender = new RecordingAppendable();
        IOKit.write(readChars(), appender);
        assertArrayEquals(readChars(), appender.toCharArray());
    }

    @Test
    public void testWriteCharsRangeToCustomAppender() throws Exception {
        RecordingAppendable appender = new RecordingAppendable();
        IOKit.write(readChars(), 33, 99, appender);
        assertArrayEquals(Arrays.copyOfRange(readChars(), 33, 132), appender.toCharArray());
    }

    @Test
    public void testWriteCharsError() {
        assertThrows(IORuntimeException.class, () ->
            IOKit.write(readChars(), new ThrowingAppender()));
    }

    @Test
    public void testStringNoCharsetFromInputStream() throws Exception {
        InputStream in = new ByteArrayInputStream(stringBytes());
        assertEquals(new String(stringChars()), IOKit.string(in));
        assertNull(IOKit.string(in));
    }

    @Test
    public void testStringNoCharsetFromChannel() throws Exception {
        ReadableByteChannel ch = Channels.newChannel(new ByteArrayInputStream(stringBytes()));
        assertEquals(new String(stringChars()), IOKit.string(ch));
        assertNull(IOKit.string(ch));
    }

    @Test
    public void testAvailableStringNoCharsetFromStream() throws Exception {
        ScriptedInputStream tin = new ScriptedInputStream(stringBytes());
        tin.nextOp(ScriptedOp.readZero(), 99);
        assertEquals("", IOKit.availableString(tin));
        tin.nextOp(ScriptedOp.normal());
        assertEquals(new String(stringChars()), IOKit.availableString(tin));
        assertNull(IOKit.availableString(tin));
    }

    @Test
    public void testAvailableStringNoCharsetFromChannel() throws Exception {
        assertEquals("", IOKit.availableString(EMPTY_CHANNEL));
        ReadableByteChannel tch2 = Channels.newChannel(new ByteArrayInputStream(stringBytes()));
        assertEquals(new String(stringChars()), IOKit.availableString(tch2));
        assertNull(IOKit.availableString(tch2));
    }

    @Test
    public void testStringWithCharsetFromInputStream() throws Exception {
        InputStream in = new ByteArrayInputStream(stringBytes());
        assertEquals(new String(stringChars()), IOKit.string(in, CharsKit.defaultCharset()));
        assertNull(IOKit.string(in, CharsKit.defaultCharset()));
    }

    @Test
    public void testStringWithCharsetFromChannel() throws Exception {
        ReadableByteChannel ch = Channels.newChannel(new ByteArrayInputStream(stringBytes()));
        assertEquals(new String(stringChars()), IOKit.string(ch, CharsKit.defaultCharset()));
        assertNull(IOKit.string(ch, CharsKit.defaultCharset()));
    }

    @Test
    public void testAvailableStringWithCharsetFromStream() throws Exception {
        ScriptedInputStream tin = new ScriptedInputStream(stringBytes());
        tin.nextOp(ScriptedOp.readZero(), 99);
        assertEquals("", IOKit.availableString(tin, CharsKit.defaultCharset()));
        tin.nextOp(ScriptedOp.normal());
        assertEquals(new String(stringChars()), IOKit.availableString(tin, CharsKit.defaultCharset()));
        assertNull(IOKit.availableString(tin, CharsKit.defaultCharset()));
    }

    @Test
    public void testAvailableStringWithCharsetFromChannel() throws Exception {
        assertEquals("", IOKit.availableString(EMPTY_CHANNEL, CharsKit.defaultCharset()));
        ReadableByteChannel tch2 = Channels.newChannel(new ByteArrayInputStream(stringBytes()));
        assertEquals(new String(stringChars()), IOKit.availableString(tch2, CharsKit.defaultCharset()));
        assertNull(IOKit.availableString(tch2, CharsKit.defaultCharset()));
    }

    @Test
    public void testReadBytesAll() throws Exception {
        ByteArrayInputStream in = new ByteArrayInputStream(readData());
        ReadableByteChannel channel = Channels.newChannel(in);
        assertArrayEquals(readData(), IOKit.readBytes(channel));
        assertNull(IOKit.readBytes(channel));
    }

    @Test
    public void testReadBytesLen() throws Exception {
        byte[] data = Arrays.copyOf(readData(), 128);
        ByteArrayInputStream in = new ByteArrayInputStream(data);
        ReadableByteChannel channel = Channels.newChannel(in);
        assertArrayEquals(Arrays.copyOf(data, 64), IOKit.readBytes(channel, 64));
        assertArrayEquals(Arrays.copyOfRange(data, 64, 128), IOKit.readBytes(channel, 64));
        assertNull(IOKit.readBytes(channel, 64));
    }

    @Test
    public void testAvailableBytesAll() throws Exception {
        ByteArrayInputStream in = new ByteArrayInputStream(readData());
        ReadableByteChannel channel = Channels.newChannel(in);
        assertArrayEquals(readData(), IOKit.availableBytes(channel));
        assertNull(IOKit.availableBytes(channel));
    }

    @Test
    public void testAvailableBytesLen() throws Exception {
        byte[] data = Arrays.copyOf(readData(), 128);
        ByteArrayInputStream in = new ByteArrayInputStream(data);
        ReadableByteChannel channel = Channels.newChannel(in);
        assertArrayEquals(Arrays.copyOf(data, 64), IOKit.availableBytes(channel, 64));
        assertArrayEquals(Arrays.copyOfRange(data, 64, 128), IOKit.availableBytes(channel, 64));
        assertNull(IOKit.availableBytes(channel, 64));
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    public void testAvailableBytesEmptyChannel(boolean withLen) throws Exception {
        ReadableByteChannel zch = new ReadableByteChannel() {

            @Override
            public int read(ByteBuffer dst) {
                return 0;
            }

            @Override
            public boolean isOpen() {
                return true;
            }

            @Override
            public void close() {
            }
        };
        byte[] result = withLen ? IOKit.availableBytes(zch, 1) : IOKit.availableBytes(zch);
        assertArrayEquals(new byte[0], result);
    }

    @Test
    public void testCloseCloseableSuccess() {
        assertDoesNotThrow(() -> IOKit.close((Closeable) () -> {
        }));
    }

    @Test
    public void testCloseAutoCloseableSuccess() {
        assertDoesNotThrow(() -> IOKit.close((AutoCloseable) () -> {
        }));
    }

    @Test
    public void testCloseCloseableError() {
        assertThrows(IORuntimeException.class, () -> {
            IOKit.close((Closeable) () -> {
                throw new IOException();
            });
        });
    }

    @ParameterizedTest
    @MethodSource("closeAutoCloseableErrorArgs")
    public void testCloseAutoCloseableError(Executable executable) {
        assertThrows(IORuntimeException.class, executable);
    }

    @Test
    public void testFlushSuccess() {
        assertDoesNotThrow(() -> IOKit.flush((Flushable) () -> {
        }));
    }

    @Test
    public void testFlushError() {
        assertThrows(IORuntimeException.class, () -> {
            IOKit.flush((Flushable) () -> {
                throw new IOException();
            });
        });
    }

    @Test
    public void testWrapWriterAppendable() throws Exception {
        StringBuilder sb = new StringBuilder();
        Writer writer = IOKit.wrapWriter(sb);
        writer.close();
        writer.flush();
        writer.write("abc");
        assertNotSame(sb, writer);
        assertEquals("abc", sb.toString());
    }

    @Test
    public void testWrapWriterWriter() throws Exception {
        StringBuilder sb = new StringBuilder();
        Writer writer = IOKit.wrapWriter(sb);
        writer.close();
        writer.flush();
        writer.write("abc");
        IOKit.wrapWriter(writer).write("abc");
        assertSame(writer, IOKit.wrapWriter(writer));
        assertEquals("abcabc", sb.toString());
    }

    @ParameterizedTest
    @MethodSource("ioRuntimeExceptionArgs")
    public void testIORuntimeException(Executable executable) {
        assertThrows(IORuntimeException.class, executable);
    }

    @ParameterizedTest
    @MethodSource("byteBufferReadArgs")
    public void testReadToWithBufferBytes(int dataSize, int bufSize, long expected, ByteBufferReadOp op)
        throws Exception {
        byte[] buf = new byte[bufSize];
        assertEquals(expected, op.run(dataSize, buf));
    }

    @ParameterizedTest
    @MethodSource("charBufferReadArgs")
    public void testReadToWithBufferChars(int dataSize, int bufSize, long expected, CharBufferReadOp op)
        throws Exception {
        char[] buf = new char[bufSize];
        assertEquals(expected, op.run(dataSize, buf));
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 0})
    public void testChannelReturningNoDataStops(int readResult) {
        ReadableByteChannel channel = new ReadableByteChannel() {

            @Override
            public int read(ByteBuffer dst) {
                return readResult;
            }

            @Override
            public boolean isOpen() {
                return true;
            }

            @Override
            public void close() {
            }
        };
        assertNull(IOKit.read(channel));
        assertNull(IOKit.read(channel, 5));
        assertEquals(-1L, IOKit.readTo(channel, new ByteArrayOutputStream()));
        assertEquals(-1L, IOKit.readTo(channel, new ByteArrayOutputStream(), 5));
        assertEquals(-1L, IOKit.readTo(channel, Channels.newChannel(new ByteArrayOutputStream())));
        assertEquals(
            -1L, IOKit.readTo(channel, Channels.newChannel(new ByteArrayOutputStream()), 5)
        );
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 0})
    public void testReadToChannelBufferRestoresLimitWhenNoData(int readResult) {
        ReadableByteChannel channel = new ReadableByteChannel() {

            @Override
            public int read(ByteBuffer dst) {
                return readResult;
            }

            @Override
            public boolean isOpen() {
                return true;
            }

            @Override
            public void close() {
            }
        };
        ByteBuffer dst = ByteBuffer.allocate(10);
        assertEquals(readResult, IOKit.readTo(channel, dst, 5));
        assertEquals(10, dst.limit());
        assertEquals(0, dst.position());
    }

    @Test
    public void testReadToChannelBufferRestoresLimitOnError() {
        ReadableByteChannel channel = new ReadableByteChannel() {

            @Override
            public int read(ByteBuffer dst) throws IOException {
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
        ByteBuffer dst = ByteBuffer.allocate(10);
        assertThrows(IORuntimeException.class, () -> IOKit.readTo(channel, dst, 5));
        assertEquals(10, dst.limit());
        assertEquals(0, dst.position());
    }

    @Test
    public void testByteIOWriteBytesToStream() throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ByteIO.defaultIO().write(writeBytes(), out);
        assertArrayEquals(writeBytes(), out.toByteArray());
    }

    @Test
    public void testByteIOWriteBytesRangeToStream() throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ByteIO.defaultIO().write(writeBytes(), 1, 2, out);
        assertArrayEquals(Arrays.copyOfRange(writeBytes(), 1, 3), out.toByteArray());
    }

    @Test
    public void testByteIOWriteBufferToStream() throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ByteIO.defaultIO().write(ByteBuffer.wrap(new byte[]{1, 2, 3, 4}), out);
        assertArrayEquals(new byte[]{1, 2, 3, 4}, out.toByteArray());
    }

    @Test
    public void testByteIOWriteBytesToChannel() throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ByteIO.defaultIO().write(writeBytes(), Channels.newChannel(out));
        assertArrayEquals(writeBytes(), out.toByteArray());
    }

    @Test
    public void testByteIOWriteBufferToChannel() throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ByteIO.defaultIO().write(
            ByteBuffer.wrap(new byte[]{1, 2, 3, 4}), Channels.newChannel(out));
        assertArrayEquals(new byte[]{1, 2, 3, 4}, out.toByteArray());
    }

    @Test
    public void testByteIOWriteStringToStream() throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ByteIO.defaultIO().write("abc", out);
        assertEquals("abc", out.toString(CharsKit.defaultCharset().name()));
    }

    @Test
    public void testByteIOWriteStringCharsetToStream() throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ByteIO.defaultIO().write("abc", StandardCharsets.UTF_8, out);
        assertEquals("abc", out.toString(StandardCharsets.UTF_8.name()));
    }

    @Test
    public void testByteIOWriteStringToChannel() throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ByteIO.defaultIO().write("abc", Channels.newChannel(out));
        assertEquals("abc", out.toString(CharsKit.defaultCharset().name()));
    }

    @Test
    public void testByteIOWriteStringCharsetToChannel() throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ByteIO.defaultIO().write("abc", StandardCharsets.UTF_8, Channels.newChannel(out));
        assertEquals("abc", out.toString(StandardCharsets.UTF_8.name()));
    }

    @Test
    public void testCharIOWriteCharsToAppendable() throws Exception {
        StringBuilder builder = new StringBuilder();
        CharIO.defaultIO().write(writeChars(), builder);
        assertEquals("abc", builder.toString());
    }

    @Test
    public void testCharIOWriteCharsRangeToAppendable() throws Exception {
        StringBuilder builder = new StringBuilder();
        CharIO.defaultIO().write(writeChars(), 1, 1, builder);
        assertEquals("b", builder.toString());
    }

    @Test
    public void testCharIOWriteCharsToWriter() throws Exception {
        StringWriter writer = new StringWriter();
        CharIO.defaultIO().write(writeChars(), writer);
        assertEquals("abc", writer.toString());
    }

    @Test
    public void testCharIOWriteStringToWriter() throws Exception {
        StringWriter writer = new StringWriter();
        CharIO.defaultIO().write("abc", writer);
        assertEquals("abc", writer.toString());
    }

    @Test
    public void testCharIOWriteStringToAppendable() throws Exception {
        StringBuilder builder = new StringBuilder();
        CharIO.defaultIO().write("abc", builder);
        assertEquals("abc", builder.toString());
    }

    @Test
    public void testCharIOWriteStringToAbstractWriter() throws Exception {
        char[] result = new char[3];
        Writer writer = new AbstractWriter() {
            @Override
            protected void doWrite(char @Nonnull [] cbuf, int off, int len) {
                System.arraycopy(cbuf, off, result, 0, len);
            }

            @Override
            public void close() {
            }

            @Override
            public void flush() {
            }
        };
        writer.write("abc");
        assertArrayEquals(writeChars(), result);
    }

    @Test
    public void testCharIOWriteStringRangeToAbstractWriter() throws Exception {
        char[] result = new char[3];
        Writer writer = new AbstractWriter() {
            @Override
            protected void doWrite(char @Nonnull [] cbuf, int off, int len) {
                System.arraycopy(cbuf, off, result, 0, len);
            }

            @Override
            public void close() {
            }

            @Override
            public void flush() {
            }
        };
        writer.write("abc", 1, 1);
        assertEquals('b', result[0]);
    }

    @ParameterizedTest
    @MethodSource("charWriterOverflowArgs")
    public void testCharIOWriteSmallBufferError(Executable executable) {
        assertThrows(IOException.class, executable);
    }

    @ParameterizedTest
    @MethodSource("charWriteThrowingAppenderArgs")
    public void testCharIOWriteThrowingAppenderError(Executable executable) {
        assertThrows(IORuntimeException.class, executable);
    }

    @ParameterizedTest
    @MethodSource("charWriteThrowingWriterArgs")
    public void testCharIOWriteThrowingWriterError(Executable executable) {
        assertThrows(IORuntimeException.class, executable);
    }

    private static Stream<ByteReadToBuilderOp> byteReadToBuilderOps() {
        return Stream.of(
            (ByteReadToBuilderOp) (data, builder) ->
                IOKit.readTo(new ByteArrayInputStream(data), builder),
            (ByteReadToBuilderOp) (data, builder) ->
                IOKit.readTo(new ByteArrayInputStream(data), Channels.newChannel(builder)),
            (ByteReadToBuilderOp) (data, builder) ->
                IOKit.readTo(Channels.newChannel(new ByteArrayInputStream(data)), builder),
            (ByteReadToBuilderOp) (data, builder) ->
                IOKit.readTo(
                    Channels.newChannel(new ByteArrayInputStream(data)),
                    Channels.newChannel(builder)
                ),
            (ByteReadToBuilderOp) (data, builder) ->
                IOKit.readTo(new ByteArrayInputStream(data), builder, data.length),
            (ByteReadToBuilderOp) (data, builder) ->
                IOKit.readTo(new ByteArrayInputStream(data), Channels.newChannel(builder), data.length),
            (ByteReadToBuilderOp) (data, builder) ->
                IOKit.readTo(Channels.newChannel(new ByteArrayInputStream(data)), builder, data.length),
            (ByteReadToBuilderOp) (data, builder) ->
                IOKit.readTo(
                    Channels.newChannel(new ByteArrayInputStream(data)),
                    Channels.newChannel(builder),
                    data.length
                )
        );
    }

    private static Stream<ByteReadToArrayOp> byteReadToArrayOps() {
        return Stream.of(
            (ByteReadToArrayOp) (data, dst) ->
                IOKit.readTo(new ByteArrayInputStream(data), dst),
            (ByteReadToArrayOp) (data, dst) ->
                IOKit.readTo(Channels.newChannel(new ByteArrayInputStream(data)), dst),
            (ByteReadToArrayOp) (data, dst) ->
                IOKit.readTo(new ByteArrayInputStream(data), dst, 0, dst.length),
            (ByteReadToArrayOp) (data, dst) ->
                IOKit.readTo(
                    Channels.newChannel(new ByteArrayInputStream(data)), dst, 0, dst.length)
        );
    }

    private static Stream<ByteReadToBufferOp> byteReadToBufferOps() {
        return Stream.of(
            (ByteReadToBufferOp) (data, dst) ->
                IOKit.readTo(new ByteArrayInputStream(data), dst),
            (ByteReadToBufferOp) (data, dst) ->
                IOKit.readTo(Channels.newChannel(new ByteArrayInputStream(data)), dst),
            (ByteReadToBufferOp) (data, dst) ->
                IOKit.readTo(new ByteArrayInputStream(data), dst, data.length),
            (ByteReadToBufferOp) (data, dst) ->
                IOKit.readTo(
                    Channels.newChannel(new ByteArrayInputStream(data)), dst, data.length)
        );
    }

    private static Stream<CharReadToBuilderOp> charReadToBuilderOps() {
        return Stream.of(
            (CharReadToBuilderOp) (data, builder) ->
                IOKit.readTo(new CharArrayReader(data), builder),
            (CharReadToBuilderOp) (data, builder) ->
                IOKit.readTo(new CharArrayReader(data), builder, data.length)
        );
    }

    private static Stream<CharReadToArrayOp> charReadToArrayOps() {
        return Stream.of(
            (CharReadToArrayOp) (data, dst) ->
                IOKit.readTo(new CharArrayReader(data), dst),
            (CharReadToArrayOp) (data, dst) ->
                IOKit.readTo(new CharArrayReader(data), dst, 0, dst.length)
        );
    }

    private static Stream<CharReadToBufferOp> charReadToBufferOps() {
        return Stream.of(
            (CharReadToBufferOp) (data, dst) ->
                IOKit.readTo(new CharArrayReader(data), dst),
            (CharReadToBufferOp) (data, dst) ->
                IOKit.readTo(new CharArrayReader(data), dst, data.length)
        );
    }

    private static Stream<Executable> writeBytesErrorArgs() {
        OutputStream err = new ThrowingOutputStream();
        return Stream.of(
            () -> IOKit.write(new byte[10], err),
            () -> IOKit.write(new byte[10], 0, 1, err),
            () -> IOKit.write(ByteBuffer.allocate(10), err),
            () -> IOKit.write(new byte[10], Channels.newChannel(err)),
            () -> IOKit.write(new byte[10], 0, 1, Channels.newChannel(err)),
            () -> IOKit.write(ByteBuffer.allocate(10), Channels.newChannel(err))
        );
    }

    private static Stream<Executable> writeStringErrorArgs() {
        OutputStream err = new ThrowingOutputStream();
        return Stream.of(
            () -> IOKit.write(WRITE_STRING, err),
            () -> IOKit.write(WRITE_STRING, CharsKit.defaultCharset(), err),
            () -> IOKit.write(WRITE_STRING, Channels.newChannel(err)),
            () -> IOKit.write(
                WRITE_STRING, CharsKit.defaultCharset(), Channels.newChannel(err))
        );
    }

    private static Stream<Executable> closeAutoCloseableErrorArgs() {
        return Stream.of(
            () -> IOKit.close((AutoCloseable) () -> {
                throw new IOException();
            }),
            () -> IOKit.close((AutoCloseable) () -> {
                throw new Exception();
            })
        );
    }

    private static Stream<Executable> ioRuntimeExceptionArgs() {
        return Stream.of(
            () -> {
                throw new IORuntimeException();
            },
            () -> {
                throw new IORuntimeException("");
            },
            () -> {
                throw new IORuntimeException("", new RuntimeException());
            },
            () -> {
                throw new IORuntimeException(new RuntimeException());
            },
            () -> {
                throw new IORuntimeException(new IOException());
            }
        );
    }

    private static Stream<Arguments> byteBufferReadArgs() {
        Stream.Builder<Arguments> builder = Stream.builder();
        for (int[] sizes : new int[][]{{128, 11}, {128, 128}, {129, 1111}, {0, 1}}) {
            int dataSize = sizes[0];
            int bufSize = sizes[1];
            long fullExpected = dataSize == 0 ? -1 : dataSize;
            long lenExpected = dataSize / 2;
            byteBufferFullOps().forEach(op ->
                builder.add(Arguments.of(dataSize, bufSize, fullExpected, op)));
            byteBufferLenOps().forEach(op ->
                builder.add(Arguments.of(dataSize, bufSize, lenExpected, op)));
        }
        return builder.build();
    }

    private static Stream<ByteBufferReadOp> byteBufferFullOps() {
        return Stream.of(
            (ByteBufferReadOp) (dataSize, buf) ->
                IOKit.readTo(new ByteArrayInputStream(randomBytes(dataSize)),
                    new ByteArrayOutputStream(), buf),
            (ByteBufferReadOp) (dataSize, buf) ->
                IOKit.readTo(new ByteArrayInputStream(randomBytes(dataSize)),
                    Channels.newChannel(new ByteArrayOutputStream()), buf),
            (ByteBufferReadOp) (dataSize, buf) ->
                IOKit.readTo(Channels.newChannel(new ByteArrayInputStream(randomBytes(dataSize))),
                    new ByteArrayOutputStream(), buf),
            (ByteBufferReadOp) (dataSize, buf) ->
                IOKit.readTo(Channels.newChannel(new ByteArrayInputStream(randomBytes(dataSize))),
                    Channels.newChannel(new ByteArrayOutputStream()), buf),
            (ByteBufferReadOp) (dataSize, buf) ->
                IOKit.availableTo(new ByteArrayInputStream(randomBytes(dataSize)),
                    new ByteArrayOutputStream(), buf),
            (ByteBufferReadOp) (dataSize, buf) ->
                IOKit.availableTo(new ByteArrayInputStream(randomBytes(dataSize)),
                    Channels.newChannel(new ByteArrayOutputStream()), buf),
            (ByteBufferReadOp) (dataSize, buf) ->
                IOKit.availableTo(Channels.newChannel(new ByteArrayInputStream(randomBytes(dataSize))),
                    new ByteArrayOutputStream(), buf),
            (ByteBufferReadOp) (dataSize, buf) ->
                IOKit.availableTo(Channels.newChannel(new ByteArrayInputStream(randomBytes(dataSize))),
                    Channels.newChannel(new ByteArrayOutputStream()), buf)
        );
    }

    private static Stream<ByteBufferReadOp> byteBufferLenOps() {
        return Stream.of(
            (ByteBufferReadOp) (dataSize, buf) ->
                IOKit.readTo(new ByteArrayInputStream(randomBytes(dataSize)),
                    new ByteArrayOutputStream(), dataSize / 2, buf),
            (ByteBufferReadOp) (dataSize, buf) ->
                IOKit.readTo(new ByteArrayInputStream(randomBytes(dataSize)),
                    Channels.newChannel(new ByteArrayOutputStream()), dataSize / 2, buf),
            (ByteBufferReadOp) (dataSize, buf) ->
                IOKit.readTo(Channels.newChannel(new ByteArrayInputStream(randomBytes(dataSize))),
                    new ByteArrayOutputStream(), dataSize / 2, buf),
            (ByteBufferReadOp) (dataSize, buf) ->
                IOKit.readTo(Channels.newChannel(new ByteArrayInputStream(randomBytes(dataSize))),
                    Channels.newChannel(new ByteArrayOutputStream()), dataSize / 2, buf),
            (ByteBufferReadOp) (dataSize, buf) ->
                IOKit.availableTo(new ByteArrayInputStream(randomBytes(dataSize)),
                    new ByteArrayOutputStream(), dataSize / 2, buf),
            (ByteBufferReadOp) (dataSize, buf) ->
                IOKit.availableTo(new ByteArrayInputStream(randomBytes(dataSize)),
                    Channels.newChannel(new ByteArrayOutputStream()), dataSize / 2, buf),
            (ByteBufferReadOp) (dataSize, buf) ->
                IOKit.availableTo(Channels.newChannel(new ByteArrayInputStream(randomBytes(dataSize))),
                    new ByteArrayOutputStream(), dataSize / 2, buf),
            (ByteBufferReadOp) (dataSize, buf) ->
                IOKit.availableTo(Channels.newChannel(new ByteArrayInputStream(randomBytes(dataSize))),
                    Channels.newChannel(new ByteArrayOutputStream()), dataSize / 2, buf)
        );
    }

    private static Stream<Arguments> charBufferReadArgs() {
        Stream.Builder<Arguments> builder = Stream.builder();
        for (int[] sizes : new int[][]{{128, 11}, {128, 128}, {129, 1111}, {0, 1}}) {
            int dataSize = sizes[0];
            int bufSize = sizes[1];
            long fullExpected = dataSize == 0 ? -1 : dataSize;
            long lenExpected = dataSize / 2;
            charBufferFullOps().forEach(op ->
                builder.add(Arguments.of(dataSize, bufSize, fullExpected, op)));
            charBufferLenOps().forEach(op ->
                builder.add(Arguments.of(dataSize, bufSize, lenExpected, op)));
        }
        return builder.build();
    }

    private static Stream<CharBufferReadOp> charBufferFullOps() {
        return Stream.of(
            (CharBufferReadOp) (dataSize, buf) ->
                IOKit.readTo(new CharArrayReader(randomChars(dataSize)), new CharArrayWriter(), buf),
            (CharBufferReadOp) (dataSize, buf) ->
                IOKit.availableTo(
                    new CharArrayReader(randomChars(dataSize)), new CharArrayWriter(), buf)
        );
    }

    private static Stream<CharBufferReadOp> charBufferLenOps() {
        return Stream.of(
            (CharBufferReadOp) (dataSize, buf) ->
                IOKit.readTo(
                    new CharArrayReader(randomChars(dataSize)),
                    new CharArrayWriter(), dataSize / 2, buf),
            (CharBufferReadOp) (dataSize, buf) ->
                IOKit.availableTo(
                    new CharArrayReader(randomChars(dataSize)),
                    new CharArrayWriter(), dataSize / 2, buf)
        );
    }

    private static Stream<Executable> charWriterOverflowArgs() {
        return Stream.of(
            () -> IOKit.wrapWriter(CharBuffer.allocate(1)).write("ab"),
            () -> IOKit.wrapWriter(CharBuffer.allocate(1)).write(new char[]{'a', 'b'})
        );
    }

    private static Stream<Executable> charWriteThrowingAppenderArgs() {
        return Stream.of(
            () -> CharIO.defaultIO().write(writeChars(), new ThrowingAppender()),
            () -> CharIO.defaultIO().write("abc", new ThrowingAppender())
        );
    }

    private static Stream<Executable> charWriteThrowingWriterArgs() {
        return Stream.of(
            () -> CharIO.defaultIO().write(writeChars(), throwingWriter()),
            () -> CharIO.defaultIO().write("abc", throwingWriter())
        );
    }

    private static Writer throwingWriter() {
        return new Writer() {
            @Override
            public void write(char @Nonnull [] cbuf, int off, int len) throws IOException {
                throw new IOException("test");
            }

            @Override
            public void flush() {
            }

            @Override
            public void close() {
            }
        };
    }

    @FunctionalInterface
    private interface ByteReadToBuilderOp {
        long run(byte[] data, BytesBuilder builder) throws Exception;
    }

    @FunctionalInterface
    private interface ByteReadToArrayOp {
        int run(byte[] data, byte[] dst) throws Exception;
    }

    @FunctionalInterface
    private interface ByteReadToBufferOp {
        int run(byte[] data, ByteBuffer dst) throws Exception;
    }

    @FunctionalInterface
    private interface CharReadToBuilderOp {
        long run(char[] data, CharArrayWriter builder) throws Exception;
    }

    @FunctionalInterface
    private interface CharReadToArrayOp {
        int run(char[] data, char[] dst) throws Exception;
    }

    @FunctionalInterface
    private interface CharReadToBufferOp {
        int run(char[] data, CharBuffer dst) throws Exception;
    }

    @FunctionalInterface
    private interface ByteBufferReadOp {
        long run(int dataSize, byte[] buf) throws Exception;
    }

    @FunctionalInterface
    private interface CharBufferReadOp {
        long run(int dataSize, char[] buf) throws Exception;
    }

    private static final class RecordingAppendable implements Appendable {

        private final CharArrayWriter appender = new CharArrayWriter();

        @Override
        public Appendable append(CharSequence csq) throws IOException {
            return appender.append(csq);
        }

        @Override
        public Appendable append(CharSequence csq, int start, int end) throws IOException {
            return appender.append(csq, start, end);
        }

        @Override
        public Appendable append(char c) throws IOException {
            return appender.append(c);
        }

        private char[] toCharArray() {
            return appender.toCharArray();
        }
    }
}
