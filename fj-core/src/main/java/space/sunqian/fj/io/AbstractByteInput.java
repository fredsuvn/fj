package space.sunqian.fj.io;

import space.sunqian.annotation.Nonnull;

import java.io.OutputStream;
import java.nio.ByteBuffer;
import java.nio.channels.WritableByteChannel;

/**
 * Skeletal implementation of {@link ByteInput}. It provides the {@code readTo} and {@code drainTo} operation matrix
 * based on {@link #read(int)} and {@link #readAvailable(int)}, and the {@link #limited(long)} operation.
 * <p>
 * Subclasses only need to implement the core read operations.
 *
 * @author sunqian
 */
public abstract class AbstractByteInput implements ByteInput {

    /**
     * Returns the buffer size used by the bulk read operations. The default is {@link IOKit#bufferSize()}.
     *
     * @return the buffer size used by the bulk read operations
     */
    protected int bufferSize() {
        return IOKit.bufferSize();
    }

    /**
     * Returns a new {@link ByteInput} limited to the specified limit.
     *
     * @param limit the specified limit, must {@code >= 0}
     * @return a new {@link ByteInput} limited to the specified limit
     * @throws IllegalArgumentException if the limit is negative
     */
    @Override
    public @Nonnull ByteInput limited(long limit) throws IllegalArgumentException {
        return ByteInputBack.limited(this, limit);
    }

    /**
     * Reads data from this input into the specified output stream, and returns the actual number of bytes read.
     *
     * @param dst the specified output stream
     * @return the actual number of bytes read
     * @throws IORuntimeException if an I/O error occurs
     */
    @Override
    public long readTo(@Nonnull OutputStream dst) throws IORuntimeException {
        return readTo(dst, Long.MAX_VALUE);
    }

    /**
     * Reads data up to the specified length from this input into the specified output stream, and returns the
     * actual number of bytes read.
     *
     * @param dst the specified output stream
     * @param len the specified length, must {@code >= 0}
     * @return the actual number of bytes read
     * @throws IllegalArgumentException if the specified length is negative
     * @throws IORuntimeException if an I/O error occurs
     */
    @Override
    public long readTo(@Nonnull OutputStream dst, long len) throws IllegalArgumentException, IORuntimeException {
        IOChecker.checkLen(len);
        if (len == 0) {
            return 0;
        }
        long total = 0;
        while (total < len) {
            int request = (int) Math.min(bufferSize(), len - total);
            ByteChunk chunk = read(request);
            ByteBuffer data = chunk.data();
            if (data.hasRemaining()) {
                total += BufferKit.readTo(data, dst);
            }
            if (chunk.end()) {
                break;
            }
        }
        return total == 0 ? -1 : total;
    }

    /**
     * Reads data from this input into the specified writable byte channel, and returns the actual number of bytes
     * read.
     *
     * @param dst the specified writable byte channel
     * @return the actual number of bytes read
     * @throws IORuntimeException if an I/O error occurs
     */
    @Override
    public long readTo(@Nonnull WritableByteChannel dst) throws IORuntimeException {
        return readTo(dst, Long.MAX_VALUE);
    }

    /**
     * Reads data up to the specified length from this input into the specified writable byte channel, and returns
     * the actual number of bytes read.
     *
     * @param dst the specified writable byte channel
     * @param len the specified length, must {@code >= 0}
     * @return the actual number of bytes read
     * @throws IllegalArgumentException if the specified length is negative
     * @throws IORuntimeException if an I/O error occurs
     */
    @Override
    public long readTo(
        @Nonnull WritableByteChannel dst, long len
    ) throws IllegalArgumentException, IORuntimeException {
        IOChecker.checkLen(len);
        if (len == 0) {
            return 0;
        }
        long total = 0;
        while (total < len) {
            int request = (int) Math.min(bufferSize(), len - total);
            ByteChunk chunk = read(request);
            ByteBuffer data = chunk.data();
            if (data.hasRemaining()) {
                total += BufferKit.readTo(data, dst);
            }
            if (chunk.end()) {
                break;
            }
        }
        return total == 0 ? -1 : total;
    }

    /**
     * Reads data from this input into the specified destination array, and returns the actual number of bytes read.
     *
     * @param dst the specified destination array
     * @return the actual number of bytes read
     * @throws IORuntimeException if an I/O error occurs
     */
    @Override
    public int readTo(byte @Nonnull [] dst) throws IORuntimeException {
        return readTo(dst, 0, dst.length);
    }

