package space.sunqian.fj.io;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.annotation.Unmodifiable;

import java.io.Reader;
import java.nio.CharBuffer;
import java.util.List;

/**
 * This interface represents a char reader that reads char data as {@link CharChunk} from the data source, which may be
 * a char sequence or a stream.
 *
 * @author sunqian
 */
public interface CharReader extends RuntimeCloseable {

    /**
     * Wraps the given reader as a new {@link CharReader}.
     * <p>
     * The result's support is as follows:
     * <ul>
     *     <li>mark/reset: based on the reader;</li>
     *     <li>close: closes the reader;</li>
     *     <li>thread safety: no;</li>
     * </ul>
     *
     * @param src the given reader
     * @return the given reader as a new {@link CharReader}
     */
    static @Nonnull CharReader from(@Nonnull Reader src) {
        return from(src, IOKit.bufferSize());
    }

    /**
     * Wraps the given reader as a new {@link CharReader} with the given buffer size.
     * <p>
     * The result's support is as follows:
     * <ul>
     *     <li>mark/reset: based on the reader;</li>
     *     <li>close: closes the reader;</li>
     *     <li>thread safety: no;</li>
     * </ul>
     *
     * @param src        the given reader
     * @param bufferSize the given buffer size, must {@code > 0}
     * @return the given reader as a new {@link CharReader}
     * @throws IllegalArgumentException if the given buffer size {@code <= 0}
     */
    static @Nonnull CharReader from(@Nonnull Reader src, int bufferSize) throws IllegalArgumentException {
        return CharReaderBack.from(src, bufferSize);
    }

    /**
     * Wraps the given array as a new {@link CharReader}.
     * <p>
     * The content of the chunk returned from the {@link CharReader#read(int)} is shared with the array. Any changes to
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
     * @return the given array as a new {@link CharReader}
     */
    static @Nonnull CharReader from(char @Nonnull [] src) {
        return from(src, 0, src.length);
    }

    /**
     * Wraps a specified length of data from the given array, starting at the specified offset, as a new
     * {@link CharReader}.
     * <p>
     * The content of the chunk returned from the {@link CharReader#read(int)} is shared with the array. Any changes to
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
     * @return the given array as a new {@link CharReader}
     * @throws IndexOutOfBoundsException if the bounds arguments are out of bounds
     */
    static @Nonnull CharReader from(char @Nonnull [] src, int off, int len) throws IndexOutOfBoundsException {
        return CharReaderBack.from(src, off, len);
    }

    /**
     * Wraps the given char sequence as a new {@link CharReader}.
     * <p>
     * The content of the chunk returned from the {@link CharReader#read(int)} is shared with the char sequence. Any
     * changes in the char sequence will be reflected to the chunk's content, but not vice versa.
     * <p>
     * The result's support is as follows:
     * <ul>
     *     <li>mark/reset: supported;</li>
     *     <li>close: invoking has no effect;</li>
     *     <li>thread safety: no;</li>
     * </ul>
     *
     * @param src the char sequence
     * @return the char sequence as a new {@link CharReader}
     */
    static @Nonnull CharReader from(@Nonnull CharSequence src) {
        return from(src, 0, src.length());
    }

    /**
     * Wraps the given char sequence, starting at the specified start index inclusive and ending at the specified end
     * index exclusive, as a new {@link CharReader}.
     * <p>
     * The content of the chunk returned from the {@link CharReader#read(int)} is shared with the char sequence. Any
     * changes in the char sequence will be reflected to the chunk's content, but not vice versa.
     * <p>
     * The result's support is as follows:
     * <ul>
     *     <li>mark/reset: supported;</li>
     *     <li>close: invoking has no effect;</li>
     *     <li>thread safety: no;</li>
     * </ul>
     *
     * @param src   the given char sequence
     * @param start the specified start index inclusive
     * @param end   the specified end index exclusive
     * @return the given char sequence as a new {@link CharReader}
     * @throws IndexOutOfBoundsException if the bounds arguments are out of bounds
     */
    static @Nonnull CharReader from(@Nonnull CharSequence src, int start, int end) throws IndexOutOfBoundsException {
        return CharReaderBack.from(src, start, end);
    }

