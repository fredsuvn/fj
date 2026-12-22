package space.sunqian.fj.io.communicate;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.fj.base.chars.CharsKit;
import space.sunqian.fj.base.lock.LockException;
import space.sunqian.fj.base.lock.SimpleLocker;
import space.sunqian.fj.io.ByteIO;
import space.sunqian.fj.io.IORuntimeException;

import java.nio.channels.ByteChannel;
import java.nio.charset.Charset;

/**
 * Skeletal implementation of {@link ChannelContext}. Its read methods are based on the specified {@link ByteIO}
 * provided by {@link #byteIO()}. The underlying channel is provided by {@link #channel()}.
 * <p>
 * Write operations write directly to the underlying channel. This class does not queue outbound data or register the
 * channel with a selector. Selector-driven non-blocking implementations belong to the network layer.
 *
 * @param <C> the type of the underlying channel
 * @author sunqian
 */
public abstract class AbstractChannelContext<C extends ByteChannel> implements ChannelContext<C> {

    private final @Nonnull C channel;
    private @Nullable Object attachment;
    private final @Nonnull SimpleLocker locker = SimpleLocker.newMonitor();
    private boolean closed = false;

    /**
     * Constructs with the given underlying channel.
     *
     * @param channel the underlying channel
     */
    protected AbstractChannelContext(@Nonnull C channel) {
        this.channel = channel;
    }

    /**
     * Returns the {@link ByteIO} to be used for read operations.
     *
     * @return the {@link ByteIO} to be used for read operations
     */
    protected abstract @Nonnull ByteIO byteIO();

    /**
     * Returns the underlying channel of this context.
     *
     * @return the underlying channel of this context
     */
    @Override
    public @Nonnull C channel() {
        return channel;
    }

    /**
     * Attaches the given attachment to this context, or clears it when {@code null}.
     *
     * @param attachment the given attachment to be attached, or {@code null} to clear it
     */
    @Override
    public void attach(@Nullable Object attachment) {
        this.attachment = attachment;
    }

    /**
     * Returns the attachment of this context.
     *
     * @return the attachment of this context, or {@code null} if no attachment is set
     */
    @Override
    public @Nullable Object attachment() {
        return attachment;
    }

    /**
     * Returns whether this context has been closed.
     *
     * @return whether this context has been closed
     */
    protected final boolean isContextClosed() {
        return closed;
    }

    /**
     * Runs the given action while holding this context's lock.
     *
     * @param action the action to run
     */
    protected final void locked(@Nonnull Runnable action) {
        try {
            locker.run(action);
        } catch (LockException e) {
            throw (RuntimeException) e.getCause();
        }
    }

    /**
     * Releases resources associated with this context after its channel is closed. The default implementation does
     * nothing.
     */
    protected void cleanup() {
    }

    /**
     * Closes this context and releases its underlying channel. Once invoked, the context is considered closed even if
     * closing the channel fails; subsequent calls do nothing. {@link #cleanup()} and {@link #onClose()} are performed
     * regardless of whether closing the channel succeeds.
     *
     * @throws IORuntimeException if an error occurs
     */
    @Override
    public void close() throws IORuntimeException {
        locked(this::close0);
    }

    private void close0() throws IORuntimeException {
        if (closed) {
            return;
        }
        closed = true;
        Throwable failure = null;
        try {
            channel.close();
        } catch (Exception e) {
            failure = e;
        }
        try {
            cleanup();
        } catch (RuntimeException | Error e) {
            if (failure == null) {
                failure = e;
            } else {
                failure.addSuppressed(e);
            }
        }
        try {
            onClose();
        } catch (RuntimeException | Error e) {
            if (failure == null) {
                failure = e;
            } else {
                failure.addSuppressed(e);
            }
        }
        if (failure instanceof RuntimeException) {
            throw (RuntimeException) failure;
        }
        if (failure instanceof Error) {
            throw (Error) failure;
        }
        if (failure != null) {
            throw new IORuntimeException(failure);
        }
    }

    /**
     * Invoked after the underlying channel is closed by {@link #close()}. The default implementation does nothing.
     */
    protected void onClose() {
    }

    /**
     * Returns all available bytes in the underlying channel, possibly empty, or {@code null} if the channel is closed
     * or the underlying read has reached the end without reading data.
     *
     * @return the available bytes, possibly empty, or {@code null} if the channel is closed or the underlying read has
     * reached the end without reading data
     * @throws IORuntimeException if an error occurs
     */
    @Override
    public byte @Nullable [] availableBytes() throws IORuntimeException {
        if (!channel.isOpen()) {
            return null;
        }
        return byteIO().availableBytes(channel);
    }

    /**
     * Returns all available bytes in the underlying channel as a string with {@link CharsKit#defaultCharset()},
     * possibly empty, or {@code null} if the channel is closed or the underlying read has reached the end without
     * reading data.
     *
     * @return the available bytes as a string, possibly empty, or {@code null} if the channel is closed or the
     * underlying read has reached the end without reading data
     * @throws IORuntimeException if an error occurs
     */
    @Override
    public @Nullable String availableString() throws IORuntimeException {
        if (!channel.isOpen()) {
            return null;
        }
        return byteIO().availableString(channel);
    }

    /**
     * Returns all available bytes in the underlying channel as a string with the specified charset, possibly empty, or
     * {@code null} if the channel is closed or the underlying read has reached the end without reading data.
     *
     * @param charset the specified charset
     * @return the available bytes as a string, possibly empty, or {@code null} if the channel is closed or the
     * underlying read has reached the end without reading data
     * @throws IORuntimeException if an error occurs
     */
    @Override
    public @Nullable String availableString(@Nonnull Charset charset) throws IORuntimeException {
        if (!channel.isOpen()) {
            return null;
        }
        return byteIO().availableString(channel, charset);
    }
}
