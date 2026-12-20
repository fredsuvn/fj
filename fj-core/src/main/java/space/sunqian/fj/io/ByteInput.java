package space.sunqian.fj.io;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;

import java.io.InputStream;
import java.io.OutputStream;
import java.nio.ByteBuffer;
import java.nio.channels.ReadableByteChannel;
import java.nio.channels.WritableByteChannel;

/**
 * This interface represents the byte data input to read byte data as {@link ByteChunk} from the data source, which may
 * be a byte sequence or a stream.
 *
 * @author sunqian
 */
public interface ByteInput extends RuntimeCloseable {

    /**
     * Wraps the given stream as a new {@link ByteInput}.
     * <p>
     * The result's support is as follows:
     * <ul>
     *     <li>mark/reset: based on the stream;</li>
     *     <li>close: closes the stream;</li>
     *     <li>thread safety: no;</li>
     * </ul>
     *
     * @param src the given stream
     * @return the given stream as a new {@link ByteInput}
     */
    static @Nonnull ByteInput from(@Nonnull InputStream src) {
        return from(src, IOKit.bufferSize());
    }

    /**
     * Wraps the given stream as a new {@link ByteInput} with the given buffer size.
     * <p>
     * The result's support is as follows:
     * <ul>
     *     <li>mark/reset: based on the stream;</li>
     *     <li>close: closes the stream;</li>
     *     <li>thread safety: no;</li>
     * </ul>
     *
     * @param src     the given stream
     * @param bufSize the given buffer size, must {@code > 0}
     * @return the given stream as a new {@link ByteInput}
     * @throws IllegalArgumentException if the given buffer size {@code <= 0}
     */
    static @Nonnull ByteInput from(@Nonnull InputStream src, int bufSize) throws IllegalArgumentException {
        return ByteInputBack.from(src, bufSize);
    }

    /**
     * Wraps the given channel as a new {@link ByteInput}.
     * <p>
     * The result's support is as follows:
     * <ul>
     *     <li>mark/reset: unsupported;</li>
     *     <li>close: closes the channel;</li>
     *     <li>thread safety: no;</li>
     * </ul>
     *
     * @param src the given channel
     * @return the given channel as a new {@link ByteInput}
     */
    static @Nonnull ByteInput from(@Nonnull ReadableByteChannel src) {
        return from(src, IOKit.bufferSize());
    }

    /**
     * Wraps the given channel as a new {@link ByteInput} with the given buffer size.
     * <p>
     * The result's support is as follows:
     * <ul>
     *     <li>mark/reset: unsupported;</li>
     *     <li>close: closes the channel;</li>
     *     <li>thread safety: no;</li>
     * </ul>
     *
     * @param src     the given channel
     * @param bufSize the given buffer size, must {@code > 0}
     * @return the given channel as a new {@link ByteInput}
     * @throws IllegalArgumentException if the given buffer size {@code <= 0}
     */
    static @Nonnull ByteInput from(@Nonnull ReadableByteChannel src, int bufSize) throws IllegalArgumentException {
        return ByteInputBack.from(src, bufSize);
    }

    /**
     * Wraps the given array as a new {@link ByteInput}.
     * <p>
     * The content of the chunk returned from the {@link ByteInput#read(int)} is shared with the array. Any changes to
     * the chunk's content will be reflected in the array, and vice versa.
     * <p>
     * The result's support is as follows:
     * <ul>
     *     <li>mark/reset: supported;</li>
     *     <li>close: invoking has no effect;</li>
     *     <li>thread safety: no;</li>
     * </ul>
     *
     * @param src the given array
     * @return the given array as a new {@link ByteInput}
     */
    static @Nonnull ByteInput from(byte @Nonnull [] src) {
        return from(src, 0, src.length);
    }

