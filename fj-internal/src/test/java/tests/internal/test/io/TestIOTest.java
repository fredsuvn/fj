package tests.internal.test.io;

import internal.test.io.NextOp;
import internal.test.io.TestIOException;
import internal.test.io.TestInputStream;
import internal.test.io.TestOutputStream;
import internal.test.io.TestReader;
import internal.test.io.TestWriter;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.CharArrayReader;
import java.io.IOException;
import java.io.StringReader;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class TestIOTest {

    @Nested
    public class InputStreams {

        @Test
        public void testReadArray() throws Exception {
            byte[] bytes = {1, 2, 3, 4, 5, 6};
            TestInputStream test = new TestInputStream(new ByteArrayInputStream(bytes));
            byte[] dest = new byte[bytes.length];
            assertEquals(bytes.length, test.read(dest));
            assertArrayEquals(bytes, dest);
            assertEquals(-1, test.read(dest));
        }

        @Test
        public void testNextOp() throws Exception {
            byte[] bytes = {1, 2, 3, 4, 5, 6};
            TestInputStream test = new TestInputStream(new ByteArrayInputStream(bytes));

            test.nextOp(NextOp.readZero());
            assertEquals(0, test.read(new byte[bytes.length]));

            test.nextOp(NextOp.reachEnd());
            assertEquals(-1, test.read(new byte[bytes.length]));

            test.nextOp(NextOp.ioException());
            assertThrows(IOException.class, () -> test.read(new byte[bytes.length]));

            assertEquals(bytes[0], test.read());
        }

        @Test
        public void testTimes() throws Exception {
            TestInputStream test = new TestInputStream(new ByteArrayInputStream(new byte[]{1, 2, 3}));
            test.nextOp(NextOp.readZero(), 2);
            assertEquals(0, test.read(new byte[3]));
            assertEquals(0, test.read(new byte[3]));
            assertEquals(1, test.read());
        }

        @Test
        public void testTimesMustBePositive() {
            TestInputStream test = new TestInputStream(new ByteArrayInputStream(new byte[0]));
            assertThrows(IllegalArgumentException.class, () -> test.nextOp(NextOp.readZero(), 0));
            assertThrows(IllegalArgumentException.class, () -> test.nextOp(NextOp.readZero(), -1));
        }

        @Test
        public void testNormalClears() throws Exception {
            TestInputStream test = new TestInputStream(new ByteArrayInputStream(new byte[]{1, 2, 3}));
            test.nextOp(NextOp.ioException(), NextOp.ALWAYS);
            test.nextOp(NextOp.normal());
            assertEquals(1, test.read());
        }

        @Test
        public void testSkip() throws Exception {
            TestInputStream test = new TestInputStream(new ByteArrayInputStream(new byte[]{1, 2, 3, 4, 5, 6}));
            assertEquals(6, test.skip(6));

            test.nextOp(NextOp.readZero());
            assertEquals(0, test.skip(6));

            test.nextOp(NextOp.reachEnd());
            assertEquals(0, test.skip(6));

            test.nextOp(NextOp.ioException());
            assertThrows(IOException.class, () -> test.skip(6));
        }

        @Test
        public void testAvailable() throws Exception {
            TestInputStream test = new TestInputStream(new ByteArrayInputStream(new byte[]{1, 2, 3, 4, 5, 6}));
            assertEquals(6, test.available());

            test.nextOp(NextOp.available(0), NextOp.ALWAYS);
            assertEquals(0, test.available());

            test.nextOp(NextOp.normal());
            assertEquals(6, test.available());

            test.nextOp(NextOp.reachEnd());
            assertEquals(0, test.available());

            test.nextOp(NextOp.ioException());
            assertThrows(IOException.class, test::available);
        }

        @Test
        public void testCloseable() throws Exception {
            TestInputStream test = new TestInputStream(new ByteArrayInputStream(new byte[]{1, 2, 3}))
                .nextOp(NextOp.closeable());
            test.close();
            test.close();
            assertThrows(IOException.class, test::read);
            assertThrows(IOException.class, () -> test.read(new byte[1]));
            assertThrows(IOException.class, () -> test.skip(1));
            assertThrows(IOException.class, test::available);
            assertThrows(IOException.class, test::reset);
        }

        @Test
        public void testResetWithoutMark() throws Exception {
            TestInputStream test = new TestInputStream(new ByteArrayInputStream(new byte[]{1, 2, 3}))
                .nextOp(NextOp.resetWithoutMarkThrows(), NextOp.ALWAYS);
            assertThrows(IOException.class, test::reset);

            test.mark(3);
            assertEquals(1, test.read());
            test.reset();
            assertEquals(1, test.read());
        }

        @Test
        public void testMarkSupported() {
            TestInputStream test = new TestInputStream(new ByteArrayInputStream(new byte[0]));
            test.nextOp(NextOp.markSupported(false));
            assertFalse(test.markSupported());

            test.nextOp(NextOp.markSupported(true));
            assertTrue(test.markSupported());
        }

        @Test
        public void testMarkThrows() {
            TestInputStream test = new TestInputStream(new ByteArrayInputStream(new byte[0]));
            test.nextOp(NextOp.ioException());
            assertThrows(TestIOException.class, () -> test.mark(0));
        }

        @Test
        public void testPrecedence() throws Exception {
            TestInputStream test = new TestInputStream(new ByteArrayInputStream(new byte[]{1}));
            test.nextOp(NextOp.readZero(), NextOp.ALWAYS);
            test.nextOp(NextOp.ioException());
            assertThrows(IOException.class, () -> test.read(new byte[1]));
            assertEquals(0, test.read(new byte[1]));
        }

        @Test
        public void testMarkSupportedNotAffectedByThrowing() throws Exception {
            TestInputStream test = new TestInputStream(new ByteArrayInputStream(new byte[1]));
            test.nextOp(NextOp.ioException(), NextOp.ALWAYS);
            assertTrue(test.markSupported());
            assertThrows(IOException.class, () -> test.read(new byte[1]));
        }
    }

    @Nested
    public class Readers {

        @Test
        public void testReadArray() throws Exception {
            char[] chars = {'a', 'b', 'c', 'd', 'e', 'f'};
            TestReader test = new TestReader(new CharArrayReader(chars));
            char[] dest = new char[chars.length];
            assertEquals(chars.length, test.read(dest));
            assertArrayEquals(chars, dest);
            assertEquals(-1, test.read(dest));
        }

        @Test
        public void testNextOp() throws Exception {
            char[] chars = {'a', 'b', 'c', 'd', 'e', 'f'};
            TestReader test = new TestReader(new CharArrayReader(chars));

            test.nextOp(NextOp.readZero());
            assertEquals(0, test.read(new char[chars.length]));

            test.nextOp(NextOp.reachEnd());
            assertEquals(-1, test.read(new char[chars.length]));

            test.nextOp(NextOp.ioException());
            assertThrows(IOException.class, () -> test.read(new char[chars.length]));

            assertEquals(chars[0], test.read());
        }

        @Test
        public void testTimes() throws Exception {
            TestReader test = new TestReader(new CharArrayReader(new char[]{'a', 'b', 'c'}));
            test.nextOp(NextOp.readZero(), 2);
            assertEquals(0, test.read(new char[3]));
            assertEquals(0, test.read(new char[3]));
            assertEquals('a', test.read());
        }

        @Test
        public void testTimesMustBePositive() {
            TestReader test = new TestReader(new CharArrayReader(new char[0]));
            assertThrows(IllegalArgumentException.class, () -> test.nextOp(NextOp.readZero(), 0));
            assertThrows(IllegalArgumentException.class, () -> test.nextOp(NextOp.readZero(), -1));
        }

        @Test
        public void testNormalClears() throws Exception {
            TestReader test = new TestReader(new CharArrayReader(new char[]{'a', 'b', 'c'}));
            test.nextOp(NextOp.ioException(), NextOp.ALWAYS);
            test.nextOp(NextOp.normal());
            assertEquals('a', test.read());
        }

        @Test
        public void testSkip() throws Exception {
            TestReader test = new TestReader(new CharArrayReader(new char[]{'a', 'b', 'c', 'd', 'e', 'f'}));
            assertEquals(6, test.skip(6));

            test.nextOp(NextOp.readZero());
            assertEquals(0, test.skip(6));

            test.nextOp(NextOp.reachEnd());
            assertEquals(0, test.skip(6));

            test.nextOp(NextOp.ioException());
            assertThrows(IOException.class, () -> test.skip(6));
        }

        @Test
        public void testReady() throws Exception {
            TestReader test = new TestReader(new CharArrayReader(new char[]{'a', 'b'}));
            assertTrue(test.ready());
            test.read();
            assertTrue(test.ready());
            test.read();
            assertFalse(test.ready());

            test.nextOp(NextOp.ready(true));
            assertTrue(test.ready());
        }

        @Test
        public void testReadyDelegates() throws Exception {
            TestReader test = new TestReader(new StringReader("a"));
            assertTrue(test.ready());

            test.nextOp(NextOp.ready(false));
            assertFalse(test.ready());
        }

        @Test
        public void testCloseable() throws Exception {
            TestReader test = new TestReader(new CharArrayReader(new char[]{'a', 'b', 'c'}))
                .nextOp(NextOp.closeable());
            test.close();
            test.close();
            assertThrows(IOException.class, test::read);
            assertThrows(IOException.class, () -> test.read(new char[1]));
            assertThrows(IOException.class, () -> test.skip(1));
            assertThrows(IOException.class, test::ready);
            assertThrows(IOException.class, test::reset);
        }

        @Test
        public void testResetWithoutMark() throws Exception {
            TestReader test = new TestReader(new CharArrayReader(new char[]{'a', 'b', 'c'}))
                .nextOp(NextOp.resetWithoutMarkThrows(), NextOp.ALWAYS);
            assertThrows(IOException.class, test::reset);

            test.mark(3);
            assertEquals('a', test.read());
            test.reset();
            assertEquals('a', test.read());
        }

        @Test
        public void testMarkSupported() {
            TestReader test = new TestReader(new CharArrayReader(new char[0]));
            test.nextOp(NextOp.markSupported(false));
            assertFalse(test.markSupported());

            test.nextOp(NextOp.markSupported(true));
            assertTrue(test.markSupported());
        }

        @Test
        public void testMarkThrows() {
            TestReader test = new TestReader(new CharArrayReader(new char[0]));
            test.nextOp(NextOp.ioException());
            assertThrows(IOException.class, () -> test.mark(0));
        }
    }

    @Nested
    public class OutputStreams {

        @Test
        public void testToByteArray() throws Exception {
            TestOutputStream out = new TestOutputStream();
            out.write(1);
            out.write(new byte[]{2, 3}, 0, 2);
            out.flush();
            assertArrayEquals(new byte[]{1, 2, 3}, out.toByteArray());
        }

        @Test
        public void testCloseable() throws Exception {
            TestOutputStream out = new TestOutputStream().nextOp(NextOp.closeable());
            out.close();
            out.close();
            assertThrows(IOException.class, () -> out.write(1));
            assertThrows(IOException.class, () -> out.write(new byte[1], 0, 1));
            assertThrows(IOException.class, out::flush);
        }

        @Test
        public void testThrowing() {
            TestOutputStream out = new TestOutputStream().nextOp(NextOp.ioException(), NextOp.ALWAYS);
            assertThrows(IOException.class, () -> out.write(1));
            assertThrows(IOException.class, () -> out.write(new byte[1], 0, 1));
            assertThrows(IOException.class, out::flush);
            assertThrows(IOException.class, out::close);
            assertArrayEquals(new byte[0], out.toByteArray());
        }
    }

    @Nested
    public class Writers {

        @Test
        public void testToString() throws Exception {
            TestWriter out = new TestWriter();
            out.write('a');
            out.write(new char[]{'b', 'c'}, 0, 2);
            out.write("de", 0, 2);
            out.flush();
            assertEquals("abcde", out.toString());
        }

        @Test
        public void testCloseable() throws Exception {
            TestWriter out = new TestWriter().nextOp(NextOp.closeable());
            out.close();
            out.close();
            assertThrows(IOException.class, () -> out.write(1));
            assertThrows(IOException.class, () -> out.write(new char[1], 0, 1));
            assertThrows(IOException.class, () -> out.write("x", 0, 1));
            assertThrows(IOException.class, out::flush);
        }

        @Test
        public void testThrowing() {
            TestWriter out = new TestWriter().nextOp(NextOp.ioException(), NextOp.ALWAYS);
            assertThrows(IOException.class, () -> out.write(1));
            assertThrows(IOException.class, () -> out.write(new char[1], 0, 1));
            assertThrows(IOException.class, () -> out.write("x", 0, 1));
            assertThrows(IOException.class, out::flush);
            assertThrows(IOException.class, out::close);
            assertEquals("", out.toString());
        }
    }
}
