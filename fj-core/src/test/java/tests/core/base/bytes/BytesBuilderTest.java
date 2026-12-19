package tests.core.base.bytes;

import internal.test.io.tester.IOTester;
import internal.test.throwing.ThrowingOutputStream;
import internal.test.throwing.ThrowingWriter;
import org.junit.jupiter.api.Test;
import space.sunqian.fj.base.bytes.BytesBuilder;
import space.sunqian.fj.io.IORuntimeException;

import java.io.ByteArrayOutputStream;
import java.io.StringWriter;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicReference;

import static internal.test.FjTester.randomBytes;
import static internal.test.io.tester.IOTester.closeable;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class BytesBuilderTest {

    @Test
    public void testBytesBuilder() throws Exception {
        testBytesBuilder(new BytesBuilder(), new ByteArrayOutputStream());
        for (int i = 1; i < 8; i++) {
            BytesBuilder builder = new BytesBuilder(i);
            testBytesBuilder(builder, new ByteArrayOutputStream());
            builder.reset();
            builder.flush();
            builder.close();
            testBytesBuilder(builder, new ByteArrayOutputStream());
        }
        testBytesBuilder(new BytesBuilder(666), new ByteArrayOutputStream());
        testBytesBuilder(new BytesBuilder(1024, 16), new ByteArrayOutputStream());
        {
            // Test Exception
            assertThrows(IllegalArgumentException.class, () -> new BytesBuilder(0));
            assertThrows(IllegalArgumentException.class, () -> new BytesBuilder(-1));
            assertThrows(IllegalArgumentException.class, () ->
                new BytesBuilder(1, -2));
            assertThrows(IllegalArgumentException.class, () ->
                new BytesBuilder(1, 0));
            assertThrows(IllegalArgumentException.class, () ->
                new BytesBuilder(-1, 2));
            BytesBuilder builder = new BytesBuilder();
            assertThrows(IndexOutOfBoundsException.class, () -> builder.write(new byte[0], 0, 1));
            assertThrows(IndexOutOfBoundsException.class, () -> builder.append(new byte[0], 0, 1));
            assertThrows(IndexOutOfBoundsException.class, () -> builder.write(new byte[2], -1, 1));
            assertThrows(IndexOutOfBoundsException.class, () -> builder.write(new byte[2], 0, -1));
            assertThrows(IndexOutOfBoundsException.class, () -> builder.write(new byte[2], 3, 0));
            assertThrows(IndexOutOfBoundsException.class, () -> builder.append(new byte[2], -1, 1));
            assertThrows(IndexOutOfBoundsException.class, () -> builder.append(new byte[2], 0, -1));
            assertThrows(IndexOutOfBoundsException.class, () -> builder.append(new byte[2], 3, 0));
        }
        {
            // Special
            BytesBuilder bytesBuilder = new BytesBuilder(8);
            ByteArrayOutputStream output = new ByteArrayOutputStream();
            byte[] d1 = randomBytes(8);
            for (byte c : d1) {
                bytesBuilder.append(c);
                output.write(c);
            }
            assertArrayEquals(output.toByteArray(), bytesBuilder.toByteArray());
            for (byte c : d1) {
                bytesBuilder.append(c);
                output.write(c);
            }
            bytesBuilder.append(d1[0]);
            output.write(d1[0]);
            assertArrayEquals(output.toByteArray(), bytesBuilder.toByteArray());
        }
        {
            // toString()
            String str = "hello, 中文！";
            byte[] bytes = str.getBytes(StandardCharsets.UTF_8);
            BytesBuilder bytesBuilder = new BytesBuilder();
            bytesBuilder.append(bytes);
            assertEquals(str, bytesBuilder.toString());
        }
    }

    private void testBytesBuilder(BytesBuilder bytesBuilder, ByteArrayOutputStream output) throws Exception {
        bytesBuilder.append((byte) 'a');
        output.write((byte) 'a');
        byte[] d1 = randomBytes(8);
        byte[] d2 = randomBytes(256);
        bytesBuilder.append((int) d1[0]);
        output.write(d1[0]);
        bytesBuilder.append(d1);
        output.write(d1);
        bytesBuilder.append(d2);
        output.write(d2);
        bytesBuilder.append(new byte[0]);
        output.write(new byte[0]);
        bytesBuilder.append(new byte[1], 0, 0);
        output.write(new byte[1], 0, 0);
        bytesBuilder.append(d2, 8, 16);
        output.write(d2, 8, 16);
        bytesBuilder.append(d2, 6, 222);
        output.write(d2, 6, 222);
        bytesBuilder.append(ByteBuffer.allocate(0));
        // output.write(ByteBuffer.allocate(0));
        {
            // buffer
            ByteBuffer buf1 = ByteBuffer.wrap(d1, 1, 5);
            assertEquals(5, buf1.remaining());
            bytesBuilder.append(buf1);
            assertEquals(0, buf1.remaining());
            output.write(d1, 1, 5);
            byte[] bb = "0123456789".getBytes(StandardCharsets.UTF_8);
            ByteBuffer bb1 = ByteBuffer.allocateDirect(bb.length);
            bb1.put(bb);
            bb1.flip();
            assertEquals(10, bb1.remaining());
            bytesBuilder.append(bb1);
            assertEquals(0, bb1.remaining());
            output.write(bb);
        }
        assertEquals(bytesBuilder.length(), output.toByteArray().length);
        assertArrayEquals(bytesBuilder.toByteArray(), output.toByteArray());
        assertEquals(bytesBuilder.toByteBuffer(), ByteBuffer.wrap(output.toByteArray()));
    }

    @Test
    public void testLargeArray() {
        byte[] data = randomBytes(300);
        for (int capacity : new int[]{1, 8, 64, 1024}) {
            BytesBuilder builder = new BytesBuilder(capacity);
            builder.append(data);
            assertArrayEquals(data, builder.toByteArray());
        }
    }

    @Test
    public void testOutputStreamContract() throws Exception {
        AtomicReference<BytesBuilder> current = new AtomicReference<>();
        IOTester.testOutputStream(
            () -> {
                BytesBuilder builder = new BytesBuilder(8);
                current.set(builder);
                return builder;
            },
            () -> current.get().toByteArray(),
            closeable(false)
        );
    }

    @Test
    public void testConversions() {
        String text = "hello, 中文";
        {
            // empty builder
            BytesBuilder builder = new BytesBuilder();
            assertArrayEquals(new char[0], builder.toCharArray());
            assertArrayEquals(new char[0], builder.toCharArray(StandardCharsets.UTF_8));
            assertEquals(CharBuffer.allocate(0), builder.toCharBuffer());
            assertEquals(CharBuffer.allocate(0), builder.toCharBuffer(StandardCharsets.UTF_8));
        }
        {
            // default charset
            BytesBuilder builder = new BytesBuilder();
            builder.append(text.getBytes(StandardCharsets.UTF_8));
            assertArrayEquals(text.toCharArray(), builder.toCharArray());
            assertEquals(CharBuffer.wrap(text.toCharArray()), builder.toCharBuffer());
        }
        {
            // specified charset
            BytesBuilder builder = new BytesBuilder();
            builder.append(text.getBytes(StandardCharsets.UTF_16BE));
            assertArrayEquals(text.toCharArray(), builder.toCharArray(StandardCharsets.UTF_16BE));
            assertEquals(CharBuffer.wrap(text.toCharArray()), builder.toCharBuffer(StandardCharsets.UTF_16BE));
        }
    }

    @Test
    public void testWriteTo() {
        byte[] data = randomBytes(300);
        {
            // output stream
            BytesBuilder builder = new BytesBuilder(8);
            builder.append(data);
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            builder.writeTo(out);
            assertArrayEquals(data, out.toByteArray());
        }
        {
            // output stream with data in the current segment
            BytesBuilder builder = new BytesBuilder();
            builder.append((byte) 1);
            builder.append((byte) 2);
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            builder.writeTo(out);
            assertArrayEquals(new byte[]{1, 2}, out.toByteArray());
        }
        {
            // empty builder
            BytesBuilder builder = new BytesBuilder();
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            builder.writeTo(out);
            assertArrayEquals(new byte[0], out.toByteArray());
            StringWriter writer = new StringWriter();
            builder.writeTo(writer);
            assertEquals("", writer.toString());
        }
        {
            // writer with default charset
            String text = "hello, 中文";
            BytesBuilder builder = new BytesBuilder();
            builder.append(text.getBytes(StandardCharsets.UTF_8));
            StringWriter writer = new StringWriter();
            builder.writeTo(writer);
            assertEquals(text, writer.toString());
        }
        {
            // writer with specified charset
            String text = "hello, 中文";
            BytesBuilder builder = new BytesBuilder();
            builder.append(text.getBytes(StandardCharsets.UTF_16BE));
            StringWriter writer = new StringWriter();
            builder.writeTo(writer, StandardCharsets.UTF_16BE);
            assertEquals(text, writer.toString());
        }
        {
            // I/O errors are reported as unchecked exceptions
            BytesBuilder builder = new BytesBuilder();
            builder.append((byte) 1);
            assertThrows(IORuntimeException.class, () -> builder.writeTo(new ThrowingOutputStream()));
            assertThrows(IORuntimeException.class, () -> builder.writeTo(new ThrowingWriter()));
            assertThrows(
                IORuntimeException.class,
                () -> builder.writeTo(new ThrowingWriter(), StandardCharsets.UTF_8)
            );
        }
    }
}
