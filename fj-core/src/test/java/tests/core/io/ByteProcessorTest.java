package tests.core.io;

import internal.test.io.scripted.ScriptedInputStream;
import internal.test.io.scripted.ScriptedOp;
import internal.test.throwing.ThrowingOutputStream;
import org.junit.jupiter.api.Test;
import space.sunqian.fj.base.bytes.BytesBuilder;
import space.sunqian.fj.base.chars.CharsKit;
import space.sunqian.fj.base.lang.Var;
import space.sunqian.fj.io.BufferKit;
import space.sunqian.fj.io.ByteChunk;
import space.sunqian.fj.io.ByteInput;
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

import static internal.test.FjTester.invokeThrows;
import static internal.test.FjTester.randomBytes;
import static internal.test.FjTester.randomChars;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class ByteProcessorTest {

    @Test
    public void testProcess() throws Exception {
        testProcess(0, 123, 0);
        testProcess(0, 123, 77);
        testProcess(0, 123, 123);
        testProcess(0, 123, 1333);
        testProcess(1333, 123, 0);
        testProcess(1333, 123, 77);
        testProcess(1333, 123, 123);
        testProcess(1333, 123, 777);
        testProcess(123, 1333, 0);
        testProcess(123, 1333, 77);
        testProcess(123, 1333, 123);
        testProcess(123, 1333, 777);
        testProcess(123, 123, 1333);
        testProcess(123, 77, 1333);
        testProcess(77, 123, 1333);
        {
            // exceptions
            assertThrows(IllegalArgumentException.class, () -> ByteProcessor.from(new byte[0]).readBlockSize(0));
            assertThrows(IllegalArgumentException.class, () -> ByteProcessor.from(new byte[0]).readBlockSize(-1));
            assertThrows(IllegalArgumentException.class, () -> ByteProcessor.from(new byte[0]).readLimit(-1));
            assertThrows(IndexOutOfBoundsException.class, () -> ByteProcessor.from(new byte[0], 0, 1));
            assertThrows(IndexOutOfBoundsException.class, () -> ByteProcessor.from(new byte[0]).processTo(new byte[0], 1));
            ScriptedInputStream err = new ScriptedInputStream(new byte[0]);
            err.nextOp(ScriptedOp.ioException(), 99);
            assertThrows(IORuntimeException.class, () ->
                ByteProcessor.from(err).process());
            assertThrows(IORuntimeException.class, () ->
                ByteProcessor.from(new byte[10]).processTo(new ThrowingOutputStream()));
            assertThrows(IORuntimeException.class, () ->
                ByteProcessor.from(new byte[10]).processTo(Channels.newChannel(new ThrowingOutputStream())));
            assertThrows(IORuntimeException.class, () ->
                ByteProcessor.from(new byte[10]).processTo(new byte[1]));
            assertThrows(IORuntimeException.class, () ->
                ByteProcessor.from(new byte[10], 0, 5).processTo(new byte[1], 0));
            assertThrows(IORuntimeException.class, () ->
                ByteProcessor.from(new byte[10]).processTo(ByteBuffer.allocate(0)));
            Method writeTo = ByteProcessor.from(new byte[0]).getClass()
                .getDeclaredMethod("writeTo", ByteBuffer.class, Object.class);
            invokeThrows(UnsupportedOperationException.class, writeTo, ByteProcessor.from(new byte[0]),
                ByteBuffer.allocate(10), String.class);
        }
    }

    private void testProcess(int totalSize, int readBlockSize, int limit) throws Exception {
        Var<Integer> endCount = Var.of(0);
        byte[] data = randomBytes(totalSize);
        byte[] limitedData = Arrays.copyOf(data, dstSize(totalSize, limit));
        byte[] timesData = timesData(data);
        byte[] limitedTimesData = timesData(limitedData);
        {
            // size effect
            assertEquals(
                ByteProcessor.from(data).readBlockSize(readBlockSize).process(),
                totalSize == 0 ? -1 : totalSize
            );
            assertEquals(
                ByteProcessor.from(data).readBlockSize(readBlockSize).readLimit(limit).process(),
                actualSize(totalSize, limit)
            );
            // with transformers
            assertEquals(
                ByteProcessor.from(data).readBlockSize(readBlockSize)
                    .transformer(timesTransformer(readBlockSize, endCount))
                    .transformer(timesTransformer(readBlockSize, endCount))
                    .process(),
                totalSize == 0 ? -1 : totalSize
            );
            assertEquals(2, endCount.get());
            endCount.set(0);
            assertEquals(
                ByteProcessor.from(data).readBlockSize(readBlockSize).readLimit(limit)
                    .transformer(timesTransformer(readBlockSize, endCount))
                    .transformer(timesTransformer(readBlockSize, endCount))
                    .process(),
                actualSize(totalSize, limit)
            );
            assertEquals(2, endCount.get());
            endCount.set(0);
        }
        {
            // to OutputStream
            BytesBuilder builder = new BytesBuilder();
            assertEquals(
                ByteProcessor.from(data).readBlockSize(readBlockSize).processTo(builder),
                totalSize == 0 ? -1 : totalSize
            );
            assertArrayEquals(builder.toByteArray(), data);
            builder.reset();
            assertEquals(
                ByteProcessor.from(data).readBlockSize(readBlockSize).readLimit(limit).processTo(builder),
                actualSize(totalSize, limit)
            );
            assertArrayEquals(builder.toByteArray(), limitedData);
            builder.reset();
            // with transformers
            assertEquals(
                ByteProcessor.from(data).readBlockSize(readBlockSize)
                    .transformer(timesTransformer(readBlockSize, endCount))
                    .transformer(timesTransformer(readBlockSize, endCount))
                    .processTo(builder),
                totalSize == 0 ? -1 : totalSize
            );
            assertEquals(2, endCount.get());
            assertArrayEquals(builder.toByteArray(), timesData);
            builder.reset();
            endCount.set(0);
            assertEquals(
                ByteProcessor.from(data).readBlockSize(readBlockSize).readLimit(limit)
                    .transformer(timesTransformer(readBlockSize, endCount))
                    .transformer(timesTransformer(readBlockSize, endCount))
                    .processTo(builder),
                actualSize(totalSize, limit)
            );
            assertEquals(2, endCount.get());
            assertArrayEquals(builder.toByteArray(), limitedTimesData);
            builder.reset();
            endCount.set(0);
        }
        {
            // to channel
            BytesBuilder builder = new BytesBuilder();
            WritableByteChannel channel = Channels.newChannel(builder);
            assertEquals(
                ByteProcessor.from(data).readBlockSize(readBlockSize).processTo(channel),
                totalSize == 0 ? -1 : totalSize
            );
            assertArrayEquals(builder.toByteArray(), data);
            builder.reset();
            assertEquals(
                ByteProcessor.from(data).readBlockSize(readBlockSize).readLimit(limit).processTo(channel),
                actualSize(totalSize, limit)
            );
            assertArrayEquals(builder.toByteArray(), limitedData);
            builder.reset();
            // with transformers
            assertEquals(
                ByteProcessor.from(data).readBlockSize(readBlockSize)
                    .transformer(timesTransformer(readBlockSize, endCount))
                    .transformer(timesTransformer(readBlockSize, endCount))
                    .processTo(channel),
                totalSize == 0 ? -1 : totalSize
            );
            assertEquals(2, endCount.get());
            assertArrayEquals(builder.toByteArray(), timesData);
            builder.reset();
            endCount.set(0);
            assertEquals(
                ByteProcessor.from(data).readBlockSize(readBlockSize).readLimit(limit)
                    .transformer(timesTransformer(readBlockSize, endCount))
                    .transformer(timesTransformer(readBlockSize, endCount))
                    .processTo(channel),
                actualSize(totalSize, limit)
            );
            assertEquals(2, endCount.get());
            assertArrayEquals(builder.toByteArray(), limitedTimesData);
            builder.reset();
            endCount.set(0);
        }
        {
            // to array
            byte[] dst = new byte[totalSize];
            assertEquals(
                ByteProcessor.from(ByteBuffer.wrap(data)).readBlockSize(readBlockSize).processTo(dst),
                totalSize == 0 ? -1 : totalSize
            );
            assertArrayEquals(dst, data);
            dst = new byte[limitedData.length];
            assertEquals(
                ByteProcessor.from(ByteBuffer.wrap(data)).readBlockSize(readBlockSize).readLimit(limit).processTo(dst),
                actualSize(totalSize, limit)
            );
            assertArrayEquals(dst, limitedData);
            // with transformers
            dst = new byte[timesData.length];
            assertEquals(
                ByteProcessor.from(ByteBuffer.wrap(data)).readBlockSize(readBlockSize)
                    .transformer(timesTransformer(readBlockSize, endCount))
                    .transformer(timesTransformer(readBlockSize, endCount))
                    .processTo(dst),
                totalSize == 0 ? -1 : totalSize
            );
            assertEquals(2, endCount.get());
            assertArrayEquals(dst, timesData);
            endCount.set(0);
            dst = new byte[dstSize(totalSize, limit) * 4];
            assertEquals(
                ByteProcessor.from(ByteBuffer.wrap(data)).readBlockSize(readBlockSize).readLimit(limit)
                    .transformer(timesTransformer(readBlockSize, endCount))
                    .transformer(timesTransformer(readBlockSize, endCount))
                    .processTo(dst),
                actualSize(totalSize, limit)
            );
            assertEquals(2, endCount.get());
            assertArrayEquals(dst, limitedTimesData);
            endCount.set(0);
        }
        {
            // to array offset
            byte[] dst = new byte[totalSize + 5];
            assertEquals(
                ByteProcessor.from(data).readBlockSize(readBlockSize).processTo(dst, 5),
                totalSize == 0 ? -1 : totalSize
            );
            assertArrayEquals(Arrays.copyOfRange(dst, 5, dst.length), data);
            dst = new byte[limitedData.length + 5];
            assertEquals(
                ByteProcessor.from(data).readBlockSize(readBlockSize).readLimit(limit).processTo(dst, 5),
                actualSize(totalSize, limit)
            );
            assertArrayEquals(
                Arrays.copyOfRange(dst, 5, dst.length),
                limitedData
            );
            // with transformers
            dst = new byte[timesData.length + 5];
            assertEquals(
                ByteProcessor.from(data).readBlockSize(readBlockSize)
                    .transformer(timesTransformer(readBlockSize, endCount))
                    .transformer(timesTransformer(readBlockSize, endCount))
                    .processTo(dst, 5),
                totalSize == 0 ? -1 : totalSize
            );
            assertEquals(2, endCount.get());
            assertArrayEquals(Arrays.copyOfRange(dst, 5, dst.length), timesData);
            endCount.set(0);
            dst = new byte[limitedTimesData.length + 5];
            assertEquals(
                ByteProcessor.from(data).readBlockSize(readBlockSize).readLimit(limit)
                    .transformer(timesTransformer(readBlockSize, endCount))
                    .transformer(timesTransformer(readBlockSize, endCount))
                    .processTo(dst, 5),
                actualSize(totalSize, limit)
            );
            assertEquals(2, endCount.get());
            assertArrayEquals(
                Arrays.copyOfRange(dst, 5, dst.length),
                limitedTimesData
            );
            endCount.set(0);
        }
        {
            // to buffer
            ByteBuffer dst = ByteBuffer.allocate(totalSize);
            assertEquals(
                ByteProcessor.from(data).readBlockSize(readBlockSize).processTo(dst),
                totalSize == 0 ? -1 : totalSize
            );
            assertArrayEquals(BufferKit.copyContent((ByteBuffer) dst.flip()), data);
            dst = ByteBuffer.allocate(limitedData.length);
            assertEquals(
                ByteProcessor.from(data).readBlockSize(readBlockSize).readLimit(limit).processTo(dst),
                actualSize(totalSize, limit)
            );
            assertArrayEquals(
                BufferKit.copyContent((ByteBuffer) dst.flip()),
                limitedData
            );
            // with transformers
            dst = ByteBuffer.allocate(timesData.length);
            assertEquals(
                ByteProcessor.from(data).readBlockSize(readBlockSize)
                    .transformer(timesTransformer(readBlockSize, endCount))
                    .transformer(timesTransformer(readBlockSize, endCount))
                    .processTo(dst),
                totalSize == 0 ? -1 : totalSize
            );
            assertEquals(2, endCount.get());
            assertArrayEquals(BufferKit.copyContent((ByteBuffer) dst.flip()), timesData);
            endCount.set(0);
            dst = ByteBuffer.allocate(limitedTimesData.length);
            assertEquals(
                ByteProcessor.from(data).readBlockSize(readBlockSize).readLimit(limit)
                    .transformer(timesTransformer(readBlockSize, endCount))
                    .transformer(timesTransformer(readBlockSize, endCount))
                    .processTo(dst),
                actualSize(totalSize, limit)
            );
            assertEquals(2, endCount.get());
            assertArrayEquals(
                BufferKit.copyContent((ByteBuffer) dst.flip()),
                limitedTimesData
            );
            endCount.set(0);
        }
    }

    @Test
    public void testAsInputStreamAndReader() throws Exception {
        testAsInputStreamAndReader(0, 123, 0);
        testAsInputStreamAndReader(0, 123, 37);
        testAsInputStreamAndReader(0, 123, 123);
        testAsInputStreamAndReader(0, 123, 1333);
        testAsInputStreamAndReader(1333, 123, 0);
        testAsInputStreamAndReader(1333, 123, 37);
        testAsInputStreamAndReader(1333, 123, 123);
        testAsInputStreamAndReader(1333, 123, 777);
        testAsInputStreamAndReader(123, 1333, 0);
        testAsInputStreamAndReader(123, 1333, 37);
        testAsInputStreamAndReader(123, 1333, 123);
        testAsInputStreamAndReader(123, 1333, 777);
        testAsInputStreamAndReader(123, 123, 1333);
        testAsInputStreamAndReader(123, 77, 1333);
        testAsInputStreamAndReader(77, 123, 1333);
        {
            // exception
            ScriptedInputStream err = new ScriptedInputStream(new byte[0]);
            err.nextOp(ScriptedOp.ioException(), 99);
            ByteInput reader = ByteInput.from(err);
            assertThrows(IOException.class, () ->
                ByteProcessor.from(reader).transformer(ByteTransformer.identity()).asInputStream().read());
            assertThrows(IOException.class, () ->
                ByteProcessor.from(reader).transformer(ByteTransformer.identity()).asInputStream().close());
        }
    }

    private void testAsInputStreamAndReader(int totalSize, int readBlockSize, int limit) throws Exception {
        Var<Integer> endCount = Var.of(0);
        byte[] data = randomBytes(totalSize);
        byte[] limitedData = Arrays.copyOf(data, dstSize(totalSize, limit));
        byte[] timesData = timesData(data);
        byte[] limitedTimesData = timesData(limitedData);
        {
            assertArrayEquals(
                IOKit.read(ByteProcessor.from(data).readBlockSize(readBlockSize).asInputStream()),
                data.length == 0 ? null : data
            );
            assertArrayEquals(
                IOKit.read(ByteProcessor.from(data).readBlockSize(readBlockSize).readLimit(limit).asInputStream()),
                limitedData.length == 0 ? null : limitedData
            );
            assertArrayEquals(
                IOKit.read(ByteProcessor.from(data).readBlockSize(readBlockSize)
                    .transformer(timesTransformer(readBlockSize, endCount))
                    .transformer(timesTransformer(readBlockSize, endCount))
                    .asInputStream()),
                timesData.length == 0 ? null : timesData
            );
            assertEquals(2, endCount.get());
            endCount.set(0);
            assertArrayEquals(
                IOKit.read(ByteProcessor.from(data).readBlockSize(readBlockSize).readLimit(limit)
                    .transformer(timesTransformer(readBlockSize, endCount))
                    .transformer(timesTransformer(readBlockSize, endCount))
                    .asInputStream()),
                limitedTimesData.length == 0 ? null : limitedTimesData
            );
            assertEquals(2, endCount.get());
            endCount.set(0);
            IOImplsTest.testInputStream(
                ByteProcessor.from(data).readBlockSize(readBlockSize).asInputStream(),
                data,
                false, false, true
            );
            IOImplsTest.testInputStream(
                ByteProcessor.from(data).readBlockSize(readBlockSize).readLimit(limit).asInputStream(),
                limitedData,
                false, false, true
            );
            IOImplsTest.testInputStream(
                ByteProcessor.from(data).readBlockSize(readBlockSize)
                    .transformer(timesTransformer(readBlockSize, endCount))
                    .transformer(timesTransformer(readBlockSize, endCount))
                    .asInputStream(),
                timesData,
                false, true, false
            );
            assertEquals(2, endCount.get());
            endCount.set(0);
            IOImplsTest.testInputStream(
                ByteProcessor.from(data).readBlockSize(readBlockSize).readLimit(limit)
                    .transformer(timesTransformer(readBlockSize, endCount))
                    .transformer(timesTransformer(readBlockSize, endCount))
                    .asInputStream(),
                limitedTimesData,
                false, true, false
            );
            assertEquals(2, endCount.get());
            endCount.set(0);
        }
        {
            // for empty
            assertArrayEquals(
                IOKit.read(ByteProcessor.from(data).readBlockSize(readBlockSize)
                    .transformer(ByteTransformer.identity())
                    .asInputStream()),
                data.length == 0 ? null : data
            );
            IOImplsTest.testInputStream(
                ByteProcessor.from(data).readBlockSize(readBlockSize)
                    .transformer(ByteTransformer.identity())
                    .asInputStream(),
                data,
                false, true, false
            );
            IOImplsTest.testInputStream(
                ByteProcessor.from(data).readBlockSize(readBlockSize).readLimit(limit)
                    .transformer(ByteTransformer.identity())
                    .asInputStream(),
                limitedData,
                false, true, false
            );
        }
        {
            // one by one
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
            assertArrayEquals(builder.toByteArray(), data);
            assertEquals(-1, in.read());
        }
        {
            // reader
            ByteChunk readData = ByteProcessor.from(data).readBlockSize(readBlockSize)
                .asByteInput().read(data.length + 1);
            assertArrayEquals(readData.copyArray(), data);
            assertTrue(readData.end());
            readData = ByteProcessor.from(data).readBlockSize(readBlockSize).readLimit(limit)
                .asByteInput().read(limitedData.length + 1);
            assertArrayEquals(readData.copyArray(), limitedData);
            assertTrue(readData.end());
            readData = ByteProcessor.from(data).readBlockSize(readBlockSize)
                .transformer(timesTransformer(readBlockSize, endCount))
                .transformer(timesTransformer(readBlockSize, endCount))
                .asByteInput().read(timesData.length + 1);
            assertArrayEquals(readData.copyArray(), timesData);
            assertTrue(readData.end());
            assertEquals(2, endCount.get());
            endCount.set(0);
            readData = ByteProcessor.from(data).readBlockSize(readBlockSize).readLimit(limit)
                .transformer(timesTransformer(readBlockSize, endCount))
                .transformer(timesTransformer(readBlockSize, endCount))
                .asByteInput().read(limitedTimesData.length + 1);
            assertArrayEquals(readData.copyArray(), limitedTimesData);
            assertTrue(readData.end());
            assertEquals(2, endCount.get());
            endCount.set(0);
        }
    }

    private int actualSize(int totalSize, int limit) {
        if (totalSize <= 0 || limit <= 0) {
            return -1;
        }
        return Math.min(totalSize, limit);
    }

    private int dstSize(int totalSize, int limit) {
        if (totalSize <= 0 || limit <= 0) {
            return 0;
        }
        return Math.min(totalSize, limit);
    }

    private ByteTransformer timesTransformer(int readBlockSize, Var<Integer> endCount) {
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

    private byte[] timesData(byte[] data) {
        byte[] ret = new byte[data.length * 4];
        for (int i = 0; i < data.length; i++) {
            ret[i * 4] = data[i];
            ret[i * 4 + 1] = data[i];
            ret[i * 4 + 2] = data[i];
            ret[i * 4 + 3] = data[i];
        }
        return ret;
    }

    @Test
    public void testResidualSizeTransformer() throws Exception {
        testResidualSizeTransformer(0, 123, 37);
        testResidualSizeTransformer(0, 123, 123);
        testResidualSizeTransformer(0, 123, 1333);
        testResidualSizeTransformer(1333, 123, 37);
        testResidualSizeTransformer(1333, 123, 123);
        testResidualSizeTransformer(1333, 123, 777);
        testResidualSizeTransformer(123, 1333, 37);
        testResidualSizeTransformer(123, 1333, 123);
        testResidualSizeTransformer(123, 1333, 777);
        testResidualSizeTransformer(123, 123, 1333);
        testResidualSizeTransformer(123, 77, 1333);
        testResidualSizeTransformer(77, 123, 1333);
        testResidualSizeTransformer(256, 64, 32);
        testResidualSizeTransformer(256, 32, 64);
        {
            // exception
            assertThrows(IllegalArgumentException.class, () ->
                ByteProcessor.from(new byte[0])
                    .transformer(ByteTransformer.withFixedBlockSize(ByteTransformer.identity(), -1)));
            assertThrows(IllegalArgumentException.class, () ->
                ByteProcessor.from(new byte[0])
                    .transformer(ByteTransformer.withFixedBlockSize(ByteTransformer.identity(), 0)));
            assertThrows(IllegalArgumentException.class, () ->
                ByteProcessor.from(new byte[0])
                    .transformer(ByteTransformer.withMultipleOfBlockSize(ByteTransformer.identity(), -1)));
            assertThrows(IllegalArgumentException.class, () ->
                ByteProcessor.from(new byte[0])
                    .transformer(ByteTransformer.withMultipleOfBlockSize(ByteTransformer.identity(), 0)));
        }
    }

    private void testResidualSizeTransformer(int totalSize, int readBlockSize, int blockSize) throws Exception {
        Var<Integer> endCount = Var.of(0);
        byte[] data = randomBytes(totalSize);
        BytesBuilder builder = new BytesBuilder();
        {
            // FixedSizeHandler
            assertEquals(
                ByteProcessor.from(data).readBlockSize(readBlockSize)
                    .transformer(ByteTransformer.withFixedBlockSize((d, e) -> {
                        if (e) {
                            incrementAndGet(endCount);
                        } else {
                            assertEquals(d.remaining(), blockSize);
                        }
                        return d;
                    }, blockSize))
                    .processTo(builder),
                totalSize == 0 ? -1 : totalSize
            );
            assertArrayEquals(builder.toByteArray(), data);
            assertEquals(1, endCount.get());
            builder.reset();
            endCount.set(0);
        }
        {
            // MultipleSizeHandler
            assertEquals(
                ByteProcessor.from(data).readBlockSize(readBlockSize)
                    .transformer(ByteTransformer.withMultipleOfBlockSize((d, e) -> {
                        if (e) {
                            incrementAndGet(endCount);
                        } else {
                            assertEquals(0, d.remaining() % blockSize);
                        }
                        return d;
                    }, blockSize))
                    .processTo(builder),
                totalSize == 0 ? -1 : totalSize
            );
            assertArrayEquals(builder.toByteArray(), data);
            assertEquals(1, endCount.get());
            builder.reset();
            endCount.set(0);
        }
    }

    @Test
    public void testBufferedTransformer() throws Exception {
        testBufferedTransformer(0, 123);
        testBufferedTransformer(123, 123);
        testBufferedTransformer(123, 1234);
        testBufferedTransformer(123, 1);
        testBufferedTransformer(123, 2);
        testBufferedTransformer(123, 3);
        testBufferedTransformer(128, 16);
    }

    private void testBufferedTransformer(int totalSize, int readBlockSize) throws Exception {
        Var<Integer> endCount = Var.of(0);
        byte[] data = randomBytes(totalSize);
        BytesBuilder builder = new BytesBuilder();
        {
            // BufferedHandler
            assertEquals(
                ByteProcessor.from(data).readBlockSize(readBlockSize)
                    .transformer(ByteTransformer.withRemainingBuffered((d, e) -> {
                        if (e) {
                            incrementAndGet(endCount);
                            return d;
                        }
                        return null;
                    }))
                    .processTo(builder),
                totalSize == 0 ? -1 : totalSize
            );
            assertArrayEquals(builder.toByteArray(), data);
            assertEquals(1, endCount.get());
            builder.reset();
            endCount.set(0);
        }
    }

    @Test
    public void testToMethods() throws Exception {
        testToMethods(0, 123);
        testToMethods(123, 123);
        testToMethods(123, 1234);
        testToMethods(123, 1);
        testToMethods(123, 2);
        testToMethods(123, 3);
        testToMethods(128, 16);
    }

    private void testToMethods(int totalSize, int readBlockSize) throws Exception {
        Var<Integer> endCount = Var.of(0);
        char[] chars = randomChars(totalSize, 'a', 'z');
        String str = new String(chars);
        byte[] data = str.getBytes(CharsKit.defaultCharset());
        {
            // toArray
            assertArrayEquals(
                ByteProcessor.from(data).readBlockSize(readBlockSize)
                    .transformer(ByteTransformer.withRemainingBuffered((d, e) -> {
                        if (e) {
                            incrementAndGet(endCount);
                            return d;
                        }
                        return null;
                    }))
                    .toByteArray(),
                data
            );
            assertEquals(1, endCount.get());
            endCount.set(0);
        }
        {
            // toByteBuffer
            assertEquals(
                ByteProcessor.from(data).readBlockSize(readBlockSize)
                    .transformer(ByteTransformer.withRemainingBuffered((d, e) -> {
                        if (e) {
                            incrementAndGet(endCount);
                            return d;
                        }
                        return null;
                    }))
                    .toByteBuffer(),
                ByteBuffer.wrap(data)
            );
            assertEquals(1, endCount.get());
            endCount.set(0);
        }
        {
            ByteProcessor processor = ByteProcessor.from(data);
            processor.toString();
            assertEquals(str, processor.asString());
        }
        {
            // asString
            assertEquals(
                ByteProcessor.from(data).readBlockSize(readBlockSize)
                    .transformer(ByteTransformer.withRemainingBuffered((d, e) -> {
                        if (e) {
                            incrementAndGet(endCount);
                            return d;
                        }
                        return null;
                    }))
                    .asString(),
                str
            );
            assertEquals(1, endCount.get());
            endCount.set(0);
            assertEquals(
                ByteProcessor.from(data).readBlockSize(readBlockSize)
                    .transformer(ByteTransformer.withRemainingBuffered((d, e) -> {
                        if (e) {
                            incrementAndGet(endCount);
                            return d;
                        }
                        return null;
                    }))
                    .asString(CharsKit.defaultCharset()),
                str
            );
            assertEquals(1, endCount.get());
            endCount.set(0);
        }
        {
            // toEncoder
            assertEquals(
                ByteProcessor.from(data).readBlockSize(readBlockSize)
                    .transformer(ByteTransformer.withRemainingBuffered((d, e) -> {
                        if (e) {
                            incrementAndGet(endCount);
                            return d;
                        }
                        return null;
                    }))
                    .toCharDecoder(CharsKit.defaultCharset())
                    .asString(),
                str
            );
            assertEquals(1, endCount.get());
            endCount.set(0);
        }
    }

    private static int incrementAndGet(Var<Integer> ref) {
        int value = ref.get() + 1;
        ref.set(value);
        return value;
    }

}
