package space.sunqian.fj.net.udp;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.annotation.RetainedParam;
import space.sunqian.annotation.Unmodifiable;
import space.sunqian.fj.Fj;
import space.sunqian.fj.base.exception.WrappedException;
import space.sunqian.fj.io.BufferKit;
import space.sunqian.fj.net.NetException;
import space.sunqian.fj.net.NetSelector;
import space.sunqian.fj.net.SelectorLoop;

import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.net.SocketOption;
import java.nio.ByteBuffer;
import java.nio.channels.DatagramChannel;
import java.nio.channels.SelectionKey;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadFactory;

final class UdpServerImpl implements UdpServer, Runnable {

    private final @Nonnull DatagramChannel server;
    private final @Nonnull NetSelector mainSelector;
    private final @Nonnull Thread mainThread;
    private final @Nonnull UdpServerHandler handler;
    private final @Nonnull InetSocketAddress localAddress;
    private final @Nonnull ByteBuffer buffer;

    private volatile boolean closed = false;

    @SuppressWarnings("resource")
    UdpServerImpl(
        @Nullable InetSocketAddress localAddress,
        @Nonnull @RetainedParam UdpServerHandler handler,
        @Nullable ThreadFactory mainthreadFactory,
        int maxPacketSize,
        @Nonnull Map<SocketOption<?>, Object> socketOptions
    ) throws Exception {
        this.handler = handler;
        DatagramChannel server = null;
        NetSelector mainSelector = null;
        try {
            final DatagramChannel openedServer = DatagramChannel.open();
            server = openedServer;
            mainSelector = NetSelector.open();
            Thread mainThread = newThread(mainthreadFactory, this);
            socketOptions.forEach((name, value) ->
                Fj.uncheck(() -> openedServer.setOption(Fj.as(name), value), NetException::new));
            openedServer.configureBlocking(false);
            openedServer.register(mainSelector.selector(), SelectionKey.OP_READ);
            ByteBuffer buffer = ByteBuffer.allocate(maxPacketSize);
            openedServer.bind(localAddress);
            InetSocketAddress boundAddress = (InetSocketAddress) openedServer.getLocalAddress();
            this.server = openedServer;
            this.mainSelector = mainSelector;
            this.mainThread = mainThread;
            this.buffer = buffer;
            this.localAddress = boundAddress;
            mainThread.start();
        } catch (Exception | Error e) {
            cleanupAfterFailure(server, mainSelector, e);
            throw e;
        }
    }

    private static void cleanupAfterFailure(
        @Nullable DatagramChannel server, @Nullable NetSelector mainSelector, Throwable failure
    ) {
        if (mainSelector != null) {
            try {
                mainSelector.close();
            } catch (Exception e) {
                failure.addSuppressed(e);
            }
        }
        if (server != null) {
            try {
                server.close();
            } catch (Exception e) {
                failure.addSuppressed(e);
            }
        }
    }

    private @Nonnull Thread newThread(@Nullable ThreadFactory factory, @Nonnull Runnable runnable) {
        return factory == null ? new Thread(runnable) : factory.newThread(runnable);
    }

    @Override
    public void await() throws NetException {
        Fj.uncheck(() -> {
            mainThread.join();
        }, NetException::new);
    }

    @Override
    public synchronized void close() throws NetException {
        if (closed) {
            return;
        }
        closed = true;
        Throwable failure = closeResources();
        mainSelector.wakeup();
        mainThread.interrupt();
        if (Thread.currentThread() != mainThread) {
            try {
                mainThread.join();
            } catch (InterruptedException e) {
                failure = appendFailure(failure, e);
            }
        }
        throwIfFailure(failure);
    }

    private @Nullable Throwable closeResources() {
        Throwable failure = null;
        try {
            server.close();
        } catch (Exception e) {
            failure = appendFailure(failure, e);
        }
        try {
            mainSelector.close();
        } catch (Exception e) {
            failure = appendFailure(failure, e);
        }
        return failure;
    }

    private static @Nullable Throwable appendFailure(@Nullable Throwable failure, @Nonnull Throwable cause) {
        if (failure == null) {
            return cause;
        }
        failure.addSuppressed(cause);
        return failure;
    }

    private static void throwIfFailure(@Nullable Throwable failure) {
        if (failure == null) {
            return;
        }
        if (failure instanceof RuntimeException) {
            throw (RuntimeException) failure;
        }
        if (failure instanceof Error) {
            throw (Error) failure;
        }
        throw new NetException(failure);
    }

    @Override
    public @Nonnull InetSocketAddress localAddress() {
        return localAddress;
    }

    @Override
    public @Nonnull @Unmodifiable List<@Nonnull Worker> workers() {
        return Collections.emptyList();
    }

    @Override
    public boolean isClosed() {
        return closed;
    }

    @Override
    public void run() {
        try {
            while (!mainThread.isInterrupted() && !closed) {
                doWork(() -> Fj.uncheck(this::doMainWork), closed);
            }
        } finally {
            throwIfFailure(closeResources());
        }
    }

    private void doMainWork() throws Exception {
        SelectorLoop.dispatch(mainSelector, this::handleRead);
    }

    private void handleRead(SelectionKey key) throws Exception {
        DatagramChannel channel = (DatagramChannel) key.channel();
        buffer.clear();
        SocketAddress address = channel.receive(buffer);
        if (address == null) {
            return;
        }
        buffer.flip();
        byte[] data = new byte[buffer.remaining()];
        BufferKit.readTo(buffer, data);
        UdpKit.channelRead(handler, channel, data, address);
    }

    private void doWork(Runnable work, boolean closed) {
        if (closed) {
            return;
        }
        try {
            work.run();
        } catch (WrappedException e) {
            if (!this.closed) {
                handler.exceptionCaught(null, e.getCause());
            }
        } catch (RuntimeException e) {
            if (!this.closed) {
                handler.exceptionCaught(null, e);
            }
        }
    }
}
