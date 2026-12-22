package space.sunqian.fj.net.tcp;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.fj.Fj;
import space.sunqian.fj.io.ByteIO;
import space.sunqian.fj.net.AbstractSelectorChannelContext;
import space.sunqian.fj.net.NetException;
import space.sunqian.fj.net.NetSelector;
import space.sunqian.fj.net.SelectorLoop;

import java.net.InetSocketAddress;
import java.net.SocketOption;
import java.nio.channels.ByteChannel;
import java.nio.channels.SelectionKey;
import java.nio.channels.SocketChannel;
import java.util.Map;

final class TcpClientImpl extends AbstractSelectorChannelContext<SocketChannel>
    implements TcpClient {

    // private final @Nonnull SocketChannel client;
    private final @Nonnull InetSocketAddress localAddress;
    private final @Nonnull InetSocketAddress remoteAddress;
    private final @Nonnull NetSelector selector;
    private final @Nonnull ByteIO byteIO;

    // private volatile boolean closed = false;

    @SuppressWarnings("resource")
    TcpClientImpl(
        @Nullable InetSocketAddress localAddress,
        @Nonnull InetSocketAddress remoteAddress,
        @Nonnull Map<SocketOption<?>, Object> socketOptions,
        int bufSize
    ) throws Exception {
        super(SocketChannel.open());
        SocketChannel client = channel();
        this.remoteAddress = remoteAddress;
        socketOptions.forEach((name, value) ->
            Fj.uncheck(() -> client.setOption(Fj.as(name), value), NetException::new));
        this.selector = NetSelector.open();
        client.bind(localAddress);
        this.localAddress = (InetSocketAddress) client.getLocalAddress();
        client.configureBlocking(true);
        client.connect(remoteAddress);
        client.configureBlocking(false);
        client.register(selector.selector(), SelectionKey.OP_READ);
        this.byteIO = ByteIO.of(bufSize);
    }

    @Override
    public @Nonnull InetSocketAddress remoteAddress() {
        return remoteAddress;
    }

    @Override
    public @Nonnull InetSocketAddress localAddress() {
        return localAddress;
    }

    @Override
    public boolean isConnected() {
        @SuppressWarnings("resource")
        SocketChannel client = channel();
        return client.isConnected();
    }

    @Override
    public boolean isClosed() {
        @SuppressWarnings("resource")
        ByteChannel channel = channel();
        return !channel.isOpen();
    }

    @Override
    public void readWait() {
        try {
            SelectorLoop.dispatch(selector, key -> {
                if (key.isWritable()) {
                    flushWrites();
                }
            });
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new NetException(e);
        }
    }

    @Override
    public void readWakeUp() {
        selector.wakeup();
    }

    @Override
    protected @Nonnull ByteIO byteIO() {
        return byteIO;
    }

    @Override
    protected @Nonnull NetSelector selector() {
        return selector;
    }

    @Override
    protected void onClose() {
        selector.close();
    }
}
