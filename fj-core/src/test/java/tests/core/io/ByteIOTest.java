package tests.core.io;

import internal.test.io.scripted.ScriptedInputStream;
import internal.test.io.scripted.ScriptedOp;
import internal.test.io.scripted.ScriptedOutputStream;
import internal.test.throwing.ThrowingOutputStream;
import org.junit.jupiter.api.Test;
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
import java.util.Arrays;

import static internal.test.FjTester.randomBytes;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class ByteIOTest {

    @Test
    public void testReadBytes() throws Exception {
        testReadBytes(64);
        testReadBytes(128);
        testReadBytes(256);
        testReadBytes(1024);
        testReadBytes(IOKit.bufferSize());
        testReadBytes(IOKit.bufferSize() - 1);
        testReadBytes(IOKit.bufferSize() + 1);
        testReadBytes(IOKit.bufferSize() - 5);
        testReadBytes(IOKit.bufferSize() + 5);
        testReadBytes(IOKit.bufferSize() * 2);
        testReadBytes(IOKit.bufferSize() * 2 - 1);
        testReadBytes(IOKit.bufferSize() * 2 + 1);
        testReadBytes(IOKit.bufferSize() * 2 - 5);
        testReadBytes(IOKit.bufferSize() * 2 + 5);
        testReadBytes(IOKit.bufferSize() * 3);
        testReadBytes(IOKit.bufferSize() * 3 - 1);
        testReadBytes(IOKit.bufferSize() * 3 + 1);
        testReadBytes(IOKit.bufferSize() * 3 - 5);
        testReadBytes(IOKit.bufferSize() * 3 + 5);

        {
            // read stream
            assertNull(IOKit.read(new ByteArrayInputStream(new byte[0])));
            assertNull(IOKit.read(new ByteArrayInputStream(new byte[0]), 66));
            assertNull(IOKit.read(Channels.newChannel(new ByteArrayInputStream(new byte[0]))));
            assertNull(IOKit.read(Channels.newChannel(new ByteArrayInputStream(new byte[0])), 66));
        }

        {
            // error
            ScriptedInputStream tin = new ScriptedInputStream(new byte[0]);
            tin.nextOp(ScriptedOp.ioException(), 99);
            assertThrows(IORuntimeException.class, () -> IOKit.read(tin));
            assertThrows(IORuntimeException.class, () -> IOKit.read(tin, 1));
            assertThrows(IllegalArgumentException.class, () -> IOKit.read(tin, -1));
            assertThrows(IORuntimeException.class, () -> IOKit.read(Channels.newChannel(tin)));
            assertThrows(IORuntimeException.class, () -> IOKit.read(Channels.newChannel(tin), 1));
            assertThrows(IllegalArgumentException.class, () -> IOKit.read(Channels.newChannel(tin), -1));
        }
    }

    private void testReadBytes(int totalSize) throws Exception {
        testReadBytes(ByteIO.defaultIO(), totalSize);
        // testReadBytes(ByteIO.of(IOKit.bufferSize()), totalSize);
        testReadBytes(ByteIO.of(1), totalSize);
        testReadBytes(ByteIO.of(2), totalSize);
        testReadBytes(ByteIO.of(IOKit.bufferSize() - 1), totalSize);
        testReadBytes(ByteIO.of(IOKit.bufferSize() + 1), totalSize);
        testReadBytes(ByteIO.of(IOKit.bufferSize() * 2), totalSize);
    }

    private void testReadBytes(ByteIO reader, int totalSize) throws Exception {
        testReadBytes(reader, totalSize, totalSize);
        testReadBytes(reader, totalSize, 0);
        testReadBytes(reader, totalSize, 1);
        testReadBytes(reader, totalSize, totalSize / 2);
        testReadBytes(reader, totalSize, totalSize - 1);
        testReadBytes(reader, totalSize, totalSize + 1);
        testReadBytes(reader, totalSize, totalSize * 2);
    }

    private void testReadBytes(ByteIO reader, int totalSize, int readSize) throws Exception {
        {
            // stream
            byte[] data = randomBytes(totalSize);
            assertArrayEquals(reader.read(new ByteArrayInputStream(data)), data);
            assertArrayEquals(
                reader.read(new ByteArrayInputStream(data), readSize < 0 ? totalSize : readSize),
                (readSize < 0 || readSize > totalSize) ? data : Arrays.copyOf(data, readSize)
            );
            assertArrayEquals(reader.read(new ScriptedInputStream(data).maxReadSize(1)), data);
            assertArrayEquals(
                reader.read(new ScriptedInputStream(data).maxReadSize(1), readSize < 0 ? totalSize : readSize),
                (readSize < 0 || readSize > totalSize) ? data : Arrays.copyOf(data, readSize)
            );
        }
        {
            // channel
            byte[] data = randomBytes(totalSize);
            ByteBuffer dataBuf = ByteBuffer.wrap(data);
            assertEquals(reader.read(Channels.newChannel(new ByteArrayInputStream(data))), dataBuf);
            assertEquals(
                reader.read(Channels.newChannel(new ByteArrayInputStream(data)), readSize < 0 ? totalSize : readSize),
                ByteBuffer.wrap((readSize < 0 || readSize > totalSize) ? data : Arrays.copyOf(data, readSize))
            );
            assertEquals(
                reader.read(Channels.newChannel(new ScriptedInputStream(data).maxReadSize(1))),
                ByteBuffer.wrap(data)
            );
            assertEquals(
                reader.read(Channels.newChannel(new ScriptedInputStream(data).maxReadSize(1)), readSize < 0 ? totalSize : readSize),
                ByteBuffer.wrap((readSize < 0 || readSize > totalSize) ? data : Arrays.copyOf(data, readSize))
            );
        }
    }

    @Test
    public void testReadBytesTo() throws Exception {
        testReadBytesTo(64);
        testReadBytesTo(128);
        testReadBytesTo(IOKit.bufferSize());
        testReadBytesTo(IOKit.bufferSize() - 1);
        testReadBytesTo(IOKit.bufferSize() + 1);
        testReadBytesTo(IOKit.bufferSize() - 5);
        testReadBytesTo(IOKit.bufferSize() + 5);
        testReadBytesTo(IOKit.bufferSize() * 3);
        testReadBytesTo(IOKit.bufferSize() * 3 - 1);
        testReadBytesTo(IOKit.bufferSize() * 3 + 1);
        testReadBytesTo(IOKit.bufferSize() * 3 - 5);
        testReadBytesTo(IOKit.bufferSize() * 3 + 5);

        {
            // size 0: stream to stream
            byte[] data = new byte[0];
            BytesBuilder bb = new BytesBuilder();
            assertEquals(
                -1,
                IOKit.readTo(new ByteArrayInputStream(data), bb)
            );
            assertEquals(0, bb.length());
            assertEquals(
                0,
                IOKit.readTo(new ByteArrayInputStream(data), bb, 0)
            );
            assertEquals(0, bb.length());
            assertEquals(
                -1,
                IOKit.readTo(new ByteArrayInputStream(data), bb, 11)
            );
            assertEquals(0, bb.length());
        }
        {
            // size 0: stream to channel
            byte[] data = new byte[0];
            BytesBuilder bb = new BytesBuilder();
            WritableByteChannel channel = Channels.newChannel(bb);
            assertEquals(
                -1,
                IOKit.readTo(new ByteArrayInputStream(data), channel)
            );
            assertEquals(0, bb.length());
            assertEquals(
                0,
                IOKit.readTo(new ByteArrayInputStream(data), channel, 0)
            );
            assertEquals(0, bb.length());
            assertEquals(
                -1,
                IOKit.readTo(new ByteArrayInputStream(data), channel, 11)
            );
            assertEquals(0, bb.length());
        }
        {
            // size 0: stream to array
            byte[] data = new byte[0];
            byte[] aar = new byte[64];
            Arrays.fill(aar, (byte) 7);
            assertEquals(
                -1,
                IOKit.readTo(new ByteArrayInputStream(data), aar)
            );
            assertEquals((byte) 7, aar[0]);
            assertEquals(
                0,
                IOKit.readTo(new ByteArrayInputStream(data), new byte[0])
            );
            assertEquals((byte) 7, aar[0]);
        }
        {
            // size 0: stream to heap buffer
            byte[] data = new byte[0];
            ByteBuffer dst1 = ByteBuffer.allocate(1);
            assertEquals(
                -1,
                IOKit.readTo(new ByteArrayInputStream(data), dst1)
            );
            assertEquals(0, dst1.position());
            assertEquals(
                -1,
                IOKit.readTo(new ByteArrayInputStream(data), dst1, 1)
            );
            assertEquals(0, dst1.position());
            assertEquals(
                0,
                IOKit.readTo(new ByteArrayInputStream(data), dst1, 0)
            );
            assertEquals(0, dst1.position());
            ByteBuffer dst2 = ByteBuffer.allocate(0);
            assertEquals(
                0,
                IOKit.readTo(new ByteArrayInputStream(data), dst2)
            );
            assertEquals(0, dst2.position());
            assertEquals(
                0,
                IOKit.readTo(new ByteArrayInputStream(data), dst2, 1)
            );
            assertEquals(0, dst2.position());
        }
        {
            // size 0: stream to direct buffer
            byte[] data = new byte[0];
            ByteBuffer dst1 = ByteBuffer.allocateDirect(1);
            assertEquals(
                -1,
                IOKit.readTo(new ByteArrayInputStream(data), dst1)
            );
            assertEquals(0, dst1.position());
            assertEquals(
                -1,
                IOKit.readTo(new ByteArrayInputStream(data), dst1, 1)
            );
            assertEquals(0, dst1.position());
            assertEquals(
                0,
                IOKit.readTo(new ByteArrayInputStream(data), dst1, 0)
            );
            assertEquals(0, dst1.position());
            ByteBuffer dst2 = ByteBuffer.allocateDirect(0);
            assertEquals(
                0,
                IOKit.readTo(new ByteArrayInputStream(data), dst2)
            );
            assertEquals(0, dst2.position());
            assertEquals(
                0,
                IOKit.readTo(new ByteArrayInputStream(data), dst2, 1)
            );
            assertEquals(0, dst2.position());
        }
        {
            // size 0: channel to channel
            byte[] data = new byte[0];
            BytesBuilder bb = new BytesBuilder();
            assertEquals(
                -1,
                IOKit.readTo(Channels.newChannel(new ByteArrayInputStream(data)), Channels.newChannel(bb))
            );
            assertEquals(0, bb.length());
            assertEquals(
                0,
                IOKit.readTo(Channels.newChannel(new ByteArrayInputStream(data)), Channels.newChannel(bb), 0)
            );
            assertEquals(0, bb.length());
            assertEquals(
                -1,
                IOKit.readTo(Channels.newChannel(new ByteArrayInputStream(data)), Channels.newChannel(bb), 11)
            );
            assertEquals(0, bb.length());
        }
        {
            // size 0: channel to stream
            byte[] data = new byte[0];
            BytesBuilder bb = new BytesBuilder();
            ReadableByteChannel channel = Channels.newChannel(new ByteArrayInputStream(data));
            assertEquals(
                -1,
                IOKit.readTo(channel, bb)
            );
            assertEquals(0, bb.length());
            assertEquals(
                0,
                IOKit.readTo(channel, bb, 0)
            );
            assertEquals(0, bb.length());
            assertEquals(
                -1,
                IOKit.readTo(channel, bb, 11)
            );
            assertEquals(0, bb.length());
        }
        {
            // size 0: channel to array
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
        {
            // size 0: channel to heap buffer
            byte[] data = new byte[0];
            ByteBuffer buf = ByteBuffer.allocate(1);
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
            ByteBuffer dst2 = ByteBuffer.allocate(0);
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
        {
            // size 0: channel to direct buffer
            byte[] data = new byte[0];
            ByteBuffer buf = ByteBuffer.allocateDirect(1);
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
            ByteBuffer dst2 = ByteBuffer.allocateDirect(0);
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

        {
            // error
            ThrowingOutputStream errOut = new ThrowingOutputStream();
            WritableByteChannel errCh = Channels.newChannel(errOut);
            ScriptedInputStream tin = new ScriptedInputStream(new byte[0]);
            tin.nextOp(ScriptedOp.ioException(), 99);
            // read stream
            assertThrows(IORuntimeException.class, () -> IOKit.readTo(tin, errOut));
            assertThrows(IORuntimeException.class, () -> IOKit.readTo(tin, errOut, 1));
            assertThrows(IllegalArgumentException.class, () -> IOKit.readTo(tin, errOut, -1));
            assertThrows(IORuntimeException.class, () -> IOKit.readTo(tin, new byte[1], 0, 1));
            assertThrows(IndexOutOfBoundsException.class, () -> IOKit.readTo(tin, new byte[0], 1, 0));
            assertThrows(IndexOutOfBoundsException.class, () -> IOKit.readTo(tin, new byte[0], 0, 1));
            assertThrows(IORuntimeException.class, () -> IOKit.readTo(tin, ByteBuffer.allocate(1)));
            assertThrows(IllegalArgumentException.class, () ->
                IOKit.readTo(tin, ByteBuffer.allocate(1), -1));
            assertThrows(IORuntimeException.class, () ->
                IOKit.readTo(new ByteArrayInputStream(new byte[1]), ByteBuffer.allocate(1).asReadOnlyBuffer())
            );
            assertThrows(IORuntimeException.class, () -> IOKit.readTo(tin, errCh));
            assertThrows(IORuntimeException.class, () -> IOKit.readTo(tin, errCh, 1));
            assertThrows(IllegalArgumentException.class, () -> IOKit.readTo(tin, errCh, -1));
            // read channel
            ReadableByteChannel tch = Channels.newChannel(tin);
            assertThrows(IORuntimeException.class, () -> IOKit.readTo(tch, errCh));
            assertThrows(IORuntimeException.class, () -> IOKit.readTo(tch, errCh, 1));
            assertThrows(IllegalArgumentException.class, () -> IOKit.readTo(tch, errCh, -1));
            assertThrows(IORuntimeException.class, () -> IOKit.readTo(tch, new byte[1], 0, 1));
            assertThrows(IndexOutOfBoundsException.class, () -> IOKit.readTo(tch, new byte[0], 1, 0));
            assertThrows(IndexOutOfBoundsException.class, () -> IOKit.readTo(tch, new byte[0], 0, 1));
            assertThrows(IORuntimeException.class, () -> IOKit.readTo(tch, ByteBuffer.allocate(1)));
            assertThrows(IllegalArgumentException.class, () -> IOKit.readTo(tch, ByteBuffer.allocate(1), -1));
            assertThrows(IORuntimeException.class, () ->
                IOKit.readTo(
                    Channels.newChannel(new ByteArrayInputStream(new byte[1])),
                    ByteBuffer.allocate(1).asReadOnlyBuffer()
                )
            );
            assertThrows(IORuntimeException.class, () -> IOKit.readTo(tch, errOut));
            assertThrows(IORuntimeException.class, () -> IOKit.readTo(tch, errOut, 1));
            assertThrows(IllegalArgumentException.class, () -> IOKit.readTo(tch, errOut, -1));
        }
    }

    private void testReadBytesTo(int totalSize) throws Exception {
        testReadBytesTo(ByteIO.of(IOKit.bufferSize()), totalSize);
        testReadBytesTo(ByteIO.of(1), totalSize);
        testReadBytesTo(ByteIO.of(2), totalSize);
        testReadBytesTo(ByteIO.of(IOKit.bufferSize() - 1), totalSize);
        testReadBytesTo(ByteIO.of(IOKit.bufferSize() + 1), totalSize);
        testReadBytesTo(ByteIO.of(IOKit.bufferSize() * 2), totalSize);
    }

    private void testReadBytesTo(ByteIO reader, int totalSize) throws Exception {
        testReadBytesTo(reader, totalSize, totalSize);
        testReadBytesTo(reader, totalSize, 0);
        testReadBytesTo(reader, totalSize, 1);
        testReadBytesTo(reader, totalSize, totalSize / 2);
        testReadBytesTo(reader, totalSize, totalSize - 1);
        testReadBytesTo(reader, totalSize, totalSize + 1);
        testReadBytesTo(reader, totalSize, totalSize * 2);
    }

    private void testReadBytesTo(ByteIO reader, int totalSize, int readSize) throws Exception {
        // stream to stream
        testReadBytesToStreamToStream(reader, totalSize, readSize);
        // stream to channel
        testReadBytesToStreamToChannel(reader, totalSize, readSize);
        // stream to array
        testReadBytesToStreamToArray(reader, totalSize, readSize);
        // stream to heap buffer
        testReadBytesToStreamToHeapBuffer(reader, totalSize, readSize);
        // stream to direct buffer
        testReadBytesToStreamToDirectBuffer(reader, totalSize, readSize);
        // channel to channel
        testReadBytesToChannelToChannel(reader, totalSize, readSize);
        // channel to stream
        testReadBytesToChannelToStream(reader, totalSize, readSize);
        // channel to array
        testReadBytesToChannelToArray(reader, totalSize, readSize);
        // channel to heap buffer
        testReadBytesToChannelToHeapBuffer(reader, totalSize, readSize);
        // channel to direct buffer
        testReadBytesToChannelToDirectBuffer(reader, totalSize, readSize);
    }

    private void testReadBytesToStreamToStream(ByteIO reader, int totalSize, int readSize) throws Exception {
        byte[] data = randomBytes(totalSize);
        BytesBuilder builder = new BytesBuilder();
        assertEquals(
            reader.readTo(new ByteArrayInputStream(data), builder),
            totalSize
        );
        assertArrayEquals(builder.toByteArray(), data);
        builder.reset();
        assertEquals(
            reader.readTo(new ByteArrayInputStream(data), builder, readSize < 0 ? totalSize : readSize),
            actualReadSize(totalSize, readSize)
        );
        assertArrayEquals(
            builder.toByteArray(),
            (readSize < 0 || readSize > totalSize) ? data : Arrays.copyOf(data, readSize)
        );
        builder.reset();
        assertEquals(
            reader.readTo(new ScriptedInputStream(data).maxReadSize(1), builder),
            totalSize
        );
        assertArrayEquals(builder.toByteArray(), data);
        builder.reset();
        assertEquals(
            reader.readTo(new ScriptedInputStream(data).maxReadSize(1), builder, readSize < 0 ? totalSize : readSize),
            actualReadSize(totalSize, readSize)
        );
        assertArrayEquals(
            builder.toByteArray(),
            (readSize < 0 || readSize > totalSize) ? data : Arrays.copyOf(data, readSize)
        );
        builder.reset();
    }

    private void testReadBytesToStreamToChannel(ByteIO reader, int totalSize, int readSize) throws Exception {
        byte[] data = randomBytes(totalSize);
        BytesBuilder builder = new BytesBuilder();
        WritableByteChannel channel = Channels.newChannel(builder);
        assertEquals(
            reader.readTo(new ByteArrayInputStream(data), channel),
            totalSize
        );
        assertArrayEquals(builder.toByteArray(), data);
        builder.reset();
        assertEquals(
            reader.readTo(new ByteArrayInputStream(data), channel, readSize < 0 ? totalSize : readSize),
            actualReadSize(totalSize, readSize)
        );
        assertArrayEquals(
            builder.toByteArray(),
            (readSize < 0 || readSize > totalSize) ? data : Arrays.copyOf(data, readSize)
        );
        builder.reset();
        assertEquals(
            reader.readTo(new ScriptedInputStream(data).maxReadSize(1), channel),
            totalSize
        );
        assertArrayEquals(builder.toByteArray(), data);
        builder.reset();
        assertEquals(
            reader.readTo(new ScriptedInputStream(data).maxReadSize(1), channel, readSize < 0 ? totalSize : readSize),
            actualReadSize(totalSize, readSize)
        );
        assertArrayEquals(
            builder.toByteArray(),
            (readSize < 0 || readSize > totalSize) ? data : Arrays.copyOf(data, readSize)
        );
        // short-write channel
        ScriptedOutputStream out = new ScriptedOutputStream();
        channel = Channels.newChannel(out);
        assertEquals(
            reader.readTo(new ByteArrayInputStream(data), channel),
            totalSize
        );
        assertArrayEquals(out.toByteArray(), data);
        out = new ScriptedOutputStream();
        channel = Channels.newChannel(out);
        assertEquals(
            reader.readTo(new ByteArrayInputStream(data), channel, readSize < 0 ? totalSize : readSize),
            actualReadSize(totalSize, readSize)
        );
        assertArrayEquals(
            out.toByteArray(),
            (readSize < 0 || readSize > totalSize) ? data : Arrays.copyOf(data, readSize)
        );
        out = new ScriptedOutputStream();
        channel = Channels.newChannel(out);
        assertEquals(
            reader.readTo(new ScriptedInputStream(data).maxReadSize(1), channel),
            totalSize
        );
        assertArrayEquals(out.toByteArray(), data);
        out = new ScriptedOutputStream();
        channel = Channels.newChannel(out);
        assertEquals(
            reader.readTo(new ScriptedInputStream(data).maxReadSize(1), channel, readSize < 0 ? totalSize : readSize),
            actualReadSize(totalSize, readSize)
        );
        assertArrayEquals(
            out.toByteArray(),
            (readSize < 0 || readSize > totalSize) ? data : Arrays.copyOf(data, readSize)
        );
    }

    private void testReadBytesToStreamToArray(ByteIO reader, int totalSize, int readSize) throws Exception {
        byte[] data = randomBytes(totalSize);
        byte[] dst = new byte[data.length];
        assertEquals(
            reader.readTo(new ByteArrayInputStream(data), dst),
            totalSize
        );
        assertArrayEquals(dst, data);
        if (readSize >= 0 && readSize <= totalSize) {
            dst = new byte[data.length];
            assertEquals(
                reader.readTo(new ByteArrayInputStream(data), dst, 0, readSize),
                readSize
            );
            assertArrayEquals(
                Arrays.copyOf(dst, readSize),
                Arrays.copyOf(data, readSize)
            );
            if (readSize <= totalSize - 1) {
                dst = new byte[data.length];
                assertEquals(
                    reader.readTo(new ByteArrayInputStream(data), dst, 1, readSize),
                    readSize
                );
                assertArrayEquals(
                    Arrays.copyOfRange(dst, 1, 1 + readSize),
                    Arrays.copyOf(data, readSize)
                );
            }
        }
        if (readSize > totalSize) {
            dst = new byte[readSize];
            assertEquals(
                reader.readTo(new ByteArrayInputStream(data), dst, 0, readSize),
                totalSize
            );
            assertArrayEquals(
                Arrays.copyOf(dst, totalSize),
                data
            );
            dst = new byte[readSize + 1];
            assertEquals(
                reader.readTo(new ByteArrayInputStream(data), dst, 1, readSize),
                totalSize
            );
            assertArrayEquals(
                Arrays.copyOfRange(dst, 1, 1 + totalSize),
                data
            );
        }
    }

    private void testReadBytesToStreamToHeapBuffer(ByteIO reader, int totalSize, int readSize) throws Exception {
        byte[] data = randomBytes(totalSize);
        ByteBuffer dst = ByteBuffer.allocate(data.length);
        assertEquals(
            reader.readTo(new ByteArrayInputStream(data), dst),
            totalSize
        );
        assertEquals(dst.flip(), ByteBuffer.wrap(data));
        dst = ByteBuffer.allocate(data.length);
        assertEquals(
            reader.readTo(new ByteArrayInputStream(data), dst, readSize < 0 ? totalSize : readSize),
            actualReadSize(totalSize, readSize)
        );
        assertEquals(dst.flip(), ByteBuffer.wrap(
            (readSize < 0 || readSize > totalSize) ? data : Arrays.copyOf(data, readSize)
        ));
    }

    private void testReadBytesToStreamToDirectBuffer(ByteIO reader, int totalSize, int readSize) throws Exception {
        byte[] data = randomBytes(totalSize);
        ByteBuffer dst = ByteBuffer.allocateDirect(data.length);
        assertEquals(
            reader.readTo(new ByteArrayInputStream(data), dst),
            totalSize
        );
        assertEquals(dst.flip(), ByteBuffer.wrap(data));
        dst = ByteBuffer.allocateDirect(data.length);
        assertEquals(
            reader.readTo(new ByteArrayInputStream(data), dst, readSize < 0 ? totalSize : readSize),
            actualReadSize(totalSize, readSize)
        );
        assertEquals(dst.flip(), ByteBuffer.wrap(
            (readSize < 0 || readSize > totalSize) ? data : Arrays.copyOf(data, readSize)
        ));
    }

    private void testReadBytesToChannelToChannel(ByteIO reader, int totalSize, int readSize) throws Exception {
        byte[] data = randomBytes(totalSize);
        BytesBuilder builder = new BytesBuilder();
        assertEquals(
            reader.readTo(Channels.newChannel(new ByteArrayInputStream(data)), Channels.newChannel(builder)),
            totalSize
        );
        assertArrayEquals(builder.toByteArray(), data);
        builder.reset();
        assertEquals(
            reader.readTo(
                Channels.newChannel(new ByteArrayInputStream(data)),
                Channels.newChannel(builder),
                readSize < 0 ? totalSize : readSize
            ),
            actualReadSize(totalSize, readSize)
        );
        assertArrayEquals(
            builder.toByteArray(),
            (readSize < 0 || readSize > totalSize) ? data : Arrays.copyOf(data, readSize)
        );
        builder.reset();
        // short-write channel
        ScriptedOutputStream out = new ScriptedOutputStream();
        WritableByteChannel wch = Channels.newChannel(out);
        assertEquals(
            reader.readTo(Channels.newChannel(new ByteArrayInputStream(data)), wch),
            totalSize
        );
        assertArrayEquals(out.toByteArray(), data);
        out = new ScriptedOutputStream();
        wch = Channels.newChannel(out);
        assertEquals(
            reader.readTo(
                Channels.newChannel(new ByteArrayInputStream(data)), wch, readSize < 0 ? totalSize : readSize
            ),
            actualReadSize(totalSize, readSize)
        );
        assertArrayEquals(
            out.toByteArray(),
            (readSize < 0 || readSize > totalSize) ? data : Arrays.copyOf(data, readSize)
        );
        out = new ScriptedOutputStream();
        wch = Channels.newChannel(out);
        assertEquals(
            reader.readTo(Channels.newChannel(new ScriptedInputStream(data).maxReadSize(1)), wch),
            totalSize
        );
        assertArrayEquals(out.toByteArray(), data);
        out = new ScriptedOutputStream();
        wch = Channels.newChannel(out);
        assertEquals(
            reader.readTo(Channels.newChannel(new ScriptedInputStream(data).maxReadSize(1)), wch, readSize < 0 ? totalSize : readSize),
            actualReadSize(totalSize, readSize)
        );
        assertArrayEquals(
            out.toByteArray(),
            (readSize < 0 || readSize > totalSize) ? data : Arrays.copyOf(data, readSize)
        );
    }

    private void testReadBytesToChannelToStream(ByteIO reader, int totalSize, int readSize) throws Exception {
        byte[] data = randomBytes(totalSize);
        BytesBuilder builder = new BytesBuilder();
        assertEquals(
            reader.readTo(Channels.newChannel(new ByteArrayInputStream(data)), builder),
            totalSize
        );
        assertArrayEquals(builder.toByteArray(), data);
        builder.reset();
        assertEquals(
            reader.readTo(
                Channels.newChannel(new ByteArrayInputStream(data)),
                builder,
                readSize < 0 ? totalSize : readSize
            ),
            actualReadSize(totalSize, readSize)
        );
        assertArrayEquals(
            builder.toByteArray(),
            (readSize < 0 || readSize > totalSize) ? data : Arrays.copyOf(data, readSize)
        );
        builder.reset();
    }

    private void testReadBytesToChannelToArray(ByteIO reader, int totalSize, int readSize) throws Exception {
        byte[] data = randomBytes(totalSize);
        byte[] dst = new byte[data.length];
        assertEquals(
            reader.readTo(Channels.newChannel(new ByteArrayInputStream(data)), dst),
            totalSize
        );
        assertArrayEquals(dst, data);
        if (readSize >= 0 && readSize <= totalSize) {
            dst = new byte[data.length];
            assertEquals(
                reader.readTo(Channels.newChannel(new ByteArrayInputStream(data)), dst, 0, readSize),
                readSize
            );
            assertArrayEquals(
                Arrays.copyOf(dst, readSize),
                Arrays.copyOf(data, readSize)
            );
            if (readSize <= totalSize - 1) {
                dst = new byte[data.length];
                assertEquals(
                    reader.readTo(Channels.newChannel(new ByteArrayInputStream(data)), dst, 1, readSize),
                    readSize
                );
                assertArrayEquals(
                    Arrays.copyOfRange(dst, 1, 1 + readSize),
                    Arrays.copyOf(data, readSize)
                );
            }
        }
        if (readSize > totalSize) {
            dst = new byte[readSize];
            assertEquals(
                reader.readTo(Channels.newChannel(new ByteArrayInputStream(data)), dst, 0, readSize),
                totalSize
            );
            assertArrayEquals(
                Arrays.copyOf(dst, totalSize),
                data
            );
            dst = new byte[readSize + 1];
            assertEquals(
                reader.readTo(Channels.newChannel(new ByteArrayInputStream(data)), dst, 1, readSize),
                totalSize
            );
            assertArrayEquals(
                Arrays.copyOfRange(dst, 1, 1 + totalSize),
                data
            );
        }
    }

    private void testReadBytesToChannelToHeapBuffer(ByteIO reader, int totalSize, int readSize) throws Exception {
        byte[] data = randomBytes(totalSize);
        ByteBuffer dst = ByteBuffer.allocate(data.length);
        assertEquals(
            reader.readTo(Channels.newChannel(new ByteArrayInputStream(data)), dst),
            totalSize
        );
        assertEquals(dst.flip(), ByteBuffer.wrap(data));
        dst = ByteBuffer.allocate(data.length);
        assertEquals(
            reader.readTo(
                Channels.newChannel(new ByteArrayInputStream(data)), dst, readSize < 0 ? totalSize : readSize
            ),
            actualReadSize(totalSize, readSize)
        );
        assertEquals(dst.flip(), ByteBuffer.wrap(
            (readSize < 0 || readSize > totalSize) ? data : Arrays.copyOf(data, readSize)
        ));
    }

    private void testReadBytesToChannelToDirectBuffer(ByteIO reader, int totalSize, int readSize) throws Exception {
        byte[] data = randomBytes(totalSize);
        ByteBuffer dst = ByteBuffer.allocateDirect(data.length);
        assertEquals(
            reader.readTo(Channels.newChannel(new ByteArrayInputStream(data)), dst),
            totalSize
        );
        assertEquals(dst.flip(), ByteBuffer.wrap(data));
        dst = ByteBuffer.allocateDirect(data.length);
        assertEquals(
            reader.readTo(
                Channels.newChannel(new ByteArrayInputStream(data)), dst, readSize < 0 ? totalSize : readSize
            ),
            actualReadSize(totalSize, readSize)
        );
        assertEquals(dst.flip(), ByteBuffer.wrap(
            (readSize < 0 || readSize > totalSize) ? data : Arrays.copyOf(data, readSize)
        ));
    }

    @Test
    public void testAvailableBytes() throws Exception {
        testAvailableBytes(16);
        testAvailableBytes(32);
        {
            // read 0
            ByteArrayInputStream empty = new ByteArrayInputStream(new byte[0]);
            ReadableByteChannel emptyCh = Channels.newChannel(empty);
            assertNull(IOKit.available(empty));
            assertNull(IOKit.available(empty, 1));
            assertNull(IOKit.available(emptyCh));
            assertNull(IOKit.available(emptyCh, 1));
            BytesBuilder builder = new BytesBuilder();
            assertEquals(-1, IOKit.availableTo(empty, builder));
            assertEquals(-1, IOKit.availableTo(empty, builder, 1));
            assertEquals(-1, IOKit.availableTo(empty, Channels.newChannel(builder)));
            assertEquals(-1, IOKit.availableTo(empty, Channels.newChannel(builder), 1));
            assertEquals(-1, IOKit.availableTo(empty, new byte[1]));
            assertEquals(-1, IOKit.availableTo(empty, new byte[1], 0, 1));
            assertEquals(-1, IOKit.availableTo(empty, ByteBuffer.allocate(1)));
            assertEquals(-1, IOKit.availableTo(empty, ByteBuffer.allocate(1), 1));
            assertEquals(-1, IOKit.availableTo(emptyCh, builder));
            assertEquals(-1, IOKit.availableTo(emptyCh, builder, 1));
            assertEquals(-1, IOKit.availableTo(emptyCh, Channels.newChannel(builder)));
            assertEquals(-1, IOKit.availableTo(emptyCh, Channels.newChannel(builder), 1));
            assertEquals(-1, IOKit.availableTo(emptyCh, new byte[1]));
            assertEquals(-1, IOKit.availableTo(emptyCh, new byte[1], 0, 1));
            assertEquals(-1, IOKit.availableTo(emptyCh, ByteBuffer.allocate(1)));
            assertEquals(-1, IOKit.availableTo(emptyCh, ByteBuffer.allocate(1), 1));
            assertEquals(0, IOKit.availableTo(empty, ByteBuffer.allocate(0)));
            assertEquals(0, IOKit.availableTo(empty, ByteBuffer.allocate(0), 1));
            assertEquals(0, IOKit.availableTo(empty, ByteBuffer.allocate(1), 0));
            assertEquals(0, IOKit.availableTo(emptyCh, ByteBuffer.allocate(0)));
            assertEquals(0, IOKit.availableTo(emptyCh, ByteBuffer.allocate(0), 1));
            assertEquals(0, IOKit.availableTo(emptyCh, ByteBuffer.allocate(1), 0));
        }
    }

    public void testAvailableBytes(int size) throws Exception {
        byte[] src = randomBytes(size);
        byte[] empty = new byte[0];
        ByteBuffer emptyBuf = ByteBuffer.allocate(0);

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

        {
            // available bytes
            In in1 = new In();
            BytesBuilder builder = new BytesBuilder();
            byte[] b1 = IOKit.available(in1);
            assertArrayEquals(b1, empty);
            while (true) {
                byte[] b = IOKit.available(in1);
                if (b == null) {
                    break;
                }
                builder.append(b);
            }
            assertArrayEquals(builder.toByteArray(), src);
            builder.reset();
            In in2 = new In();
            byte[] b2 = IOKit.available(in2, size * 2);
            assertArrayEquals(b2, empty);
            while (true) {
                byte[] b = IOKit.available(in2);
                if (b == null) {
                    break;
                }
                builder.append(b);
            }
            assertArrayEquals(builder.toByteArray(), src);
            builder.reset();
            ReadableByteChannel c3 = new Cin();
            ByteBuffer b3 = IOKit.available(c3);
            assertEquals(b3, emptyBuf);
            while (true) {
                ByteBuffer b = IOKit.available(c3);
                if (b == null) {
                    break;
                }
                builder.append(b);
            }
            assertArrayEquals(builder.toByteArray(), src);
            builder.reset();
            ReadableByteChannel c4 = new Cin();
            ByteBuffer b4 = IOKit.available(c4, size * 2);
            assertEquals(b4, emptyBuf);
            while (true) {
                ByteBuffer b = IOKit.available(c4);
                if (b == null) {
                    break;
                }
                builder.append(b);
            }
            assertArrayEquals(builder.toByteArray(), src);
            builder.reset();
        }
        {
            // available to OutputStream
            In in1 = new In();
            BytesBuilder builder = new BytesBuilder();
            assertEquals(0, IOKit.availableTo(in1, builder));
            while (true) {
                long readSize = IOKit.availableTo(in1, builder);
                if (readSize < 0) {
                    break;
                }
            }
            assertArrayEquals(builder.toByteArray(), src);
            builder.reset();
            In in2 = new In();
            assertEquals(0, IOKit.availableTo(in2, builder, size * 2L));
            while (true) {
                long readSize = IOKit.availableTo(in2, builder, size * 2L);
                if (readSize < 0) {
                    break;
                }
            }
            assertArrayEquals(builder.toByteArray(), src);
            builder.reset();
            ReadableByteChannel c3 = new Cin();
            assertEquals(0, IOKit.availableTo(c3, builder));
            while (true) {
                long readSize = IOKit.availableTo(c3, builder);
                if (readSize < 0) {
                    break;
                }
            }
            assertArrayEquals(builder.toByteArray(), src);
            builder.reset();
            ReadableByteChannel c4 = new Cin();
            assertEquals(0, IOKit.availableTo(c4, builder, size * 2L));
            while (true) {
                long readSize = IOKit.availableTo(c4, builder, size * 2L);
                if (readSize < 0) {
                    break;
                }
            }
            assertArrayEquals(builder.toByteArray(), src);
            builder.reset();
        }
        {
            // available to Channel
            In in1 = new In();
            BytesBuilder builder = new BytesBuilder();
            WritableByteChannel outChannel = Channels.newChannel(builder);
            assertEquals(0, IOKit.availableTo(in1, builder));
            while (true) {
                long readSize = IOKit.availableTo(in1, outChannel);
                if (readSize < 0) {
                    break;
                }
            }
            assertArrayEquals(builder.toByteArray(), src);
            builder.reset();
            In in2 = new In();
            assertEquals(0, IOKit.availableTo(in2, builder, size * 2L));
            while (true) {
                long readSize = IOKit.availableTo(in2, outChannel, size * 2L);
                if (readSize < 0) {
                    break;
                }
            }
            assertArrayEquals(builder.toByteArray(), src);
            builder.reset();
            ReadableByteChannel c3 = new Cin();
            assertEquals(0, IOKit.availableTo(c3, builder));
            while (true) {
                long readSize = IOKit.availableTo(c3, outChannel);
                if (readSize < 0) {
                    break;
                }
            }
            assertArrayEquals(builder.toByteArray(), src);
            builder.reset();
            ReadableByteChannel c4 = new Cin();
            assertEquals(0, IOKit.availableTo(c4, builder, size * 2L));
            while (true) {
                long readSize = IOKit.availableTo(c4, outChannel, size * 2L);
                if (readSize < 0) {
                    break;
                }
            }
            assertArrayEquals(builder.toByteArray(), src);
            builder.reset();
        }
        {
            // available to array
            In in1 = new In();
            byte[] dst = new byte[size * 2];
            int c = 0;
            assertEquals(0, IOKit.availableTo(in1, dst));
            while (c < size) {
                long readSize = IOKit.availableTo(in1, dst, c, size - c);
                if (readSize < 0) {
                    break;
                }
                c += (int) readSize;
            }
            assertArrayEquals(Arrays.copyOf(dst, size), src);
            dst = new byte[size * 2];
            c = 0;
            Cin c1 = new Cin();
            assertEquals(0, IOKit.availableTo(c1, dst));
            while (c < size) {
                long readSize = IOKit.availableTo(c1, dst, c, size - c);
                if (readSize < 0) {
                    break;
                }
                c += (int) readSize;
            }
            assertArrayEquals(Arrays.copyOf(dst, size), src);
        }
        {
            // available to buffer
            In in1 = new In();
            ByteBuffer dst = ByteBuffer.allocate(size * 2);
            int c = 0;
            assertEquals(0, IOKit.availableTo(in1, dst));
            while (c < size) {
                long readSize = IOKit.availableTo(in1, dst, size * 2);
                if (readSize < 0) {
                    break;
                }
                c += (int) readSize;
            }
            dst.flip();
            assertArrayEquals(BufferKit.read(dst), src);
            dst = ByteBuffer.allocate(size * 2);
            c = 0;
            Cin c1 = new Cin();
            assertEquals(0, IOKit.availableTo(c1, dst));
            while (c < size) {
                long readSize = IOKit.availableTo(c1, dst, size * 2);
                if (readSize < 0) {
                    break;
                }
                c += (int) readSize;
            }
            dst.flip();
            assertArrayEquals(BufferKit.read(dst), src);
        }
    }


    private int actualReadSize(int totalSize, int readSize) {
        if (readSize == 0) {
            return 0;
        }
        if (totalSize == 0) {
            return -1;
        }
        return Math.min(readSize, totalSize);
    }
}
