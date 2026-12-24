package tests.core.net.tcp;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.fj.Fj;
import space.sunqian.fj.base.bytes.BytesBuilder;
import space.sunqian.fj.base.thread.ThreadGate;
import space.sunqian.fj.io.IORuntimeException;
import space.sunqian.fj.net.NetException;
import space.sunqian.fj.net.NetSelector;
import space.sunqian.fj.net.NetServer;
import space.sunqian.fj.net.tcp.TcpClient;
import space.sunqian.fj.net.tcp.TcpContext;
import space.sunqian.fj.net.tcp.TcpServer;
import space.sunqian.fj.net.tcp.TcpServerHandler;

import java.io.IOException;
import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.SocketAddress;
import java.net.SocketOption;
import java.net.StandardSocketOptions;
import java.nio.ByteBuffer;
import java.nio.channels.SelectableChannel;
import java.nio.channels.SelectionKey;
import java.nio.channels.Selector;
import java.nio.channels.ServerSocketChannel;
import java.nio.channels.SocketChannel;
import java.nio.channels.spi.SelectorProvider;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Timeout(20)
public class TcpTest {

    private static final long TIMEOUT_SECONDS = 10;

    private static class XThread extends Thread {
        private final int num;

        XThread(int num, Runnable target) {
            super(target);
            this.num = num;
        }
    }

    @Test
    public void testTcpClientPartialWrite() throws Exception {
        byte[] request = patternBytes(1 << 20);
        BytesBuilder received = new BytesBuilder();
        CountDownLatch openLatch = new CountDownLatch(1);
        CountDownLatch allowRead = new CountDownLatch(1);
        CountDownLatch readLatch = new CountDownLatch(1);
        AtomicReference<Throwable> failure = new AtomicReference<>();
        TcpServer server = TcpServer.newBuilder()
            .socketOption(StandardSocketOptions.SO_RCVBUF, 1024)
            .handler(new TcpServerHandler() {

                @Override
                public void channelOpen(@Nonnull TcpContext context) {
                    openLatch.countDown();
                }

                @Override
                public void channelRead(@Nonnull TcpContext context) throws Exception {
                    if (!allowRead.await(TIMEOUT_SECONDS, TimeUnit.SECONDS)) {
                        throw new IllegalStateException("Timed out waiting to read.");
                    }
                    byte[] bytes = context.availableBytes();
                    if (bytes == null) {
                        context.close();
                        return;
                    }
                    received.append(bytes);
                    if (received.length() == request.length) {
                        context.writeBytes(new byte[]{1});
                        readLatch.countDown();
                    }
                }

                @Override
                public void channelClose(@Nonnull TcpContext context) {
                }

                @Override
                public void exceptionCaught(@Nullable TcpContext context, @Nonnull Throwable cause) {
                    failure.compareAndSet(null, cause);
                }
            })
            .bind();
        TcpClient client = TcpClient.newBuilder()
            .socketOption(StandardSocketOptions.SO_SNDBUF, 1024)
            .connect(server.localAddress());
        try {
            assertTrue(openLatch.await(TIMEOUT_SECONDS, TimeUnit.SECONDS));
            client.writeBytes(request);
            allowRead.countDown();
            while (readLatch.getCount() > 0) {
                client.readWait();
            }
            assertTrue(readLatch.await(TIMEOUT_SECONDS, TimeUnit.SECONDS));
            BytesBuilder response = new BytesBuilder();
            while (response.length() == 0) {
                client.readWait();
                byte[] bytes = client.availableBytes();
                if (bytes != null) {
                    response.append(bytes);
                }
            }
            assertArrayEquals(new byte[]{1}, response.toByteArray());
            assertArrayEquals(request, received.toByteArray());
            assertNull(failure.get());
        } finally {
            allowRead.countDown();
            client.close();
            server.close();
        }
    }

    @Test
    public void testTcpServerPartialWrite() throws Exception {
        byte[] response = patternBytes(1 << 20);
        CountDownLatch writtenLatch = new CountDownLatch(1);
        AtomicReference<Throwable> failure = new AtomicReference<>();
        TcpServer server = TcpServer.newBuilder()
            .handler(new TcpServerHandler() {

                @Override
                public void channelOpen(@Nonnull TcpContext context) {
                    context.writeBytes(response);
                    writtenLatch.countDown();
                }

                @Override
                public void channelRead(@Nonnull TcpContext context) {
                    if (context.availableBytes() == null) {
                        context.close();
                    }
                }

                @Override
                public void channelClose(@Nonnull TcpContext context) {
                }

                @Override
                public void exceptionCaught(@Nullable TcpContext context, @Nonnull Throwable cause) {
                    failure.compareAndSet(null, cause);
                }
            })
            .bind();
        TcpClient client = TcpClient.newBuilder()
            .socketOption(StandardSocketOptions.SO_RCVBUF, 1024)
            .connect(server.localAddress());
        try {
            assertTrue(writtenLatch.await(TIMEOUT_SECONDS, TimeUnit.SECONDS));
            BytesBuilder received = new BytesBuilder();
            while (received.length() < response.length) {
                client.readWait();
                byte[] bytes = client.availableBytes();
                if (bytes != null) {
                    received.append(bytes);
                }
            }
            assertArrayEquals(response, received.toByteArray());
            assertNull(failure.get());
        } finally {
            client.close();
            server.close();
        }
    }

