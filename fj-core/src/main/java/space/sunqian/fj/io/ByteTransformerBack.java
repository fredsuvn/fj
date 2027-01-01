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
        return new FixedSizeTransformer(transformer, size);
    }

    static @Nonnull ByteTransformer withMultipleOfBlockSize(
        @Nonnull ByteTransformer transformer, int size
    ) throws IllegalArgumentException {
        IOChecker.checkSize(size);
        return new MultipleBlockSizeTransformer(transformer, size);
    }

    static @Nonnull ByteTransformer withRemainingBuffered(@Nonnull ByteTransformer transformer) {
        return new BufferedTransformer(transformer);
    }

    static @Nonnull ByteTransformer identity() {
        return IdentityTransformer.INST;
    }

    private static abstract class ResidualSizeTransformer implements ByteTransformer {

        protected final @Nonnull ByteTransformer transformer;
        protected final int size;
        protected @Nullable ByteBuffer residual;

        protected ResidualSizeTransformer(@Nonnull ByteTransformer transformer, int size) {
            this.transformer = transformer;
            this.size = size;
        }

        protected final @Nonnull ByteBuffer emptyBuffer() {
            return ByteBuffer.allocate(0);
        }

        protected final @Nonnull ByteBuffer storeResidual(@Nonnull ByteBuffer data) {
            if (residual == null) {
                residual = ByteBuffer.allocate(size);
            }
            BufferKit.readTo(data, residual);
            return residual;
        }

        protected final @Nonnull ByteBuffer mergeResults(@Nonnull List<@Nonnull ByteBuffer> results) {
            int totalSize = 0;
            for (ByteBuffer result : results) {
                totalSize += result.remaining();
            }
            if (totalSize == 0) {
                return emptyBuffer();
            }
            ByteBuffer merged = ByteBuffer.allocate(totalSize);
            for (ByteBuffer result : results) {
                BufferKit.readTo(result, merged);
            }
            merged.flip();
            return merged;
        }
    }

    private static final class FixedSizeTransformer extends ResidualSizeTransformer {

        private FixedSizeTransformer(@Nonnull ByteTransformer transformer, int size) {
            super(transformer, size);
        }

        @Override
        public @Nonnull ByteBuffer transform(@Nonnull ByteBuffer data, boolean end) throws Exception {
            List<@Nonnull ByteBuffer> results = new ArrayList<>();
            if (residual != null) {
                BufferKit.readTo(data, residual);
                if (residual.hasRemaining()) {
                    if (end) {
                        residual.flip();
                        results.add(transformer.transform(residual, true));
                        residual = null;
                    }
                    return mergeResults(results);
                }
                residual.flip();
                boolean residualEnd = end && !data.hasRemaining();
                results.add(transformer.transform(residual, residualEnd));
                residual = null;
                if (residualEnd) {
                    return mergeResults(results);
                }
            }
            int blockCount = data.remaining() / size;
            for (int i = 0; i < blockCount; i++) {
                ByteBuffer block = BufferKit.slice0(data, 0, size);
                data.position(data.position() + size);
                boolean blockEnd = end && i == blockCount - 1 && !data.hasRemaining();
                results.add(transformer.transform(block, blockEnd));
            }
            if (data.hasRemaining()) {
                ByteBuffer residualBuf = storeResidual(data);
                if (end) {
                    residualBuf.flip();
                    results.add(transformer.transform(residualBuf, true));
                    residual = null;
                }
            } else if (end && results.isEmpty()) {
                results.add(transformer.transform(emptyBuffer(), true));
            }
            return mergeResults(results);
        }
    }

    private static final class MultipleBlockSizeTransformer extends ResidualSizeTransformer {

        private MultipleBlockSizeTransformer(@Nonnull ByteTransformer transformer, int size) {
            super(transformer, size);
        }

        @Override
        public @Nonnull ByteBuffer transform(@Nonnull ByteBuffer data, boolean end) throws Exception {
            List<@Nonnull ByteBuffer> results = new ArrayList<>();
            int residualLength = residual == null ? 0 : residual.position();
            int available = residualLength + data.remaining();
            if (available < size) {
                if (data.hasRemaining()) {
                    storeResidual(data);
                }
                if (end) {
                    if (residual != null) {
                        residual.flip();
                        results.add(transformer.transform(residual, true));
                        residual = null;
                    } else {
                        results.add(transformer.transform(emptyBuffer(), true));
                    }
                }
                return mergeResults(results);
            }
            int multipleSize = available / size * size;
            int inputLength = multipleSize - residualLength;
            ByteBuffer block;
            if (residualLength == 0) {
                block = BufferKit.slice0(data, 0, multipleSize);
                data.position(data.position() + multipleSize);
            } else {
                ByteBuffer combined = ByteBuffer.allocate(multipleSize);
                ByteBuffer residualBuf = residual;
                residualBuf.flip();
                combined.put(residualBuf);
                residualBuf.clear();
                ByteBuffer inputPart = BufferKit.slice0(data, 0, inputLength);
                data.position(data.position() + inputLength);
                combined.put(inputPart);
                combined.flip();
                block = combined;
            }
            boolean blockEnd = end && !data.hasRemaining();
            results.add(transformer.transform(block, blockEnd));
            if (data.hasRemaining()) {
                ByteBuffer residualBuf = storeResidual(data);
                if (end) {
                    residualBuf.flip();
                    results.add(transformer.transform(residualBuf, true));
                    residual = null;
                }
            }
            return mergeResults(results);
        }
    }

    private static final class BufferedTransformer implements ByteTransformer {

        private final @Nonnull ByteTransformer transformer;
        private byte @Nullable [] buffer = null;

        private BufferedTransformer(@Nonnull ByteTransformer transformer) {
            this.transformer = transformer;
        }

        @Override
        public @Nonnull ByteBuffer transform(@Nonnull ByteBuffer data, boolean end) throws Exception {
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
                buffer = BufferKit.read(totalBuffer.duplicate());
            }
            return ret;
        }
    }

    private enum IdentityTransformer implements ByteTransformer {

        INST;

        @Override
        public @Nonnull ByteBuffer transform(@Nonnull ByteBuffer data, boolean end) {
            return data;
        }
    }

    private ByteTransformerBack() {
    }
}
