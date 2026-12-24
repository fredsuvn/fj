package space.sunqian.fj.net.tcp;

import space.sunqian.annotation.Nonnull;
import space.sunqian.fj.io.IOKit;
import space.sunqian.fj.io.communicate.ChannelReader;
import space.sunqian.fj.io.communicate.ChannelWriter;
import space.sunqian.fj.net.NetClient;
import space.sunqian.fj.net.NetException;

import java.net.InetSocketAddress;
import java.nio.channels.SocketChannel;

/**
 * Represents a TCP client based on an underlying {@link SocketChannel}, built with {@link #newBuilder()}.
 *
 * @author sunqian
 * @implNote The default I/O methods of this interface use {@link IOKit} to read and write data from the underlying
 * channel, inherited from {@link ChannelReader} and {@link ChannelWriter}.
 */
public interface TcpClient extends
    NetClient<InetSocketAddress, SocketChannel>, ChannelReader<SocketChannel>, ChannelWriter<SocketChannel> {

    /**
     * Returns a new builder for building {@link TcpClient}.
     *
     * @return a new builder for building {@link TcpClient}
     */
    static @Nonnull TcpClientBuilder newBuilder() {
        return new TcpClientBuilder();
    }

    /**
     * Blocks the current thread and waits for the client to be readable. While waiting, queued writes are flushed when
     * the underlying channel becomes writable.
     *
     * @throws NetException if an error occurs
     */
    void readWait() throws NetException;

    /**
     * Wakes up the thread blocked in {@link #readWait()}.
     */
    void readWakeUp();

    /**
     * Returns the underlying socket channel that supports this client.
     * <p>
     * If the read method of the channel returns {@code -1}, it means the channel can no longer be read (usually because
     * the peer sent a {@code FIN} and entered the half-closed state). In this case, the channel can be closed. If it
     * returns {@code 0}, it indicates that all available data from the current read event has been read, but the
     * channel remains alive.
     *
     * @return the underlying socket channel that supports this client
     */
    @Override
    @Nonnull
    SocketChannel channel();
}
