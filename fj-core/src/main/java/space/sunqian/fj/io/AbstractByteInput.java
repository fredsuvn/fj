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

    @Override
    public @Nonnull ByteInput limited(long limit) throws IllegalArgumentException {
        return ByteInputBack.limited(this, limit);
    }

    @Override
    public long readTo(@Nonnull OutputStream dst) throws IORuntimeException {
        return readTo(dst, Long.MAX_VALUE);
    }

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

    @Override
    public long readTo(@Nonnull WritableByteChannel dst) throws IORuntimeException {
        return readTo(dst, Long.MAX_VALUE);
    }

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

    @Override
    public int readTo(byte @Nonnull [] dst) throws IORuntimeException {
        return readTo(dst, 0, dst.length);
    }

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

    @Override
    public int readTo(@Nonnull ByteBuffer dst) throws IORuntimeException {
        if (!dst.hasRemaining()) {
            return 0;
        }
        return readTo(dst, dst.remaining());
    }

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

    @Override
    public long drainTo(@Nonnull OutputStream dst) throws IORuntimeException {
        return drainTo(dst, Long.MAX_VALUE);
    }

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

    @Override
    public long drainTo(@Nonnull WritableByteChannel dst) throws IORuntimeException {
        return drainTo(dst, Long.MAX_VALUE);
    }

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

    @Override
    public int drainTo(byte @Nonnull [] dst) throws IORuntimeException {
        return drainTo(dst, 0, dst.length);
    }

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

    @Override
    public int drainTo(@Nonnull ByteBuffer dst) throws IORuntimeException {
        if (!dst.hasRemaining()) {
            return 0;
        }
        return drainTo(dst, dst.remaining());
    }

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
