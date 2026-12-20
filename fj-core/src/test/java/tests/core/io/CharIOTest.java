package tests.core.io;

import internal.test.io.scripted.ScriptedOp;
import internal.test.io.scripted.ScriptedReader;
import internal.test.throwing.ThrowingAppender;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import space.sunqian.annotation.Nonnull;
import space.sunqian.fj.io.BufferKit;
import space.sunqian.fj.io.CharIO;
import space.sunqian.fj.io.IOKit;
import space.sunqian.fj.io.IORuntimeException;

import java.io.CharArrayReader;
import java.io.CharArrayWriter;
import java.io.IOException;
import java.io.Reader;
import java.nio.CharBuffer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

import static internal.test.FjTester.randomChars;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class CharIOTest {

    private static final int BUFFER_SIZE = IOKit.bufferSize();

    @ParameterizedTest
    @MethodSource("readAllArgs")
    public void testReadCharsAll(CharIO io, int totalSize, boolean scripted) {
        char[] data = randomChars(totalSize);
        assertArrayEquals(data, io.read(reader(data, scripted)));
    }

    @ParameterizedTest
    @MethodSource("readLenArgs")
    public void testReadCharsLen(CharIO io, int totalSize, int readSize, boolean scripted) {
        char[] data = randomChars(totalSize);
        assertArrayEquals(expectedData(data, totalSize, readSize), io.read(reader(data, scripted), readSize));
    }

    @ParameterizedTest
    @MethodSource("readAllArgs")
    public void testReadStringAll(CharIO io, int totalSize, boolean scripted) {
        char[] data = randomChars(totalSize);
        assertEquals(new String(data), io.string(reader(data, scripted)));
    }

    @ParameterizedTest
    @MethodSource("readLenArgs")
    public void testReadStringLen(CharIO io, int totalSize, int readSize, boolean scripted) {
        char[] data = randomChars(totalSize);
        assertEquals(new String(expectedData(data, totalSize, readSize)), io.string(reader(data, scripted), readSize));
    }

    @Test
    public void testReadEmpty() {
        assertNull(IOKit.read(new CharArrayReader(new char[0])));
        assertNull(IOKit.read(new CharArrayReader(new char[0]), 66));
    }

    @Test
    public void testStringEmpty() {
        assertNull(IOKit.string(new CharArrayReader(new char[0])));
        assertNull(IOKit.string(new CharArrayReader(new char[0]), 66));
    }

    @ParameterizedTest
    @MethodSource("readIoErrorArgs")
    public void testReadIoError(Executable executable) {
        assertThrows(IORuntimeException.class, executable);
    }

    @ParameterizedTest
    @MethodSource("readInvalidLengthArgs")
    public void testReadInvalidLength(Executable executable) {
        assertThrows(IllegalArgumentException.class, executable);
    }

    @ParameterizedTest
    @MethodSource("readToAppenderAllArgs")
    public void testReadToAppenderAll(CharIO io, int totalSize, boolean scripted) {
        char[] data = randomChars(totalSize);
        CharArrayWriter builder = new CharArrayWriter();
        assertEquals(totalSize, io.readTo(reader(data, scripted), builder));
        assertArrayEquals(data, builder.toCharArray());
    }

    @ParameterizedTest
    @MethodSource("readToAppenderLenArgs")
    public void testReadToAppenderLen(CharIO io, int totalSize, int readSize, boolean scripted) {
        char[] data = randomChars(totalSize);
        CharArrayWriter builder = new CharArrayWriter();
        assertEquals(actualReadSize(totalSize, readSize), io.readTo(reader(data, scripted), builder, readSize));
        assertArrayEquals(expectedData(data, totalSize, readSize), builder.toCharArray());
    }

    @ParameterizedTest
    @MethodSource("readToAllArgs")
    public void testReadToArrayAll(CharIO io, int totalSize) {
        char[] data = randomChars(totalSize);
        char[] dst = new char[data.length];
        assertEquals(totalSize, io.readTo(new CharArrayReader(data), dst));
        assertArrayEquals(data, dst);
    }

    @ParameterizedTest
    @MethodSource("readToLenArgs")
    public void testReadToArrayLen(CharIO io, int totalSize, int readSize) {
        char[] data = randomChars(totalSize);
        if (readSize >= 0 && readSize <= totalSize) {
            char[] dst = new char[data.length];
            assertEquals(readSize, io.readTo(new CharArrayReader(data), dst, 0, readSize));
            assertArrayEquals(Arrays.copyOf(data, readSize), Arrays.copyOf(dst, readSize));
            if (readSize <= totalSize - 1) {
                dst = new char[data.length];
                assertEquals(readSize, io.readTo(new CharArrayReader(data), dst, 1, readSize));
                assertArrayEquals(Arrays.copyOf(data, readSize), Arrays.copyOfRange(dst, 1, 1 + readSize));
            }
        }
        if (readSize > totalSize) {
            char[] dst = new char[readSize];
            assertEquals(totalSize, io.readTo(new CharArrayReader(data), dst, 0, readSize));
            assertArrayEquals(data, Arrays.copyOf(dst, totalSize));
            dst = new char[readSize + 1];
            assertEquals(totalSize, io.readTo(new CharArrayReader(data), dst, 1, readSize));
            assertArrayEquals(data, Arrays.copyOfRange(dst, 1, 1 + totalSize));
        }
    }

    @ParameterizedTest
    @MethodSource("readToAllArgs")
    public void testReadToHeapBufferAll(CharIO io, int totalSize) {
        char[] data = randomChars(totalSize);
        CharBuffer dst = CharBuffer.allocate(data.length);
        assertEquals(totalSize, io.readTo(new CharArrayReader(data), dst));
        assertEquals(CharBuffer.wrap(data), dst.flip());
    }

    @ParameterizedTest
    @MethodSource("readToLenArgs")
    public void testReadToHeapBufferLen(CharIO io, int totalSize, int readSize) {
        char[] data = randomChars(totalSize);
        CharBuffer dst = CharBuffer.allocate(data.length);
        assertEquals(actualReadSize(totalSize, readSize), io.readTo(new CharArrayReader(data), dst, readSize));
        assertEquals(CharBuffer.wrap(expectedData(data, totalSize, readSize)), dst.flip());
    }

    @ParameterizedTest
    @MethodSource("readToAllArgs")
    public void testReadToDirectBufferAll(CharIO io, int totalSize) {
        char[] data = randomChars(totalSize);
        CharBuffer dst = BufferKit.directCharBuffer(data.length * 2);
        assertEquals(totalSize, io.readTo(new CharArrayReader(data), dst));
        assertEquals(CharBuffer.wrap(data), dst.flip());
    }

    @ParameterizedTest
    @MethodSource("readToLenArgs")
    public void testReadToDirectBufferLen(CharIO io, int totalSize, int readSize) {
        char[] data = randomChars(totalSize);
        CharBuffer dst = BufferKit.directCharBuffer(data.length * 2);
        assertEquals(actualReadSize(totalSize, readSize), io.readTo(new CharArrayReader(data), dst, readSize));
        assertEquals(CharBuffer.wrap(expectedData(data, totalSize, readSize)), dst.flip());
    }

    @Test
    public void testReadToEmptyAppender() {
        char[] data = new char[0];
        CharArrayWriter bb = new CharArrayWriter();
        assertEquals(-1, IOKit.readTo(new CharArrayReader(data), bb));
        assertEquals(0, bb.size());
        assertEquals(0, IOKit.readTo(new CharArrayReader(data), bb, 0));
        assertEquals(0, bb.size());
        assertEquals(-1, IOKit.readTo(new CharArrayReader(data), bb, 11));
        assertEquals(0, bb.size());
    }

    @Test
    public void testReadToEmptyArray() {
        char[] data = new char[0];
        char[] aar = new char[64];
        Arrays.fill(aar, (char) 7);
        assertEquals(-1, IOKit.readTo(new CharArrayReader(data), aar));
        assertEquals((char) 7, aar[0]);
        assertEquals(0, IOKit.readTo(new CharArrayReader(data), new char[0]));
        assertEquals((char) 7, aar[0]);
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    public void testReadToEmptyBuffer(boolean direct) {
        char[] data = new char[0];
        CharBuffer dst1 = direct ? BufferKit.directCharBuffer(1) : CharBuffer.allocate(1);
        assertEquals(-1, IOKit.readTo(new CharArrayReader(data), dst1));
        assertEquals(0, dst1.position());
        assertEquals(-1, IOKit.readTo(new CharArrayReader(data), dst1, 1));
        assertEquals(0, dst1.position());
        assertEquals(0, IOKit.readTo(new CharArrayReader(data), dst1, 0));
        assertEquals(0, dst1.position());
        CharBuffer dst2 = direct ? BufferKit.directCharBuffer(0) : CharBuffer.allocate(0);
        assertEquals(0, IOKit.readTo(new CharArrayReader(data), dst2));
        assertEquals(0, dst2.position());
        assertEquals(0, IOKit.readTo(new CharArrayReader(data), dst2, 1));
        assertEquals(0, dst2.position());
    }

    @ParameterizedTest
    @MethodSource("readToIoErrorArgs")
    public void testReadToIoError(Executable executable) {
        assertThrows(IORuntimeException.class, executable);
    }

    @ParameterizedTest
    @MethodSource("readToInvalidLengthArgs")
    public void testReadToInvalidLength(Executable executable) {
        assertThrows(IllegalArgumentException.class, executable);
    }

    @ParameterizedTest
    @MethodSource("readToInvalidBoundsArgs")
    public void testReadToInvalidBounds(Executable executable) {
        assertThrows(IndexOutOfBoundsException.class, executable);
    }

    @Test
    public void testAvailableEmptyRead() {
        CharArrayReader empty = new CharArrayReader(new char[0]);
        assertNull(IOKit.available(empty));
        assertNull(IOKit.available(empty, 1));
        assertNull(IOKit.availableString(empty));
        assertNull(IOKit.availableString(empty, 1));
    }

    @Test
    public void testAvailableEmptyToAppender() {
        CharArrayReader empty = new CharArrayReader(new char[0]);
        CharArrayWriter builder = new CharArrayWriter();
        assertEquals(-1, IOKit.availableTo(empty, builder));
        assertEquals(-1, IOKit.availableTo(empty, builder, 1));
    }

    @Test
    public void testAvailableEmptyToArray() {
        CharArrayReader empty = new CharArrayReader(new char[0]);
        assertEquals(-1, IOKit.availableTo(empty, new char[1]));
        assertEquals(-1, IOKit.availableTo(empty, new char[1], 0, 1));
    }

    @Test
    public void testAvailableEmptyToBuffer() {
        CharArrayReader empty = new CharArrayReader(new char[0]);
        assertEquals(-1, IOKit.availableTo(empty, CharBuffer.allocate(1)));
        assertEquals(-1, IOKit.availableTo(empty, CharBuffer.allocate(1), 1));
        assertEquals(0, IOKit.availableTo(empty, CharBuffer.allocate(0)));
        assertEquals(0, IOKit.availableTo(empty, CharBuffer.allocate(0), 1));
        assertEquals(0, IOKit.availableTo(empty, CharBuffer.allocate(1), 0));
    }

    @ParameterizedTest
    @ValueSource(ints = {16, 32})
    public void testAvailableChars(int size) throws IOException {
        char[] src = randomChars(size);
        char[] empty = new char[0];
        CharArrayWriter builder = new CharArrayWriter();
        AvailableCharReader in = new AvailableCharReader(src);
        assertArrayEquals(empty, IOKit.available(in));
        while (true) {
            char[] b = IOKit.available(in);
            if (b == null) {
                break;
            }
            builder.write(b);
        }
        assertArrayEquals(src, builder.toCharArray());
    }

    @ParameterizedTest
    @ValueSource(ints = {16, 32})
    public void testAvailableCharsLen(int size) throws IOException {
        char[] src = randomChars(size);
        char[] empty = new char[0];
        CharArrayWriter builder = new CharArrayWriter();
        AvailableCharReader in = new AvailableCharReader(src);
        assertArrayEquals(empty, IOKit.available(in, size * 2));
        while (true) {
            char[] b = IOKit.available(in);
            if (b == null) {
                break;
            }
            builder.write(b);
        }
        assertArrayEquals(src, builder.toCharArray());
    }

    @ParameterizedTest
    @ValueSource(ints = {16, 32})
    public void testAvailableString(int size) {
        char[] src = randomChars(size);
        CharArrayWriter builder = new CharArrayWriter();
        AvailableCharReader in = new AvailableCharReader(src);
        assertEquals("", IOKit.availableString(in));
        while (true) {
            String b = IOKit.availableString(in);
            if (b == null) {
                break;
            }
            builder.append(b);
        }
        assertArrayEquals(src, builder.toCharArray());
    }

    @ParameterizedTest
    @ValueSource(ints = {16, 32})
    public void testAvailableStringLen(int size) {
        char[] src = randomChars(size);
        CharArrayWriter builder = new CharArrayWriter();
        AvailableCharReader in = new AvailableCharReader(src);
        assertEquals("", IOKit.availableString(in, size * 2));
        while (true) {
            String b = IOKit.availableString(in);
            if (b == null) {
                break;
            }
            builder.append(b);
        }
        assertArrayEquals(src, builder.toCharArray());
    }

    @ParameterizedTest
    @ValueSource(ints = {16, 32})
    public void testAvailableToAppender(int size) {
        char[] src = randomChars(size);
        CharArrayWriter builder = new CharArrayWriter();
        AvailableCharReader in = new AvailableCharReader(src);
        assertEquals(0, IOKit.availableTo(in, builder));
        while (true) {
            long readSize = IOKit.availableTo(in, builder);
            if (readSize < 0) {
                break;
            }
        }
        assertArrayEquals(src, builder.toCharArray());
    }

    @ParameterizedTest
    @ValueSource(ints = {16, 32})
    public void testAvailableToAppenderLen(int size) {
        char[] src = randomChars(size);
        CharArrayWriter builder = new CharArrayWriter();
        AvailableCharReader in = new AvailableCharReader(src);
        assertEquals(0, IOKit.availableTo(in, builder, size * 2L));
        while (true) {
            long readSize = IOKit.availableTo(in, builder, size * 2L);
            if (readSize < 0) {
                break;
            }
        }
        assertArrayEquals(src, builder.toCharArray());
    }

    @ParameterizedTest
    @ValueSource(ints = {16, 32})
    public void testAvailableToArray(int size) {
        char[] src = randomChars(size);
        AvailableCharReader in = new AvailableCharReader(src);
        char[] dst = new char[size * 2];
        assertEquals(0, IOKit.availableTo(in, dst));
        assertArrayEquals(new char[size * 2], dst);
    }

    @ParameterizedTest
    @ValueSource(ints = {16, 32})
    public void testAvailableToArrayLen(int size) {
        char[] src = randomChars(size);
        AvailableCharReader in = new AvailableCharReader(src);
        char[] dst = new char[size * 2];
        int c = 0;
        while (c < size) {
            long readSize = IOKit.availableTo(in, dst, c, size - c);
            if (readSize < 0) {
                break;
            }
            c += (int) readSize;
        }
        assertArrayEquals(src, Arrays.copyOf(dst, size));
    }

    @ParameterizedTest
    @ValueSource(ints = {16, 32})
    public void testAvailableToBuffer(int size) {
        char[] src = randomChars(size);
        AvailableCharReader in = new AvailableCharReader(src);
        CharBuffer dst = CharBuffer.allocate(size * 2);
        assertEquals(0, IOKit.availableTo(in, dst));
        assertEquals(0, dst.position());
    }

    @ParameterizedTest
    @ValueSource(ints = {16, 32})
    public void testAvailableToBufferLen(int size) {
        char[] src = randomChars(size);
        AvailableCharReader in = new AvailableCharReader(src);
        CharBuffer dst = CharBuffer.allocate(size * 2);
        int c = 0;
        while (c < size) {
            long readSize = IOKit.availableTo(in, dst, size * 2);
            if (readSize < 0) {
                break;
            }
            c += (int) readSize;
        }
        dst.flip();
        assertArrayEquals(src, BufferKit.read(dst));
    }

    @Test
    public void testOf() {
        assertSame(CharIO.defaultIO(), CharIO.of(IOKit.bufferSize()));
        assertSame(CharIO.of(IOKit.bufferSize()), CharIO.of(IOKit.bufferSize()));
        assertEquals(666, CharIO.of(666).bufferSize());
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1})
    public void testOfInvalid(int bufferSize) {
        assertThrows(IllegalArgumentException.class, () -> CharIO.of(bufferSize));
    }

    private static Reader reader(char[] data, boolean scripted) {
        return scripted ? new ScriptedReader(data).maxReadSize(1) : new CharArrayReader(data);
    }

    private static char[] expectedData(char[] data, int totalSize, int readSize) {
        return readSize > totalSize ? data : Arrays.copyOf(data, readSize);
    }

    private static ScriptedReader failingReader() {
        ScriptedReader reader = new ScriptedReader(new char[0]);
        reader.nextOp(ScriptedOp.ioException(), 99);
        return reader;
    }

    private static Stream<Arguments> readAllArgs() {
        List<Arguments> args = new ArrayList<>();
        for (int bufferSize : bufferSizes()) {
            CharIO io = CharIO.of(bufferSize);
            for (int totalSize : readTotalSizes()) {
                args.add(Arguments.of(io, totalSize, false));
                args.add(Arguments.of(io, totalSize, true));
            }
        }
        return args.stream();
    }

    private static Stream<Arguments> readLenArgs() {
        List<Arguments> args = new ArrayList<>();
        for (int bufferSize : bufferSizes()) {
            CharIO io = CharIO.of(bufferSize);
            for (int totalSize : readTotalSizes()) {
                for (int readSize : readSizes(totalSize)) {
                    args.add(Arguments.of(io, totalSize, readSize, false));
                    args.add(Arguments.of(io, totalSize, readSize, true));
                }
            }
        }
        return args.stream();
    }

    private static Stream<Arguments> readToAllArgs() {
        List<Arguments> args = new ArrayList<>();
        for (int bufferSize : bufferSizes()) {
            CharIO io = CharIO.of(bufferSize);
            for (int totalSize : readToTotalSizes()) {
                args.add(Arguments.of(io, totalSize));
            }
        }
        return args.stream();
    }

    private static Stream<Arguments> readToLenArgs() {
        List<Arguments> args = new ArrayList<>();
        for (int bufferSize : bufferSizes()) {
            CharIO io = CharIO.of(bufferSize);
            for (int totalSize : readToTotalSizes()) {
                for (int readSize : readSizes(totalSize)) {
                    args.add(Arguments.of(io, totalSize, readSize));
                }
            }
        }
        return args.stream();
    }

    private static Stream<Arguments> readToAppenderAllArgs() {
        List<Arguments> args = new ArrayList<>();
        for (int bufferSize : bufferSizes()) {
            CharIO io = CharIO.of(bufferSize);
            for (int totalSize : readToTotalSizes()) {
                args.add(Arguments.of(io, totalSize, false));
                args.add(Arguments.of(io, totalSize, true));
            }
        }
        return args.stream();
    }

    private static Stream<Arguments> readToAppenderLenArgs() {
        List<Arguments> args = new ArrayList<>();
        for (int bufferSize : bufferSizes()) {
            CharIO io = CharIO.of(bufferSize);
            for (int totalSize : readToTotalSizes()) {
                for (int readSize : readSizes(totalSize)) {
                    args.add(Arguments.of(io, totalSize, readSize, false));
                    args.add(Arguments.of(io, totalSize, readSize, true));
                }
            }
        }
        return args.stream();
    }

    private static Stream<Executable> readIoErrorArgs() {
        return Stream.of(
            () -> IOKit.read(failingReader()),
            () -> IOKit.read(failingReader(), 1)
        );
    }

    private static Stream<Executable> readInvalidLengthArgs() {
        return Stream.of(
            () -> IOKit.read(failingReader(), -1)
        );
    }

    private static Stream<Executable> readToIoErrorArgs() {
        return Stream.of(
            () -> IOKit.readTo(failingReader(), new ThrowingAppender()),
            () -> IOKit.readTo(failingReader(), new ThrowingAppender(), 1),
            () -> IOKit.readTo(failingReader(), new char[1], 0, 1),
            () -> IOKit.readTo(failingReader(), CharBuffer.allocate(1)),
            () -> IOKit.readTo(new CharArrayReader(new char[1]), CharBuffer.allocate(1).asReadOnlyBuffer())
        );
    }

    private static Stream<Executable> readToInvalidLengthArgs() {
        return Stream.of(
            () -> IOKit.readTo(failingReader(), new ThrowingAppender(), -1),
            () -> IOKit.readTo(failingReader(), CharBuffer.allocate(1), -1)
        );
    }

    private static Stream<Executable> readToInvalidBoundsArgs() {
        return Stream.of(
            () -> IOKit.readTo(failingReader(), new char[0], 1, 0),
            () -> IOKit.readTo(failingReader(), new char[0], 0, 1)
        );
    }

    private static int[] bufferSizes() {
        return new int[]{
            BUFFER_SIZE, 1, 2, BUFFER_SIZE - 1, BUFFER_SIZE + 1, BUFFER_SIZE * 2
        };
    }

    private static int[] readTotalSizes() {
        return new int[]{
            64, 128, 256, 1024,
            BUFFER_SIZE, BUFFER_SIZE - 1, BUFFER_SIZE + 1, BUFFER_SIZE - 5, BUFFER_SIZE + 5,
            BUFFER_SIZE * 2, BUFFER_SIZE * 2 - 1, BUFFER_SIZE * 2 + 1,
            BUFFER_SIZE * 2 - 5, BUFFER_SIZE * 2 + 5,
            BUFFER_SIZE * 3, BUFFER_SIZE * 3 - 1, BUFFER_SIZE * 3 + 1,
            BUFFER_SIZE * 3 - 5, BUFFER_SIZE * 3 + 5
        };
    }

    private static int[] readToTotalSizes() {
        return new int[]{
            64, 128,
            BUFFER_SIZE, BUFFER_SIZE - 1, BUFFER_SIZE + 1, BUFFER_SIZE - 5, BUFFER_SIZE + 5,
            BUFFER_SIZE * 3, BUFFER_SIZE * 3 - 1, BUFFER_SIZE * 3 + 1,
            BUFFER_SIZE * 3 - 5, BUFFER_SIZE * 3 + 5
        };
    }

    private static int[] readSizes(int totalSize) {
        return new int[]{
            totalSize, 0, 1, totalSize / 2, totalSize - 1, totalSize + 1, totalSize * 2
        };
    }

    private static int actualReadSize(int totalSize, int readSize) {
        if (readSize == 0) {
            return 0;
        }
        if (totalSize == 0) {
            return -1;
        }
        return Math.min(readSize, totalSize);
    }

    private static final class AvailableCharReader extends Reader {

        private final char[] data;
        private int pos = 0;
        private boolean zero = true;

        private AvailableCharReader(char[] data) {
            this.data = data;
        }

        private int available() {
            if (pos >= data.length) {
                return 0;
            }
            if (zero) {
                return 0;
            }
            return 1;
        }

        @Override
        public int read() {
            return pos < data.length ? data[pos++] & 0xFF : -1;
        }

        @Override
        public int read(char @Nonnull [] b, int off, int len) {
            if (pos >= data.length) {
                return -1;
            }
            int readSize = available();
            if (readSize == 0) {
                zero = false;
                return 0;
            }
            zero = true;
            b[off] = data[pos++];
            return 1;
        }

        @Override
        public void close() {
        }
    }
}
