package space.sunqian.fj.net.tcp;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.annotation.RetainedParam;
import space.sunqian.annotation.Unmodifiable;
import space.sunqian.fj.Fj;
import space.sunqian.fj.base.exception.WrappedException;
import space.sunqian.fj.collect.ArrayKit;
import space.sunqian.fj.io.ByteIO;
import space.sunqian.fj.net.AbstractSelectorChannelContext;
import space.sunqian.fj.net.NetException;
import space.sunqian.fj.net.NetSelector;
import space.sunqian.fj.net.NetServer;
import space.sunqian.fj.net.SelectorLoop;

import java.net.InetSocketAddress;
import java.net.SocketOption;
import java.nio.channels.ByteChannel;
import java.nio.channels.SelectionKey;
import java.nio.channels.ServerSocketChannel;
import java.nio.channels.SocketChannel;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ThreadFactory;

final class TcpServerImpl implements TcpServer, Runnable {

    private final @Nonnull ServerSocketChannel server;
    private final @Nonnull NetSelector mainSelector;
    private final @Nonnull Thread mainThread;
    private final @Nonnull WorkerImpl @Nonnull [] workers;
    private final @Nonnull TcpServerHandler handler;
    private final @Nonnull InetSocketAddress localAddress;
    private final int bufSize;

    private volatile boolean closed = false;

    @SuppressWarnings("resource")
    TcpServerImpl(
        @Nullable InetSocketAddress localAddress,
        @Nonnull @RetainedParam TcpServerHandler handler,
        @Nullable ThreadFactory mainthreadFactory,
        @Nullable ThreadFactory workerthreadFactory,
        int workThreadNum,
        @Nonnull Map<@Nonnull SocketOption<?>, @Nullable Object> socketOptions,
        int backlog,
        int bufSize
    ) throws Exception {
        this.handler = handler;
        this.bufSize = bufSize;
        ServerSocketChannel server = null;
        NetSelector mainSelector = null;
        NetSelector[] workerSelectors = new NetSelector[workThreadNum];
        WorkerImpl[] workers = new WorkerImpl[workThreadNum];
        int workerCount = 0;
        try {
            final ServerSocketChannel openedServer = ServerSocketChannel.open();
            server = openedServer;
            mainSelector = NetSelector.open();
            Thread mainThread = newThread(mainthreadFactory, this);
            openedServer.configureBlocking(false);
            socketOptions.forEach((name, value) ->
                Fj.uncheck(() -> openedServer.setOption(Fj.as(name), value), NetException::new));
            openedServer.register(mainSelector.selector(), SelectionKey.OP_ACCEPT);
            for (int i = 0; i < workThreadNum; i++) {
                WorkerImpl worker = new WorkerImpl();
                workers[i] = worker;
                workerSelectors[workerCount] = worker.selector;
                workerCount++;
                worker.thread = newThread(workerthreadFactory, worker);
            }
            openedServer.bind(localAddress, backlog);
            InetSocketAddress boundAddress = (InetSocketAddress) openedServer.getLocalAddress();
            this.server = openedServer;
            this.mainSelector = mainSelector;
            this.mainThread = mainThread;
            this.workers = workers;
            this.localAddress = boundAddress;
            mainThread.start();
        } catch (Exception | Error e) {
            cleanupAfterFailure(server, mainSelector, workerSelectors, workerCount, e);
            throw e;
        }
    }

    private static void cleanupAfterFailure(
        @Nullable ServerSocketChannel server,
        @Nullable NetSelector mainSelector,
        NetSelector @Nonnull [] workerSelectors,
        int workerCount,
        @Nonnull Throwable failure
    ) {
        for (int i = 0; i < workerCount; i++) {
            try {
                workerSelectors[i].close();
            } catch (Exception e) {
                failure.addSuppressed(e);
            }
        }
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
        for (WorkerImpl worker : workers) {
            Fj.uncheck(() -> {
                worker.thread.join();
            }, NetException::new);
        }
    }

