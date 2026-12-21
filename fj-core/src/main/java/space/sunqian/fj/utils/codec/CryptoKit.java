package space.sunqian.fj.utils.codec;

import space.sunqian.annotation.Nonnull;
import space.sunqian.fj.io.ByteProcessor;
import space.sunqian.fj.io.ByteTransformer;

import javax.crypto.Cipher;
import javax.crypto.Mac;
import java.nio.ByteBuffer;

/**
 * Utilities for crypto.
 *
 * @author sunqian
 */
public final class CryptoKit {

    /**
     * Returns a new {@link ByteTransformer} instance for the specified {@link Cipher}. The transformer uses
     * {@link Cipher#update(ByteBuffer, ByteBuffer)} to process each input segment, and uses
     * {@link Cipher#doFinal(ByteBuffer, ByteBuffer)} when the {@code end} flag is {@code true}. So the input data is
     * processed as a stream.
     * <p>
     * If the cipher requires a specified input length, try using {@link ByteProcessor#readBlockSize(int)} or
     * {@link ByteTransformer#withFixedBlockSize(ByteTransformer, int)} to configure it.
     *
     * @param cipher the specified {@link Cipher}, should be initialized
     * @return a new {@link ByteTransformer} instance for the specified {@link Cipher}
     */
    public static @Nonnull ByteTransformer cipherTransformer(@Nonnull Cipher cipher) {
        return new ByteTransformer() {
            @Override
            public @Nonnull ByteBuffer transform(@Nonnull ByteBuffer data, boolean end) throws Exception {
                int outputSize = cipher.getOutputSize(data.remaining());
                ByteBuffer out = ByteBuffer.allocate(outputSize);
                if (end) {
                    cipher.doFinal(data, out);
                } else {
                    cipher.update(data, out);
                }
                out.flip();
                return out;
            }
        };
    }

    /**
     * Returns a new {@link ByteTransformer} instance for the specified {@link Mac}. The transformer uses
     * {@link Mac#update(ByteBuffer)} and {@link Mac#doFinal()} to process the input data; before the {@code end} is
     * {@code true}, the transformer returns an empty buffer, and when {@code end} is {@code true}, it returns the MAC
     * result.
     * <p>
     * If the digest requires a specified input length, try using {@link ByteProcessor#readBlockSize(int)} or
     * {@link ByteTransformer#withFixedBlockSize(ByteTransformer, int)} to configure it.
     *
     * @param mac the specified {@link Mac}, should be initialized
     * @return a new {@link ByteTransformer} instance for the specified {@link Mac}
     */
    public static @Nonnull ByteTransformer macTransformer(@Nonnull Mac mac) {
        return (data, end) -> {
            mac.update(data);
            if (end) {
                return ByteBuffer.wrap(mac.doFinal());
            } else {
                return ByteBuffer.allocate(0);
            }
        };
    }

    private CryptoKit() {
    }
}
