package space.sunqian.fj.net.udp;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.annotation.RetainedParam;
import space.sunqian.fj.Fj;
import space.sunqian.fj.base.CheckKit;
import space.sunqian.fj.io.IOKit;
import space.sunqian.fj.net.NetException;

import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.net.SocketOption;
import java.net.StandardSocketOptions;
import java.nio.channels.DatagramChannel;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ThreadFactory;

/**
 * Builder for building new instances of {@link UdpServer} by {@link DatagramChannel}.
 * <p>
 * The server built by this builder requires a main thread which is responsible for receiving datagrams.
 *
 * @author sunqian
 */
public class UdpServerBuilder {

    private @Nonnull UdpServerHandler handler = UdpServerHandler.nullHandler();
    private @Nullable ThreadFactory mainThreadFactory;
    private int maxPacketSize = IOKit.bufferSize();
    private final @Nonnull Map<@Nonnull SocketOption<?>, @Nullable Object> socketOptions = new LinkedHashMap<>();

    /**
     * Sets the handler to handle server events. The default handler is {@link UdpServerHandler#nullHandler()}.
     *
     * @param handler the handler to handle server events
     * @return this builder
     */
    public @Nonnull UdpServerBuilder handler(@Nonnull @RetainedParam UdpServerHandler handler) {
        this.handler = handler;
        return this;
    }

    /**
     * Sets the main thread factory to create the receive thread. The receive thread waits for datagrams and invokes
     * {@link UdpServerHandler#channelRead(DatagramChannel, byte[], SocketAddress)} for each packet.
     * <p>
     * If the factory is not configured, the server will use {@link Thread#Thread(Runnable)}.
     *
     * @param mainThreadFactory the main thread factory
     * @return this builder
     */
    public @Nonnull UdpServerBuilder mainThreadFactory(@Nonnull @RetainedParam ThreadFactory mainThreadFactory) {
        this.mainThreadFactory = mainThreadFactory;
        return this;
    }

    /**
     * Sets the max data packet size this server can receive. The default is {@link IOKit#bufferSize()}.
     *
     * @param maxPacketSize the max data packet size
     * @return this builder
     * @throws IllegalArgumentException If the max packet size is less than 1
     */
    public @Nonnull UdpServerBuilder maxPacketSize(int maxPacketSize) throws IllegalArgumentException {
        CheckKit.checkArgument(maxPacketSize >= 1, "maxPacketSize must >= 1");
        this.maxPacketSize = maxPacketSize;
        return this;
    }

    /**
     * Sets a socket option. This method can be invoked multiple times to set different socket options.
     *
     * @param <T>   the type of the socket option value
     * @param name  the socket option
     * @param value the value of the socket option, a value of {@code null} may be a valid value for some socket
     *              options.
     * @return this builder
     * @throws NetException If an error occurs
     * @see StandardSocketOptions
     */
    public <T> @Nonnull UdpServerBuilder socketOption(
        @Nonnull SocketOption<T> name, @Nullable @RetainedParam T value
    ) throws NetException {
        socketOptions.put(name, value);
        return this;
    }

    /**
     * Binds the server's socket to the automatically assigned address and starts receiving datagrams. A new
     * {@link UdpServer} instance is returned.
     *
     * @return a new {@link UdpServer} instance
     * @throws NetException If an error occurs
     */
    public @Nonnull UdpServer bind() throws NetException {
        return bind(null);
    }

    /**
     * Binds the server's socket to the specified local address and starts receiving datagrams. A new {@link UdpServer}
     * instance is returned.
     *
     * @param localAddress the local address the server is bound to, may be {@code null} to bind to the automatically
     *                     assigned address
     * @return a new {@link UdpServer} instance
     * @throws NetException If an error occurs
     */
    public @Nonnull UdpServer bind(@Nullable InetSocketAddress localAddress) throws NetException {
        return Fj.uncheck(() -> new UdpServerImpl(
                localAddress,
                handler,
                mainThreadFactory,
                maxPacketSize,
                socketOptions
            ),
            NetException::new
        );
    }

}