    @Test
    public void testTcpMultiClientCommunication() throws Exception {
        byte[] data = patternBytes(16);
        int workerNum = 5;
        AtomicInteger closeCount = new AtomicInteger();
        CountDownLatch closeLatch = new CountDownLatch(workerNum + 1);
        AtomicInteger workerCount = new AtomicInteger();

        ThreadFactory mainFactory = createMainThreadFactory(closeCount, closeLatch);
        ThreadFactory workerFactory = createWorkerThreadFactory(workerCount, closeCount, closeLatch);

        TcpClient[] clients = new TcpClient[workerNum];
        TcpContext[] contexts = new TcpContext[workerNum];
        BytesBuilder[] builders = new BytesBuilder[workerNum];
        boolean[] closedStates = new boolean[workerNum];
        for (int i = 0; i < builders.length; i++) {
            builders[i] = new BytesBuilder();
        }

        CountDownLatch[] openLatches = new CountDownLatch[workerNum];
        CountDownLatch[] readLatches = new CountDownLatch[workerNum];
        CountDownLatch[] loopLatches = new CountDownLatch[workerNum];
        for (int i = 0; i < workerNum; i++) {
            openLatches[i] = new CountDownLatch(1);
            readLatches[i] = new CountDownLatch(1);
            loopLatches[i] = new CountDownLatch(1);
        }

        InetSocketAddress localhost = new InetSocketAddress("127.0.0.1", 0);
        Object attachment = new Object();
        AtomicReference<Throwable> failure = new AtomicReference<>();

        TcpServer server = createTcpServer(
            workerNum,
            mainFactory,
            workerFactory,
            localhost,
            attachment,
            clients,
            contexts,
            builders,
            data,
            openLatches,
            readLatches,
            loopLatches,
            closedStates,
            closeCount,
            failure
        );
        try {
            assertFalse(server.isClosed());
            assertNotNull(server.localAddress());
            InetSocketAddress serverLocal = server.localAddress();

            connectClients(clients, server, localhost, openLatches);

            List<NetServer.Worker> workers = server.workers();
            assertEquals(workerNum, workers.size());
            assertThrows(UnsupportedOperationException.class, () -> workers.add(null));
            for (int i = 0; i < workers.size(); i++) {
                NetServer.Worker worker = workers.get(i);
                assertEquals(1, worker.connectionNumber());
                XThread thread = (XThread) worker.thread();
                assertEquals(i, thread.num);
                TcpContext context = contexts[i];
                assertTrue(context.channel().isOpen());
                assertSame(attachment, context.attachment());
                assertEquals(clients[i].remoteAddress(), context.serverAddress());
                assertEquals(clients[i].localAddress(), context.clientAddress());
            }

            sendAndReceiveData(clients, data, readLatches);

            closeClients(clients);
            awaitLoopLatches(loopLatches);

            server.close();
            assertTrue(server.isClosed());
            server.close();
            assertTrue(server.isClosed());
            assertTrue(closeLatch.await(TIMEOUT_SECONDS, TimeUnit.SECONDS));
            assertEquals(workerNum * 2 + 1, closeCount.get());
            assertSame(serverLocal, server.localAddress());
            server.await();
            assertTrue(server.isClosed());
            for (boolean closedState : closedStates) {
                assertTrue(closedState);
            }
            for (NetServer.Worker worker : server.workers()) {
                assertEquals(0, worker.connectionNumber());
            }
            assertNull(failure.get());
        } finally {
            for (TcpClient client : clients) {
                if (client != null) {
                    client.close();
                }
            }
            server.close();
        }
    }

    @Test
    public void testTcpSingleWorkerThreadWithExceptions() throws Exception {
        int clientNum = 10;
        ThreadGate gate = ThreadGate.of();
        CountDownLatch closeLatch = new CountDownLatch(1);
        gate.close();
        CountDownLatch openLatch = new CountDownLatch(clientNum);
        CountDownLatch throwLatch = new CountDownLatch(clientNum * 3);
        AtomicReference<Throwable> failure = new AtomicReference<>();

        TcpServer server = TcpServer.newBuilder()
            .handler(new TcpServerHandler() {
                @Override
                public void channelOpen(@Nonnull TcpContext context) throws Exception {
                    openLatch.countDown();
                    throw new XException();
                }

                @Override
                public void channelClose(@Nonnull TcpContext context) throws Exception {
                    throw new XException();
                }

                @Override
                public void channelRead(@Nonnull TcpContext context) throws Exception {
                    throw new XException();
                }

                @Override
                public void exceptionCaught(@Nullable TcpContext context, @Nonnull Throwable cause) {
                    if (cause instanceof XException) {
                        throwLatch.countDown();
                    } else {
                        failure.compareAndSet(null, cause);
                    }
                }
            })
            .workerThreadNum(1)
            .workerThreadFactory(r -> new Thread(() -> {
                gate.await();
                r.run();
                closeLatch.countDown();
            }))
            .bind();

        List<TcpClient> clients = new ArrayList<>();
        try {
            for (int i = 0; i < clientNum; i++) {
                clients.add(TcpClient.newBuilder().connect(server.localAddress()));
            }

            gate.open();
            assertTrue(openLatch.await(TIMEOUT_SECONDS, TimeUnit.SECONDS));

            for (TcpClient client : clients) {
                client.close();
            }

            assertTrue(throwLatch.await(TIMEOUT_SECONDS, TimeUnit.SECONDS));
            server.close();
            assertTrue(closeLatch.await(TIMEOUT_SECONDS, TimeUnit.SECONDS));
            assertNull(failure.get());
        } finally {
            gate.open();
            for (TcpClient client : clients) {
                client.close();
            }
            server.close();
        }
    }

    @Test
    public void testTcpNullHandler() throws Exception {
        CountDownLatch latch = new CountDownLatch(2);
        AtomicReference<Throwable> failure = new AtomicReference<>();
        TcpServer server = TcpServer.newBuilder()
            .handler(new TcpServerHandler() {
                @Override
                public void channelOpen(@Nonnull TcpContext context) throws Exception {
                    TcpServerHandler.nullHandler().channelOpen(context);
                }

                @Override
                public void channelClose(@Nonnull TcpContext context) throws Exception {
                    TcpServerHandler.nullHandler().channelClose(context);
                }

                @Override
                public void channelRead(@Nonnull TcpContext context) throws Exception {
                    TcpServerHandler.nullHandler().channelRead(context);
                    latch.countDown();
                    throw new XException();
                }

                @Override
                public void exceptionCaught(@Nullable TcpContext context, @Nonnull Throwable cause) {
                    TcpServerHandler.nullHandler().exceptionCaught(context, cause);
                    if (cause instanceof XException) {
                        latch.countDown();
                    } else {
                        failure.compareAndSet(null, cause);
                    }
                }
            })
            .bind();

        TcpClient client = TcpClient.newBuilder().connect(server.localAddress());
        try {
            client.writeString("hello world");
            assertTrue(latch.await(TIMEOUT_SECONDS, TimeUnit.SECONDS));
            byte[] bytes = client.availableBytes();
            assertNotNull(bytes);
            assertEquals(0, bytes.length);
            assertNull(failure.get());
        } finally {
            client.close();
            server.close();
        }
    }

