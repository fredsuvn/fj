package tests.core.io;

import internal.test.io.scripted.ScriptedInputStream;
import internal.test.io.scripted.ScriptedOp;
import internal.test.throwing.ThrowingOutputStream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.opentest4j.AssertionFailedError;
import space.sunqian.annotation.Nonnull;
import space.sunqian.fj.base.bytes.BytesBuilder;
import space.sunqian.fj.base.chars.CharsKit;
import space.sunqian.fj.base.lang.Var;
import space.sunqian.fj.io.BufferKit;
import space.sunqian.fj.io.ByteChunk;
import space.sunqian.fj.io.ByteReader;
import space.sunqian.fj.io.ByteProcessor;
import space.sunqian.fj.io.ByteTransformer;
import space.sunqian.fj.io.IOKit;
import space.sunqian.fj.io.IORuntimeException;

import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Method;
import java.nio.ByteBuffer;
import java.nio.channels.Channels;
import java.nio.channels.WritableByteChannel;
import java.util.Arrays;
import java.util.stream.Stream;

import static internal.test.FjTester.invokeThrows;
import static internal.test.FjTester.randomBytes;
import static internal.test.FjTester.randomChars;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class ByteProcessorTest {

    private static final @Nonnull Method WRITE_TO;

    static {
        try {
            WRITE_TO = ByteProcessor.from(new byte[0]).getClass()
                .getDeclaredMethod("writeTo", ByteBuffer.class, Object.class);
        } catch (NoSuchMethodException e) {
            throw new AssertionFailedError("ByteProcessor.writeTo not found", e);
        }
    }

    @ParameterizedTest
    @MethodSource("processConfigArgs")
    public void testProcess(
        int totalSize, int readBlockSize, int limit, boolean useLimit, boolean useTransformers
    ) throws Exception {
        Var<Integer> endCount = Var.of(0);
        byte[] data = randomBytes(totalSize);
        ByteProcessor processor = configure(
            ByteProcessor.from(data), readBlockSize, limit, useLimit, useTransformers, endCount);
        assertEquals(expectedWritten(totalSize, limit, useLimit, useTransformers), processor.process());
        if (useTransformers) {
            assertEquals(2, endCount.get());
        }
    }

    @ParameterizedTest
    @MethodSource("processConfigArgs")
    public void testProcessToOutputStream(
        int totalSize, int readBlockSize, int limit, boolean useLimit, boolean useTransformers
    ) throws Exception {
        Var<Integer> endCount = Var.of(0);
        byte[] data = randomBytes(totalSize);
        byte[] expected = expectedData(data, totalSize, limit, useLimit, useTransformers);
        BytesBuilder builder = new BytesBuilder();
        ByteProcessor processor = configure(
            ByteProcessor.from(data), readBlockSize, limit, useLimit, useTransformers, endCount);
        assertEquals(expectedWritten(totalSize, limit, useLimit, useTransformers), processor.processTo(builder));
        assertArrayEquals(expected, builder.toByteArray());
        if (useTransformers) {
            assertEquals(2, endCount.get());
        }
    }

    @ParameterizedTest
    @MethodSource("processConfigArgs")
    public void testProcessToChannel(
        int totalSize, int readBlockSize, int limit, boolean useLimit, boolean useTransformers
    ) throws Exception {
        Var<Integer> endCount = Var.of(0);
        byte[] data = randomBytes(totalSize);
        byte[] expected = expectedData(data, totalSize, limit, useLimit, useTransformers);
        BytesBuilder builder = new BytesBuilder();
        WritableByteChannel channel = Channels.newChannel(builder);
        ByteProcessor processor = configure(
            ByteProcessor.from(data), readBlockSize, limit, useLimit, useTransformers, endCount);
        assertEquals(expectedWritten(totalSize, limit, useLimit, useTransformers), processor.processTo(channel));
        assertArrayEquals(expected, builder.toByteArray());
        if (useTransformers) {
            assertEquals(2, endCount.get());
        }
    }

    @ParameterizedTest
    @MethodSource("processConfigArgs")
    public void testProcessToArray(
        int totalSize, int readBlockSize, int limit, boolean useLimit, boolean useTransformers
    ) throws Exception {
        Var<Integer> endCount = Var.of(0);
        byte[] data = randomBytes(totalSize);
        byte[] expected = expectedData(data, totalSize, limit, useLimit, useTransformers);
        byte[] dst = new byte[expected.length];
        ByteProcessor processor = configure(
            ByteProcessor.from(ByteBuffer.wrap(data)),
            readBlockSize, limit, useLimit, useTransformers, endCount);
        assertEquals(expectedWritten(totalSize, limit, useLimit, useTransformers), processor.processTo(dst));
        assertArrayEquals(expected, dst);
        if (useTransformers) {
            assertEquals(2, endCount.get());
        }
    }

    @ParameterizedTest
    @MethodSource("processConfigArgs")
    public void testProcessToArrayWithOffset(
        int totalSize, int readBlockSize, int limit, boolean useLimit, boolean useTransformers
    ) throws Exception {
        Var<Integer> endCount = Var.of(0);
        byte[] data = randomBytes(totalSize);
        byte[] expected = expectedData(data, totalSize, limit, useLimit, useTransformers);
        byte[] dst = new byte[expected.length + 5];
        ByteProcessor processor = configure(
            ByteProcessor.from(data), readBlockSize, limit, useLimit, useTransformers, endCount);
        assertEquals(expectedWritten(totalSize, limit, useLimit, useTransformers), processor.processTo(dst, 5));
        assertArrayEquals(expected, Arrays.copyOfRange(dst, 5, dst.length));
        if (useTransformers) {
            assertEquals(2, endCount.get());
        }
    }

    @ParameterizedTest
    @MethodSource("processConfigArgs")
    public void testProcessToBuffer(
        int totalSize, int readBlockSize, int limit, boolean useLimit, boolean useTransformers
    ) throws Exception {
        Var<Integer> endCount = Var.of(0);
        byte[] data = randomBytes(totalSize);
        byte[] expected = expectedData(data, totalSize, limit, useLimit, useTransformers);
        ByteBuffer dst = ByteBuffer.allocate(expected.length);
        ByteProcessor processor = configure(
            ByteProcessor.from(data), readBlockSize, limit, useLimit, useTransformers, endCount);
        assertEquals(expectedWritten(totalSize, limit, useLimit, useTransformers), processor.processTo(dst));
        dst.flip();
        assertArrayEquals(expected, BufferKit.copyContent(dst));
        if (useTransformers) {
            assertEquals(2, endCount.get());
        }
    }

    @Test
    public void testProcessEmptySourceFlush() {
        BytesBuilder builder = new BytesBuilder();
        long written = ByteProcessor.from(new byte[0])
            .transformer((data, end) -> end ? ByteBuffer.wrap(new byte[]{1, 2}) : ByteBuffer.allocate(0))
            .processTo(builder);
        assertEquals(2, written);
        assertArrayEquals(new byte[]{1, 2}, builder.toByteArray());
    }

    @Test
    public void testProcessEmptyOutput() {
        Var<Integer> secondEnd = Var.of(0);
        BytesBuilder builder = new BytesBuilder();
        long written = ByteProcessor.from(new byte[]{1, 2})
            .transformer((data, end) -> ByteBuffer.allocate(0))
            .transformer((data, end) -> {
                assertEquals(0, data.remaining());
                if (end) {
                    incrementAndGet(secondEnd);
                }
                return data;
            })
            .processTo(builder);
        assertEquals(0, written);
        assertEquals(0, builder.length());
        assertEquals(1, secondEnd.get());
    }

    @Test
    public void testBufferedTransformerPartialConsumption() throws Exception {
        ByteTransformer transformer = ByteTransformer.withRemainingBuffered((data, end) -> {
            int consumed = Math.min(2, data.remaining());
            byte[] result = new byte[consumed];
            data.get(result);
            return ByteBuffer.wrap(result);
        });
        assertArrayEquals(
            new byte[]{1, 2},
            BufferKit.copyContent(transformer.transform(ByteBuffer.wrap(new byte[]{1, 2, 3, 4, 5, 6}), false))
        );
        assertArrayEquals(
            new byte[]{3, 4},
            BufferKit.copyContent(transformer.transform(ByteBuffer.wrap(new byte[]{7, 8}), false))
        );
        assertArrayEquals(
            new byte[]{5, 6},
            BufferKit.copyContent(transformer.transform(ByteBuffer.allocate(0), true))
        );
        assertArrayEquals(
            new byte[0],
            BufferKit.copyContent(transformer.transform(ByteBuffer.allocate(0), true))
        );
    }

    @Test
    public void testBufferedTransformerReturnsSameBuffer() throws Exception {
        ByteTransformer transformer = ByteTransformer.withRemainingBuffered((data, end) -> {
            data.get();
            return data;
        });
        assertArrayEquals(
            new byte[]{2, 3},
            BufferKit.copyContent(transformer.transform(ByteBuffer.wrap(new byte[]{1, 2, 3}), false))
        );
        assertArrayEquals(
            new byte[]{3},
            BufferKit.copyContent(transformer.transform(ByteBuffer.allocate(0), true))
        );
    }

    @ParameterizedTest
    @MethodSource("transformerErrorCalls")
    public void testProcessToTransformerError(Executable call) {
        IORuntimeException exception = assertThrows(IORuntimeException.class, call);
        assertTrue(exception.getCause() instanceof IOException);
    }

    @ParameterizedTest
    @MethodSource("asReaderConfigArgs")
    public void testAsInputStream(
        int totalSize, int readBlockSize, int limit, boolean useLimit, boolean useTransformers
    ) throws Exception {
        Var<Integer> endCount = Var.of(0);
        byte[] data = randomBytes(totalSize);
        byte[] expected = expectedData(data, totalSize, limit, useLimit, useTransformers);
        ByteProcessor processor = configure(
            ByteProcessor.from(data), readBlockSize, limit, useLimit, useTransformers, endCount);
        byte[] actual = IOKit.read(processor.asInputStream());
        if (expected.length == 0) {
            assertNull(actual);
        } else {
            assertArrayEquals(expected, actual);
        }
        if (useTransformers) {
            assertEquals(2, endCount.get());
        }
    }

    @ParameterizedTest
    @MethodSource("asReaderSupportArgs")
    public void testAsInputStreamSupport(
        int totalSize, int readBlockSize, int limit, boolean useLimit
    ) throws Exception {
        byte[] data = randomBytes(totalSize);
        byte[] expected = limitedData(data, totalSize, limit, useLimit);
        ByteProcessor processor = ByteProcessor.from(data).readBlockSize(readBlockSize);
        if (useLimit) {
            processor = processor.readLimit(limit);
        }
        IOImplsTest.testInputStream(processor.asInputStream(), expected, false, false, true);
    }

    @ParameterizedTest
    @MethodSource("asReaderSupportArgs")
    public void testAsInputStreamWithTransformersSupport(
        int totalSize, int readBlockSize, int limit, boolean useLimit
    ) throws Exception {
        Var<Integer> endCount = Var.of(0);
        byte[] data = randomBytes(totalSize);
        byte[] expected = timesData(limitedData(data, totalSize, limit, useLimit));
        ByteProcessor processor = ByteProcessor.from(data).readBlockSize(readBlockSize);
        if (useLimit) {
            processor = processor.readLimit(limit);
        }
        processor = processor
            .transformer(timesTransformer(readBlockSize, endCount))
            .transformer(timesTransformer(readBlockSize, endCount));
        IOImplsTest.testInputStream(processor.asInputStream(), expected, false, true, false);
        assertEquals(2, endCount.get());
    }

    @ParameterizedTest
    @MethodSource("asReaderSupportArgs")
    public void testAsInputStreamWithIdentitySupport(
        int totalSize, int readBlockSize, int limit, boolean useLimit
    ) throws Exception {
        byte[] data = randomBytes(totalSize);
        byte[] expected = limitedData(data, totalSize, limit, useLimit);
        ByteProcessor processor = ByteProcessor.from(data).readBlockSize(readBlockSize);
        if (useLimit) {
            processor = processor.readLimit(limit);
        }
        processor = processor.transformer(ByteTransformer.identity());
        IOImplsTest.testInputStream(processor.asInputStream(), expected, false, true, false);
    }

    @ParameterizedTest
    @MethodSource("asReaderBlockArgs")
    public void testAsInputStreamReadOneByOne(int totalSize, int readBlockSize) throws Exception {
        byte[] data = randomBytes(totalSize);
        InputStream in = ByteProcessor.from(data).readBlockSize(readBlockSize)
            .transformer(ByteTransformer.identity())
            .asInputStream();
        BytesBuilder builder = new BytesBuilder();
        while (true) {
            int next = in.read();
            if (next < 0) {
                break;
            }
            builder.append(next);
        }
        assertArrayEquals(data, builder.toByteArray());
        assertEquals(-1, in.read());
    }

    @Test
    public void testAsInputStreamReadError() {
        ScriptedInputStream err = new ScriptedInputStream(new byte[0]);
        err.nextOp(ScriptedOp.ioException(), 99);
        ByteReader reader = ByteReader.from(err);
        assertThrows(IOException.class, () ->
            ByteProcessor.from(reader).transformer(ByteTransformer.identity()).asInputStream().read());
    }

    @Test
    public void testAsInputStreamTransformerCheckedError() {
        IOException exception = assertThrows(IOException.class, () ->
            ByteProcessor.from(new byte[]{1})
                .transformer((data, end) -> {
                    throw new IOException("test");
                })
                .asInputStream()
                .read());
        assertTrue(exception.getCause() instanceof IOException);
    }

    @Test
    public void testAsInputStreamTransformerRuntimeError() {
        assertThrows(IllegalStateException.class, () ->
            ByteProcessor.from(new byte[]{1})
                .transformer((data, end) -> {
                    throw new IllegalStateException("test");
                })
                .asInputStream()
                .read());
    }

    @Test
    public void testAsInputStreamCloseError() {
        ScriptedInputStream err = new ScriptedInputStream(new byte[0]);
        err.nextOp(ScriptedOp.ioException(), 99);
        ByteReader reader = ByteReader.from(err);
        assertThrows(IOException.class, () ->
            ByteProcessor.from(reader).transformer(ByteTransformer.identity()).asInputStream().close());
    }

    @ParameterizedTest
    @MethodSource("asReaderConfigArgs")
    public void testAsByteReader(
        int totalSize, int readBlockSize, int limit, boolean useLimit, boolean useTransformers
    ) throws Exception {
        Var<Integer> endCount = Var.of(0);
        byte[] data = randomBytes(totalSize);
        byte[] expected = expectedData(data, totalSize, limit, useLimit, useTransformers);
        ByteProcessor processor = configure(
            ByteProcessor.from(data), readBlockSize, limit, useLimit, useTransformers, endCount);
        ByteChunk readData = processor.asByteReader().read(expected.length + 1);
        assertArrayEquals(expected, readData.copyArray());
        assertTrue(readData.end());
        if (useTransformers) {
            assertEquals(2, endCount.get());
        }
    }

    @ParameterizedTest
    @MethodSource("residualArgs")
    public void testFixedSizeTransformer(int totalSize, int readBlockSize, int blockSize) throws Exception {
        Var<Integer> endCount = Var.of(0);
        byte[] data = randomBytes(totalSize);
        BytesBuilder builder = new BytesBuilder();
        long read = ByteProcessor.from(data).readBlockSize(readBlockSize)
            .transformer(ByteTransformer.withFixedBlockSize((d, e) -> {
                if (e) {
                    incrementAndGet(endCount);
                } else {
                    assertEquals(blockSize, d.remaining());
                }
                return d;
            }, blockSize))
            .processTo(builder);
        assertEquals(totalSize == 0 ? -1 : totalSize, read);
        assertArrayEquals(data, builder.toByteArray());
        assertEquals(1, endCount.get());
    }

    @ParameterizedTest
    @MethodSource("residualArgs")
    public void testMultipleOfBlockSizeTransformer(
        int totalSize, int readBlockSize, int blockSize
    ) throws Exception {
        Var<Integer> endCount = Var.of(0);
        byte[] data = randomBytes(totalSize);
        BytesBuilder builder = new BytesBuilder();
        long read = ByteProcessor.from(data).readBlockSize(readBlockSize)
            .transformer(ByteTransformer.withMultipleOfBlockSize((d, e) -> {
                if (e) {
                    incrementAndGet(endCount);
                } else {
                    assertEquals(0, d.remaining() % blockSize);
                }
                return d;
            }, blockSize))
            .processTo(builder);
        assertEquals(totalSize == 0 ? -1 : totalSize, read);
        assertArrayEquals(data, builder.toByteArray());
        assertEquals(1, endCount.get());
    }

    @ParameterizedTest
    @MethodSource("invalidBlockSizeArgs")
    public void testInvalidBlockSize(Executable executable) {
        assertThrows(IllegalArgumentException.class, executable);
    }

    @ParameterizedTest
    @MethodSource("bufferedArgs")
    public void testBufferedTransformer(int totalSize, int readBlockSize) throws Exception {
        Var<Integer> endCount = Var.of(0);
        byte[] data = randomBytes(totalSize);
        BytesBuilder builder = new BytesBuilder();
        long read = ByteProcessor.from(data).readBlockSize(readBlockSize)
            .transformer(bufferedTransformer(endCount))
            .processTo(builder);
        assertEquals(totalSize == 0 ? -1 : totalSize, read);
        assertArrayEquals(data, builder.toByteArray());
        assertEquals(1, endCount.get());
    }

    @ParameterizedTest
    @MethodSource("bufferedArgs")
    public void testToByteArray(int totalSize, int readBlockSize) throws Exception {
        Var<Integer> endCount = Var.of(0);
        byte[] data = randomBytes(totalSize);
        byte[] actual = ByteProcessor.from(data).readBlockSize(readBlockSize)
            .transformer(bufferedTransformer(endCount))
            .toByteArray();
        assertArrayEquals(data, actual);
        assertEquals(1, endCount.get());
    }

    @ParameterizedTest
    @MethodSource("bufferedArgs")
    public void testToByteBuffer(int totalSize, int readBlockSize) throws Exception {
        Var<Integer> endCount = Var.of(0);
        byte[] data = randomBytes(totalSize);
        ByteBuffer actual = ByteProcessor.from(data).readBlockSize(readBlockSize)
            .transformer(bufferedTransformer(endCount))
            .toByteBuffer();
        assertEquals(ByteBuffer.wrap(data), actual);
        assertEquals(1, endCount.get());
    }

    @ParameterizedTest
    @MethodSource("bufferedArgs")
    public void testToStringDoesNotConsumeSource(int totalSize, int readBlockSize) throws Exception {
        char[] chars = randomChars(totalSize, 'a', 'z');
        String str = new String(chars);
        byte[] data = str.getBytes(CharsKit.defaultCharset());
        ByteProcessor processor = ByteProcessor.from(data).readBlockSize(readBlockSize);
        assertEquals(
            "ByteProcessor{readLimit=-1, readBlockSize=" + readBlockSize + "}",
            processor.toString()
        );
        assertEquals(str, processor.asString());
    }

    @ParameterizedTest
    @MethodSource("bufferedArgs")
    public void testAsString(int totalSize, int readBlockSize) throws Exception {
        Var<Integer> endCount = Var.of(0);
        char[] chars = randomChars(totalSize, 'a', 'z');
        String str = new String(chars);
        byte[] data = str.getBytes(CharsKit.defaultCharset());
        String actual = ByteProcessor.from(data).readBlockSize(readBlockSize)
            .transformer(bufferedTransformer(endCount))
            .asString();
        assertEquals(str, actual);
        assertEquals(1, endCount.get());
    }

    @ParameterizedTest
    @MethodSource("bufferedArgs")
    public void testAsStringWithCharset(int totalSize, int readBlockSize) throws Exception {
        Var<Integer> endCount = Var.of(0);
        char[] chars = randomChars(totalSize, 'a', 'z');
        String str = new String(chars);
        byte[] data = str.getBytes(CharsKit.defaultCharset());
        String actual = ByteProcessor.from(data).readBlockSize(readBlockSize)
            .transformer(bufferedTransformer(endCount))
            .asString(CharsKit.defaultCharset());
        assertEquals(str, actual);
        assertEquals(1, endCount.get());
    }

    @ParameterizedTest
    @MethodSource("bufferedArgs")
    public void testToCharDecoder(int totalSize, int readBlockSize) throws Exception {
        Var<Integer> endCount = Var.of(0);
        char[] chars = randomChars(totalSize, 'a', 'z');
        String str = new String(chars);
        byte[] data = str.getBytes(CharsKit.defaultCharset());
        String actual = ByteProcessor.from(data).readBlockSize(readBlockSize)
            .transformer(bufferedTransformer(endCount))
            .toCharDecoder(CharsKit.defaultCharset())
            .asString();
        assertEquals(str, actual);
        assertEquals(1, endCount.get());
    }

    @ParameterizedTest
    @MethodSource("invalidReadBlockSizeArgs")
    public void testInvalidReadBlockSize(Executable executable) {
        assertThrows(IllegalArgumentException.class, executable);
    }

    @Test
    public void testInvalidReadLimit() {
        assertThrows(IllegalArgumentException.class, () -> ByteProcessor.from(new byte[0]).readLimit(-1));
    }

    @Test
    public void testInvalidFromRange() {
        assertThrows(IndexOutOfBoundsException.class, () -> ByteProcessor.from(new byte[0], 0, 1));
    }

    @Test
    public void testInvalidProcessToArrayOffset() {
        assertThrows(IndexOutOfBoundsException.class, () ->
            ByteProcessor.from(new byte[0]).processTo(new byte[0], 1));
    }

    @Test
    public void testProcessIoError() {
        ScriptedInputStream err = new ScriptedInputStream(new byte[0]);
        err.nextOp(ScriptedOp.ioException(), 99);
        assertThrows(IORuntimeException.class, () -> ByteProcessor.from(err).process());
    }

    @Test
    public void testProcessToOutputStreamIoError() {
        assertThrows(IORuntimeException.class, () ->
            ByteProcessor.from(new byte[10]).processTo(new ThrowingOutputStream()));
    }

    @Test
    public void testProcessToChannelIoError() {
        assertThrows(IORuntimeException.class, () ->
            ByteProcessor.from(new byte[10]).processTo(Channels.newChannel(new ThrowingOutputStream())));
    }

    @Test
    public void testProcessToArrayOverflow() {
        assertThrows(IORuntimeException.class, () ->
            ByteProcessor.from(new byte[10]).processTo(new byte[1]));
    }

    @Test
    public void testProcessToArrayWithOffsetOverflow() {
        assertThrows(IORuntimeException.class, () ->
            ByteProcessor.from(new byte[10], 0, 5).processTo(new byte[1], 0));
    }

    @Test
    public void testProcessToBufferOverflow() {
        assertThrows(IORuntimeException.class, () ->
            ByteProcessor.from(new byte[10]).processTo(ByteBuffer.allocate(0)));
    }

    @Test
    public void testWriteToUnsupported() {
        invokeThrows(UnsupportedOperationException.class, WRITE_TO, ByteProcessor.from(new byte[0]),
            ByteBuffer.allocate(10), String.class);
    }

    private static ByteProcessor configure(
        ByteProcessor processor,
        int readBlockSize,
        int limit,
        boolean useLimit,
        boolean useTransformers,
        Var<Integer> endCount
    ) {
        processor = processor.readBlockSize(readBlockSize);
        if (useLimit) {
            processor = processor.readLimit(limit);
        }
        if (useTransformers) {
            processor = processor
                .transformer(timesTransformer(readBlockSize, endCount))
                .transformer(timesTransformer(readBlockSize, endCount));
        }
        return processor;
    }

    private static ByteTransformer timesTransformer(int readBlockSize, Var<Integer> endCount) {
        return ByteTransformer.withFixedBlockSize((d, e) -> {
            if (e) {
                incrementAndGet(endCount);
            }
            ByteBuffer ret = ByteBuffer.allocate(d.remaining() * 2);
            while (d.hasRemaining()) {
                byte next = d.get();
                ret.put(next);
                ret.put(next);
            }
            ret.flip();
            return ret;
        }, readBlockSize + 1);
    }

    private static ByteTransformer bufferedTransformer(Var<Integer> endCount) {
        return ByteTransformer.withRemainingBuffered((d, e) -> {
            if (e) {
                incrementAndGet(endCount);
                return d;
            }
            return ByteBuffer.allocate(0);
        });
    }

    private static byte[] timesData(byte[] data) {
        byte[] ret = new byte[data.length * 4];
        for (int i = 0; i < data.length; i++) {
            ret[i * 4] = data[i];
            ret[i * 4 + 1] = data[i];
            ret[i * 4 + 2] = data[i];
            ret[i * 4 + 3] = data[i];
        }
        return ret;
    }

    private static byte[] limitedData(byte[] data, int totalSize, int limit, boolean useLimit) {
        return useLimit ? Arrays.copyOf(data, dstSize(totalSize, limit)) : data;
    }

    private static byte[] expectedData(
        byte[] data, int totalSize, int limit, boolean useLimit, boolean useTransformers
    ) {
        byte[] limited = limitedData(data, totalSize, limit, useLimit);
        return useTransformers ? timesData(limited) : limited;
    }

    private static long expectedWritten(
        int totalSize, int limit, boolean useLimit, boolean useTransformers
    ) {
        int size = useLimit ? dstSize(totalSize, limit) : totalSize;
        if (size <= 0) {
            return -1;
        }
        return useTransformers ? size * 4L : size;
    }

    private static int dstSize(int totalSize, int limit) {
        if (totalSize <= 0 || limit <= 0) {
            return 0;
        }
        return Math.min(totalSize, limit);
    }

    private static int incrementAndGet(Var<Integer> ref) {
        int value = ref.get() + 1;
        ref.set(value);
        return value;
    }

    private static Stream<Arguments> processArgs() {
        return Stream.of(
            Arguments.of(0, 123, 0),
            Arguments.of(0, 123, 77),
            Arguments.of(0, 123, 123),
            Arguments.of(0, 123, 1333),
            Arguments.of(1333, 123, 0),
            Arguments.of(1333, 123, 77),
            Arguments.of(1333, 123, 123),
            Arguments.of(1333, 123, 777),
            Arguments.of(123, 1333, 0),
            Arguments.of(123, 1333, 77),
            Arguments.of(123, 1333, 123),
            Arguments.of(123, 1333, 777),
            Arguments.of(123, 123, 1333),
            Arguments.of(123, 77, 1333),
            Arguments.of(77, 123, 1333)
        );
    }

    private static Stream<Arguments> processConfigArgs() {
        return processArgs().flatMap(args -> {
            Object[] values = args.get();
            return Stream.of(
                Arguments.of(values[0], values[1], values[2], false, false),
                Arguments.of(values[0], values[1], values[2], true, false),
                Arguments.of(values[0], values[1], values[2], false, true),
                Arguments.of(values[0], values[1], values[2], true, true)
            );
        });
    }

    private static Stream<Arguments> asReaderArgs() {
        return Stream.of(
            Arguments.of(0, 123, 0),
            Arguments.of(0, 123, 37),
            Arguments.of(0, 123, 123),
            Arguments.of(0, 123, 1333),
            Arguments.of(1333, 123, 0),
            Arguments.of(1333, 123, 37),
            Arguments.of(1333, 123, 123),
            Arguments.of(1333, 123, 777),
            Arguments.of(123, 1333, 0),
            Arguments.of(123, 1333, 37),
            Arguments.of(123, 1333, 123),
            Arguments.of(123, 1333, 777),
            Arguments.of(123, 123, 1333),
            Arguments.of(123, 77, 1333),
            Arguments.of(77, 123, 1333)
        );
    }

    private static Stream<Arguments> asReaderBlockArgs() {
        return Stream.of(
            Arguments.of(0, 123),
            Arguments.of(1333, 123),
            Arguments.of(123, 1333),
            Arguments.of(123, 123),
            Arguments.of(123, 77),
            Arguments.of(77, 123)
        );
    }

    private static Stream<Arguments> asReaderConfigArgs() {
        return asReaderArgs().flatMap(args -> {
            Object[] values = args.get();
            return Stream.of(
                Arguments.of(values[0], values[1], values[2], false, false),
                Arguments.of(values[0], values[1], values[2], true, false),
                Arguments.of(values[0], values[1], values[2], false, true),
                Arguments.of(values[0], values[1], values[2], true, true)
            );
        });
    }

    private static Stream<Arguments> asReaderSupportArgs() {
        return asReaderArgs().flatMap(args -> {
            Object[] values = args.get();
            return Stream.of(
                Arguments.of(values[0], values[1], values[2], false),
                Arguments.of(values[0], values[1], values[2], true)
            );
        });
    }

    private static Stream<Arguments> residualArgs() {
        return Stream.of(
            Arguments.of(0, 123, 37),
            Arguments.of(0, 123, 123),
            Arguments.of(0, 123, 1333),
            Arguments.of(1333, 123, 37),
            Arguments.of(1333, 123, 123),
            Arguments.of(1333, 123, 777),
            Arguments.of(123, 1333, 37),
            Arguments.of(123, 1333, 123),
            Arguments.of(123, 1333, 777),
            Arguments.of(123, 123, 1333),
            Arguments.of(123, 77, 1333),
            Arguments.of(77, 123, 1333),
            Arguments.of(256, 64, 32),
            Arguments.of(256, 32, 64)
        );
    }

    private static Stream<Arguments> bufferedArgs() {
        return Stream.of(
            Arguments.of(0, 123),
            Arguments.of(123, 123),
            Arguments.of(123, 1234),
            Arguments.of(123, 1),
            Arguments.of(123, 2),
            Arguments.of(123, 3),
            Arguments.of(128, 16)
        );
    }

    private static ByteProcessor throwingTransformerProcessor() {
        return ByteProcessor.from(new byte[]{1})
            .transformer((data, end) -> {
                throw new IOException("test");
            });
    }

    private static Stream<Executable> transformerErrorCalls() {
        return Stream.of(
            () -> throwingTransformerProcessor().process(),
            () -> throwingTransformerProcessor().processTo(IOKit.nullOutputStream()),
            () -> throwingTransformerProcessor().processTo(Channels.newChannel(IOKit.nullOutputStream())),
            () -> throwingTransformerProcessor().processTo(new byte[1]),
            () -> throwingTransformerProcessor().processTo(new byte[1], 0),
            () -> throwingTransformerProcessor().processTo(ByteBuffer.allocate(1))
        );
    }

    private static Stream<Executable> invalidBlockSizeArgs() {
        return Stream.<Executable>of(
            () -> ByteProcessor.from(new byte[0])
                .transformer(ByteTransformer.withFixedBlockSize(ByteTransformer.identity(), -1)),
            () -> ByteProcessor.from(new byte[0])
                .transformer(ByteTransformer.withFixedBlockSize(ByteTransformer.identity(), 0)),
            () -> ByteProcessor.from(new byte[0])
                .transformer(ByteTransformer.withMultipleOfBlockSize(ByteTransformer.identity(), -1)),
            () -> ByteProcessor.from(new byte[0])
                .transformer(ByteTransformer.withMultipleOfBlockSize(ByteTransformer.identity(), 0))
        );
    }

    private static Stream<Executable> invalidReadBlockSizeArgs() {
        return Stream.<Executable>of(
            () -> ByteProcessor.from(new byte[0]).readBlockSize(0),
            () -> ByteProcessor.from(new byte[0]).readBlockSize(-1)
        );
    }
}
