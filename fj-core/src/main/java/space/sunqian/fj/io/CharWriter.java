package space.sunqian.fj.io;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.RetainedParam;

import java.io.IOException;
import java.io.Writer;
import java.nio.CharBuffer;

/**
 * This interface represents a char writer that writes char data to a destination, which may be an array, buffer,
 * writer or appendable. All write operations write the complete passed data or throw an {@link IORuntimeException};
 * they do not flush or close the destination automatically.
 *
 * @author sunqian
 */
public interface CharWriter extends RuntimeCloseable {

    /**
     * Wraps the given writer as a new {@link CharWriter}.
     * <p>
     * The result's support is as follows:
     * <ul>
     *     <li>capacity: determined by the writer;</li>
     *     <li>flush: flushes the writer;</li>
     *     <li>close: closes the writer;</li>
     *     <li>thread safety: no;</li>
     * </ul>
     *
     * @param dst the destination writer
     * @return the destination writer as a new {@link CharWriter}
     */
    static @Nonnull CharWriter from(@Nonnull @RetainedParam Writer dst) {
        return CharWriterBack.from(dst);
    }

    /**
     * Wraps the given appendable as a new {@link CharWriter}.
     * <p>
     * The result's support is as follows:
     * <ul>
     *     <li>capacity: determined by the appendable;</li>
     *     <li>flush: invoking has no effect;</li>
     *     <li>close: invoking has no effect;</li>
     *     <li>thread safety: no;</li>
     * </ul>
     *
     * @param dst the destination appendable
     * @return the destination appendable as a new {@link CharWriter}
     */
    static @Nonnull CharWriter from(@Nonnull @RetainedParam Appendable dst) {
        return CharWriterBack.from(dst);
    }

    /**
     * Wraps the given buffer as a new {@link CharWriter}. The result writes into the remaining space and advances the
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
     * @return the destination buffer as a new {@link CharWriter}
     */
    static @Nonnull CharWriter from(@Nonnull @RetainedParam CharBuffer dst) {
        return CharWriterBack.from(dst);
    }

    /**
     * Wraps the given array as a new {@link CharWriter}. The result writes into the array from index {@code 0}.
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
     * @return the destination array as a new {@link CharWriter}
     */
    static @Nonnull CharWriter from(char @Nonnull @RetainedParam [] dst) {
        return from(dst, 0, dst.length);
    }

    /**
     * Wraps a range of the given array as a new {@link CharWriter}. The result writes into the array starting at the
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
     * @param len the maximum number of chars to write
     * @return the destination array range as a new {@link CharWriter}
     * @throws IndexOutOfBoundsException if the range is out of bounds
     */
    static @Nonnull CharWriter from(
        char @Nonnull @RetainedParam [] dst, int off, int len
    ) throws IndexOutOfBoundsException {
        return CharWriterBack.from(dst, off, len);
    }

    /**
     * Writes the given char.
     *
     * @param data the char to write
     * @throws IORuntimeException if an I/O error occurs or the destination has no remaining space
     */
    void write(char data) throws IORuntimeException;

    /**
     * Writes the chars from the given array.
     *
     * @param src the chars to write
     * @throws IORuntimeException if an I/O error occurs or the destination has insufficient remaining space
     */
    default void write(char @Nonnull [] src) throws IORuntimeException {
        write(src, 0, src.length);
    }

    /**
     * Writes the specified range of chars from the given array.
     *
     * @param src the chars to write
     * @param off the start offset in the array
     * @param len the number of chars to write
     * @throws IndexOutOfBoundsException if the range is out of bounds
     * @throws IORuntimeException       if an I/O error occurs or the destination has insufficient remaining space
     */
    void write(char @Nonnull [] src, int off, int len) throws IndexOutOfBoundsException, IORuntimeException;

    /**
     * Writes the chars from the given sequence.
     *
     * @param src the chars to write
     * @throws IORuntimeException if an I/O error occurs or the destination has insufficient remaining space
     */
    default void write(@Nonnull CharSequence src) throws IORuntimeException {
        write(src, 0, src.length());
    }

    /**
     * Writes the specified range of chars from the given sequence.
     *
     * @param src   the chars to write
     * @param start the start index inclusive
     * @param end   the end index exclusive
     * @throws IndexOutOfBoundsException if the range is out of bounds
     * @throws IORuntimeException       if an I/O error occurs or the destination has insufficient remaining space
     */
    void write(@Nonnull CharSequence src, int start, int end)
        throws IndexOutOfBoundsException, IORuntimeException;

    /**
     * Writes the remaining chars of the given buffer and advances its position by the number of chars written. The
     * buffer may be read-only.
     *
     * @param src the chars to write
     * @throws IORuntimeException if an I/O error occurs or the destination has insufficient remaining space
     */
    void write(@Nonnull CharBuffer src) throws IORuntimeException;

    /**
     * Writes the remaining content of the given chunk and advances the position of its data buffer. The chunk's
     * {@link CharChunk#end()} flag has no effect on this writer.
     *
     * @param chunk the chunk to write
     * @throws IORuntimeException if an I/O error occurs or the destination has insufficient remaining space
     */
    default void write(@Nonnull CharChunk chunk) throws IORuntimeException {
        write(chunk.data());
    }

    /**
     * Returns a writer that shares this writer's destination but accepts at most the specified number of chars through
     * the returned view. A write that would exceed the remaining limit throws {@link IORuntimeException} without
     * writing any data. The returned writer's {@link #flush()} and {@link #close()} delegate to this writer.
     *
     * @param limit the maximum number of chars writable through the returned view, must {@code >= 0}
     * @return a limited writer sharing this writer's destination
     * @throws IllegalArgumentException if the limit is negative
     */
    default @Nonnull CharWriter limited(long limit) throws IllegalArgumentException {
        return CharWriterBack.limited(this, limit);
    }

    /**
     * Returns a {@link Writer} that shares this writer's destination and state. The returned writer delegates writes,
     * append, flush and close to this writer and wraps any {@link IORuntimeException} in an {@link IOException}.
     *
     * @return a {@link Writer} backed by this writer
     */
    default @Nonnull Writer asWriter() {
        return CharWriterBack.asWriter(this);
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