    @Override
    public synchronized void close() throws NetException {
        if (closed) {
            return;
        }
        closed = true;
        Throwable failure = closeResources();
        mainSelector.wakeup();
        if (Thread.currentThread() != mainThread) {
            mainThread.interrupt();
        }
        failure = releaseWorkers(failure);
        if (Thread.currentThread() != mainThread) {
            try {
                mainThread.join();
            } catch (InterruptedException e) {
                failure = appendFailure(failure, e);
            }
        }
        if (Thread.interrupted()) {
            failure = appendFailure(failure, new InterruptedException());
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
    public @Nonnull @Unmodifiable List<NetServer.@Nonnull Worker> workers() {
        return ArrayKit.list(workers);
    }

    @Override
    public boolean isClosed() {
        return closed;
    }

    @Override
    public void run() {
        Throwable failure = null;
        try {
            for (WorkerImpl worker : workers) {
                worker.thread.start();
            }
            while (!closed) {
                doWork(() -> Fj.uncheck(this::doMainWork), closed);
            }
        } catch (RuntimeException | Error e) {
            failure = e;
            closed = true;
            Throwable cleanupFailure = null;
            try {
                cleanupFailure = closeResources();
            } catch (RuntimeException | Error closeError) {
                cleanupFailure = closeError;
            }
            mainSelector.wakeup();
            cleanupFailure = releaseWorkers(cleanupFailure);
            if (cleanupFailure != null) {
                failure.addSuppressed(cleanupFailure);
            }
        } finally {
            if (failure == null) {
                throwIfFailure(closeResources());
            }
        }
        throwIfFailure(failure);
    }

    private void doMainWork() throws Exception {
        SelectorLoop.dispatch(mainSelector, key -> handleAccept(key, workers));
    }

    @SuppressWarnings("resource")
    private void handleAccept(
        @Nonnull SelectionKey key, @Nonnull WorkerImpl @Nonnull [] workers
    ) throws Exception {
        ServerSocketChannel server = (ServerSocketChannel) key.channel();
        SocketChannel client = server.accept();
        if (client == null) {
            return;
        }
        try {
            int index = findWorker(workers);
            workers[index].registerClient(client);
            workers[index].selector.wakeup();
        } catch (Exception | Error e) {
            try {
                client.close();
            } catch (Exception closeError) {
                e.addSuppressed(closeError);
            }
            throw e;
        }
    }

    private int findWorker(@Nonnull WorkerImpl @Nonnull [] workers) {
        int index = 0;
        int minClientCount = Integer.MAX_VALUE;
        for (int i = 0; i < workers.length; i++) {
            int clientCount = workers[i].connectionNumber();
            if (clientCount < minClientCount) {
                minClientCount = clientCount;
                index = i;
            }
        }
        return index;
    }

    private @Nullable Throwable releaseWorkers(@Nullable Throwable failure) {
        Thread current = Thread.currentThread();
        for (WorkerImpl worker : workers) {
            if (worker.thread != current) {
                worker.thread.interrupt();
            }
            worker.selector.wakeup();
        }
        for (WorkerImpl worker : workers) {
            if (worker.thread == current) {
                continue;
            }
            boolean joined = false;
            while (!joined) {
                try {
                    worker.thread.join();
                    joined = true;
                } catch (InterruptedException e) {
                    failure = appendFailure(failure, e);
                }
            }
        }
        return failure;
    }

    private void doWork(@Nonnull Runnable work, boolean closed) {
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

    private final class WorkerImpl implements Worker, Runnable {

        private final @Nonnull NetSelector selector;
        private final @Nonnull List<ClientImpl> clients = new ArrayList<>();
        private volatile int connectionCount;

        // the thread this worker starts on
        private @Nonnull Thread thread;

        private volatile @Nonnull AcceptedEvent acceptedEvent = new AcceptedEvent();

        private WorkerImpl() {
            this.selector = NetSelector.open();
        }

        public void registerClient(@Nonnull @RetainedParam SocketChannel client) {
            AcceptedEvent newAc = new AcceptedEvent(client);
            AcceptedEvent event = this.acceptedEvent;
            while (true) {
                AcceptedEvent next = event.next;
                if (next == null) {
                    event.next = newAc;
                    break;
                } else {
                    event = next;
                }
            }
        }

        @Override
        public void run() {
            Throwable failure = null;
            try {
                Thread thread = Thread.currentThread();
                while (!thread.isInterrupted() && !closed) {
                    doWork(() -> Fj.uncheck(this::doWorkerWork), closed);
                }
            } catch (RuntimeException | Error e) {
                failure = e;
            } finally {
                Throwable cleanupFailure = null;
                try {
                    releaseClients();
                } catch (RuntimeException | Error e) {
                    cleanupFailure = appendFailure(cleanupFailure, e);
                }
                try {
                    selector.close();
                } catch (RuntimeException | Error e) {
                    cleanupFailure = appendFailure(cleanupFailure, e);
                }
                if (failure == null) {
                    throwIfFailure(cleanupFailure);
                } else if (cleanupFailure != null) {
                    failure.addSuppressed(cleanupFailure);
                }
            }
            throwIfFailure(failure);
        }

        private void doWorkerWork() throws Exception {
            // register read event
            handleOpen();
            // read event
            handleRead();
            // loop event
            handleLoop();
            // remove closed client
            handleClose();
        }

        private void handleOpen() throws Exception {
            @Nonnull AcceptedEvent event = this.acceptedEvent;
            while (true) {
                SocketChannel channel = event.channel;
                if (channel != null) {
                    event.channel = null;
                    try {
                        ClientImpl client = new ClientImpl(channel, bufSize);
                        registerRead(client);
                        clients.add(client);
                        connectionCount = clients.size();
                        TcpKit.channelOpen(handler, client);
                    } catch (Exception | Error e) {
                        try {
                            channel.close();
                        } catch (Exception closeError) {
                            e.addSuppressed(closeError);
                        }
                        throw e;
                    }
                }
                AcceptedEvent next = event.next;
                if (next == null) {
                    this.acceptedEvent = event;
                    break;
                } else {
                    event = next;
                }
            }
        }

        private void registerRead(@Nonnull ClientImpl client) throws Exception {
            @SuppressWarnings("resource")
            SocketChannel channel = client.channel();
            channel.configureBlocking(false);
            channel.register(selector.selector(), SelectionKey.OP_READ, client);
        }

        private void handleRead() throws Exception {
            SelectorLoop.dispatch(selector, key -> {
                ClientImpl client = (ClientImpl) key.attachment();
                if (key.isWritable()) {
                    client.flushWrites();
                }
                if (key.isReadable()) {
                    TcpKit.channelRead(handler, client);
                }
            });
        }

        private void handleLoop() {
            for (ClientImpl client : clients) {
                TcpKit.channelLoop(handler, client);
            }
        }

        private void handleClose() {
            Iterator<ClientImpl> iterator = clients.iterator();
            while (iterator.hasNext()) {
                ClientImpl client = iterator.next();
                ByteChannel channel = client.channel();
                if (!channel.isOpen()) {
                    client.close();
                    iterator.remove();
                    connectionCount = clients.size();
                }
            }
        }

        @Override
        public int connectionNumber() {
            return connectionCount;
        }

        @Override
        public @Nonnull Thread thread() {
            return thread;
        }

        private void releaseClients() {
            Throwable failure = null;
            for (ClientImpl client : clients) {
                try {
                    client.close();
                } catch (Exception | Error e) {
                    failure = appendFailure(failure, e);
                }
            }
            clients.clear();
            connectionCount = 0;
            throwIfFailure(failure);
        }

        private final class ClientImpl extends AbstractSelectorChannelContext<SocketChannel>
            implements TcpContext {

            private final @Nonnull InetSocketAddress clientAddress;
            private final @Nonnull InetSocketAddress serverAddress;
            private final @Nonnull ByteIO byteIO;

            private ClientImpl(@Nonnull SocketChannel channel, int bufSize) throws IllegalArgumentException {
                super(channel);
                this.clientAddress = (InetSocketAddress) Fj.uncheck(channel::getRemoteAddress, NetException::new);
                this.serverAddress = (InetSocketAddress) Fj.uncheck(channel::getLocalAddress, NetException::new);
                this.byteIO = ByteIO.of(bufSize);
            }

            @Override
            public @Nonnull InetSocketAddress clientAddress() {
                return clientAddress;
            }

            @Override
            public @Nonnull InetSocketAddress serverAddress() {
                return serverAddress;
            }

            @Override
            protected @Nonnull ByteIO byteIO() {
                return byteIO;
            }

            @Override
            protected @Nonnull NetSelector selector() {
                return WorkerImpl.this.selector;
            }

            @Override
            protected void onClose() {
                TcpKit.channelClose(handler, this);
            }
        }
    }

    private static final class AcceptedEvent {

        private volatile @Nullable SocketChannel channel;
        private volatile @Nullable AcceptedEvent next;

        private AcceptedEvent(@Nonnull SocketChannel channel) {
            this.channel = channel;
        }

        private AcceptedEvent() {
            this.channel = null;
        }
    }
}