    /**
     * Wraps the given buffer as a new {@link CharReader}.
     * <p>
     * The content of the chunk returned from the {@link CharReader#read(int)} is shared with the buffer. Any changes to
     * the chunk's content will be reflected in the buffer (if it is writable), and vice versa.
     * <p>
     * The reader reads and skips from the buffer's current position and advances the buffer's position accordingly.
     * Marking and resetting the reader use the buffer's mark and reset. The buffer's limit and capacity are not
     * changed.
     * <p>
     * The result's support is as follows:
     * <ul>
     *     <li>mark/reset: supported;</li>
     *     <li>close: invoking has no effect;</li>
     *     <li>thread safety: no;</li>
     * </ul>
     *
     * @param src the given buffer
     * @return the given buffer as a new {@link CharReader}
     */
    static @Nonnull CharReader from(@Nonnull CharBuffer src) {
        return CharReaderBack.from(src);
    }

    /**
     * Returns the number of chars this reader is ready to read, possibly {@code 0}.
     * <p>
     * Note some data sources are unpredictable, so even if this method returns {@code 0}, it does not necessarily mean
     * that there is no data can be read immediately
     *
     * @return the number of chars this reader is ready to read, possibly {@code 0}
     * @throws IORuntimeException if an I/O error occurs
     */
    int available() throws IORuntimeException;

    /**
     * Reads and returns the next specified length of data chunk. This method reads continuously until the read number
     * reaches the specified length or reaches the end of this reader. It never returns {@code null}, but can return an
     * empty chunk.
     * <p>
     * If the specified length is {@code 0}, returns an empty chunk immediately without reading.
     * <p>
     * The content of the returned chunk may be shared with the data source, depends on the implementation, such as the
     * instances obtained from the {@link #from(char[])}, {@link #from(char[], int, int)}, {@link #from(CharSequence)},
     * {@link #from(CharSequence, int, int)} and {@link #from(CharBuffer)}.
     * <p>
     * Note this method may allocate the specified length of space, and the excessive length may cause out of memory.
     *
     * @param len the specified length to read, must {@code >= 0}
     * @return the next data chunk
     * @throws IllegalArgumentException if the specified length {@code < 0}
     * @throws IORuntimeException       if an I/O error occurs
     */
    @Nonnull
    CharChunk read(int len) throws IllegalArgumentException, IORuntimeException;

    /**
     * Reads all remaining data from this reader and returns it as a buffer. This method reads continuously until it
     * reaches the end of this reader. It may return {@code null} if the reader has already reached the end of the
     * source
     * and no data is read.
     * <p>
     * The returned buffer's position is {@code 0} and its limit is the number of remaining chars. Its position and
     * limit are independent of this reader and of the original data source; advancing either later does not change
     * them.
     * <p>
     * The content of the returned buffer may be shared with the data source, depending on the implementation: such as
     * the instances obtained from {@link #from(char[])}, {@link #from(char[], int, int)}, {@link #from(CharSequence)},
     * {@link #from(CharSequence, int, int)} and {@link #from(CharBuffer)} may share content, while readers obtained
     * from {@link #from(Reader)} allocate a new buffer. Where the content is shared, changes to the source content may
     * be reflected in the returned buffer.
     *
     * @return all remaining data as a buffer, or {@code null} if no data is read
     * @throws IORuntimeException if an I/O error occurs
     */
    @Nullable
    CharBuffer readAll() throws IORuntimeException;

    /**
     * Skips the next specified length of data chunk. This method skips continuously until the skipped number reaches
     * the specified length or reaches the end of this reader.
     * <p>
     * If the specified length is {@code 0}, returns {@code 0} immediately without skipping.
     * <p>
     * If a bound {@link CharRecorder} is recording skipped data, this method consumes and copies the skipped data
     * through this reader; this can be slower or block where a plain skip does not.
     *
     * @param len the specified length to skip, must {@code >= 0}
     * @return the actual skipped length
     * @throws IllegalArgumentException if the specified length {@code < 0}
     * @throws IORuntimeException       if an I/O error occurs
     */
    long skip(long len) throws IllegalArgumentException, IORuntimeException;

    /**
     * Reads all data into the specified appender, until it reaches the end of this reader, returns the actual number of
     * chars read.
     * <p>
     * If it reaches the end of this reader and no data is read, returns {@code -1}.
     * <p>
     * This method does not flush the destination.
     *
     * @param dst the specified appender
     * @return the actual number of chars read, or {@code -1} if it reaches the end of this reader and no data is
     * read
     * @throws IORuntimeException if an I/O error occurs
     */
    long readTo(@Nonnull Appendable dst) throws IORuntimeException;

