package space.sunqian.fj.io;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.fj.base.bytes.BytesBuilder;
import space.sunqian.fj.base.chars.CharsBuilder;
import space.sunqian.fj.base.chars.CharsKit;
import space.sunqian.fj.io.IOChecker.ReadChecker;

import java.io.Flushable;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.RandomAccessFile;
import java.io.Reader;
import java.io.Writer;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.channels.ReadableByteChannel;
import java.nio.channels.WritableByteChannel;
import java.nio.charset.Charset;
import java.util.Arrays;

/**
 * Utilities for IO. Some methods are provided by the default {@link ByteIO} and {@link CharIO} instances.
 *
 * @author sunqian
 */
public final class IOKit {

    /**
     * The default IO buffer size to use in this class: {@code 1024 * 8 = 8192}. And it is also the recommended IO
     * buffer size.
     */
    public static final int BUFFER_SIZE = DefaultIO.DEFAULT_BUFFER_SIZE;

    // The default IO implementation.
    static final @Nonnull DefaultIO io = DefaultIO.DEFAULT;

    /**
     * Returns the recommended IO buffer size, typically is 1024 * 8 = 8192.
     *
     * @return the recommended IO buffer size
     */
    public static int bufferSize() {
        return BUFFER_SIZE;
    }

    /**
     * Reads all data from the input stream into a new array, continuing until it reaches the end of the input stream,
     * and
     * returns the array.
     * <p>
     * If it reaches the end of the input stream and no data is read, returns {@code null}.
     *
     * @param src the input stream
     * @return a new array containing the read data, or {@code null} if it reaches the end of the input stream and no
     * data
     * is read
     * @throws IORuntimeException if an I/O error occurs
     */
    public static byte @Nullable [] read(@Nonnull InputStream src) throws IORuntimeException {
        return io.read(src);
    }

    /**
     * Reads a specified length of data from the input stream into a new array, and returns the array. If the specified
     * length is {@code 0}, returns an empty array without reading. Otherwise, this method keeps reading until the read
     * number reaches the specified length or reaches the end of the input stream.
     * <p>
     * If it reaches the end of the input stream and no data is read, returns {@code null}.
     * <p>
     * Note this method will allocate a new array with the specified length, and the excessive length may cause out of
     * memory.
     *
     * @param src the input stream
     * @param len the specified read length, must {@code >= 0}
     * @return a new array containing the read data, or {@code null} if it reaches the end of the input stream and no
     * data
     * is read
     * @throws IllegalArgumentException if the specified read length is illegal
     * @throws IORuntimeException       if an I/O error occurs
     */
    public static byte @Nullable [] read(
        @Nonnull InputStream src, int len
    ) throws IllegalArgumentException, IORuntimeException {
        return io.read(src, len);
    }

    /**
     * Reads all data from the source channel into a new buffer, continuing until it reaches the end of the source
     * channel,
     * and returns the buffer. The new buffer's position is {@code 0} and limit equals its capacity.
     * <p>
     * If it reaches the end of the source channel and no data is read, returns {@code null}.
     *
     * @param src the source channel
     * @return a new buffer containing the read data, or {@code null} if it reaches the end of the source channel and no
     * data is read
     * @throws IORuntimeException if an I/O error occurs
     */
    public static @Nullable ByteBuffer read(@Nonnull ReadableByteChannel src) throws IORuntimeException {
        return io.read(src);
    }

    /**
     * Reads a specified length of data from the source channel into a new buffer, and returns the buffer. If the
     * specified length is {@code 0}, returns an empty buffer without reading. Otherwise, this method keeps reading
     * until the read number reaches the specified length or reaches the end of the source channel. The new buffer's
     * position is {@code 0} and limit equals its capacity.
     * <p>
     * If it reaches the end of the source channel and no data is read, returns {@code null}.
     * <p>
     * Note this method will allocate a new buffer with the specified length, and the excessive length may cause out of
     * memory.
     *
     * @param src the source channel
     * @param len the specified read length, must {@code >= 0}
     * @return a new buffer containing the read data, or {@code null} if it reaches the end of the source channel and
     * no data is read
     * @throws IllegalArgumentException if the specified read length is illegal
     * @throws IORuntimeException       if an I/O error occurs
     */
    public static @Nullable ByteBuffer read(
        @Nonnull ReadableByteChannel src, int len
    ) throws IllegalArgumentException, IORuntimeException {
        return io.read(src, len);
    }

    /**
     * Reads all data from the source channel into a new array, continuing until it reaches the end of the source
     * channel,
     * and returns the array.
     * <p>
     * If it reaches the end of the source channel and no data is read, returns {@code null}.
     *
     * @param src the source channel
     * @return a new array containing the read data, or {@code null} if it reaches the end of the source channel and no
     * data is read
     * @throws IORuntimeException if an I/O error occurs
     */
    public static byte @Nullable [] readBytes(@Nonnull ReadableByteChannel src) throws IORuntimeException {
        return io.readBytes(src);
    }

    /**
     * Reads a specified length of data from the source channel into a new array, and returns the array. If the
     * specified length is {@code 0}, returns an empty array without reading. Otherwise, this method keeps reading until
     * the read number reaches the specified length or reaches the end of the source channel.
     * <p>
     * If it reaches the end of the source channel and no data is read, returns {@code null}.
     * <p>
     * Note this method will allocate a new array with the specified length, and the excessive length may cause out of
     * memory.
     *
     * @param src the source channel
     * @param len the specified read length, must {@code >= 0}
     * @return a new array containing the read data, or {@code null} if it reaches the end of the source channel and no
     * data is read
     * @throws IllegalArgumentException if the specified read length is illegal
     * @throws IORuntimeException       if an I/O error occurs
     */
    public static byte @Nullable [] readBytes(
        @Nonnull ReadableByteChannel src, int len
    ) throws IllegalArgumentException, IORuntimeException {
        return io.readBytes(src, len);
    }

    /**
     * Reads data from the input stream into the output stream, until it reaches the end of the input stream, and
     * returns
     * the actual number of bytes read.
     * <p>
     * If it reaches the end of the input stream and no data is read, returns {@code -1}.
     *
     * @param src the input stream
     * @param dst the output stream
     * @return the actual number of bytes read, or {@code -1} if it reaches the end of the input stream and no data
     * is
     * read
     * @throws IORuntimeException if an I/O error occurs
     */
    public static long readTo(@Nonnull InputStream src, @Nonnull OutputStream dst) throws IORuntimeException {
        return io.readTo(src, dst);
    }

    /**
     * Reads a specified length of data from the input stream into the output stream, until the read number reaches the
     * specified length or reaches the end of the input stream, returns the actual number of bytes read.
     * <p>
     * If the specified length is {@code 0}, returns {@code 0} without reading; if it reaches the end of the input
     * stream
     * and no data is read, returns {@code -1}.
     *
     * @param src the input stream
     * @param dst the output stream
     * @param len the specified length, must {@code >= 0}
     * @return the actual number of bytes read, or {@code -1} if it reaches the end of the input stream and no data
     * is
     * read
     * @throws IllegalArgumentException if the specified read length is illegal
     * @throws IORuntimeException       if an I/O error occurs
     */
    public static long readTo(
        @Nonnull InputStream src, @Nonnull OutputStream dst, long len
    ) throws IllegalArgumentException, IORuntimeException {
        return io.readTo(src, dst, len);
    }

    /**
     * Reads data from the input stream into the output channel, until it reaches the end of the input stream, and
     * returns
     * the actual number of bytes read.
     * <p>
     * If it reaches the end of the input stream and no data is read, returns {@code -1}.
     *
     * @param src the input stream
     * @param dst the output channel
     * @return the actual number of bytes read, or {@code -1} if it reaches the end of the input stream and no data
     * is
     * read
     * @throws IORuntimeException if an I/O error occurs
     */
    public static long readTo(@Nonnull InputStream src, @Nonnull WritableByteChannel dst) throws IORuntimeException {
        return io.readTo(src, dst);
    }

    /**
     * Reads a specified length of data from the input stream into the output channel, until the read number reaches the
     * specified length or reaches the end of the input stream, returns the actual number of bytes read.
     * <p>
     * If the specified length is {@code 0}, returns {@code 0} without reading; if it reaches the end of the input
     * stream
     * and no data is read, returns {@code -1}.
     *
     * @param src the input stream
     * @param dst the output channel
     * @param len the specified length, must {@code >= 0}
     * @return the actual number of bytes read, or {@code -1} if it reaches the end of the input stream and no data
     * is
     * read
     * @throws IllegalArgumentException if the specified read length is illegal
     * @throws IORuntimeException       if an I/O error occurs
     */
    public static long readTo(
        @Nonnull InputStream src, @Nonnull WritableByteChannel dst, long len
    ) throws IllegalArgumentException, IORuntimeException {
        return io.readTo(src, dst, len);
    }

    /**
     * Reads data from the input stream into the output stream, until it reaches the end of the input stream, and
     * returns
     * the actual number of bytes read.
     * <p>
     * If it reaches the end of the input stream and no data is read, returns {@code -1}.
     *
     * @param src the input stream
     * @param dst the output stream
     * @param buf the buffer used to read data
     * @return the actual number of bytes read, or {@code -1} if it reaches the end of the input stream and no data
     * is
     * read
     * @throws IllegalArgumentException if the specified buffer size is illegal
     * @throws IORuntimeException       if an I/O error occurs
     */
    public static long readTo(
        @Nonnull InputStream src, @Nonnull OutputStream dst, byte @Nonnull [] buf
    ) throws IllegalArgumentException, IORuntimeException {
        IOChecker.checkBufSize(buf.length);
        return readTo0(src, dst, buf, IOChecker.endChecker());
    }

    /**
     * Reads a specified length of data from the input stream into the output stream, until the read number reaches the
     * specified length or reaches the end of the input stream, returns the actual number of bytes read.
     * <p>
     * If the specified length is {@code 0}, returns {@code 0} without reading; if it reaches the end of the input
     * stream
     * and no data is read, returns {@code -1}.
     *
     * @param src the input stream
     * @param dst the output stream
     * @param len the specified length, must {@code >= 0}
     * @param buf the buffer used to read data
     * @return the actual number of bytes read, or {@code -1} if it reaches the end of the input stream and no data
     * is
     * read
     * @throws IllegalArgumentException if the specified read length or buffer size is illegal
     * @throws IORuntimeException       if an I/O error occurs
     */
    public static long readTo(
        @Nonnull InputStream src, @Nonnull OutputStream dst, long len, byte @Nonnull [] buf
    ) throws IllegalArgumentException, IORuntimeException {
        IOChecker.checkLen(len);
        IOChecker.checkBufSize(buf.length);
        return readTo0(src, dst, len, buf, IOChecker.endChecker());
    }

    /**
     * Reads data from the input stream into the output channel, until it reaches the end of the input stream, and
     * returns
     * the actual number of bytes read.
     * <p>
     * If it reaches the end of the input stream and no data is read, returns {@code -1}.
     *
     * @param src the input stream
     * @param dst the output channel
     * @param buf the buffer used to read data
     * @return the actual number of bytes read, or {@code -1} if it reaches the end of the input stream and no data
     * is
     * read
     * @throws IllegalArgumentException if the specified buffer size is illegal
     * @throws IORuntimeException       if an I/O error occurs
     */
    public static long readTo(
        @Nonnull InputStream src, @Nonnull WritableByteChannel dst, byte @Nonnull [] buf
    ) throws IllegalArgumentException, IORuntimeException {
        IOChecker.checkBufSize(buf.length);
        return readTo0(src, dst, buf, IOChecker.endChecker());
    }

    /**
     * Reads a specified length of data from the input stream into the output channel, until the read number reaches the
     * specified length or reaches the end of the input stream, returns the actual number of bytes read.
     * <p>
     * If the specified length is {@code 0}, returns {@code 0} without reading; if it reaches the end of the input
     * stream
     * and no data is read, returns {@code -1}.
     *
     * @param src the input stream
     * @param dst the output channel
     * @param len the specified length, must {@code >= 0}
     * @param buf the buffer used to read data
     * @return the actual number of bytes read, or {@code -1} if it reaches the end of the input stream and no data
     * is
     * read
     * @throws IllegalArgumentException if the specified read length or buffer size is illegal
     * @throws IORuntimeException       if an I/O error occurs
     */
    public static long readTo(
        @Nonnull InputStream src, @Nonnull WritableByteChannel dst, long len, byte @Nonnull [] buf
    ) throws IllegalArgumentException, IORuntimeException {
        IOChecker.checkLen(len);
        IOChecker.checkBufSize(buf.length);
        return readTo0(src, dst, len, buf, IOChecker.endChecker());
    }

    /**
     * Reads data from the input stream into the destination array, until the read number reaches the array's length or
     * reaches the end of the input stream, and returns the actual number of bytes read.
     * <p>
     * If the array's length is {@code 0}, returns {@code 0} without reading. If it reaches the end of the input stream
     * and
     * no data is read, returns {@code -1}.
     *
     * @param src the input stream
     * @param dst the destination array
     * @return the actual number of bytes read, or {@code -1} if it reaches the end of the input stream and no data
     * is
     * read
     * @throws IORuntimeException if an I/O error occurs
     */
    public static int readTo(@Nonnull InputStream src, byte @Nonnull [] dst) throws IORuntimeException {
        return io.readTo(src, dst);
    }

    /**
     * Reads a specified length of data from the input stream into the destination array, starting at the specified
     * offset, until the read number reaches the specified length or reaches the end of the input stream, and returns
     * the actual number of bytes read.
     * <p>
     * If the specified length is {@code 0}, returns {@code 0} without reading. If it reaches the end of the input
     * stream
     * and no data is read, returns {@code -1}.
     *
     * @param src the input stream
     * @param dst the destination array
     * @param off the specified offset of the array
     * @param len the specified length to read
     * @return the actual number of bytes read, or {@code -1} if it reaches the end of the input stream and no data
     * is
     * read
     * @throws IndexOutOfBoundsException if the arguments are out of bounds
     * @throws IORuntimeException        if an I/O error occurs
     */
    public static int readTo(
        @Nonnull InputStream src, byte @Nonnull [] dst, int off, int len
    ) throws IndexOutOfBoundsException, IORuntimeException {
        return io.readTo(src, dst, off, len);
    }

    /**
     * Reads data from the input stream into the destination buffer, until it reaches the end of the stream or buffer,
     * and
     * returns the actual number of bytes read.
     * <p>
     * If the destination buffer's remaining is {@code 0}, returns {@code 0} without reading; if it reaches the end of
     * the
     * input stream and no data is read, returns {@code -1}.
     * <p>
     * The buffer's position increments by the actual read number.
     *
     * @param src the input stream
     * @param dst the destination buffer, must be writable
     * @return the actual number of bytes read, or {@code -1} if it reaches the end of the input stream and no data
     * is
     * read
     * @throws IORuntimeException if an I/O error occurs
     */
    public static int readTo(@Nonnull InputStream src, @Nonnull ByteBuffer dst) throws IORuntimeException {
        return io.readTo(src, dst);
    }

    /**
     * Reads a specified length of data from the input stream into the destination buffer, until the read number reaches
     * the specified length or reaches the end of the stream or buffer, and returns the actual number of bytes read.
     * <p>
     * If the specified length or destination buffer's remaining is {@code 0}, returns {@code 0} without reading; if
     * it reaches the end of the input stream and no data is read, returns {@code -1}.
     * <p>
     * The buffer's position increments by the actual read number.
     *
     * @param src the input stream
     * @param dst the specified buffer, must be writable
     * @param len the specified length, must {@code >= 0}
     * @return the actual number of bytes read, or {@code -1} if it reaches the end of the input stream and no data
     * is
     * read
     * @throws IllegalArgumentException if the specified read length is illegal
     * @throws IORuntimeException       if an I/O error occurs
     */
    public static int readTo(
        @Nonnull InputStream src, @Nonnull ByteBuffer dst, int len
    ) throws IllegalArgumentException, IORuntimeException {
        return io.readTo(src, dst, len);
    }

