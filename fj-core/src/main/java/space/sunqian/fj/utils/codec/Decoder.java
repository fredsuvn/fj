package space.sunqian.fj.utils.codec;

import space.sunqian.annotation.Nonnull;
import space.sunqian.fj.base.chars.CharsKit;

import java.nio.ByteBuffer;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

/**
 * Represents a decoder that decodes a string form, such as Base64 or Hex, to bytes. The implementation should be
 * immutable and thread-safe.
 *
 * @author sunqian
 */
public interface Decoder {

    /**
     * Decodes the given bytes of the encoded string to the original bytes.
     *
     * @param bytes the given bytes of the encoded string
     * @return the original bytes
     * @throws CodecException if any error occurs
     */
    byte @Nonnull [] decode(byte @Nonnull [] bytes) throws CodecException;

    /**
     * Decodes the given buffer of the encoded string to the original bytes. The position of the given buffer will
     * increment to its limit.
     *
     * @param buffer the given buffer of the encoded string
     * @return the original bytes
     * @throws CodecException if any error occurs
     */
    byte @Nonnull [] decode(@Nonnull ByteBuffer buffer) throws CodecException;

    /**
     * Decodes the given encoded string to the original bytes.
     *
     * @param encoded the given encoded string
     * @return the original bytes
     * @throws CodecException if any error occurs
     */
    default byte @Nonnull [] decode(@Nonnull String encoded) throws CodecException {
        byte[] src = encoded.getBytes(StandardCharsets.ISO_8859_1);
        return decode(src);
    }

    /**
     * Decodes the given encoded string to the original bytes, and then converts to string with the given charset.
     *
     * @param encoded the given encoded string
     * @param charset the charset to use
     * @return the original string
     * @throws CodecException if any error occurs
     */
    default @Nonnull String decodeToString(
        @Nonnull String encoded, @Nonnull Charset charset
    ) throws CodecException {
        byte[] src = decode(encoded);
        return new String(src, charset);
    }

    /**
     * Decodes the given encoded string to the original bytes, and then converts to string with the
     * {@link CharsKit#defaultCharset()}.
     *
     * @param encoded the given encoded string
     * @return the original string decoded with the {@link CharsKit#defaultCharset()}
     * @throws CodecException if any error occurs
     */
    default @Nonnull String decodeToString(@Nonnull String encoded) throws CodecException {
        return decodeToString(encoded, CharsKit.defaultCharset());
    }
}