    @Test
    public void testTcpBuilderExceptions() throws Exception {
        assertThrows(IllegalArgumentException.class, () ->
            TcpServer.newBuilder()
                .mainThreadFactory(Thread::new)
                .workerThreadNum(0)
        );
        assertThrows(IllegalArgumentException.class, () ->
            TcpServer.newBuilder().ioBufferSize(0)
        );
        assertThrows(IllegalArgumentException.class, () ->
            TcpClient.newBuilder().ioBufferSize(0)
        );
        InetSocketAddress remote = new InetSocketAddress("127.0.0.1", 1);
        assertThrows(NetException.class, () ->
            TcpClient.newBuilder()
                .socketOption(StandardSocketOptions.IP_MULTICAST_IF, null)
                .connect(remote)
        );

        int unusedPort = unusedPort();
        assertThrows(NetException.class, () ->
            TcpClient.newBuilder().connect(new InetSocketAddress("127.0.0.1", unusedPort))
        );
    }

    @Test
    public void testTcpClientCloseDetection() throws Exception {
        CountDownLatch latch = new CountDownLatch(1);
        StringBuilder received = new StringBuilder();
        TcpServer server = TcpServer.newBuilder()
            .handler(new TcpServerHandler() {
                @Override
                public void channelOpen(@Nonnull TcpContext context) {
                }

                @Override
                public void channelClose(@Nonnull TcpContext context) {
                }

                @Override
                public void channelRead(@Nonnull TcpContext context) {
                    String str = context.availableString();
                    if (str != null) {
                        received.append(str);
                    }
                    if (received.toString().equals("hello world")) {
                        latch.countDown();
                    }
                }

                @Override
                public void exceptionCaught(@Nullable TcpContext context, @Nonnull Throwable cause) {
                }
            })
            .bind();

        TcpClient client = TcpClient.newBuilder().connect(server.localAddress());
        try {
            client.writeString("hello world");
            assertTrue(latch.await(TIMEOUT_SECONDS, TimeUnit.SECONDS));

            assertFalse(client.isClosed());
            assertFalse(server.isClosed());

            server.close();
            assertTrue(server.isClosed());

            client.readWait();
            assertNull(client.availableString());
            client.close();
            assertTrue(client.isClosed());
            assertThrows(NetException.class, client::readWait);
        } finally {
            client.close();
            server.close();
        }
    }

    @Test
    public void testTcpServerCloseDetection() throws Exception {
        CountDownLatch latch = new CountDownLatch(1);
        CountDownLatch clientCloseLatch = new CountDownLatch(1);
        StringBuilder received = new StringBuilder();
        TcpServer server = TcpServer.newBuilder()
            .handler(new TcpServerHandler() {
                @Override
                public void channelOpen(@Nonnull TcpContext context) {
                }

                @Override
                public void channelClose(@Nonnull TcpContext context) {
                }

                @Override
                public void channelRead(@Nonnull TcpContext context) {
                    String str = context.availableString();
                    if (str != null) {
                        received.append(str);
                    } else {
                        context.close();
                        clientCloseLatch.countDown();
                    }
                    if (received.toString().equals("hello world")) {
                        latch.countDown();
                    }
                }

                @Override
                public void exceptionCaught(@Nullable TcpContext context, @Nonnull Throwable cause) {
                }
            })
            .bind();

        TcpClient client = TcpClient.newBuilder().connect(server.localAddress());
        try {
            client.writeString("hello world");
            assertTrue(latch.await(TIMEOUT_SECONDS, TimeUnit.SECONDS));

            assertFalse(client.isClosed());
            assertFalse(server.isClosed());

            client.close();
            assertTrue(clientCloseLatch.await(TIMEOUT_SECONDS, TimeUnit.SECONDS));

            assertTrue(client.isClosed());
            assertFalse(server.isClosed());

            server.close();
            assertTrue(server.isClosed());
        } finally {
            client.close();
            server.close();
        }
    }

    @Test
    public void testTcpServerCloseFromWorkerThread() throws Exception {
        AtomicReference<TcpServer> serverRef = new AtomicReference<>();
        CountDownLatch closeLatch = new CountDownLatch(1);
        TcpServer server = TcpServer.newBuilder()
            .handler(new TcpServerHandler() {
                @Override
                public void channelOpen(@Nonnull TcpContext context) {
                }

                @Override
                public void channelClose(@Nonnull TcpContext context) {
                }

                @Override
                public void channelRead(@Nonnull TcpContext context) {
                    if (context.availableString() != null) {
                        serverRef.get().close();
                        closeLatch.countDown();
                    }
                }

                @Override
                public void exceptionCaught(@Nullable TcpContext context, @Nonnull Throwable cause) {
                }
            })
            .bind();
        serverRef.set(server);
        TcpClient client = TcpClient.newBuilder().connect(server.localAddress());
        try {
            client.writeString("close");
            assertTrue(closeLatch.await(TIMEOUT_SECONDS, TimeUnit.SECONDS));
            assertTrue(server.isClosed());
        } finally {
            client.close();
            server.close();
        }
    }

    @Test
    public void testTcpServerCloseFromMainThread() throws Exception {
        AtomicReference<TcpServer> serverRef = new AtomicReference<>();
        CountDownLatch closeLatch = new CountDownLatch(1);
        TcpServer server = TcpServer.newBuilder()
            .mainThreadFactory(r -> new Thread(() -> {
                while (serverRef.get() == null) {
                    Thread.yield();
                }
                try {
                    serverRef.get().close();
                } finally {
                    try {
                        r.run();
                    } finally {
                        closeLatch.countDown();
                    }
                }
            }))
            .bind();
        serverRef.set(server);
        try {
            assertTrue(closeLatch.await(TIMEOUT_SECONDS, TimeUnit.SECONDS));
            assertTrue(server.isClosed());
            for (NetServer.Worker worker : server.workers()) {
                worker.thread().join(TimeUnit.SECONDS.toMillis(TIMEOUT_SECONDS));
                assertFalse(worker.thread().isAlive());
            }
        } finally {
            server.close();
        }
    }

