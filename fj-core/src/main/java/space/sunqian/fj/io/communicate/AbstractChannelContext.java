package space.sunqian.fj.io.communicate;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.fj.base.chars.CharsKit;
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
    private final @Nonnull Queue<ByteBuffer> outbound = new ArrayDeque<>();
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

    @Override
    public @Nonnull C channel() {
        return channel;
    }

    @Override
    public void attach(Object attachment) {
        this.attachment = attachment;
    }

    @Override
    public Object attachment() {
        return attachment;
    }

    @Override
    public void writeBytes(byte @Nonnull [] src) throws IORuntimeException {
        enqueue(ByteBuffer.wrap(src));
    }

    @Override
    public void writeBuffer(@Nonnull ByteBuffer src) throws IORuntimeException {
        enqueue(src);
    }

    @Override
    public void writeString(@Nonnull String src) throws IORuntimeException {
        writeString(src, CharsKit.defaultCharset());
    }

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
    public synchronized void flushWrites() throws IORuntimeException {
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

    private synchronized void enqueue(@Nonnull ByteBuffer buffer) {
        outbound.add(buffer);
        flushWrites();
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

    @Override
    public synchronized void close() throws IORuntimeException {
        if (closed) {
            return;
        }
        closed = true;
        outbound.clear();
        try {
            channel.close();
            NetSelector selector = selector();
            if (selector != null && channel instanceof SelectableChannel) {
                selector.cancel((SelectableChannel) channel);
            }
            onClose();
        } catch (Exception e) {
            throw new IORuntimeException(e);
        }
    }

    /**
     * Invoked after the underlying channel is closed by {@link #close()}. The default implementation does nothing.
     */
    protected void onClose() {
    }

    @Override
    public byte @Nullable [] availableBytes() throws IORuntimeException {
        return byteIO().availableBytes(channel());
    }

    @Override
    public @Nullable String availableString() throws IORuntimeException {
        return byteIO().availableString(channel());
    }

    @Override
    public @Nullable String availableString(@Nonnull Charset charset) throws IORuntimeException {
        return byteIO().availableString(channel(), charset);
    }
}
