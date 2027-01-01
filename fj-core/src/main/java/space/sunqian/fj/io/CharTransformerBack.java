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
        return new FixedSizeTransformer(transformer, size);
    }

    static @Nonnull CharTransformer withMultipleOfBlockSize(
        @Nonnull CharTransformer transformer, int size
    ) throws IllegalArgumentException {
        IOChecker.checkSize(size);
        return new MultipleBlockSizeTransformer(transformer, size);
    }

    static @Nonnull CharTransformer withRemainingBuffered(@Nonnull CharTransformer transformer) {
        return new BufferedTransformer(transformer);
    }

    static @Nonnull CharTransformer identity() {
        return IdentityTransformer.INST;
    }

    private static abstract class ResidualSizeTransformer implements CharTransformer {

        protected final @Nonnull CharTransformer transformer;
        protected final int size;
        protected @Nullable CharBuffer residual;

        protected ResidualSizeTransformer(@Nonnull CharTransformer transformer, int size) {
            this.transformer = transformer;
            this.size = size;
        }

        protected final @Nonnull CharBuffer emptyBuffer() {
            return CharBuffer.allocate(0);
        }

        protected final @Nonnull CharBuffer storeResidual(@Nonnull CharBuffer data) {
            if (residual == null) {
                residual = CharBuffer.allocate(size);
            }
            BufferKit.readTo(data, residual);
            return residual;
        }

        protected final @Nonnull CharBuffer mergeResults(@Nonnull List<@Nonnull CharBuffer> results) {
            int totalSize = 0;
            for (CharBuffer result : results) {
                totalSize += result.remaining();
            }
            if (totalSize == 0) {
                return emptyBuffer();
            }
            CharBuffer merged = CharBuffer.allocate(totalSize);
            for (CharBuffer result : results) {
                BufferKit.readTo(result, merged);
            }
            merged.flip();
            return merged;
        }
    }

    private static final class FixedSizeTransformer extends ResidualSizeTransformer {

        private FixedSizeTransformer(@Nonnull CharTransformer transformer, int size) {
            super(transformer, size);
        }

        @Override
        public @Nonnull CharBuffer transform(@Nonnull CharBuffer data, boolean end) throws Exception {
            List<@Nonnull CharBuffer> results = new ArrayList<>();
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
                CharBuffer block = BufferKit.slice0(data, 0, size);
                data.position(data.position() + size);
                boolean blockEnd = end && i == blockCount - 1 && !data.hasRemaining();
                results.add(transformer.transform(block, blockEnd));
            }
            if (data.hasRemaining()) {
                CharBuffer residualBuf = storeResidual(data);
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

        private MultipleBlockSizeTransformer(@Nonnull CharTransformer transformer, int size) {
            super(transformer, size);
        }

        @Override
        public @Nonnull CharBuffer transform(@Nonnull CharBuffer data, boolean end) throws Exception {
            List<@Nonnull CharBuffer> results = new ArrayList<>();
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
            CharBuffer block;
            if (residualLength == 0) {
                block = BufferKit.slice0(data, 0, multipleSize);
                data.position(data.position() + multipleSize);
            } else {
                CharBuffer combined = CharBuffer.allocate(multipleSize);
                CharBuffer residualBuf = residual;
                residualBuf.flip();
                combined.put(residualBuf);
                residualBuf.clear();
                CharBuffer inputPart = BufferKit.slice0(data, 0, inputLength);
                data.position(data.position() + inputLength);
                combined.put(inputPart);
                combined.flip();
                block = combined;
            }
            boolean blockEnd = end && !data.hasRemaining();
            results.add(transformer.transform(block, blockEnd));
            if (data.hasRemaining()) {
                CharBuffer residualBuf = storeResidual(data);
                if (end) {
                    residualBuf.flip();
                    results.add(transformer.transform(residualBuf, true));
                    residual = null;
                }
            }
            return mergeResults(results);
        }
    }

    private static final class BufferedTransformer implements CharTransformer {

        private final @Nonnull CharTransformer transformer;
        private char @Nullable [] buffer = null;

        private BufferedTransformer(@Nonnull CharTransformer transformer) {
            this.transformer = transformer;
        }

        @Override
        public @Nonnull CharBuffer transform(@Nonnull CharBuffer data, boolean end) throws Exception {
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
                buffer = BufferKit.read(totalBuffer.duplicate());
            }
            return ret;
        }
    }

    private enum IdentityTransformer implements CharTransformer {

        INST;

        @Override
        public @Nonnull CharBuffer transform(@Nonnull CharBuffer data, boolean end) {
            return data;
        }
    }

    private CharTransformerBack() {
    }
}
