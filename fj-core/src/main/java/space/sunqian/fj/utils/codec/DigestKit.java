package space.sunqian.fj.utils.codec;

import space.sunqian.annotation.Nonnull;
import space.sunqian.fj.io.ByteProcessor;
import space.sunqian.fj.io.ByteTransformer;

import java.nio.ByteBuffer;
import java.security.MessageDigest;

/**
 * Utilities for {@link MessageDigest}.
 *
 * @author sunqian
 */
public final class DigestKit {

    /**
     * Returns a new {@link ByteTransformer} instance for the specified {@link MessageDigest}. The transformer uses
     * {@link MessageDigest#update(ByteBuffer)} and {@link MessageDigest#digest()} to process the input data; before the
     * {@code end} is {@code true}, the transformer returns an empty buffer, and when {@code end} is {@code true}, it
     * returns the digest result.
     * <p>
     * If the digest requires a specified input length, try using {@link ByteProcessor#readBlockSize(int)} or
     * {@link ByteTransformer#withFixedBlockSize(ByteTransformer, int)} to configure it.
     *
     * @param digest the specified {@link MessageDigest}, should be initialized
     * @return a new {@link ByteTransformer} instance for the specified {@link MessageDigest}
     */
    public static @Nonnull ByteTransformer digestTransformer(@Nonnull MessageDigest digest) {
        return (data, end) -> {
            digest.update(data);
            if (end) {
                return ByteBuffer.wrap(digest.digest());
            } else {
                return ByteBuffer.allocate(0);
            }
        };
    }

    private DigestKit() {
    }
}
