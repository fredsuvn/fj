package tests.core.io;

import internal.test.throwing.ThrowingOutputStream;
import org.junit.jupiter.api.Test;
import space.sunqian.fj.io.BufferKit;
import space.sunqian.fj.io.ByteChunk;
import space.sunqian.fj.io.ByteWriter;
import space.sunqian.fj.io.IORuntimeException;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.ByteBuffer;
import java.nio.channels.Channels;
import java.nio.channels.WritableByteChannel;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class ByteWriterTest {

    @Test
    public void testFromOutputStream() {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ByteWriter writer = ByteWriter.from(out);
        writer.write((byte) 1);
        writer.write(new byte[]{2, 3});
        writer.write(new byte[]{0, 4, 5, 0}, 1, 2);
        ByteBuffer buffer = ByteBuffer.wrap(new byte[]{6, 7});
        writer.write(buffer);
        ByteBuffer chunkBuffer = ByteBuffer.wrap(new byte[]{8});
        writer.write(ByteChunk.of(chunkBuffer, false));
        writer.flush();
        writer.write(new byte[0]);
        writer.write(new byte[]{9}, 0, 0);
        writer.write(ByteBuffer.allocate(0));
        writer.write(ByteChunk.of(ByteBuffer.allocate(0), true));
        writer.close();
        assertArrayEquals(new byte[]{1, 2, 3, 4, 5, 6, 7, 8}, out.toByteArray());
        assertEquals(2, buffer.position());
        assertEquals(1, chunkBuffer.position());
    }

    @Test
    public void testFromOutputStreamErrors() {
        ByteWriter writer = ByteWriter.from(new ThrowingOutputStream());
        assertThrows(IORuntimeException.class, () -> writer.write((byte) 1));
        assertThrows(IORuntimeException.class, () -> writer.write(new byte[]{1}));
        assertThrows(IORuntimeException.class, () -> writer.write(new byte[]{1}, 0, 1));
        assertThrows(IORuntimeException.class, () -> writer.write(ByteBuffer.wrap(new byte[]{1})));
        assertThrows(IORuntimeException.class, writer::flush);
        assertThrows(IORuntimeException.class, writer::close);
    }

    @Test
    public void testFromChannel() {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ByteWriter writer = ByteWriter.from(Channels.newChannel(out));
        writer.write((byte) 1);
        writer.write(new byte[]{2, 3});
        writer.write(new byte[]{0, 4, 5, 0}, 1, 2);
        ByteBuffer buffer = ByteBuffer.wrap(new byte[]{6, 7});
        writer.write(buffer);
        ByteBuffer chunkBuffer = ByteBuffer.wrap(new byte[]{8});
        writer.write(ByteChunk.of(chunkBuffer, true));
        writer.flush();
        writer.write(new byte[0]);
        writer.write(new byte[]{9}, 0, 0);
        writer.write(ByteBuffer.allocate(0));
        writer.close();
        assertArrayEquals(new byte[]{1, 2, 3, 4, 5, 6, 7, 8}, out.toByteArray());
        assertEquals(2, buffer.position());
        assertEquals(1, chunkBuffer.position());
    }

    @Test
    public void testFromChannelErrors() throws IOException {
        WritableByteChannel channel = new WritableByteChannel() {

            @Override
            public int write(ByteBuffer src) throws IOException {
                throw new IOException();
            }

            @Override
            public boolean isOpen() {
                return true;
            }

            @Override
            public void close() throws IOException {
                throw new IOException();
            }
        };
        ByteWriter writer = ByteWriter.from(channel);
        assertThrows(IORuntimeException.class, () -> writer.write((byte) 1));
        assertThrows(IORuntimeException.class, () -> writer.write(new byte[]{1}));
        assertThrows(IORuntimeException.class, () -> writer.write(new byte[]{1}, 0, 1));
        assertThrows(IORuntimeException.class, () -> writer.write(ByteBuffer.wrap(new byte[]{1})));
        assertThrows(IORuntimeException.class, writer::close);
    }

    @Test
    public void testFromByteBuffer() {
        ByteBuffer dst = ByteBuffer.allocate(8);
        ByteWriter writer = ByteWriter.from(dst);
        writer.write((byte) 1);
        writer.write(new byte[]{2, 3});
        writer.write(new byte[]{0, 4, 5, 0}, 1, 2);
        ByteBuffer buffer = ByteBuffer.wrap(new byte[]{6, 7});
        writer.write(buffer);
        ByteBuffer chunkBuffer = ByteBuffer.wrap(new byte[]{8});
        writer.write(ByteChunk.of(chunkBuffer, true));
        writer.write(new byte[0]);
        writer.write(new byte[]{9}, 0, 0);
        writer.write(ByteBuffer.allocate(0));
        writer.flush();
        writer.close();
        dst.flip();
        assertArrayEquals(new byte[]{1, 2, 3, 4, 5, 6, 7, 8}, BufferKit.copyContent(dst));
        assertEquals(2, buffer.position());
        assertEquals(1, chunkBuffer.position());
    }

    @Test
    public void testFromByteBufferErrors() {
        ByteWriter full = ByteWriter.from(ByteBuffer.allocate(0));
        assertThrows(IORuntimeException.class, () -> full.write((byte) 1));
        assertThrows(IORuntimeException.class, () -> full.write(new byte[]{1}));
        ByteBuffer source = ByteBuffer.wrap(new byte[]{1});
        assertThrows(IORuntimeException.class, () -> full.write(source));
        assertEquals(0, source.position());

        ByteWriter readOnly = ByteWriter.from(ByteBuffer.allocate(4).asReadOnlyBuffer());
        assertThrows(IORuntimeException.class, () -> readOnly.write((byte) 1));
        assertThrows(IORuntimeException.class, () -> readOnly.write(new byte[]{1}));
        assertThrows(IORuntimeException.class, () -> readOnly.write(ByteBuffer.wrap(new byte[]{1})));
    }

    @Test
    public void testFromByteArray() {
        byte[] dst = {9, 0, 0, 0, 0, 0, 0, 9};
        ByteWriter writer = ByteWriter.from(dst, 1, 6);
        writer.write((byte) 1);
        writer.write(new byte[]{2, 3});
        writer.write(new byte[]{0, 4, 5, 0}, 1, 2);
        ByteBuffer chunkBuffer = ByteBuffer.wrap(new byte[]{6});
        writer.write(ByteChunk.of(chunkBuffer, true));
        writer.write(new byte[0]);
        writer.write(new byte[]{9}, 0, 0);
        writer.write(ByteBuffer.allocate(0));
        writer.flush();
        writer.close();
        assertArrayEquals(new byte[]{9, 1, 2, 3, 4, 5, 6, 9}, dst);
        assertEquals(1, chunkBuffer.position());

        byte[] whole = new byte[3];
        ByteWriter wholeWriter = ByteWriter.from(whole);
        ByteBuffer buffer = ByteBuffer.wrap(new byte[]{7, 8, 9});
        wholeWriter.write(buffer);
        assertArrayEquals(new byte[]{7, 8, 9}, whole);
        assertEquals(3, buffer.position());
    }

    @Test
    public void testFromByteArrayErrors() {
        assertThrows(IndexOutOfBoundsException.class, () -> ByteWriter.from(new byte[4], 3, 2));
        ByteWriter writer = ByteWriter.from(new byte[2]);
        writer.write(new byte[]{1, 2});
        assertThrows(IORuntimeException.class, () -> writer.write((byte) 3));
        assertThrows(IORuntimeException.class, () -> writer.write(new byte[]{3}));
        ByteBuffer source = ByteBuffer.wrap(new byte[]{3});
        assertThrows(IORuntimeException.class, () -> writer.write(source));
        assertEquals(0, source.position());
        assertThrows(IndexOutOfBoundsException.class, () -> writer.write(new byte[2], 2, 1));
    }

    @Test
    public void testLimited() {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ByteWriter base = ByteWriter.from(out);
        ByteWriter limited = base.limited(5);
        limited.write((byte) 1);
        limited.write(new byte[]{2, 3});
        limited.write(new byte[]{0, 4, 5, 0}, 1, 2);
        assertThrows(IORuntimeException.class, () -> limited.write((byte) 6));
        assertThrows(IORuntimeException.class, () -> limited.write(new byte[]{6}));
        ByteBuffer source = ByteBuffer.wrap(new byte[]{6});
        assertThrows(IORuntimeException.class, () -> limited.write(source));
        assertEquals(0, source.position());
        limited.write(new byte[0]);
        limited.write(new byte[]{9}, 0, 0);
        limited.write(ByteBuffer.allocate(0));
        limited.flush();
        limited.close();
        assertArrayEquals(new byte[]{1, 2, 3, 4, 5}, out.toByteArray());

        ByteWriter small = base.limited(2);
        ByteBuffer fits = ByteBuffer.wrap(new byte[]{6, 7});
        small.write(fits);
        assertEquals(2, fits.position());
        assertThrows(IllegalArgumentException.class, () -> base.limited(-1));
        assertThrows(IndexOutOfBoundsException.class, () -> small.write(new byte[2], 2, 1));
    }

    @Test
    public void testLimitedDelegatesLifecycle() {
        ByteWriter limited = ByteWriter.from(new ThrowingOutputStream()).limited(1);
        assertThrows(IORuntimeException.class, limited::flush);
        assertThrows(IORuntimeException.class, limited::close);
    }

    @Test
    public void testAsOutputStream() throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        OutputStream stream = ByteWriter.from(out).asOutputStream();
        stream.write(1);
        stream.write(new byte[]{2, 3});
        stream.write(new byte[]{0, 4, 5, 0}, 1, 2);
        stream.flush();
        stream.close();
        assertArrayEquals(new byte[]{1, 2, 3, 4, 5}, out.toByteArray());
    }

    @Test
    public void testAsOutputStreamErrors() {
        OutputStream stream = ByteWriter.from(new ThrowingOutputStream()).asOutputStream();
        assertThrows(IOException.class, () -> stream.write(1));
        assertThrows(IOException.class, () -> stream.write(new byte[]{1}));
        assertThrows(IOException.class, () -> stream.write(new byte[]{1}, 0, 1));
        assertThrows(IOException.class, stream::flush);
        assertThrows(IOException.class, stream::close);
    }
}