    @Test
    public void testTcpServerAwaitInterrupted() throws Exception {
        TcpServer server = TcpServer.newBuilder().bind();
        try {
            Thread.currentThread().interrupt();
            NetException exception = assertThrows(NetException.class, server::await);
            assertTrue(exception.hasReason(NetException.Reason.INTERRUPTED));
        } finally {
            Thread.interrupted();
            server.close();
        }
    }

    @Test
    public void testTcpServerDoWork() throws Exception {
        List<Throwable> causes = new CopyOnWriteArrayList<>();
        TcpServer server = TcpServer.newBuilder()
            .handler(new TcpServerHandler() {
                @Override
                public void channelOpen(@Nonnull TcpContext context) {
                }

                @Override
                public void channelClose(@Nonnull TcpContext context) {
                }

                @Override
                public void channelRead(@Nonnull TcpContext context) {
                }

                @Override
                public void exceptionCaught(@Nullable TcpContext context, @Nonnull Throwable cause) {
                    causes.add(cause);
                }
            })
            .bind();
        try {
            Method doWork = server.getClass().getDeclaredMethod("doWork", Runnable.class, boolean.class);
            doWork.setAccessible(true);
            assertDoesNotThrow(() -> doWork.invoke(server, null, true));
            assertTrue(causes.isEmpty());

            doWork.invoke(server, (Runnable) () -> Fj.uncheck(() -> {
                throw new XException();
            }), false);
            doWork.invoke(server, (Runnable) () -> {
                throw new IllegalStateException();
            }, false);
            assertDoesNotThrow(() -> doWork.invoke(server, (Runnable) () -> {
            }, false));
            assertEquals(2, causes.size());
            assertTrue(causes.get(0) instanceof XException);
            assertTrue(causes.get(1) instanceof IllegalStateException);

            server.close();
            assertDoesNotThrow(() -> doWork.invoke(server, (Runnable) () -> {
                throw new IllegalStateException();
            }, false));
            assertEquals(2, causes.size());
        } finally {
            server.close();
        }
    }

    @Test
    public void testTcpServerCloseWhenInterrupted() throws Exception {
        CountDownLatch workerStarted = new CountDownLatch(1);
        TcpServer server = TcpServer.newBuilder()
            .workerThreadFactory(r -> new Thread(() -> {
                workerStarted.countDown();
                r.run();
            }))
            .bind();
        try {
            assertTrue(workerStarted.await(TIMEOUT_SECONDS, TimeUnit.SECONDS));
            Thread.currentThread().interrupt();
            NetException exception = assertThrows(NetException.class, server::close);
            assertTrue(exception.hasReason(NetException.Reason.INTERRUPTED));
            assertTrue(server.isClosed());
        } finally {
            Thread.interrupted();
            server.close();
        }
    }

    @Test
    public void testTcpServerCloseInterruptedWhenThreadsEnded() throws Exception {
        TcpServer server = TcpServer.newBuilder()
            .mainThreadFactory(r -> new Thread(() -> {
            }))
            .bind();
        try {
            server.await();
            Thread.currentThread().interrupt();
            NetException exception = assertThrows(NetException.class, server::close);
            assertTrue(exception.hasReason(NetException.Reason.INTERRUPTED));
            assertTrue(server.isClosed());
        } finally {
            Thread.interrupted();
            server.close();
        }
    }

    @Test
    public void testTcpServerHandleAcceptWithoutClient() throws Exception {
        TcpServer server = TcpServer.newBuilder().bind();
        try {
            Class<?> implClass = Class.forName("space.sunqian.fj.net.tcp.TcpServerImpl");
            Class<?> workerClass = Class.forName("space.sunqian.fj.net.tcp.TcpServerImpl$WorkerImpl");
            Object workers = Array.newInstance(workerClass, 0);
            Method handleAccept = implClass.getDeclaredMethod(
                "handleAccept",
                SelectionKey.class,
                workers.getClass()
            );
            handleAccept.setAccessible(true);
            assertDoesNotThrow(() -> handleAccept.invoke(server, new NullAcceptKey(), workers));
        } finally {
            server.close();
        }
    }

    @Test
    public void testTcpClientCloseAfterFailure() throws Exception {
        Class<?> implClass = Class.forName("space.sunqian.fj.net.tcp.TcpClientImpl");
        Method closeAfterFailure = implClass.getDeclaredMethod(
            "closeAfterFailure",
            NetSelector.class,
            SocketChannel.class,
            Throwable.class
        );
        closeAfterFailure.setAccessible(true);

        Throwable failure = new RuntimeException("failure");
        closeAfterFailure.invoke(null, new FailingNetSelector(), new FailingSocketChannel(), failure);
        assertEquals(2, failure.getSuppressed().length);
        assertTrue(failure.getSuppressed()[0] instanceof IllegalStateException);
        assertTrue(failure.getSuppressed()[1] instanceof IOException);

        Throwable secondFailure = new RuntimeException("failure");
        closeAfterFailure.invoke(null, null, new FailingSocketChannel(), secondFailure);
        assertEquals(1, secondFailure.getSuppressed().length);
        assertTrue(secondFailure.getSuppressed()[0] instanceof IOException);
    }

    @Test
    public void testTcpServerConstructorFailureCleansUp() {
        assertThrows(NetException.class, () ->
            TcpServer.newBuilder()
                .socketOption(StandardSocketOptions.IP_MULTICAST_IF, null)
                .bind()
        );
        assertThrows(NetException.class, () ->
            TcpServer.newBuilder()
                .workerThreadFactory(r -> {
                    throw new IllegalStateException("worker");
                })
                .bind()
        );
    }

    @Test
    public void testTcpServerCleanupAfterFailureHelper() throws Exception {
        Class<?> implClass = Class.forName("space.sunqian.fj.net.tcp.TcpServerImpl");
        Method cleanup = implClass.getDeclaredMethod(
            "cleanupAfterFailure",
            ServerSocketChannel.class,
            NetSelector.class,
            NetSelector[].class,
            int.class,
            Throwable.class
        );
        cleanup.setAccessible(true);

        Throwable noResourceFailure = new RuntimeException("none");
        assertDoesNotThrow(() -> cleanup.invoke(null, null, null, new NetSelector[0], 0, noResourceFailure));
        assertEquals(0, noResourceFailure.getSuppressed().length);

        IOException serverFailure = new IOException("server");
        Throwable failure = new RuntimeException("failure");
        NetSelector[] workerSelectors = {new FailingNetSelector(), new FailingNetSelector()};
        cleanup.invoke(
            null,
            new NullAcceptServerChannel(null, serverFailure),
            new FailingNetSelector(),
            workerSelectors,
            2,
            failure
        );
        assertEquals(4, failure.getSuppressed().length);
        assertTrue(failure.getSuppressed()[0] instanceof IllegalStateException);
        assertTrue(failure.getSuppressed()[1] instanceof IllegalStateException);
        assertTrue(failure.getSuppressed()[2] instanceof IllegalStateException);
        assertSame(serverFailure, failure.getSuppressed()[3]);
    }

