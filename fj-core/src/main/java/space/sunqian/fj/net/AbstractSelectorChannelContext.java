package space.sunqian.fj.net;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.OutParam;
import space.sunqian.fj.base.chars.CharsKit;
import space.sunqian.fj.io.IORuntimeException;
import space.sunqian.fj.io.communicate.AbstractChannelContext;
import space.sunqian.fj.io.communicate.ChannelContext;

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
 * Selector-driven skeletal implementation of {@link ChannelContext} for non-blocking channels. Its read methods are
 * inherited from {@link AbstractChannelContext}.
 * <p>
 * Write operations are copied and queued, then flushed to the underlying channel. If the channel cannot accept all
 * queued data immediately, {@code OP_WRITE} is registered in the {@link NetSelector} returned by {@link #selector()},
 * and {@link #flushWrites()} can be invoked when the channel is writable. Selector-driven buffering belongs to the
 * network layer; ordinary contexts should use {@link AbstractChannelContext} instead.
 *
 * @param <C> the type of the underlying channel
 * @author sunqian
 */
public abstract class AbstractSelectorChannelContext<C extends ByteChannel> extends AbstractChannelContext<C> {

    private final @Nonnull Queue<@Nonnull ByteBuffer> outbound = new ArrayDeque<>();

    /**
     * Constructs with the given underlying channel.
     *
     * @param channel the underlying channel
     */
    protected AbstractSelectorChannelContext(@Nonnull C channel) {
        super(channel);
    }

    /**
     * Returns the selector used to register {@code OP_WRITE} for queued write operations.
     *
     * @return the selector used to register {@code OP_WRITE}
     */
    protected abstract @Nonnull NetSelector selector();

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
    public void writeBuffer(@Nonnull @OutParam ByteBuffer src) throws IORuntimeException {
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
     * @param src     the given string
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

    /**
     * {@inheritDoc}
     * <p>
     * Any failure is reported as a {@link NetException}.
     */
    @Override
    public void close() throws NetException {
        try {
            super.close();
        } catch (NetException e) {
            throw e;
        } catch (RuntimeException e) {
            if (e instanceof IORuntimeException) {
                Throwable cause = e.getCause();
                if (cause != null) {
                    throw new NetException(cause);
                }
            }
            throw new NetException(e);
        }
    }

    private void flushWrites0() throws IORuntimeException {
        try {
            while (!outbound.isEmpty()) {
                ByteBuffer buffer = outbound.peek();
                int written = channel().write(buffer);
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
            if (isContextClosed()) {
                throw new IORuntimeException("Context closed.");
            }
            outbound.add(buffer);
            flushWrites0();
        });
    }

    private void registerWrite() throws IOException {
        if (!(channel() instanceof SelectableChannel)) {
            return;
        }
        SelectableChannel selectable = (SelectableChannel) channel();
        SelectionKey key = selectable.keyFor(selector().selector());
        if (key == null) {
            selectable.register(
                selector().selector(), SelectionKey.OP_READ | SelectionKey.OP_WRITE, this
            );
        } else {
            key.interestOps(key.interestOps() | SelectionKey.OP_WRITE);
        }
    }

    private void unregisterWrite() throws IOException {
        if (!(channel() instanceof SelectableChannel)) {
            return;
        }
        SelectableChannel selectable = (SelectableChannel) channel();
        SelectionKey key = selectable.keyFor(selector().selector());
        if (key != null && key.isValid()) {
            key.interestOps(key.interestOps() & ~SelectionKey.OP_WRITE);
        }
    }

    @Override
    protected void cleanup() {
        outbound.clear();
        if (channel() instanceof SelectableChannel) {
            selector().cancel((SelectableChannel) channel());
        }
    }
}
