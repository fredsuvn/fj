package space.sunqian.fj.io;

import space.sunqian.annotation.Nonnull;

import java.io.IOException;
import java.io.OutputStream;

/**
 * This class simplifies the implementation of {@link OutputStream#write(byte[])} and
 * {@link OutputStream#write(byte[], int, int)}. The range overload validates the bounds, and both methods delegate to
 * {@link #doWrite(byte[], int, int)}, so an implementation of {@link #doWrite(byte[], int, int)} does not need to
 * validate the passed bounds again.
 *
 * @author sunqian
 */
public abstract class AbstractOutputStream extends OutputStream {

    /**
     * Implementation for {@link #write(byte[])} and {@link #write(byte[], int, int)}, and no need to check bounds on
     * the passed parameters.
     *
     * @param b   the data to be written
     * @param off the start offset of the data
     * @param len the write number
     * @throws IOException if an I/O error occurs
     */
    protected abstract void doWrite(byte @Nonnull [] b, int off, int len) throws IOException;

    /**
     * Writes the bytes from the given array.
     *
     * @param b the array of bytes to write
     * @throws IOException if an I/O error occurs
     */
    @Override
    public void write(byte @Nonnull [] b) throws IOException {
        doWrite(b, 0, b.length);
    }

    /**
     * Writes the specified range of bytes from the given array.
     *
     * @param b the array of bytes to write
     * @param off the start offset of the array to write
     * @param len the number of bytes to write
     * @throws IOException if an I/O error occurs
     */
    @Override
    public void write(byte @Nonnull [] b, int off, int len) throws IOException {
        IOChecker.checkOffLen(off, len, b.length);
        doWrite(b, off, len);
    }
}
