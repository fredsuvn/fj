package space.sunqian.fj.io.communicate;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.fj.base.chars.CharsKit;
import space.sunqian.fj.base.lock.LockException;
import space.sunqian.fj.base.lock.SimpleLocker;
import space.sunqian.fj.io.ByteIO;
import space.sunqian.fj.io.IORuntimeException;
import space.sunqian.fj.net.NetSelector;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.ByteChannel;
import java.nio.channels.SelectableChannel;
import java.nio.channels.SelectionKey;
import java.nio.charset.Charset;
import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Queue;

/**
 * Skeletal implementation of {@link ChannelContext}. Its read methods are based on the specified {@link ByteIO}
 * provided by {@link #byteIO()}. The underlying channel is provided by {@link #channel()}.
 * <p>
 * Write operations are queued and flushed to the underlying channel. If the channel cannot accept all queued data
 * immediately, {@code OP_WRITE} is registered in the {@link NetSelector} returned by {@link #selector()}, and
 * {@link #flushWrites()} can be invoked when the channel is writable.
 *
 * @param <C> the type of the underlying channel
 * @author sunqian
 */
public abstract class AbstractChannelContext<C extends ByteChannel> implements ChannelContext<C> {

    private final @Nonnull C channel;
    private @Nullable Object attachment;
    private final @Nonnull Queue<@Nonnull ByteBuffer> outbound = new ArrayDeque<>();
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
     * Returns the selector used to register {@code OP_WRITE} for queued write operations, or {@code null} if this
     * context is not driven by a selector.
     *
     * @return the selector used to register {@code OP_WRITE}, or {@code null} if there is no selector
     */
    protected @Nullable NetSelector selector() {
        return null;
    }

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
     * Writes the given bytes to the connected remote endpoint. The bytes are copied before being queued, so the caller
     * may modify the array after this method returns.
     *
     * @param src the given bytes
     * @throws IORuntimeException if an error occurs
     */
    @Override
    public void writeBytes(byte @Nonnull [] src) throws IORuntimeException {
        enqueue(ByteBuffer.wrap(Arrays.copyOf(src, src.length)));
    }

    /**
     * Writes the given buffer to the connected remote endpoint. The remaining bytes are copied before being queued, and
     * the position of the given buffer is advanced to its limit.
     *
     * @param src the given buffer
     * @throws IORuntimeException if an error occurs
     */
    @Override
    public void writeBuffer(@Nonnull ByteBuffer src) throws IORuntimeException {
        ByteBuffer copy = ByteBuffer.allocate(src.remaining());
        copy.put(src);
        copy.flip();
        enqueue(copy);
    }

    /**
     * Writes bytes encoded from the given string to the connected remote endpoint, with
     * {@link CharsKit#defaultCharset()}.
     *
     * @param src the given string
     * @throws IORuntimeException if an error occurs
     */
    @Override
    public void writeString(@Nonnull String src) throws IORuntimeException {
        writeString(src, CharsKit.defaultCharset());
    }

    /**
     * Writes bytes encoded from the given string to the connected remote endpoint, with the specified charset.
     *
     * @param src the given string
     * @param charset the specified charset
     * @throws IORuntimeException if an error occurs
     */
    @Override
    public void writeString(@Nonnull String src, @Nonnull Charset charset) throws IORuntimeException {
        enqueue(ByteBuffer.wrap(src.getBytes(charset)));
    }

    /**
     * Flushes the queued outbound data to the underlying channel. If not all data can be written, {@code OP_WRITE} is
     * registered in the selector, otherwise the {@code OP_WRITE} interest is removed.
     *
     * @throws IORuntimeException if an I/O error occurs
     */
    public void flushWrites() throws IORuntimeException {
        locked(this::flushWrites0);
    }

    private void flushWrites0() throws IORuntimeException {
        try {
            while (!outbound.isEmpty()) {
                ByteBuffer buffer = outbound.peek();
                int written = channel.write(buffer);
                if (!buffer.hasRemaining()) {
                    outbound.poll();
                    continue;
                }
                registerWrite();
                return;
            }
            unregisterWrite();
        } catch (IOException e) {
            throw new IORuntimeException(e);
        }
    }

    private void enqueue(@Nonnull ByteBuffer buffer) {
        locked(() -> {
            if (closed) {
                throw new IORuntimeException("Context closed.");
            }
            outbound.add(buffer);
            flushWrites0();
        });
    }

    private void locked(@Nonnull Runnable action) {
        try {
            locker.run(action);
        } catch (LockException e) {
            Throwable cause = e.getCause();
            if (cause instanceof RuntimeException) {
                throw (RuntimeException) cause;
            }
            if (cause instanceof Error) {
                throw (Error) cause;
            }
            throw e;
        }
    }

    private void registerWrite() throws IOException {
        NetSelector selector = selector();
        if (selector == null || !(channel instanceof SelectableChannel)) {
            return;
        }
        SelectableChannel selectable = (SelectableChannel) channel;
        SelectionKey key = selectable.keyFor(selector.selector());
        if (key == null) {
            selectable.register(selector.selector(), SelectionKey.OP_READ | SelectionKey.OP_WRITE, this);
        } else {
            key.interestOps(key.interestOps() | SelectionKey.OP_WRITE);
        }
    }

    private void unregisterWrite() throws IOException {
        NetSelector selector = selector();
        if (selector == null || !(channel instanceof SelectableChannel)) {
            return;
        }
        SelectionKey key = ((SelectableChannel) channel).keyFor(selector.selector());
        if (key != null && key.isValid()) {
            key.interestOps(key.interestOps() & ~SelectionKey.OP_WRITE);
        }
    }

    /**
     * Closes this context and releases its underlying channel. Once invoked, the context is considered closed even if
     * closing the channel fails; subsequent calls do nothing. Selector cancellation and {@link #onClose()} are
     * performed regardless of whether closing the channel succeeds.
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
        outbound.clear();
        Throwable failure = null;
        try {
            channel.close();
        } catch (Exception e) {
            failure = e;
        }
        try {
            NetSelector selector = selector();
            if (selector != null && channel instanceof SelectableChannel) {
                selector.cancel((SelectableChannel) channel);
            }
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
