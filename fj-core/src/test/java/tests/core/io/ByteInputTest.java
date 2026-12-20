package tests.core.io;

import internal.test.io.scripted.ScriptedInputStream;
import internal.test.io.scripted.ScriptedOp;
import internal.test.io.scripted.ScriptedOutputStream;
import internal.test.throwing.ThrowingOutputStream;
import org.junit.jupiter.api.Test;
import space.sunqian.annotation.Nonnull;
import space.sunqian.fj.base.bytes.BytesBuilder;
import space.sunqian.fj.io.BufferKit;
import space.sunqian.fj.io.ByteChunk;
import space.sunqian.fj.io.ByteInput;
import space.sunqian.fj.io.IOKit;
import space.sunqian.fj.io.IORuntimeException;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.channels.Channels;
import java.nio.channels.ReadableByteChannel;
import java.nio.channels.WritableByteChannel;
import java.util.Arrays;
import java.util.function.Supplier;

import static internal.test.FjTester.randomBytes;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class ByteInputTest {

    private static final int DST_SIZE = 256;

    @Test
    public void testReadBytes() throws Exception {
        testReadBytes(0, 1);
        testReadBytes(1, 1);
        testReadBytes(32, 1);
        testReadBytes(32, 16);
        testReadBytes(32, 32);
        testReadBytes(32, 64);
        testReadBytes(128, 16);
        testReadBytes(128, 33);
        testReadBytes(128, 111);
        testReadBytes(128, 128);
        testReadBytes(128, 129);
        testReadBytes(128, 1024);

        // error
        testReadBytesError();
    }

    private void testReadBytesError() throws Exception {
        ScriptedInputStream tr = new ScriptedInputStream(new byte[10]);
        tr.nextOp(ScriptedOp.ioException(), 99);
        assertThrows(IORuntimeException.class, () -> ByteInput.from(tr).skip(100));
        assertThrows(IORuntimeException.class, () -> ByteInput.from(Channels.newChannel(tr)).skip(100));
    }

    private void testReadBytes(int dataSize, int readSize) throws Exception {
        byte[] data = randomBytes(dataSize);

        // input stream
        testByteInputFromInputStream(data, readSize);

        // channel
        testByteInputFromChannel(data, readSize);

        // byte array
        testByteInputFromByteArray(data, readSize);

        // buffer
        testByteInputFromBuffer(data, readSize);

        // limited
        testByteInputWithLimit(data, readSize);
    }

    private void testByteInputFromInputStream(byte[] data, int readSize) throws Exception {
        testReadBytes(ByteInput.from(new ByteArrayInputStream(data)), data, readSize, false);
        testSkipBytes(ByteInput.from(new ByteArrayInputStream(data)), data, readSize);
        testReadBytes(ByteInput.from(new ScriptedInputStream(data).maxReadSize(1)), data, readSize, false);
        testSkipBytes(ByteInput.from(new ScriptedInputStream(data).maxReadSize(1)), data, readSize);
        ScriptedInputStream tr = new ScriptedInputStream(data);
        tr.nextOp(ScriptedOp.readZero());
        testSkipBytes(ByteInput.from(tr), data, readSize);
    }

    private void testByteInputFromChannel(byte[] data, int readSize) throws Exception {
        testReadBytes(
            ByteInput.from(Channels.newChannel(new ByteArrayInputStream(data))),
            data, readSize, false
        );
        testSkipBytes(ByteInput.from(Channels.newChannel(new ByteArrayInputStream(data))), data, readSize);
        testReadBytes(
            ByteInput.from(Channels.newChannel(new ScriptedInputStream(data).maxReadSize(1))),
            data, readSize, false
        );
        testSkipBytes(ByteInput.from(Channels.newChannel(new ScriptedInputStream(data).maxReadSize(1))), data, readSize);
    }

    private void testByteInputFromByteArray(byte[] data, int readSize) throws Exception {
        testReadBytes(ByteInput.from(data), data, readSize, true);
        testSkipBytes(ByteInput.from(data), data, readSize);
        byte[] dataPadding = new byte[data.length + 66];
        System.arraycopy(data, 0, dataPadding, 33, data.length);
        testReadBytes(
            ByteInput.from(dataPadding, 33, data.length),
            Arrays.copyOfRange(dataPadding, 33, 33 + data.length),
            readSize, true
        );
        testSkipBytes(ByteInput.from(dataPadding, 33, data.length), data, readSize);
    }

    private void testByteInputFromBuffer(byte[] data, int readSize) throws Exception {
        testReadBytes(ByteInput.from(ByteBuffer.wrap(data)), data, readSize, true);
        testSkipBytes(ByteInput.from(ByteBuffer.wrap(data)), data, readSize);
    }

    private void testByteInputWithLimit(byte[] data, int readSize) throws Exception {
        testReadBytes(
            ByteInput.from(data).limited(data.length),
            data,
            readSize, true
        );
        testSkipBytes(
            ByteInput.from(data),
            data,
            readSize
        );
        testReadBytes(
            ByteInput.from(data).limited(data.length + 5),
            data,
            readSize, true
        );
        testSkipBytes(
            ByteInput.from(data).limited(data.length + 5),
            data,
            readSize
        );
        testReadBytes(
            ByteInput.from(new ByteArrayInputStream(data)).limited(data.length + 5),
            data,
            readSize, false
        );
        testSkipBytes(
            ByteInput.from(new ByteArrayInputStream(data)).limited(data.length + 5),
            data,
            readSize
        );
        if (data.length > 5) {
            testReadBytes(
                ByteInput.from(data).limited(data.length - 5),
                Arrays.copyOf(data, data.length - 5),
                readSize, true
            );
            testSkipBytes(
                ByteInput.from(data).limited(data.length - 5),
                Arrays.copyOf(data, data.length - 5),
                readSize
            );
        }
    }

    private void testReadBytes(ByteInput reader, byte[] data, int readSize, boolean preKnown) {
        assertFalse(reader.read(0).end());
        assertFalse(reader.read(0).data().hasRemaining());
        int hasRead = 0;
        while (hasRead < data.length) {
            ByteChunk segment = reader.read(readSize);
            int actualLen = Math.min(readSize, data.length - hasRead);
            assertArrayEquals(
                BufferKit.copyContent(segment.data()),
                Arrays.copyOfRange(data, hasRead, hasRead + actualLen)
            );
            hasRead += actualLen;
            if (hasRead >= data.length) {
                if (actualLen < readSize) {
                    assertTrue(segment.end());
                } else {
                    assertEquals(segment.end(), preKnown);
                }
            }
        }
        assertFalse(reader.read(0).end());
        assertFalse(reader.read(0).data().hasRemaining());
        assertTrue(reader.read(1).end());
        assertFalse(reader.read(1).data().hasRemaining());
    }

    private void testSkipBytes(ByteInput reader, byte[] data, int readSize) {
        assertEquals(0, reader.skip(0));
        int hasRead = 0;
        while (hasRead < data.length) {
            long skipped = reader.skip(readSize);
            int actualLen = Math.min(readSize, data.length - hasRead);
            assertEquals(skipped, actualLen);
            hasRead += actualLen;
        }
        assertEquals(0, reader.skip(0));
        assertEquals(0, reader.skip(1));
    }

    @Test
    public void testReadBytesTo() {
        testReadBytesTo(0, 0);
        testReadBytesTo(0, 1);
        testReadBytesTo(1, 1);
        testReadBytesTo(2, 2);
        testReadBytesTo(64, 1);
        testReadBytesTo(64, 33);
        testReadBytesTo(64, 64);
        testReadBytesTo(64, 111);
        testReadBytesTo(111, 77);
        testReadBytesTo(111, 111);
        testReadBytesTo(111, 333);
        testReadBytesTo(DST_SIZE, DST_SIZE);
        testReadBytesTo(DST_SIZE, DST_SIZE + 6);
        testReadBytesTo(DST_SIZE, DST_SIZE - 6);

        {
            // read to channel error
            ByteInput reader = ByteInput.from(new byte[128]);
            WritableByteChannel errCh = Channels.newChannel(new ThrowingOutputStream());
            assertThrows(IORuntimeException.class, () -> reader.readTo(errCh));
            assertThrows(IORuntimeException.class, () -> ByteInput.from(new byte[128]).readTo(errCh, 1));
        }
    }

    private void testReadBytesTo(int dataSize, int readSize) {
        byte[] data = randomBytes(dataSize);
        byte[] dataPadding = new byte[data.length + 66];
        System.arraycopy(data, 0, dataPadding, 33, data.length);
        {
            // input stream
            testReadBytesTo(() -> ByteInput.from(new ByteArrayInputStream(data)), data, readSize);
            testReadBytesTo(() -> ByteInput.from(new ScriptedInputStream(data).maxReadSize(1)), data, readSize);
        }
        {
            // channel
            testReadBytesTo(() -> ByteInput.from(Channels.newChannel(new ByteArrayInputStream(data))), data, readSize);
            testReadBytesTo(() -> ByteInput.from(Channels.newChannel(new ScriptedInputStream(data).maxReadSize(1))), data, readSize);
        }
        {
            // byte array
            testReadBytesTo(() -> ByteInput.from(data), data, readSize);
            testReadBytesTo(() -> ByteInput.from(dataPadding, 33, data.length), data, readSize);
        }
        {
            // byte buffer
            testReadBytesTo(() -> ByteInput.from(ByteBuffer.wrap(data)), data, readSize);
            testReadBytesTo(() -> ByteInput.from(BufferKit.copyDirect(data)), data, readSize);
        }
        {
            // limited
            testReadBytesTo(() ->
                ByteInput.from(new ByteArrayInputStream(data)).limited(data.length), data, readSize);
            testReadBytesTo(() ->
                ByteInput.from(new ByteArrayInputStream(data)).limited(data.length + 5), data, readSize);
            if (data.length > 5) {
                testReadBytesTo(() ->
                        ByteInput.from(new ByteArrayInputStream(data)).limited(data.length - 5),
                    Arrays.copyOf(data, data.length - 5),
                    readSize
                );
            }
        }
    }

    private void testReadBytesTo(Supplier<ByteInput> supplier, byte[] data, int readSize) {
        {
            // to output stream
            BytesBuilder builder = new BytesBuilder();
            if (data.length == 0) {
                ByteInput reader = supplier.get();
                assertEquals(-1, reader.readTo(builder));
                assertEquals(0, reader.readTo(builder, 0));
                reader.close();
                assertEquals(0, reader.readTo(builder, 0));
            } else {
                ByteInput reader = supplier.get();
                assertEquals(0, reader.readTo(builder, 0));
                if (reader.markSupported()) {
                    reader.mark();
                }
                long hasRead = reader.readTo(builder, readSize);
                assertEquals(hasRead, Math.min(readSize, data.length));
                long restLen = data.length - hasRead;
                assertEquals(reader.readTo(builder), restLen == 0 ? -1 : restLen);
                assertArrayEquals(builder.toByteArray(), data);
                if (reader.markSupported()) {
                    reader.reset();
                    builder.reset();
                    hasRead = reader.readTo(builder, readSize);
                    assertEquals(hasRead, Math.min(readSize, data.length));
                    restLen = data.length - hasRead;
                    assertEquals(reader.readTo(builder), restLen == 0 ? -1 : restLen);
                    assertArrayEquals(builder.toByteArray(), data);
                }
                assertEquals(-1, reader.readTo(builder));
                assertEquals(-1, reader.readTo(builder, 66));
                reader.close();
                assertEquals(0, reader.readTo(builder, 0));
            }
            // error
            assertThrows(IllegalArgumentException.class, () -> supplier.get().readTo(builder, -1));
            if (data.length > 0) {
                assertThrows(IORuntimeException.class, () -> supplier.get().readTo(new ThrowingOutputStream()));
                assertThrows(IORuntimeException.class, () -> supplier.get().readTo(new ThrowingOutputStream(), 1));
            }
        }
        {
            // to channel
            BytesBuilder builder = new BytesBuilder();
            WritableByteChannel channel = Channels.newChannel(builder);
            if (data.length == 0) {
                ByteInput reader = supplier.get();
                assertEquals(-1, reader.readTo(channel));
                assertEquals(0, reader.readTo(channel, 0));
                reader.close();
                assertEquals(0, reader.readTo(channel, 0));
            } else {
                ByteInput reader = supplier.get();
                assertEquals(0, reader.readTo(channel, 0));
                if (reader.markSupported()) {
                    reader.mark();
                }
                long hasRead = reader.readTo(channel, readSize);
                assertEquals(hasRead, Math.min(readSize, data.length));
                long restLen = data.length - hasRead;
                assertEquals(reader.readTo(channel), restLen == 0 ? -1 : restLen);
                assertArrayEquals(builder.toByteArray(), data);
                if (reader.markSupported()) {
                    reader.reset();
                    builder.reset();
                    hasRead = reader.readTo(channel, readSize);
                    assertEquals(hasRead, Math.min(readSize, data.length));
                    restLen = data.length - hasRead;
                    assertEquals(reader.readTo(channel), restLen == 0 ? -1 : restLen);
                    assertArrayEquals(builder.toByteArray(), data);
                }
                assertEquals(-1, reader.readTo(channel));
                assertEquals(-1, reader.readTo(channel, 66));
                reader.close();
                assertEquals(0, reader.readTo(channel, 0));
            }
            // error
            assertThrows(IllegalArgumentException.class, () -> supplier.get().readTo(builder, -1));
            if (data.length > 0) {
                assertThrows(IORuntimeException.class, () -> supplier.get().readTo(new ThrowingOutputStream()));
                assertThrows(IORuntimeException.class, () -> supplier.get().readTo(new ThrowingOutputStream(), 1));
            }
        }

        {
            // short-write channel
            BytesBuilder builder = new BytesBuilder();
            ScriptedOutputStream out = new ScriptedOutputStream();
            WritableByteChannel channel = Channels.newChannel(out);
            if (data.length == 0) {
                ByteInput reader = supplier.get();
                assertEquals(-1, reader.readTo(channel));
                assertEquals(0, reader.readTo(channel, 0));
                reader.close();
                assertEquals(0, reader.readTo(channel, 0));
            } else {
                ByteInput reader = supplier.get();
                assertEquals(0, reader.readTo(channel, 0));
                if (reader.markSupported()) {
                    reader.mark();
                }
                long hasRead = reader.readTo(channel, readSize);
                assertEquals(hasRead, Math.min(readSize, data.length));
                long restLen = data.length - hasRead;
                assertEquals(reader.readTo(channel), restLen == 0 ? -1 : restLen);
                assertArrayEquals(out.toByteArray(), data);
                if (reader.markSupported()) {
                    reader.reset();
                    out = new ScriptedOutputStream();
                    channel = Channels.newChannel(out);
                    hasRead = reader.readTo(channel, readSize);
                    assertEquals(hasRead, Math.min(readSize, data.length));
                    restLen = data.length - hasRead;
                    assertEquals(reader.readTo(channel), restLen == 0 ? -1 : restLen);
                    assertArrayEquals(out.toByteArray(), data);
                }
                assertEquals(-1, reader.readTo(channel));
                assertEquals(-1, reader.readTo(channel, 66));
                reader.close();
                assertEquals(0, reader.readTo(channel, 0));
            }
            // error
            assertThrows(IllegalArgumentException.class, () -> supplier.get().readTo(builder, -1));
            if (data.length > 0) {
                assertThrows(IORuntimeException.class, () -> supplier.get().readTo(new ThrowingOutputStream()));
                assertThrows(IORuntimeException.class, () -> supplier.get().readTo(new ThrowingOutputStream(), 1));
            }
        }
        {
            // to byte array full
            if (data.length == 0) {
                ByteInput reader = supplier.get();
                assertEquals(0, reader.readTo(new byte[0]));
                assertEquals(-1, reader.readTo(new byte[1]));
                reader.close();
                assertEquals(0, reader.readTo(new byte[0]));
            } else {
                ByteInput reader = supplier.get();
                assertEquals(0, reader.readTo(new byte[0]));
                byte[] dst = new byte[DST_SIZE];
                if (reader.markSupported()) {
                    reader.mark();
                }
                int actualLen = reader.readTo(dst);
                assertEquals(actualLen, Math.min(data.length, DST_SIZE));
                assertArrayEquals(Arrays.copyOf(dst, actualLen), Arrays.copyOf(data, actualLen));
                if (reader.markSupported()) {
                    reader.reset();
                    dst = new byte[DST_SIZE];
                    actualLen = reader.readTo(dst);
                    assertEquals(actualLen, Math.min(data.length, DST_SIZE));
                    assertArrayEquals(Arrays.copyOf(dst, actualLen), Arrays.copyOf(data, actualLen));
                }
                // read all
                reader = supplier.get();
                dst = new byte[data.length];
                assertEquals(reader.readTo(dst), data.length);
                assertArrayEquals(dst, data);
                assertEquals(-1, reader.readTo(new byte[1]));
                reader.close();
                assertEquals(0, reader.readTo(new byte[0]));
            }
        }
        {
            // to byte array offset
            if (data.length == 0) {
                ByteInput reader = supplier.get();
                assertEquals(0, reader.readTo(new byte[0], 0, 0));
                assertEquals(-1, reader.readTo(new byte[1], 0, 1));
                reader.close();
                assertEquals(0, reader.readTo(new byte[0], 0, 0));
            } else {
                ByteInput reader = supplier.get();
                assertEquals(0, reader.readTo(new byte[0], 0, 0));
                byte[] dst = new byte[DST_SIZE + 6];
                if (reader.markSupported()) {
                    reader.mark();
                }
                int actualLen = reader.readTo(dst, 3, Math.min(readSize, DST_SIZE));
                assertEquals(actualLen, minSize(data.length, readSize, DST_SIZE));
                assertArrayEquals(Arrays.copyOfRange(dst, 3, 3 + actualLen), Arrays.copyOf(data, actualLen));
                if (reader.markSupported()) {
                    reader.reset();
                    dst = new byte[DST_SIZE + 6];
                    actualLen = reader.readTo(dst, 3, Math.min(readSize, DST_SIZE));
                    assertEquals(actualLen, minSize(data.length, readSize, DST_SIZE));
                    assertArrayEquals(Arrays.copyOfRange(dst, 3, 3 + actualLen), Arrays.copyOf(data, actualLen));
                }
                // read all
                reader = supplier.get();
                dst = new byte[data.length + 2];
                assertEquals(reader.readTo(dst, 1, data.length), data.length);
                assertArrayEquals(Arrays.copyOfRange(dst, 1, 1 + data.length), data);
                assertEquals(-1, reader.readTo(new byte[1], 0, 1));
                reader.close();
                assertEquals(0, reader.readTo(new byte[0], 0, 0));
            }
            // error
            assertThrows(IndexOutOfBoundsException.class, () -> supplier.get().readTo(new byte[0], 0, -1));
            assertThrows(IndexOutOfBoundsException.class, () -> supplier.get().readTo(new byte[0], 0, 1));
        }
        {
            // to buffer full
            if (data.length == 0) {
                ByteInput reader = supplier.get();
                assertEquals(0, reader.readTo(ByteBuffer.allocate(0)));
                assertEquals(-1, reader.readTo(ByteBuffer.allocate(1)));
                assertEquals(0, reader.readTo(ByteBuffer.allocateDirect(0)));
                assertEquals(-1, reader.readTo(ByteBuffer.allocateDirect(1)));
                reader.close();
                assertEquals(0, reader.readTo(ByteBuffer.allocate(0)));
                assertEquals(0, reader.readTo(ByteBuffer.allocateDirect(0)));
            } else {
                ByteInput reader = supplier.get();
                assertEquals(0, reader.readTo(ByteBuffer.allocate(0)));
                assertEquals(0, reader.readTo(ByteBuffer.allocateDirect(0)));
                ByteBuffer dst = ByteBuffer.allocate(DST_SIZE);
                if (reader.markSupported()) {
                    reader.mark();
                }
                int actualLen = reader.readTo(dst);
                assertEquals(actualLen, Math.min(data.length, DST_SIZE));
                dst.flip();
                assertArrayEquals(BufferKit.copyContent(dst), Arrays.copyOf(data, actualLen));
                if (reader.markSupported()) {
                    reader.reset();
                    dst = ByteBuffer.allocateDirect(DST_SIZE);
                    actualLen = reader.readTo(dst);
                    assertEquals(actualLen, Math.min(data.length, DST_SIZE));
                    dst.flip();
                    assertArrayEquals(BufferKit.copyContent(dst), Arrays.copyOf(data, actualLen));
                }
                // read all
                reader = supplier.get();
                dst = ByteBuffer.allocate(data.length);
                assertEquals(reader.readTo(dst), data.length);
                dst.flip();
                assertArrayEquals(BufferKit.copyContent(dst), data);
                assertEquals(-1, reader.readTo(ByteBuffer.allocate(1)));
                assertEquals(-1, reader.readTo(ByteBuffer.allocateDirect(1)));
                reader.close();
                assertEquals(0, reader.readTo(ByteBuffer.allocate(0)));
                assertEquals(0, reader.readTo(ByteBuffer.allocateDirect(0)));
            }
            // error
            if (data.length > 0) {
                assertThrows(IORuntimeException.class, () ->
                    supplier.get().readTo(ByteBuffer.allocate(1).asReadOnlyBuffer()));
                assertThrows(IORuntimeException.class, () ->
                    supplier.get().readTo(ByteBuffer.allocateDirect(1).asReadOnlyBuffer()));
            }
        }
        {
            // to buffer offset
            if (data.length == 0) {
                ByteInput reader = supplier.get();
                assertEquals(0, reader.readTo(ByteBuffer.allocate(1), 0));
                assertEquals(0, reader.readTo(ByteBuffer.allocate(0), 1));
                assertEquals(-1, reader.readTo(ByteBuffer.allocate(1), 1));
                assertEquals(0, reader.readTo(ByteBuffer.allocateDirect(1), 0));
                assertEquals(0, reader.readTo(ByteBuffer.allocateDirect(0), 1));
                assertEquals(-1, reader.readTo(ByteBuffer.allocateDirect(1), 1));
                reader.close();
                assertEquals(0, reader.readTo(ByteBuffer.allocate(1), 0));
                assertEquals(0, reader.readTo(ByteBuffer.allocate(0), 1));
                assertEquals(0, reader.readTo(ByteBuffer.allocateDirect(1), 0));
                assertEquals(0, reader.readTo(ByteBuffer.allocateDirect(0), 1));
            } else {
                ByteInput reader = supplier.get();
                assertEquals(0, reader.readTo(ByteBuffer.allocate(1), 0));
                assertEquals(0, reader.readTo(ByteBuffer.allocate(0), 1));
                assertEquals(0, reader.readTo(ByteBuffer.allocateDirect(1), 0));
                assertEquals(0, reader.readTo(ByteBuffer.allocateDirect(0), 1));
                ByteBuffer dst = ByteBuffer.allocate(DST_SIZE);
                if (reader.markSupported()) {
                    reader.mark();
                }
                int actualLen = reader.readTo(dst, readSize);
                assertEquals(actualLen, minSize(data.length, readSize, DST_SIZE));
                dst.flip();
                assertArrayEquals(BufferKit.copyContent(dst), Arrays.copyOf(data, actualLen));
                if (reader.markSupported()) {
                    reader.reset();
                    dst = ByteBuffer.allocateDirect(DST_SIZE);
                    actualLen = reader.readTo(dst, readSize);
                    assertEquals(actualLen, minSize(data.length, readSize, DST_SIZE));
                    dst.flip();
                    assertArrayEquals(BufferKit.copyContent(dst), Arrays.copyOf(data, actualLen));
                }
                // read all
                reader = supplier.get();
                dst = ByteBuffer.allocate(data.length);
                assertEquals(reader.readTo(dst, data.length), data.length);
                dst.flip();
                assertArrayEquals(BufferKit.copyContent(dst), data);
                assertEquals(-1, reader.readTo(ByteBuffer.allocate(1), 1));
                assertEquals(-1, reader.readTo(ByteBuffer.allocateDirect(1), 1));
                reader.close();
                assertEquals(0, reader.readTo(ByteBuffer.allocate(1), 0));
                assertEquals(0, reader.readTo(ByteBuffer.allocate(0), 1));
                assertEquals(0, reader.readTo(ByteBuffer.allocateDirect(1), 0));
                assertEquals(0, reader.readTo(ByteBuffer.allocateDirect(0), 1));
            }
            // error
            assertThrows(IllegalArgumentException.class, () ->
                supplier.get().readTo(ByteBuffer.allocate(1), -1));
            if (data.length > 0) {
                assertThrows(IORuntimeException.class, () ->
                    supplier.get().readTo(ByteBuffer.allocate(1).asReadOnlyBuffer(), 1));
                assertThrows(IORuntimeException.class, () ->
                    supplier.get().readTo(ByteBuffer.allocateDirect(1).asReadOnlyBuffer(), 1));
            }
        }
    }

    private int minSize(int totalSize, int readSize, int remaining) {
        return Math.min(remaining, Math.min(totalSize, readSize));
    }

    @Test
    public void testAvailable() throws Exception {
        testAvailable(16);
        testAvailable(32);
        testAvailable(IOKit.bufferSize());
        testAvailable(IOKit.bufferSize() + 1);

        class ZeroIn extends InputStream {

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

        {
            // limited
            ByteInput reader1 = ByteInput.from(new ZeroIn()).limited(11);
            assertEquals(0, reader1.drainTo(IOKit.nullOutputStream()));
            assertEquals(0, reader1.drainTo(IOKit.nullOutputStream(), 100));
            assertEquals(0, reader1.drainTo(Channels.newChannel(IOKit.nullOutputStream())));
            assertEquals(0, reader1.drainTo(Channels.newChannel(IOKit.nullOutputStream()), 100));
            assertEquals(0, reader1.drainTo(new byte[1]));
            assertEquals(0, reader1.drainTo(new byte[1], 0, 1));
            assertEquals(0, reader1.drainTo(ByteBuffer.allocate(1)));
            assertEquals(0, reader1.drainTo(ByteBuffer.allocate(1), 1));
            // -1
            ByteInput reader2 = ByteInput.from(new ByteArrayInputStream(new byte[10])).limited(1);
            assertEquals(1, reader2.drainTo(IOKit.nullOutputStream()));
            assertEquals(-1, reader2.drainTo(IOKit.nullOutputStream()));
            assertEquals(-1, reader2.drainTo(IOKit.nullOutputStream(), 1));
            assertEquals(-1, reader2.drainTo(Channels.newChannel(IOKit.nullOutputStream())));
            assertEquals(-1, reader2.drainTo(Channels.newChannel(IOKit.nullOutputStream()), 100));
            assertEquals(-1, reader2.drainTo(new byte[1]));
            assertEquals(-1, reader2.drainTo(new byte[1], 0, 1));
            assertEquals(-1, reader2.drainTo(ByteBuffer.allocate(1)));
            assertEquals(-1, reader2.drainTo(ByteBuffer.allocate(1), 1));
            // 0
            assertEquals(0, reader2.drainTo(IOKit.nullOutputStream(), 0));
            assertEquals(0, reader2.drainTo(Channels.newChannel(IOKit.nullOutputStream()), 0));
            assertEquals(0, reader2.drainTo(new byte[0]));
            assertEquals(0, reader2.drainTo(new byte[1], 0, 0));
            assertEquals(0, reader2.drainTo(ByteBuffer.allocate(0)));
            assertEquals(0, reader2.drainTo(ByteBuffer.allocate(0), 1));
            assertEquals(0, reader2.drainTo(ByteBuffer.allocate(1), 0));
        }
    }

    private void testAvailable(int size) throws Exception {
        byte[] src = randomBytes(size);

        class In extends InputStream {

            private final byte[] data = src;
            private int pos = 0;
            private boolean zero = true;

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
                } else {
                    zero = true;
                    b[off] = data[pos++];
                    return 1;
                }
            }
        }

        class Cin implements ReadableByteChannel {

            private final byte[] data = src;
            private int pos = 0;
            private boolean zero = true;

            @Override
            public int read(ByteBuffer dst) throws IOException {
                if (pos >= data.length) {
                    return -1;
                }
                if (zero) {
                    zero = false;
                    return 0;
                } else {
                    zero = true;
                    dst.put(data[pos++]);
                    return 1;
                }
            }

            @Override
            public boolean isOpen() {
                return false;
            }

            @Override
            public void close() {
            }
        }

        // input stream
        testAvailable(size, src, () -> ByteInput.from(new In()), false);
        // byte channel
        testAvailable(size, src, () -> ByteInput.from(new Cin()), false);
        // byte array
        testAvailable(size, src, () -> ByteInput.from(src), true);
        // byte buffer
        testAvailable(size, src, () -> ByteInput.from(ByteBuffer.wrap(src)), true);
        // limited
        testAvailable(size, src, () -> ByteInput.from(new In()).limited(size), false);
        testAvailable(size, src, () -> ByteInput.from(new In()).limited(size + 1), false);
        testAvailable(
            size - 1,
            Arrays.copyOf(src, size - 1),
            () -> ByteInput.from(new In()).limited(size - 1),
            false
        );
        testAvailable(size, src, () -> ByteInput.from(src).limited(size), true);
        testAvailable(size, src, () -> ByteInput.from(src).limited(size + 1), true);
        testAvailable(
            size - 1,
            Arrays.copyOf(src, size - 1),
            () -> ByteInput.from(src).limited(size - 1),
            true
        );
    }

    private void testAvailable(
        int size, byte[] src, Supplier<ByteInput> supplier, boolean preKnown
    ) throws Exception {
        {
            // available
            ByteInput reader = supplier.get();
            assertFalse(reader.readAvailable(0).end());
            assertFalse(reader.readAvailable(0).data().hasRemaining());
            if (preKnown) {
                ByteChunk s = reader.readAvailable();
                assertTrue(s.end());
                assertArrayEquals(BufferKit.copyContent(s.data()), src);
                assertTrue(reader.readAvailable(1).end());
            } else {
                ByteChunk s0 = reader.readAvailable();
                assertFalse(s0.end());
                assertEquals(0, BufferKit.copyContent(s0.data()).length);
                BytesBuilder builder = new BytesBuilder();
                while (true) {
                    ByteChunk s1 = reader.readAvailable();
                    builder.append(s1.data());
                    ByteChunk s2 = reader.readAvailable(size);
                    builder.append(s2.data());
                    if (s2.end()) {
                        break;
                    }
                }
                assertArrayEquals(builder.toByteArray(), src);
                ByteChunk se = reader.readAvailable(size);
                assertTrue(se.end());
                assertFalse(se.data().hasRemaining());
            }
        }
        {
            // to output stream
            BytesBuilder builder = new BytesBuilder();
            ByteInput reader1 = supplier.get();
            assertEquals(reader1.drainTo(builder), preKnown ? size : 0);
            while (true) {
                long readSize = reader1.drainTo(builder);
                if (readSize < 0) {
                    break;
                }
            }
            assertArrayEquals(builder.toByteArray(), src);
            builder.reset();
            ByteInput reader2 = supplier.get();
            assertEquals(reader2.drainTo(builder, size * 2L), preKnown ? size : 0);
            while (true) {
                long readSize = reader2.drainTo(builder, size * 2L);
                if (readSize < 0) {
                    break;
                }
            }
            assertArrayEquals(builder.toByteArray(), src);
            builder.reset();
        }
        {
            // to out channel
            BytesBuilder builder = new BytesBuilder();
            WritableByteChannel outChannel = Channels.newChannel(builder);
            ByteInput reader1 = supplier.get();
            assertEquals(reader1.drainTo(builder), preKnown ? size : 0);
            while (true) {
                long readSize = reader1.drainTo(outChannel);
                if (readSize < 0) {
                    break;
                }
            }
            assertArrayEquals(builder.toByteArray(), src);
            builder.reset();
            ByteInput reader2 = supplier.get();
            assertEquals(reader2.drainTo(builder, size * 2L), preKnown ? size : 0);
            while (true) {
                long readSize = reader2.drainTo(outChannel, size * 2L);
                if (readSize < 0) {
                    break;
                }
            }
            assertArrayEquals(builder.toByteArray(), src);
            builder.reset();
        }
        {
            // to array
            byte[] dst = new byte[size * 2];
            int c = 0;
            ByteInput reader1 = supplier.get();
            assertEquals(reader1.drainTo(dst), preKnown ? size : 0);
            while (c < size) {
                long readSize = reader1.drainTo(dst, c, size - c);
                if (readSize < 0) {
                    break;
                }
                c += (int) readSize;
            }
            assertArrayEquals(Arrays.copyOf(dst, size), src);
            dst = new byte[size * 2];
            c = 0;
            ByteInput reader2 = supplier.get();
            assertEquals(reader2.drainTo(dst), preKnown ? size : 0);
            while (c < size) {
                long readSize = reader2.drainTo(dst, c, size - c);
                if (readSize < 0) {
                    break;
                }
                c += (int) readSize;
            }
            assertArrayEquals(Arrays.copyOf(dst, size), src);
        }
        {
            // to buffer
            ByteBuffer dst = ByteBuffer.allocate(size * 2);
            int c = 0;
            ByteInput reader1 = supplier.get();
            assertEquals(reader1.drainTo(dst), preKnown ? size : 0);
            while (c < size) {
                long readSize = reader1.drainTo(dst, size * 2);
                if (readSize < 0) {
                    break;
                }
                c += (int) readSize;
            }
            dst.flip();
            assertArrayEquals(BufferKit.read(dst), src);
            dst = ByteBuffer.allocate(size * 2);
            c = 0;
            ByteInput reader2 = supplier.get();
            assertEquals(reader2.drainTo(dst), preKnown ? size : 0);
            while (c < size) {
                long readSize = reader2.drainTo(dst, size * 2);
                if (readSize < 0) {
                    break;
                }
                c += (int) readSize;
            }
            dst.flip();
            assertArrayEquals(BufferKit.read(dst), src);
        }
    }

    @Test
    public void testReadAll() throws Exception {
        testReadAll(0);
        testReadAll(16);
        testReadAll(32);
        testReadAll(IOKit.bufferSize());
        testReadAll(IOKit.bufferSize() + 1);
    }

    private void testReadAll(int size) throws Exception {
        byte[] data = randomBytes(size);
        {
            // input stream
            ByteInput reader = ByteInput.from(new ByteArrayInputStream(data));
            ByteBuffer buffer = reader.readAll();
            assertEquals(buffer == null, size == 0);
            if (buffer != null) {
                assertArrayEquals(buffer.array(), data);
            }
            assertNull(reader.readAll());
        }
        {
            // readable channel
            ByteInput reader = ByteInput.from(Channels.newChannel(new ByteArrayInputStream(data)));
            ByteBuffer buffer = reader.readAll();
            assertEquals(buffer == null, size == 0);
            if (buffer != null) {
                assertArrayEquals(buffer.array(), data);
            }
            assertNull(reader.readAll());
        }
        {
            // array
            ByteInput reader = ByteInput.from(data);
            ByteBuffer buffer = reader.readAll();
            assertEquals(buffer == null, size == 0);
            if (buffer != null) {
                assertArrayEquals(buffer.array(), data);
            }
            assertNull(reader.readAll());
        }
        {
            // buffer
            ByteInput reader = ByteInput.from(ByteBuffer.wrap(data));
            ByteBuffer buffer = reader.readAll();
            assertEquals(buffer == null, size == 0);
            if (buffer != null) {
                assertArrayEquals(buffer.array(), data);
            }
            assertNull(reader.readAll());
        }
        {
            // limited
            ByteInput reader = ByteInput.from(data).limited(size);
            ByteBuffer buffer = reader.readAll();
            assertEquals(buffer == null, size == 0);
            if (buffer != null) {
                assertArrayEquals(buffer.array(), data);
            }
            assertNull(reader.readAll());
        }
    }

    @Test
    public void testShareBytes() {
        int dataSize = 1024;
        int limitSize = dataSize / 2;
        {
            // input stream
            byte[] data = randomBytes(dataSize);
            testShareBytes(
                ByteInput.from(new ByteArrayInputStream(data)), ByteBuffer.wrap(data),
                false, false
            );
            testShareBytes(
                ByteInput.from(new ByteArrayInputStream(data)).limited(limitSize), ByteBuffer.wrap(data, 0, limitSize),
                false, false
            );
        }
        {
            // byte array
            byte[] data = randomBytes(dataSize);
            testShareBytes(ByteInput.from(data), ByteBuffer.wrap(data), true, true);
            testShareBytes(
                ByteInput.from(data).limited(limitSize),
                ByteBuffer.wrap(data, 0, limitSize),
                true, true
            );
            byte[] dataPadding = new byte[data.length + 66];
            System.arraycopy(data, 0, dataPadding, 33, data.length);
            testShareBytes(
                ByteInput.from(dataPadding, 33, data.length),
                ByteBuffer.wrap(dataPadding, 33, data.length),
                true, true
            );
            testShareBytes(
                ByteInput.from(dataPadding, 33, data.length).limited(limitSize),
                ByteBuffer.wrap(dataPadding, 33, limitSize),
                true, true
            );
        }
        {
            // byte buffer
            byte[] data = randomBytes(dataSize);
            testShareBytes(
                ByteInput.from(ByteBuffer.wrap(data)),
                ByteBuffer.wrap(data),
                true, true
            );
            testShareBytes(
                ByteInput.from(ByteBuffer.wrap(data)).limited(limitSize),
                ByteBuffer.wrap(data, 0, limitSize),
                true, true
            );
            ByteBuffer direct = BufferKit.copyDirect(data);
            testShareBytes(ByteInput.from(direct), direct.slice(), true, true);
            direct.clear();
            testShareBytes(
                ByteInput.from(direct).limited(limitSize),
                BufferKit.slice(direct, limitSize),
                true, true
            );
        }
    }

    private void testShareBytes(
        ByteInput reader, ByteBuffer data, boolean sharedReaderToData, boolean sharedDataToReader
    ) {
        ByteChunk segment = reader.read(data.remaining() * 2);
        ByteBuffer readBuf = segment.data();
        assertEquals(readBuf, data);
        assertTrue(segment.end());
        if (sharedReaderToData) {
            for (int i = 0; i < readBuf.remaining(); i++) {
                readBuf.put(i, (byte) (readBuf.get(i) + 1));
            }
            assertEquals(readBuf, data);
        }
        if (sharedDataToReader) {
            for (int i = 0; i < data.remaining(); i++) {
                data.put(i, (byte) (data.get(i) + 100));
            }
            assertEquals(data, readBuf);
        }
    }

    @Test
    public void testDrainToBranches() {
        byte[] data = randomBytes(16);
        {
            BytesBuilder out = new BytesBuilder();
            assertEquals(4, ByteInput.from(data).drainTo(out, 4));
            assertEquals(4, out.length());
            out.reset();
            assertEquals(4, ByteInput.from(data).drainTo(Channels.newChannel(out), 4));
            assertEquals(4, out.length());
            ByteBuffer buf = ByteBuffer.allocate(4);
            assertEquals(4, ByteInput.from(data).drainTo(buf, 4));
            assertEquals(4, buf.position());
            buf = ByteBuffer.allocate(4);
            assertEquals(4, ByteInput.from(data).drainTo(buf));
            assertEquals(4, buf.position());
        }
        {
            ByteInput in1 = ByteInput.from(data);
            assertThrows(
                IORuntimeException.class,
                () -> in1.drainTo(ByteBuffer.allocate(1).asReadOnlyBuffer())
            );
            ByteInput in2 = ByteInput.from(data);
            assertThrows(
                IORuntimeException.class,
                () -> in2.drainTo(ByteBuffer.allocate(1).asReadOnlyBuffer(), 1)
            );
        }
        {
            InputStream src = new InputStream() {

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
            assertEquals(2, ByteInput.from(src).drainTo(new byte[10]));
        }
    }

    @Test
    public void testBytesSegment() throws Exception {
        byte[] bytes = randomBytes(64);
        ByteInput reader = ByteInput.from(bytes);
        ByteChunk segment = reader.read(bytes.length * 2);
        assertSame(segment.data().array(), bytes);
        assertTrue(segment.end());
        ByteChunk segmentCopy = segment.clone();
        assertEquals(segmentCopy.data(), ByteBuffer.wrap(bytes));
        assertTrue(segmentCopy.end());
        assertNotSame(segmentCopy.data().array(), bytes);
        assertArrayEquals(segment.copyArray(), bytes);
        assertNotSame(segment.copyArray(), bytes);
        assertSame(segment.array(), bytes);
        assertEquals(segment, ByteChunk.of(ByteBuffer.wrap(bytes.clone()), segment.end()));
        assertEquals(segment.hashCode(), ByteChunk.of(ByteBuffer.wrap(bytes.clone()), segment.end()).hashCode());
        assertNotEquals(segment, ByteChunk.of(ByteBuffer.wrap(bytes.clone()), !segment.end()));
        assertTrue(segment.equals(segment));
        assertNotEquals(segment, ByteChunk.of(ByteBuffer.wrap(new byte[0]), segment.end()));
        assertFalse(ByteChunk.empty(false).equals(ByteChunk.empty(true)));
        assertArrayEquals(new byte[0], ByteChunk.empty(false).readArray());
        assertFalse(segment.equals(""));
        assertArrayEquals(segment.readArray(), bytes);
        assertSame(segment.array(), bytes);
        assertArrayEquals(new byte[0], ByteChunk.empty(false).array());
        assertNull(ByteChunk.of(ByteBuffer.allocateDirect(1), false).array());
    }

    @Test
    public void testAsInputStream() throws Exception {
        testAsInputStream(128);
        testAsInputStream(IOKit.bufferSize());
        testAsInputStream(IOKit.bufferSize() + 1);
    }

    private void testAsInputStream(int size) throws Exception {
        byte[] data = randomBytes(size);
        BytesBuilder builder = new BytesBuilder(size);
        {
            // input stream
            IOImplsTest.testInputStream(
                ByteInput.from(IOKit.newInputStream(new FakeFile(data), 0)).asInputStream(),
                data,
                true,
                true,
                false
            );
            testReadToBuilder(ByteInput.from(new ByteArrayInputStream(data)), data, builder);
        }
        {
            // channel
            IOImplsTest.testInputStream(
                ByteInput.from(Channels.newChannel(IOKit.newInputStream(new FakeFile(data), 0))).asInputStream(),
                data,
                false,
                false,
                false
            );
            testReadToBuilder(
                ByteInput.from(Channels.newChannel(new ByteArrayInputStream(data))), data, builder
            );
        }
        {
            // array
            IOImplsTest.testInputStream(
                ByteInput.from(data).asInputStream(),
                data,
                true,
                false,
                true
            );
            testReadToBuilder(ByteInput.from(data), data, builder);
        }
        {
            // buffer
            IOImplsTest.testInputStream(
                ByteInput.from(ByteBuffer.wrap(data)).asInputStream(),
                data,
                true,
                false,
                false
            );
            testReadToBuilder(ByteInput.from(ByteBuffer.wrap(data)), data, builder);
        }
        {
            // limited
            IOImplsTest.testInputStream(
                ByteInput.from(data).limited(size).asInputStream(),
                data,
                false,
                false,
                true
            );
            testReadToBuilder(ByteInput.from(data).limited(size), data, builder);
            IOImplsTest.testInputStream(
                ByteInput.from(data).limited(size - 5).asInputStream(),
                Arrays.copyOf(data, size - 5),
                false,
                false,
                true
            );
            testReadToBuilder(
                ByteInput.from(data).limited(size - 5), Arrays.copyOf(data, size - 5), builder
            );
            IOImplsTest.testInputStream(
                ByteInput.from(data).limited(size + 5).asInputStream(),
                data,
                false,
                false,
                true
            );
            testReadToBuilder(ByteInput.from(data).limited(size + 5), data, builder);
        }
    }

    public static void testReadToBuilder(ByteInput reader, byte[] data, BytesBuilder builder) {
        builder.reset();
        InputStream asIn = reader.asInputStream();
        reader.readTo(builder, 1);
        IOKit.readTo(asIn, builder);
        assertArrayEquals(builder.toByteArray(), data);
    }

    @Test
    public void testReady() throws Exception {
        testReady(128);
        testReady(IOKit.bufferSize());
        testReady(IOKit.bufferSize() + 1);
    }

    private void testReady(int size) throws Exception {
        byte[] data = randomBytes(size);
        {
            // reader
            ByteInput reader = ByteInput.from(new ByteArrayInputStream(data));
            assertEquals(reader.available(), size);
            reader.readAll();
            assertEquals(0, reader.available());
        }
        {
            // channel
            ByteInput reader = ByteInput.from(Channels.newChannel(new ByteArrayInputStream(data)));
            assertEquals(0, reader.available());
            reader.readAll();
            assertEquals(0, reader.available());
        }
        {
            // array
            ByteInput reader = ByteInput.from(data);
            assertEquals(reader.available(), size);
            reader.readAll();
            assertEquals(0, reader.available());
        }
        {
            // buffer
            ByteInput reader = ByteInput.from(ByteBuffer.wrap(data));
            assertEquals(reader.available(), size);
            reader.readAll();
            assertEquals(0, reader.available());
        }
        {
            // limited
            ByteInput reader1 = ByteInput.from(data).limited(size);
            assertEquals(reader1.available(), size);
            reader1.readAll();
            assertEquals(0, reader1.available());
            ByteInput reader2 = ByteInput.from(data).limited(size - 5);
            assertEquals(reader2.available(), size - 5);
            reader2.readAll();
            assertEquals(0, reader2.available());
            ByteInput reader3 = ByteInput.from(data).limited(size + 5);
            assertEquals(reader3.available(), size);
            reader3.readAll();
            assertEquals(0, reader3.available());
            ByteInput reader4 = ByteInput.from(Channels.newChannel(new ByteArrayInputStream(data))).limited(size);
            assertEquals(0, reader4.available());
            reader4.readAll();
            assertEquals(0, reader4.available());
        }
    }

    @Test
    public void testOthers() throws Exception {
        ScriptedInputStream tin = new ScriptedInputStream(new byte[0]);
        tin.nextOp(ScriptedOp.ioException(), 99);
        {
            // mark/reset error
            ByteInput reader = ByteInput.from(tin);
            assertThrows(IORuntimeException.class, reader::mark);
            assertThrows(IORuntimeException.class, reader::reset);
            assertThrows(IORuntimeException.class, reader::close);
            reader = ByteInput.from(Channels.newChannel(tin));
            assertThrows(IORuntimeException.class, reader::mark);
            assertThrows(IORuntimeException.class, reader::reset);
            assertThrows(IORuntimeException.class, reader::close);
            reader = ByteInput.from(ByteBuffer.allocate(1));
            assertThrows(IORuntimeException.class, reader::reset);
        }
        {
            // ready
            ScriptedInputStream errIn = new ScriptedInputStream(new byte[0]);
            errIn.nextOp(ScriptedOp.ioException(), 99);
            assertThrows(IORuntimeException.class, () -> ByteInput.from(errIn).available());
        }
        {
            // asInputStream
            InputStream in1 = ByteInput.from(ByteBuffer.allocate(1)).limited(1).asInputStream();
            assertThrows(IOException.class, in1::reset);
            InputStream in2 = ByteInput.from(tin).limited(1).asInputStream();
            assertThrows(IOException.class, () -> in2.skip(1));
            InputStream in3 = ByteInput.from(tin).limited(1).asInputStream();
            assertThrows(IOException.class, () -> in3.close());
            ScriptedInputStream errIn = new ScriptedInputStream(new byte[0]);
            errIn.nextOp(ScriptedOp.ioException(), 99);
            assertThrows(IOException.class, () -> ByteInput.from(errIn).limited(1).asInputStream().read());
            assertThrows(IOException.class, () -> ByteInput.from(errIn).limited(1).asInputStream().read(new byte[2]));
        }
    }
}