    /**
     * Reads data up to the specified length from this input into the specified destination array, and returns the
     * actual number of bytes read.
     *
     * @param dst the specified destination array
     * @param off the specified offset of the destination array
     * @param len the specified length, must {@code >= 0}
     * @return the actual number of bytes read
     * @throws IllegalArgumentException if the specified length is negative
     * @throws IndexOutOfBoundsException if the offset or length is out of bounds
     * @throws IORuntimeException if an I/O error occurs
     */
    @Override
    public int readTo(byte @Nonnull [] dst, int off, int len) throws IndexOutOfBoundsException, IORuntimeException {
        IOChecker.checkOffLen(off, len, dst.length);
        if (len == 0) {
            return 0;
        }
        int total = 0;
        while (total < len) {
            int request = Math.min(bufferSize(), len - total);
            ByteChunk chunk = read(request);
            ByteBuffer data = chunk.data();
            int readSize = data.remaining();
            data.get(dst, off + total, readSize);
            total += readSize;
            if (chunk.end()) {
                break;
            }
        }
        return total == 0 ? -1 : total;
    }

    /**
     * Reads data from this input into the specified destination buffer, and returns the actual number of bytes
     * read.
     *
     * @param dst the specified destination buffer
     * @return the actual number of bytes read
     * @throws IORuntimeException if an I/O error occurs
     */
    @Override
    public int readTo(@Nonnull ByteBuffer dst) throws IORuntimeException {
        if (!dst.hasRemaining()) {
            return 0;
        }
        return readTo(dst, dst.remaining());
    }

    /**
     * Reads data up to the specified length from this input into the specified destination buffer, and returns the
     * actual number of bytes read.
     *
     * @param dst the specified destination buffer
     * @param len the specified length, must {@code >= 0}
     * @return the actual number of bytes read
     * @throws IllegalArgumentException if the specified length is negative
     * @throws IORuntimeException if an I/O error occurs
     */
    @Override
    public int readTo(@Nonnull ByteBuffer dst, int len) throws IllegalArgumentException, IORuntimeException {
        IOChecker.checkLen(len);
        if (len == 0) {
            return 0;
        }
        if (!dst.hasRemaining()) {
            return 0;
        }
        int limit = Math.min(len, dst.remaining());
        int total = 0;
        while (total < limit) {
            int request = Math.min(bufferSize(), limit - total);
            ByteChunk chunk = read(request);
            ByteBuffer data = chunk.data();
            total += data.remaining();
            try {
                dst.put(data);
            } catch (Exception e) {
                throw new IORuntimeException(e);
            }
            if (chunk.end()) {
                break;
            }
        }
        return total == 0 ? -1 : total;
    }

    /**
     * Reads available data from this input into the specified output stream, and returns the actual number of bytes
     * read.
     *
     * @param dst the specified output stream
     * @return the actual number of bytes read
     * @throws IORuntimeException if an I/O error occurs
     */
    @Override
    public long drainTo(@Nonnull OutputStream dst) throws IORuntimeException {
        return drainTo(dst, Long.MAX_VALUE);
    }

    /**
     * Reads available data up to the specified length from this input into the specified output stream, and returns
     * the actual number of bytes read.
     *
     * @param dst the specified output stream
     * @param len the specified length, must {@code >= 0}
     * @return the actual number of bytes read
     * @throws IllegalArgumentException if the specified length is negative
     * @throws IORuntimeException if an I/O error occurs
     */
    @Override
    public long drainTo(@Nonnull OutputStream dst, long len) throws IllegalArgumentException, IORuntimeException {
        IOChecker.checkLen(len);
        if (len == 0) {
            return 0;
        }
        long total = 0;
        while (total < len) {
            int request = (int) Math.min(bufferSize(), len - total);
            ByteChunk chunk = readAvailable(request);
            ByteBuffer data = chunk.data();
            int readSize = data.remaining();
            if (readSize == 0) {
                if (chunk.end()) {
                    return total == 0 ? -1 : total;
                }
                return total;
            }
            BufferKit.readTo(data, dst);
            total += readSize;
            if (chunk.end()) {
                return total;
            }
        }
        return total;
    }

    /**
     * Reads available data from this input into the specified writable byte channel, and returns the actual number
     * of bytes read.
     *
     * @param dst the specified writable byte channel
     * @return the actual number of bytes read
     * @throws IORuntimeException if an I/O error occurs
     */
    @Override
    public long drainTo(@Nonnull WritableByteChannel dst) throws IORuntimeException {
        return drainTo(dst, Long.MAX_VALUE);
    }

