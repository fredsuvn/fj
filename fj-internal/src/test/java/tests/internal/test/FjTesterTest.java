package tests.internal.test;

import internal.test.FjTester;
import static internal.test.FjTester.*;
import internal.test.exception.FjTestException;
import internal.test.io.TestIOException;
import org.junit.jupiter.api.Test;
import java.lang.reflect.Method;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.channels.FileChannel;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.Arrays;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Collection;
import java.util.Collections;
import java.util.function.IntFunction;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

/**
 * Tests for {@link internal.test.FjTester}.
 *
 * @author sunqian
 */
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
        FileChannel fc = FileChannel.open(path, StandardOpenOption.READ);
        ByteBuffer buffer = ByteBuffer.allocate(data.length + 1);
        for (int i = 0; i >= 0; ) {
            i = fc.read(buffer);
        }
        buffer.flip();
        assertArrayEquals(Arrays.copyOf(buffer.array(), data.length), data);
        path.toFile().delete();
    }

    @Test
    public void testMaterialByteBuffer() {
        {
            // padding
            byte[] bytes = new byte[1024];
            Arrays.fill(bytes, (byte) 66);
            ByteBuffer bb = FjTester.copyPadding(bytes);
            assertEquals(10, bb.arrayOffset());
            assertEquals(0, bb.position());
            assertEquals(bb.limit(), bytes.length);
            assertEquals(bb.capacity(), bytes.length);
        }
        {
            // bytes copy
            byte[] bytes = new byte[1024];
            Arrays.fill(bytes, (byte) 66);
            ByteBuffer directBuffer = FjTester.copyDirect(bytes);
            assertEquals(directBuffer, ByteBuffer.wrap(bytes));
            assertTrue(directBuffer.isDirect());
            ByteBuffer heapBuffer = FjTester.copyHeap(bytes);
            assertEquals(heapBuffer, ByteBuffer.wrap(bytes));
            assertFalse(heapBuffer.isDirect());
            assertArrayEquals(bytes, copyBytes(ByteBuffer.wrap(bytes)));
        }
        {
            // buffer copy
            byte[] bytes = new byte[1024];
            Arrays.fill(bytes, (byte) 66);
            ByteBuffer buffer = ByteBuffer.wrap(bytes);
            ByteBuffer directBuffer = FjTester.copyDirect(buffer);
            assertEquals(directBuffer, ByteBuffer.wrap(bytes));
            assertTrue(directBuffer.isDirect());
            ByteBuffer heapBuffer = FjTester.copyHeap(buffer);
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
    public void testMaterialCharBuffer() {
        {
            // padding
            char[] chars = new char[1024];
            Arrays.fill(chars, (char) 66);
            CharBuffer bb = FjTester.copyPadding(chars);
            assertEquals(10, bb.arrayOffset());
            assertEquals(0, bb.position());
            assertEquals(bb.limit(), chars.length);
            assertEquals(bb.capacity(), chars.length);
        }
        {
            // bytes copy
            char[] chars = new char[1024];
            Arrays.fill(chars, (char) 66);
            CharBuffer directBuffer = FjTester.copyDirect(chars);
            assertEquals(directBuffer, CharBuffer.wrap(chars));
            assertTrue(directBuffer.isDirect());
            CharBuffer heapBuffer = FjTester.copyHeap(chars);
            assertEquals(heapBuffer, CharBuffer.wrap(chars));
            assertFalse(heapBuffer.isDirect());
            assertArrayEquals(chars, copyChars(CharBuffer.wrap(chars)));
        }
        {
            // buffer copy
            char[] chars = new char[1024];
            Arrays.fill(chars, (char) 66);
            CharBuffer buffer = CharBuffer.wrap(chars);
            CharBuffer directBuffer = FjTester.copyDirect(buffer);
            assertEquals(directBuffer, CharBuffer.wrap(chars));
            assertTrue(directBuffer.isDirect());
            CharBuffer heapBuffer = FjTester.copyHeap(buffer);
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
        assertThrows(FjTestException.class, () -> {
            throw new FjTestException();
        });
        assertThrows(FjTestException.class, () -> {
            throw new FjTestException("");
        });
        assertThrows(FjTestException.class, () -> {
            throw new FjTestException("", new RuntimeException());
        });
        assertThrows(FjTestException.class, () -> {
            throw new FjTestException(new RuntimeException());
        });
        assertThrows(TestIOException.class, () -> {
            throw new TestIOException();
        });
        assertThrows(TestIOException.class, () -> {
            throw new TestIOException("");
        });
        assertThrows(TestIOException.class, () -> {
            throw new TestIOException("", new RuntimeException());
        });
        assertThrows(TestIOException.class, () -> {
            throw new TestIOException(new RuntimeException());
        });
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
    public void testRandom() throws Exception {
        testRandom(10, -22, 33);
        testRandom(100, -64, 22);
        testRandom(100, -33, 44);

        assertThrows(IllegalArgumentException.class, () -> randomChars(10, '3', '2'));
    }

    private void testRandom(int size, int from, int to) throws Exception {
        {
            // Byte
            byte[] array = randomBytes(size);
            printFor("Random bytes", Arrays.toString(array));
            byte start = (byte) from;
            byte end = (byte) to;
            array = randomBytes(size, start, end);
            for (byte e : array) {
                assertTrue(e >= start && e < end);
            }
            printFor("Random bytes", Arrays.toString(array));
        }
        {
            // Char
            char[] array = randomChars(size);
            printFor("Random chars", Arrays.toString(array));
            char start = (char) Math.min(Math.abs(from), Math.abs(to));
            char end = (char) Math.max(Math.abs(from), Math.abs(to));
            array = randomChars(size, start, end);
            for (char e : array) {
                assertTrue(e >= start && e < end);
            }
            printFor("Random chars", Arrays.toString(array));
        }
    }

    @Test
    public void testMock() throws Exception {
        // Test primitive types and wrapper classes
        assertEquals(0, FjTester.mock(int.class));
        assertEquals(0, FjTester.mock(Integer.class));
        assertEquals(0L, FjTester.mock(Long.class));
        assertEquals(0L, FjTester.mock(long.class));
        assertEquals(0.0f, FjTester.mock(Float.class));
        assertEquals(0.0f, FjTester.mock(float.class));
        assertEquals(0.0d, FjTester.mock(Double.class));
        assertEquals(0.0d, FjTester.mock(double.class));
        assertEquals((char) 0, FjTester.mock(char.class));
        assertEquals((char) 0, FjTester.mock(Character.class));
        assertEquals(false, FjTester.mock(boolean.class));
        assertEquals(false, FjTester.mock(Boolean.class));
        assertEquals((byte) 0, FjTester.mock(byte.class));
        assertEquals((byte) 0, FjTester.mock(Byte.class));
        assertEquals((short) 0, FjTester.mock(short.class));
        assertEquals((short) 0, FjTester.mock(Short.class));

        // Test number types
        assertEquals(BigDecimal.ZERO, FjTester.mock(BigDecimal.class));
        assertEquals(BigInteger.ZERO, FjTester.mock(BigInteger.class));

        // Test other types
        assertNull(FjTester.mock(void.class));
        assertInstanceOf(Object.class, FjTester.mock(Object.class));
        assertInstanceOf(String.class, FjTester.mock(String.class));

        // Test array types
        assertInstanceOf(int[].class, FjTester.mock(int[].class));
        assertArrayEquals(new Object[0], FjTester.mock(Object[].class));

        // Test enum types
        assertInstanceOf(TestEnum.class, FjTester.mock(TestEnum.class));
        // Test empty enum type
        assertNull(FjTester.mock(EmptyEnum.class));

        // Test collection types
        assertEquals(Collections.emptyList(), FjTester.mock(Collection.class));

        // Test functional interfaces
        assertArrayEquals(new Object[0], (Object[]) FjTester.mock(IntFunction.class).apply(0));

        // Test final classes
        assertNull(FjTester.mock(C.class));
    }

    public enum TestEnum {
        VALUE1, VALUE2
    }

    public enum EmptyEnum {
    }

    public static final class C {}

    @Test
    public void testPrinter() throws Exception {
        // Test 1: Default state (printer is null, using System.out)
        ByteArrayOutputStream systemOutStream = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(systemOutStream));
        try {
            print("hello");
            println(" world");
            System.out.flush();
            // Verify output is correctly printed through System.out
            assertEquals(
                systemOutStream.toString("UTF-8"),
                "hello world" + System.lineSeparator()
            );
        } finally {
            System.setOut(originalOut);
        }

        // Test 2: Explicitly set printer to null (using System.out)
        setPrinter(null);
        systemOutStream.reset();
        System.setOut(new PrintStream(systemOutStream));
        try {
            print("hello");
            println(" world");
            System.out.flush();
            // Verify output is correctly printed through System.out
            assertEquals(
                systemOutStream.toString("UTF-8"),
                "hello world" + System.lineSeparator()
            );
        } finally {
            System.setOut(originalOut);
        }

        // Test 3: Set custom printer (using custom PrintStream)
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        PrintStream printer = new PrintStream(outputStream);
        setPrinter(printer);

        // Test print method
        print("hello");
        // Test println method
        println(" world");
        printer.flush();
        assertEquals(
            outputStream.toString("UTF-8"),
            "hello world" + System.lineSeparator()
        );

        // Test printFor method
        outputStream.reset();
        printFor("title", "hello world");
        printer.flush();
        assertEquals(
            outputStream.toString("UTF-8"),
            "title: hello world" + System.lineSeparator()
        );

        // Test 4: Set printer to null again (using System.out)
        setPrinter(null);
        systemOutStream.reset();
        System.setOut(new PrintStream(systemOutStream));
        try {
            print("hello");
            println(" world");
            System.out.flush();
            // Verify output is correctly printed through System.out
            assertEquals(
                systemOutStream.toString("UTF-8"),
                "hello world" + System.lineSeparator()
            );
        } finally {
            System.setOut(originalOut);
        }
    }
}