    /**
     * Wraps a specified length of data from the given array, starting at the specified offset, as a new
     * {@link ByteInput}.
     * <p>
     * The content of the chunk returned from the {@link ByteInput#read(int)} is shared with the array. Any changes to
     * the chunk's content will be reflected in the array, and vice versa.
     * <p>
     * The result's support is as follows:
     * <ul>
     *     <li>mark/reset: supported;</li>
     *     <li>close: invoking has no effect;</li>
     *     <li>thread safety: no;</li>
     * </ul>
     *
     * @param src the given array
     * @param off the specified offset
     * @param len the specified length
     * @return the given array as a new {@link ByteInput}
     * @throws IndexOutOfBoundsException if the bounds arguments are out of bounds
     */
    static @Nonnull ByteInput from(byte @Nonnull [] src, int off, int len) throws IndexOutOfBoundsException {
        return ByteInputBack.from(src, off, len);
    }

    /**
     * Wraps the given buffer as a new {@link ByteInput}.
     * <p>
     * The content of the chunk returned from the {@link ByteInput#read(int)} is shared with the array. Any changes to
     * the chunk's content will be reflected in the array (if it is not readonly), and vice versa.
     * <p>
     * The result's support is as follows:
     * <ul>
     *     <li>mark/reset: supported;</li>
     *     <li>close: invoking has no effect;</li>
     *     <li>thread safety: no;</li>
     * </ul>
     *
     * @param src the given buffer
     * @return the given buffer as a new {@link ByteInput}
     */
    static @Nonnull ByteInput from(@Nonnull ByteBuffer src) {
        return ByteInputBack.from(src);
    }

    /**
     * Returns the bytes number this input is ready to be read, may be {@code 0}.
     * <p>
     * Note some data sources are unpredictable, so even if this method returns {@code 0}, it does not necessarily mean
     * that there is no data can be read out immediately
     *
     * @return the bytes number this input is ready to be read, may be {@code 0}
     * @throws IORuntimeException if an I/O error occurs
     */
    int available() throws IORuntimeException;

    /**
     * Reads and returns the next specified length of data chunk. This method reads continuously until the read number
     * reaches the specified length or reaches the end of this input. It never returns {@code null}, but can return an
     * empty chunk.
     * <p>
     * If the specified length is {@code 0}, returns an empty chunk immediately without reading.
     * <p>
     * The content of the returned chunk may be shared with the data source, depends on the implementation, such as the
     * instances obtained from the {@link #from(byte[])}, {@link #from(byte[], int, int)} and
     * {@link #from(ByteBuffer)}.
     * <p>
     * Note this method may allocate the specified length of space, and the excessive length may cause out of memory.
     *
     * @param len the specified length to read, must {@code >= 0}
     * @return the next data chunk
     * @throws IllegalArgumentException if the specified length {@code < 0}
     * @throws IORuntimeException       if an I/O error occurs
     */
    @Nonnull
    ByteChunk read(int len) throws IllegalArgumentException, IORuntimeException;

    /**
     * Reads all remaining data from this input and returns it as a buffer. This method reads continuously until it
     * reaches the end of this input. It may return {@code null} if the input has already reached the end of the source
     * and no data is read.
     * <p>
     * The content of the returned buffer may be shared with the data source, depending on the implementation, such as
     * the instances obtained from {@link #from(byte[])}, {@link #from(byte[], int, int)} and
     * {@link #from(ByteBuffer)}.
     *
     * @return all remaining data as a buffer, or {@code null} if no data is read
     * @throws IORuntimeException if an I/O error occurs
     */
    @Nullable
    ByteBuffer readAll() throws IORuntimeException;

    /**
     * Skips the next specified length of data chunk. This method skips continuously until the skipped number reaches
     * the specified length or reaches the end of this input.
     * <p>
     * If the specified length is {@code 0}, returns {@code 0} immediately without skipping.
     *
     * @param len the specified length to skip, must {@code >= 0}
     * @return the actual skipped length
     * @throws IllegalArgumentException if the specified length {@code < 0}
     * @throws IORuntimeException       if an I/O error occurs
     */
    long skip(long len) throws IllegalArgumentException, IORuntimeException;