    @Test
    public void testTcpServerFailureHelpers() throws Exception {
        Class<?> implClass = Class.forName("space.sunqian.fj.net.tcp.TcpServerImpl");
        Method appendFailure = implClass.getDeclaredMethod("appendFailure", Throwable.class, Throwable.class);
        appendFailure.setAccessible(true);
        RuntimeException first = new RuntimeException("first");
        RuntimeException second = new RuntimeException("second");
        assertSame(first, appendFailure.invoke(null, (Object) null, first));
        assertSame(first, appendFailure.invoke(null, first, second));
        assertEquals(1, first.getSuppressed().length);
        assertSame(second, first.getSuppressed()[0]);

        Method throwIfFailure = implClass.getDeclaredMethod("throwIfFailure", Throwable.class);
        throwIfFailure.setAccessible(true);
        assertDoesNotThrow(() -> throwIfFailure.invoke(null, (Object) null));
        InvocationTargetException runtime = assertThrows(
            InvocationTargetException.class,
            () -> throwIfFailure.invoke(null, first)
        );
        assertSame(first, runtime.getCause());
        AssertionError error = new AssertionError("error");
        InvocationTargetException errorThrown = assertThrows(
            InvocationTargetException.class,
            () -> throwIfFailure.invoke(null, error)
        );
        assertSame(error, errorThrown.getCause());
        IOException io = new IOException("io");
        InvocationTargetException ioThrown = assertThrows(
            InvocationTargetException.class,
            () -> throwIfFailure.invoke(null, io)
        );
        assertTrue(ioThrown.getCause() instanceof NetException);
        assertSame(io, ioThrown.getCause().getCause());
    }

    @Test
    public void testTcpServerCloseFailureCleanup() throws Exception {
        TcpServer server = TcpServer.newBuilder()
            .mainThreadFactory(r -> new Thread(() -> {
            }))
            .bind();
        closeWorkerSelectors(server);
        ((NetSelector) getField(server, "mainSelector")).close();
        ((ServerSocketChannel) getField(server, "server")).close();
        setField(server, "workers", Array.newInstance(getWorker(server, 0).getClass(), 0));
        IOException serverFailure = new IOException("server");
        setField(server, "server", new NullAcceptServerChannel(null, serverFailure));
        setField(server, "mainSelector", new FailingNetSelector());

        NetException exception = assertThrows(NetException.class, server::close);
        assertSame(serverFailure, exception.getCause());
        assertEquals(1, exception.getCause().getSuppressed().length);
        assertTrue(exception.getCause().getSuppressed()[0] instanceof IllegalStateException);
    }

    @Test
    public void testTcpServerCloseJoinInterrupted() throws Exception {
        TcpServer server = TcpServer.newBuilder()
            .mainThreadFactory(r -> new Thread(() -> {
            }))
            .bind();
        AtomicBoolean running = new AtomicBoolean(true);
        Thread stubborn = new Thread(() -> {
            while (running.get()) {
                Thread.yield();
            }
        });
        stubborn.start();
        try {
            closeWorkerSelectors(server);
            setField(server, "workers", Array.newInstance(getWorker(server, 0).getClass(), 0));
            setField(server, "mainThread", stubborn);
            Thread.currentThread().interrupt();
            NetException exception = assertThrows(NetException.class, server::close);
            assertTrue(exception.hasReason(NetException.Reason.INTERRUPTED));
        } finally {
            Thread.interrupted();
            running.set(false);
            stubborn.join(TimeUnit.SECONDS.toMillis(TIMEOUT_SECONDS));
            assertFalse(stubborn.isAlive());
        }
    }

    @Test
    public void testTcpServerHandleAcceptFailureCleansUp() throws Exception {
        TcpServer server = TcpServer.newBuilder().bind();
        try {
            Class<?> implClass = Class.forName("space.sunqian.fj.net.tcp.TcpServerImpl");
            Class<?> workerClass = Class.forName("space.sunqian.fj.net.tcp.TcpServerImpl$WorkerImpl");
            Object workers = Array.newInstance(workerClass, 0);
            Method handleAccept = implClass.getDeclaredMethod(
                "handleAccept",
                SelectionKey.class,
                workers.getClass()
            );
            handleAccept.setAccessible(true);
            for (boolean failClose : new boolean[]{false, true}) {
                FailingSocketChannel channel = new FailingSocketChannel(failClose, false, false);
                SelectionKey key = new NullAcceptKey(new NullAcceptServerChannel(channel));
                InvocationTargetException thrown = assertThrows(
                    InvocationTargetException.class,
                    () -> handleAccept.invoke(server, key, workers)
                );
                assertTrue(thrown.getCause() instanceof ArrayIndexOutOfBoundsException);
                assertTrue(channel.closed());
                assertEquals(failClose ? 1 : 0, thrown.getCause().getSuppressed().length);
                if (failClose) {
                    assertTrue(thrown.getCause().getSuppressed()[0] instanceof IOException);
                }
            }
        } finally {
            server.close();
        }
    }

    @Test
    public void testTcpServerHandleOpenFailureCleansUp() throws Exception {
        for (boolean failClose : new boolean[]{false, true}) {
            FailingSocketChannel channel = new FailingSocketChannel(failClose, true, false);
            InvocationTargetException thrown = invokeWorkerHandleOpen(channel);
            assertTrue(thrown.getCause() instanceof NetException);
            assertTrue(channel.closed());
            assertEquals(failClose ? 1 : 0, thrown.getCause().getSuppressed().length);
            if (failClose) {
                assertTrue(thrown.getCause().getSuppressed()[0] instanceof IOException);
            }
        }
        FailingSocketChannel registerFail = new FailingSocketChannel(false, false, true);
        InvocationTargetException thrown = invokeWorkerHandleOpen(registerFail);
        assertTrue(thrown.getCause() instanceof IOException);
        assertTrue(registerFail.closed());
        assertEquals(0, thrown.getCause().getSuppressed().length);
    }

