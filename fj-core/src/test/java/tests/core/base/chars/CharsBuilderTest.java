package tests.core.base.chars;

import internal.test.io.tester.IOTester;
import internal.test.throwing.ThrowingOutputStream;
import internal.test.throwing.ThrowingWriter;
import org.junit.jupiter.api.Test;
import space.sunqian.fj.base.chars.CharsBuilder;
import space.sunqian.fj.base.string.StringView;
import space.sunqian.fj.io.IORuntimeException;

import java.io.ByteArrayOutputStream;
import java.io.StringWriter;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicReference;

import static internal.test.FjTester.randomChars;
import static internal.test.io.tester.IOTester.closeable;
import static internal.test.io.tester.IOTester.nullStringWriteThrows;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class CharsBuilderTest {

    @Test
    public void testCharsBuilder() {
        testCharsBuilder(new CharsBuilder(), new StringBuilder());
        for (int i = 1; i < 8; i++) {
            CharsBuilder builder = new CharsBuilder(i);
            testCharsBuilder(builder, new StringBuilder());
            builder.reset();
            builder.flush();
            builder.close();
            testCharsBuilder(builder, new StringBuilder());
        }
        testCharsBuilder(new CharsBuilder(666), new StringBuilder());
        testCharsBuilder(new CharsBuilder(1024, 16), new StringBuilder());
        {
            // Test Exception
            assertThrows(IllegalArgumentException.class, () -> new CharsBuilder(0));
            assertThrows(IllegalArgumentException.class, () -> new CharsBuilder(-1));
            assertThrows(IllegalArgumentException.class, () ->
                new CharsBuilder(1, -2));
            assertThrows(IllegalArgumentException.class, () ->
                new CharsBuilder(1, 0));
            assertThrows(IllegalArgumentException.class, () ->
                new CharsBuilder(-1, 2));
            CharsBuilder builder = new CharsBuilder();
            assertThrows(IndexOutOfBoundsException.class, () -> builder.write(new char[0], 0, 1));
            assertThrows(IndexOutOfBoundsException.class, () -> builder.write("", 0, 1));
            assertThrows(IndexOutOfBoundsException.class, () -> builder.append(new char[0], 0, 1));
            assertThrows(IndexOutOfBoundsException.class, () -> builder.append("", 0, 1));
            assertThrows(IndexOutOfBoundsException.class, () -> builder.append(StringView.of(""), 0, 1));
            assertThrows(IndexOutOfBoundsException.class, () -> builder.write(new char[2], -1, 1));
            assertThrows(IndexOutOfBoundsException.class, () -> builder.write(new char[2], 0, -1));
            assertThrows(IndexOutOfBoundsException.class, () -> builder.write(new char[2], 3, 0));
            assertThrows(IndexOutOfBoundsException.class, () -> builder.write("ab", -1, 1));
            assertThrows(IndexOutOfBoundsException.class, () -> builder.write("ab", 0, -1));
            assertThrows(IndexOutOfBoundsException.class, () -> builder.append(new char[2], -1, 1));
            assertThrows(IndexOutOfBoundsException.class, () -> builder.append(new char[2], 0, -1));
            assertThrows(IndexOutOfBoundsException.class, () -> builder.append(StringView.of("ab"), -1, 1));
            assertThrows(IndexOutOfBoundsException.class, () -> builder.append(StringView.of("ab"), 0, -1));
        }
        {
            // Special
            CharsBuilder charsBuilder = new CharsBuilder(8);
            StringBuilder stringBuilder = new StringBuilder();
            char[] d1 = randomChars(8);
            for (char c : d1) {
                charsBuilder.append(c);
                stringBuilder.append(c);
            }
            String str = new String(d1);
            charsBuilder.append(str);
            stringBuilder.append(str);
            assertEquals(stringBuilder.toString(), charsBuilder.toString());
            for (char c : d1) {
                charsBuilder.append(c);
                stringBuilder.append(c);
            }
            charsBuilder.append(str, 0, 4);
            stringBuilder.append(str, 0, 4);
            assertEquals(stringBuilder.toString(), charsBuilder.toString());
            charsBuilder.append(d1[0]);
            stringBuilder.append(d1[0]);
            assertEquals(stringBuilder.toString(), charsBuilder.toString());
        }
    }

    private void testCharsBuilder(CharsBuilder charsBuilder, StringBuilder stringBuilder) {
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
        charsBuilder.append((CharSequence) null);
        stringBuilder.append((CharSequence) null);
        charsBuilder.append((CharSequence) null, 1, 2);
        stringBuilder.append((CharSequence) null, 1, 2);
        charsBuilder.append(CharBuffer.allocate(0));
        stringBuilder.append(CharBuffer.allocate(0));
        {
            // buffer
            CharBuffer buf1 = CharBuffer.wrap(d1, 1, 5);
            assertEquals(5, buf1.remaining());
            CharBuffer buf2 = CharBuffer.wrap(d1, 1, 5);
            charsBuilder.append(buf1);
            assertEquals(0, buf1.remaining());
            stringBuilder.append(buf2);
            byte[] bb = "0123456789".getBytes(StandardCharsets.UTF_8);
            ByteBuffer bb1 = ByteBuffer.allocateDirect(bb.length);
            bb1.put(bb);
            bb1.flip();
            ByteBuffer bb2 = ByteBuffer.allocateDirect(bb.length);
            bb2.put(bb);
            bb2.flip();
            CharBuffer buf3 = bb1.asCharBuffer();
            CharBuffer buf4 = bb2.asCharBuffer();
            assertEquals(5, buf3.remaining());
            charsBuilder.append(buf3);
            assertEquals(0, buf3.remaining());
            stringBuilder.append(buf4);
        }
        assertEquals(charsBuilder.length(), stringBuilder.length());
        assertEquals(charsBuilder.toString(), stringBuilder.toString());
        assertArrayEquals(charsBuilder.toCharArray(), stringBuilder.toString().toCharArray());
        assertEquals(charsBuilder.toCharBuffer(), CharBuffer.wrap(stringBuilder.toString().toCharArray()));
    }

    @Test
    public void testLargeAppends() {
        char[] chars = randomChars(300);
        String string = new String(chars);
        CharSequence sequence = new StringBuilder(string);
        {
            // fresh builder with an array longer than the segment capacity
            CharsBuilder builder = new CharsBuilder(8);
            builder.append(chars);
            assertArrayEquals(chars, builder.toCharArray());
        }
        {
            // fresh builder with a string longer than the segment capacity
            CharsBuilder builder = new CharsBuilder(8);
            builder.append(string);
            assertEquals(string, builder.toString());
        }
        {
            // fresh builder with a non-string char sequence longer than the segment capacity
            CharsBuilder builder = new CharsBuilder(8);
            builder.append(sequence);
            assertEquals(string, builder.toString());
        }
        {
            // large append after a partially filled segment
            CharsBuilder builder = new CharsBuilder(8);
            builder.append("abc");
            builder.append(string);
            assertEquals("abc" + string, builder.toString());
        }
        {
            // non-string char sequence after a full segment
            CharsBuilder builder = new CharsBuilder(1);
            builder.append('a');
            builder.append(new StringBuilder("b"));
            assertEquals("ab", builder.toString());
        }
    }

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

    @Test
    public void testConversions() {
        String text = "hello, 中文";
        {
            // empty builder
            CharsBuilder builder = new CharsBuilder();
            assertArrayEquals(new byte[0], builder.toByteArray());
            assertArrayEquals(new byte[0], builder.toByteArray(StandardCharsets.UTF_8));
            assertEquals(ByteBuffer.allocate(0), builder.toByteBuffer());
            assertEquals(ByteBuffer.allocate(0), builder.toByteBuffer(StandardCharsets.UTF_8));
        }
        {
            // default charset
            CharsBuilder builder = new CharsBuilder();
            builder.append(text);
            assertArrayEquals(text.getBytes(StandardCharsets.UTF_8), builder.toByteArray());
            assertEquals(ByteBuffer.wrap(text.getBytes(StandardCharsets.UTF_8)), builder.toByteBuffer());
        }
        {
            // specified charset
            CharsBuilder builder = new CharsBuilder();
            builder.append(text);
            assertArrayEquals(text.getBytes(StandardCharsets.UTF_16BE), builder.toByteArray(StandardCharsets.UTF_16BE));
            assertEquals(
                ByteBuffer.wrap(text.getBytes(StandardCharsets.UTF_16BE)),
                builder.toByteBuffer(StandardCharsets.UTF_16BE)
            );
        }
    }

    @Test
    public void testWriteTo() {
        String text = "hello, 中文";
        char[] chars = text.toCharArray();
        {
            // writer
            CharsBuilder builder = new CharsBuilder(8);
            builder.append(chars);
            StringWriter writer = new StringWriter();
            builder.writeTo(writer);
            assertEquals(text, writer.toString());
        }
        {
            // writer with data in the current segment
            CharsBuilder builder = new CharsBuilder();
            builder.append('a');
            StringWriter writer = new StringWriter();
            builder.writeTo(writer);
            assertEquals("a", writer.toString());
        }
        {
            // empty builder
            CharsBuilder builder = new CharsBuilder();
            StringWriter writer = new StringWriter();
            builder.writeTo(writer);
            assertEquals("", writer.toString());
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            builder.writeTo(out);
            assertArrayEquals(new byte[0], out.toByteArray());
        }
        {
            // output stream with default charset
            CharsBuilder builder = new CharsBuilder();
            builder.append(chars);
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            builder.writeTo(out);
            assertArrayEquals(text.getBytes(StandardCharsets.UTF_8), out.toByteArray());
        }
        {
            // output stream with specified charset
            CharsBuilder builder = new CharsBuilder();
            builder.append(chars);
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            builder.writeTo(out, StandardCharsets.UTF_16BE);
            assertArrayEquals(text.getBytes(StandardCharsets.UTF_16BE), out.toByteArray());
        }
        {
            // I/O errors are reported as unchecked exceptions
            CharsBuilder builder = new CharsBuilder();
            builder.append(chars);
            assertThrows(IORuntimeException.class, () -> builder.writeTo(new ThrowingWriter()));
            assertThrows(IORuntimeException.class, () -> builder.writeTo(new ThrowingOutputStream()));
            assertThrows(
                IORuntimeException.class,
                () -> builder.writeTo(new ThrowingOutputStream(), StandardCharsets.UTF_8)
            );
        }
    }
}