    /**
     * Reads all data into the specified output stream, until it reaches the end of this input, returns the actual
     * number
     * of bytes read to.
     * <p>
     * If it reaches the end of this input and no data is read, returns {@code -1}.
     * <p>
     * This method never invokes the {@link OutputStream#flush()} to force the backing buffer.
     *
     * @param dst the specified output stream
     * @return the actual number of bytes read to, or {@code -1} if it reaches the end of this input and no data is read
     * @throws IORuntimeException if an I/O error occurs
     */
    long readTo(@Nonnull OutputStream dst) throws IORuntimeException;

    /**
     * Reads a specified length of data into the specified output stream, until the read number reaches the specified
     * length or reaches the end of this input, returns the actual number of bytes read to.
     * <p>
     * If the specified length is {@code 0}, returns {@code 0} without reading; if it reaches the end of this input and
     * no
     * data is read, returns {@code -1}.
     * <p>
     * This method never invokes the {@link OutputStream#flush()} to force the backing buffer.
     *
     * @param dst the specified output stream
     * @param len the specified length, must {@code >= 0}
     * @return the actual number of bytes read to, or {@code -1} if it reaches the end of this input and no data is read
     * @throws IllegalArgumentException if the specified length is illegal
     * @throws IORuntimeException       if an I/O error occurs
     */
    long readTo(@Nonnull OutputStream dst, long len) throws IllegalArgumentException, IORuntimeException;

    /**
     * Reads all data into the specified output channel, until it reaches the end of this input, returns the actual
     * number
     * of bytes read to.
     * <p>
     * If it reaches the end of this input and no data is read, returns {@code -1}.
     * <p>
     * This method never invokes the {@link OutputStream#flush()} to force the backing buffer.
     *
     * @param dst the specified output channel
     * @return the actual number of bytes read to, or {@code -1} if it reaches the end of this input and no data is read
     * @throws IORuntimeException if an I/O error occurs
     */
    long readTo(@Nonnull WritableByteChannel dst) throws IORuntimeException;

    /**
     * Reads a specified length of data into the specified output channel, until the read number reaches the specified
     * length or reaches the end of this input, returns the actual number of bytes read to.
     * <p>
     * If the specified length is {@code 0}, returns {@code 0} without reading; if it reaches the end of this input and
     * no
     * data is read, returns {@code -1}.
     * <p>
     * This method never invokes the {@link OutputStream#flush()} to force the backing buffer.
     *
     * @param dst the specified output channel
     * @param len the specified length, must {@code >= 0}
     * @return the actual number of bytes read to, or {@code -1} if it reaches the end of this input and no data is read
     * @throws IllegalArgumentException if the specified length is illegal
     * @throws IORuntimeException       if an I/O error occurs
     */
    long readTo(@Nonnull WritableByteChannel dst, long len) throws IllegalArgumentException, IORuntimeException;

    /**
     * Reads data from this input into the destination array, until the read number reaches the array's length or
     * reaches the end of this input, and returns the actual number of bytes read to.
     * <p>
     * If the array's length is {@code 0}, returns {@code 0} without reading. If it reaches the end of this input and no
     * data is read, returns {@code -1}.
     *
     * @param dst the destination array
     * @return the actual number of bytes read to, or {@code -1} if it reaches the end of this input and no data is read
     * @throws IORuntimeException if an I/O error occurs
     */
    int readTo(byte @Nonnull [] dst) throws IORuntimeException;