    /**
     * Reads data from the input channel into the output stream, until it reaches the end of the input channel, and
     * returns
     * the actual number of bytes read.
     * <p>
     * If it reaches the end of the input channel and no data is read, returns {@code -1}.
     *
     * @param src the input channel
     * @param dst the output stream
     * @return the actual number of bytes read, or {@code -1} if it reaches the end of the input channel and no data
     * is
     * read
     * @throws IORuntimeException if an I/O error occurs
     */
    public static long readTo(@Nonnull ReadableByteChannel src, @Nonnull OutputStream dst) throws IORuntimeException {
        return io.readTo(src, dst);
    }

    /**
     * Reads a specified length of data from the input channel into the output stream, until the read number reaches the
     * specified length or reaches the end of the input channel, returns the actual number of bytes read.
     * <p>
     * If the specified length is {@code 0}, returns {@code 0} without reading; if it reaches the end of the input
     * channel
     * and no data is read, returns {@code -1}.
     *
     * @param src the input channel
     * @param dst the output stream
     * @param len the specified length, must {@code >= 0}
     * @return the actual number of bytes read, or {@code -1} if it reaches the end of the input channel and no data
     * is
     * read
     * @throws IllegalArgumentException if the specified read length is illegal
     * @throws IORuntimeException       if an I/O error occurs
     */
    public static long readTo(
        @Nonnull ReadableByteChannel src, @Nonnull OutputStream dst, long len
    ) throws IllegalArgumentException, IORuntimeException {
        return io.readTo(src, dst, len);
    }

    /**
     * Reads data from the source channel into the destination channel, until it reaches the end of the source channel,
     * and
     * returns the actual number of bytes read.
     * <p>
     * If it reaches the end of the source channel and no data is read, returns {@code -1}.
     *
     * @param src the source channel
     * @param dst the destination channel
     * @return the actual number of bytes read, or {@code -1} if it reaches the end of the source channel and no data
     * is
     * read
     * @throws IORuntimeException if an I/O error occurs
     */
    public static long readTo(
        @Nonnull ReadableByteChannel src, @Nonnull WritableByteChannel dst
    ) throws IORuntimeException {
        return io.readTo(src, dst);
    }

    /**
     * Reads a specified length of data from the source channel into the destination channel, until the read number
     * reaches the specified length or reaches the end of the source channel, returns the actual number of bytes read
     * to.
     * <p>
     * If the specified length is {@code 0}, returns {@code 0} without reading; if it reaches the end of the source
     * channel
     * and no data is read, returns {@code -1}.
     *
     * @param src the source channel
     * @param dst the destination channel
     * @param len the specified length, must {@code >= 0}
     * @return the actual number of bytes read, or {@code -1} if it reaches the end of the source channel and no data
     * is
     * read
     * @throws IllegalArgumentException if the specified read length is illegal
     * @throws IORuntimeException       if an I/O error occurs
     */
    public static long readTo(
        @Nonnull ReadableByteChannel src, @Nonnull WritableByteChannel dst, long len
    ) throws IllegalArgumentException, IORuntimeException {
        return io.readTo(src, dst, len);
    }

    /**
     * Reads data from the input channel into the output stream, until it reaches the end of the input channel, and
     * returns
     * the actual number of bytes read.
     * <p>
     * If it reaches the end of the input channel and no data is read, returns {@code -1}.
     *
     * @param src the input channel
     * @param dst the output stream
     * @param buf the buffer used to read data
     * @return the actual number of bytes read, or {@code -1} if it reaches the end of the input channel and no data
     * is
     * read
     * @throws IllegalArgumentException if the specified buffer size is illegal
     * @throws IORuntimeException       if an I/O error occurs
     */
    public static long readTo(
        @Nonnull ReadableByteChannel src, @Nonnull OutputStream dst, byte @Nonnull [] buf
    ) throws IllegalArgumentException, IORuntimeException {
        IOChecker.checkBufSize(buf.length);
        return readTo0(src, dst, buf, IOChecker.endChecker());
    }

    /**
     * Reads a specified length of data from the input channel into the output stream, until the read number reaches the
     * specified length or reaches the end of the input channel, returns the actual number of bytes read.
     * <p>
     * If the specified length is {@code 0}, returns {@code 0} without reading; if it reaches the end of the input
     * channel
     * and no data is read, returns {@code -1}.
     *
     * @param src the input channel
     * @param dst the output stream
     * @param len the specified length, must {@code >= 0}
     * @param buf the buffer used to read data
     * @return the actual number of bytes read, or {@code -1} if it reaches the end of the input channel and no data
     * is
     * read
     * @throws IllegalArgumentException if the specified read length or buffer size is illegal
     * @throws IORuntimeException       if an I/O error occurs
     */
    public static long readTo(
        @Nonnull ReadableByteChannel src, @Nonnull OutputStream dst, long len, byte @Nonnull [] buf
    ) throws IllegalArgumentException, IORuntimeException {
        IOChecker.checkLen(len);
        IOChecker.checkBufSize(buf.length);
        return readTo0(src, dst, len, buf, IOChecker.endChecker());
    }

    /**
     * Reads data from the source channel into the destination channel, until it reaches the end of the source channel,
     * and
     * returns the actual number of bytes read.
     * <p>
     * If it reaches the end of the source channel and no data is read, returns {@code -1}.
     *
     * @param src the source channel
     * @param dst the destination channel
     * @param buf the buffer used to read data
     * @return the actual number of bytes read, or {@code -1} if it reaches the end of the source channel and no data
     * is
     * read
     * @throws IllegalArgumentException if the specified buffer size is illegal
     * @throws IORuntimeException       if an I/O error occurs
     */
    public static long readTo(
        @Nonnull ReadableByteChannel src, @Nonnull WritableByteChannel dst, byte @Nonnull [] buf
    ) throws IllegalArgumentException, IORuntimeException {
        IOChecker.checkBufSize(buf.length);
        return readTo0(src, dst, buf, IOChecker.endChecker());
    }

    /**
     * Reads a specified length of data from the source channel into the destination channel, until the read number
     * reaches the specified length or reaches the end of the source channel, returns the actual number of bytes read
     * to.
     * <p>
     * If the specified length is {@code 0}, returns {@code 0} without reading; if it reaches the end of the source
     * channel
     * and no data is read, returns {@code -1}.
     *
     * @param src the source channel
     * @param dst the destination channel
     * @param len the specified length, must {@code >= 0}
     * @param buf the buffer used to read data
     * @return the actual number of bytes read, or {@code -1} if it reaches the end of the source channel and no data
     * is
     * read
     * @throws IllegalArgumentException if the specified read length or buffer size is illegal
     * @throws IORuntimeException       if an I/O error occurs
     */
    public static long readTo(
        @Nonnull ReadableByteChannel src, @Nonnull WritableByteChannel dst, long len, byte @Nonnull [] buf
    ) throws IllegalArgumentException, IORuntimeException {
        IOChecker.checkLen(len);
        IOChecker.checkBufSize(buf.length);
        return readTo0(src, dst, len, buf, IOChecker.endChecker());
    }

    /**
     * Reads data from the source channel into the destination array, until the read number reaches the array's length
     * or reaches the end of the source channel, and returns the actual number of bytes read.
     * <p>
     * If the array's length is {@code 0}, returns {@code 0} without reading. If it reaches the end of the source
     * channel
     * and no data is read, returns {@code -1}.
     *
     * @param src the source channel
     * @param dst the destination array
     * @return the actual number of bytes read, or {@code -1} if it reaches the end of the source channel and no data
     * is
     * read
     * @throws IORuntimeException if an I/O error occurs
     */
    public static int readTo(@Nonnull ReadableByteChannel src, byte @Nonnull [] dst) throws IORuntimeException {
        return io.readTo(src, dst);
    }

    /**
     * Reads a specified length of data from the source channel into the destination array, starting at the specified
     * offset, until the read number reaches the specified length or reaches the end of the source channel, and returns
     * the actual number of bytes read.
     * <p>
     * If the specified length is {@code 0}, returns {@code 0} without reading. If it reaches the end of the source
     * channel
     * and no data is read, returns {@code -1}.
     *
     * @param src the source channel
     * @param dst the destination array
     * @param off the specified offset of the array
     * @param len the specified length to read
     * @return the actual number of bytes read, or {@code -1} if it reaches the end of the source channel and no data
     * is
     * read
     * @throws IndexOutOfBoundsException if the arguments are out of bounds
     * @throws IORuntimeException        if an I/O error occurs
     */
    public static int readTo(
        @Nonnull ReadableByteChannel src, byte @Nonnull [] dst, int off, int len
    ) throws IndexOutOfBoundsException, IORuntimeException {
        return io.readTo(src, dst, off, len);
    }

    /**
     * Reads data from the source channel into the destination buffer, until it reaches the end of the channel or
     * buffer,
     * and returns the actual number of bytes read.
     * <p>
     * If the destination buffer's remaining is {@code 0}, returns {@code 0} without reading; if it reaches the end of
     * the
     * source channel and no data is read, returns {@code -1}.
     * <p>
     * The buffer's position increments by the actual read number.
     *
     * @param src the source channel
     * @param dst the destination buffer, must be writable
     * @return the actual number of bytes read, or {@code -1} if it reaches the end of the source channel and no data
     * is
     * read
     * @throws IORuntimeException if an I/O error occurs
     */
    public static int readTo(@Nonnull ReadableByteChannel src, @Nonnull ByteBuffer dst) throws IORuntimeException {
        return io.readTo(src, dst);
    }

    /**
     * Reads a specified length of data from the source channel into the destination buffer, until the read number
     * reaches the specified length or reaches the end of the channel or buffer, and returns the actual number of bytes
     * read.
     * <p>
     * If the specified length or destination buffer's remaining is {@code 0}, returns {@code 0} without reading; if
     * it reaches the end of the source channel and no data is read, returns {@code -1}.
     * <p>
     * The buffer's position increments by the actual read number.
     *
     * @param src the source channel
     * @param dst the specified buffer, must be writable
     * @param len the specified length, must {@code >= 0}
     * @return the actual number of bytes read, or {@code -1} if it reaches the end of the source channel and no data
     * is
     * read
     * @throws IllegalArgumentException if the specified read length is illegal
     * @throws IORuntimeException       if an I/O error occurs
     */
    public static int readTo(
        @Nonnull ReadableByteChannel src, @Nonnull ByteBuffer dst, int len
    ) throws IllegalArgumentException, IORuntimeException {
        return io.readTo(src, dst, len);
    }

    /**
     * Reads all data from the reader into a new array, continuing until it reaches the end of the reader, and returns
     * the
     * array.
     * <p>
     * If it reaches the end of the reader and no data is read, returns {@code null}.
     *
     * @param src the reader
     * @return a new array containing the read data, or {@code null} if it reaches the end of the reader and no data is
     * read
     * @throws IORuntimeException if an I/O error occurs
     */
    public static char @Nullable [] read(@Nonnull Reader src) throws IORuntimeException {
        return io.read(src);
    }

    /**
     * Reads a specified length of data from the reader into a new array, and returns the array. If the specified length
     * is {@code 0}, returns an empty array without reading. Otherwise, this method keeps reading until the read number
     * reaches the specified length or reaches the end of the reader.
     * <p>
     * If it reaches the end of the reader and no data is read, returns {@code null}.
     * <p>
     * Note this method will allocate a new array with the specified length, and the excessive length may cause out of
     * memory.
     *
     * @param src the reader
     * @param len the specified read length, must {@code >= 0}
     * @return a new array containing the read data, or {@code null} if it reaches the end of the reader and no data is
     * read
     * @throws IllegalArgumentException if the specified read length is illegal
     * @throws IORuntimeException       if an I/O error occurs
     */
    public static char @Nullable [] read(
        @Nonnull Reader src, int len
    ) throws IllegalArgumentException, IORuntimeException {
        return io.read(src, len);
    }

    /**
     * Reads all data from the reader as a string, continuing until it reaches the end of the reader, and returns the
     * string.
     * <p>
     * If it reaches the end of the reader and no data is read, returns {@code null}.
     *
     * @param src the reader
     * @return a string representing the read data, or {@code null} if it reaches the end of the reader and no data is
     * read
     * @throws IORuntimeException if an I/O error occurs
     */
    public static @Nullable String string(@Nonnull Reader src) throws IORuntimeException {
        return io.string(src);
    }

    /**
     * Reads a specified length of data from the reader as a string, and returns the string. If the specified length is
     * {@code 0}, returns an empty string without reading. Otherwise, this method keeps reading until the read number
     * reaches the specified length or reaches the end of the reader.
     * <p>
     * If it reaches the end of the reader and no data is read, returns {@code null}.
     *
     * @param src the reader
     * @param len the specified read length, must {@code >= 0}
     * @return a string representing the read data, or {@code null} if it reaches the end of the reader and no data is
     * read
     * @throws IllegalArgumentException if the specified read length is illegal
     * @throws IORuntimeException       if an I/O error occurs
     */
    public static @Nullable String string(
        @Nonnull Reader src, int len
    ) throws IllegalArgumentException, IORuntimeException {
        return io.string(src, len);
    }

    /**
     * Reads all data from the input stream as a string with {@link CharsKit#defaultCharset()}, continuing until it
     * reaches
     * the end of the stream, and returns the string.
     * <p>
     * If it reaches the end of the stream and no data is read, returns {@code null}.
     *
     * @param src the input stream
     * @return a string with {@link CharsKit#defaultCharset()}, or {@code null} if it reaches the end of the stream and
     * no
     * data is read
     * @throws IORuntimeException if an I/O error occurs
     */
    public static @Nullable String string(@Nonnull InputStream src) throws IORuntimeException {
        return io.string(src);
    }

    /**
     * Reads all data from the input stream as a string with the specified charset, continuing until it reaches the end
     * of
     * the stream, and returns the string.
     * <p>
     * If it reaches the end of the stream and no data is read, returns {@code null}.
     *
     * @param src     the input stream
     * @param charset the specified charset
     * @return a string with the specified charset, or {@code null} if it reaches the end of the stream and no data is
     * read
     * @throws IORuntimeException if an I/O error occurs
     */
    public static @Nullable String string(
        @Nonnull InputStream src, @Nonnull Charset charset
    ) throws IORuntimeException {
        return io.string(src, charset);
    }

    /**
     * Reads all data from the channel as a string with {@link CharsKit#defaultCharset()}, continuing until it reaches
     * the
     * end of the channel, and returns the string.
     * <p>
     * If it reaches the end of the channel and no data is read, returns {@code null}.
     *
     * @param src the channel
     * @return a string with {@link CharsKit#defaultCharset()}, or {@code null} if it reaches the end of the channel and
     * no
     * data is read
     * @throws IORuntimeException if an I/O error occurs
     */
    public static @Nullable String string(@Nonnull ReadableByteChannel src) throws IORuntimeException {
        return io.string(src);
    }

    /**
     * Reads all data from the channel as a string with the specified charset, continuing until it reaches the end of
     * the
     * channel, and returns the string.
     * <p>
     * If it reaches the end of the channel and no data is read, returns {@code null}.
     *
     * @param src     the channel
     * @param charset the specified charset
     * @return a string with the specified charset, or {@code null} if it reaches the end of the channel and no data is
     * read
     * @throws IORuntimeException if an I/O error occurs
     */
    public static @Nullable String string(
        @Nonnull ReadableByteChannel src, @Nonnull Charset charset
    ) throws IORuntimeException {
        return io.string(src, charset);
    }

    /**
     * Reads data from the reader into the appender, until it reaches the end of the reader, and returns the actual
     * number
     * of chars read.
     * <p>
     * If it reaches the end of the reader and no data is read, returns {@code -1}.
     *
     * @param src the reader
     * @param dst the appender
     * @return the actual number of chars read, or {@code -1} if it reaches the end of the reader and no data is read
     * @throws IORuntimeException if an I/O error occurs
     */
    public static long readTo(@Nonnull Reader src, @Nonnull Appendable dst) throws IORuntimeException {
        return io.readTo(src, dst);
    }

