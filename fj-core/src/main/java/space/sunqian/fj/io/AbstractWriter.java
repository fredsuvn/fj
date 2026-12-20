package space.sunqian.fj.io;

import space.sunqian.annotation.Nonnull;

import java.io.IOException;
import java.io.Writer;

/**
 * This class simplifies the implementation of the write methods of {@link Writer}. The array and string ranges are
 * validated and then delegated to {@link #doWrite(char[], int, int)} or {@link #doWrite(String, int, int)}, so those
 * methods do not need to validate the passed bounds again.
 *
 * @author sunqian
 */
public abstract class AbstractWriter extends Writer {

    /**
     * Implementation for {@link #write(char[])} and {@link #write(char[], int, int)}, and no need to check bounds on
     * the passed parameters.
     *
     * @param cbuf the data to be written
     * @param off  the start offset of the data
     * @param len  the write number
     * @throws IOException if an I/O error occurs
     */
    protected abstract void doWrite(char @Nonnull [] cbuf, int off, int len) throws IOException;

    /**
     * Implementation for {@link #write(String)} and {@link #write(String, int, int)}, and no need to check bounds on
     * the passed parameters.
     * <p>
     * The default implementation delegates to {@link #doWrite(char[], int, int)} with the chars of the string.
     *
     * @param str the string to be written
     * @param off the start offset of the string
     * @param len the write number
     * @throws IOException if an I/O error occurs
     */
    protected void doWrite(@Nonnull String str, int off, int len) throws IOException {
        doWrite(str.toCharArray(), off, len);
    }

    /**
     * Writes the characters from the given array.
     *
     * @param cbuf the array of characters to write
     * @throws IOException if an I/O error occurs
     */
    @Override
    public void write(char @Nonnull [] cbuf) throws IOException {
        doWrite(cbuf, 0, cbuf.length);
    }

    /**
     * Writes the specified range of characters from the given array.
     *
     * @param cbuf the array of characters to write
     * @param off the start offset of the array to write
     * @param len the number of characters to write
     * @throws IOException if an I/O error occurs
     */
    @Override
    public void write(char @Nonnull [] cbuf, int off, int len) throws IOException {
        IOChecker.checkOffLen(off, len, cbuf.length);
        doWrite(cbuf, off, len);
    }

    /**
     * Writes the given string.
     *
     * @param str the string to write
     * @throws IOException if an I/O error occurs
     */
    @Override
    public void write(@Nonnull String str) throws IOException {
        doWrite(str, 0, str.length());
    }

    /**
     * Writes the specified range of the given string.
     *
     * @param str the string to write
     * @param off the start offset of the string
     * @param len the number of characters to write
     * @throws IOException if an I/O error occurs
     */
    @Override
    public void write(@Nonnull String str, int off, int len) throws IOException {
        IOChecker.checkOffLen(off, len, str.length());
        doWrite(str, off, len);
    }
}
