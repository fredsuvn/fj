package space.sunqian.fj.io;

import space.sunqian.annotation.Nonnull;

import java.io.IOException;
import java.io.InputStream;

/**
 * This class simplifies the implementation of {@link InputStream#read(byte[])} and
 * {@link InputStream#read(byte[], int, int)}. The range overload validates the bounds, and both methods delegate to
 * {@link #doRead(byte[], int, int)}, so an implementation of {@link #doRead(byte[], int, int)} does not need to
 * validate the passed bounds again.
 *
 * @author sunqian
 */
public abstract class AbstractInputStream extends InputStream {

    /**
     * Implementation for {@link #read(byte[])} and {@link #read(byte[], int, int)}, and no need to check bounds on the
     * passed parameters.
     *
     * @param b   the array into which the data is read
     * @param off the start offset of the array to store the read data
     * @param len the maximum read number
     * @return the actual read number, or {@code -1} if it reaches the end of the stream
     * @throws IOException if an I/O error occurs
     */
    protected abstract int doRead(byte @Nonnull [] b, int off, int len) throws IOException;

    /**
     * Reads bytes into the given array.
     *
     * @param b the array into which the data is read
     * @return the actual read number, or {@code -1} if it reaches the end of the stream
     * @throws IOException if an I/O error occurs
     */
    @Override
    public int read(byte @Nonnull [] b) throws IOException {
        return doRead(b, 0, b.length);
    }

    /**
     * Reads bytes into the specified range of the given array.
     *
     * @param b the array into which the data is read
     * @param off the start offset of the array to store the read data
     * @param len the maximum read number
     * @return the actual read number, or {@code -1} if it reaches the end of the stream
     * @throws IOException if an I/O error occurs
     */
    @Override
    public int read(byte @Nonnull [] b, int off, int len) throws IOException {
        IOChecker.checkOffLen(off, len, b.length);
        return doRead(b, off, len);
    }
}
