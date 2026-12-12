package tests.internal.test.io.scripted;

import internal.test.io.IOTestingException;
import internal.test.io.scripted.ScriptedInputStream;
import internal.test.io.scripted.ScriptedOp;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class ScriptedInputStreamTest {

    @Test
    public void testRead() throws Exception {
        byte[] bytes = {1, 2, 3};
        {
            // normal read until the end
            ScriptedInputStream in = new ScriptedInputStream(bytes);
            assertEquals(1, in.read());
            assertEquals(2, in.read());
            assertEquals(3, in.read());
            assertEquals(-1, in.read());
        }
        {
            // zero-byte read returns -1 for the single-byte method
            ScriptedInputStream in = new ScriptedInputStream(bytes);
            in.nextOp(ScriptedOp.readZero());
            assertEquals(-1, in.read());
            in.nextOp(ScriptedOp.normal());
            assertEquals(1, in.read());
        }
        {
            // end of data
            ScriptedInputStream in = new ScriptedInputStream(bytes);
            in.nextOp(ScriptedOp.reachEnd());
            assertEquals(-1, in.read());
            in.nextOp(ScriptedOp.normal());
            assertEquals(1, in.read());
        }
        {
            // exception
            ScriptedInputStream in = new ScriptedInputStream(bytes);
            in.nextOp(ScriptedOp.ioException());
            assertThrows(IOException.class, in::read);
            in.nextOp(ScriptedOp.normal());
            assertEquals(1, in.read());
        }
        {
            // the behavior expires after the given number of operations
            ScriptedInputStream in = new ScriptedInputStream(bytes);
            in.nextOp(ScriptedOp.readZero(), 2);
            assertEquals(-1, in.read());
            assertEquals(-1, in.read());
            assertEquals(1, in.read());
        }
        {
            // normal clears the armed behaviors
            ScriptedInputStream in = new ScriptedInputStream(bytes);
            in.nextOp(ScriptedOp.ioException(), ScriptedOp.ALWAYS);
            in.nextOp(ScriptedOp.normal());
            assertEquals(1, in.read());
        }
        {
            // the most recently armed behavior wins, and behaviors of other operations are skipped
            ScriptedInputStream in = new ScriptedInputStream(bytes);
            in.nextOp(ScriptedOp.readZero(), ScriptedOp.ALWAYS);
            in.nextOp(ScriptedOp.closeable());
            assertEquals(0, in.read(new byte[bytes.length]));
            in.nextOp(ScriptedOp.normal());
            assertEquals(bytes.length, in.read(new byte[bytes.length]));
        }
        {
            // behaviors of other operations are not applied
            ScriptedInputStream in = new ScriptedInputStream(bytes);
            in.nextOp(ScriptedOp.markSupported(false), ScriptedOp.ALWAYS);
            in.nextOp(ScriptedOp.available(0), ScriptedOp.ALWAYS);
            assertEquals(1, in.read());
            in.nextOp(ScriptedOp.normal());
            assertEquals(2, in.read());
        }
        {
            // invalid number of operations
            ScriptedInputStream in = new ScriptedInputStream(bytes);
            assertThrows(IllegalArgumentException.class, () -> in.nextOp(ScriptedOp.readZero(), 0));
            assertThrows(IllegalArgumentException.class, () -> in.nextOp(ScriptedOp.readZero(), -1));
        }
    }

    @Test
    public void testReadArray() throws Exception {
        byte[] bytes = {1, 2, 3};
        {
            // normal read until the end
            ScriptedInputStream in = new ScriptedInputStream(bytes);
            byte[] dest = new byte[bytes.length];
            assertEquals(bytes.length, in.read(dest));
            assertArrayEquals(bytes, dest);
            assertEquals(-1, in.read(dest));
        }
        {
            // zero bytes
            ScriptedInputStream in = new ScriptedInputStream(bytes);
            in.nextOp(ScriptedOp.readZero());
            assertEquals(0, in.read(new byte[bytes.length]));
            in.nextOp(ScriptedOp.normal());
            assertEquals(bytes.length, in.read(new byte[bytes.length]));
        }
        {
            // end of data
            ScriptedInputStream in = new ScriptedInputStream(bytes);
            in.nextOp(ScriptedOp.reachEnd());
            assertEquals(-1, in.read(new byte[bytes.length]));
            in.nextOp(ScriptedOp.normal());
            assertEquals(bytes.length, in.read(new byte[bytes.length]));
        }
        {
            // exception
            ScriptedInputStream in = new ScriptedInputStream(bytes);
            in.nextOp(ScriptedOp.ioException());
            assertThrows(IOException.class, () -> in.read(new byte[bytes.length]));
            in.nextOp(ScriptedOp.normal());
            assertEquals(bytes.length, in.read(new byte[bytes.length]));
        }
        {
            // the behavior expires after the given number of operations
            ScriptedInputStream in = new ScriptedInputStream(bytes);
            in.nextOp(ScriptedOp.readZero(), 2);
            assertEquals(0, in.read(new byte[bytes.length]));
            assertEquals(0, in.read(new byte[bytes.length]));
            assertEquals(bytes.length, in.read(new byte[bytes.length]));
        }
    }

    @Test
    public void testReadArrayRange() throws Exception {
        byte[] bytes = {1, 2, 3, 4};
        {
            // normal read at an offset
            ScriptedInputStream in = new ScriptedInputStream(bytes);
            byte[] dest = {9, 9, 9, 9, 9, 9};
            assertEquals(2, in.read(dest, 1, 2));
            assertArrayEquals(new byte[]{9, 1, 2, 9, 9, 9}, dest);
            assertEquals(2, in.read(dest, 3, 2));
            assertArrayEquals(new byte[]{9, 1, 2, 3, 4, 9}, dest);
            assertEquals(-1, in.read(dest, 0, 1));
        }
        {
            // zero length
            ScriptedInputStream in = new ScriptedInputStream(bytes);
            assertEquals(0, in.read(new byte[4], 0, 0));
        }
        {
            // zero bytes
            ScriptedInputStream in = new ScriptedInputStream(bytes);
            in.nextOp(ScriptedOp.readZero());
            assertEquals(0, in.read(new byte[4], 0, 4));
            in.nextOp(ScriptedOp.normal());
            assertEquals(4, in.read(new byte[4], 0, 4));
        }
        {
            // end of data
            ScriptedInputStream in = new ScriptedInputStream(bytes);
            in.nextOp(ScriptedOp.reachEnd());
            assertEquals(-1, in.read(new byte[4], 0, 4));
            in.nextOp(ScriptedOp.normal());
            assertEquals(4, in.read(new byte[4], 0, 4));
        }
        {
            // exception
            ScriptedInputStream in = new ScriptedInputStream(bytes);
            in.nextOp(ScriptedOp.ioException());
            assertThrows(IOException.class, () -> in.read(new byte[4], 0, 4));
            in.nextOp(ScriptedOp.normal());
            assertEquals(4, in.read(new byte[4], 0, 4));
        }
    }

    @Test
    public void testSkip() throws Exception {
        byte[] bytes = {1, 2, 3, 4, 5, 6};
        {
            // normal skip until the end
            ScriptedInputStream in = new ScriptedInputStream(bytes);
            assertEquals(0, in.skip(0));
            assertEquals(0, in.skip(-1));
            assertEquals(6, in.skip(6));
            assertEquals(-1, in.read());
        }
        {
            // zero-byte read
            ScriptedInputStream in = new ScriptedInputStream(bytes);
            in.nextOp(ScriptedOp.readZero());
            assertEquals(0, in.skip(2));
            in.nextOp(ScriptedOp.normal());
            assertEquals(2, in.skip(2));
        }
        {
            // end of data
            ScriptedInputStream in = new ScriptedInputStream(bytes);
            in.nextOp(ScriptedOp.reachEnd());
            assertEquals(0, in.skip(2));
            in.nextOp(ScriptedOp.normal());
            assertEquals(2, in.skip(2));
        }
        {
            // exception
            ScriptedInputStream in = new ScriptedInputStream(bytes);
            in.nextOp(ScriptedOp.ioException());
            assertThrows(IOException.class, () -> in.skip(2));
            in.nextOp(ScriptedOp.normal());
            assertEquals(2, in.skip(2));
        }
        {
            // the behavior expires after the given number of operations
            ScriptedInputStream in = new ScriptedInputStream(bytes);
            in.nextOp(ScriptedOp.readZero(), 2);
            assertEquals(0, in.skip(1));
            assertEquals(0, in.skip(1));
            assertEquals(1, in.skip(1));
        }
    }

    @Test
    public void testAvailable() throws Exception {
        byte[] bytes = {1, 2, 3};
        {
            // normal available
            ScriptedInputStream in = new ScriptedInputStream(bytes);
            assertEquals(3, in.available());
            in.read();
            assertEquals(2, in.available());
        }
        {
            // configured value, lasting until replaced
            ScriptedInputStream in = new ScriptedInputStream(bytes);
            in.nextOp(ScriptedOp.available(0), ScriptedOp.ALWAYS);
            assertEquals(0, in.available());
            in.nextOp(ScriptedOp.normal());
            assertEquals(3, in.available());
        }
        {
            // zero-byte read
            ScriptedInputStream in = new ScriptedInputStream(bytes);
            in.nextOp(ScriptedOp.readZero());
            assertEquals(0, in.available());
            in.nextOp(ScriptedOp.normal());
            assertEquals(3, in.available());
        }
        {
            // end of data
            ScriptedInputStream in = new ScriptedInputStream(bytes);
            in.nextOp(ScriptedOp.reachEnd());
            assertEquals(0, in.available());
            in.nextOp(ScriptedOp.normal());
            assertEquals(3, in.available());
        }
        {
            // exception
            ScriptedInputStream in = new ScriptedInputStream(bytes);
            in.nextOp(ScriptedOp.ioException());
            assertThrows(IOException.class, in::available);
            in.nextOp(ScriptedOp.normal());
            assertEquals(3, in.available());
        }
        {
            // the behavior expires after the given number of operations
            ScriptedInputStream in = new ScriptedInputStream(bytes);
            in.nextOp(ScriptedOp.available(1), 2);
            assertEquals(1, in.available());
            assertEquals(1, in.available());
            assertEquals(3, in.available());
        }
    }

    @Test
    public void testMarkSupported() {
        ScriptedInputStream in = new ScriptedInputStream(new byte[0]);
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

        // behaviors of other operations are not applied
        in.nextOp(ScriptedOp.readZero(), ScriptedOp.ALWAYS);
        assertTrue(in.markSupported());
        in.nextOp(ScriptedOp.normal());
        assertTrue(in.markSupported());

        in.nextOp(ScriptedOp.reachEnd(), ScriptedOp.ALWAYS);
        assertTrue(in.markSupported());
        in.nextOp(ScriptedOp.normal());
        assertTrue(in.markSupported());
    }

    @Test
    public void testMark() throws Exception {
        {
            // normal mark and reset
            ScriptedInputStream in = new ScriptedInputStream(new byte[]{1, 2, 3});
            in.mark(3);
            assertEquals(1, in.read());
            in.reset();
            assertEquals(1, in.read());
        }
        {
            // exception
            ScriptedInputStream in = new ScriptedInputStream(new byte[]{1, 2, 3});
            in.nextOp(ScriptedOp.ioException());
            assertThrows(IOTestingException.class, () -> in.mark(3));
            in.nextOp(ScriptedOp.normal());
            in.mark(3);
            assertEquals(1, in.read());
        }
    }

    @Test
    public void testReset() throws Exception {
        byte[] bytes = {1, 2, 3};
        {
            // marked reset
            ScriptedInputStream in = new ScriptedInputStream(bytes);
            in.mark(bytes.length);
            assertEquals(1, in.read());
            in.reset();
            assertEquals(1, in.read());
        }
        {
            // reset stays valid until a new mark or the read limit is exceeded
            ScriptedInputStream in = new ScriptedInputStream(bytes)
                .nextOp(ScriptedOp.resetWithoutMarkThrows(), ScriptedOp.ALWAYS);
            in.mark(bytes.length);
            assertEquals(1, in.read());
            in.reset();
            in.reset();
            assertEquals(1, in.read());
        }
        {
            // reset without mark does not throw by default
            ScriptedInputStream in = new ScriptedInputStream(bytes);
            in.reset();
            assertEquals(1, in.read());
        }
        {
            // reset without mark throws
            ScriptedInputStream in = new ScriptedInputStream(bytes)
                .nextOp(ScriptedOp.resetWithoutMarkThrows(), ScriptedOp.ALWAYS);
            assertThrows(IOException.class, in::reset);
            in.mark(bytes.length);
            assertEquals(1, in.read());
            in.reset();
            assertEquals(1, in.read());
            in.nextOp(ScriptedOp.normal());
            in.reset();
            assertEquals(1, in.read());
        }
        {
            // exception
            ScriptedInputStream in = new ScriptedInputStream(bytes);
            in.nextOp(ScriptedOp.ioException());
            assertThrows(IOException.class, in::reset);
            in.nextOp(ScriptedOp.normal());
            in.reset();
            assertEquals(1, in.read());
        }
    }

    @Test
    public void testClose() throws Exception {
        byte[] bytes = {1, 2, 3};
        {
            // closing twice is allowed
            ScriptedInputStream in = new ScriptedInputStream(bytes);
            in.close();
            in.close();
        }
        {
            // closeable
            ScriptedInputStream in = new ScriptedInputStream(bytes)
                .nextOp(ScriptedOp.closeable());
            in.close();
            assertThrows(IOException.class, in::read);
            assertThrows(IOException.class, () -> in.read(new byte[1]));
            assertThrows(IOException.class, () -> in.skip(1));
            assertThrows(IOException.class, in::available);
            assertThrows(IOException.class, in::reset);
        }
        {
            // exception
            ScriptedInputStream in = new ScriptedInputStream(bytes);
            in.nextOp(ScriptedOp.ioException());
            assertThrows(IOException.class, in::close);
            in.nextOp(ScriptedOp.normal());
            in.close();
        }
    }
    @Test
    public void testMaxReadSize() throws Exception {
        byte[] bytes = {1, 2, 3};
        {
            ScriptedInputStream in = new ScriptedInputStream(bytes);
            assertEquals(3, in.read(new byte[3]));
        }
        {
            ScriptedInputStream in = new ScriptedInputStream(bytes).maxReadSize(1);
            assertEquals(1, in.read(new byte[3]));
            assertEquals(1, in.read(new byte[3]));
            assertEquals(1, in.read(new byte[3]));
            assertEquals(-1, in.read(new byte[3]));
        }
        {
            ScriptedInputStream in = new ScriptedInputStream(bytes).maxReadSize(2);
            assertEquals(2, in.read(new byte[3]));
            assertEquals(1, in.read(new byte[3]));
        }
        {
            assertThrows(IllegalArgumentException.class, () -> new ScriptedInputStream(bytes).maxReadSize(0));
            assertThrows(IllegalArgumentException.class, () -> new ScriptedInputStream(bytes).maxReadSize(-1));
        }
    }

}
