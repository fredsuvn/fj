package space.sunqian.fj.io;

import space.sunqian.annotation.Nonnull;

import java.io.IOException;
import java.io.Reader;

/**
 * This class simplifies the implementation of {@link Reader#read(char[])} and {@link Reader#read(char[], int, int)}.
 * The range overload validates the bounds, and both methods delegate to {@link #doRead(char[], int, int)}, so an
 * implementation of {@link #doRead(char[], int, int)} does not need to validate the passed bounds again.
 *
 * @author sunqian
 */
public abstract class AbstractReader extends Reader {

    /**
     * Implementation for {@link #read(char[])} and {@link #read(char[], int, int)}, and no need to check bounds on the
     * passed parameters.
     *
     * @param b   the array into which the data is read
     * @param off the start offset of the array to store the read data
     * @param len the maximum read number
     * @return the actual read number, or {@code -1} if it reaches the end of the stream
     * @throws IOException if an I/O error occurs
     */
    protected abstract int doRead(char @Nonnull [] b, int off, int len) throws IOException;

    /**
     * Reads characters into the given array.
     *
     * @param cbuf the array into which the characters are read
     * @return the actual read number, or {@code -1} if it reaches the end of the reader
     * @throws IOException if an I/O error occurs
     */
    @Override
    public int read(char @Nonnull [] cbuf) throws IOException {
        return doRead(cbuf, 0, cbuf.length);
    }

    /**
     * Reads characters into the specified range of the given array.
     *
     * @param cbuf the array into which the characters are read
     * @param off the start offset of the array to store the read data
     * @param len the maximum read number
     * @return the actual read number, or {@code -1} if it reaches the end of the reader
     * @throws IOException if an I/O error occurs
     */
    @Override
    public int read(char @Nonnull [] cbuf, int off, int len) throws IOException {
        IOChecker.checkOffLen(off, len, cbuf.length);
        return doRead(cbuf, off, len);
    }
}