    @Test
    public void testTcpServerWorkerErrorCleansUp() throws Exception {
        TcpServer server = TcpServer.newBuilder()
            .mainThreadFactory(r -> new Thread(() -> {
            }))
            .bind();
        try {
            Object worker = getWorker(server, 0);
            Class<?> workerClass = worker.getClass();
            Field selectorField = workerClass.getDeclaredField("selector");
            selectorField.setAccessible(true);
            ((NetSelector) selectorField.get(worker)).close();
            for (boolean closeFails : new boolean[]{false, true}) {
                AssertionError selectError = new AssertionError("select");
                AssertionError closeError = closeFails ? new AssertionError("close") : null;
                ErrorNetSelector selector = new ErrorNetSelector(selectError, closeError);
                selectorField.set(worker, selector);
                AssertionError thrown = assertThrows(AssertionError.class, () -> ((Runnable) worker).run());
                assertSame(selectError, thrown);
                assertEquals(closeFails ? 1 : 0, thrown.getSuppressed().length);
                if (closeFails) {
                    assertSame(closeError, thrown.getSuppressed()[0]);
                }
            }
        } finally {
            server.close();
        }
    }

    @Test
    public void testTcpServerRunErrorCleansUp() throws Exception {
        for (boolean closeFails : new boolean[]{false, true}) {
            TcpServer server = TcpServer.newBuilder()
                .mainThreadFactory(r -> new Thread(() -> {
                }))
                .bind();
            try {
                Field selectorField = server.getClass().getDeclaredField("mainSelector");
                selectorField.setAccessible(true);
                ((NetSelector) selectorField.get(server)).close();
                AssertionError selectError = new AssertionError("select");
                AssertionError closeError = closeFails ? new AssertionError("close") : null;
                selectorField.set(server, new ErrorNetSelector(selectError, closeError));
                AssertionError thrown = assertThrows(AssertionError.class, ((Runnable) server)::run);
                assertSame(selectError, thrown);
                assertEquals(closeFails ? 1 : 0, thrown.getSuppressed().length);
                assertTrue(server.isClosed());
                if (closeFails) {
                    assertSame(closeError, thrown.getSuppressed()[0]);
                }
            } finally {
                server.close();
            }
        }
    }

    @Test
    public void testTcpServerReleaseClientsFailureCleansUp() throws Exception {
        TcpServer server = TcpServer.newBuilder()
            .mainThreadFactory(r -> new Thread(() -> {
            }))
            .bind();
        try {
            Object worker = getWorker(server, 0);
            Class<?> workerClass = worker.getClass();
            ((NetSelector) getField(worker, "selector")).close();
            setField(worker, "selector", new FailingNetSelector());
            Class<?> clientClass = Class.forName(
                "space.sunqian.fj.net.tcp.TcpServerImpl$WorkerImpl$ClientImpl"
            );
            Constructor<?> constructor = clientClass.getDeclaredConstructor(
                workerClass,
                SocketChannel.class,
                int.class
            );
            constructor.setAccessible(true);
            FailingSocketChannel firstChannel = new FailingSocketChannel(true, false, false);
            FailingSocketChannel secondChannel = new FailingSocketChannel(true, false, false);
            Object firstClient = constructor.newInstance(worker, firstChannel, 1024);
            Object secondClient = constructor.newInstance(worker, secondChannel, 1024);
            @SuppressWarnings("unchecked")
            List<Object> clients = (List<Object>) getField(worker, "clients");
            clients.add(firstClient);
            clients.add(secondClient);
            Field connectionCount = workerClass.getDeclaredField("connectionCount");
            connectionCount.setAccessible(true);
            connectionCount.setInt(worker, 2);
            setField(server, "closed", true);

            IORuntimeException thrown = assertThrows(
                IORuntimeException.class,
                () -> ((Runnable) worker).run()
            );
            assertTrue(firstChannel.closed());
            assertTrue(secondChannel.closed());
            assertTrue(clients.isEmpty());
            assertEquals(0, connectionCount.getInt(worker));
            assertEquals(2, thrown.getSuppressed().length);
            assertTrue(thrown.getSuppressed()[0] instanceof IORuntimeException);
            assertTrue(thrown.getSuppressed()[1] instanceof IllegalStateException);
            setField(server, "closed", false);
        } finally {
            server.close();
        }
    }