    /**
     * Reads a specified length of data from the reader into the appender, until the read number reaches the specified
     * length or reaches the end of the reader, returns the actual number of chars read.
     * <p>
     * If the specified length is {@code 0}, returns {@code 0} without reading; if it reaches the end of the reader and
     * no
     * data is read, returns {@code -1}.
     *
     * @param src the reader
     * @param dst the appender
     * @param len the specified length, must {@code >= 0}
     * @return the actual number of chars read, or {@code -1} if it reaches the end of the reader and no data is read
     * @throws IllegalArgumentException if the specified read length is illegal
     * @throws IORuntimeException       if an I/O error occurs
     */
    public static long readTo(
        @Nonnull Reader src, @Nonnull Appendable dst, long len
    ) throws IllegalArgumentException, IORuntimeException {
        return io.readTo(src, dst, len);
    }

    /**
     * Reads data from the reader into the appender, until it reaches the end of the reader, and returns the actual
     * number
     * of chars read.
     * <p>
     * If it reaches the end of the reader and no data is read, returns {@code -1}.
     *
     * @param src the reader
     * @param dst the appender
     * @param buf the buffer used to read data
     * @return the actual number of chars read, or {@code -1} if it reaches the end of the reader and no data is read
     * @throws IllegalArgumentException if the specified buffer size is illegal
     * @throws IORuntimeException       if an I/O error occurs
     */
    public static long readTo(
        @Nonnull Reader src, @Nonnull Appendable dst, char @Nonnull [] buf
    ) throws IllegalArgumentException, IORuntimeException {
        IOChecker.checkBufSize(buf.length);
        return readTo0(src, dst, buf, IOChecker.endChecker());
    }

    /**
     * Reads a specified length of data from the reader into the appender, until the read number reaches the specified
     * length or reaches the end of the reader, returns the actual number of chars read.
     * <p>
     * If the specified length is {@code 0}, returns {@code 0} without reading; if it reaches the end of the reader and
     * no
     * data is read, returns {@code -1}.
     *
     * @param src the reader
     * @param dst the appender
     * @param len the specified length, must {@code >= 0}
     * @param buf the buffer used to read data
     * @return the actual number of chars read, or {@code -1} if it reaches the end of the reader and no data is read
     * @throws IllegalArgumentException if the specified buffer size or length is illegal
     * @throws IORuntimeException       if an I/O error occurs
     */
    public static long readTo(
        @Nonnull Reader src, @Nonnull Appendable dst, long len, char @Nonnull [] buf
    ) throws IllegalArgumentException, IORuntimeException {
        IOChecker.checkLen(len);
        IOChecker.checkBufSize(buf.length);
        return readTo0(src, dst, len, buf, IOChecker.endChecker());
    }

    /**
     * Reads data from the reader into the destination array, until the read number reaches the array's length or
     * reaches the end of the reader, and returns the actual number of chars read.
     * <p>
     * If the array's length is {@code 0}, returns {@code 0} without reading. If it reaches the end of the reader and no
     * data is read, returns {@code -1}.
     *
     * @param src the reader
     * @param dst the destination array
     * @return the actual number of chars read, or {@code -1} if it reaches the end of the reader and no data is read
     * @throws IORuntimeException if an I/O error occurs
     */
    public static int readTo(@Nonnull Reader src, char @Nonnull [] dst) throws IORuntimeException {
        return io.readTo(src, dst);
    }

    /**
     * Reads a specified length of data from the reader into the destination array, starting at the specified offset,
     * until the read number reaches the specified length or reaches the end of the reader, and returns the actual
     * number of chars read.
     * <p>
     * If the specified length is {@code 0}, returns {@code 0} without reading. If it reaches the end of the reader and
     * no
     * data is read, returns {@code -1}.
     *
     * @param src the reader
     * @param dst the destination array
     * @param off the specified offset of the array
     * @param len the specified length to read
     * @return the actual number of chars read, or {@code -1} if it reaches the end of the reader and no data is read
     * @throws IndexOutOfBoundsException if the arguments are out of bounds
     * @throws IORuntimeException        if an I/O error occurs
     */
    public static int readTo(
        @Nonnull Reader src, char @Nonnull [] dst, int off, int len
    ) throws IndexOutOfBoundsException, IORuntimeException {
        return io.readTo(src, dst, off, len);
    }

    /**
     * Reads data from the reader into the destination buffer, until it reaches the end of the reader or buffer, and
     * returns the actual number of chars read.
     * <p>
     * If the destination buffer's remaining is {@code 0}, returns {@code 0} without reading; if it reaches the end of
     * the
     * reader and no data is read, returns {@code -1}.
     * <p>
     * The buffer's position increments by the actual read number.
     *
     * @param src the reader
     * @param dst the destination buffer, must be writable
     * @return the actual number of chars read, or {@code -1} if it reaches the end of the reader and no data is read
     * @throws IORuntimeException if an I/O error occurs
     */
    public static int readTo(@Nonnull Reader src, @Nonnull CharBuffer dst) throws IORuntimeException {
        return io.readTo(src, dst);
    }

    /**
     * Reads a specified length of data from the reader into the destination buffer, until the read number reaches the
     * specified length or reaches the end of the reader or buffer, and returns the actual number of chars read.
     * <p>
     * If the specified length or destination buffer's remaining is {@code 0}, returns {@code 0} without reading; if
     * it reaches the end of the reader and no data is read, returns {@code -1}.
     * <p>
     * The buffer's position increments by the actual read number.
     *
     * @param src the reader
     * @param dst the specified buffer, must be writable
     * @param len the specified length, must {@code >= 0}
     * @return the actual number of chars read, or {@code -1} if it reaches the end of the reader and no data is read
     * @throws IllegalArgumentException if the specified read length is illegal
     * @throws IORuntimeException       if an I/O error occurs
     */
    public static int readTo(
        @Nonnull Reader src, @Nonnull CharBuffer dst, int len
    ) throws IllegalArgumentException, IORuntimeException {
        return io.readTo(src, dst, len);
    }

    /**
     * Reads available data from the input stream into a new array, continuing until no data is immediately available,
     * and returns the array.
     * <p>
     * If it reaches the end of the input stream and no data is read, returns {@code null}.
     *
     * @param src the input stream
     * @return a new array containing the read data, possibly empty, or {@code null} if it reaches the end of the input
     * stream and no data is read
     * @throws IORuntimeException if an I/O error occurs
     */
    public static byte @Nullable [] available(@Nonnull InputStream src) throws IORuntimeException {
        return io.available(src);
    }

    /**
     * Reads a specified length of data from the input stream into a new array, and returns the array. If the specified
     * length is {@code 0}, returns an empty array without reading. Otherwise, this method keeps reading until the read
     * number reaches the specified length or no data is immediately available.
     * <p>
     * If it reaches the end of the input stream and no data is read, returns {@code null}.
     * <p>
     * Note this method will allocate a new array with the specified length, and the excessive length may cause out of
     * memory.
     *
     * @param src the input stream
     * @param len the specified read length, must {@code >= 0}
     * @return a new array containing the read data, possibly empty, or {@code null} if it reaches the end of the input
     * stream and no data is read
     * @throws IllegalArgumentException if the specified read length is illegal
     * @throws IORuntimeException       if an I/O error occurs
     */
    public static byte @Nullable [] available(
        @Nonnull InputStream src, int len
    ) throws IllegalArgumentException, IORuntimeException {
        return io.available(src, len);
    }

    /**
     * Reads available data from the source channel into a new buffer, continuing until no data is immediately
     * available, and returns the buffer. The new buffer's position is {@code 0} and limit equals its capacity.
     * <p>
     * If it reaches the end of the source channel and no data is read, returns {@code null}.
     *
     * @param src the source channel
     * @return a new buffer containing the read data, possibly empty, or {@code null} if it reaches the end of the
     * source
     * channel and no data is read
     * @throws IORuntimeException if an I/O error occurs
     */
    public static @Nullable ByteBuffer available(@Nonnull ReadableByteChannel src) throws IORuntimeException {
        return io.available(src);
    }

    /**
     * Reads a specified length of data from the source channel into a new buffer, and returns the buffer. If the
     * specified length is {@code 0}, returns an empty buffer without reading. Otherwise, this method keeps reading
     * until the read number reaches the specified length or no data is immediately available. The new buffer's position
     * is {@code 0} and limit equals its capacity.
     * <p>
     * If it reaches the end of the source channel and no data is read, returns {@code null}.
     * <p>
     * Note this method will allocate a new buffer with the specified length, and the excessive length may cause out of
     * memory.
     *
     * @param src the source channel
     * @param len the specified read length, must {@code >= 0}
     * @return a new buffer containing the read data, possibly empty, or {@code null} if it reaches the end of the
     * source
     * channel and no data is read
     * @throws IllegalArgumentException if the specified read length is illegal
     * @throws IORuntimeException       if an I/O error occurs
     */
    public static @Nullable ByteBuffer available(
        @Nonnull ReadableByteChannel src, int len
    ) throws IllegalArgumentException, IORuntimeException {
        return io.available(src, len);
    }

    /**
     * Reads available data from the source channel into a new array, continuing until no data is immediately available,
     * and returns the array.
     * <p>
     * If it reaches the end of the source channel and no data is read, returns {@code null}.
     *
     * @param src the source channel
     * @return a new array containing the read data, possibly empty, or {@code null} if it reaches the end of the source
     * channel and no data is read
     * @throws IORuntimeException if an I/O error occurs
     */
    public static byte @Nullable [] availableBytes(@Nonnull ReadableByteChannel src) throws IORuntimeException {
        return io.availableBytes(src);
    }

    /**
     * Reads a specified length of data from the source channel into a new array, and returns the array. If the
     * specified length is {@code 0}, returns an empty array without reading. Otherwise, this method keeps reading until
     * the read number reaches the specified length or no data is immediately available.
     * <p>
     * If it reaches the end of the source channel and no data is read, returns {@code null}.
     * <p>
     * Note this method will allocate a new array with the specified length, and the excessive length may cause out of
     * memory.
     *
     * @param src the source channel
     * @param len the specified read length, must {@code >= 0}
     * @return a new array containing the read data, possibly empty, or {@code null} if it reaches the end of the source
     * channel and no data is read
     * @throws IllegalArgumentException if the specified read length is illegal
     * @throws IORuntimeException       if an I/O error occurs
     */
    public static byte @Nullable [] availableBytes(
        @Nonnull ReadableByteChannel src, int len
    ) throws IllegalArgumentException, IORuntimeException {
        return io.availableBytes(src, len);
    }

    /**
     * Reads available data from the input stream into the output stream, until no data is immediately available, and
     * returns the actual number of bytes read.
     * <p>
     * If it reaches the end of the input stream and no data is read, returns {@code -1}.
     *
     * @param src the input stream
     * @param dst the output stream
     * @return the actual number of bytes read, possibly {@code 0}, or {@code -1} if it reaches the end of the input
     * stream and no data is read
     * @throws IORuntimeException if an I/O error occurs
     */
    public static long availableTo(@Nonnull InputStream src, @Nonnull OutputStream dst) throws IORuntimeException {
        return io.availableTo(src, dst);
    }

    /**
     * Reads a specified length of data from the input stream into the output stream, until the read number reaches the
     * specified length or no data is immediately available, returns the actual number of bytes read.
     * <p>
     * If the specified length is {@code 0}, returns {@code 0} without reading; if it reaches the end of the input
     * stream
     * and no data is read, returns {@code -1}.
     *
     * @param src the input stream
     * @param dst the output stream
     * @param len the specified length, must {@code >= 0}
     * @return the actual number of bytes read, possibly {@code 0}, or {@code -1} if it reaches the end of the input
     * stream and no data is read
     * @throws IllegalArgumentException if the specified read length is illegal
     * @throws IORuntimeException       if an I/O error occurs
     */
    public static long availableTo(
        @Nonnull InputStream src, @Nonnull OutputStream dst, long len
    ) throws IllegalArgumentException, IORuntimeException {
        return io.availableTo(src, dst, len);
    }

    /**
     * Reads available data from the input stream into the output channel, until no data is immediately available, and
     * returns the actual number of bytes read.
     * <p>
     * If it reaches the end of the input stream and no data is read, returns {@code -1}.
     *
     * @param src the input stream
     * @param dst the output channel
     * @return the actual number of bytes read, possibly {@code 0}, or {@code -1} if it reaches the end of the input
     * stream and no data is read
     * @throws IORuntimeException if an I/O error occurs
     */
    public static long availableTo(
        @Nonnull InputStream src, @Nonnull WritableByteChannel dst
    ) throws IORuntimeException {
        return io.availableTo(src, dst);
    }

    /**
     * Reads a specified length of data from the input stream into the output channel, until the read number reaches the
     * specified length or no data is immediately available, returns the actual number of bytes read.
     * <p>
     * If the specified length is {@code 0}, returns {@code 0} without reading; if it reaches the end of the input
     * stream
     * and no data is read, returns {@code -1}.
     *
     * @param src the input stream
     * @param dst the output channel
     * @param len the specified length, must {@code >= 0}
     * @return the actual number of bytes read, possibly {@code 0}, or {@code -1} if it reaches the end of the input
     * stream and no data is read
     * @throws IllegalArgumentException if the specified read length is illegal
     * @throws IORuntimeException       if an I/O error occurs
     */
    public static long availableTo(
        @Nonnull InputStream src, @Nonnull WritableByteChannel dst, long len
    ) throws IllegalArgumentException, IORuntimeException {
        return io.availableTo(src, dst, len);
    }

    /**
     * Reads available data from the input stream into the output stream, until no data is immediately available, and
     * returns the actual number of bytes read.
     * <p>
     * If it reaches the end of the input stream and no data is read, returns {@code -1}.
     *
     * @param src the input stream
     * @param dst the output stream
     * @param buf the buffer used to read data
     * @return the actual number of bytes read, possibly {@code 0}, or {@code -1} if it reaches the end of the input
     * stream and no data is read
     * @throws IllegalArgumentException if the specified buffer size is illegal
     * @throws IORuntimeException       if an I/O error occurs
     */
    public static long availableTo(
        @Nonnull InputStream src, @Nonnull OutputStream dst, byte @Nonnull [] buf
    ) throws IllegalArgumentException, IORuntimeException {
        IOChecker.checkBufSize(buf.length);
        return readTo0(src, dst, buf, IOChecker.availableChecker());
    }

    /**
     * Reads a specified length of data from the input stream into the output stream, until the read number reaches the
     * specified length or no data is immediately available, returns the actual number of bytes read.
     * <p>
     * If the specified length is {@code 0}, returns {@code 0} without reading; if it reaches the end of the input
     * stream
     * and no data is read, returns {@code -1}.
     *
     * @param src the input stream
     * @param dst the output stream
     * @param len the specified length, must {@code >= 0}
     * @param buf the buffer used to read data
     * @return the actual number of bytes read, possibly {@code 0}, or {@code -1} if it reaches the end of the input
     * stream and no data is read
     * @throws IllegalArgumentException if the specified read length or buffer size is illegal
     * @throws IORuntimeException       if an I/O error occurs
     */
    public static long availableTo(
        @Nonnull InputStream src, @Nonnull OutputStream dst, long len, byte @Nonnull [] buf
    ) throws IllegalArgumentException, IORuntimeException {
        IOChecker.checkLen(len);
        IOChecker.checkBufSize(buf.length);
        return readTo0(src, dst, len, buf, IOChecker.availableChecker());
    }

