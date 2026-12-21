package space.sunqian.fj.io;

import space.sunqian.annotation.Nonnull;

import java.nio.CharBuffer;

/**
 * Transforms char data chunks for {@link CharProcessor}.
 * <p>
 * A transformer is a streaming, chunk-boundary-independent function: its output for a sequence of input data and the
 * final {@code end} flag must not depend on how the input is split into calls. The {@code end} flag is true only for
 * the final input chunk; a transformer must not end the stream early, and returning {@code null} violates the
 * non-null contract.
 *
 * @author sunqian
 */
@FunctionalInterface
public interface CharTransformer {

    /**
     * Returns a new {@link CharTransformer} wrapper that splits input data into fixed-size blocks of the specified
     * size and passes each block to the given transformer.
     * <p>
     * If the remaining input is shorter than a full block, it is buffered and prepended to the next input data. When
     * the {@code end} flag is {@code true}, remaining data shorter than a full block is still passed to the given
     * transformer as the final block. If no data is available when the {@code end} flag is {@code true}, the given
     * transformer is called with an empty buffer and {@code end} set to {@code true}.
     * <p>
     * The returned buffer is never {@code null} and may be empty when no complete block was produced in the call.
     *
     * @param transformer the given transformer
     * @param size        the specified fixed block size, must {@code > 0}
     * @return a new {@link CharTransformer} wrapper that splits input data into fixed-size blocks
     * @throws IllegalArgumentException if the specified fixed block size {@code <= 0}
     */
    static @Nonnull CharTransformer withFixedBlockSize(
        @Nonnull CharTransformer transformer, int size
    ) throws IllegalArgumentException {
        return CharTransformerBack.withFixedBlockSize(transformer, size);
    }

    /**
     * Returns a new {@link CharTransformer} wrapper that passes data to the given transformer in lengths that are
     * multiples of the specified block size.
     * <p>
     * Input is buffered until at least one full block is available. When enough data is available, the wrapper may
     * combine buffered data with new input and pass a multiple-of-size chunk to the given transformer; it tries to
     * pass a large multiple when practical, but the exact segmentation and number of calls are implementation details
     * and are not guaranteed to use the largest available multiple.
     * <p>
     * When the {@code end} flag is {@code true}, remaining data shorter than the block size is still passed to the
     * given transformer as the final block. The given transformer must be chunk-boundary-independent, because the
     * wrapper may split or combine input differently across calls.
     * <p>
     * The returned buffer is never {@code null} and may be empty when no complete multiple was produced in the call.
     *
     * @param transformer the given transformer
     * @param size        the specified block size, must {@code > 0}
     * @return a new {@link CharTransformer} wrapper that passes data in multiples of the specified block size
     * @throws IllegalArgumentException if the specified block size {@code <= 0}
     */
    static @Nonnull CharTransformer withMultipleOfBlockSize(
        @Nonnull CharTransformer transformer, int size
    ) throws IllegalArgumentException {
        return CharTransformerBack.withMultipleOfBlockSize(transformer, size);
    }

    /**
     * Returns a new {@link CharTransformer} wrapper that invokes the given transformer on every call and buffers any
     * data it leaves unconsumed.
     * <p>
     * The wrapper prepends previously buffered data to the next input data and passes the combined data to the given
     * transformer, including when the input data is empty. When the {@code end} flag is {@code true}, buffered data
     * and the current input are combined and passed to the given transformer, and any data left unconsumed after that
     * call is discarded.
     * <p>
     * The returned buffer is never {@code null} and may be empty.
     *
     * @param transformer the given transformer
     * @return a new {@link CharTransformer} wrapper that buffers unconsumed data
     */
    static @Nonnull CharTransformer withRemainingBuffered(@Nonnull CharTransformer transformer) {
        return CharTransformerBack.withRemainingBuffered(transformer);
    }

    /**
     * Returns an identity {@link CharTransformer} that returns the input data directly.
     *
     * @return an identity {@link CharTransformer} that returns the input data directly
     */
    static @Nonnull CharTransformer identity() {
        return CharTransformerBack.identity();
    }

    /**
     * Transforms the input data and returns the result. The input data and returned buffer are never {@code null}, but
     * may be empty. The returned buffer may share content with the input.
     * <p>
     * The output must depend only on the input chars and the {@code end} flag, not on how the input is split into
     * calls. The {@code end} flag is true only for the final input chunk. Returning {@code null} violates the
     * non-null contract.
     *
     * @param data the input data
     * @param end  whether the input data is the last segment and there is no more data
     * @return the transformed data, possibly empty, never {@code null}
     * @throws Exception if any problem occurs
     */
    @Nonnull
    CharBuffer transform(@Nonnull CharBuffer data, boolean end) throws Exception;
}