    /**
     * Reads a specified length of data from this input into the destination array, starting at the specified offset,
     * until the read number reaches the specified length or reaches the end of this input, and returns the actual
     * number of bytes read to.
     * <p>
     * If the specified length is {@code 0}, returns {@code 0} without reading. If it reaches the end of this input and
     * no
     * data is read, returns {@code -1}.
     *
     * @param dst the destination array
     * @param off the specified offset of the array
     * @param len the specified length to read
     * @return the actual number of bytes read to, or {@code -1} if it reaches the end of this input and no data is read
     * @throws IndexOutOfBoundsException if the arguments are out of bounds
     * @throws IORuntimeException        if an I/O error occurs
     */
    int readTo(byte @Nonnull [] dst, int off, int len) throws IndexOutOfBoundsException, IORuntimeException;

    /**
     * Reads data from this input into the destination buffer, until it reaches the end of the input or buffer, and
     * returns
     * the actual number of bytes read to.
     * <p>
     * If the destination buffer's remaining is {@code 0}, returns {@code 0} without reading; if it reaches the end of
     * this
     * input and no data is read, returns {@code -1}.
     * <p>
     * The buffer's position increments by the actual read number.
     *
     * @param dst the destination buffer
     * @return the actual number of bytes read to, or {@code -1} if it reaches the end of this input and no data is read
     * @throws IORuntimeException if an I/O error occurs
     */
    int readTo(@Nonnull ByteBuffer dst) throws IORuntimeException;

    /**
     * Reads a specified length of data from this input into the destination buffer, until the read number reaches the
     * specified length or reaches the end of the input or buffer, and returns the actual number of bytes read to.
     * <p>
     * If the specified length or destination buffer's remaining is {@code 0}, returns {@code 0} without reading; if
     * reaches the end of this input and no data is read, returns {@code -1}.
     * <p>
     * The buffer's position increments by the actual read number.
     *
     * @param dst the specified buffer
     * @param len the specified length, must {@code >= 0}
     * @return the actual number of bytes read to, or {@code -1} if it reaches the end of this input and no data is read
     * @throws IllegalArgumentException if the specified read length is illegal
     * @throws IORuntimeException       if an I/O error occurs
     */
    int readTo(@Nonnull ByteBuffer dst, int len) throws IllegalArgumentException, IORuntimeException;

    /**
     * Reads and returns the next specified length of data chunk. This method reads continuously until the read number
     * reaches the specified length or no data is immediately available. It never returns {@code null}, but can return
     * an empty chunk.
     * <p>
     * If the specified length is {@code 0}, returns an empty chunk immediately without reading.
     * <p>
     * The content of the returned chunk may be shared with the data source, depends on the implementation, such as the
     * instances obtained from the {@link #from(byte[])}, {@link #from(byte[], int, int)} and
     * {@link #from(ByteBuffer)}.
     * <p>
     * Note this method may allocate the specified length of space, and the excessive length may cause out of memory.
     *
     * @param len the specified length to read, must {@code >= 0}
     * @return the next data chunk
     * @throws IllegalArgumentException if the specified length {@code < 0}
     * @throws IORuntimeException       if an I/O error occurs
     */
    @Nonnull
    ByteChunk readAvailable(int len) throws IllegalArgumentException, IORuntimeException;

    /**
     * Reads and returns the next available data chunk. This method reads continuously until no data is immediately
     * available. It never returns {@code null}, but can return an empty chunk.
     * <p>
     * The content of the returned chunk may be shared with the data source, depends on the implementation, such as the
     * instances obtained from the {@link #from(byte[])}, {@link #from(byte[], int, int)} and
     * {@link #from(ByteBuffer)}.
     *
     * @return the next available data chunk
     * @throws IORuntimeException if an I/O error occurs
     */
    @Nonnull
    ByteChunk readAvailable() throws IORuntimeException;

    /**
     * Reads available data into the specified output stream, until no data is immediately available, returns the actual
     * number of bytes read to.
     * <p>
     * If it reaches the end of this input and no data is read, returns {@code -1}.
     * <p>
     * This method never invokes the {@link OutputStream#flush()} to force the backing buffer.
     *
     * @param dst the specified output stream
     * @return the actual number of bytes read to, possibly {@code 0}, or {@code -1} if it reaches the end of this input
     * and no data is read
     * @throws IORuntimeException if an I/O error occurs
     */
    long drainTo(@Nonnull OutputStream dst) throws IORuntimeException;

