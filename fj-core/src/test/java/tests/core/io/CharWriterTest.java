package tests.core.io;

import internal.test.throwing.ThrowingAppender;
import internal.test.throwing.ThrowingWriter;
import org.junit.jupiter.api.Test;
import space.sunqian.fj.io.BufferKit;
import space.sunqian.fj.io.CharChunk;
import space.sunqian.fj.io.CharWriter;
import space.sunqian.fj.io.IORuntimeException;

import java.io.IOException;
import java.io.StringWriter;
import java.io.Writer;
import java.nio.CharBuffer;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class CharWriterTest {

    @Test
    public void testFromWriter() {
        StringWriter out = new StringWriter();
        CharWriter writer = CharWriter.from(out);
        writer.write('a');
        writer.write(new char[]{'b', 'c'});
        writer.write(new char[]{'x', 'd', 'e', 'x'}, 1, 2);
        writer.write("fg");
        writer.write("xhi", 1, 3);
        writer.write(new StringBuilder("jk"));
        CharBuffer buffer = CharBuffer.wrap(new char[]{'l', 'm'});
        writer.write(buffer);
        CharBuffer chunkBuffer = CharBuffer.wrap(new char[]{'n'});
        writer.write(CharChunk.of(chunkBuffer, true));
        writer.flush();
        writer.write(new char[0]);
        writer.write(new char[]{'x'}, 0, 0);
        writer.write("", 0, 0);
        writer.write(CharBuffer.allocate(0));
        writer.write(CharChunk.of(CharBuffer.allocate(0), true));
        writer.close();
        assertEquals("abcdefghijklmn", out.toString());
        assertEquals(2, buffer.position());
        assertEquals(1, chunkBuffer.position());
    }

    @Test
    public void testFromWriterErrors() {
        CharWriter writer = CharWriter.from(new ThrowingWriter());
        assertThrows(IORuntimeException.class, () -> writer.write('a'));
        assertThrows(IORuntimeException.class, () -> writer.write(new char[]{'a'}));
        assertThrows(IORuntimeException.class, () -> writer.write(new char[]{'a'}, 0, 1));
        assertThrows(IORuntimeException.class, () -> writer.write("a"));
        assertThrows(IORuntimeException.class, () -> writer.write("a", 0, 1));
        assertThrows(IORuntimeException.class, () -> writer.write(CharBuffer.wrap(new char[]{'a'})));
        assertThrows(IORuntimeException.class, writer::flush);
        assertThrows(IORuntimeException.class, writer::close);
    }

    @Test
    public void testFromAppendable() {
        StringBuilder out = new StringBuilder();
        CharWriter writer = CharWriter.from(out);
        writer.write('a');
        writer.write(new char[]{'b', 'c'});
        writer.write(new char[]{'x', 'd', 'e', 'x'}, 1, 2);
        writer.write("fg");
        writer.write("xhi", 1, 3);
        CharBuffer buffer = CharBuffer.wrap(new char[]{'j'});
        writer.write(buffer);
        CharBuffer chunkBuffer = CharBuffer.wrap(new char[]{'k'});
        writer.write(CharChunk.of(chunkBuffer, true));
        writer.flush();
        writer.write(new char[0]);
        writer.write(new char[]{'x'}, 0, 0);
        writer.write("", 0, 0);
        writer.write(CharBuffer.allocate(0));
        writer.close();
        assertEquals("abcdefghijk", out.toString());
        assertEquals(1, buffer.position());
        assertEquals(1, chunkBuffer.position());
    }

    @Test
    public void testFromAppendableErrors() {
        CharWriter writer = CharWriter.from(new ThrowingAppender());
        assertThrows(IORuntimeException.class, () -> writer.write('a'));
        assertThrows(IORuntimeException.class, () -> writer.write(new char[]{'a'}));
        assertThrows(IORuntimeException.class, () -> writer.write(new char[]{'a'}, 0, 1));
        assertThrows(IORuntimeException.class, () -> writer.write("a"));
        assertThrows(IORuntimeException.class, () -> writer.write("a", 0, 1));
        CharBuffer buffer = CharBuffer.wrap(new char[]{'a'});
        assertThrows(IORuntimeException.class, () -> writer.write(buffer));
        assertEquals(0, buffer.position());
    }

    @Test
    public void testFromCharBuffer() {
        CharBuffer dst = CharBuffer.allocate(10);
        CharWriter writer = CharWriter.from(dst);
        writer.write('a');
        writer.write(new char[]{'b', 'c'});
        writer.write(new char[]{'x', 'd', 'e', 'x'}, 1, 2);
        writer.write(new char[]{'f', 'g'});
        writer.write("xhi", 1, 3);
        CharBuffer buffer = CharBuffer.wrap(new char[]{'j'});
        writer.write(buffer);
        writer.write(new char[0]);
        writer.write(new char[]{'x'}, 0, 0);
        writer.write("", 0, 0);
        writer.write(CharBuffer.allocate(0));
        writer.flush();
        writer.close();
        dst.flip();
        assertArrayEquals(
            new char[]{'a', 'b', 'c', 'd', 'e', 'f', 'g', 'h', 'i', 'j'},
            BufferKit.copyContent(dst)
        );
        assertEquals(1, buffer.position());
    }

    @Test
    public void testFromCharBufferErrors() {
        CharWriter full = CharWriter.from(CharBuffer.allocate(0));
        assertThrows(IORuntimeException.class, () -> full.write('a'));
        assertThrows(IORuntimeException.class, () -> full.write(new char[]{'a'}));
        assertThrows(IORuntimeException.class, () -> full.write("a", 0, 1));
        CharBuffer source = CharBuffer.wrap(new char[]{'a'});
        assertThrows(IORuntimeException.class, () -> full.write(source));
        assertEquals(0, source.position());

        CharWriter readOnly = CharWriter.from(CharBuffer.allocate(4).asReadOnlyBuffer());
        assertThrows(IORuntimeException.class, () -> readOnly.write('a'));
        assertThrows(IORuntimeException.class, () -> readOnly.write(new char[]{'a'}));
        assertThrows(IORuntimeException.class, () -> readOnly.write("xax", 1, 2));
        assertThrows(IORuntimeException.class, () -> readOnly.write(CharBuffer.wrap(new char[]{'a'})));
        assertThrows(IndexOutOfBoundsException.class, () -> readOnly.write("abc", 2, 1));
    }

    @Test
    public void testFromCharArray() {
        char[] dst = {'x', 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 'x'};
        CharWriter writer = CharWriter.from(dst, 1, 11);
        writer.write('a');
        writer.write(new char[]{'b', 'c'});
        writer.write(new char[]{'x', 'd', 'e', 'x'}, 1, 2);
        writer.write("xfgx", 1, 3);
        writer.write("hi");
        CharBuffer buffer = CharBuffer.wrap(new char[]{'j'});
        writer.write(buffer);
        CharBuffer chunkBuffer = CharBuffer.wrap(new char[]{'k'});
        writer.write(CharChunk.of(chunkBuffer, true));
        writer.write(new char[0]);
        writer.write(new char[]{'x'}, 0, 0);
        writer.write("", 0, 0);
        writer.write(CharBuffer.allocate(0));
        writer.flush();
        writer.close();
        assertArrayEquals(
            new char[]{'x', 'a', 'b', 'c', 'd', 'e', 'f', 'g', 'h', 'i', 'j', 'k', 'x'},
            dst
        );
        assertEquals(1, buffer.position());
        assertEquals(1, chunkBuffer.position());

        char[] whole = new char[3];
        CharWriter wholeWriter = CharWriter.from(whole);
        wholeWriter.write("abc");
        assertArrayEquals(new char[]{'a', 'b', 'c'}, whole);
    }

    @Test
    public void testFromCharArrayErrors() {
        assertThrows(IndexOutOfBoundsException.class, () -> CharWriter.from(new char[4], 3, 2));
        CharWriter writer = CharWriter.from(new char[2]);
        writer.write("ab");
        assertThrows(IORuntimeException.class, () -> writer.write('c'));
        assertThrows(IORuntimeException.class, () -> writer.write(new char[]{'c'}));
        assertThrows(IORuntimeException.class, () -> writer.write("c", 0, 1));
        CharBuffer source = CharBuffer.wrap(new char[]{'c'});
        assertThrows(IORuntimeException.class, () -> writer.write(source));
        assertEquals(0, source.position());
        assertThrows(IndexOutOfBoundsException.class, () -> writer.write(new char[2], 2, 1));
        assertThrows(IndexOutOfBoundsException.class, () -> writer.write("abc", 2, 1));
    }

    @Test
    public void testLimited() {
        StringWriter out = new StringWriter();
        CharWriter base = CharWriter.from(out);
        CharWriter limited = base.limited(5);
        limited.write('a');
        limited.write(new char[]{'b', 'c'});
        limited.write("xdex", 1, 3);
        assertThrows(IORuntimeException.class, () -> limited.write('f'));
        assertThrows(IORuntimeException.class, () -> limited.write(new char[]{'f'}));
        assertThrows(IORuntimeException.class, () -> limited.write("f", 0, 1));
        CharBuffer source = CharBuffer.wrap(new char[]{'f'});
        assertThrows(IORuntimeException.class, () -> limited.write(source));
        assertEquals(0, source.position());
        limited.write(new char[0]);
        limited.write(new char[]{'x'}, 0, 0);
        limited.write("", 0, 0);
        limited.write(CharBuffer.allocate(0));
        limited.flush();
        limited.close();
        assertEquals("abcde", out.toString());

        CharWriter small = base.limited(2);
        CharBuffer fits = CharBuffer.wrap(new char[]{'f', 'g'});
        small.write(fits);
        assertEquals(2, fits.position());
        assertEquals("abcdefg", out.toString());
        assertThrows(IllegalArgumentException.class, () -> base.limited(-1));
        assertThrows(IndexOutOfBoundsException.class, () -> small.write(new char[2], 2, 1));
        assertThrows(IndexOutOfBoundsException.class, () -> small.write("ab", 2, 1));
    }

    @Test
    public void testLimitedDelegatesLifecycle() {
        CharWriter limited = CharWriter.from(new ThrowingWriter()).limited(1);
        assertThrows(IORuntimeException.class, limited::flush);
        assertThrows(IORuntimeException.class, limited::close);
    }

    @Test
    public void testAsWriter() throws IOException {
        StringBuilder out = new StringBuilder();
        Writer writer = CharWriter.from(out).asWriter();
        writer.write(65);
        writer.write(new char[]{'B', 'C'});
        writer.write(new char[]{'x', 'D', 'E', 'x'}, 1, 2);
        writer.write("FG");
        writer.write("xHIx", 1, 2);
        writer.append("JK");
        writer.append("xLMx", 1, 3);
        writer.append((CharSequence) null);
        writer.append(null, 1, 3);
        writer.append('N');
        writer.flush();
        writer.close();
        assertEquals("ABCDEFGHIJKLMnullulN", out.toString());
    }

    @Test
    public void testAsWriterErrors() {
        Writer writer = CharWriter.from(new ThrowingWriter()).asWriter();
        assertThrows(IOException.class, () -> writer.write(65));
        assertThrows(IOException.class, () -> writer.write(new char[]{'a'}));
        assertThrows(IOException.class, () -> writer.write(new char[]{'a'}, 0, 1));
        assertThrows(IOException.class, () -> writer.write("a"));
        assertThrows(IOException.class, () -> writer.write("a", 0, 1));
        assertThrows(IOException.class, () -> writer.append("a"));
        assertThrows(IOException.class, () -> writer.append("xax", 1, 2));
        assertThrows(IOException.class, () -> writer.append((CharSequence) null));
        assertThrows(IOException.class, () -> writer.append(null, 1, 3));
        assertThrows(IOException.class, writer::flush);
        assertThrows(IOException.class, writer::close);
    }
}