    /**
     * Reads available data up to the specified length from this input into the specified writable byte channel, and
     * returns the actual number of bytes read.
     *
     * @param dst the specified writable byte channel
     * @param len the specified length, must {@code >= 0}
     * @return the actual number of bytes read
     * @throws IllegalArgumentException if the specified length is negative
     * @throws IORuntimeException if an I/O error occurs
     */
    @Override
    public long drainTo(
        @Nonnull WritableByteChannel dst, long len
    ) throws IllegalArgumentException, IORuntimeException {
        IOChecker.checkLen(len);
        if (len == 0) {
            return 0;
        }
        long total = 0;
        while (total < len) {
            int request = (int) Math.min(bufferSize(), len - total);
            ByteChunk chunk = readAvailable(request);
            ByteBuffer data = chunk.data();
            int readSize = data.remaining();
            if (readSize == 0) {
                if (chunk.end()) {
                    return total == 0 ? -1 : total;
                }
                return total;
            }
            BufferKit.readTo(data, dst);
            total += readSize;
            if (chunk.end()) {
                return total;
            }
        }
        return total;
    }

    /**
     * Reads available data from this input into the specified destination array, and returns the actual number of
     * bytes read.
     *
     * @param dst the specified destination array
     * @return the actual number of bytes read
     * @throws IORuntimeException if an I/O error occurs
     */
    @Override
    public int drainTo(byte @Nonnull [] dst) throws IORuntimeException {
        return drainTo(dst, 0, dst.length);
    }

    /**
     * Reads available data up to the specified length from this input into the specified destination array, and
     * returns the actual number of bytes read.
     *
     * @param dst the specified destination array
     * @param off the specified offset of the destination array
     * @param len the specified length, must {@code >= 0}
     * @return the actual number of bytes read
     * @throws IllegalArgumentException if the specified length is negative
     * @throws IndexOutOfBoundsException if the offset or length is out of bounds
     * @throws IORuntimeException if an I/O error occurs
     */
    @Override
    public int drainTo(byte @Nonnull [] dst, int off, int len) throws IndexOutOfBoundsException, IORuntimeException {
        IOChecker.checkOffLen(off, len, dst.length);
        if (len == 0) {
            return 0;
        }
        int total = 0;
        while (total < len) {
            int request = Math.min(bufferSize(), len - total);
            ByteChunk chunk = readAvailable(request);
            ByteBuffer data = chunk.data();
            int readSize = data.remaining();
            if (readSize == 0) {
                if (chunk.end()) {
                    return total == 0 ? -1 : total;
                }
                return total;
            }
            data.get(dst, off + total, readSize);
            total += readSize;
            if (chunk.end()) {
                return total;
            }
        }
        return total;
    }

    /**
     * Reads available data from this input into the specified destination buffer, and returns the actual number of
     * bytes read.
     *
     * @param dst the specified destination buffer
     * @return the actual number of bytes read
     * @throws IORuntimeException if an I/O error occurs
     */
    @Override
    public int drainTo(@Nonnull ByteBuffer dst) throws IORuntimeException {
        if (!dst.hasRemaining()) {
            return 0;
        }
        return drainTo(dst, dst.remaining());
    }

    /**
     * Reads available data up to the specified length from this input into the specified destination buffer, and
     * returns the actual number of bytes read.
     *
     * @param dst the specified destination buffer
     * @param len the specified length, must {@code >= 0}
     * @return the actual number of bytes read
     * @throws IllegalArgumentException if the specified length is negative
     * @throws IORuntimeException if an I/O error occurs
     */
    @Override
    public int drainTo(@Nonnull ByteBuffer dst, int len) throws IllegalArgumentException, IORuntimeException {
        IOChecker.checkLen(len);
        if (len == 0) {
            return 0;
        }
        if (!dst.hasRemaining()) {
            return 0;
        }
        int limit = Math.min(len, dst.remaining());
        int total = 0;
        while (total < limit) {
            int request = Math.min(bufferSize(), limit - total);
            ByteChunk chunk = readAvailable(request);
            ByteBuffer data = chunk.data();
            int readSize = data.remaining();
            if (readSize == 0) {
                if (chunk.end()) {
                    return total == 0 ? -1 : total;
                }
                return total;
            }
            try {
                dst.put(data);
            } catch (Exception e) {
                throw new IORuntimeException(e);
            }
            total += readSize;
            if (chunk.end()) {
                return total;
            }
        }
        return total;
    }
}
