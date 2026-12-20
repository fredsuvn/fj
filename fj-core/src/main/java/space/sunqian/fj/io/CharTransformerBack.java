package space.sunqian.fj.io;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;

import java.nio.CharBuffer;
import java.util.ArrayList;
import java.util.List;

final class CharTransformerBack {

    static @Nonnull CharTransformer withFixedBlockSize(
        @Nonnull CharTransformer transformer, int size
    ) throws IllegalArgumentException {
        IOChecker.checkSize(size);
        return new FixedSizeHandler(transformer, size);
    }

    static @Nonnull CharTransformer withMultipleOfBlockSize(
        @Nonnull CharTransformer transformer, int size
    ) throws IllegalArgumentException {
        IOChecker.checkSize(size);
        return new MultipleSizeHandler(transformer, size);
    }

    static @Nonnull CharTransformer withRemainingBuffered(@Nonnull CharTransformer transformer) {
        return new BufferedHandler(transformer);
    }

    static @Nonnull CharTransformer identity() {
        return IdentityHandler.INST;
    }

    private static abstract class ResidualSizeHandler implements CharTransformer {

        protected final @Nonnull CharTransformer transformer;
        protected final int size;

        // Residual data;
        // Its capacity is always the size.
        private @Nullable CharBuffer residual;

        protected ResidualSizeHandler(@Nonnull CharTransformer transformer, int size) throws IllegalArgumentException {
            this.transformer = transformer;
            this.size = size;
        }

        protected abstract @Nullable List<CharBuffer> handleMultiple(
            @Nonnull CharBuffer data, boolean end
        ) throws Exception;

        @Override
        public @Nullable CharBuffer transform(@Nonnull CharBuffer data, boolean end) throws Exception {

            // clean buffer
            CharBuffer previousResult = null;
            if (residual != null && residual.position() > 0) {
                BufferKit.readTo(data, residual);
                if (residual.hasRemaining()) {
                    // in this case data must be empty
                    if (end) {
                        residual.flip();
                        return transformer.transform(residual, true);
                    } else {
                        return null;
                    }
                } else {
                    residual.flip();
                    if (end) {
                        if (data.hasRemaining()) {
                            previousResult = transformer.transform(BufferKit.copy(residual), false);
                        } else {
                            return transformer.transform(residual, true);
                        }
                    } else {
                        previousResult = transformer.transform(BufferKit.copy(residual), false);
                    }
                    residual.clear();
                }
            }

            // multiple
            List<CharBuffer> multipleResult = handleMultiple(data, end);

            // remainder
            CharBuffer residualResult = null;
            if (data.hasRemaining()) {
                if (residual == null) {
                    residual = CharBuffer.allocate(size);
                }
                BufferKit.readTo(data, residual);
                if (end) {
                    residual.flip();
                    residualResult = transformer.transform(residual, true);
                }
            }

            // empty end
            if (end && previousResult == null && multipleResult == null && residualResult == null) {
                return transformer.transform(CharBuffer.allocate(0), true);
            }

            return mergeResult(previousResult, multipleResult, residualResult);
        }

        private @Nullable CharBuffer mergeResult(
            @Nullable CharBuffer previousResult,
            @Nullable List<@Nonnull CharBuffer> multipleResult,
            @Nullable CharBuffer residualResult
        ) {
            int totalSize = 0;
            if (previousResult != null) {
                totalSize += previousResult.remaining();
            }
            if (residualResult != null) {
                totalSize += residualResult.remaining();
            }
            if (multipleResult != null) {
                for (CharBuffer buf : multipleResult) {
                    totalSize += buf.remaining();
                }
            }
            if (totalSize == 0) {
                return null;
            }
            CharBuffer result = CharBuffer.allocate(totalSize);
            if (previousResult != null) {
                BufferKit.readTo(previousResult, result);
            }
            if (multipleResult != null) {
                for (CharBuffer buf : multipleResult) {
                    BufferKit.readTo(buf, result);
                }
            }
            if (residualResult != null) {
                BufferKit.readTo(residualResult, result);
            }
            result.flip();
            return result;
        }
    }

    private static final class FixedSizeHandler extends ResidualSizeHandler {

        FixedSizeHandler(@Nonnull CharTransformer transformer, int size) throws IllegalArgumentException {
            super(transformer, size);
        }

        @Override
        protected @Nullable List<CharBuffer> handleMultiple(@Nonnull CharBuffer data, boolean end) throws Exception {
            int remainingSize = data.remaining();
            if (remainingSize <= 0) {
                return null;
            }
            List<CharBuffer> multipleResult = null;
            int multipleSize = remainingSize / size * size;
            if (multipleSize > 0) {
                multipleResult = new ArrayList<>(multipleSize / size);
                int curSize = multipleSize;
                while (curSize > 0) {
                    CharBuffer multiple = BufferKit.slice0(data, 0, size);
                    data.position(data.position() + size);
                    CharBuffer multipleRet = transformer.transform(
                        multiple,
                        end && multipleSize == remainingSize && curSize == size
                    );
                    multipleResult.add(multipleRet);
                    curSize -= size;
                }
            }
            return multipleResult;
        }
    }

    private static final class MultipleSizeHandler extends ResidualSizeHandler {

        private final @Nonnull List<CharBuffer> multipleResult = new ArrayList<>(1);

        MultipleSizeHandler(@Nonnull CharTransformer transformer, int size) throws IllegalArgumentException {
            super(transformer, size);
        }

        @Override
        protected @Nullable List<CharBuffer> handleMultiple(@Nonnull CharBuffer data, boolean end) throws Exception {
            int remainingSize = data.remaining();
            int multipleSize = remainingSize / size * size;
            if (multipleSize <= 0) {
                return null;
            }
            CharBuffer multiple = BufferKit.slice0(data, 0, multipleSize);
            data.position(data.position() + multipleSize);
            CharBuffer multipleRet = transformer.transform(
                multiple,
                end && multipleSize == remainingSize
            );
            multipleResult.add(multipleRet);
            return multipleResult;
        }
    }

    private static final class BufferedHandler implements CharTransformer {

        private final @Nonnull CharTransformer transformer;
        private char @Nullable [] buffer = null;

        BufferedHandler(@Nonnull CharTransformer transformer) {
            this.transformer = transformer;
        }

        @Override
        public @Nullable CharBuffer transform(@Nonnull CharBuffer data, boolean end) throws Exception {
            CharBuffer totalBuffer;
            if (buffer != null) {
                CharBuffer newBuffer = CharBuffer.allocate(buffer.length + data.remaining());
                newBuffer.put(buffer);
                newBuffer.put(data);
                newBuffer.flip();
                totalBuffer = newBuffer;
            } else {
                totalBuffer = data;
            }
            CharBuffer ret = transformer.transform(totalBuffer, end);
            if (end) {
                buffer = null;
            } else {
                buffer = BufferKit.read(totalBuffer);
            }
            return ret;
        }
    }

    private enum IdentityHandler implements CharTransformer {

        INST;

        @Override
        public CharBuffer transform(@Nonnull CharBuffer data, boolean end) {
            return data;
        }
    }

    private CharTransformerBack() {
    }
}
