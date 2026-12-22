package tests.core.base.bytes;

import internal.test.io.tester.IOTester;
import internal.test.throwing.ThrowingOutputStream;
import internal.test.throwing.ThrowingWriter;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import space.sunqian.fj.base.bytes.BytesBuilder;
import space.sunqian.fj.io.IORuntimeException;

import java.io.ByteArrayOutputStream;
import java.io.StringWriter;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Supplier;
import java.util.stream.Stream;

import static internal.test.FjTester.randomBytes;
import static internal.test.io.tester.IOTester.closeable;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class BytesBuilderTest {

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

    @ParameterizedTest
    @MethodSource("builders")
    public void testAppend(Supplier<BytesBuilder> factory) throws Exception {
        assertAppendBehavior(factory.get(), new ByteArrayOutputStream());
    }

    private static Stream<Supplier<BytesBuilder>> builders() {
        Stream.Builder<Supplier<BytesBuilder>> builder = Stream.<Supplier<BytesBuilder>>builder();
        builder.add(BytesBuilder::new);
        for (int i = 1; i < 8; i++) {
            final int capacity = i;
            builder.add(() -> new BytesBuilder(capacity));
        }
        builder.add(() -> new BytesBuilder(666));
        builder.add(() -> new BytesBuilder(1024, 16));
        return builder.build();
    }

    private static void assertAppendBehavior(
        BytesBuilder bytesBuilder, ByteArrayOutputStream output
    ) throws Exception {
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
        assertEquals(output.toByteArray().length, bytesBuilder.length());
        assertArrayEquals(output.toByteArray(), bytesBuilder.toByteArray());
        assertEquals(ByteBuffer.wrap(output.toByteArray()), bytesBuilder.toByteBuffer());
    }

    @ParameterizedTest
    @MethodSource("buffers")
    public void testAppendBuffer(ByteBuffer buffer, byte[] expected) {
        assertEquals(expected.length, buffer.remaining());
        BytesBuilder builder = new BytesBuilder();
        builder.append(buffer);
        assertEquals(0, buffer.remaining());
        assertEquals(expected.length, builder.length());
        assertArrayEquals(expected, builder.toByteArray());
    }

    private static Stream<Arguments> buffers() {
        byte[] data = randomBytes(8);
        byte[] directData = "0123456789".getBytes(StandardCharsets.UTF_8);
        ByteBuffer direct = ByteBuffer.allocateDirect(directData.length);
        direct.put(directData);
        direct.flip();
        return Stream.of(
            Arguments.of(ByteBuffer.allocate(0), new byte[0]),
            Arguments.of(ByteBuffer.wrap(data, 1, 5), Arrays.copyOfRange(data, 1, 6)),
            Arguments.of(direct, directData)
        );
    }

    @Test
    public void testAppendAcrossSegments() {
        BytesBuilder builder = new BytesBuilder(8);
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        byte[] data = randomBytes(8);
        for (byte b : data) {
            builder.append(b);
            output.write(b);
        }
        assertArrayEquals(output.toByteArray(), builder.toByteArray());
        for (byte b : data) {
            builder.append(b);
            output.write(b);
        }
        builder.append(data[0]);
        output.write(data[0]);
        assertArrayEquals(output.toByteArray(), builder.toByteArray());
    }

    @ParameterizedTest
    @MethodSource("largeAppendCapacities")
    public void testLargeArrayAppend(int capacity) {
        byte[] data = randomBytes(300);
        BytesBuilder builder = new BytesBuilder(capacity);
        builder.append(data);
        assertArrayEquals(data, builder.toByteArray());
    }

    private static Stream<Integer> largeAppendCapacities() {
        return Stream.of(1, 8, 64, 1024);
    }

    @ParameterizedTest
    @MethodSource("resetCapacities")
    public void testReset(int capacity) {
        BytesBuilder builder = new BytesBuilder(capacity);
        byte[] data = randomBytes(16);
        builder.append(data);
        builder.append((byte) 1);
        builder.reset();
        assertEquals(0, builder.length());
        assertArrayEquals(new byte[0], builder.toByteArray());
        byte[] more = randomBytes(8);
        builder.append(more);
        assertEquals(more.length, builder.length());
        assertArrayEquals(more, builder.toByteArray());
    }

    private static Stream<Integer> resetCapacities() {
        return Stream.of(1, 2, 3, 4, 5, 6, 7);
    }

    @Test
    public void testFlushAndCloseHaveNoEffect() {
        BytesBuilder builder = new BytesBuilder();
        byte[] data = randomBytes(16);
        builder.append(data);
        builder.flush();
        builder.close();
        builder.append((byte) 1);
        byte[] expected = Arrays.copyOf(data, data.length + 1);
        expected[data.length] = 1;
        assertEquals(expected.length, builder.length());
        assertArrayEquals(expected, builder.toByteArray());
    }

    @ParameterizedTest
    @MethodSource("invalidConstructors")
    public void testConstructorRejectsInvalidCapacity(Supplier<BytesBuilder> constructor) {
        assertThrows(IllegalArgumentException.class, constructor::get);
    }

    private static Stream<Supplier<BytesBuilder>> invalidConstructors() {
        return Stream.<Supplier<BytesBuilder>>of(
            () -> new BytesBuilder(0),
            () -> new BytesBuilder(-1),
            () -> new BytesBuilder(1, -2),
            () -> new BytesBuilder(1, 0),
            () -> new BytesBuilder(-1, 2)
        );
    }

    @ParameterizedTest
    @MethodSource("invalidBounds")
    public void testWriteRejectsInvalidBounds(Executable operation) {
        assertThrows(IndexOutOfBoundsException.class, operation);
    }

    private static Stream<Executable> invalidBounds() {
        return Stream.<Executable>of(
            () -> new BytesBuilder().write(new byte[0], 0, 1),
            () -> new BytesBuilder().append(new byte[0], 0, 1),
            () -> new BytesBuilder().write(new byte[2], -1, 1),
            () -> new BytesBuilder().write(new byte[2], 0, -1),
            () -> new BytesBuilder().write(new byte[2], 3, 0),
            () -> new BytesBuilder().append(new byte[2], -1, 1),
            () -> new BytesBuilder().append(new byte[2], 0, -1),
            () -> new BytesBuilder().append(new byte[2], 3, 0)
        );
    }

    @Test
    public void testToString() {
        String str = "hello, 中文！";
        BytesBuilder builder = new BytesBuilder();
        builder.append(str.getBytes(StandardCharsets.UTF_8));
        assertEquals(str, builder.toString());
    }

    @ParameterizedTest
    @MethodSource("decodingCases")
    public void testToCharArray(byte[] data, Charset charset, char[] expected) {
        BytesBuilder builder = new BytesBuilder();
        builder.append(data);
        char[] actual = charset == null ? builder.toCharArray() : builder.toCharArray(charset);
        assertArrayEquals(expected, actual);
    }

    @ParameterizedTest
    @MethodSource("decodingCases")
    public void testToCharBuffer(byte[] data, Charset charset, char[] expected) {
        BytesBuilder builder = new BytesBuilder();
        builder.append(data);
        CharBuffer actual = charset == null ? builder.toCharBuffer() : builder.toCharBuffer(charset);
        assertEquals(CharBuffer.wrap(expected), actual);
    }

    private static Stream<Arguments> decodingCases() {
        String text = "hello, 中文";
        char[] expected = text.toCharArray();
        return Stream.of(
            // empty builder
            Arguments.of(new byte[0], (Charset) null, new char[0]),
            Arguments.of(new byte[0], StandardCharsets.UTF_8, new char[0]),
            // default charset
            Arguments.of(text.getBytes(StandardCharsets.UTF_8), (Charset) null, expected),
            // specified charset
            Arguments.of(text.getBytes(StandardCharsets.UTF_16BE), StandardCharsets.UTF_16BE, expected),
            // malformed input is replaced
            Arguments.of(new byte[]{(byte) 0xFF}, StandardCharsets.UTF_8, new char[]{'\uFFFD'})
        );
    }

    @ParameterizedTest
    @MethodSource("outputStreamWrites")
    public void testWriteToOutputStream(int capacity, byte[] data, byte[] expected) {
        BytesBuilder builder = new BytesBuilder(capacity);
        builder.append(data);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        builder.writeTo(out);
        assertArrayEquals(expected, out.toByteArray());
    }

    private static Stream<Arguments> outputStreamWrites() {
        byte[] data = randomBytes(300);
        return Stream.of(
            // output stream with data in segments
            Arguments.of(8, data, data),
            // output stream with data in the current segment
            Arguments.of(64, new byte[]{1, 2}, new byte[]{1, 2}),
            // empty builder
            Arguments.of(64, new byte[0], new byte[0])
        );
    }

    @ParameterizedTest
    @MethodSource("writerWrites")
    public void testWriteToWriter(byte[] data, Charset charset, String expected) {
        BytesBuilder builder = new BytesBuilder();
        builder.append(data);
        StringWriter writer = new StringWriter();
        if (charset == null) {
            builder.writeTo(writer);
        } else {
            builder.writeTo(writer, charset);
        }
        assertEquals(expected, writer.toString());
    }

    private static Stream<Arguments> writerWrites() {
        String text = "hello, 中文";
        return Stream.of(
            // empty builder
            Arguments.of(new byte[0], (Charset) null, ""),
            // writer with default charset
            Arguments.of(text.getBytes(StandardCharsets.UTF_8), (Charset) null, text),
            // writer with specified charset
            Arguments.of(text.getBytes(StandardCharsets.UTF_16BE), StandardCharsets.UTF_16BE, text)
        );
    }

    @ParameterizedTest
    @MethodSource("ioFailureWrites")
    public void testWriteToReportsIoErrors(Executable write) {
        assertThrows(IORuntimeException.class, write);
    }

    private static Stream<Executable> ioFailureWrites() {
        byte[] data = randomBytes(300);
        return Stream.<Executable>of(
            () -> {
                BytesBuilder builder = new BytesBuilder(8);
                builder.append(data);
                builder.writeTo(new ThrowingOutputStream());
            },
            () -> {
                BytesBuilder builder = new BytesBuilder();
                builder.append((byte) 1);
                builder.writeTo(new ThrowingOutputStream());
            },
            () -> {
                BytesBuilder builder = new BytesBuilder();
                builder.append((byte) 1);
                builder.writeTo(new ThrowingWriter());
            },
            () -> {
                BytesBuilder builder = new BytesBuilder();
                builder.append((byte) 1);
                builder.writeTo(new ThrowingWriter(), StandardCharsets.UTF_8);
            }
        );
    }
}