    /**
     * Reads available data from the input stream into the output channel, until no data is immediately available, and
     * returns the actual number of bytes read.
     * <p>
     * If it reaches the end of the input stream and no data is read, returns {@code -1}.
     *
     * @param src the input stream
     * @param dst the output channel
     * @param buf the buffer used to read data
     * @return the actual number of bytes read, possibly {@code 0}, or {@code -1} if it reaches the end of the input
     * stream and no data is read
     * @throws IllegalArgumentException if the specified buffer size is illegal
     * @throws IORuntimeException       if an I/O error occurs
     */
    public static long availableTo(
        @Nonnull InputStream src, @Nonnull WritableByteChannel dst, byte @Nonnull [] buf
    ) throws IllegalArgumentException, IORuntimeException {
        IOChecker.checkBufSize(buf.length);
        return readTo0(src, dst, buf, IOChecker.availableChecker());
    }

    /**
     * Reads a specified length of data from the input stream into the output channel, until the read number reaches the
     * specified length or no data is immediately available, returns the actual number of bytes read.
     * <p>
     * If the specified length is {@code 0}, returns {@code 0} without reading; if it reaches the end of the input
     * stream
     * and no data is read, returns {@code -1}.
     *
     * @param src the input stream
     * @param dst the output channel
     * @param len the specified length, must {@code >= 0}
     * @param buf the buffer used to read data
     * @return the actual number of bytes read, possibly {@code 0}, or {@code -1} if it reaches the end of the input
     * stream and no data is read
     * @throws IllegalArgumentException if the specified read length or buffer size is illegal
     * @throws IORuntimeException       if an I/O error occurs
     */
    public static long availableTo(
        @Nonnull InputStream src, @Nonnull WritableByteChannel dst, long len, byte @Nonnull [] buf
    ) throws IllegalArgumentException, IORuntimeException {
        IOChecker.checkLen(len);
        IOChecker.checkBufSize(buf.length);
        return readTo0(src, dst, len, buf, IOChecker.availableChecker());
    }

    /**
     * Reads available data from the input stream into the destination array, until the read number reaches the array's
     * length or no data is immediately available, and returns the actual number of bytes read.
     * <p>
     * If the array's length is {@code 0}, returns {@code 0} without reading. If it reaches the end of the input stream
     * and
     * no data is read, returns {@code -1}.
     *
     * @param src the input stream
     * @param dst the destination array
     * @return the actual number of bytes read, possibly {@code 0}, or {@code -1} if it reaches the end of the input
     * stream and no data is read
     * @throws IORuntimeException if an I/O error occurs
     */
    public static int availableTo(@Nonnull InputStream src, byte @Nonnull [] dst) throws IORuntimeException {
        return io.availableTo(src, dst);
    }

    /**
     * Reads a specified length of data from the input stream into the destination array, starting at the specified
     * offset, until the read number reaches the specified length or no data is immediately available, and returns the
     * actual number of bytes read.
     * <p>
     * If the specified length is {@code 0}, returns {@code 0} without reading. If it reaches the end of the input
     * stream
     * and no data is read, returns {@code -1}.
     *
     * @param src the input stream
     * @param dst the destination array
     * @param off the specified offset of the array
     * @param len the specified length to read
     * @return the actual number of bytes read, possibly {@code 0}, or {@code -1} if it reaches the end of the input
     * stream and no data is read
     * @throws IndexOutOfBoundsException if the arguments are out of bounds
     * @throws IORuntimeException        if an I/O error occurs
     */
    public static int availableTo(
        @Nonnull InputStream src, byte @Nonnull [] dst, int off, int len
    ) throws IndexOutOfBoundsException, IORuntimeException {
        return io.availableTo(src, dst, off, len);
    }

    /**
     * Reads available data from the input stream into the destination buffer, until it reaches the end of the buffer or
     * no
     * data is immediately available, and returns the actual number of bytes read.
     * <p>
     * If the destination buffer's remaining is {@code 0}, returns {@code 0} without reading; if it reaches the end of
     * the
     * input stream and no data is read, returns {@code -1}.
     * <p>
     * The buffer's position increments by the actual read number.
     *
     * @param src the input stream
     * @param dst the destination buffer, must be writable
     * @return the actual number of bytes read, possibly {@code 0}, or {@code -1} if it reaches the end of the input
     * stream and no data is read
     * @throws IORuntimeException if an I/O error occurs
     */
    public static int availableTo(@Nonnull InputStream src, @Nonnull ByteBuffer dst) throws IORuntimeException {
        return io.availableTo(src, dst);
    }

    /**
     * Reads a specified length of data from the input stream into the destination buffer, until the read number reaches
     * the specified length or reaches the end of the buffer or no data is immediately available, and returns the actual
     * number of bytes read.
     * <p>
     * If the specified length or destination buffer's remaining is {@code 0}, returns {@code 0} without reading; if
     * it reaches the end of the input stream and no data is read, returns {@code -1}.
     * <p>
     * The buffer's position increments by the actual read number.
     *
     * @param src the input stream
     * @param dst the specified buffer, must be writable
     * @param len the specified length, must {@code >= 0}
     * @return the actual number of bytes read, possibly {@code 0}, or {@code -1} if it reaches the end of the input
     * stream and no data is read
     * @throws IllegalArgumentException if the specified read length is illegal
     * @throws IORuntimeException       if an I/O error occurs
     */
    public static int availableTo(
        @Nonnull InputStream src, @Nonnull ByteBuffer dst, int len
    ) throws IllegalArgumentException, IORuntimeException {
        return io.availableTo(src, dst, len);
    }

    /**
     * Reads available data from the input channel into the output stream, until no data is immediately available, and
     * returns the actual number of bytes read.
     * <p>
     * If it reaches the end of the input channel and no data is read, returns {@code -1}.
     *
     * @param src the input channel
     * @param dst the output stream
     * @return the actual number of bytes read, possibly {@code 0}, or {@code -1} if it reaches the end of the input
     * channel and no data is read
     * @throws IORuntimeException if an I/O error occurs
     */
    public static long availableTo(
        @Nonnull ReadableByteChannel src, @Nonnull OutputStream dst
    ) throws IORuntimeException {
        return io.availableTo(src, dst);
    }

    /**
     * Reads a specified length of data from the input channel into the output stream, until the read number reaches the
     * specified length or no data is immediately available, returns the actual number of bytes read.
     * <p>
     * If the specified length is {@code 0}, returns {@code 0} without reading; if it reaches the end of the input
     * channel
     * and no data is read, returns {@code -1}.
     *
     * @param src the input channel
     * @param dst the output stream
     * @param len the specified length, must {@code >= 0}
     * @return the actual number of bytes read, possibly {@code 0}, or {@code -1} if it reaches the end of the input
     * channel and no data is read
     * @throws IllegalArgumentException if the specified read length is illegal
     * @throws IORuntimeException       if an I/O error occurs
     */
    public static long availableTo(
        @Nonnull ReadableByteChannel src, @Nonnull OutputStream dst, long len
    ) throws IllegalArgumentException, IORuntimeException {
        return io.availableTo(src, dst, len);
    }

    /**
     * Reads available data from the source channel into the destination channel, until no data is immediately
     * available, and returns the actual number of bytes read.
     * <p>
     * If it reaches the end of the source channel and no data is read, returns {@code -1}.
     *
     * @param src the source channel
     * @param dst the destination channel
     * @return the actual number of bytes read, possibly {@code 0}, or {@code -1} if it reaches the end of the source
     * channel and no data is read
     * @throws IORuntimeException if an I/O error occurs
     */
    public static long availableTo(
        @Nonnull ReadableByteChannel src, @Nonnull WritableByteChannel dst
    ) throws IORuntimeException {
        return io.availableTo(src, dst);
    }

    /**
     * Reads a specified length of data from the source channel into the destination channel, until the read number
     * reaches the specified length or no data is immediately available, returns the actual number of bytes read.
     * <p>
     * If the specified length is {@code 0}, returns {@code 0} without reading; if it reaches the end of the source
     * channel
     * and no data is read, returns {@code -1}.
     *
     * @param src the source channel
     * @param dst the destination channel
     * @param len the specified length, must {@code >= 0}
     * @return the actual number of bytes read, possibly {@code 0}, or {@code -1} if it reaches the end of the source
     * channel and no data is read
     * @throws IllegalArgumentException if the specified read length is illegal
     * @throws IORuntimeException       if an I/O error occurs
     */
    public static long availableTo(
        @Nonnull ReadableByteChannel src, @Nonnull WritableByteChannel dst, long len
    ) throws IllegalArgumentException, IORuntimeException {
        return io.availableTo(src, dst, len);
    }

    /**
     * Reads available data from the input channel into the output stream, until no data is immediately available, and
     * returns the actual number of bytes read.
     * <p>
     * If it reaches the end of the input channel and no data is read, returns {@code -1}.
     *
     * @param src the input channel
     * @param dst the output stream
     * @param buf the buffer used to read data
     * @return the actual number of bytes read, possibly {@code 0}, or {@code -1} if it reaches the end of the input
     * channel and no data is read
     * @throws IllegalArgumentException if the specified buffer size is illegal
     * @throws IORuntimeException       if an I/O error occurs
     */
    public static long availableTo(
        @Nonnull ReadableByteChannel src, @Nonnull OutputStream dst, byte @Nonnull [] buf
    ) throws IllegalArgumentException, IORuntimeException {
        IOChecker.checkBufSize(buf.length);
        return readTo0(src, dst, buf, IOChecker.availableChecker());
    }

    /**
     * Reads a specified length of data from the input channel into the output stream, until the read number reaches the
     * specified length or no data is immediately available, returns the actual number of bytes read.
     * <p>
     * If the specified length is {@code 0}, returns {@code 0} without reading; if it reaches the end of the input
     * channel
     * and no data is read, returns {@code -1}.
     *
     * @param src the input channel
     * @param dst the output stream
     * @param len the specified length, must {@code >= 0}
     * @param buf the buffer used to read data
     * @return the actual number of bytes read, possibly {@code 0}, or {@code -1} if it reaches the end of the input
     * channel and no data is read
     * @throws IllegalArgumentException if the specified read length or buffer size is illegal
     * @throws IORuntimeException       if an I/O error occurs
     */
    public static long availableTo(
        @Nonnull ReadableByteChannel src, @Nonnull OutputStream dst, long len, byte @Nonnull [] buf
    ) throws IllegalArgumentException, IORuntimeException {
        IOChecker.checkLen(len);
        IOChecker.checkBufSize(buf.length);
        return readTo0(src, dst, len, buf, IOChecker.availableChecker());
    }

    /**
     * Reads available data from the source channel into the destination channel, until no data is immediately
     * available, and returns the actual number of bytes read.
     * <p>
     * If it reaches the end of the source channel and no data is read, returns {@code -1}.
     *
     * @param src the source channel
     * @param dst the destination channel
     * @param buf the buffer used to read data
     * @return the actual number of bytes read, possibly {@code 0}, or {@code -1} if it reaches the end of the source
     * channel and no data is read
     * @throws IllegalArgumentException if the specified buffer size is illegal
     * @throws IORuntimeException       if an I/O error occurs
     */
    public static long availableTo(
        @Nonnull ReadableByteChannel src, @Nonnull WritableByteChannel dst, byte @Nonnull [] buf
    ) throws IllegalArgumentException, IORuntimeException {
        IOChecker.checkBufSize(buf.length);
        return readTo0(src, dst, buf, IOChecker.availableChecker());
    }

    /**
     * Reads a specified length of data from the source channel into the destination channel, until the read number
     * reaches the specified length or no data is immediately available, returns the actual number of bytes read.
     * <p>
     * If the specified length is {@code 0}, returns {@code 0} without reading; if it reaches the end of the source
     * channel
     * and no data is read, returns {@code -1}.
     *
     * @param src the source channel
     * @param dst the destination channel
     * @param len the specified length, must {@code >= 0}
     * @param buf the buffer used to read data
     * @return the actual number of bytes read, possibly {@code 0}, or {@code -1} if it reaches the end of the source
     * channel and no data is read
     * @throws IllegalArgumentException if the specified read length or buffer size is illegal
     * @throws IORuntimeException       if an I/O error occurs
     */
    public static long availableTo(
        @Nonnull ReadableByteChannel src, @Nonnull WritableByteChannel dst, long len, byte @Nonnull [] buf
    ) throws IllegalArgumentException, IORuntimeException {
        IOChecker.checkLen(len);
        IOChecker.checkBufSize(buf.length);
        return readTo0(src, dst, len, buf, IOChecker.availableChecker());
    }

    /**
     * Reads available data from the source channel into the destination array, until the read number reaches the
     * array's length or no data is immediately available, and returns the actual number of bytes read.
     * <p>
     * If the array's length is {@code 0}, returns {@code 0} without reading. If it reaches the end of the source
     * channel
     * and no data is read, returns {@code -1}.
     *
     * @param src the source channel
     * @param dst the destination array
     * @return the actual number of bytes read, possibly {@code 0}, or {@code -1} if it reaches the end of the source
     * channel and no data is read
     * @throws IORuntimeException if an I/O error occurs
     */
    public static int availableTo(@Nonnull ReadableByteChannel src, byte @Nonnull [] dst) throws IORuntimeException {
        return io.availableTo(src, dst);
    }

    /**
     * Reads a specified length of data from the source channel into the destination array, starting at the specified
     * offset, until the read number reaches the specified length or no data is immediately available, and returns the
     * actual number of bytes read.
     * <p>
     * If the specified length is {@code 0}, returns {@code 0} without reading. If it reaches the end of the source
     * channel
     * and no data is read, returns {@code -1}.
     *
     * @param src the source channel
     * @param dst the destination array
     * @param off the specified offset of the array
     * @param len the specified length to read
     * @return the actual number of bytes read, possibly {@code 0}, or {@code -1} if it reaches the end of the source
     * channel and no data is read
     * @throws IndexOutOfBoundsException if the arguments are out of bounds
     * @throws IORuntimeException        if an I/O error occurs
     */
    public static int availableTo(
        @Nonnull ReadableByteChannel src, byte @Nonnull [] dst, int off, int len
    ) throws IndexOutOfBoundsException, IORuntimeException {
        return io.availableTo(src, dst, off, len);
    }

    /**
     * Reads available data from the source channel into the destination buffer, until it reaches the end of the buffer
     * or
     * no data is immediately available, and returns the actual number of bytes read.
     * <p>
     * If the destination buffer's remaining is {@code 0}, returns {@code 0} without reading; if it reaches the end of
     * the
     * source channel and no data is read, returns {@code -1}.
     * <p>
     * The buffer's position increments by the actual read number.
     *
     * @param src the source channel
     * @param dst the destination buffer, must be writable
     * @return the actual number of bytes read, possibly {@code 0}, or {@code -1} if it reaches the end of the source
     * channel and no data is read
     * @throws IORuntimeException if an I/O error occurs
     */
    public static int availableTo(
        @Nonnull ReadableByteChannel src, @Nonnull ByteBuffer dst
    ) throws IORuntimeException {
        return io.availableTo(src, dst);
    }

    /**
     * Reads a specified length of data from the source channel into the destination buffer, until the read number
     * reaches the specified length or reaches the end of the buffer or no data is immediately available, and returns
     * the actual number of bytes read.
     * <p>
     * If the specified length or destination buffer's remaining is {@code 0}, returns {@code 0} without reading; if
     * it reaches the end of the source channel and no data is read, returns {@code -1}.
     * <p>
     * The buffer's position increments by the actual read number.
     *
     * @param src the source channel
     * @param dst the specified buffer, must be writable
     * @param len the specified length, must {@code >= 0}
     * @return the actual number of bytes read, possibly {@code 0}, or {@code -1} if it reaches the end of the source
     * channel and no data is read
     * @throws IllegalArgumentException if the specified read length is illegal
     * @throws IORuntimeException       if an I/O error occurs
     */
    public static int availableTo(
        @Nonnull ReadableByteChannel src, @Nonnull ByteBuffer dst, int len
    ) throws IllegalArgumentException, IORuntimeException {
        return io.availableTo(src, dst, len);
    }

