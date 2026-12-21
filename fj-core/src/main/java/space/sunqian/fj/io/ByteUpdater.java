package space.sunqian.fj.io;

import space.sunqian.annotation.Nonnull;

import java.nio.ByteBuffer;

/**
 * Provides a callback that updates a destination byte array with the result of processing a source byte array segment.
 * <p>
 * It is typically used to simplify processing between {@link ByteBuffer}s: there is no need to worry about whether the
 * {@link ByteBuffer} has an underlying array, because methods such as
 * {@link BufferKit#update(ByteBuffer, ByteBuffer, ByteUpdater)} handle it automatically.
 *
 * @author sunqian
 */
@FunctionalInterface
public interface ByteUpdater {

    /**
     * Updates the destination array with the result of processing the specified length of data from the source array
     * starting at the specified offset, and returns the number of bytes written.
     * <p>
     * Make sure that the bounds arguments are valid and the destination has enough space to write.
     *
     * @param src    the source array
     * @param srcOff the specified offset of the source array
     * @param len    the specified length of the source data
     * @param dst    the destination array
     * @param dstOff the specified offset of the destination array
     * @return the actual number of bytes written
     * @throws Exception if any error occurs
     */
    int update(
        byte @Nonnull [] src, int srcOff, int len, byte @Nonnull [] dst, int dstOff
    ) throws Exception;

    /**
     * Updates the destination buffer with the result of processing all remaining data of the source buffer, and returns
     * the number of bytes written. The position of the source buffer is incremented to its limit, and the position of
     * the destination buffer is incremented by the number of bytes written.
     * <p>
     * Make sure that the destination buffer is writable and has enough space to write.
     *
     * @param src the source buffer
     * @param dst the destination buffer, must be writable
     * @return the actual number of bytes written
     * @throws Exception if any error occurs
     */
    default int update(@Nonnull ByteBuffer src, @Nonnull ByteBuffer dst) throws Exception {
        return BufferKit.update0(src, dst, this);
    }
}