    /**
     * Reads a specified length of data into the specified output stream, until the read number reaches the specified
     * length or no data is immediately available, returns the actual number of bytes read to.
     * <p>
     * If the specified length is {@code 0}, returns {@code 0} without reading; if it reaches the end of this input and
     * no
     * data is read, returns {@code -1}.
     * <p>
     * This method never invokes the {@link OutputStream#flush()} to force the backing buffer.
     *
     * @param dst the specified output stream
     * @param len the specified length, must {@code >= 0}
     * @return the actual number of bytes read to, possibly {@code 0}, or {@code -1} if it reaches the end of this input
     * and no data is read
     * @throws IllegalArgumentException if the specified length is illegal
     * @throws IORuntimeException       if an I/O error occurs
     */
    long drainTo(@Nonnull OutputStream dst, long len) throws IllegalArgumentException, IORuntimeException;

    /**
     * Reads available data into the specified output channel, until no data is immediately available, returns the
     * actual number of bytes read to.
     * <p>
     * If it reaches the end of this input and no data is read, returns {@code -1}.
     * <p>
     * This method never invokes the {@link OutputStream#flush()} to force the backing buffer.
     *
     * @param dst the specified output channel
     * @return the actual number of bytes read to, possibly {@code 0}, or {@code -1} if it reaches the end of this input
     * and no data is read
     * @throws IORuntimeException if an I/O error occurs
     */
    long drainTo(@Nonnull WritableByteChannel dst) throws IORuntimeException;

    /**
     * Reads a specified length of data into the specified output channel, until the read number reaches the specified
     * length or no data is immediately available, returns the actual number of bytes read to.
     * <p>
     * If the specified length is {@code 0}, returns {@code 0} without reading; if it reaches the end of this input and
     * no
     * data is read, returns {@code -1}.
     * <p>
     * This method never invokes the {@link OutputStream#flush()} to force the backing buffer.
     *
     * @param dst the specified output channel
     * @param len the specified length, must {@code >= 0}
     * @return the actual number of bytes read to, possibly {@code 0}, or {@code -1} if it reaches the end of this input
     * and no data is read
     * @throws IllegalArgumentException if the specified length is illegal
     * @throws IORuntimeException       if an I/O error occurs
     */
    long drainTo(@Nonnull WritableByteChannel dst, long len) throws IllegalArgumentException, IORuntimeException;

    /**
     * Reads available data from this input into the destination array, until the read number reaches the array's length
     * or no data is immediately available, and returns the actual number of bytes read to.
     * <p>
     * If the array's length is {@code 0}, returns {@code 0} without reading. If it reaches the end of this input and no
     * data is read, returns {@code -1}.
     *
     * @param dst the destination array
     * @return the actual number of bytes read to, possibly {@code 0}, or {@code -1} if it reaches the end of this input
     * and no data is read
     * @throws IORuntimeException if an I/O error occurs
     */
    int drainTo(byte @Nonnull [] dst) throws IORuntimeException;

    /**
     * Reads a specified length of data from this input into the destination array, starting at the specified offset,
     * until the read number reaches the specified length or no data is immediately available, and returns the actual
     * number of bytes read to.
     * <p>
     * If the specified length is {@code 0}, returns {@code 0} without reading. If it reaches the end of this input and
     * no
     * data is read, returns {@code -1}.
     *
     * @param dst the destination array
     * @param off the specified offset of the array
     * @param len the specified length to read
     * @return the actual number of bytes read to, possibly {@code 0}, or {@code -1} if it reaches the end of this input
     * and no data is read
     * @throws IndexOutOfBoundsException if the arguments are out of bounds
     * @throws IORuntimeException        if an I/O error occurs
     */
    int drainTo(byte @Nonnull [] dst, int off, int len) throws IndexOutOfBoundsException, IORuntimeException;