    private static InvocationTargetException invokeWorkerHandleOpen(SocketChannel channel) throws Exception {
        CountDownLatch started = new CountDownLatch(1);
        CountDownLatch release = new CountDownLatch(1);
        TcpServer server = TcpServer.newBuilder()
            .workerThreadFactory(r -> new Thread(() -> {
                started.countDown();
                try {
                    release.await();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                r.run();
            }))
            .bind();
        try {
            assertTrue(started.await(TIMEOUT_SECONDS, TimeUnit.SECONDS));
            Object worker = getWorker(server, 0);
            Method registerClient = worker.getClass().getDeclaredMethod(
                "registerClient",
                SocketChannel.class
            );
            registerClient.setAccessible(true);
            registerClient.invoke(worker, channel);
            Method handleOpen = worker.getClass().getDeclaredMethod("handleOpen");
            handleOpen.setAccessible(true);
            return assertThrows(InvocationTargetException.class, () -> handleOpen.invoke(worker));
        } finally {
            release.countDown();
            server.close();
        }
    }

    private static Object getWorker(TcpServer server, int index) throws Exception {
        Field workers = server.getClass().getDeclaredField("workers");
        workers.setAccessible(true);
        return Array.get(workers.get(server), index);
    }

    private static void closeWorkerSelectors(TcpServer server) throws Exception {
        Field workersField = server.getClass().getDeclaredField("workers");
        workersField.setAccessible(true);
        Object workers = workersField.get(server);
        for (int i = 0; i < Array.getLength(workers); i++) {
            Object worker = Array.get(workers, i);
            ((NetSelector) getField(worker, "selector")).close();
        }
    }

    private static Object getField(Object target, String name) throws Exception {
        Field field = target.getClass().getDeclaredField(name);
        field.setAccessible(true);
        return field.get(target);
    }

    private static void setField(Object target, String name, Object value) throws Exception {
        Field field = target.getClass().getDeclaredField(name);
        field.setAccessible(true);
        field.set(target, value);
    }

    private ThreadFactory createMainThreadFactory(AtomicInteger closeCount, CountDownLatch closeLatch) {
        return r -> new Thread(() -> {
            r.run();
            closeCount.incrementAndGet();
            closeLatch.countDown();
        });
    }

    private ThreadFactory createWorkerThreadFactory(
        AtomicInteger workerCount, AtomicInteger closeCount, CountDownLatch closeLatch
    ) {
        return r -> {
            int num = workerCount.getAndIncrement();
            return new XThread(num, () -> {
                r.run();
                closeCount.incrementAndGet();
                closeLatch.countDown();
            });
        };
    }

    private TcpServer createTcpServer(
        int workerNum,
        ThreadFactory mainFactory,
        ThreadFactory workerFactory,
        InetSocketAddress localhost,
        Object attachment,
        TcpClient[] clients,
        TcpContext[] contexts,
        BytesBuilder[] builders,
        byte[] data,
        CountDownLatch[] openLatches,
        CountDownLatch[] readLatches,
        CountDownLatch[] loopLatches,
        boolean[] closedStates,
        AtomicInteger closeCount,
        AtomicReference<Throwable> failure
    ) {
        return TcpServer.newBuilder()
            .mainThreadFactory(mainFactory)
            .workerThreadNum(workerNum)
            .workerThreadFactory(workerFactory)
            .socketOption(StandardSocketOptions.SO_RCVBUF, 1024)
            .ioBufferSize(1024)
            .handler(new TcpServerHandler() {
                @Override
                public void channelOpen(@Nonnull TcpContext context) {
                    XThread thread = (XThread) Thread.currentThread();
                    contexts[thread.num] = context;
                    context.attach(attachment);
                    openLatches[thread.num].countDown();
                }

                @Override
                public void channelRead(@Nonnull TcpContext context) {
                    XThread thread = (XThread) Thread.currentThread();
                    byte[] bytes = context.availableBytes();
                    if (bytes != null) {
                        builders[thread.num].append(bytes);
                        context.writeBytes(bytes);
                    }
                    if (builders[thread.num].length() == data.length) {
                        readLatches[thread.num].countDown();
                    }
                }

                @Override
                public void channelLoop(@Nonnull TcpContext context) throws Exception {
                    XThread thread = (XThread) Thread.currentThread();
                    CountDownLatch latch = loopLatches[thread.num];
                    if (latch.getCount() > 0) {
                        latch.countDown();
                        throw new Exception("loop");
                    }
                }

                @Override
                public void channelClose(@Nonnull TcpContext context) {
                    XThread thread = (XThread) Thread.currentThread();
                    closedStates[thread.num] = !context.channel().isOpen();
                    closeCount.getAndIncrement();
                }

                @Override
                public void exceptionCaught(@Nullable TcpContext context, @Nonnull Throwable cause) {
                    if (!(cause instanceof Exception) || !"loop".equals(cause.getMessage())) {
                        failure.compareAndSet(null, cause);
                    }
                }
            })
            .bind(localhost);
    }

    private void connectClients(
        TcpClient[] clients, TcpServer server, InetSocketAddress localhost, CountDownLatch[] openLatches
    ) throws Exception {
        for (int i = 0; i < clients.length; i++) {
            TcpClient client = TcpClient.newBuilder()
                .socketOption(StandardSocketOptions.SO_SNDBUF, 1024)
                .ioBufferSize(1024)
                .bind(localhost)
                .connect(server.localAddress());
            clients[i] = client;
            assertTrue(openLatches[i].await(TIMEOUT_SECONDS, TimeUnit.SECONDS));
            assertTrue(client.isConnected());
            assertFalse(client.isClosed());
        }
    }

    private void sendAndReceiveData(TcpClient[] clients, byte[] data, CountDownLatch[] readLatches)
        throws Exception {
        for (int i = 0; i < clients.length; i++) {
            TcpClient client = clients[i];
            client.writeBytes(data);
            assertTrue(readLatches[i].await(TIMEOUT_SECONDS, TimeUnit.SECONDS));
            BytesBuilder received = new BytesBuilder();
            while (received.length() < data.length) {
                client.readWait();
                byte[] bytes = client.availableBytes();
                if (bytes != null) {
                    received.append(bytes);
                }
            }
            client.readWakeUp();
            assertArrayEquals(data, received.toByteArray());
        }
    }

    private void closeClients(TcpClient[] clients) {
        for (TcpClient client : clients) {
            InetSocketAddress local = client.localAddress();
            InetSocketAddress remote = client.remoteAddress();
            client.close();
            assertTrue(client.isClosed());
            assertFalse(client.isConnected());
            client.close();
            assertTrue(client.isClosed());
            assertSame(local, client.localAddress());
            assertSame(remote, client.remoteAddress());
        }
    }

    private void awaitLoopLatches(CountDownLatch[] loopLatches) throws InterruptedException {
        for (CountDownLatch loopLatch : loopLatches) {
            assertTrue(loopLatch.await(TIMEOUT_SECONDS, TimeUnit.SECONDS));
        }
    }

    private static byte[] patternBytes(int size) {
        byte[] bytes = new byte[size];
        for (int i = 0; i < bytes.length; i++) {
            bytes[i] = (byte) i;
        }
        return bytes;
    }

    private static int unusedPort() throws IOException {
        ServerSocketChannel channel = ServerSocketChannel.open();
        try {
            channel.bind(new InetSocketAddress("127.0.0.1", 0));
            return ((InetSocketAddress) channel.getLocalAddress()).getPort();
        } finally {
            channel.close();
        }
    }

    private static final class XException extends Exception {

        @SuppressWarnings("MissingSerialAnnotation")
        private static final long serialVersionUID = 1L;
    }

    private static final class NullAcceptKey extends SelectionKey {

        private final ServerSocketChannel channel;

        private NullAcceptKey() {
            this(new NullAcceptServerChannel());
        }

        private NullAcceptKey(ServerSocketChannel channel) {
            this.channel = channel;
        }

        @Override
        public SelectableChannel channel() {
            return channel;
        }

        @Override
        public Selector selector() {
            return null;
        }

        @Override
        public boolean isValid() {
            return true;
        }

        @Override
        public void cancel() {
        }

        @Override
        public int interestOps() {
            return SelectionKey.OP_ACCEPT;
        }

        @Override
        public SelectionKey interestOps(int ops) {
            return this;
        }

        @Override
        public int readyOps() {
            return SelectionKey.OP_ACCEPT;
        }
    }

    private static final class NullAcceptServerChannel extends ServerSocketChannel {

        private final @Nullable SocketChannel accepted;
        private final @Nullable IOException closeFailure;

        private NullAcceptServerChannel() {
            this(null, null);
        }

        private NullAcceptServerChannel(@Nullable SocketChannel accepted) {
            this(accepted, null);
        }

        private NullAcceptServerChannel(@Nullable SocketChannel accepted, @Nullable IOException closeFailure) {
            super(SelectorProvider.provider());
            this.accepted = accepted;
            this.closeFailure = closeFailure;
        }

        @Override
        public ServerSocket socket() {
            return null;
        }

        @Override
        public ServerSocketChannel bind(SocketAddress local, int backlog) {
            return this;
        }

        @Override
        public <T> ServerSocketChannel setOption(@Nonnull SocketOption<T> name, T value) {
            return this;
        }

        @Override
        public <T> T getOption(@Nonnull SocketOption<T> name) {
            return null;
        }

        @Override
        public @Nonnull Set<SocketOption<?>> supportedOptions() {
            return Collections.emptySet();
        }

        @Override
        public SocketAddress getLocalAddress() {
            return null;
        }

        @Override
        public SocketChannel accept() {
            return accepted;
        }

        @Override
        protected void implCloseSelectableChannel() throws IOException {
            if (closeFailure != null) {
                throw closeFailure;
            }
        }

        @Override
        protected void implConfigureBlocking(boolean block) {
        }
    }

    private static final class ErrorNetSelector implements NetSelector {

        private final @Nonnull AssertionError selectFailure;
        private final @Nullable AssertionError closeFailure;

        private ErrorNetSelector(
            @Nonnull AssertionError selectFailure, @Nullable AssertionError closeFailure
        ) {
            this.selectFailure = selectFailure;
            this.closeFailure = closeFailure;
        }

        @Override
        public @Nonnull Selector selector() {
            throw new IllegalStateException("selector");
        }

        @Override
        public int select(long timeout) {
            throw selectFailure;
        }

        @Override
        public @Nonnull Set<@Nonnull SelectionKey> selectedKeys() {
            return Collections.emptySet();
        }

        @Override
        public @Nonnull Set<@Nonnull SelectionKey> keys() {
            return Collections.emptySet();
        }

        @Override
        public void wakeup() {
        }

        @Override
        public void close() {
            if (closeFailure != null) {
                throw closeFailure;
            }
        }

        @Override
        public void cancel(@Nonnull SelectableChannel channel) {
        }

        @Override
        public void rebuildSelector() {
        }
    }

    private static final class FailingNetSelector implements NetSelector {

        @Override
        public @Nonnull Selector selector() {
            throw new IllegalStateException("selector");
        }

        @Override
        public int select(long timeout) {
            return 0;
        }

        @Override
        public @Nonnull Set<@Nonnull SelectionKey> selectedKeys() {
            return Collections.emptySet();
        }

        @Override
        public @Nonnull Set<@Nonnull SelectionKey> keys() {
            return Collections.emptySet();
        }

        @Override
        public void wakeup() {
        }

        @Override
        public void close() {
            throw new IllegalStateException("close");
        }

        @Override
        public void cancel(@Nonnull SelectableChannel channel) {
        }

        @Override
        public void rebuildSelector() {
        }
    }

    private static final class FailingSocketChannel extends SocketChannel {

        private final boolean failClose;
        private final boolean failAddress;
        private final boolean failConfigure;
        private boolean closed;

        private FailingSocketChannel() {
            this(true, false, false);
        }

        private FailingSocketChannel(boolean failClose, boolean failAddress, boolean failConfigure) {
            super(SelectorProvider.provider());
            this.failClose = failClose;
            this.failAddress = failAddress;
            this.failConfigure = failConfigure;
        }

        private boolean closed() {
            return closed;
        }

        @Override
        protected void implCloseSelectableChannel() throws IOException {
            closed = true;
            if (failClose) {
                throw new IOException("close");
            }
        }

        @Override
        protected void implConfigureBlocking(boolean block) throws IOException {
            if (failConfigure) {
                throw new IOException("configure");
            }
        }

        @Override
        public boolean connect(SocketAddress remote) {
            return false;
        }

        @Override
        public boolean finishConnect() {
            return false;
        }

        @Override
        public SocketChannel bind(SocketAddress local) {
            return this;
        }

        @Override
        public SocketChannel shutdownInput() {
            return this;
        }

        @Override
        public SocketChannel shutdownOutput() {
            return this;
        }

        @Override
        public java.net.Socket socket() {
            return null;
        }

        @Override
        public boolean isConnected() {
            return false;
        }

        @Override
        public boolean isConnectionPending() {
            return false;
        }

        @Override
        public int read(ByteBuffer dst) {
            return -1;
        }

        @Override
        public long read(ByteBuffer[] dsts, int offset, int length) {
            return -1;
        }

        @Override
        public int write(ByteBuffer src) {
            return 0;
        }

        @Override
        public long write(ByteBuffer[] srcs, int offset, int length) {
            return 0;
        }

        @Override
        public SocketAddress getRemoteAddress() throws IOException {
            if (failAddress) {
                throw new IOException("remote");
            }
            return new InetSocketAddress("127.0.0.1", 12345);
        }

        @Override
        public SocketAddress getLocalAddress() throws IOException {
            if (failAddress) {
                throw new IOException("local");
            }
            return new InetSocketAddress("127.0.0.1", 54321);
        }

        @Override
        public <T> SocketChannel setOption(@Nonnull SocketOption<T> name, T value) {
            return this;
        }

        @Override
        public <T> T getOption(@Nonnull SocketOption<T> name) {
            return null;
        }

        @Override
        public @Nonnull Set<SocketOption<?>> supportedOptions() {
            return Collections.emptySet();
        }
    }
}