    /**
     * Reads a specified length of data into the specified appender, until the read number reaches the specified length
     * or reaches the end of this reader, returns the actual number of chars read.
     * <p>
     * If the specified length is {@code 0}, returns {@code 0} without reading; if it reaches the end of this reader and
     * no
     * data is read, returns {@code -1}.
     * <p>
     * This method does not flush the destination.
     *
     * @param dst the specified appender
     * @param len the specified length, must {@code >= 0}
     * @return the actual number of chars read, or {@code -1} if it reaches the end of this reader and no data is
     * read
     * @throws IllegalArgumentException if the specified length is illegal
     * @throws IORuntimeException       if an I/O error occurs
     */
    long readTo(@Nonnull Appendable dst, long len) throws IllegalArgumentException, IORuntimeException;

    /**
     * Reads data from this reader into the destination array, until the read number reaches the array's length or
     * reaches the end of this reader, and returns the actual number of chars read.
     * <p>
     * If the array's length is {@code 0}, returns {@code 0} without reading. If it reaches the end of this reader and
     * no
     * data is read, returns {@code -1}.
     *
     * @param dst the destination array
     * @return the actual number of chars read, or {@code -1} if it reaches the end of this reader and no data is
     * read
     * @throws IORuntimeException if an I/O error occurs
     */
    int readTo(char @Nonnull [] dst) throws IORuntimeException;

    /**
     * Reads a specified length of data from this reader into the destination array, starting at the specified offset,
     * until the read number reaches the specified length or reaches the end of this reader, and returns the actual
     * number of chars read.
     * <p>
     * If the specified length is {@code 0}, returns {@code 0} without reading. If it reaches the end of this reader and
     * no
     * data is read, returns {@code -1}.
     *
     * @param dst the destination array
     * @param off the specified offset of the array
     * @param len the specified length to read
     * @return the actual number of chars read, or {@code -1} if it reaches the end of this reader and no data is
     * read
     * @throws IndexOutOfBoundsException if the arguments are out of bounds
     * @throws IORuntimeException        if an I/O error occurs
     */
    int readTo(char @Nonnull [] dst, int off, int len) throws IndexOutOfBoundsException, IORuntimeException;

    /**
     * Reads data from this reader into the destination buffer, until it reaches the end of this reader or buffer, and
     * returns the actual number of chars read.
     * <p>
     * If the destination buffer's remaining is {@code 0}, returns {@code 0} without reading; if it reaches the end of
     * this
     * this reader and no data is read, returns {@code -1}.
     * <p>
     * The buffer's position increments by the actual read number.
     *
     * @param dst the destination buffer, must be writable
     * @return the actual number of chars read, or {@code -1} if it reaches the end of this reader and no data is
     * read
     * @throws IORuntimeException if an I/O error occurs
     */
    int readTo(@Nonnull CharBuffer dst) throws IORuntimeException;

    /**
     * Reads a specified length of data from this reader into the destination buffer, until the read number reaches the
     * specified length or reaches the end of this reader or buffer, and returns the actual number of chars read.
     * <p>
     * If the specified length or destination buffer's remaining is {@code 0}, returns {@code 0} without reading; if
     * it reaches the end of this reader and no data is read, returns {@code -1}.
     * <p>
     * The buffer's position increments by the actual read number.
     *
     * @param dst the specified buffer, must be writable
     * @param len the specified length, must {@code >= 0}
     * @return the actual number of chars read, or {@code -1} if it reaches the end of this reader and no data is
     * read
     * @throws IllegalArgumentException if the specified read length is illegal
     * @throws IORuntimeException       if an I/O error occurs
     */
    int readTo(@Nonnull CharBuffer dst, int len) throws IllegalArgumentException, IORuntimeException;

    /**
     * Reads and returns the next specified length of data chunk. This method reads continuously until the read number
     * reaches the specified length or no data is immediately available. It never returns {@code null}, but can return
     * an empty chunk.
     * <p>
     * If the specified length is {@code 0}, returns an empty chunk immediately without reading.
     * <p>
     * The content of the returned chunk may be shared with the data source, depends on the implementation, such as the
     * instances obtained from the {@link #from(char[])}, {@link #from(char[], int, int)}, {@link #from(CharSequence)},
     * {@link #from(CharSequence, int, int)} and {@link #from(CharBuffer)}.
     * <p>
     * Note this method may allocate the specified length of space, and the excessive length may cause out of memory.
     *
     * @param len the specified length to read, must {@code >= 0}
     * @return the next data chunk
     * @throws IllegalArgumentException if the specified length {@code < 0}
     * @throws IORuntimeException       if an I/O error occurs
     */
    @Nonnull
    CharChunk readAvailable(int len) throws IllegalArgumentException, IORuntimeException;

