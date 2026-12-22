package tests.core.io;

import internal.test.io.scripted.ScriptedOp;
import internal.test.io.scripted.ScriptedReader;
import internal.test.throwing.ThrowingOutputStream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.opentest4j.AssertionFailedError;
import space.sunqian.annotation.Nonnull;
import space.sunqian.fj.base.chars.CharsKit;
import space.sunqian.fj.base.lang.Var;
import space.sunqian.fj.io.BufferKit;
import space.sunqian.fj.io.CharChunk;
import space.sunqian.fj.io.CharReader;
import space.sunqian.fj.io.CharProcessor;
import space.sunqian.fj.io.CharTransformer;
import space.sunqian.fj.io.IOKit;
import space.sunqian.fj.io.IORuntimeException;

import java.io.CharArrayWriter;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Method;
import java.nio.CharBuffer;
import java.util.Arrays;
import java.util.stream.Stream;

import static internal.test.FjTester.invokeThrows;
import static internal.test.FjTester.randomChars;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class CharProcessorTest {

    private static final @Nonnull Method WRITE_TO;

    static {
        try {
            WRITE_TO = CharProcessor.from(new char[0]).getClass()
                .getDeclaredMethod("writeTo", CharBuffer.class, Object.class);
        } catch (NoSuchMethodException e) {
            throw new AssertionFailedError("CharProcessor.writeTo not found", e);
        }
    }

    @ParameterizedTest
    @MethodSource("processConfigArgs")
    public void testProcess(
        int totalSize, int readBlockSize, int limit, boolean useLimit, boolean useTransformers
    ) throws Exception {
        Var<Integer> endCount = Var.of(0);
        char[] data = randomChars(totalSize);
        CharProcessor processor = configure(
            CharProcessor.from(data), readBlockSize, limit, useLimit, useTransformers, endCount);
        assertEquals(expectedWritten(totalSize, limit, useLimit, useTransformers), processor.process());
        if (useTransformers) {
            assertEquals(2, endCount.get());
        }
    }

    @ParameterizedTest
    @MethodSource("processConfigArgs")
    public void testProcessToAppendable(
        int totalSize, int readBlockSize, int limit, boolean useLimit, boolean useTransformers
    ) throws Exception {
        Var<Integer> endCount = Var.of(0);
        char[] data = randomChars(totalSize);
        char[] expected = expectedData(data, totalSize, limit, useLimit, useTransformers);
        CharArrayWriter builder = new CharArrayWriter();
        CharProcessor processor = configure(
            CharProcessor.from(data), readBlockSize, limit, useLimit, useTransformers, endCount);
        assertEquals(expectedWritten(totalSize, limit, useLimit, useTransformers), processor.processTo(builder));
        assertArrayEquals(expected, builder.toCharArray());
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
        char[] data = randomChars(totalSize);
        char[] expected = expectedData(data, totalSize, limit, useLimit, useTransformers);
        char[] dst = new char[expected.length];
        CharProcessor processor = configure(
            CharProcessor.from(CharBuffer.wrap(data)),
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
        char[] data = randomChars(totalSize);
        char[] expected = expectedData(data, totalSize, limit, useLimit, useTransformers);
        char[] dst = new char[expected.length + 5];
        CharProcessor processor = configure(
            CharProcessor.from(data), readBlockSize, limit, useLimit, useTransformers, endCount);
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
        char[] data = randomChars(totalSize);
        char[] expected = expectedData(data, totalSize, limit, useLimit, useTransformers);
        CharBuffer dst = CharBuffer.allocate(expected.length);
        String str = new String(data);
        CharProcessor source = useTransformers
            ? CharProcessor.from(str, 0, data.length)
            : CharProcessor.from(str);
        CharProcessor processor = configure(
            source, readBlockSize, limit, useLimit, useTransformers, endCount);
        assertEquals(expectedWritten(totalSize, limit, useLimit, useTransformers), processor.processTo(dst));
        dst.flip();
        assertArrayEquals(expected, BufferKit.copyContent(dst));
        if (useTransformers) {
            assertEquals(2, endCount.get());
        }
    }

    @Test
    public void testProcessEmptySourceFlush() {
        CharArrayWriter builder = new CharArrayWriter();
        long written = CharProcessor.from(new char[0])
            .transformer((data, end) -> end ? CharBuffer.wrap(new char[]{'a', 'b'}) : CharBuffer.allocate(0))
            .processTo(builder);
        assertEquals(2, written);
        assertArrayEquals(new char[]{'a', 'b'}, builder.toCharArray());
    }

    @Test
    public void testProcessEmptyOutput() {
        Var<Integer> secondEnd = Var.of(0);
        CharArrayWriter builder = new CharArrayWriter();
        long written = CharProcessor.from(new char[]{'a', 'b'})
            .transformer((data, end) -> CharBuffer.allocate(0))
            .transformer((data, end) -> {
                assertEquals(0, data.remaining());
                if (end) {
                    incrementAndGet(secondEnd);
                }
                return data;
            })
            .processTo(builder);
        assertEquals(0, written);
        assertEquals(0, builder.size());
        assertEquals(1, secondEnd.get());
    }

    @Test
    public void testBufferedTransformerPartialConsumption() throws Exception {
        CharTransformer transformer = CharTransformer.withRemainingBuffered((data, end) -> {
            int consumed = Math.min(2, data.remaining());
            char[] result = new char[consumed];
            data.get(result);
            return CharBuffer.wrap(result);
        });
        assertArrayEquals(
            new char[]{'a', 'b'},
            BufferKit.copyContent(
                transformer.transform(CharBuffer.wrap(new char[]{'a', 'b', 'c', 'd', 'e', 'f'}), false)
            )
        );
        assertArrayEquals(
            new char[]{'c', 'd'},
            BufferKit.copyContent(transformer.transform(CharBuffer.wrap(new char[]{'g', 'h'}), false))
        );
        assertArrayEquals(
            new char[]{'e', 'f'},
            BufferKit.copyContent(transformer.transform(CharBuffer.allocate(0), true))
        );
        assertArrayEquals(
            new char[0],
            BufferKit.copyContent(transformer.transform(CharBuffer.allocate(0), true))
        );
    }

    @Test
    public void testBufferedTransformerReturnsSameBuffer() throws Exception {
        CharTransformer transformer = CharTransformer.withRemainingBuffered((data, end) -> {
            data.get();
            return data;
        });
        assertArrayEquals(
            new char[]{'b', 'c'},
            BufferKit.copyContent(transformer.transform(CharBuffer.wrap(new char[]{'a', 'b', 'c'}), false))
        );
        assertArrayEquals(
            new char[]{'c'},
            BufferKit.copyContent(transformer.transform(CharBuffer.allocate(0), true))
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
    public void testAsReader(
        int totalSize, int readBlockSize, int limit, boolean useLimit, boolean useTransformers
    ) throws Exception {
        Var<Integer> endCount = Var.of(0);
        char[] data = randomChars(totalSize);
        char[] expected = expectedData(data, totalSize, limit, useLimit, useTransformers);
        CharProcessor processor = configure(
            CharProcessor.from(data), readBlockSize, limit, useLimit, useTransformers, endCount);
        char[] actual = IOKit.read(processor.asReader());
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
    public void testAsReaderSupport(
        int totalSize, int readBlockSize, int limit, boolean useLimit
    ) throws Exception {
        char[] data = randomChars(totalSize);
        char[] expected = limitedData(data, totalSize, limit, useLimit);
        CharProcessor processor = CharProcessor.from(data).readBlockSize(readBlockSize);
        if (useLimit) {
            processor = processor.readLimit(limit);
        }
        IOImplsTest.testReader(processor.asReader(), expected, false, false, true);
    }

    @ParameterizedTest
    @MethodSource("asReaderSupportArgs")
    public void testAsReaderWithTransformersSupport(
        int totalSize, int readBlockSize, int limit, boolean useLimit
    ) throws Exception {
        Var<Integer> endCount = Var.of(0);
        char[] data = randomChars(totalSize);
        char[] expected = timesData(limitedData(data, totalSize, limit, useLimit));
        CharProcessor processor = CharProcessor.from(data).readBlockSize(readBlockSize);
        if (useLimit) {
            processor = processor.readLimit(limit);
        }
        processor = processor
            .transformer(timesTransformer(readBlockSize, endCount))
            .transformer(timesTransformer(readBlockSize, endCount));
        IOImplsTest.testReader(processor.asReader(), expected, false, true, false);
        assertEquals(2, endCount.get());
    }

    @ParameterizedTest
    @MethodSource("asReaderSupportArgs")
    public void testAsReaderWithIdentitySupport(
        int totalSize, int readBlockSize, int limit, boolean useLimit
    ) throws Exception {
        char[] data = randomChars(totalSize);
        char[] expected = limitedData(data, totalSize, limit, useLimit);
        CharProcessor processor = CharProcessor.from(data).readBlockSize(readBlockSize);
        if (useLimit) {
            processor = processor.readLimit(limit);
        }
        processor = processor.transformer(CharTransformer.identity());
        IOImplsTest.testReader(processor.asReader(), expected, false, true, false);
    }

    @ParameterizedTest
    @MethodSource("asReaderBlockArgs")
    public void testAsReaderReadOneByOne(int totalSize, int readBlockSize) throws Exception {
        char[] data = randomChars(totalSize);
        Reader in = CharProcessor.from(data).readBlockSize(readBlockSize)
            .transformer(CharTransformer.identity())
            .asReader();
        CharArrayWriter builder = new CharArrayWriter();
        while (true) {
            int next = in.read();
            if (next < 0) {
                break;
            }
            builder.write(next);
        }
        assertArrayEquals(data, builder.toCharArray());
        assertEquals(-1, in.read());
    }

    @Test
    public void testAsReaderReadError() {
        ScriptedReader err = new ScriptedReader(new char[0]);
        err.nextOp(ScriptedOp.ioException(), 99);
        CharReader reader = CharReader.from(err);
        assertThrows(IOException.class, () ->
            CharProcessor.from(reader).transformer(CharTransformer.identity()).asReader().read());
    }

    @Test
    public void testAsReaderTransformerCheckedError() {
        IOException exception = assertThrows(IOException.class, () ->
            CharProcessor.from(new char[]{'a'})
                .transformer((data, end) -> {
                    throw new IOException("test");
                })
                .asReader()
                .read());
        assertTrue(exception.getCause() instanceof IOException);
    }

    @Test
    public void testAsReaderTransformerRuntimeError() {
        assertThrows(IllegalStateException.class, () ->
            CharProcessor.from(new char[]{'a'})
                .transformer((data, end) -> {
                    throw new IllegalStateException("test");
                })
                .asReader()
                .read());
    }

    @Test
    public void testAsReaderCloseError() {
        ScriptedReader err = new ScriptedReader(new char[0]);
        err.nextOp(ScriptedOp.ioException(), 99);
        CharReader reader = CharReader.from(err);
        assertThrows(IOException.class, () ->
            CharProcessor.from(reader).transformer(CharTransformer.identity()).asReader().close());
    }

    @ParameterizedTest
    @MethodSource("asReaderConfigArgs")
    public void testAsCharReader(
        int totalSize, int readBlockSize, int limit, boolean useLimit, boolean useTransformers
    ) throws Exception {
        Var<Integer> endCount = Var.of(0);
        char[] data = randomChars(totalSize);
        char[] expected = expectedData(data, totalSize, limit, useLimit, useTransformers);
        CharProcessor processor = configure(
            CharProcessor.from(data), readBlockSize, limit, useLimit, useTransformers, endCount);
        CharChunk readData = processor.asCharReader().read(expected.length + 1);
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
        char[] data = randomChars(totalSize);
        CharArrayWriter builder = new CharArrayWriter();
        long read = CharProcessor.from(data).readBlockSize(readBlockSize)
            .transformer(CharTransformer.withFixedBlockSize((d, e) -> {
                if (e) {
                    incrementAndGet(endCount);
                } else {
                    assertEquals(blockSize, d.remaining());
                }
                return d;
            }, blockSize))
            .processTo(builder);
        assertEquals(totalSize == 0 ? -1 : totalSize, read);
        assertArrayEquals(data, builder.toCharArray());
        assertEquals(1, endCount.get());
    }

    @ParameterizedTest
    @MethodSource("residualArgs")
    public void testMultipleOfBlockSizeTransformer(
        int totalSize, int readBlockSize, int blockSize
    ) throws Exception {
        Var<Integer> endCount = Var.of(0);
        char[] data = randomChars(totalSize);
        CharArrayWriter builder = new CharArrayWriter();
        long read = CharProcessor.from(data).readBlockSize(readBlockSize)
            .transformer(CharTransformer.withMultipleOfBlockSize((d, e) -> {
                if (e) {
                    incrementAndGet(endCount);
                } else {
                    assertEquals(0, d.remaining() % blockSize);
                }
                return d;
            }, blockSize))
            .processTo(builder);
        assertEquals(totalSize == 0 ? -1 : totalSize, read);
        assertArrayEquals(data, builder.toCharArray());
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
        char[] data = randomChars(totalSize);
        CharArrayWriter builder = new CharArrayWriter();
        long read = CharProcessor.from(data).readBlockSize(readBlockSize)
            .transformer(bufferedTransformer(endCount))
            .processTo(builder);
        assertEquals(totalSize == 0 ? -1 : totalSize, read);
        assertArrayEquals(data, builder.toCharArray());
        assertEquals(1, endCount.get());
    }

    @ParameterizedTest
    @MethodSource("bufferedArgs")
    public void testToCharArray(int totalSize, int readBlockSize) throws Exception {
        Var<Integer> endCount = Var.of(0);
        char[] data = randomChars(totalSize, 'a', 'z');
        char[] actual = CharProcessor.from(data).readBlockSize(readBlockSize)
            .transformer(bufferedTransformer(endCount))
            .toCharArray();
        assertArrayEquals(data, actual);
        assertEquals(1, endCount.get());
    }

    @ParameterizedTest
    @MethodSource("bufferedArgs")
    public void testToCharBuffer(int totalSize, int readBlockSize) throws Exception {
        Var<Integer> endCount = Var.of(0);
        char[] data = randomChars(totalSize, 'a', 'z');
        CharBuffer actual = CharProcessor.from(data).readBlockSize(readBlockSize)
            .transformer(bufferedTransformer(endCount))
            .toCharBuffer();
        assertEquals(CharBuffer.wrap(data), actual);
        assertEquals(1, endCount.get());
    }

    @ParameterizedTest
    @MethodSource("bufferedArgs")
    public void testToStringDoesNotConsumeSource(int totalSize, int readBlockSize) throws Exception {
        char[] data = randomChars(totalSize, 'a', 'z');
        String str = new String(data);
        CharProcessor processor = CharProcessor.from(data).readBlockSize(readBlockSize);
        assertEquals(
            "CharProcessor{readLimit=-1, readBlockSize=" + readBlockSize + "}",
            processor.toString()
        );
        assertEquals(str, processor.asString());
    }

    @ParameterizedTest
    @MethodSource("bufferedArgs")
    public void testAsString(int totalSize, int readBlockSize) throws Exception {
        Var<Integer> endCount = Var.of(0);
        char[] data = randomChars(totalSize, 'a', 'z');
        String str = new String(data);
        String actual = CharProcessor.from(data).readBlockSize(readBlockSize)
            .transformer(bufferedTransformer(endCount))
            .asString();
        assertEquals(str, actual);
        assertEquals(1, endCount.get());
    }

    @ParameterizedTest
    @MethodSource("bufferedArgs")
    public void testToByteEncoder(int totalSize, int readBlockSize) throws Exception {
        Var<Integer> endCount = Var.of(0);
        char[] data = randomChars(totalSize, 'a', 'z');
        String str = new String(data);
        String actual = CharProcessor.from(data).readBlockSize(readBlockSize)
            .transformer(bufferedTransformer(endCount))
            .toByteEncoder(CharsKit.defaultCharset())
            .asString(CharsKit.defaultCharset());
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
        assertThrows(IllegalArgumentException.class, () -> CharProcessor.from(new char[0]).readLimit(-1));
    }

    @Test
    public void testInvalidFromRange() {
        assertThrows(IndexOutOfBoundsException.class, () -> CharProcessor.from(new char[0], 0, 1));
    }

    @Test
    public void testInvalidProcessToArrayOffset() {
        assertThrows(IndexOutOfBoundsException.class, () ->
            CharProcessor.from(new char[0]).processTo(new char[0], 1));
    }

    @Test
    public void testProcessIoError() {
        ScriptedReader err = new ScriptedReader(new char[0]);
        err.nextOp(ScriptedOp.ioException(), 99);
        assertThrows(IORuntimeException.class, () -> CharProcessor.from(err).process());
    }

    @Test
    public void testProcessToAppendableIoError() {
        Writer errWriter = IOKit.wrapWriter(new ThrowingOutputStream());
        assertThrows(IORuntimeException.class, () ->
            CharProcessor.from(new char[10]).processTo(errWriter));
    }

    @Test
    public void testProcessToArrayOverflow() {
        assertThrows(IORuntimeException.class, () ->
            CharProcessor.from(new char[10]).processTo(new char[1]));
    }

    @Test
    public void testProcessToArrayWithOffsetOverflow() {
        assertThrows(IORuntimeException.class, () ->
            CharProcessor.from(new char[10], 0, 5).processTo(new char[1], 0));
    }

    @Test
    public void testProcessToBufferOverflow() {
        assertThrows(IORuntimeException.class, () ->
            CharProcessor.from(new char[10]).processTo(CharBuffer.allocate(0)));
    }

    @Test
    public void testWriteToUnsupported() {
        invokeThrows(UnsupportedOperationException.class, WRITE_TO, CharProcessor.from(new char[0]),
            CharBuffer.allocate(10), String.class);
    }

    private static CharProcessor configure(
        CharProcessor processor,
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

    private static CharTransformer timesTransformer(int readBlockSize, Var<Integer> endCount) {
        return CharTransformer.withFixedBlockSize((d, e) -> {
            if (e) {
                incrementAndGet(endCount);
            }
            CharBuffer ret = CharBuffer.allocate(d.remaining() * 2);
            while (d.hasRemaining()) {
                char next = d.get();
                ret.put(next);
                ret.put(next);
            }
            ret.flip();
            return ret;
        }, readBlockSize + 1);
    }

    private static CharTransformer bufferedTransformer(Var<Integer> endCount) {
        return CharTransformer.withRemainingBuffered((d, e) -> {
            if (e) {
                incrementAndGet(endCount);
                return d;
            }
            return CharBuffer.allocate(0);
        });
    }

    private static char[] timesData(char[] data) {
        char[] ret = new char[data.length * 4];
        for (int i = 0; i < data.length; i++) {
            ret[i * 4] = data[i];
            ret[i * 4 + 1] = data[i];
            ret[i * 4 + 2] = data[i];
            ret[i * 4 + 3] = data[i];
        }
        return ret;
    }

    private static char[] limitedData(char[] data, int totalSize, int limit, boolean useLimit) {
        return useLimit ? Arrays.copyOf(data, dstSize(totalSize, limit)) : data;
    }

    private static char[] expectedData(
        char[] data, int totalSize, int limit, boolean useLimit, boolean useTransformers
    ) {
        char[] limited = limitedData(data, totalSize, limit, useLimit);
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

    private static CharProcessor throwingTransformerProcessor() {
        return CharProcessor.from(new char[]{'a'})
            .transformer((data, end) -> {
                throw new IOException("test");
            });
    }

    private static Stream<Executable> transformerErrorCalls() {
        return Stream.of(
            () -> throwingTransformerProcessor().process(),
            () -> throwingTransformerProcessor().processTo(IOKit.nullWriter()),
            () -> throwingTransformerProcessor().processTo(new char[1]),
            () -> throwingTransformerProcessor().processTo(new char[1], 0),
            () -> throwingTransformerProcessor().processTo(CharBuffer.allocate(1))
        );
    }

    private static Stream<Executable> invalidBlockSizeArgs() {
        return Stream.<Executable>of(
            () -> CharProcessor.from(new char[0])
                .transformer(CharTransformer.withFixedBlockSize(CharTransformer.identity(), -1)),
            () -> CharProcessor.from(new char[0])
                .transformer(CharTransformer.withFixedBlockSize(CharTransformer.identity(), 0)),
            () -> CharProcessor.from(new char[0])
                .transformer(CharTransformer.withMultipleOfBlockSize(CharTransformer.identity(), -1)),
            () -> CharProcessor.from(new char[0])
                .transformer(CharTransformer.withMultipleOfBlockSize(CharTransformer.identity(), 0))
        );
    }

    private static Stream<Executable> invalidReadBlockSizeArgs() {
        return Stream.<Executable>of(
            () -> CharProcessor.from(new char[0]).readBlockSize(0),
            () -> CharProcessor.from(new char[0]).readBlockSize(-1)
        );
    }
}
