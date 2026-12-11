package tests.internal.test;

import internal.test.FjTester;
import internal.test.exception.FjTestException;
import internal.test.io.IOTestingException;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.channels.FileChannel;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.function.IntFunction;

import static internal.test.FjTester.copyBuffer;
import static internal.test.FjTester.copyBytes;
import static internal.test.FjTester.copyChars;
import static internal.test.FjTester.copyDirect;
import static internal.test.FjTester.copyHeap;
import static internal.test.FjTester.copyPadding;
import static internal.test.FjTester.invokeEquals;
import static internal.test.FjTester.invokeThrows;
import static internal.test.FjTester.mock;
import static internal.test.FjTester.newFile;
import static internal.test.FjTester.print;
import static internal.test.FjTester.printFor;
import static internal.test.FjTester.println;
import static internal.test.FjTester.randomBytes;
import static internal.test.FjTester.randomChars;
import static internal.test.FjTester.setTesterPrinter;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class FjTesterTest {

    @Test
    public void testThrows() throws Exception {
        Method throwError = Tt.class.getDeclaredMethod("throwError");
        assertEquals(FjTestException.class, invokeThrows(FjTestException.class, throwError, null).getClass());
        Method string = Tt.class.getDeclaredMethod("string");
        assertEquals(FjTester.NoThrows.class, invokeThrows(FjTester.NoThrows.class, string, null).getClass());
    }

    @Test
    public void testEquals() throws Exception {
        Method string = Tt.class.getDeclaredMethod("string");
        invokeEquals("123", string, null);
    }

    @Test
    public void testInvokeEqualsWithException() throws Exception {
        Method throwError = Tt.class.getDeclaredMethod("throwError");
        assertThrows(AssertionError.class, () -> invokeEquals("123", throwError, null));
    }

    @Test
    public void testFile() throws Exception {
        Path path = Paths.get("src", "test", "resources", "test.test");
        path.toFile().delete();
        byte[] data = {'1', '2', '3'};
        newFile(path, data);
        assertThrows(IllegalStateException.class, () -> newFile(path, data));
        try (FileChannel fc = FileChannel.open(path, StandardOpenOption.READ)) {
            ByteBuffer buffer = ByteBuffer.allocate(data.length + 1);
            for (int i = 0; i >= 0; ) {
                i = fc.read(buffer);
            }
            buffer.flip();
            assertArrayEquals(Arrays.copyOf(buffer.array(), data.length), data);
        }
        path.toFile().delete();
    }

    @Test
    public void testCopyByteBuffer() {
        {
            // padding
            byte[] bytes = new byte[1024];
            Arrays.fill(bytes, (byte) 66);
            ByteBuffer bb = copyPadding(bytes);
            assertEquals(10, bb.arrayOffset());
            assertEquals(0, bb.position());
            assertEquals(bb.limit(), bytes.length);
            assertEquals(bb.capacity(), bytes.length);
        }
        {
            // bytes copy
            byte[] bytes = new byte[1024];
            Arrays.fill(bytes, (byte) 66);
            ByteBuffer directBuffer = copyDirect(bytes);
            assertEquals(directBuffer, ByteBuffer.wrap(bytes));
            assertTrue(directBuffer.isDirect());
            ByteBuffer heapBuffer = copyHeap(bytes);
            assertEquals(heapBuffer, ByteBuffer.wrap(bytes));
            assertFalse(heapBuffer.isDirect());
            assertArrayEquals(bytes, copyBytes(ByteBuffer.wrap(bytes)));
        }
        {
            // buffer copy
            byte[] bytes = new byte[1024];
            Arrays.fill(bytes, (byte) 66);
            ByteBuffer buffer = ByteBuffer.wrap(bytes);
            ByteBuffer directBuffer = copyDirect(buffer);
            assertEquals(directBuffer, ByteBuffer.wrap(bytes));
            assertTrue(directBuffer.isDirect());
            ByteBuffer heapBuffer = copyHeap(buffer);
            assertEquals(heapBuffer, ByteBuffer.wrap(bytes));
            assertFalse(heapBuffer.isDirect());
            assertArrayEquals(bytes, copyBytes(ByteBuffer.wrap(bytes)));
        }
        {
            // copy buffer
            byte[] bytes = new byte[1024];
            Arrays.fill(bytes, (byte) 66);
            ByteBuffer copyHeap = copyBuffer(ByteBuffer.wrap(bytes));
            assertFalse(copyHeap.isDirect());
            assertEquals(copyHeap, ByteBuffer.wrap(bytes));
            ByteBuffer copyDirect = copyBuffer(copyDirect(bytes));
            assertTrue(copyDirect.isDirect());
            assertEquals(copyDirect, copyDirect(bytes));
        }
    }

    @Test
    public void testCopyCharBuffer() {
        {
            // padding
            char[] chars = new char[1024];
            Arrays.fill(chars, (char) 66);
            CharBuffer bb = copyPadding(chars);
            assertEquals(10, bb.arrayOffset());
            assertEquals(0, bb.position());
            assertEquals(bb.limit(), chars.length);
            assertEquals(bb.capacity(), chars.length);
        }
        {
            // chars copy
            char[] chars = new char[1024];
            Arrays.fill(chars, (char) 66);
            CharBuffer directBuffer = copyDirect(chars);
            assertEquals(directBuffer, CharBuffer.wrap(chars));
            assertTrue(directBuffer.isDirect());
            CharBuffer heapBuffer = copyHeap(chars);
            assertEquals(heapBuffer, CharBuffer.wrap(chars));
            assertFalse(heapBuffer.isDirect());
            assertArrayEquals(chars, copyChars(CharBuffer.wrap(chars)));
        }
        {
            // buffer copy
            char[] chars = new char[1024];
            Arrays.fill(chars, (char) 66);
            CharBuffer buffer = CharBuffer.wrap(chars);
            CharBuffer directBuffer = copyDirect(buffer);
            assertEquals(directBuffer, CharBuffer.wrap(chars));
            assertTrue(directBuffer.isDirect());
            CharBuffer heapBuffer = copyHeap(buffer);
            assertEquals(heapBuffer, CharBuffer.wrap(chars));
            assertFalse(heapBuffer.isDirect());
            assertArrayEquals(chars, copyChars(CharBuffer.wrap(chars)));
        }
        {
            // copy buffer
            char[] chars = new char[1024];
            Arrays.fill(chars, (char) 66);
            CharBuffer copyHeap = copyBuffer(CharBuffer.wrap(chars));
            assertFalse(copyHeap.isDirect());
            assertEquals(copyHeap, CharBuffer.wrap(chars));
            CharBuffer copyDirect = copyBuffer(copyDirect(chars));
            assertTrue(copyDirect.isDirect());
            assertEquals(copyDirect, copyDirect(chars));
        }
    }

    @Test
    public void testException() {
        RuntimeException cause = new RuntimeException("cause");

        assertNull(new FjTestException().getMessage());
        assertEquals("message", new FjTestException("message").getMessage());
        assertEquals("message", new FjTestException("message", cause).getMessage());
        assertSame(cause, new FjTestException("message", cause).getCause());
        assertSame(cause, new FjTestException(cause).getCause());

        assertNull(new IOTestingException().getMessage());
        assertEquals("message", new IOTestingException("message").getMessage());
        assertEquals("message", new IOTestingException("message", cause).getMessage());
        assertSame(cause, new IOTestingException(cause).getCause());
    }

    private static final class Tt {

        private static void throwError() {
            throw new FjTestException();
        }

        private static String string() {
            return "123";
        }
    }

    @Test
    public void testRandom() {
        testRandom(10, -22, 33);
        testRandom(100, -64, 22);
        testRandom(100, -33, 44);

        assertThrows(IllegalArgumentException.class, () -> randomChars(10, '3', '2'));
    }

    private void testRandom(int size, int from, int to) {
        {
            // byte
            byte[] array = randomBytes(size);
            byte start = (byte) from;
            byte end = (byte) to;
            array = randomBytes(size, start, end);
            for (byte e : array) {
                assertTrue(e >= start && e < end);
            }
        }
        {
            // char
            char[] array = randomChars(size);
            char start = (char) Math.min(Math.abs(from), Math.abs(to));
            char end = (char) Math.max(Math.abs(from), Math.abs(to));
            array = randomChars(size, start, end);
            for (char e : array) {
                assertTrue(e >= start && e < end);
            }
        }
    }

    @Test
    public void testMock() {
        // Test primitive types and wrapper classes
        assertEquals(0, mock(int.class));
        assertEquals(0, mock(Integer.class));
        assertEquals(0L, mock(Long.class));
        assertEquals(0L, mock(long.class));
        assertEquals(0.0f, mock(Float.class));
        assertEquals(0.0f, mock(float.class));
        assertEquals(0.0d, mock(Double.class));
        assertEquals(0.0d, mock(double.class));
        assertEquals((char) 0, mock(char.class));
        assertEquals((char) 0, mock(Character.class));
        assertFalse(mock(boolean.class));
        assertFalse(mock(Boolean.class));
        assertEquals((byte) 0, mock(byte.class));
        assertEquals((byte) 0, mock(Byte.class));
        assertEquals((short) 0, mock(short.class));
        assertEquals((short) 0, mock(Short.class));

        // Test number types
        assertEquals(BigDecimal.ZERO, mock(BigDecimal.class));
        assertEquals(BigInteger.ZERO, mock(BigInteger.class));

        // Test other types
        assertNull(mock(void.class));
        assertInstanceOf(Object.class, mock(Object.class));
        assertInstanceOf(String.class, mock(String.class));

        // Test array types
        assertInstanceOf(int[].class, mock(int[].class));
        assertArrayEquals(new Object[0], mock(Object[].class));

        // Test enum types
        assertInstanceOf(TestEnum.class, mock(TestEnum.class));
        // Test empty enum type
        assertNull(mock(EmptyEnum.class));

        // Test collection types
        assertEquals(Collections.emptyList(), mock(Collection.class));

        // Test functional interfaces
        assertArrayEquals(new Object[0], (Object[]) mock(IntFunction.class).apply(0));

        // Test final classes
        assertNull(mock(C.class));
    }

    public enum TestEnum {
        VALUE1, VALUE2
    }

    public enum EmptyEnum {
    }

    public static final class C {
    }

    @Test
    public void testPrinter() throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        try {
            System.setOut(new PrintStream(out));
            print("hello");
            println(" world");
            System.out.flush();
        } finally {
            System.setOut(originalOut);
        }
        assertEquals("hello world" + System.lineSeparator(), out.toString("UTF-8"));

        out.reset();
        PrintStream printer = new PrintStream(out);
        setTesterPrinter(printer);
        try {
            print("hello");
            println(" world");
            printFor("title", "hello world");
            printer.flush();
        } finally {
            setTesterPrinter(null);
        }
        assertEquals(
            "hello world" + System.lineSeparator() + "title: hello world" + System.lineSeparator(),
            out.toString("UTF-8")
        );
    }
}