    /**
     * Reads and returns the next available data chunk. This method reads continuously until no data is immediately
     * available. It never returns {@code null}, but can return an empty chunk.
     * <p>
     * The content of the returned chunk may be shared with the data source, depends on the implementation, such as the
     * instances obtained from the {@link #from(char[])}, {@link #from(char[], int, int)} and
     * {@link #from(CharBuffer)}.
     *
     * @return the next available data chunk
     * @throws IORuntimeException if an I/O error occurs
     */
    @Nonnull
    CharChunk readAvailable() throws IORuntimeException;

    /**
     * Reads available data into the specified appender, until no data is immediately available, returns the actual
     * number of chars read.
     * <p>
     * If it reaches the end of this reader and no data is read, returns {@code -1}.
     * <p>
     * This method does not flush the destination.
     *
     * @param dst the specified appender
     * @return the actual number of chars read, possibly {@code 0}, or {@code -1} if it reaches the end of this
     * reader
     * and no data is read
     * @throws IORuntimeException if an I/O error occurs
     */
    long availableTo(@Nonnull Appendable dst) throws IORuntimeException;

    /**
     * Reads a specified length of data into the specified appender, until the read number reaches the specified length
     * or no data is immediately available, returns the actual number of chars read.
     * <p>
     * If the specified length is {@code 0}, returns {@code 0} without reading; if it reaches the end of this reader and
     * no
     * data is read, returns {@code -1}.
     * <p>
     * This method does not flush the destination.
     *
     * @param dst the specified appender
     * @param len the specified length, must {@code >= 0}
     * @return the actual number of chars read, possibly {@code 0}, or {@code -1} if it reaches the end of this
     * reader
     * and no data is read
     * @throws IllegalArgumentException if the specified length is illegal
     * @throws IORuntimeException       if an I/O error occurs
     */
    long availableTo(@Nonnull Appendable dst, long len) throws IllegalArgumentException, IORuntimeException;

    /**
     * Reads available data from this reader into the destination array, until the read number reaches the array's
     * length
     * or no data is immediately available, and returns the actual number of chars read.
     * <p>
     * If the array's length is {@code 0}, returns {@code 0} without reading. If it reaches the end of this reader and
     * no
     * data is read, returns {@code -1}.
     *
     * @param dst the destination array
     * @return the actual number of chars read, possibly {@code 0}, or {@code -1} if it reaches the end of this
     * reader
     * and no data is read
     * @throws IORuntimeException if an I/O error occurs
     */
    int availableTo(char @Nonnull [] dst) throws IORuntimeException;

    /**
     * Reads a specified length of data from this reader into the destination array, starting at the specified offset,
     * until the read number reaches the specified length or no data is immediately available, and returns the actual
     * number of chars read.
     * <p>
     * If the specified length is {@code 0}, returns {@code 0} without reading. If it reaches the end of this reader and
     * no
     * data is read, returns {@code -1}.
     *
     * @param dst the destination array
     * @param off the specified offset of the array
     * @param len the specified length to read
     * @return the actual number of chars read, possibly {@code 0}, or {@code -1} if it reaches the end of this
     * reader
     * and no data is read
     * @throws IndexOutOfBoundsException if the arguments are out of bounds
     * @throws IORuntimeException        if an I/O error occurs
     */
    int availableTo(char @Nonnull [] dst, int off, int len) throws IndexOutOfBoundsException, IORuntimeException;

    /**
     * Reads available data from this reader into the destination buffer, until it reaches the end of the buffer or no
     * data
     * is immediately available, and returns the actual number of chars read.
     * <p>
     * If the destination buffer's remaining is {@code 0}, returns {@code 0} without reading; if it reaches the end of
     * this
     * this reader and no data is read, returns {@code -1}.
     * <p>
     * The buffer's position increments by the actual read number.
     *
     * @param dst the destination buffer, must be writable
     * @return the actual number of chars read, possibly {@code 0}, or {@code -1} if it reaches the end of this
     * reader
     * and no data is read
     * @throws IORuntimeException if an I/O error occurs
     */
    int availableTo(@Nonnull CharBuffer dst) throws IORuntimeException;

