package space.sunqian.fj.base.bytes;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.annotation.OutParam;
import space.sunqian.fj.base.CheckKit;
import space.sunqian.fj.base.chars.CharsKit;
import space.sunqian.fj.io.BufferKit;
import space.sunqian.fj.io.IORuntimeException;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.Writer;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * {@code BytesBuilder} builds byte arrays and their derived objects by appending byte data. It is similar to
 * {@link ByteArrayOutputStream} and provides compatible methods, but it is not thread-safe, and its {@code flush()} and
 * {@code close()} methods have no effect.
 * <p>
 * It is different from {@link ByteArrayOutputStream} in that it does not use frequent array copying to ensure and grow
 * the internal buffer. Instead, it holds a list of byte array segments to store the appended data; use
 * {@link #BytesBuilder(int)} and {@link #BytesBuilder(int, int)} to specify the segment capacity and the initial
 * segment list capacity.
 *
 * @author sunqian
 */
public final class BytesBuilder extends OutputStream {

    /**
     * The default initial segment capacity.
     */
    public static final int DEFAULT_SEGMENT_CAPACITY = 64;

    private final @Nonnull List<byte @Nonnull []> segmentList;
    private final int segmentCapacity;
    private byte @Nullable [] segment;
    private int segmentOff = 0;

    private int length = 0;

    /**
     * Constructs with the default initial segment capacity ({@link #DEFAULT_SEGMENT_CAPACITY}).
     */
    public BytesBuilder() {
        this(DEFAULT_SEGMENT_CAPACITY);
    }

    /**
     * Constructs with the specified initial segment capacity and default segment list capacity ({@code -1}).
     *
     * @param initialSegmentCapacity the specified initial segment capacity
     * @throws IllegalArgumentException if the capacity is not positive
     */
    public BytesBuilder(int initialSegmentCapacity) throws IllegalArgumentException {
        this(initialSegmentCapacity, -1);
    }

    /**
     * Constructs with the specified initial segment capacity and initial segment list capacity.
     *
     * @param initialSegmentCapacity     the specified initial segment capacity
     * @param initialSegmentListCapacity the initial capacity of the segment list, or {@code -1} for default
     * @throws IllegalArgumentException if the segment capacity is not positive, or the list capacity is neither
     *                                  {@code -1} nor positive
     */
    public BytesBuilder(
        int initialSegmentCapacity,
        int initialSegmentListCapacity
    ) throws IllegalArgumentException {
        CheckKit.checkArgument(initialSegmentCapacity > 0, "initialSegmentCapacity must > 0");
        CheckKit.checkArgument(
            initialSegmentListCapacity == -1 || initialSegmentListCapacity > 0,
            "initialSegmentListCapacity must be -1 or > 0"
        );
        this.segmentCapacity = initialSegmentCapacity;
        this.segmentList = initialSegmentListCapacity == -1
            ? new ArrayList<>()
            : new ArrayList<>(initialSegmentListCapacity);
    }

    /**
     * Appends the specified byte to this builder.
     *
     * @param b the specified byte
     */
    @Override
    public void write(int b) {
        prepareBuffer();
        segment[segmentOff++] = (byte) b;
        length++;
    }

    /**
     * Appends all bytes from the given array.
     *
     * @param arr the given array
     */
    @Override
    public void write(byte @Nonnull [] arr) {
        if (arr.length == 0) {
            return;
        }
        write0(arr, 0, arr.length);
    }

    /**
     * Appends the specified number of bytes from the given array, starting at the specified offset.
     *
     * @param arr the given array
     * @param off the specified offset
     * @param len the specified number of bytes to append
     * @throws IndexOutOfBoundsException if the offset or length is out of bounds
     */
    @Override
    public void write(byte @Nonnull [] arr, int off, int len) throws IndexOutOfBoundsException {
        CheckKit.checkOffLen(off, len, arr.length);
        if (len == 0) {
            return;
        }
        write0(arr, off, len);
    }

    private void write0(byte @Nonnull [] arr, int off, int len) throws IndexOutOfBoundsException {
        if (segment == null) {
            if (len >= segmentCapacity) {
                segmentList.add(Arrays.copyOfRange(arr, off, off + len));
                length += len;
                return;
            }
            refreshBuffer();
        } else if (segmentOff == segment.length) {
            segmentList.add(segment);
            refreshBuffer();
        }
        int copyLength = Math.min(segment.length - segmentOff, len);
        System.arraycopy(arr, off, segment, segmentOff, copyLength);
        segmentOff += copyLength;
        int restLen = len - copyLength;
        if (restLen > 0) {
            segmentList.add(segment);
            segment = null;
            if (restLen >= segmentCapacity) {
                segmentList.add(Arrays.copyOfRange(arr, off + copyLength, off + len));
            } else {
                refreshBuffer();
                System.arraycopy(arr, off + copyLength, segment, 0, restLen);
                segmentOff = restLen;
            }
        }
        length += len;
    }

    /**
     * Appends the specified byte to this builder.
     *
     * @param b the specified byte
     * @return this builder
     */
    public @Nonnull BytesBuilder append(int b) {
        write(b);
        return this;
    }

    /**
     * Appends the specified byte to this builder.
     *
     * @param b the specified byte
     * @return this builder
     */
    public @Nonnull BytesBuilder append(byte b) {
        write(b);
        return this;
    }

    /**
     * Appends all bytes from the given array.
     *
     * @param bytes the given array
     * @return this builder
     */
    public @Nonnull BytesBuilder append(byte @Nonnull [] bytes) {
        write(bytes);
        return this;
    }

    /**
     * Appends the specified number of bytes from the given array, starting at the specified offset.
     *
     * @param bytes  the given array
     * @param offset the specified offset
     * @param length the specified number of bytes to append
     * @return this builder
     * @throws IndexOutOfBoundsException if the offset or length is out of bounds
     */
    public @Nonnull BytesBuilder append(
        byte @Nonnull [] bytes, int offset, int length
    ) throws IndexOutOfBoundsException {
        write(bytes, offset, length);
        return this;
    }

    /**
     * Reads and appends all byte data from the given buffer. Note that the buffer will be advanced to the end.
     *
     * @param buffer the given buffer
     * @return this builder
     */
    public @Nonnull BytesBuilder append(@Nonnull ByteBuffer buffer) {
        int remaining = buffer.remaining();
        if (remaining == 0) {
            return this;
        }
        if (buffer.hasArray()) {
            write0(buffer.array(), BufferKit.arrayStartIndex(buffer), buffer.remaining());
            buffer.position(buffer.position() + buffer.remaining());
        } else {
            byte[] data = new byte[remaining];
            buffer.get(data);
            write0(data, 0, remaining);
        }
        return this;
    }

    private void prepareBuffer() {
        if (segment == null) {
            refreshBuffer();
        } else if (segmentOff == segment.length) {
            segmentList.add(segment);
            refreshBuffer();
        }
    }

    private void refreshBuffer() {
        segment = new byte[segmentCapacity];
        segmentOff = 0;
    }

    /**
     * Resets this builder, discarding all appended data. The current segment is kept and reused, while completed
     * segments are discarded.
     */
    public void reset() {
        segmentList.clear();
        length = 0;
        segmentOff = 0;
    }

    /**
     * No effect for this builder.
     */
    @Override
    public void flush() {
    }

    /**
     * No effect for this builder.
     */
    @Override
    public void close() {
    }

    /**
     * Returns the length of appended data.
     *
     * @return the length of appended data
     */
    public int length() {
        return length;
    }

    /**
     * Returns a new array containing a copy of the appended data.
     *
     * @return a new array containing a copy of the appended data
     */
    public byte @Nonnull [] toByteArray() {
        byte[] result = new byte[length];
        int off = 0;
        for (byte[] seg : segmentList) {
            System.arraycopy(seg, 0, result, off, seg.length);
            off += seg.length;
        }
        if (segment != null) {
            System.arraycopy(segment, 0, result, off, segmentOff);
        }
        return result;
    }

    /**
     * Returns a new buffer containing a copy of the appended data.
     *
     * @return a new buffer containing a copy of the appended data
     */
    public @Nonnull ByteBuffer toByteBuffer() {
        return ByteBuffer.wrap(toByteArray());
    }

    /**
     * Returns a new char array decoded from the appended data using {@link CharsKit#defaultCharset()}.
     *
     * @return a new char array decoded from the appended data using {@link CharsKit#defaultCharset()}
     */
    public char @Nonnull [] toCharArray() {
        return toString().toCharArray();
    }

    /**
     * Returns a new char array decoded from the appended data using the specified charset.
     * <p>
     * Invalid byte sequences are replaced by the charset's replacement characters.
     *
     * @param charset the specified charset
     * @return a new char array decoded from the appended data using the specified charset
     */
    public char @Nonnull [] toCharArray(@Nonnull Charset charset) {
        return toString(charset).toCharArray();
    }

    /**
     * Returns a new character buffer containing the decoded appended data, using {@link CharsKit#defaultCharset()}.
     * <p>
     * The returned buffer is backed by a new char array, so changing it does not affect this builder.
     *
     * @return a new character buffer containing the decoded appended data
     */
    public @Nonnull CharBuffer toCharBuffer() {
        return CharBuffer.wrap(toCharArray());
    }

    /**
     * Returns a new character buffer containing the decoded appended data, using the specified charset.
     * <p>
     * The returned buffer is backed by a new char array, so changing it does not affect this builder.
     *
     * @param charset the specified charset
     * @return a new character buffer containing the decoded appended data
     */
    public @Nonnull CharBuffer toCharBuffer(@Nonnull Charset charset) {
        return CharBuffer.wrap(toCharArray(charset));
    }

    /**
     * Writes all appended bytes to the specified output stream. This method does not flush or close the stream.
     *
     * @param out the specified output stream
     * @throws IORuntimeException if an I/O error occurs
     */
    public void writeTo(@Nonnull @OutParam OutputStream out) throws IORuntimeException {
        try {
            for (byte[] seg : segmentList) {
                out.write(seg);
            }
            if (segment != null) {
                out.write(segment, 0, segmentOff);
            }
        } catch (IOException e) {
            throw new IORuntimeException(e);
        }
    }

    /**
     * Writes all appended bytes, decoded using {@link CharsKit#defaultCharset()}, to the specified writer. This method
     * does not flush or close the writer.
     *
     * @param writer the specified writer
     * @throws IORuntimeException if an I/O error occurs
     */
    public void writeTo(@Nonnull @OutParam Writer writer) throws IORuntimeException {
        writeTo(writer, CharsKit.defaultCharset());
    }

    /**
     * Writes all appended bytes, decoded using the specified charset, to the specified writer. This method does not
     * flush or close the writer.
     *
     * @param writer  the specified writer
     * @param charset the specified charset
     * @throws IORuntimeException if an I/O error occurs
     */
    public void writeTo(
        @Nonnull @OutParam Writer writer, @Nonnull Charset charset
    ) throws IORuntimeException {
        try {
            writer.write(toString(charset));
        } catch (IOException e) {
            throw new IORuntimeException(e);
        }
    }

    /**
     * Returns a string decoded from the appended data using {@link CharsKit#defaultCharset()}.
     *
     * @return a string decoded from the appended data using {@link CharsKit#defaultCharset()}
     */
    @Override
    public @Nonnull String toString() {
        return toString(CharsKit.defaultCharset());
    }

    /**
     * Returns a string decoded from the appended data using the specified charset.
     *
     * @param charset the specified charset
     * @return a string decoded from the appended data using the specified charset
     */
    public @Nonnull String toString(@Nonnull Charset charset) {
        return new String(toByteArray(), charset);
    }
}