    /**
     * Reads available data from the reader into a new array, continuing until no data is immediately available, and
     * returns the array.
     * <p>
     * If it reaches the end of the reader and no data is read, returns {@code null}.
     *
     * @param src the reader
     * @return a new array containing the read data, possibly empty, or {@code null} if it reaches the end of the reader
     * and no data is read
     * @throws IORuntimeException if an I/O error occurs
     */
    public static char @Nullable [] available(@Nonnull Reader src) throws IORuntimeException {
        return io.available(src);
    }

    /**
     * Reads a specified length of data from the reader into a new array, and returns the array. If the specified length
     * is {@code 0}, returns an empty array without reading. Otherwise, this method keeps reading until the read number
     * reaches the specified length or no data is immediately available.
     * <p>
     * If it reaches the end of the reader and no data is read, returns {@code null}.
     *
     * @param src the reader
     * @param len the specified read length, must {@code >= 0}
     * @return a new array containing the read data, possibly empty, or {@code null} if it reaches the end of the reader
     * and no data is read
     * @throws IllegalArgumentException if the specified read length is illegal
     * @throws IORuntimeException       if an I/O error occurs
     */
    public static char @Nullable [] available(
        @Nonnull Reader src, int len
    ) throws IllegalArgumentException, IORuntimeException {
        return io.available(src, len);
    }

    /**
     * Reads available data from the reader as a string, continuing until no data is immediately available, and returns
     * the string.
     * <p>
     * If it reaches the end of the reader and no data is read, returns {@code null}.
     *
     * @param src the reader
     * @return a string representing the read data, possibly empty, or {@code null} if it reaches the end of the reader
     * and
     * no data is read
     * @throws IORuntimeException if an I/O error occurs
     */
    public static @Nullable String availableString(@Nonnull Reader src) throws IORuntimeException {
        return io.availableString(src);
    }

    /**
     * Reads a specified length of data from the reader as a string, and returns the string. If the specified length is
     * {@code 0}, returns an empty string without reading. Otherwise, this method keeps reading until the read number
     * reaches the specified length or no data is immediately available.
     * <p>
     * If it reaches the end of the reader and no data is read, returns {@code null}.
     *
     * @param src the reader
     * @param len the specified read length, must {@code >= 0}
     * @return a string representing the read data, possibly empty, or {@code null} if it reaches the end of the reader
     * and
     * no data is read
     * @throws IllegalArgumentException if the specified read length is illegal
     * @throws IORuntimeException       if an I/O error occurs
     */
    public static @Nullable String availableString(
        @Nonnull Reader src, int len
    ) throws IllegalArgumentException, IORuntimeException {
        return io.availableString(src, len);
    }

    /**
     * Reads available data from the input stream as a string with {@link CharsKit#defaultCharset()}, continuing until
     * no data is immediately available, and returns the string.
     * <p>
     * If it reaches the end of the stream and no data is read, returns {@code null}.
     *
     * @param src the input stream
     * @return a string with {@link CharsKit#defaultCharset()}, or {@code null} if it reaches the end of the stream and
     * no
     * data is read
     * @throws IORuntimeException if an I/O error occurs
     */
    public static @Nullable String availableString(@Nonnull InputStream src) throws IORuntimeException {
        return io.availableString(src);
    }

    /**
     * Reads available data from the input stream as a string with the specified charset, continuing until no data is
     * immediately available, and returns the string.
     * <p>
     * If it reaches the end of the stream and no data is read, returns {@code null}.
     *
     * @param src     the input stream
     * @param charset the specified charset
     * @return a string with the specified charset, or {@code null} if it reaches the end of the stream and no data is
     * read
     * @throws IORuntimeException if an I/O error occurs
     */
    public static @Nullable String availableString(
        @Nonnull InputStream src, @Nonnull Charset charset
    ) throws IORuntimeException {
        return io.availableString(src, charset);
    }

    /**
     * Reads available data from the channel as a string with {@link CharsKit#defaultCharset()}, continuing until no
     * data is immediately available, and returns the string.
     * <p>
     * If it reaches the end of the channel and no data is read, returns {@code null}.
     *
     * @param src the channel
     * @return a string with {@link CharsKit#defaultCharset()}, or {@code null} if it reaches the end of the channel and
     * no
     * data is read
     * @throws IORuntimeException if an I/O error occurs
     */
    public static @Nullable String availableString(@Nonnull ReadableByteChannel src) throws IORuntimeException {
        return io.availableString(src);
    }

    /**
     * Reads available data from the channel as a string with the specified charset, continuing until no data is
     * immediately available, and returns the string.
     * <p>
     * If it reaches the end of the channel and no data is read, returns {@code null}.
     *
     * @param src     the channel
     * @param charset the specified charset
     * @return a string with the specified charset, or {@code null} if it reaches the end of the channel and no data is
     * read
     * @throws IORuntimeException if an I/O error occurs
     */
    public static @Nullable String availableString(
        @Nonnull ReadableByteChannel src, @Nonnull Charset charset
    ) throws IORuntimeException {
        return io.availableString(src, charset);
    }

    /**
     * Reads available data from the reader into the appender, until no data is immediately available, and returns the
     * actual number of chars read.
     * <p>
     * If it reaches the end of the reader and no data is read, returns {@code -1}.
     *
     * @param src the reader
     * @param dst the appender
     * @return the actual number of chars read, possibly {@code 0}, or {@code -1} if it reaches the end of the reader
     * and no data is read
     * @throws IORuntimeException if an I/O error occurs
     */
    public static long availableTo(@Nonnull Reader src, @Nonnull Appendable dst) throws IORuntimeException {
        return io.availableTo(src, dst);
    }

    /**
     * Reads a specified length of data from the reader into the appender, until the read number reaches the specified
     * length or no data is immediately available, returns the actual number of chars read.
     * <p>
     * If the specified length is {@code 0}, returns {@code 0} without reading; if it reaches the end of the reader and
     * no
     * data is read, returns {@code -1}.
     *
     * @param src the reader
     * @param dst the appender
     * @param len the specified length, must {@code >= 0}
     * @return the actual number of chars read, possibly {@code 0}, or {@code -1} if it reaches the end of the reader
     * and no data is read
     * @throws IllegalArgumentException if the specified read length is illegal
     * @throws IORuntimeException       if an I/O error occurs
     */
    public static long availableTo(
        @Nonnull Reader src, @Nonnull Appendable dst, long len
    ) throws IllegalArgumentException, IORuntimeException {
        return io.availableTo(src, dst, len);
    }

    /**
     * Reads available data from the reader into the appender, until no data is immediately available, and returns the
     * actual number of chars read.
     * <p>
     * If it reaches the end of the reader and no data is read, returns {@code -1}.
     *
     * @param src the reader
     * @param dst the appender
     * @param buf the buffer used to read data
     * @return the actual number of chars read, possibly {@code 0}, or {@code -1} if it reaches the end of the reader
     * and no data is read
     * @throws IllegalArgumentException if the specified buffer size is illegal
     * @throws IORuntimeException       if an I/O error occurs
     */
    public static long availableTo(
        @Nonnull Reader src, @Nonnull Appendable dst, char @Nonnull [] buf
    ) throws IllegalArgumentException, IORuntimeException {
        IOChecker.checkBufSize(buf.length);
        return readTo0(src, dst, buf, IOChecker.availableChecker());
    }

    /**
     * Reads a specified length of data from the reader into the appender, until the read number reaches the specified
     * length or no data is immediately available, returns the actual number of chars read.
     * <p>
     * If the specified length is {@code 0}, returns {@code 0} without reading; if it reaches the end of the reader and
     * no
     * data is read, returns {@code -1}.
     *
     * @param src the reader
     * @param dst the appender
     * @param len the specified length, must {@code >= 0}
     * @param buf the buffer used to read data
     * @return the actual number of chars read, possibly {@code 0}, or {@code -1} if it reaches the end of the reader
     * and no data is read
     * @throws IllegalArgumentException if the specified buffer size or length is illegal
     * @throws IORuntimeException       if an I/O error occurs
     */
    public static long availableTo(
        @Nonnull Reader src, @Nonnull Appendable dst, long len, char @Nonnull [] buf
    ) throws IllegalArgumentException, IORuntimeException {
        IOChecker.checkLen(len);
        IOChecker.checkBufSize(buf.length);
        return readTo0(src, dst, len, buf, IOChecker.availableChecker());
    }

    /**
     * Reads available data from the reader into the destination array, until the read number reaches the array's length
     * or no data is immediately available, and returns the actual number of chars read.
     * <p>
     * If the array's length is {@code 0}, returns {@code 0} without reading. If it reaches the end of the reader and no
     * data is read, returns {@code -1}.
     *
     * @param src the reader
     * @param dst the destination array
     * @return the actual number of chars read, possibly {@code 0}, or {@code -1} if it reaches the end of the reader
     * and no data is read
     * @throws IORuntimeException if an I/O error occurs
     */
    public static int availableTo(@Nonnull Reader src, char @Nonnull [] dst) throws IORuntimeException {
        return io.availableTo(src, dst);
    }

    /**
     * Reads a specified length of data from the reader into the destination array, starting at the specified offset,
     * until the read number reaches the specified length or no data is immediately available, and returns the actual
     * number of chars read.
     * <p>
     * If the specified length is {@code 0}, returns {@code 0} without reading. If it reaches the end of the reader and
     * no
     * data is read, returns {@code -1}.
     *
     * @param src the reader
     * @param dst the destination array
     * @param off the specified offset of the array
     * @param len the specified length to read
     * @return the actual number of chars read, possibly {@code 0}, or {@code -1} if it reaches the end of the reader
     * and no data is read
     * @throws IndexOutOfBoundsException if the arguments are out of bounds
     * @throws IORuntimeException        if an I/O error occurs
     */
    public static int availableTo(
        @Nonnull Reader src, char @Nonnull [] dst, int off, int len
    ) throws IndexOutOfBoundsException, IORuntimeException {
        return io.availableTo(src, dst, off, len);
    }

    /**
     * Reads available data from the reader into the destination buffer, until it reaches the end of the buffer or no
     * data
     * is immediately available, and returns the actual number of chars read.
     * <p>
     * If the destination buffer's remaining is {@code 0}, returns {@code 0} without reading; if it reaches the end of
     * the
     * reader and no data is read, returns {@code -1}.
     * <p>
     * The buffer's position increments by the actual read number.
     *
     * @param src the reader
     * @param dst the destination buffer, must be writable
     * @return the actual number of chars read, possibly {@code 0}, or {@code -1} if it reaches the end of the reader
     * and no data is read
     * @throws IORuntimeException if an I/O error occurs
     */
    public static int availableTo(@Nonnull Reader src, @Nonnull CharBuffer dst) throws IORuntimeException {
        return io.availableTo(src, dst);
    }

    /**
     * Reads a specified length of data from the reader into the destination buffer, until the read number reaches the
     * specified length or reaches the end of the buffer or no data is immediately available, and returns the actual
     * number of chars read.
     * <p>
     * If the specified length or destination buffer's remaining is {@code 0}, returns {@code 0} without reading; if
     * it reaches the end of the reader and no data is read, returns {@code -1}.
     * <p>
     * The buffer's position increments by the actual read number.
     *
     * @param src the reader
     * @param dst the specified buffer, must be writable
     * @param len the specified length, must {@code >= 0}
     * @return the actual number of chars read, possibly {@code 0}, or {@code -1} if it reaches the end of the reader
     * and no data is read
     * @throws IllegalArgumentException if the specified read length is illegal
     * @throws IORuntimeException       if an I/O error occurs
     */
    public static int availableTo(
        @Nonnull Reader src, @Nonnull CharBuffer dst, int len
    ) throws IllegalArgumentException, IORuntimeException {
        return io.availableTo(src, dst, len);
    }

    @SuppressWarnings("resource")
    static byte @Nullable [] read0(
        @Nonnull InputStream src, int bufSize, @Nonnull ReadChecker readChecker
    ) throws IORuntimeException {
        BytesBuilder builder = null;
        try {
            int available = src.available();
            byte[] buf = new byte[available > 0 ? available : bufSize];
            int off = 0;
            while (true) {
                int readSize = src.read(buf, off, buf.length - off);
                if (readChecker.readEnd(readSize)) {
                    if (builder != null) {
                        builder.append(buf, 0, off);
                        return builder.toByteArray();
                    }
                    int actualCount = readChecker.actualCount(readSize, off);
                    if (actualCount < 0) {
                        return null;
                    }
                    return Arrays.copyOfRange(buf, 0, off);
                }
                off += readSize;
                if (off == buf.length) {
                    if (builder == null) {
                        int r = src.read();
                        if (r < 0) {
                            return buf;
                        }
                        builder = new BytesBuilder(buf.length + 1);
                        builder.append(buf);
                        builder.append(r);
                    } else {
                        builder.append(buf);
                    }
                    off = 0;
                }
            }
        } catch (IOException e) {
            throw new IORuntimeException(e);
        } finally {
            if (builder != null) {
                builder.close();
            }
        }
    }

    static byte @Nullable [] read0(
        @Nonnull InputStream src, int len, int bufSize, @Nonnull ReadChecker readChecker
    ) throws IllegalArgumentException, IORuntimeException {
        if (len == 0) {
            return new byte[0];
        }
        try {
            byte[] buf = new byte[len];
            int off = 0;
            while (off < len) {
                int readSize = src.read(buf, off, buf.length - off);
                if (readChecker.readEnd(readSize)) {
                    int actualCount = readChecker.actualCount(readSize, off);
                    if (actualCount < 0) {
                        return null;
                    }
                    return Arrays.copyOfRange(buf, 0, off);
                }
                off += readSize;
            }
            return buf;
        } catch (IOException e) {
            throw new IORuntimeException(e);
        }
    }

    @SuppressWarnings("resource")
    static @Nullable ByteBuffer read0(
        @Nonnull ReadableByteChannel src, int bufSize, @Nonnull ReadChecker readChecker
    ) throws IORuntimeException {
        BytesBuilder builder = null;
        try {
            ByteBuffer dst = ByteBuffer.allocate(bufSize);
            int readSize;
            while (true) {
                readSize = src.read(dst);
                if (readChecker.readEnd(readSize) || readSize == 0) {
                    break;
                }
                if (dst.remaining() == 0) {
                    if (builder == null) {
                        int lastIndex = dst.capacity() - 1;
                        byte b = dst.get(lastIndex);
                        dst.position(lastIndex);
                        int r = src.read(dst);
                        dst.position(0);
                        if (r <= 0) {
                            return dst;
                        }
                        builder = new BytesBuilder(dst.capacity() + 1);
                        dst.limit(lastIndex);
                        builder.append(dst);
                        builder.append(b);
                        dst.limit(dst.capacity());
                        builder.append(dst);
                    } else {
                        dst.flip();
                        builder.append(dst);
                    }
                    dst.flip();
                }
            }
            if (builder == null) {
                int actualCount = readChecker.actualCount(readSize, dst.position());
                if (actualCount < 0) {
                    return null;
                }
                return ByteBuffer.wrap(Arrays.copyOfRange(dst.array(), 0, dst.position()));
            } else {
                if (dst.position() > 0) {
                    dst.flip();
                    builder.append(dst);
                }
                return builder.toByteBuffer();
            }
        } catch (IOException e) {
            throw new IORuntimeException(e);
        } finally {
            if (builder != null) {
                builder.close();
            }
        }
    }

    static @Nullable ByteBuffer read0(
        @Nonnull ReadableByteChannel src, int len, int bufSize, @Nonnull ReadChecker readChecker
    ) throws IllegalArgumentException, IORuntimeException {
        if (len == 0) {
            return ByteBuffer.allocate(0);
        }
        try {
            ByteBuffer dst = ByteBuffer.allocate(len);
            while (dst.remaining() > 0) {
                int readSize = src.read(dst);
                if (readChecker.readEnd(readSize) || readSize == 0) {
                    int actualCount = readChecker.actualCount(readSize, dst.position());
                    if (actualCount < 0) {
                        return null;
                    }
                    return ByteBuffer.wrap(Arrays.copyOfRange(dst.array(), 0, dst.position()));
                }
            }
            dst.flip();
            return dst;
        } catch (IOException e) {
            throw new IORuntimeException(e);
        }
    }

