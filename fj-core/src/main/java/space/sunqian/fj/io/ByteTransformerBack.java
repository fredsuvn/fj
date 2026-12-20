package space.sunqian.fj.io;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;

import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;

final class ByteTransformerBack {

    static @Nonnull ByteTransformer withFixedBlockSize(
        @Nonnull ByteTransformer transformer, int size
    ) throws IllegalArgumentException {
        IOChecker.checkSize(size);
        return new FixedSizeHandler(transformer, size);
    }

    static @Nonnull ByteTransformer withMultipleOfBlockSize(
        @Nonnull ByteTransformer transformer, int size
    ) throws IllegalArgumentException {
        IOChecker.checkSize(size);
        return new MultipleSizeHandler(transformer, size);
    }

    static @Nonnull ByteTransformer withRemainingBuffered(@Nonnull ByteTransformer transformer) {
        return new BufferedHandler(transformer);
    }

    static @Nonnull ByteTransformer identity() {
        return IdentityHandler.INST;
    }

    private static abstract class ResidualSizeHandler implements ByteTransformer {

        protected final @Nonnull ByteTransformer transformer;
        protected final int size;

        // Residual data;
        // Its capacity is always the size.
        private @Nullable ByteBuffer residual;

        protected ResidualSizeHandler(@Nonnull ByteTransformer transformer, int size) throws IllegalArgumentException {
            this.transformer = transformer;
            this.size = size;
        }

        protected abstract @Nullable List<ByteBuffer> handleMultiple(
            @Nonnull ByteBuffer data, boolean end
        ) throws Exception;

        @Override
        public @Nullable ByteBuffer transform(@Nonnull ByteBuffer data, boolean end) throws Exception {

            // clean buffer
            ByteBuffer previousResult = null;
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
            List<ByteBuffer> multipleResult = handleMultiple(data, end);

            // remainder
            ByteBuffer residualResult = null;
            if (data.hasRemaining()) {
                if (residual == null) {
                    residual = ByteBuffer.allocate(size);
                }
                BufferKit.readTo(data, residual);
                if (end) {
                    residual.flip();
                    residualResult = transformer.transform(residual, true);
                }
            }

            // empty end
            if (end && previousResult == null && multipleResult == null && residualResult == null) {
                return transformer.transform(ByteBuffer.allocate(0), true);
            }

            return mergeResult(previousResult, multipleResult, residualResult);
        }

        private @Nullable ByteBuffer mergeResult(
            @Nullable ByteBuffer previousResult,
            @Nullable List<@Nonnull ByteBuffer> multipleResult,
            @Nullable ByteBuffer residualResult
        ) {
            int totalSize = 0;
            if (previousResult != null) {
                totalSize += previousResult.remaining();
            }
            if (multipleResult != null) {
                for (ByteBuffer buf : multipleResult) {
                    totalSize += buf.remaining();
                }
            }
            if (residualResult != null) {
                totalSize += residualResult.remaining();
            }
            if (totalSize == 0) {
                return null;
            }
            ByteBuffer result = ByteBuffer.allocate(totalSize);
            if (previousResult != null) {
                BufferKit.readTo(previousResult, result);
            }
            if (multipleResult != null) {
                for (ByteBuffer buf : multipleResult) {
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

        FixedSizeHandler(@Nonnull ByteTransformer transformer, int size) throws IllegalArgumentException {
            super(transformer, size);
        }

        @Override
        protected @Nullable List<ByteBuffer> handleMultiple(@Nonnull ByteBuffer data, boolean end) throws Exception {
            int remainingSize = data.remaining();
            if (remainingSize <= 0) {
                return null;
            }
            List<ByteBuffer> multipleResult = null;
            int multipleSize = remainingSize / size * size;
            if (multipleSize > 0) {
                multipleResult = new ArrayList<>(multipleSize / size);
                int curSize = multipleSize;
                while (curSize > 0) {
                    ByteBuffer multiple = BufferKit.slice0(data, 0, size);
                    data.position(data.position() + size);
                    ByteBuffer multipleRet = transformer.transform(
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

        private final @Nonnull List<ByteBuffer> multipleResult = new ArrayList<>(1);

        MultipleSizeHandler(@Nonnull ByteTransformer transformer, int size) throws IllegalArgumentException {
            super(transformer, size);
        }

        @Override
        protected @Nullable List<ByteBuffer> handleMultiple(@Nonnull ByteBuffer data, boolean end) throws Exception {
            int remainingSize = data.remaining();
            int multipleSize = remainingSize / size * size;
            if (multipleSize <= 0) {
                return null;
            }
            ByteBuffer multiple = BufferKit.slice0(data, 0, multipleSize);
            data.position(data.position() + multipleSize);
            ByteBuffer multipleRet = transformer.transform(
                multiple,
                end && multipleSize == remainingSize
            );
            multipleResult.add(multipleRet);
            return multipleResult;
        }
    }

    private static final class BufferedHandler implements ByteTransformer {

        private final @Nonnull ByteTransformer transformer;
        private byte @Nullable [] buffer = null;

        BufferedHandler(@Nonnull ByteTransformer transformer) {
            this.transformer = transformer;
        }

        @Override
        public @Nullable ByteBuffer transform(@Nonnull ByteBuffer data, boolean end) throws Exception {
            ByteBuffer totalBuffer;
            if (buffer != null) {
                ByteBuffer newBuffer = ByteBuffer.allocate(buffer.length + data.remaining());
                newBuffer.put(buffer);
                newBuffer.put(data);
                newBuffer.flip();
                totalBuffer = newBuffer;
            } else {
                totalBuffer = data;
            }
            ByteBuffer ret = transformer.transform(totalBuffer, end);
            if (end) {
                buffer = null;
            } else {
                buffer = BufferKit.read(totalBuffer);
            }
            return ret;
        }
    }

    private enum IdentityHandler implements ByteTransformer {

        INST;

        @Override
        public ByteBuffer transform(@Nonnull ByteBuffer data, boolean end) {
            return data;
        }
    }

    private ByteTransformerBack() {
    }
}
