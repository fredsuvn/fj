package space.sunqian.fj.base.bytes;

import space.sunqian.annotation.CachedResult;
import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.fj.base.CheckKit;

import java.nio.ByteBuffer;

/**
 * Utilities for {@code byte} values and byte arrays.
 *
 * @author sunqian
 */
public final class BytesKit {

    private static final byte @Nonnull [] EMPTY = new byte[0];
    private static final @Nonnull ByteBuffer EMPTY_BUFFER = ByteBuffer.wrap(EMPTY);

    /**
     * Returns whether the given buffer is null or empty.
     *
     * @param buffer the given buffer
     * @return whether the given buffer is null or empty
     */
    public static boolean isEmpty(@Nullable ByteBuffer buffer) {
        return buffer == null || !buffer.hasRemaining();
    }

    /**
     * Returns an empty byte array.
     *
     * @return an empty byte array
     */
    @CachedResult
    public static byte @Nonnull [] empty() {
        return EMPTY;
    }

    /**
     * Returns an empty byte buffer.
     *
     * @return an empty byte buffer
     */
    @CachedResult
    public static @Nonnull ByteBuffer emptyBuffer() {
        return EMPTY_BUFFER;
    }

    /**
     * Converts the last up to four bytes of the given byte array to an int value in big-endian order. If the array
     * contains fewer than four bytes, all its bytes are used and the missing high-order bytes are treated as zero. An
     * empty array produces {@code 0}.
     * <p>
     * When four bytes are used, the result is the signed 32-bit value they represent; if fewer than four bytes are
     * used, the missing high-order zeros make the result non-negative.
     * <p>
     * For example:
     * <pre>{@code
     * bytesToInt(new byte[]{0x01, 0x02, 0x03, 0x04}) == 0x01020304
     * bytesToInt(new byte[]{0x01, 0x02, 0x03, 0x04, 0x05}) == 0x02030405
     * bytesToInt(new byte[]{0x01, 0x02}) == 0x00000102
     * }</pre>
     *
     * @param bytes the given byte array
     * @return the converted int value
     */
    public static int bytesToInt(byte @Nonnull [] bytes) {
        return bytes.length == 0 ? 0 : bytesToInt(bytes, Math.max(bytes.length - Integer.BYTES, 0));
    }

    /**
     * Converts up to four bytes starting at the given start index to an int value in big-endian order. The bytes from
     * {@code startIndex} to the end of the array, limited to four, are used. If fewer than four bytes are available,
     * the missing high-order bytes are treated as zero.
     * <p>
     * For example:
     * <pre>{@code
     * bytesToInt(new byte[]{0x01, 0x02, 0x03, 0x04}, 1) == 0x00020304
     * bytesToInt(new byte[]{0x01, 0x02, 0x03, 0x04}, 3) == 0x00000004
     * bytesToInt(new byte[]{0x01, 0x02, 0x03, 0x04, 0x05}, 1) == 0x02030405
     * bytesToInt(new byte[]{0x01, 0x02, 0x03, 0x04}, 0) == 0x01020304
     * }</pre>
     *
     * @param bytes      the given byte array
     * @param startIndex the start index of the bytes to convert, inclusive
     * @return the converted int value
     * @throws IndexOutOfBoundsException if {@code startIndex} is out of bounds
     */
    public static int bytesToInt(byte @Nonnull [] bytes, int startIndex) throws IndexOutOfBoundsException {
        CheckKit.checkInBounds(startIndex, 0, bytes.length);
        int endIndex = Math.min(startIndex + Integer.BYTES, bytes.length);
        int ret = 0;
        for (int i = startIndex; i < endIndex; i++) {
            ret = (ret << 8) | (bytes[i] & 0xFF);
        }
        return ret;
    }

