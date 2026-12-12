package tests.internal.test.io.scripted;

import internal.test.io.scripted.ScriptedOp;
import internal.test.io.scripted.ScriptedReader;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class ScriptedReaderTest {

    @Test
    public void testRead() throws Exception {
        char[] chars = {'a', 'b', 'c'};
        {
            // normal read until the end
            ScriptedReader in = new ScriptedReader(chars);
            assertEquals('a', in.read());
            assertEquals('b', in.read());
            assertEquals('c', in.read());
            assertEquals(-1, in.read());
        }
        {
            // zero-byte read returns -1 for the single-char method
            ScriptedReader in = new ScriptedReader(chars);
            in.nextOp(ScriptedOp.readZero());
            assertEquals(-1, in.read());
            in.nextOp(ScriptedOp.normal());
            assertEquals('a', in.read());
        }
        {
            // end of data
            ScriptedReader in = new ScriptedReader(chars);
            in.nextOp(ScriptedOp.reachEnd());
            assertEquals(-1, in.read());
            in.nextOp(ScriptedOp.normal());
            assertEquals('a', in.read());
        }
        {
            // exception
            ScriptedReader in = new ScriptedReader(chars);
            in.nextOp(ScriptedOp.ioException());
            assertThrows(IOException.class, in::read);
            in.nextOp(ScriptedOp.normal());
            assertEquals('a', in.read());
        }
        {
            // the behavior expires after the given number of operations
            ScriptedReader in = new ScriptedReader(chars);
            in.nextOp(ScriptedOp.readZero(), 2);
            assertEquals(-1, in.read());
            assertEquals(-1, in.read());
            assertEquals('a', in.read());
        }
        {
            // normal clears the armed behaviors
            ScriptedReader in = new ScriptedReader(chars);
            in.nextOp(ScriptedOp.ioException(), ScriptedOp.ALWAYS);
            in.nextOp(ScriptedOp.normal());
            assertEquals('a', in.read());
        }
        {
            // the most recently armed behavior wins, and behaviors of other operations are skipped
            ScriptedReader in = new ScriptedReader(chars);
            in.nextOp(ScriptedOp.readZero(), ScriptedOp.ALWAYS);
            in.nextOp(ScriptedOp.closeable());
            assertEquals(0, in.read(new char[chars.length]));
            in.nextOp(ScriptedOp.normal());
            assertEquals(chars.length, in.read(new char[chars.length]));
        }
        {
            // behaviors of other operations are not applied
            ScriptedReader in = new ScriptedReader(chars);
            in.nextOp(ScriptedOp.ready(true), ScriptedOp.ALWAYS);
            in.nextOp(ScriptedOp.markSupported(false), ScriptedOp.ALWAYS);
            assertEquals('a', in.read());
            in.nextOp(ScriptedOp.normal());
            assertEquals('b', in.read());
        }
        {
            // invalid number of operations
            ScriptedReader in = new ScriptedReader(chars);
            assertThrows(IllegalArgumentException.class, () -> in.nextOp(ScriptedOp.readZero(), 0));
            assertThrows(IllegalArgumentException.class, () -> in.nextOp(ScriptedOp.readZero(), -1));
        }
    }

    @Test
    public void testReadArray() throws Exception {
        char[] chars = {'a', 'b', 'c'};
        {
            // normal read until the end
            ScriptedReader in = new ScriptedReader(chars);
            char[] dest = new char[chars.length];
            assertEquals(chars.length, in.read(dest));
            assertArrayEquals(chars, dest);
            assertEquals(-1, in.read(dest));
        }
        {
            // zero chars
            ScriptedReader in = new ScriptedReader(chars);
            in.nextOp(ScriptedOp.readZero());
            assertEquals(0, in.read(new char[chars.length]));
            in.nextOp(ScriptedOp.normal());
            assertEquals(chars.length, in.read(new char[chars.length]));
        }
        {
            // end of data
            ScriptedReader in = new ScriptedReader(chars);
            in.nextOp(ScriptedOp.reachEnd());
            assertEquals(-1, in.read(new char[chars.length]));
            in.nextOp(ScriptedOp.normal());
            assertEquals(chars.length, in.read(new char[chars.length]));
        }
        {
            // exception
            ScriptedReader in = new ScriptedReader(chars);
            in.nextOp(ScriptedOp.ioException());
            assertThrows(IOException.class, () -> in.read(new char[chars.length]));
            in.nextOp(ScriptedOp.normal());
            assertEquals(chars.length, in.read(new char[chars.length]));
        }
        {
            // the behavior expires after the given number of operations
            ScriptedReader in = new ScriptedReader(chars);
            in.nextOp(ScriptedOp.readZero(), 2);
            assertEquals(0, in.read(new char[chars.length]));
            assertEquals(0, in.read(new char[chars.length]));
            assertEquals(chars.length, in.read(new char[chars.length]));
        }
    }

    @Test
    public void testReadArrayRange() throws Exception {
        char[] chars = {'a', 'b', 'c', 'd'};
        {
            // normal read at an offset
            ScriptedReader in = new ScriptedReader(chars);
            char[] dest = {'?', '?', '?', '?', '?', '?'};
            assertEquals(2, in.read(dest, 1, 2));
            assertArrayEquals(new char[]{'?', 'a', 'b', '?', '?', '?'}, dest);
            assertEquals(2, in.read(dest, 3, 2));
            assertArrayEquals(new char[]{'?', 'a', 'b', 'c', 'd', '?'}, dest);
            assertEquals(-1, in.read(dest, 0, 1));
        }
        {
            // zero length
            ScriptedReader in = new ScriptedReader(chars);
            assertEquals(0, in.read(new char[4], 0, 0));
        }
        {
            // zero chars
            ScriptedReader in = new ScriptedReader(chars);
            in.nextOp(ScriptedOp.readZero());
            assertEquals(0, in.read(new char[4], 0, 4));
            in.nextOp(ScriptedOp.normal());
            assertEquals(4, in.read(new char[4], 0, 4));
        }
        {
            // end of data
            ScriptedReader in = new ScriptedReader(chars);
            in.nextOp(ScriptedOp.reachEnd());
            assertEquals(-1, in.read(new char[4], 0, 4));
            in.nextOp(ScriptedOp.normal());
            assertEquals(4, in.read(new char[4], 0, 4));
        }
        {
            // exception
            ScriptedReader in = new ScriptedReader(chars);
            in.nextOp(ScriptedOp.ioException());
            assertThrows(IOException.class, () -> in.read(new char[4], 0, 4));
            in.nextOp(ScriptedOp.normal());
            assertEquals(4, in.read(new char[4], 0, 4));
        }
    }

    @Test
    public void testSkip() throws Exception {
        char[] chars = {'a', 'b', 'c', 'd', 'e', 'f'};
        {
            // normal skip until the end
            ScriptedReader in = new ScriptedReader(chars);
            assertEquals(0, in.skip(0));
            assertEquals(0, in.skip(-1));
            assertEquals(6, in.skip(6));
            assertEquals(-1, in.read());
        }
        {
            // zero chars
            ScriptedReader in = new ScriptedReader(chars);
            in.nextOp(ScriptedOp.readZero());
            assertEquals(0, in.skip(2));
            in.nextOp(ScriptedOp.normal());
            assertEquals(2, in.skip(2));
        }
        {
            // end of data
            ScriptedReader in = new ScriptedReader(chars);
            in.nextOp(ScriptedOp.reachEnd());
            assertEquals(0, in.skip(2));
            in.nextOp(ScriptedOp.normal());
            assertEquals(2, in.skip(2));
        }
        {
            // exception
            ScriptedReader in = new ScriptedReader(chars);
            in.nextOp(ScriptedOp.ioException());
            assertThrows(IOException.class, () -> in.skip(2));
            in.nextOp(ScriptedOp.normal());
            assertEquals(2, in.skip(2));
        }
        {
            // the behavior expires after the given number of operations
            ScriptedReader in = new ScriptedReader(chars);
            in.nextOp(ScriptedOp.readZero(), 2);
            assertEquals(0, in.skip(1));
            assertEquals(0, in.skip(1));
            assertEquals(1, in.skip(1));
        }
    }

    @Test
    public void testReady() throws Exception {
        {
            // exact ready
            ScriptedReader in = new ScriptedReader(new char[]{'a', 'b'});
            assertTrue(in.ready());
            in.read();
            assertTrue(in.ready());
            in.read();
            assertFalse(in.ready());
        }
        {
            // configured value
            ScriptedReader in = new ScriptedReader(new char[]{'a'});
            in.nextOp(ScriptedOp.ready(false));
            assertFalse(in.ready());
            in.nextOp(ScriptedOp.normal());
            assertTrue(in.ready());
            in.nextOp(ScriptedOp.ready(true));
            assertTrue(in.ready());
            in.nextOp(ScriptedOp.normal());
            assertTrue(in.ready());
        }
        {
            // the behavior expires after the given number of operations
            ScriptedReader in = new ScriptedReader(new char[]{'a'});
            in.nextOp(ScriptedOp.ready(false), 2);
            assertFalse(in.ready());
            assertFalse(in.ready());
            assertTrue(in.ready());
        }
        {
            // exception
            ScriptedReader in = new ScriptedReader(new char[]{'a'});
            in.nextOp(ScriptedOp.ioException());
            assertThrows(IOException.class, in::ready);
            in.nextOp(ScriptedOp.normal());
            assertTrue(in.ready());
        }
    }

    @Test
    public void testMarkSupported() {
        ScriptedReader in = new ScriptedReader(new char[0]);
        assertTrue(in.markSupported());

        in.nextOp(ScriptedOp.markSupported(false));
        assertFalse(in.markSupported());
        in.nextOp(ScriptedOp.normal());
        assertTrue(in.markSupported());

        in.nextOp(ScriptedOp.markSupported(true));
        assertTrue(in.markSupported());
        in.nextOp(ScriptedOp.normal());
        assertTrue(in.markSupported());

        // the throwing behavior does not affect this operation
        in.nextOp(ScriptedOp.ioException(), ScriptedOp.ALWAYS);
        assertTrue(in.markSupported());
        in.nextOp(ScriptedOp.normal());
        assertTrue(in.markSupported());
    }

    @Test
    public void testMark() throws Exception {
        {
            // normal mark and reset
            ScriptedReader in = new ScriptedReader(new char[]{'a', 'b', 'c'});
            in.mark(3);
            assertEquals('a', in.read());
            in.reset();
            assertEquals('a', in.read());
        }
        {
            // exception
            ScriptedReader in = new ScriptedReader(new char[]{'a', 'b', 'c'});
            in.nextOp(ScriptedOp.ioException());
            assertThrows(IOException.class, () -> in.mark(3));
            in.nextOp(ScriptedOp.normal());
            in.mark(3);
            assertEquals('a', in.read());
        }
    }

    @Test
    public void testReset() throws Exception {
        char[] chars = {'a', 'b', 'c'};
        {
            // marked reset
            ScriptedReader in = new ScriptedReader(chars);
            in.mark(chars.length);
            assertEquals('a', in.read());
            in.reset();
            assertEquals('a', in.read());
        }
        {
            // reset stays valid until a new mark or the read limit is exceeded
            ScriptedReader in = new ScriptedReader(chars)
                .nextOp(ScriptedOp.resetWithoutMarkThrows(), ScriptedOp.ALWAYS);
            in.mark(chars.length);
            assertEquals('a', in.read());
            in.reset();
            in.reset();
            assertEquals('a', in.read());
        }
        {
            // reset without mark does not throw by default
            ScriptedReader in = new ScriptedReader(chars);
            in.reset();
            assertEquals('a', in.read());
        }
        {
            // reset without mark throws
            ScriptedReader in = new ScriptedReader(chars)
                .nextOp(ScriptedOp.resetWithoutMarkThrows(), ScriptedOp.ALWAYS);
            assertThrows(IOException.class, in::reset);
            in.mark(chars.length);
            assertEquals('a', in.read());
            in.reset();
            assertEquals('a', in.read());
            in.nextOp(ScriptedOp.normal());
            in.reset();
            assertEquals('a', in.read());
        }
        {
            // exception
            ScriptedReader in = new ScriptedReader(chars);
            in.nextOp(ScriptedOp.ioException());
            assertThrows(IOException.class, in::reset);
            in.nextOp(ScriptedOp.normal());
            in.reset();
            assertEquals('a', in.read());
        }
    }

    @Test
    public void testClose() throws Exception {
        char[] chars = {'a', 'b', 'c'};
        {
            // closing twice is allowed
            ScriptedReader in = new ScriptedReader(chars);
            in.close();
            in.close();
        }
        {
            // closeable
            ScriptedReader in = new ScriptedReader(chars).nextOp(ScriptedOp.closeable());
            in.close();
            assertThrows(IOException.class, in::read);
            assertThrows(IOException.class, () -> in.read(new char[1]));
            assertThrows(IOException.class, () -> in.skip(1));
            assertThrows(IOException.class, in::ready);
            assertThrows(IOException.class, in::reset);
        }
        {
            // exception
            ScriptedReader in = new ScriptedReader(chars);
            in.nextOp(ScriptedOp.ioException());
            assertThrows(IOException.class, in::close);
            in.nextOp(ScriptedOp.normal());
            in.close();
        }
    }
    @Test
    public void testMaxReadSize() throws Exception {
        char[] chars = {'a', 'b', 'c'};
        {
            ScriptedReader reader = new ScriptedReader(chars);
            assertEquals(3, reader.read(new char[3]));
        }
        {
            ScriptedReader reader = new ScriptedReader(chars).maxReadSize(1);
            assertEquals(1, reader.read(new char[3]));
            assertEquals(1, reader.read(new char[3]));
            assertEquals(1, reader.read(new char[3]));
            assertEquals(-1, reader.read(new char[3]));
        }
        {
            ScriptedReader reader = new ScriptedReader(chars).maxReadSize(2);
            assertEquals(2, reader.read(new char[3]));
            assertEquals(1, reader.read(new char[3]));
        }
        {
            assertThrows(IllegalArgumentException.class, () -> new ScriptedReader(chars).maxReadSize(0));
            assertThrows(IllegalArgumentException.class, () -> new ScriptedReader(chars).maxReadSize(-1));
        }
    }

}
