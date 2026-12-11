package tests.internal.test.io.scripted;

import internal.test.io.scripted.ScriptedOp;
import internal.test.io.scripted.ScriptedOutputStream;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class ScriptedOutputStreamTest {

    @Test
    public void testWrite() throws Exception {
        {
            // normal writes
            ScriptedOutputStream out = new ScriptedOutputStream();
            out.write(1);
            out.write(new byte[]{2, 3});
            out.write(new byte[]{4, 5, 6}, 1, 2);
            assertArrayEquals(new byte[]{1, 2, 3, 5, 6}, out.toByteArray());
        }
        {
            // exception
            ScriptedOutputStream out = new ScriptedOutputStream().nextOp(ScriptedOp.ioException(), ScriptedOp.ALWAYS);
            assertThrows(IOException.class, () -> out.write(1));
            assertThrows(IOException.class, () -> out.write(new byte[1]));
            assertThrows(IOException.class, () -> out.write(new byte[1], 0, 1));
            assertArrayEquals(new byte[0], out.toByteArray());
            out.nextOp(ScriptedOp.normal());
            out.write(1);
            assertArrayEquals(new byte[]{1}, out.toByteArray());
        }
        {
            // the behavior expires after the given number of operations
            ScriptedOutputStream out = new ScriptedOutputStream().nextOp(ScriptedOp.ioException(), 2);
            assertThrows(IOException.class, () -> out.write(1));
            assertThrows(IOException.class, () -> out.write(new byte[1]));
            out.write(7);
            assertArrayEquals(new byte[]{7}, out.toByteArray());
        }
        {
            // closeable
            ScriptedOutputStream out = new ScriptedOutputStream().nextOp(ScriptedOp.closeable());
            out.close();
            assertThrows(IOException.class, () -> out.write(1));
            assertThrows(IOException.class, () -> out.write(new byte[1], 0, 1));
        }
        {
            // invalid number of operations
            ScriptedOutputStream out = new ScriptedOutputStream();
            assertThrows(IllegalArgumentException.class, () -> out.nextOp(ScriptedOp.ioException(), 0));
        }
    }

    @Test
    public void testToByteArray() throws Exception {
        ScriptedOutputStream out = new ScriptedOutputStream();
        assertArrayEquals(new byte[0], out.toByteArray());

        out.write(1);
        out.write(2);
        byte[] content = out.toByteArray();
        assertArrayEquals(new byte[]{1, 2}, content);

        // the returned array is a copy
        content[0] = 9;
        assertArrayEquals(new byte[]{1, 2}, out.toByteArray());
    }

    @Test
    public void testFlush() throws Exception {
        {
            // normal flush
            ScriptedOutputStream out = new ScriptedOutputStream();
            out.write(1);
            out.flush();
            assertArrayEquals(new byte[]{1}, out.toByteArray());
        }
        {
            // exception
            ScriptedOutputStream out = new ScriptedOutputStream().nextOp(ScriptedOp.ioException(), ScriptedOp.ALWAYS);
            assertThrows(IOException.class, out::flush);
            out.nextOp(ScriptedOp.normal());
            out.flush();
        }
        {
            // the behavior expires after the given number of operations
            ScriptedOutputStream out = new ScriptedOutputStream().nextOp(ScriptedOp.ioException(), 2);
            assertThrows(IOException.class, out::flush);
            assertThrows(IOException.class, out::flush);
            out.flush();
        }
        {
            // closeable
            ScriptedOutputStream out = new ScriptedOutputStream().nextOp(ScriptedOp.closeable());
            out.close();
            assertThrows(IOException.class, out::flush);
        }
    }

    @Test
    public void testClose() throws Exception {
        {
            // closing twice is allowed
            ScriptedOutputStream out = new ScriptedOutputStream();
            out.close();
            out.close();
        }
        {
            // closeable
            ScriptedOutputStream out = new ScriptedOutputStream().nextOp(ScriptedOp.closeable());
            out.close();
            assertThrows(IOException.class, () -> out.write(1));
        }
        {
            // exception
            ScriptedOutputStream out = new ScriptedOutputStream();
            out.nextOp(ScriptedOp.ioException());
            assertThrows(IOException.class, out::close);
            out.nextOp(ScriptedOp.normal());
            out.close();
        }
    }
}
