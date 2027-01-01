package space.sunqian.fj.io;

import space.sunqian.annotation.Nonnull;

import java.nio.CharBuffer;

/**
 * Records data consumed from a {@link CharReader}. An instance is created by {@link CharReader#record()} and remains
 * bound to that reader until it is closed or the reader is closed. While bound, it copies the data consumed by the
 * reader according to its switches, so later changes to the source or to the data returned by the reader do not affect
 * the recorded data.
 * <p>
 * The global {@link #recording(boolean)} switch controls recording as a whole; {@link #readRecording(boolean)} and
 * {@link #skipRecording(boolean)} select whether data returned by read operations and data consumed by skip
 * operations are recorded. Data is recorded only when the global switch and the switch for the operation are both
 * enabled. The
 * switches are independent of binding and may be changed repeatedly; each change affects only operations performed
 * after it. By default, the global switch and the read switch are enabled, and the skip switch is disabled.
 * <p>
 * Enabling skip recording makes skip operations consume and copy the skipped data, so a skip can be slower or block
 * where a plain skip does not.
 * <p>
 * Snapshot methods such as {@link #toCharArray()} return independent copies of the data recorded so far; they do not
 * detach the recorder or clear the recorded data. A recorder is not thread-safe.
 *
 * @author sunqian
 */
public interface CharRecorder extends RuntimeCloseable {

    /**
     * Sets the global recording switch and returns this recorder. When disabled, no data is recorded regardless of the
     * read and skip switches; those switches keep their values and apply again when the global switch is enabled. The
     * default is enabled. This method does not detach the recorder.
     *
     * @param enabled whether the global recording switch is enabled
     * @return this recorder
     */
    @Nonnull
    CharRecorder recording(boolean enabled);

    /**
     * Sets whether read operations record their returned data and returns this recorder. It takes effect only while
     * the global switch is enabled. This method does not detach the recorder or affect skip recording. The default is
     * enabled.
     *
     * @param enabled whether read operations record their returned data
     * @return this recorder
     */
    @Nonnull
    CharRecorder readRecording(boolean enabled);

    /**
     * Sets whether skip operations record the skipped data and returns this recorder. It takes effect only while the
     * global switch is enabled. When enabled, skip operations consume and copy the skipped data; this can be slower or
     * block where a plain skip does not. This method does not detach the recorder or affect read recording. The default
     * is disabled.
     *
     * @param enabled whether skip operations record the skipped data
     * @return this recorder
     */
    @Nonnull
    CharRecorder skipRecording(boolean enabled);

    /**
     * Returns whether the global recording switch is enabled. This is the switch set by {@link #recording(boolean)}; it
     * does not include the read and skip switches.
     *
     * @return whether the global recording switch is enabled
     */
    boolean recording();

    /**
     * Returns whether the read recording switch is enabled. Data returned by read operations is recorded only when both
     * this switch and the global switch are enabled.
     *
     * @return whether the read recording switch is enabled
     */
    boolean readRecording();

    /**
     * Returns whether the skip recording switch is enabled. Skipped data is recorded only when both this switch and the
     * global switch are enabled.
     *
     * @return whether the skip recording switch is enabled
     */
    boolean skipRecording();

    /**
     * Returns the number of chars recorded so far.
     *
     * @return the number of chars recorded so far
     */
    int length();

    /**
     * Returns a new array containing a copy of the chars recorded so far. Changes to the returned array do not affect
     * this recorder or later snapshots. Calling this method does not detach or clear this recorder.
     *
     * @return a new array containing a copy of the chars recorded so far
     */
    char @Nonnull [] toCharArray();

    /**
     * Returns a new buffer containing a copy of the chars recorded so far. The returned buffer's position is {@code 0}
     * and its limit is the number of recorded chars. Changes to the returned buffer do not affect this recorder or
     * later snapshots. Calling this method does not detach or clear this recorder.
     *
     * @return a new buffer containing a copy of the chars recorded so far
     */
    @Nonnull
    CharBuffer toCharBuffer();

    /**
     * Returns a string containing the chars recorded so far. The returned string is independent of this recorder.
     * Calling this method does not detach or clear this recorder.
     *
     * @return a string containing the chars recorded so far
     */
    @Override
    @Nonnull
    String toString();

    /**
     * Detaches this recorder from its reader, so later reads and skips on the reader are not recorded. This method
     * does not close or otherwise affect the reader; if the recorder is already detached, invoking this method has no
     * effect. Closing the reader also detaches all recorders bound to it. The recorded data remains available from
     * snapshot methods after closing.
     *
     * @throws IORuntimeException if an error occurs during the close operation
     */
    @Override
    void close() throws IORuntimeException;
}
