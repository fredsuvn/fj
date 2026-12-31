package space.sunqian.fj.io;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.RetainedParam;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.ByteBuffer;
import java.nio.channels.WritableByteChannel;

/**
 * This interface represents a byte writer that writes byte data to a destination, which may be an array, buffer,
 * stream or channel. All write operations write the complete passed data or throw an {@link IORuntimeException};
 * they do not flush or close the destination automatically.
 *
 * @author sunqian
 */
public interface ByteWriter extends RuntimeCloseable {

    /**
     * Wraps the given stream as a new {@link ByteWriter}.
     * <p>
     * The result's support is as follows:
     * <ul>
     *     <li>capacity: determined by the stream;</li>
     *     <li>flush: flushes the stream;</li>
     *     <li>close: closes the stream;</li>
     *     <li>thread safety: no;</li>
     * </ul>
     *
     * @param dst the destination stream
     * @return the destination stream as a new {@link ByteWriter}
     */
    static @Nonnull ByteWriter from(@Nonnull @RetainedParam OutputStream dst) {
        return ByteWriterBack.from(dst);
    }

    /**
     * Wraps the given writable channel as a new {@link ByteWriter}.
     * <p>
     * The result's support is as follows:
     * <ul>
     *     <li>capacity: determined by the channel, which must support blocking writes;</li>
     *     <li>flush: invoking has no effect;</li>
     *     <li>close: closes the channel;</li>
     *     <li>thread safety: no;</li>
     * </ul>
     *
     * @param dst the destination channel
     * @return the destination channel as a new {@link ByteWriter}
     */
    static @Nonnull ByteWriter from(@Nonnull @RetainedParam WritableByteChannel dst) {
        return ByteWriterBack.from(dst);
    }

    /**
     * Wraps the given buffer as a new {@link ByteWriter}. The result writes into the remaining space and advances the
     * buffer's position. The buffer must be writable.
     * <p>
     * The result's support is as follows:
     * <ul>
     *     <li>capacity: remaining space of the buffer;</li>
     *     <li>flush: invoking has no effect;</li>
     *     <li>close: invoking has no effect;</li>
     *     <li>thread safety: no;</li>
     * </ul>
     *
     * @param dst the destination buffer
     * @return the destination buffer as a new {@link ByteWriter}
     */
    static @Nonnull ByteWriter from(@Nonnull @RetainedParam ByteBuffer dst) {
        return ByteWriterBack.from(dst);
    }

    /**
     * Wraps the given array as a new {@link ByteWriter}. The result writes into the array from index {@code 0}.
     * <p>
     * The result's support is as follows:
     * <ul>
     *     <li>capacity: length of the array;</li>
     *     <li>flush: invoking has no effect;</li>
     *     <li>close: invoking has no effect;</li>
     *     <li>thread safety: no;</li>
     * </ul>
     *
     * @param dst the destination array
     * @return the destination array as a new {@link ByteWriter}
     */
    static @Nonnull ByteWriter from(byte @Nonnull @RetainedParam [] dst) {
        return from(dst, 0, dst.length);
    }

    /**
     * Wraps a range of the given array as a new {@link ByteWriter}. The result writes into the array starting at the
     * given offset up to the given length.
     * <p>
     * The result's support is as follows:
     * <ul>
     *     <li>capacity: the specified length;</li>
     *     <li>flush: invoking has no effect;</li>
     *     <li>close: invoking has no effect;</li>
     *     <li>thread safety: no;</li>
     * </ul>
     *
     * @param dst the destination array
     * @param off the start offset in the array
     * @param len the maximum number of bytes to write
     * @return the destination array range as a new {@link ByteWriter}
     * @throws IndexOutOfBoundsException if the range is out of bounds
     */
    static @Nonnull ByteWriter from(
        byte @Nonnull @RetainedParam [] dst, int off, int len
    ) throws IndexOutOfBoundsException {
        return ByteWriterBack.from(dst, off, len);
    }

    /**
     * Writes the given byte.
     *
     * @param data the byte to write
     * @throws IORuntimeException if an I/O error occurs or the destination has no remaining space
     */
    void write(byte data) throws IORuntimeException;

    /**
     * Writes the bytes from the given array.
     *
     * @param src the bytes to write
     * @throws IORuntimeException if an I/O error occurs or the destination has insufficient remaining space
     */
    default void write(byte @Nonnull [] src) throws IORuntimeException {
        write(src, 0, src.length);
    }

    /**
     * Writes the specified range of bytes from the given array.
     *
     * @param src the bytes to write
     * @param off the start offset in the array
     * @param len the number of bytes to write
     * @throws IndexOutOfBoundsException if the range is out of bounds
     * @throws IORuntimeException       if an I/O error occurs or the destination has insufficient remaining space
     */
    void write(byte @Nonnull [] src, int off, int len) throws IndexOutOfBoundsException, IORuntimeException;

    /**
     * Writes the remaining bytes of the given buffer and advances its position by the number of bytes written. The
     * buffer may be read-only.
     *
     * @param src the bytes to write
     * @throws IORuntimeException if an I/O error occurs or the destination has insufficient remaining space
     */
    void write(@Nonnull ByteBuffer src) throws IORuntimeException;

    /**
     * Writes the remaining content of the given chunk and advances the position of its data buffer. The chunk's
     * {@link ByteChunk#end()} flag has no effect on this writer.
     *
     * @param chunk the chunk to write
     * @throws IORuntimeException if an I/O error occurs or the destination has insufficient remaining space
     */
    default void write(@Nonnull ByteChunk chunk) throws IORuntimeException {
        write(chunk.data());
    }

    /**
     * Returns a writer that shares this writer's destination but accepts at most the specified number of bytes through
     * the returned view. A write that would exceed the remaining limit throws {@link IORuntimeException} without
     * writing any data. The returned writer's {@link #flush()} and {@link #close()} delegate to this writer.
     *
     * @param limit the maximum number of bytes writable through the returned view, must {@code >= 0}
     * @return a limited writer sharing this writer's destination
     * @throws IllegalArgumentException if the limit is negative
     */
    default @Nonnull ByteWriter limited(long limit) throws IllegalArgumentException {
        return ByteWriterBack.limited(this, limit);
    }

    /**
     * Returns an {@link OutputStream} that shares this writer's destination and state. The returned stream delegates
     * writes, flush and close to this writer and wraps any {@link IORuntimeException} in an {@link IOException}.
     *
     * @return an {@link OutputStream} backed by this writer
     */
    default @Nonnull OutputStream asOutputStream() {
        return ByteWriterBack.asOutputStream(this);
    }

    /**
     * Flushes the destination where supported.
     *
     * @throws IORuntimeException if an I/O error occurs
     */
    void flush() throws IORuntimeException;

    /**
     * Closes the destination if it is closable. If this writer is a buffer or array writer, invoking this method has no
     * effect.
     *
     * @throws IORuntimeException if an I/O error occurs
     */
    @Override
    void close() throws IORuntimeException;
}