    static long readTo0(
        @Nonnull InputStream src, @Nonnull OutputStream dst, int bufSize, @Nonnull ReadChecker readChecker
    ) throws IORuntimeException {
        byte[] buf = new byte[bufSize];
        return readTo0(src, dst, buf, readChecker);
    }

    static long readTo0(
        @Nonnull InputStream src, @Nonnull OutputStream dst, byte @Nonnull [] buf, @Nonnull ReadChecker readChecker
    ) throws IORuntimeException {
        try {
            long count = 0;
            while (true) {
                int readSize = src.read(buf);
                if (readChecker.readEnd(readSize)) {
                    return readChecker.actualCount(readSize, count);
                }
                dst.write(buf, 0, readSize);
                count += readSize;
            }
        } catch (Exception e) {
            throw new IORuntimeException(e);
        }
    }

    static long readTo0(
        @Nonnull InputStream src, @Nonnull OutputStream dst, long len, int bufSize, @Nonnull ReadChecker readChecker
    ) throws IORuntimeException {
        if (len == 0) {
            return 0;
        }
        byte[] buf = new byte[(int) Math.min(len, bufSize)];
        return readTo0(src, dst, len, buf, readChecker);
    }

    static long readTo0(
        @Nonnull InputStream src, @Nonnull OutputStream dst, long len, byte @Nonnull [] buf,
        @Nonnull ReadChecker readChecker
    ) throws IORuntimeException {
        if (len == 0) {
            return 0;
        }
        try {
            long count = 0;
            while (count < len) {
                int readSize = src.read(buf, 0, (int) Math.min(buf.length, len - count));
                if (readChecker.readEnd(readSize)) {
                    return readChecker.actualCount(readSize, count);
                }
                dst.write(buf, 0, readSize);
                count += readSize;
            }
            return count;
        } catch (Exception e) {
            throw new IORuntimeException(e);
        }
    }

    static long readTo0(
        @Nonnull InputStream src, @Nonnull WritableByteChannel dst, int bufSize, @Nonnull ReadChecker readChecker
    ) throws IORuntimeException {
        byte[] arr = new byte[bufSize];
        return readTo0(src, dst, arr, readChecker);
    }

    static long readTo0(
        @Nonnull InputStream src, @Nonnull WritableByteChannel dst, byte @Nonnull [] buf,
        @Nonnull ReadChecker readChecker
    ) throws IORuntimeException {
        try {
            ByteBuffer bufWrapper = ByteBuffer.wrap(buf);
            long count = 0;
            while (true) {
                int readSize = src.read(buf);
                if (readChecker.readEnd(readSize)) {
                    return readChecker.actualCount(readSize, count);
                }
                bufWrapper.position(0);
                bufWrapper.limit(readSize);
                BufferKit.readTo(bufWrapper, dst);
                count += readSize;
            }
        } catch (Exception e) {
            throw new IORuntimeException(e);
        }
    }

    static long readTo0(
        @Nonnull InputStream src,
        @Nonnull WritableByteChannel dst,
        long len,
        int bufSize,
        @Nonnull ReadChecker readChecker
    ) throws IORuntimeException {
        if (len == 0) {
            return 0;
        }
        byte[] arr = new byte[(int) Math.min(len, bufSize)];
        return readTo0(src, dst, len, arr, readChecker);
    }

    static long readTo0(
        @Nonnull InputStream src,
        @Nonnull WritableByteChannel dst,
        long len,
        byte @Nonnull [] buf,
        @Nonnull ReadChecker readChecker
    ) throws IORuntimeException {
        if (len == 0) {
            return 0;
        }
        try {
            ByteBuffer bufWrapper = ByteBuffer.wrap(buf);
            long count = 0;
            while (count < len) {
                int readSize = src.read(buf, 0, (int) Math.min(buf.length, len - count));
                if (readChecker.readEnd(readSize)) {
                    return readChecker.actualCount(readSize, count);
                }
                bufWrapper.position(0);
                bufWrapper.limit(readSize);
                BufferKit.readTo(bufWrapper, dst);
                count += readSize;
            }
            return count;
        } catch (Exception e) {
            throw new IORuntimeException(e);
        }
    }

    static int readTo0(
        @Nonnull InputStream src, byte @Nonnull [] dst, int off, int len, @Nonnull ReadChecker readChecker
    ) throws IORuntimeException {
        if (len == 0) {
            return 0;
        }
        try {
            int count = 0;
            while (count < len) {
                int readSize = src.read(dst, off + count, len - count);
                if (readChecker.readEnd(readSize)) {
                    return readChecker.actualCount(readSize, count);
                }
                count += readSize;
            }
            return count;
        } catch (Exception e) {
            throw new IORuntimeException(e);
        }
    }

    static int readTo0(
        @Nonnull InputStream src, @Nonnull ByteBuffer dst, int len, @Nonnull ReadChecker readChecker
    ) throws IORuntimeException {
        if (len == 0 || dst.remaining() == 0) {
            return 0;
        }
        return readTo0WithActualLen(src, dst, Math.min(dst.remaining(), len), readChecker);
    }

    static long readTo0(
        @Nonnull ReadableByteChannel src,
        @Nonnull OutputStream dst,
        int bufSize,
        @Nonnull ReadChecker readChecker
    ) throws IORuntimeException {
        byte[] buf = new byte[bufSize];
        return readTo0(src, dst, buf, readChecker);
    }

    static long readTo0(
        @Nonnull ReadableByteChannel src,
        @Nonnull OutputStream dst,
        byte @Nonnull [] buf,
        @Nonnull ReadChecker readChecker
    ) throws IORuntimeException {
        try {
            ByteBuffer bufWrapper = ByteBuffer.wrap(buf);
            long count = 0;
            while (true) {
                int readSize = src.read(bufWrapper);
                if (readChecker.readEnd(readSize)) {
                    return readChecker.actualCount(readSize, count);
                }
                if (readSize == 0) {
                    return readChecker.actualCount(0, count);
                }
                bufWrapper.flip();
                BufferKit.readTo(bufWrapper, dst);
                count += readSize;
                bufWrapper.clear();
            }
        } catch (Exception e) {
            throw new IORuntimeException(e);
        }
    }

    static long readTo0(
        @Nonnull ReadableByteChannel src,
        @Nonnull OutputStream dst,
        long len,
        int bufSize,
        @Nonnull ReadChecker readChecker
    ) throws IORuntimeException {
        if (len == 0) {
            return 0;
        }
        int actualBufSize = (int) Math.min(len, bufSize);
        byte[] buf = new byte[actualBufSize];
        return readTo0(src, dst, len, buf, readChecker);
    }

    static long readTo0(
        @Nonnull ReadableByteChannel src,
        @Nonnull OutputStream dst,
        long len,
        byte @Nonnull [] buf,
        @Nonnull ReadChecker readChecker
    ) throws IORuntimeException {
        if (len == 0) {
            return 0;
        }
        try {
            ByteBuffer bufWrapper = ByteBuffer.wrap(buf);
            long count = 0;
            while (count < len) {
                int actualSize = (int) Math.min(buf.length, len - count);
                bufWrapper.limit(actualSize);
                int readSize = src.read(bufWrapper);
                if (readChecker.readEnd(readSize)) {
                    return readChecker.actualCount(readSize, count);
                }
                if (readSize == 0) {
                    return readChecker.actualCount(0, count);
                }
                bufWrapper.flip();
                BufferKit.readTo(bufWrapper, dst);
                count += readSize;
                bufWrapper.clear();
            }
            return count;
        } catch (Exception e) {
            throw new IORuntimeException(e);
        }
    }

    static long readTo0(
        @Nonnull ReadableByteChannel src,
        @Nonnull WritableByteChannel dst,
        int bufSize,
        @Nonnull ReadChecker readChecker
    ) throws IORuntimeException {
        byte[] buf = new byte[bufSize];
        return readTo0(src, dst, buf, readChecker);
    }

    static long readTo0(
        @Nonnull ReadableByteChannel src,
        @Nonnull WritableByteChannel dst,
        byte @Nonnull [] buf,
        @Nonnull ReadChecker readChecker
    ) throws IORuntimeException {
        try {
            ByteBuffer bufWrapper = ByteBuffer.wrap(buf);
            long count = 0;
            while (true) {
                int readSize = src.read(bufWrapper);
                if (readChecker.readEnd(readSize)) {
                    return readChecker.actualCount(readSize, count);
                }
                if (readSize == 0) {
                    return readChecker.actualCount(0, count);
                }
                bufWrapper.flip();
                BufferKit.readTo(bufWrapper, dst);
                count += readSize;
                bufWrapper.clear();
            }
        } catch (Exception e) {
            throw new IORuntimeException(e);
        }
    }

    static long readTo0(
        @Nonnull ReadableByteChannel src,
        @Nonnull WritableByteChannel dst,
        long len,
        int bufSize,
        @Nonnull ReadChecker readChecker
    ) throws IORuntimeException {
        if (len == 0) {
            return 0;
        }
        int actualBufSize = (int) Math.min(len, bufSize);
        byte[] buf = new byte[actualBufSize];
        return readTo0(src, dst, len, buf, readChecker);
    }

    static long readTo0(
        @Nonnull ReadableByteChannel src,
        @Nonnull WritableByteChannel dst,
        long len,
        byte @Nonnull [] buf,
        @Nonnull ReadChecker readChecker
    ) throws IORuntimeException {
        if (len == 0) {
            return 0;
        }
        try {
            ByteBuffer bufWrapper = ByteBuffer.wrap(buf);
            long count = 0;
            while (count < len) {
                int actualSize = (int) Math.min(buf.length, len - count);
                bufWrapper.limit(actualSize);
                int readSize = src.read(bufWrapper);
                if (readChecker.readEnd(readSize)) {
                    return readChecker.actualCount(readSize, count);
                }
                if (readSize == 0) {
                    return readChecker.actualCount(0, count);
                }
                bufWrapper.flip();
                BufferKit.readTo(bufWrapper, dst);
                count += readSize;
                bufWrapper.clear();
            }
            return count;
        } catch (Exception e) {
            throw new IORuntimeException(e);
        }
    }

    static int readTo0(
        @Nonnull ReadableByteChannel src, @Nonnull ByteBuffer dst, @Nonnull ReadChecker readChecker
    ) throws IORuntimeException {
        if (dst.remaining() == 0) {
            return 0;
        }
        try {
            int count = 0;
            while (dst.hasRemaining()) {
                int readSize = src.read(dst);
                if (readChecker.readEnd(readSize)) {
                    return readChecker.actualCount(readSize, count);
                }
                if (readSize == 0) {
                    return count;
                }
                count += readSize;
            }
            return count;
        } catch (Exception e) {
            throw new IORuntimeException(e);
        }
    }

    static int readTo0(
        @Nonnull ReadableByteChannel src, @Nonnull ByteBuffer dst, int len, @Nonnull ReadChecker readChecker
    ) throws IORuntimeException {
        if (len == 0) {
            return 0;
        }
        int remaining = dst.remaining();
        if (remaining == 0) {
            return 0;
        }
        int pos = dst.position();
        int oldLimit = dst.limit();
        int actualLen = Math.min(remaining, len);
        dst.limit(pos + actualLen);
        int ret;
        try {
            ret = readTo0(src, dst, readChecker);
        } finally {
            dst.limit(oldLimit);
        }
        if (ret > 0) {
            dst.position(pos + ret);
        }
        return ret;
    }

    static int readTo0WithActualLen(
        @Nonnull InputStream src, @Nonnull ByteBuffer dst, int actualLen, @Nonnull ReadChecker readChecker
    ) throws IORuntimeException {
        try {
            if (dst.hasArray()) {
                int pos = dst.position();
                int ret = readTo0(src, dst.array(), BufferKit.arrayStartIndex(dst), actualLen, readChecker);
                if (ret <= 0) {
                    return ret;
                }
                dst.position(pos + ret);
                return ret;
            } else {
                byte[] buf = new byte[actualLen];
                int ret = readTo0(src, buf, 0, buf.length, readChecker);
                if (ret <= 0) {
                    return ret;
                }
                dst.put(buf, 0, ret);
                return ret;
            }
        } catch (Exception e) {
            throw new IORuntimeException(e);
        }
    }

    @SuppressWarnings("resource")
    static char @Nullable [] read0(
        @Nonnull Reader src, int bufSize, @Nonnull ReadChecker readChecker
    ) throws IORuntimeException {
        CharsBuilder builder = null;
        try {
            char[] buf = new char[bufSize];
            int off = 0;
            while (true) {
                int readSize = src.read(buf, off, buf.length - off);
                if (readChecker.readEnd(readSize)) {
                    if (builder != null) {
                        builder.append(buf, 0, off);
                        return builder.toCharArray();
                    }
                    int actualCount = readChecker.actualCount(readSize, off);
                    if (actualCount < 0) {
                        return null;
                    }
                    return Arrays.copyOfRange(buf, 0, off);
                }
                off += readSize;
                if (off == buf.length) {
                    if (builder == null) {
                        int r = src.read();
                        if (r < 0) {
                            return buf;
                        }
                        builder = new CharsBuilder(buf.length + 1);
                        builder.append(buf);
                        builder.append(r);
                    } else {
                        builder.append(buf);
                    }
                    off = 0;
                }
            }
        } catch (IOException e) {
            throw new IORuntimeException(e);
        } finally {
            if (builder != null) {
                builder.close();
            }
        }
    }

    static char @Nullable [] read0(
        @Nonnull Reader src, int len, int bufSize, @Nonnull ReadChecker readChecker
    ) throws IllegalArgumentException, IORuntimeException {
        if (len == 0) {
            return new char[0];
        }
        try {
            char[] buf = new char[len];
            int off = 0;
            while (off < len) {
                int readSize = src.read(buf, off, buf.length - off);
                if (readChecker.readEnd(readSize)) {
                    int actualCount = readChecker.actualCount(readSize, off);
                    if (actualCount < 0) {
                        return null;
                    }
                    return Arrays.copyOfRange(buf, 0, off);
                }
                off += readSize;
            }
            return buf;
        } catch (IOException e) {
            throw new IORuntimeException(e);
        }
    }

    static long readTo0(
        @Nonnull Reader src, @Nonnull Appendable dst, int bufSize, @Nonnull ReadChecker readChecker
    ) throws IORuntimeException {
        char[] buf = new char[bufSize];
        return readTo0(src, dst, buf, readChecker);
    }

    static long readTo0(
        @Nonnull Reader src, @Nonnull Appendable dst, char @Nonnull [] buf, @Nonnull ReadChecker readChecker
    ) throws IORuntimeException {
        try {
            long count = 0;
            while (true) {
                int readSize = src.read(buf);
                if (readChecker.readEnd(readSize)) {
                    return readChecker.actualCount(readSize, count);
                }
                IOKit.write(buf, 0, readSize, dst);
                count += readSize;
            }
        } catch (Exception e) {
            throw new IORuntimeException(e);
        }
    }

    static long readTo0(
        @Nonnull Reader src, @Nonnull Appendable dst, long len, int bufSize, @Nonnull ReadChecker readChecker
    ) throws IORuntimeException {
        if (len == 0) {
            return 0;
        }
        char[] buf = new char[(int) Math.min(len, bufSize)];
        return readTo0(src, dst, len, buf, readChecker);
    }

    static long readTo0(
        @Nonnull Reader src, @Nonnull Appendable dst, long len, char @Nonnull [] buf, @Nonnull ReadChecker readChecker
    ) throws IORuntimeException {
        if (len == 0) {
            return 0;
        }
        try {
            long count = 0;
            while (count < len) {
                int readSize = src.read(buf, 0, (int) Math.min(buf.length, len - count));
                if (readChecker.readEnd(readSize)) {
                    return readChecker.actualCount(readSize, count);
                }
                IOKit.write(buf, 0, readSize, dst);
                count += readSize;
            }
            return count;
        } catch (Exception e) {
            throw new IORuntimeException(e);
        }
    }

