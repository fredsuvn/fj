package tests.core.base.chars;

import internal.test.io.tester.IOTester;
import internal.test.throwing.ThrowingOutputStream;
import internal.test.throwing.ThrowingWriter;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import space.sunqian.fj.base.chars.CharsBuilder;
import space.sunqian.fj.base.string.StringView;
import space.sunqian.fj.io.IORuntimeException;

import java.io.ByteArrayOutputStream;
import java.io.StringWriter;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;
import java.util.function.Supplier;
import java.util.stream.Stream;

import static internal.test.FjTester.randomChars;
import static internal.test.io.tester.IOTester.closeable;
import static internal.test.io.tester.IOTester.nullStringWriteThrows;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class CharsBuilderTest {

    @Test
    public void testWriterContract() throws Exception {
        AtomicReference<CharsBuilder> current = new AtomicReference<>();
        IOTester.testWriter(
            () -> {
                CharsBuilder builder = new CharsBuilder(8);
                current.set(builder);
                return builder;
            },
            () -> current.get().toString(),
            closeable(false),
            nullStringWriteThrows(true)
        );
    }

    @ParameterizedTest
    @MethodSource("builders")
    public void testAppend(Supplier<CharsBuilder> factory) {
        assertAppendBehavior(factory.get(), new StringBuilder());
    }

    private static Stream<Supplier<CharsBuilder>> builders() {
        Stream.Builder<Supplier<CharsBuilder>> builder = Stream.<Supplier<CharsBuilder>>builder();
        builder.add(CharsBuilder::new);
        for (int i = 1; i < 8; i++) {
            final int capacity = i;
            builder.add(() -> new CharsBuilder(capacity));
        }
        builder.add(() -> new CharsBuilder(666));
        builder.add(() -> new CharsBuilder(1024, 16));
        return builder.build();
    }

    private static void assertAppendBehavior(
        CharsBuilder charsBuilder, StringBuilder stringBuilder
    ) {
        charsBuilder.append('a');
        stringBuilder.append('a');
        char[] d1 = randomChars(8);
        char[] d2 = randomChars(256);
        charsBuilder.append((int) d1[0]);
        stringBuilder.append(d1[0]);
        charsBuilder.append(d1);
        stringBuilder.append(d1);
        charsBuilder.append(d2);
        stringBuilder.append(d2);
        charsBuilder.append(new char[0]);
        stringBuilder.append(new char[0]);
        charsBuilder.append(new char[1], 0, 0);
        stringBuilder.append(new char[1], 0, 0);
        charsBuilder.append(d2, 8, 16);
        stringBuilder.append(d2, 8, 16);
        charsBuilder.append(d2, 6, 222);
        stringBuilder.append(d2, 6, 222);
        charsBuilder.append(StringView.of(d1));
        stringBuilder.append(StringView.of(d1));
        charsBuilder.append(StringView.of(d2));
        stringBuilder.append(StringView.of(d2));
        charsBuilder.append(StringView.of(d2), 223, 233);
        stringBuilder.append(StringView.of(d2, 223, 233));
        charsBuilder.append(StringView.of(d2), 23, 233);
        stringBuilder.append(StringView.of(d2, 23, 233));
        charsBuilder.append(StringView.of(d1, 0, 0));
        stringBuilder.append(StringView.of(d1, 0, 0));
        charsBuilder.append(new String(d1));
        stringBuilder.append(new String(d1));
        charsBuilder.append(new String(d2));
        stringBuilder.append(new String(d2));
        charsBuilder.append(new String(d2), 223, 233);
        stringBuilder.append(new String(d2), 223, 233);
        charsBuilder.append(new String(d2), 23, 233);
        stringBuilder.append(new String(d2), 23, 233);
        charsBuilder.append("");
        stringBuilder.append("");
        charsBuilder.write("");
        stringBuilder.append("");
        charsBuilder.write("123");
        stringBuilder.append("123");
        charsBuilder.append("", 0, 0);
        stringBuilder.append("", 0, 0);
        charsBuilder.write("", 0, 0);
        stringBuilder.append("", 0, 0);
        charsBuilder.append((CharSequence) null);
        stringBuilder.append((CharSequence) null);
        charsBuilder.append((CharSequence) null, 1, 2);
        stringBuilder.append((CharSequence) null, 1, 2);
        charsBuilder.append(CharBuffer.allocate(0));
        stringBuilder.append(CharBuffer.allocate(0));
        assertEquals(stringBuilder.length(), charsBuilder.length());
        assertEquals(stringBuilder.toString(), charsBuilder.toString());
        assertArrayEquals(stringBuilder.toString().toCharArray(), charsBuilder.toCharArray());
        assertEquals(CharBuffer.wrap(stringBuilder.toString().toCharArray()), charsBuilder.toCharBuffer());
    }

    @ParameterizedTest
    @MethodSource("buffers")
    public void testAppendBuffer(CharBuffer buffer, char[] expected) {
        assertEquals(expected.length, buffer.remaining());
        CharsBuilder builder = new CharsBuilder();
        builder.append(buffer);
        assertEquals(0, buffer.remaining());
        assertEquals(expected.length, builder.length());
        assertArrayEquals(expected, builder.toCharArray());
    }

    private static Stream<Arguments> buffers() {
        char[] data = randomChars(8);
        char[] directData = "0123456789".toCharArray();
        CharBuffer direct = ByteBuffer.allocateDirect(directData.length * 2).asCharBuffer();
        direct.put(directData);
        direct.flip();
        return Stream.of(
            Arguments.of(CharBuffer.allocate(0), new char[0]),
            Arguments.of(CharBuffer.wrap(data, 1, 5), Arrays.copyOfRange(data, 1, 6)),
            Arguments.of(direct, directData)
        );
    }

    @Test
    public void testAppendAcrossSegments() {
        CharsBuilder builder = new CharsBuilder(8);
        StringBuilder expected = new StringBuilder();
        char[] data = randomChars(8);
        for (char c : data) {
            builder.append(c);
            expected.append(c);
        }
        String str = new String(data);
        builder.append(str);
        expected.append(str);
        assertEquals(expected.toString(), builder.toString());
        for (char c : data) {
            builder.append(c);
            expected.append(c);
        }
        builder.append(str, 0, 4);
        expected.append(str, 0, 4);
        assertEquals(expected.toString(), builder.toString());
        builder.append(data[0]);
        expected.append(data[0]);
        assertEquals(expected.toString(), builder.toString());
    }

    @ParameterizedTest
    @MethodSource("largeAppends")
    public void testLargeAppend(Consumer<CharsBuilder> append, String expected) {
        CharsBuilder builder = new CharsBuilder(8);
        append.accept(builder);
        assertEquals(expected, builder.toString());
        assertArrayEquals(expected.toCharArray(), builder.toCharArray());
    }

    private static Stream<Arguments> largeAppends() {
        char[] chars = randomChars(300);
        String string = new String(chars);
        CharSequence sequence = new StringBuilder(string);
        return Stream.of(
            // fresh builder with an array longer than the segment capacity
            Arguments.of((Consumer<CharsBuilder>) builder -> builder.append(chars), string),
            // fresh builder with a string longer than the segment capacity
            Arguments.of((Consumer<CharsBuilder>) builder -> builder.append(string), string),
            // fresh builder with a non-string char sequence longer than the segment capacity
            Arguments.of((Consumer<CharsBuilder>) builder -> builder.append(sequence), string)
        );
    }

    @Test
    public void testLargeAppendAfterPartialSegment() {
        String string = new String(randomChars(300));
        CharsBuilder builder = new CharsBuilder(8);
        builder.append("abc");
        builder.append(string);
        assertEquals("abc" + string, builder.toString());
    }

    @Test
    public void testNonStringSequenceAfterFullSegment() {
        CharsBuilder builder = new CharsBuilder(1);
        builder.append('a');
        builder.append(new StringBuilder("b"));
        assertEquals("ab", builder.toString());
    }

    @Test
    public void testNonStringSequenceAcrossPartialSegment() {
        CharsBuilder builder = new CharsBuilder(8);
        builder.append("abc");
        builder.append(new StringBuilder("defghij"));
        assertEquals("abcdefghij", builder.toString());
    }

    @ParameterizedTest
    @MethodSource("resetCapacities")
    public void testReset(int capacity) {
        CharsBuilder builder = new CharsBuilder(capacity);
        char[] data = randomChars(16);
        builder.append(data);
        builder.append('x');
        builder.reset();
        assertEquals(0, builder.length());
        assertArrayEquals(new char[0], builder.toCharArray());
        char[] more = randomChars(8);
        builder.append(more);
        assertEquals(more.length, builder.length());
        assertArrayEquals(more, builder.toCharArray());
    }

    private static Stream<Integer> resetCapacities() {
        return Stream.of(1, 2, 3, 4, 5, 6, 7);
    }

    @Test
    public void testFlushAndCloseHaveNoEffect() {
        CharsBuilder builder = new CharsBuilder();
        char[] data = randomChars(16);
        builder.append(data);
        builder.flush();
        builder.close();
        builder.append('x');
        char[] expected = Arrays.copyOf(data, data.length + 1);
        expected[data.length] = 'x';
        assertEquals(expected.length, builder.length());
        assertArrayEquals(expected, builder.toCharArray());
    }

    @ParameterizedTest
    @MethodSource("invalidConstructors")
    public void testConstructorRejectsInvalidCapacity(Supplier<CharsBuilder> constructor) {
        assertThrows(IllegalArgumentException.class, constructor::get);
    }

    private static Stream<Supplier<CharsBuilder>> invalidConstructors() {
        return Stream.<Supplier<CharsBuilder>>of(
            () -> new CharsBuilder(0),
            () -> new CharsBuilder(-1),
            () -> new CharsBuilder(1, -2),
            () -> new CharsBuilder(1, 0),
            () -> new CharsBuilder(-1, 2)
        );
    }

    @ParameterizedTest
    @MethodSource("invalidBounds")
    public void testWriteRejectsInvalidBounds(Executable operation) {
        assertThrows(IndexOutOfBoundsException.class, operation);
    }

    private static Stream<Executable> invalidBounds() {
        return Stream.<Executable>of(
            () -> new CharsBuilder().write(new char[0], 0, 1),
            () -> new CharsBuilder().write("", 0, 1),
            () -> new CharsBuilder().append(new char[0], 0, 1),
            () -> new CharsBuilder().append("", 0, 1),
            () -> new CharsBuilder().append(StringView.of(""), 0, 1),
            () -> new CharsBuilder().write(new char[2], -1, 1),
            () -> new CharsBuilder().write(new char[2], 0, -1),
            () -> new CharsBuilder().write(new char[2], 3, 0),
            () -> new CharsBuilder().write("ab", -1, 1),
            () -> new CharsBuilder().write("ab", 0, -1),
            () -> new CharsBuilder().append(new char[2], -1, 1),
            () -> new CharsBuilder().append(new char[2], 0, -1),
            () -> new CharsBuilder().append(StringView.of("ab"), -1, 1),
            () -> new CharsBuilder().append(StringView.of("ab"), 0, -1)
        );
    }

    @ParameterizedTest
    @MethodSource("encodingCases")
    public void testToByteArray(String text, Charset charset, byte[] expected) {
        CharsBuilder builder = new CharsBuilder();
        builder.append(text);
        byte[] actual = charset == null ? builder.toByteArray() : builder.toByteArray(charset);
        assertArrayEquals(expected, actual);
    }

    @ParameterizedTest
    @MethodSource("encodingCases")
    public void testToByteBuffer(String text, Charset charset, byte[] expected) {
        CharsBuilder builder = new CharsBuilder();
        builder.append(text);
        ByteBuffer actual = charset == null ? builder.toByteBuffer() : builder.toByteBuffer(charset);
        assertEquals(ByteBuffer.wrap(expected), actual);
    }

    private static Stream<Arguments> encodingCases() {
        String text = "hello, 中文";
        return Stream.of(
            // empty builder
            Arguments.of("", (Charset) null, new byte[0]),
            Arguments.of("", StandardCharsets.UTF_8, new byte[0]),
            // default charset
            Arguments.of(text, (Charset) null, text.getBytes(StandardCharsets.UTF_8)),
            // specified charset
            Arguments.of(text, StandardCharsets.UTF_16BE, text.getBytes(StandardCharsets.UTF_16BE)),
            // unmappable characters are replaced
            Arguments.of("中", StandardCharsets.ISO_8859_1, new byte[]{'?'})
        );
    }

    @ParameterizedTest
    @MethodSource("writerWrites")
    public void testWriteToWriter(int capacity, String text, String expected) {
        CharsBuilder builder = new CharsBuilder(capacity);
        builder.append(text);
        StringWriter writer = new StringWriter();
        builder.writeTo(writer);
        assertEquals(expected, writer.toString());
    }

    private static Stream<Arguments> writerWrites() {
        String text = "hello, 中文";
        return Stream.of(
            // writer
            Arguments.of(8, text, text),
            // writer with data in the current segment
            Arguments.of(64, "a", "a"),
            // empty builder
            Arguments.of(64, "", "")
        );
    }

    @ParameterizedTest
    @MethodSource("outputStreamWrites")
    public void testWriteToOutputStream(String text, Charset charset, byte[] expected) {
        CharsBuilder builder = new CharsBuilder();
        builder.append(text);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        if (charset == null) {
            builder.writeTo(out);
        } else {
            builder.writeTo(out, charset);
        }
        assertArrayEquals(expected, out.toByteArray());
    }

    private static Stream<Arguments> outputStreamWrites() {
        String text = "hello, 中文";
        return Stream.of(
            // empty builder
            Arguments.of("", (Charset) null, new byte[0]),
            // output stream with default charset
            Arguments.of(text, (Charset) null, text.getBytes(StandardCharsets.UTF_8)),
            // output stream with specified charset
            Arguments.of(text, StandardCharsets.UTF_16BE, text.getBytes(StandardCharsets.UTF_16BE))
        );
    }

    @ParameterizedTest
    @MethodSource("ioFailureWrites")
    public void testWriteToReportsIoErrors(Executable write) {
        assertThrows(IORuntimeException.class, write);
    }

    private static Stream<Executable> ioFailureWrites() {
        String text = "hello, 中文";
        return Stream.<Executable>of(
            () -> {
                CharsBuilder builder = new CharsBuilder();
                builder.append(text);
                builder.writeTo(new ThrowingWriter());
            },
            () -> {
                CharsBuilder builder = new CharsBuilder();
                builder.append(text);
                builder.writeTo(new ThrowingOutputStream());
            },
            () -> {
                CharsBuilder builder = new CharsBuilder();
                builder.append(text);
                builder.writeTo(new ThrowingOutputStream(), StandardCharsets.UTF_8);
            }
        );
    }
}