    /**
     * Reads a specified length of data from this reader into the destination buffer, until the read number reaches the
     * specified length or reaches the end of the buffer or no data is immediately available, and returns the actual
     * number of chars read.
     * <p>
     * If the specified length or destination buffer's remaining is {@code 0}, returns {@code 0} without reading; if
     * it reaches the end of this reader and no data is read, returns {@code -1}.
     * <p>
     * The buffer's position increments by the actual read number.
     *
     * @param dst the specified buffer, must be writable
     * @param len the specified length, must {@code >= 0}
     * @return the actual number of chars read, possibly {@code 0}, or {@code -1} if it reaches the end of this
     * reader
     * and no data is read
     * @throws IllegalArgumentException if the specified read length is illegal
     * @throws IORuntimeException       if an I/O error occurs
     */
    int availableTo(@Nonnull CharBuffer dst, int len) throws IllegalArgumentException, IORuntimeException;

    /**
     * Creates and binds a new {@link CharRecorder} to this reader, and returns it. The recorder records data consumed
     * by subsequent read and skip operations on this reader until it is closed or this reader is closed. Each call
     * creates an independent recorder, and a reader can have multiple bound recorders at the same time.
     * <p>
     * By default, the recorder records data returned by read operations, does not record skipped data, and has its
     * global recording switch enabled. Recording copies the consumed data and does not change the data returned to
     * callers.
     *
     * @return a new recorder bound to this reader
     */
    @Nonnull
    CharRecorder record();

    /**
     * Returns an unmodifiable snapshot of the recorders currently bound to this reader, in the order they were created.
     * Recorders that were closed, or were closed because this reader was closed, are not included. Later binding or
     * closing of recorders does not affect the returned snapshot.
     *
     * @return an unmodifiable snapshot of the recorders currently bound to this reader
     */
    @Nonnull
    @Unmodifiable
    List<@Nonnull CharRecorder> recorders();

    /**
     * Returns whether this reader supports the {@link #mark()} and {@link #reset()} methods.
     *
     * @return whether this reader supports the {@link #mark()} and {@link #reset()} methods
     */
    boolean markSupported();

    /**
     * Marks the current position in this reader. This method can be used to mark a position for later {@link #reset()}.
     *
     * @throws IORuntimeException if an I/O error occurs
     */
    void mark() throws IORuntimeException;

    /**
     * Resets this reader to the last marked position by {@link #mark()}. This method can be used to re-read the data
     * from last marked position.
     *
     * @throws IORuntimeException if an I/O error occurs
     */
    void reset() throws IORuntimeException;

    /**
     * Closes this reader and the data source if the data source is closable, and closes all recorders currently bound
     * to this reader. The bound recorders are closed even if closing the data source fails. If this reader is already
     * closed, this method has no effect.
     *
     * @throws IORuntimeException if an I/O error occurs
     */
    @Override
    void close() throws IORuntimeException;

    /**
     * Wraps this reader as a new {@link CharReader} of which readable number is limited to the specified limit. The
     * returned reader has the same read and content-sharing behavior as this reader, except that it reads at most the
     * specified number of chars.
     * <p>
     * The result's support is as follows:
     * <ul>
     *     <li>mark/reset: based on this reader;</li>
     *     <li>close: closes this reader;</li>
     *     <li>thread safety: no;</li>
     * </ul>
     *
     * @param limit the specified limit, must {@code >= 0}
     * @return this reader as a new {@link CharReader} of which readable number is limited to the specified limit
     * @throws IllegalArgumentException if the limit argument is negative
     */
    @Nonnull
    CharReader limited(long limit) throws IllegalArgumentException;

    /**
     * Returns an instance of {@link Reader} that represents this reader. Its content and status are shared with this
     * reader.
     * <p>
     * The result's support is as follows:
     * <ul>
     *     <li>mark/reset: based on this reader;</li>
     *     <li>close: closes this reader;</li>
     *     <li>thread safety: no;</li>
     * </ul>
     *
     * @return an instance of {@link Reader} that represents this reader. Its content and status are shared with this
     * reader
     */
    default @Nonnull Reader asReader() {
        return CharReaderBack.asReader(this);
    }
}
