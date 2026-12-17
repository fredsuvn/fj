package tests.core.base.bytes;

import org.junit.jupiter.api.Test;
import space.sunqian.fj.base.bytes.BytesKit;

import java.nio.ByteBuffer;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class BytesTest {

    @Test
    public void testIsEmpty() {
        {
            // null
            assertTrue(BytesKit.isEmpty(null));
        }
        {
            // empty buffers
            assertTrue(BytesKit.isEmpty(ByteBuffer.allocate(0)));
            assertTrue(BytesKit.isEmpty(ByteBuffer.allocateDirect(0)));
            assertTrue(BytesKit.isEmpty(ByteBuffer.wrap(new byte[10], 5, 0)));
            assertTrue(BytesKit.isEmpty(BytesKit.emptyBuffer()));
            assertTrue(BytesKit.isEmpty(ByteBuffer.wrap(BytesKit.empty())));
        }
        {
            // non-empty buffer
            assertFalse(BytesKit.isEmpty(ByteBuffer.allocate(1)));
        }
    }

    @Test
    public void testBytesToInt() {
        {
            // exactly four bytes
            assertEquals(0x01020304, BytesKit.bytesToInt(new byte[]{0x01, 0x02, 0x03, 0x04}));
            assertEquals(-1, BytesKit.bytesToInt(new byte[]{-1, -1, -1, -1}));
        }
        {
            // fewer than four bytes: missing high-order bytes are zero
            assertEquals(0x00010203, BytesKit.bytesToInt(new byte[]{0x01, 0x02, 0x03}));
            assertEquals(0x00000001, BytesKit.bytesToInt(new byte[]{0x01}));
            assertEquals(0, BytesKit.bytesToInt(new byte[0]));
        }
        {
            // more than four bytes: only the last four are used
            assertEquals(0x02030405, BytesKit.bytesToInt(new byte[]{0x01, 0x02, 0x03, 0x04, 0x05}));
        }
        {
            // explicit start index
            byte[] bytes = {0x01, 0x02, 0x03, 0x04};
            assertEquals(0x00020304, BytesKit.bytesToInt(bytes, 1));
            assertEquals(0x00000004, BytesKit.bytesToInt(bytes, 3));
        }
    }

    @Test
    public void testIntToBytes() {
        assertArrayEquals(
            new byte[]{0x01, 0x02, 0x03, 0x04},
            BytesKit.intToBytes(0x01020304)
        );
    }

    @Test
    public void testBytesToLong() {
        {
            // exactly eight bytes
            assertEquals(
                0x0102030405060708L,
                BytesKit.bytesToLong(new byte[]{0x01, 0x02, 0x03, 0x04, 0x05, 0x06, 0x07, 0x08})
            );
            assertEquals(-1L, BytesKit.bytesToLong(new byte[]{-1, -1, -1, -1, -1, -1, -1, -1}));
        }
        {
            // fewer than eight bytes: missing high-order bytes are zero
            assertEquals(
                0x0001020304050607L,
                BytesKit.bytesToLong(new byte[]{0x01, 0x02, 0x03, 0x04, 0x05, 0x06, 0x07})
            );
            assertEquals(0x01L, BytesKit.bytesToLong(new byte[]{0x01}));
            assertEquals(0L, BytesKit.bytesToLong(new byte[0]));
        }
        {
            // more than eight bytes: only the last eight are used
            assertEquals(
                0x0203040506070809L,
                BytesKit.bytesToLong(new byte[]{0x01, 0x02, 0x03, 0x04, 0x05, 0x06, 0x07, 0x08, 0x09})
            );
        }
        {
            // explicit start index
            byte[] bytes = {0x01, 0x02, 0x03, 0x04};
            assertEquals(0x0000000000000304L, BytesKit.bytesToLong(bytes, 2));
            assertEquals(0x0000000000000004L, BytesKit.bytesToLong(bytes, 3));
        }
    }

    @Test
    public void testInvalidStartIndex() {
        {
            // int conversion
            byte[] bytes = {0x01, 0x02};
            assertThrows(IndexOutOfBoundsException.class, () -> BytesKit.bytesToInt(bytes, -1));
            assertThrows(IndexOutOfBoundsException.class, () -> BytesKit.bytesToInt(bytes, bytes.length));
        }
        {
            // long conversion
            byte[] bytes = {0x01, 0x02};
            assertThrows(IndexOutOfBoundsException.class, () -> BytesKit.bytesToLong(bytes, -1));
            assertThrows(IndexOutOfBoundsException.class, () -> BytesKit.bytesToLong(bytes, bytes.length));
        }
    }

    @Test
    public void testLongToBytes() {
        assertArrayEquals(
            new byte[]{0x01, 0x02, 0x03, 0x04, 0x05, 0x06, 0x07, 0x08},
            BytesKit.longToBytes(0x0102030405060708L)
        );
    }
}