    /**
     * Converts the last up to eight bytes of the given byte array to a long value in big-endian order. If the array
     * contains fewer than eight bytes, all its bytes are used and the missing high-order bytes are treated as zero. An
     * empty array produces {@code 0}.
     * <p>
     * When eight bytes are used, the result is the signed 64-bit value they represent; if fewer than eight bytes are
     * used, the missing high-order zeros make the result non-negative.
     * <p>
     * For example:
     * <pre>{@code
     * bytesToLong(new byte[]{0x01, 0x02, 0x03, 0x04, 0x05, 0x06, 0x07, 0x08}) == 0x0102030405060708L
     * bytesToLong(new byte[]{0x01, 0x02, 0x03, 0x04, 0x05, 0x06, 0x07, 0x08, 0x09})
     *     == 0x0203040506070809L
     * bytesToLong(new byte[]{0x01, 0x02}) == 0x0000000000000102L
     * }</pre>
     *
     * @param bytes the given byte array
     * @return the converted long value
     */
    public static long bytesToLong(byte @Nonnull [] bytes) {
        return bytes.length == 0 ? 0 : bytesToLong(bytes, Math.max(bytes.length - Long.BYTES, 0));
    }

    /**
     * Converts up to eight bytes starting at the given start index to a long value in big-endian order. The bytes from
     * {@code startIndex} to the end of the array, limited to eight, are used. If fewer than eight bytes are available,
     * the missing high-order bytes are treated as zero.
     * <p>
     * For example:
     * <pre>{@code
     * bytesToLong(new byte[]{0x01, 0x02, 0x03, 0x04, 0x05, 0x06, 0x07, 0x08}, 0) == 0x0102030405060708L
     * bytesToLong(new byte[]{0x01, 0x02, 0x03, 0x04, 0x05, 0x06, 0x07, 0x08, 0x09}, 1) == 0x0203040506070809L
     * bytesToLong(new byte[]{0x01, 0x02, 0x03, 0x04}, 2) == 0x0000000000000304L
     * bytesToLong(new byte[]{0x01, 0x02, 0x03, 0x04}, 3) == 0x0000000000000004L
     * bytesToLong(new byte[]{0x01, 0x02, 0x03, 0x04, 0x05}, 1) == 0x0000000002030405L
     * }</pre>
     *
     * @param bytes      the given byte array
     * @param startIndex the start index of the bytes to convert, inclusive
     * @return the converted long value
     * @throws IndexOutOfBoundsException if {@code startIndex} is out of bounds
     */
    public static long bytesToLong(byte @Nonnull [] bytes, int startIndex) throws IndexOutOfBoundsException {
        CheckKit.checkInBounds(startIndex, 0, bytes.length);
        int endIndex = Math.min(startIndex + Long.BYTES, bytes.length);
        long ret = 0;
        for (int i = startIndex; i < endIndex; i++) {
            ret = (ret << 8) | (bytes[i] & 0xFFL);
        }
        return ret;
    }

    /**
     * Converts the given int value to a byte array in big-endian order, as follows:
     * <pre>{@code
     * return new byte[]{
     *     (byte) (value >>> 24),
     *     (byte) (value >>> 16),
     *     (byte) (value >>> 8),
     *     (byte) value
     * };
     * }</pre>
     *
     * @param value the given int value
     * @return the converted byte array
     */
    public static byte @Nonnull [] intToBytes(int value) {
        return new byte[]{
            (byte) (value >>> 24),
            (byte) (value >>> 16),
            (byte) (value >>> 8),
            (byte) value
        };
    }

    /**
     * Converts the given long value to a byte array in big-endian order, as follows:
     * <pre>{@code
     * return new byte[]{
     *     (byte) (value >>> 56),
     *     (byte) (value >>> 48),
     *     (byte) (value >>> 40),
     *     (byte) (value >>> 32),
     *     (byte) (value >>> 24),
     *     (byte) (value >>> 16),
     *     (byte) (value >>> 8),
     *     (byte) value
     * };
     * }</pre>
     *
     * @param value the given long value
     * @return the converted byte array
     */
    public static byte @Nonnull [] longToBytes(long value) {
        return new byte[]{
            (byte) (value >>> 56),
            (byte) (value >>> 48),
            (byte) (value >>> 40),
            (byte) (value >>> 32),
            (byte) (value >>> 24),
            (byte) (value >>> 16),
            (byte) (value >>> 8),
            (byte) value
        };
    }

    private BytesKit() {
    }
}