    /**
     * Reads available data from this input into the destination buffer, until it reaches the end of the buffer or no
     * data
     * is immediately available, and returns the actual number of bytes read to.
     * <p>
     * If the destination buffer's remaining is {@code 0}, returns {@code 0} without reading; if it reaches the end of
     * this
     * input and no data is read, returns {@code -1}.
     * <p>
     * The buffer's position increments by the actual read number.
     *
     * @param dst the destination buffer
     * @return the actual number of bytes read to, possibly {@code 0}, or {@code -1} if it reaches the end of this input
     * and no data is read
     * @throws IORuntimeException if an I/O error occurs
     */
    int drainTo(@Nonnull ByteBuffer dst) throws IORuntimeException;

    /**
     * Reads a specified length of data from this input into the destination buffer, until the read number reaches the
     * specified length or reaches the end of the buffer or no data is immediately available, and returns the actual
     * number of bytes read to.
     * <p>
     * If the specified length or destination buffer's remaining is {@code 0}, returns {@code 0} without reading; if
     * reaches the end of this input and no data is read, returns {@code -1}.
     * <p>
     * The buffer's position increments by the actual read number.
     *
     * @param dst the specified buffer
     * @param len the specified length, must {@code >= 0}
     * @return the actual number of bytes read to, possibly {@code 0}, or {@code -1} if it reaches the end of this input
     * and no data is read
     * @throws IllegalArgumentException if the specified read length is illegal
     * @throws IORuntimeException       if an I/O error occurs
     */
    int drainTo(@Nonnull ByteBuffer dst, int len) throws IllegalArgumentException, IORuntimeException;

    /**
     * Returns whether this input supports the {@link #mark()} and {@link #reset()} methods.
     *
     * @return whether this input supports the {@link #mark()} and {@link #reset()} methods
     */
    boolean markSupported();

    /**
     * Marks the current position in this input. This method can be used to mark a position for later {@link #reset()}.
     *
     * @throws IORuntimeException if an I/O error occurs
     */
    void mark() throws IORuntimeException;

    /**
     * Resets this input to the last marked position by {@link #mark()}. This method can be used to re-read the data
     * from last marked position.
     *
     * @throws IORuntimeException if an I/O error occurs
     */
    void reset() throws IORuntimeException;

    /**
     * Closes this input and the data source if the data source is closable. If this input is already closed, this
     * method has no effect.
     *
     * @throws IORuntimeException if an I/O error occurs
     */
    @Override
    void close() throws IORuntimeException;

    /**
     * Wraps this input as a new {@link ByteInput} of which readable number is limited to the specified limit. The
     * shareability of the content of the returned chunk inherits this input.
     * <p>
     * The result's support is as follows:
     * <ul>
     *     <li>mark/reset: based on this input;</li>
     *     <li>close: closes this input;</li>
     *     <li>thread safety: no;</li>
     * </ul>
     *
     * @param limit the specified limit, must {@code >= 0}
     * @return this input as a new {@link ByteInput} of which readable number is limited to the specified limit
     * @throws IllegalArgumentException if the limit argument is negative
     */
    @Nonnull
    ByteInput limited(long limit) throws IllegalArgumentException;

    /**
     * Returns an instance of {@link InputStream} that represents this input. Its content and status are shared with
     * this input.
     * <p>
     * The result's support is as follows:
     * <ul>
     *     <li>mark/reset: based on this input;</li>
     *     <li>close: closes this input;</li>
     *     <li>thread safety: no;</li>
     * </ul>
     *
     * @return an instance of {@link InputStream} that represents this input. Its content and status are shared with
     * this input
     */
    default @Nonnull InputStream asInputStream() {
        return ByteInputBack.asInputStream(this);
    }
}
