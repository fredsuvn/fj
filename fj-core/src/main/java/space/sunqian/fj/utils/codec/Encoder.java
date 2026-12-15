package space.sunqian.fj.utils.codec;

import space.sunqian.annotation.Nonnull;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;

/**
 * Represents an encoder that encodes bytes to a string form, such as Base64 or Hex. The implementation should be
 * immutable and thread-safe.
 *
 * @author sunqian
 */
public interface Encoder {

    /**
     * Encodes the given bytes to the encoded string as byte array.
     *
     * @param bytes the given bytes to encode
     * @return the encoded string as byte array
     * @throws CodecException if any error occurs
     */
    byte @Nonnull [] encode(byte @Nonnull [] bytes) throws CodecException;

    /**
     * Encodes the given buffer to the encoded string as byte array. The position of the given buffer will increment to
     * its limit.
     *
     * @param buffer the given buffer to encode
     * @return the encoded string as byte array
     * @throws CodecException if any error occurs
     */
    byte @Nonnull [] encode(@Nonnull ByteBuffer buffer) throws CodecException;

    /**
     * Encodes the given bytes to the encoded string.
     *
     * @param bytes the given bytes to encode
     * @return the encoded string
     * @throws CodecException if any error occurs
     */
    default @Nonnull String encodeToString(byte @Nonnull [] bytes) throws CodecException {
        byte[] dst = encode(bytes);
        return new String(dst, StandardCharsets.ISO_8859_1);
    }

    /**
     * Encodes the given buffer to the encoded string. The position of the given buffer will increment to its limit.
     *
     * @param buffer the given buffer to encode
     * @return the encoded string
     * @throws CodecException if any error occurs
     */
    default @Nonnull String encodeToString(@Nonnull ByteBuffer buffer) throws CodecException {
        byte[] dst = encode(buffer);
        return new String(dst, StandardCharsets.ISO_8859_1);
    }
}