    static int readTo0(
        @Nonnull Reader src, char @Nonnull [] dst, int off, int len, @Nonnull ReadChecker readChecker
    ) throws IORuntimeException {
        if (len == 0) {
            return 0;
        }
        try {
            int count = 0;
            while (count < len) {
                int readSize = src.read(dst, off + count, len - count);
                if (readChecker.readEnd(readSize)) {
                    return readChecker.actualCount(readSize, count);
                }
                count += readSize;
            }
            return count;
        } catch (Exception e) {
            throw new IORuntimeException(e);
        }
    }

    static int readTo0(
        @Nonnull Reader src, @Nonnull CharBuffer dst, int len, @Nonnull ReadChecker readChecker
    ) throws IORuntimeException {
        if (len == 0 || dst.remaining() == 0) {
            return 0;
        }
        return readTo0WithActualLen(src, dst, Math.min(dst.remaining(), len), readChecker);
    }

    static int readTo0WithActualLen(
        @Nonnull Reader src, @Nonnull CharBuffer dst, int actualLen, @Nonnull ReadChecker readChecker
    ) throws IORuntimeException {
        try {
            if (dst.hasArray()) {
                int pos = dst.position();
                int ret = readTo0(src, dst.array(), BufferKit.arrayStartIndex(dst), actualLen, readChecker);
                if (ret <= 0) {
                    return ret;
                }
                dst.position(pos + ret);
                return ret;
            } else {
                char[] buf = new char[actualLen];
                int ret = readTo0(src, buf, 0, buf.length, readChecker);
                if (ret <= 0) {
                    return ret;
                }
                dst.put(buf, 0, ret);
                return ret;
            }
        } catch (Exception e) {
            throw new IORuntimeException(e);
        }
    }

    /**
     * Writes all data from the given array to the specified output stream.
     *
     * @param src the given array
     * @param dst the specified output stream
     * @throws IORuntimeException if an I/O error occurs
     */
    public static void write(byte @Nonnull [] src, @Nonnull OutputStream dst) throws IORuntimeException {
        ByteIO.defaultIO().write(src, dst);
    }

    /**
     * Writes a specified length of data from the given array, starting at the specified offset, to the specified output
     * stream.
     *
     * @param src the given array
     * @param off the specified offset
     * @param len the specified length
     * @param dst the specified output stream
     * @throws IndexOutOfBoundsException if the specified offset or length is out of bounds
     * @throws IORuntimeException        if an I/O error occurs
     */
    public static void write(
        byte @Nonnull [] src, int off, int len, @Nonnull OutputStream dst
    ) throws IndexOutOfBoundsException, IORuntimeException {
        ByteIO.defaultIO().write(src, off, len, dst);
    }

    /**
     * Writes all data from the given {@link ByteBuffer} to the specified output stream.
     *
     * @param src the given buffer
     * @param dst the specified output stream
     * @throws IORuntimeException if an I/O error occurs
     */
    public static void write(@Nonnull ByteBuffer src, @Nonnull OutputStream dst) throws IORuntimeException {
        ByteIO.defaultIO().write(src, dst);
    }

    /**
     * Writes all data from the given array to the specified writable byte channel.
     *
     * @param src the given array
     * @param dst the specified writable byte channel
     * @throws IORuntimeException if an I/O error occurs
     */
    public static void write(byte @Nonnull [] src, @Nonnull WritableByteChannel dst) throws IORuntimeException {
        ByteIO.defaultIO().write(src, dst);
    }

    /**
     * Writes a specified length of data from the given array, starting at the specified offset, to the specified
     * writable byte channel.
     *
     * @param src the given array
     * @param off the specified offset
     * @param len the specified length
     * @param dst the specified writable byte channel
     * @throws IndexOutOfBoundsException if the specified offset or length is out of bounds
     * @throws IORuntimeException        if an I/O error occurs
     */
    public static void write(
        byte @Nonnull [] src, int off, int len, @Nonnull WritableByteChannel dst
    ) throws IndexOutOfBoundsException, IORuntimeException {
        ByteIO.defaultIO().write(ByteBuffer.wrap(src, off, len), dst);
    }

    /**
     * Writes all data from the given {@link ByteBuffer} to the specified writable byte channel.
     *
     * @param src the given buffer
     * @param dst the specified writable byte channel
     * @throws IORuntimeException if an I/O error occurs
     */
    public static void write(@Nonnull ByteBuffer src, @Nonnull WritableByteChannel dst) throws IORuntimeException {
        ByteIO.defaultIO().write(src, dst);
    }

    /**
     * Writes all data from the given array to the specified appender.
     *
     * @param src the given array
     * @param dst the specified appender
     * @throws IORuntimeException if an I/O error occurs
     */
    public static void write(char @Nonnull [] src, @Nonnull Appendable dst) throws IORuntimeException {
        write(src, 0, src.length, dst);
    }

    /**
     * Writes a specified length of data from the given array, starting at the specified offset, to the specified
     * appender.
     *
     * @param src the given array
     * @param off the specified offset
     * @param len the specified length
     * @param dst the specified appender
     * @throws IndexOutOfBoundsException if the specified offset or length is out of bounds
     * @throws IORuntimeException        if an I/O error occurs
     */
    public static void write(
        char @Nonnull [] src, int off, int len, @Nonnull Appendable dst
    ) throws IndexOutOfBoundsException, IORuntimeException {
        CharIO.defaultIO().write(src, off, len, dst);
    }

    /**
     * Writes the given string encoded with {@link CharsKit#defaultCharset()} to the specified output stream.
     *
     * @param src the given string
     * @param dst the specified output stream
     * @throws IORuntimeException if an I/O error occurs
     */
    public static void write(
        @Nonnull String src, @Nonnull OutputStream dst
    ) throws IORuntimeException {
        write(src, CharsKit.defaultCharset(), dst);
    }

    /**
     * Writes the given string encoded with the specified charset to the specified output stream.
     *
     * @param src     the given string
     * @param charset the specified charset
     * @param dst     the specified output stream
     * @throws IORuntimeException if an I/O error occurs
     */
    public static void write(
        @Nonnull String src, @Nonnull Charset charset, @Nonnull OutputStream dst
    ) throws IORuntimeException {
        ByteIO.defaultIO().write(src, charset, dst);
    }

    /**
     * Writes the given string encoded with {@link CharsKit#defaultCharset()} to the specified writable byte channel.
     *
     * @param src the given string
     * @param dst the specified writable byte channel
     * @throws IORuntimeException if an I/O error occurs
     */
    public static void write(
        @Nonnull String src, @Nonnull WritableByteChannel dst
    ) throws IORuntimeException {
        write(src, CharsKit.defaultCharset(), dst);
    }

    /**
     * Writes the given string encoded with the specified charset to the specified writable byte channel.
     *
     * @param src     the given string
     * @param charset the specified charset
     * @param dst     the specified writable byte channel
     * @throws IORuntimeException if an I/O error occurs
     */
    public static void write(
        @Nonnull String src, @Nonnull Charset charset, @Nonnull WritableByteChannel dst
    ) throws IORuntimeException {
        ByteIO.defaultIO().write(src, charset, dst);
    }

    /**
     * Closes the given closeable object.
     *
     * @param closeable the given closeable object
     * @throws IORuntimeException if an I/O error occurs
     */
    public static void close(@Nonnull AutoCloseable closeable) throws IORuntimeException {
        try {
            closeable.close();
        } catch (Exception e) {
            throw new IORuntimeException(e);
        }
    }

    /**
     * Flushes the given flushable object.
     *
     * @param flushable the given flushable object
     * @throws IORuntimeException if an I/O error occurs
     */
    public static void flush(@Nonnull Flushable flushable) throws IORuntimeException {
        try {
            flushable.flush();
        } catch (IOException e) {
            throw new IORuntimeException(e);
        }
    }

    /**
     * Wraps the given array as a new {@link InputStream}.
     * <p>
     * The result's support is as follows:
     * <ul>
     *     <li>mark/reset: supported and size-unlimited;</li>
     *     <li>close: invoking has no effect;</li>
     *     <li>thread safety: no;</li>
     * </ul>
     *
     * @param array the given array
     * @return the given array as a new {@link InputStream}
     */
    public static @Nonnull InputStream wrapInputStream(byte @Nonnull [] array) {
        return IOImpls.inputStream(array);
    }

    /**
     * Wraps a specified length of data from the given array, starting at the specified offset, as a new
     * {@link InputStream}.
     * <p>
     * The result's support is as follows:
     * <ul>
     *     <li>mark/reset: supported and size-unlimited;</li>
     *     <li>close: invoking has no effect;</li>
     *     <li>thread safety: no;</li>
     * </ul>
     *
     * @param array the given array
     * @param off   the specified offset
     * @param len   the specified length
     * @return the given array as a new {@link InputStream}
     * @throws IndexOutOfBoundsException if the bounds arguments are out of bounds
     */
    public static @Nonnull InputStream wrapInputStream(
        byte @Nonnull [] array, int off, int len
    ) throws IndexOutOfBoundsException {
        return IOImpls.inputStream(array, off, len);
    }

    /**
     * Wraps the given buffer as a new {@link InputStream}.
     * <p>
     * The stream reads from the buffer's current position and advances the buffer's position as data is read or
     * skipped. Its mark/reset operations use the buffer's mark/reset.
     * <p>
     * The result's support is as follows:
     * <ul>
     *     <li>mark/reset: supported and size-unlimited;</li>
     *     <li>close: invoking has no effect;</li>
     *     <li>thread safety: no;</li>
     * </ul>
     *
     * @param buffer the given buffer
     * @return the given buffer as a new {@link InputStream}
     */
    public static @Nonnull InputStream wrapInputStream(@Nonnull ByteBuffer buffer) {
        return IOImpls.inputStream(buffer);
    }

    /**
     * Wraps the given random access file, starting at the specified file pointer offset, as a new {@link InputStream}.
     * <p>
     * This method moves the file pointer of the given random access file to the specified offset. The returned stream
     * shares the file pointer with the given random access file: reading, skipping and resetting the stream move the
     * same file pointer, and changes to the file pointer of the given file affect the stream.
     * <p>
     * The result's support is as follows:
     * <ul>
     *     <li>mark/reset: supported via {@link RandomAccessFile#seek(long)};</li>
     *     <li>close: closes the random access file;</li>
     *     <li>thread safety: no;</li>
     * </ul>
     *
     * @param raf the given random access file
     * @param off the specified file pointer offset
     * @return the given random access file as a new {@link InputStream}
     * @throws IllegalArgumentException if the offset is negative
     * @throws IORuntimeException       if an I/O error occurs
     */
    public static @Nonnull InputStream wrapInputStream(
        @Nonnull RandomAccessFile raf, long off
    ) throws IllegalArgumentException, IORuntimeException {
        return IOImpls.inputStream(raf, off);
    }

    /**
     * Wraps the given reader as a new {@link InputStream} with {@link CharsKit#defaultCharset()}.
     * <p>
     * The result's support is as follows:
     * <ul>
     *     <li>mark/reset: based on the given reader;</li>
     *     <li>close: closes the reader;</li>
     *     <li>thread safety: no;</li>
     * </ul>
     *
     * @param reader the given reader
     * @return the given reader as a new {@link InputStream}
     */
    public static @Nonnull InputStream wrapInputStream(@Nonnull Reader reader) {
        return wrapInputStream(reader, CharsKit.defaultCharset());
    }

    /**
     * Wraps the given reader as a new {@link InputStream} with the specified charset.
     * <p>
     * The result's support is as follows:
     * <ul>
     *     <li>mark/reset: based on the given reader;</li>
     *     <li>close: closes the reader;</li>
     *     <li>thread safety: no;</li>
     * </ul>
     *
     * @param reader  the given reader
     * @param charset the specified charset
     * @return the given reader as a new {@link InputStream}
     */
    public static @Nonnull InputStream wrapInputStream(@Nonnull Reader reader, @Nonnull Charset charset) {
        return IOImpls.inputStream(reader, charset);
    }

    /**
     * Wraps the given reader as a new {@link InputStream} with the specified charset and conversion buffer size.
     *
     * @param reader     the given reader
     * @param charset    the specified charset
     * @param bufferSize the conversion buffer size, must {@code > 0}
     * @return the given reader as a new {@link InputStream}
     * @throws IllegalArgumentException if the buffer size is not positive
     */
    public static @Nonnull InputStream wrapInputStream(
        @Nonnull Reader reader, @Nonnull Charset charset, int bufferSize
    ) throws IllegalArgumentException {
        return IOImpls.inputStream(reader, charset, bufferSize);
    }

    /**
     * Wraps the given stream as a new {@link InputStream} of which readable number is limited to the specified limit.
     * <p>
     * The result's support is as follows:
     * <ul>
     *     <li>mark/reset: based on the given stream;</li>
     *     <li>close: closes the given stream;</li>
     *     <li>thread safety: no;</li>
     * </ul>
     *
     * @param stream the given stream
     * @param limit  the specified limit, must {@code >= 0}
     * @return the given stream as a new {@link InputStream} of which readable number is limited to the specified limit
     * @throws IllegalArgumentException if the limit argument is negative
     */
    public static @Nonnull InputStream limitedInputStream(
        @Nonnull InputStream stream, long limit
    ) throws IllegalArgumentException {
        return IOImpls.inputStream(stream, limit);
    }

    /**
     * Returns a singleton empty {@link InputStream}.
     *
     * @return a singleton empty {@link InputStream}
     */
    public static @Nonnull InputStream emptyInputStream() {
        return IOImpls.emptyInputStream();
    }

    /**
     * Wraps the given array as a new {@link Reader}.
     * <p>
     * The result's support is as follows:
     * <ul>
     *     <li>mark/reset: supported and size-unlimited;</li>
     *     <li>close: invoking has no effect;</li>
     *     <li>thread safety: no;</li>
     * </ul>
     *
     * @param array the given array
     * @return the given array as a new {@link Reader}
     */
    public static @Nonnull Reader wrapReader(char @Nonnull [] array) {
        return IOImpls.reader(array);
    }

    /**
     * Wraps a specified length of data from the given array, starting at the specified offset, as a new
     * {@link Reader}.
     * <p>
     * The result's support is as follows:
     * <ul>
     *     <li>mark/reset: supported and size-unlimited;</li>
     *     <li>close: invoking has no effect;</li>
     *     <li>thread safety: no;</li>
     * </ul>
     *
     * @param array the given array
     * @param off   the specified offset
     * @param len   the specified length
     * @return the given array as a new {@link Reader}
     * @throws IndexOutOfBoundsException if the bounds arguments are out of bounds
     */
    public static @Nonnull Reader wrapReader(
        char @Nonnull [] array, int off, int len
    ) throws IndexOutOfBoundsException {
        return IOImpls.reader(array, off, len);
    }

    /**
     * Wraps the given char sequence as a new {@link Reader}.
     * <p>
     * The result's support is as follows:
     * <ul>
     *     <li>mark/reset: supported and size-unlimited;</li>
     *     <li>close: invoking has no effect;</li>
     *     <li>thread safety: no;</li>
     * </ul>
     *
     * @param chars the given char sequence
     * @return the given char sequence as a new {@link Reader}
     */
    public static @Nonnull Reader wrapReader(@Nonnull CharSequence chars) {
        return IOImpls.reader(chars);
    }

