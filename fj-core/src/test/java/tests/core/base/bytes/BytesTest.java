package tests.core.base.bytes;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import space.sunqian.fj.base.bytes.BytesKit;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class BytesTest {

    @ParameterizedTest
    @MethodSource("buffers")
    public void testIsEmpty(ByteBuffer buffer, boolean expected) {
        assertEquals(expected, BytesKit.isEmpty(buffer));
    }

    private static Stream<Arguments> buffers() {
        return Stream.of(
            Arguments.of((ByteBuffer) null, true),
            Arguments.of(ByteBuffer.allocate(0), true),
            Arguments.of(ByteBuffer.allocateDirect(0), true),
            Arguments.of(ByteBuffer.wrap(new byte[10], 5, 0), true),
            Arguments.of(BytesKit.emptyBuffer(), true),
            Arguments.of(ByteBuffer.wrap(BytesKit.empty()), true),
            Arguments.of(ByteBuffer.allocate(1), false)
        );
    }

    @ParameterizedTest
    @MethodSource("bytesToIntCases")
    public void testBytesToInt(byte[] bytes, int expected) {
        assertEquals(expected, BytesKit.bytesToInt(bytes));
    }

    private static Stream<Arguments> bytesToIntCases() {
        return Stream.of(
            // exactly four bytes
            Arguments.of(new byte[]{0x01, 0x02, 0x03, 0x04}, 0x01020304),
            Arguments.of(new byte[]{-1, -1, -1, -1}, -1),
            // fewer than four bytes: missing high-order bytes are zero
            Arguments.of(new byte[]{0x01, 0x02, 0x03}, 0x00010203),
            Arguments.of(new byte[]{0x01}, 0x00000001),
            Arguments.of(new byte[0], 0),
            // more than four bytes: only the last four are used
            Arguments.of(new byte[]{0x01, 0x02, 0x03, 0x04, 0x05}, 0x02030405)
        );
    }

    @ParameterizedTest
    @MethodSource("bytesToIntStartIndexCases")
    public void testBytesToIntWithStartIndex(byte[] bytes, int startIndex, int expected) {
        assertEquals(expected, BytesKit.bytesToInt(bytes, startIndex));
    }

    private static Stream<Arguments> bytesToIntStartIndexCases() {
        byte[] bytes = {0x01, 0x02, 0x03, 0x04};
        return Stream.of(
            // start from zero
            Arguments.of(bytes, 0, 0x01020304),
            // explicit start index
            Arguments.of(bytes, 1, 0x00020304),
            Arguments.of(bytes, 3, 0x00000004),
            // bytes after the start index exceed four: only the first four are used
            Arguments.of(new byte[]{0x01, 0x02, 0x03, 0x04, 0x05}, 1, 0x02030405)
        );
    }

    @ParameterizedTest
    @MethodSource("intToBytesCases")
    public void testIntToBytes(int value, byte[] expected) {
        assertArrayEquals(expected, BytesKit.intToBytes(value));
    }

    private static Stream<Arguments> intToBytesCases() {
        return Stream.of(
            // positive value
            Arguments.of(0x01020304, new byte[]{0x01, 0x02, 0x03, 0x04}),
            // negative value
            Arguments.of(-1, new byte[]{-1, -1, -1, -1}),
            // boundaries
            Arguments.of(Integer.MAX_VALUE, new byte[]{0x7F, -1, -1, -1}),
            Arguments.of(Integer.MIN_VALUE, new byte[]{-128, 0, 0, 0})
        );
    }

    @ParameterizedTest
    @MethodSource("bytesToLongCases")
    public void testBytesToLong(byte[] bytes, long expected) {
        assertEquals(expected, BytesKit.bytesToLong(bytes));
    }

    private static Stream<Arguments> bytesToLongCases() {
        return Stream.of(
            // exactly eight bytes
            Arguments.of(
                new byte[]{0x01, 0x02, 0x03, 0x04, 0x05, 0x06, 0x07, 0x08},
                0x0102030405060708L
            ),
            Arguments.of(
                new byte[]{-1, -1, -1, -1, -1, -1, -1, -1},
                -1L
            ),
            // fewer than eight bytes: missing high-order bytes are zero
            Arguments.of(
                new byte[]{0x01, 0x02, 0x03, 0x04, 0x05, 0x06, 0x07},
                0x0001020304050607L
            ),
            Arguments.of(new byte[]{0x01}, 0x01L),
            Arguments.of(new byte[0], 0L),
            // more than eight bytes: only the last eight are used
            Arguments.of(
                new byte[]{0x01, 0x02, 0x03, 0x04, 0x05, 0x06, 0x07, 0x08, 0x09},
                0x0203040506070809L
            )
        );
    }

    @ParameterizedTest
    @MethodSource("bytesToLongStartIndexCases")
    public void testBytesToLongWithStartIndex(byte[] bytes, int startIndex, long expected) {
        assertEquals(expected, BytesKit.bytesToLong(bytes, startIndex));
    }

    private static Stream<Arguments> bytesToLongStartIndexCases() {
        byte[] bytes = {0x01, 0x02, 0x03, 0x04};
        return Stream.of(
            // start from zero
            Arguments.of(bytes, 0, 0x0000000001020304L),
            // explicit start index
            Arguments.of(bytes, 2, 0x0000000000000304L),
            Arguments.of(bytes, 3, 0x0000000000000004L),
            // bytes after the start index exceed eight: only the first eight are used
            Arguments.of(
                new byte[]{0x01, 0x02, 0x03, 0x04, 0x05, 0x06, 0x07, 0x08, 0x09},
                1,
                0x0203040506070809L
            )
        );
    }

    @ParameterizedTest
    @MethodSource("longToBytesCases")
    public void testLongToBytes(long value, byte[] expected) {
        assertArrayEquals(expected, BytesKit.longToBytes(value));
    }

    private static Stream<Arguments> longToBytesCases() {
        return Stream.of(
            // positive value
            Arguments.of(
                0x0102030405060708L,
                new byte[]{0x01, 0x02, 0x03, 0x04, 0x05, 0x06, 0x07, 0x08}
            ),
            // negative value
            Arguments.of(
                -1L,
                new byte[]{-1, -1, -1, -1, -1, -1, -1, -1}
            ),
            // boundaries
            Arguments.of(
                Long.MAX_VALUE,
                new byte[]{0x7F, -1, -1, -1, -1, -1, -1, -1}
            ),
            Arguments.of(
                Long.MIN_VALUE,
                new byte[]{-128, 0, 0, 0, 0, 0, 0, 0}
            )
        );
    }

    @ParameterizedTest
    @MethodSource("invalidStartIndexCalls")
    public void testInvalidStartIndex(Executable call) {
        assertThrows(IndexOutOfBoundsException.class, call);
    }

    private static Stream<Executable> invalidStartIndexCalls() {
        byte[] bytes = {0x01, 0x02};
        return Stream.<Executable>of(
            () -> BytesKit.bytesToInt(bytes, -1),
            () -> BytesKit.bytesToInt(bytes, bytes.length),
            () -> BytesKit.bytesToLong(bytes, -1),
            () -> BytesKit.bytesToLong(bytes, bytes.length)
        );
    }

    @Test
    public void testEmptyBufferIndependence() {
        ByteBuffer first = BytesKit.emptyBuffer();
        first.order(ByteOrder.LITTLE_ENDIAN);
        ByteBuffer second = BytesKit.emptyBuffer();
        assertNotSame(first, second);
        assertEquals(ByteOrder.BIG_ENDIAN, second.order());
    }
}
