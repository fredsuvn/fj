package tests.internal.test.io.scripted;

import internal.test.io.scripted.ScriptedOp;
import internal.test.io.scripted.ScriptedWriter;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class ScriptedWriterTest {

    @Test
    public void testWrite() throws Exception {
        {
            // normal writes
            ScriptedWriter out = new ScriptedWriter();
            out.write('a');
            out.write(new char[]{'b', 'c'});
            out.write(new char[]{'d', 'e', 'f'}, 1, 2);
            out.write("gh");
            out.write("ijk", 1, 2);
            assertEquals("abcefghjk", out.toString());
        }
        {
            // exception
            ScriptedWriter out = new ScriptedWriter().nextOp(ScriptedOp.ioException(), ScriptedOp.ALWAYS);
            assertThrows(IOException.class, () -> out.write(1));
            assertThrows(IOException.class, () -> out.write(new char[1]));
            assertThrows(IOException.class, () -> out.write(new char[1], 0, 1));
            assertThrows(IOException.class, () -> out.write("x"));
            assertThrows(IOException.class, () -> out.write("x", 0, 1));
            assertEquals("", out.toString());
            out.nextOp(ScriptedOp.normal());
            out.write('x');
            assertEquals("x", out.toString());
        }
        {
            // the behavior expires after the given number of operations
            ScriptedWriter out = new ScriptedWriter().nextOp(ScriptedOp.ioException(), 2);
            assertThrows(IOException.class, () -> out.write(1));
            assertThrows(IOException.class, () -> out.write(new char[1]));
            out.write('x');
            assertEquals("x", out.toString());
        }
        {
            // closeable
            ScriptedWriter out = new ScriptedWriter().nextOp(ScriptedOp.closeable());
            out.close();
            assertThrows(IOException.class, () -> out.write(1));
            assertThrows(IOException.class, () -> out.write("x", 0, 1));
        }
        {
            // invalid number of operations
            ScriptedWriter out = new ScriptedWriter();
            assertThrows(IllegalArgumentException.class, () -> out.nextOp(ScriptedOp.ioException(), 0));
        }
    }

    @Test
    public void testToString() throws Exception {
        ScriptedWriter out = new ScriptedWriter();
        assertEquals("", out.toString());

        out.write('a');
        out.write("bc");
        assertEquals("abc", out.toString());
    }

    @Test
    public void testFlush() throws Exception {
        {
            // normal flush
            ScriptedWriter out = new ScriptedWriter();
            out.write('a');
            out.flush();
            assertEquals("a", out.toString());
        }
        {
            // exception
            ScriptedWriter out = new ScriptedWriter().nextOp(ScriptedOp.ioException(), ScriptedOp.ALWAYS);
            assertThrows(IOException.class, out::flush);
            out.nextOp(ScriptedOp.normal());
            out.flush();
        }
        {
            // the behavior expires after the given number of operations
            ScriptedWriter out = new ScriptedWriter().nextOp(ScriptedOp.ioException(), 2);
            assertThrows(IOException.class, out::flush);
            assertThrows(IOException.class, out::flush);
            out.flush();
        }
        {
            // closeable
            ScriptedWriter out = new ScriptedWriter().nextOp(ScriptedOp.closeable());
            out.close();
            assertThrows(IOException.class, out::flush);
        }
    }

    @Test
    public void testClose() throws Exception {
        {
            // closing twice is allowed
            ScriptedWriter out = new ScriptedWriter();
            out.close();
            out.close();
        }
        {
            // closeable
            ScriptedWriter out = new ScriptedWriter().nextOp(ScriptedOp.closeable());
            out.close();
            assertThrows(IOException.class, () -> out.write(1));
        }
        {
            // exception
            ScriptedWriter out = new ScriptedWriter();
            out.nextOp(ScriptedOp.ioException());
            assertThrows(IOException.class, out::close);
            out.nextOp(ScriptedOp.normal());
            out.close();
        }
    }
}