    /**
     * Wraps the given char sequence, starting at the specified start index inclusive and ending at the specified end
     * index exclusive, as a new {@link Reader}.
     * <p>
     * The result's support is as follows:
     * <ul>
     *     <li>mark/reset: supported and size-unlimited;</li>
     *     <li>close: invoking has no effect;</li>
     *     <li>thread safety: no;</li>
     * </ul>
     *
     * @param chars the given char sequence
     * @param start the specified start index inclusive
     * @param end   the specified end index exclusive
     * @return the given char sequence as a new {@link Reader}
     * @throws IndexOutOfBoundsException if the bounds arguments are out of bounds
     */
    public static @Nonnull Reader wrapReader(
        @Nonnull CharSequence chars, int start, int end
    ) throws IndexOutOfBoundsException {
        return IOImpls.reader(chars, start, end);
    }

    /**
     * Wraps the given buffer as a new {@link Reader}.
     * <p>
     * The reader reads from the buffer's current position and advances the buffer's position as data is read or
     * skipped. Its mark/reset operations use the buffer's mark/reset.
     * <p>
     * The result's support is as follows:
     * <ul>
     *     <li>mark/reset: supported and size-unlimited;</li>
     *     <li>close: invoking has no effect;</li>
     *     <li>thread safety: no;</li>
     * </ul>
     *
     * @param buffer the given buffer
     * @return the given buffer as a new {@link Reader}
     */
    public static @Nonnull Reader wrapReader(@Nonnull CharBuffer buffer) {
        return IOImpls.reader(buffer);
    }

    /**
     * Wraps the given stream as a new {@link Reader} with {@link CharsKit#defaultCharset()}.
     * <p>
     * The result's support is as follows:
     * <ul>
     *     <li>mark/reset: based on the given stream;</li>
     *     <li>close: closes the stream;</li>
     *     <li>thread safety: no;</li>
     * </ul>
     *
     * @param stream the given stream
     * @return the given stream as a new {@link Reader}
     */
    public static @Nonnull Reader wrapReader(@Nonnull InputStream stream) {
        return wrapReader(stream, CharsKit.defaultCharset());
    }

    /**
     * Wraps the given stream as a new {@link Reader} with the specified charset.
     * <p>
     * The result's support is as follows:
     * <ul>
     *     <li>mark/reset: based on the given stream;</li>
     *     <li>close: closes the stream;</li>
     *     <li>thread safety: no;</li>
     * </ul>
     *
     * @param stream  the given stream
     * @param charset the specified charset
     * @return the given stream as a new {@link Reader}
     */
    public static @Nonnull Reader wrapReader(@Nonnull InputStream stream, @Nonnull Charset charset) {
        return IOImpls.reader(stream, charset);
    }

    /**
     * Wraps the given stream as a new {@link Reader} with the specified charset and conversion buffer size.
     *
     * @param stream     the given stream
     * @param charset    the specified charset
     * @param bufferSize the conversion buffer size, must {@code > 0}
     * @return the given stream as a new {@link Reader}
     * @throws IllegalArgumentException if the buffer size is not positive
     */
    public static @Nonnull Reader wrapReader(
        @Nonnull InputStream stream, @Nonnull Charset charset, int bufferSize
    ) throws IllegalArgumentException {
        return IOImpls.reader(stream, charset, bufferSize);
    }

    /**
     * Wraps the given reader as a new {@link Reader} of which readable number is limited to the specified limit.
     * <p>
     * The result's support is as follows:
     * <ul>
     *     <li>mark/reset: based on the given reader;</li>
     *     <li>close: closes the given reader;</li>
     *     <li>thread safety: no;</li>
     * </ul>
     *
     * @param reader the given reader
     * @param limit  the specified limit, must {@code >= 0}
     * @return the given reader as a new {@link Reader} of which readable number is limited to the specified limit
     * @throws IllegalArgumentException if the limit argument is negative
     */
    public static @Nonnull Reader limitedReader(@Nonnull Reader reader, long limit) throws IllegalArgumentException {
        return IOImpls.reader(reader, limit);
    }

    /**
     * Returns a singleton empty {@link Reader}.
     *
     * @return a singleton empty {@link Reader}
     */
    public static @Nonnull Reader emptyReader() {
        return IOImpls.emptyReader();
    }

    /**
     * Wraps the given array as a new {@link OutputStream}.
     * <p>
     * The result's support is as follows:
     * <ul>
     *     <li>capacity: in bounds of the array;</li>
     *     <li>close: invoking has no effect;</li>
     *     <li>flush: invoking has no effect;</li>
     *     <li>thread safety: no;</li>
     * </ul>
     *
     * @param array the given array
     * @return the given array as a new {@link OutputStream}
     */
    public static @Nonnull OutputStream wrapOutputStream(byte @Nonnull [] array) {
        return IOImpls.outputStream(array);
    }

    /**
     * Wraps a specified length of data from the given array, starting at the specified offset, as a new
     * {@link OutputStream}.
     * <p>
     * The result's support is as follows:
     * <ul>
     *     <li>capacity: in specified bounds of the array;</li>
     *     <li>close: invoking has no effect;</li>
     *     <li>flush: invoking has no effect;</li>
     *     <li>thread safety: no;</li>
     * </ul>
     *
     * @param array the given array
     * @param off   the specified offset
     * @param len   the specified length
     * @return the given array as a new {@link OutputStream}
     * @throws IndexOutOfBoundsException if the bounds arguments are out of bounds
     */
    public static @Nonnull OutputStream wrapOutputStream(
        byte @Nonnull [] array, int off, int len
    ) throws IndexOutOfBoundsException {
        return IOImpls.outputStream(array, off, len);
    }

    /**
     * Wraps the given buffer as a new {@link OutputStream}.
     * <p>
     * The stream writes into the buffer's remaining space and advances the buffer's position as data is written.
     * <p>
     * The result's support is as follows:
     * <ul>
     *     <li>capacity: in bounds of the buffer;</li>
     *     <li>close: invoking has no effect;</li>
     *     <li>flush: invoking has no effect;</li>
     *     <li>thread safety: no;</li>
     * </ul>
     *
     * @param buffer the given buffer, must be writable
     * @return the given buffer as a new {@link OutputStream}
     */
    public static @Nonnull OutputStream wrapOutputStream(@Nonnull ByteBuffer buffer) {
        return IOImpls.outputStream(buffer);
    }

    /**
     * Wraps the given random access file, starting at the specified file pointer offset, as a new
     * {@link OutputStream}.
     * <p>
     * This method moves the file pointer of the given random access file to the specified offset. The returned stream
     * shares the file pointer with the given random access file: writing moves the same file pointer, and changes to
     * the file pointer of the given file affect the stream.
     * <p>
     * The result's support is as follows:
     * <ul>
     *     <li>capacity: determined by the random access file;</li>
     *     <li>close: closes the random access file;</li>
     *     <li>flush: flushes the random access file;</li>
     *     <li>thread safety: no;</li>
     * </ul>
     *
     * @param raf the given random access file
     * @param off the specified file pointer offset
     * @return the given random access file as a new {@link OutputStream}
     * @throws IllegalArgumentException if the offset is negative
     * @throws IORuntimeException       if an I/O error occurs
     */
    public static @Nonnull OutputStream wrapOutputStream(
        @Nonnull RandomAccessFile raf, long off
    ) throws IllegalArgumentException, IORuntimeException {
        return IOImpls.outputStream(raf, off);
    }

    /**
     * Wraps the given appender as a new {@link OutputStream} with {@link CharsKit#defaultCharset()}.
     * <p>
     * The result's support is as follows:
     * <ul>
     *     <li>capacity: determined by the appender;</li>
     *     <li>close: closes the appender if it is {@link AutoCloseable};</li>
     *     <li>flush: flushes the appender if it is {@link Flushable};</li>
     *     <li>thread safety: no;</li>
     * </ul>
     *
     * @param appender the given appender
     * @return the given appender as a new {@link OutputStream}
     */
    public static @Nonnull OutputStream wrapOutputStream(@Nonnull Appendable appender) {
        return wrapOutputStream(appender, CharsKit.defaultCharset());
    }

    /**
     * Wraps the given appender as a new {@link OutputStream} with the specified charset.
     * <p>
     * The result's support is as follows:
     * <ul>
     *     <li>capacity: determined by the appender;</li>
     *     <li>close: closes the appender if it is {@link AutoCloseable};</li>
     *     <li>flush: flushes the appender if it is {@link Flushable};</li>
     *     <li>thread safety: no;</li>
     * </ul>
     *
     * @param appender the given appender
     * @param charset  the specified charset
     * @return the given appender as a new {@link OutputStream}
     */
    public static @Nonnull OutputStream wrapOutputStream(@Nonnull Appendable appender, @Nonnull Charset charset) {
        return IOImpls.outputStream(appender, charset);
    }

    /**
     * Wraps the given appender as a new {@link OutputStream} with the specified charset and conversion buffer size.
     *
     * @param appender   the given appender
     * @param charset    the specified charset
     * @param bufferSize the conversion buffer size, must {@code > 0}
     * @return the given appender as a new {@link OutputStream}
     * @throws IllegalArgumentException if the buffer size is not positive
     */
    public static @Nonnull OutputStream wrapOutputStream(
        @Nonnull Appendable appender, @Nonnull Charset charset, int bufferSize
    ) throws IllegalArgumentException {
        return IOImpls.outputStream(appender, charset, bufferSize);
    }

    /**
     * Wraps the given stream as a new {@link OutputStream} of which writable number is limited to the specified limit.
     * <p>
     * The result's support is as follows:
     * <ul>
     *     <li>capacity: based on the given stream and limited by the specified limit;</li>
     *     <li>close: closes the given stream;</li>
     *     <li>flush: flushes the given stream;</li>
     *     <li>thread safety: no;</li>
     * </ul>
     *
     * @param stream the given stream
     * @param limit  the specified limit, must {@code >= 0}
     * @return the given stream as a new {@link OutputStream} of which writable number is limited to the specified limit
     * @throws IllegalArgumentException if the limit argument is negative
     */
    public static @Nonnull OutputStream limitedOutputStream(
        @Nonnull OutputStream stream, long limit
    ) throws IllegalArgumentException {
        return IOImpls.outputStream(stream, limit);
    }

    /**
     * Returns a singleton {@link OutputStream} which supports writing unlimited data but immediately discards it.
     *
     * @return a singleton {@link OutputStream} which supports writing unlimited data but immediately discards it.
     */
    public static @Nonnull OutputStream nullOutputStream() {
        return IOImpls.nullOutputStream();
    }

    /**
     * Wraps the given array as a new {@link Writer}.
     * <p>
     * The result's support is as follows:
     * <ul>
     *     <li>capacity: in bounds of the array;</li>
     *     <li>close: invoking has no effect;</li>
     *     <li>flush: invoking has no effect;</li>
     *     <li>thread safety: no;</li>
     * </ul>
     *
     * @param array the given array
     * @return the given array as a new {@link Writer}
     */
    public static @Nonnull Writer wrapWriter(char @Nonnull [] array) {
        return IOImpls.writer(array);
    }

    /**
     * Wraps a specified length of data from the given array, starting at the specified offset, as a new
     * {@link Writer}.
     * <p>
     * The result's support is as follows:
     * <ul>
     *     <li>capacity: in specified bounds of the array;</li>
     *     <li>close: invoking has no effect;</li>
     *     <li>flush: invoking has no effect;</li>
     *     <li>thread safety: no;</li>
     * </ul>
     *
     * @param array the given array
     * @param off   the specified offset
     * @param len   the specified length
     * @return the given array as a new {@link Writer}
     * @throws IndexOutOfBoundsException if the bounds arguments are out of bounds
     */
    public static @Nonnull Writer wrapWriter(
        char @Nonnull [] array, int off, int len
    ) throws IndexOutOfBoundsException {
        return IOImpls.writer(array, off, len);
    }

    /**
     * Wraps the given buffer as a new {@link Writer}.
     * <p>
     * The writer writes into the buffer's remaining space and advances the buffer's position as data is written.
     * <p>
     * The result's support is as follows:
     * <ul>
     *     <li>capacity: in bounds of the buffer;</li>
     *     <li>close: invoking has no effect;</li>
     *     <li>flush: invoking has no effect;</li>
     *     <li>thread safety: no;</li>
     * </ul>
     *
     * @param buffer the given buffer, must be writable
     * @return the given buffer as a new {@link Writer}
     */
    public static @Nonnull Writer wrapWriter(@Nonnull CharBuffer buffer) {
        return IOImpls.writer(buffer);
    }

    /**
     * Wraps the given stream as a new {@link Writer} with {@link CharsKit#defaultCharset()}.
     * <p>
     * The result's support is as follows:
     * <ul>
     *     <li>capacity: determined by the stream;</li>
     *     <li>close: closes the stream;</li>
     *     <li>flush: flushes the stream;</li>
     *     <li>thread safety: no;</li>
     * </ul>
     *
     * @param stream the given stream
     * @return the given stream as a new {@link Writer}
     */
    public static @Nonnull Writer wrapWriter(@Nonnull OutputStream stream) {
        return wrapWriter(stream, CharsKit.defaultCharset());
    }

    /**
     * Wraps the given stream as a new {@link Writer} with the specified charset.
     * <p>
     * The result's support is as follows:
     * <ul>
     *     <li>capacity: determined by the stream;</li>
     *     <li>close: closes the stream;</li>
     *     <li>flush: flushes the stream;</li>
     *     <li>thread safety: no;</li>
     * </ul>
     *
     * @param stream  the given stream
     * @param charset the specified charset
     * @return the given stream as a new {@link Writer}
     */
    public static @Nonnull Writer wrapWriter(@Nonnull OutputStream stream, @Nonnull Charset charset) {
        return IOImpls.writer(stream, charset);
    }

    /**
     * Wraps the given stream as a new {@link Writer} with the specified charset and conversion buffer size.
     *
     * @param stream     the given stream
     * @param charset    the specified charset
     * @param bufferSize the conversion buffer size, must {@code > 0}
     * @return the given stream as a new {@link Writer}
     * @throws IllegalArgumentException if the buffer size is not positive
     */
    public static @Nonnull Writer wrapWriter(
        @Nonnull OutputStream stream, @Nonnull Charset charset, int bufferSize
    ) throws IllegalArgumentException {
        return IOImpls.writer(stream, charset, bufferSize);
    }

    /**
     * Wraps the given writer as a new {@link Writer} of which writable number is limited to the specified limit.
     * <p>
     * The result's support is as follows:
     * <ul>
     *     <li>capacity: based on the given writer and limited by the specified limit;</li>
     *     <li>close: closes the given writer;</li>
     *     <li>flush: flushes the given writer;</li>
     *     <li>thread safety: no;</li>
     * </ul>
     *
     * @param writer the given writer
     * @param limit  the specified limit, must {@code >= 0}
     * @return the given writer as a new {@link Writer} of which writable number is limited to the specified limit
     * @throws IllegalArgumentException if the limit argument is negative
     */
    public static @Nonnull Writer limitedWriter(@Nonnull Writer writer, long limit) throws IllegalArgumentException {
        return IOImpls.writer(writer, limit);
    }

    /**
     * Returns a singleton {@link Writer} which supports writing unlimited data but immediately discards it.
     *
     * @return a singleton {@link Writer} which supports writing unlimited data but immediately discards it.
     */
    public static @Nonnull Writer nullWriter() {
        return IOImpls.nullWriter();
    }

    /**
     * Wraps the given {@link Appendable} object as an instance of {@link Writer}. If the given appendable is already a
     * {@link Writer}, it is returned directly. Otherwise, the returned writer delegates writes to the appendable, and
     * its {@code flush} and {@code close} methods do nothing.
     *
     * @param appendable the given appendable
     * @return the given appendable as an instance of {@link Writer}
     */
    public static @Nonnull Writer wrapWriter(@Nonnull Appendable appendable) {
        if (appendable instanceof Writer) {
            return (Writer) appendable;
        }
        return new Writer() {

            @Override
            public void write(char @Nonnull [] cbuf, int off, int len) throws IOException {
                appendable.append(new String(cbuf, off, len));
            }

            @Override
            public void flush() throws IOException {
            }

            @Override
            public void close() throws IOException {
            }
        };
    }

    private IOKit() {
    }
}
