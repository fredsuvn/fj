package space.sunqian.fj.io;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;

import java.nio.ByteBuffer;

/**
 * This interface represents a chunk of byte data in the data source. It includes the {@link #data()}, which is the
 * content of this chunk, and the {@link #end()}, which indicates whether this chunk is the end of the data.
 *
 * @author sunqian
 */
public interface ByteChunk {

    /**
     * Returns a new {@link ByteChunk} with the given data and end flag.
     *
     * @param data the given data
     * @param end  the end flag
     * @return a new {@link ByteChunk} with the given data and end flag
     */
    static @Nonnull ByteChunk of(@Nonnull ByteBuffer data, boolean end) {
        return ByteInputBack.newSeg(data, end);
    }

    /**
     * Returns an empty singleton {@link ByteChunk} with the end flag.
     *
     * @param end the end flag
     * @return an empty singleton {@link ByteChunk} with the end flag
     */
    static @Nonnull ByteChunk empty(boolean end) {
        return ByteInputBack.emptySeg(end);
    }

    /**
     * Returns the data content of this chunk. This method never returns {@code null}, but can return an empty buffer.
     * <p>
     * The returned buffer may be a sub-wrapper of an underlying array, or it may contain data that has already been
     * read from a stream and is no longer connected to the stream. Callers must not assume that it is array-backed,
     * that it is independent of the source, or that it is modifiable.
     *
     * @return the data content of this chunk
     */
    @Nonnull
    ByteBuffer data();

    /**
     * Returns whether this chunk is the end of the data source.
     *
     * @return whether this chunk is the end of the data source
     */
    boolean end();

    /**
     * Returns the underlying array of {@link #data()}, or {@code null} if the buffer is not backed by an accessible
     * array. The position of the {@link #data()} will not be changed.
     * <p>
     * The returned array may contain data outside the remaining range of the chunk. Use the buffer's position, limit
     * and array offset to locate the chunk data in the array.
     *
     * @return the underlying array, or {@code null} if the buffer is not backed by an accessible array
     */
    default byte @Nullable [] array() {
        ByteBuffer data = data();
        return data.hasArray() ? data.array() : null;
    }

    /**
     * Reads and returns the remaining data as a new byte array from the {@link #data()}. This method never returns
     * {@code null}, but can return an empty array.
     * <p>
     * The buffer's position increments by the actual read number.
     *
     * @return the remaining data as a new byte array from the {@link #data()}
     */
    default byte @Nonnull [] readArray() {
        byte[] ret = BufferKit.read(data());
        return ret == null ? new byte[0] : ret;
    }

    /**
     * Returns a new array copied from the remaining content of the {@link #data()}. Position of the {@link #data()}
     * will not be changed.
     *
     * @return a new array copied from the remaining content of the {@link #data()}
     */
    default byte @Nonnull [] copyArray() {
        return BufferKit.copyContent(data());
    }

    /**
     * Returns a clone of this chunk. The {@link #data()} of the returned clone is an independent copy, not be shared
     * with the {@link #data()} of this chunk.
     *
     * @return a clone of this chunk
     */
    @Nonnull
    ByteChunk clone();
}
