package space.sunqian.fj.io.communicate;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.fj.base.chars.CharsKit;
import space.sunqian.fj.io.IOKit;
import space.sunqian.fj.io.IORuntimeException;

import java.nio.channels.ReadableByteChannel;
import java.nio.charset.Charset;

/**
 * Channel reader for IO Communication, typically used for network or IPC (Inter-Process Communication).
 * <p>
 * The reader holds an underlying channel (can be accessed by {@link #channel()}) to read and provides advanced read
 * operations. If the read method of the underlying channel returns {@code -1}, it means the channel can no longer be
 * read (for example: the TCP peer sent a {@code FIN} and entered the half-closed state). In this case, the channel can
 * be closed to complete the close operation. If it returns {@code 0}, it indicates that all available data, for now,
 * has been read, but the channel remains alive.
 *
 * @param <C> the type of the underlying channel
 * @author sunqian
 * @implNote The default I/O methods of this interface use {@link IOKit} to read data from the underlying channel.
 */
public interface ChannelReader<C extends ReadableByteChannel> {

    /**
     * Returns all available bytes in the underlying channel, possibly empty if no data is available but the channel is
     * still alive, or {@code null} if the channel is closed or the underlying read has reached the end without
     * reading data.
     *
     * @return the available bytes in the underlying channel, possibly empty, or {@code null} if the channel is closed
     * or the underlying read has reached the end without reading data
     * @throws IORuntimeException if an error occurs
     */
    default byte @Nullable [] availableBytes() throws IORuntimeException {
        C channel = channel();
        return channel.isOpen() ? IOKit.availableBytes(channel) : null;
    }

    /**
     * Returns all available bytes as a string in the underlying channel, possibly empty if no data is available but the
     * channel is still alive, or {@code null} if the channel is closed or the underlying read has reached the end
     * without reading data. The string is decoded by the {@link CharsKit#defaultCharset()}.
     *
     * @return the available bytes as a string in the underlying channel, possibly empty, may be {@code null} if the
     * channel is closed or the underlying read has reached the end without reading data
     * @throws IORuntimeException if an error occurs
     */
    default @Nullable String availableString() throws IORuntimeException {
        C channel = channel();
        return channel.isOpen() ? IOKit.availableString(channel) : null;
    }

    /**
     * Returns all available bytes as a string in the underlying channel, possibly empty if no data is available but the
     * channel is still alive, or {@code null} if the channel is closed or the underlying read has reached the end
     * without reading data. The string is decoded by the specified charset.
     *
     * @param charset the specified charset
     * @return the available bytes as a string in the underlying channel, possibly empty, may be {@code null} if the
     * channel is closed or the underlying read has reached the end without reading data
     * @throws IORuntimeException if an error occurs
     */
    default @Nullable String availableString(@Nonnull Charset charset) throws IORuntimeException {
        C channel = channel();
        return channel.isOpen() ? IOKit.availableString(channel, charset) : null;
    }

    /**
     * Returns the underlying channel of this reader.
     *
     * @return the underlying channel of this reader
     */
    @Nonnull
    C channel();
}
