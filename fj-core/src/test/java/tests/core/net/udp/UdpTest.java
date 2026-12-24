package tests.core.net.udp;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.function.Executable;
import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.fj.Fj;
import space.sunqian.fj.base.chars.CharsKit;
import space.sunqian.fj.net.NetException;
import space.sunqian.fj.net.NetSelector;
import space.sunqian.fj.net.udp.UdpSender;
import space.sunqian.fj.net.udp.UdpServer;
import space.sunqian.fj.net.udp.UdpServerHandler;

import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.SocketAddress;
import java.net.SocketOption;
import java.net.StandardSocketOptions;
import java.nio.ByteBuffer;
import java.nio.channels.DatagramChannel;
import java.nio.channels.MembershipKey;
import java.nio.channels.SelectableChannel;
import java.nio.channels.SelectionKey;
import java.nio.channels.Selector;
import java.nio.channels.spi.SelectorProvider;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Timeout(20)
public class UdpTest {

    private static final long TIMEOUT_SECONDS = 10;

    @Test
    public void testUdpBasicFunctionality() throws Exception {
        List<String> received = new CopyOnWriteArrayList<>();
        CountDownLatch readLatch = new CountDownLatch(5);
        CountDownLatch closeLatch = new CountDownLatch(1);
        AtomicReference<Throwable> failure = new AtomicReference<>();
        InetSocketAddress address = new InetSocketAddress("127.0.0.1", 0);

        UdpServer server = UdpServer.newBuilder()
            .maxPacketSize(1024)
            .mainThreadFactory(r -> new Thread(() -> {
                r.run();
                closeLatch.countDown();
            }))
            .handler(new UdpServerHandler() {
                @Override
                public void channelRead(
                    @Nonnull DatagramChannel channel, byte @Nonnull [] data, @Nonnull SocketAddress sender
                ) {
                    received.add(new String(data, CharsKit.defaultCharset()));
                    readLatch.countDown();
                }

                @Override
                public void exceptionCaught(@Nullable DatagramChannel channel, @Nonnull Throwable cause) {
                    failure.compareAndSet(null, cause);
                }
            })
            .socketOption(StandardSocketOptions.SO_BROADCAST, true)
            .bind(address);
        UdpSender sender = UdpSender.newSender();
        try {
            SocketAddress target = server.localAddress();

            sender.sendString("hello", target);
            sender.sendString("charset", CharsKit.defaultCharset(), target);
            sender.sendData("bytes".getBytes(CharsKit.defaultCharset()), target);
            ByteBuffer buffer = ByteBuffer.wrap("buffer".getBytes(CharsKit.defaultCharset()));
            sender.sendData(buffer, target);
            assertEquals(buffer.limit(), buffer.position());
            byte[] packetData = "xxpacketxx".getBytes(CharsKit.defaultCharset());
            sender.sendPacket(new DatagramPacket(packetData, 2, 6, target));

            assertTrue(readLatch.await(TIMEOUT_SECONDS, TimeUnit.SECONDS));
            assertEquals(5, received.size());
            assertEquals(
                new HashSet<>(Arrays.asList("hello", "charset", "bytes", "buffer", "packet")),
                new HashSet<>(received)
            );
            assertNull(failure.get());
            assertFalse(server.isClosed());
            assertEquals(0, server.workers().size());
            assertTrue(sender.channel().isOpen());

            InetSocketAddress localAddress = server.localAddress();
            sender.close();
            assertFalse(sender.channel().isOpen());
            sender.close();
            server.close();
            assertTrue(server.isClosed());
            assertSame(localAddress, server.localAddress());
            server.close();
            assertTrue(server.isClosed());
            assertEquals(0, closeLatch.getCount());
            server.await();
        } finally {
            sender.close();
            server.close();
        }
    }

    @Test
    public void testUdpNullHandler() throws Exception {
        CountDownLatch latch = new CountDownLatch(2);
        AtomicReference<Throwable> failure = new AtomicReference<>();
        UdpServer server = UdpServer.newBuilder()
            .handler(new UdpServerHandler() {
                @Override
                public void channelRead(
                    @Nonnull DatagramChannel channel, byte @Nonnull [] data, @Nonnull SocketAddress address
                ) throws Exception {
                    UdpServerHandler.nullHandler().channelRead(channel, data, address);
                    latch.countDown();
                    throw new XException();
                }

                @Override
                public void exceptionCaught(@Nullable DatagramChannel channel, @Nonnull Throwable cause) {
                    UdpServerHandler.nullHandler().exceptionCaught(channel, cause);
                    if (cause instanceof XException) {
                        latch.countDown();
                    } else {
                        failure.compareAndSet(null, cause);
                    }
                }
            })
            .bind();

        UdpSender sender = UdpSender.newSender();
        try {
            sender.sendString("hello world", new InetSocketAddress("127.0.0.1", server.localAddress().getPort()));
            assertFalse(server.isClosed());
            assertEquals(0, server.workers().size());
            assertTrue(latch.await(TIMEOUT_SECONDS, TimeUnit.SECONDS));
            assertNull(failure.get());
        } finally {
            sender.close();
            server.close();
        }
        assertTrue(server.isClosed());
    }

    @Test
    public void testUdpBuilderExceptions() throws Exception {
        assertThrows(IllegalArgumentException.class, () ->
            UdpServer.newBuilder().maxPacketSize(0)
        );
        UdpServer server = UdpServer.newBuilder().bind();
        try {
            assertNotNull(server.localAddress());
            assertFalse(server.isClosed());
        } finally {
            server.close();
        }
    }

    @Test
    public void testUdpBroadcast() throws Exception {
        CountDownLatch readLatch = new CountDownLatch(1);
        List<String> received = new CopyOnWriteArrayList<>();
        AtomicReference<Throwable> failure = new AtomicReference<>();
        String sentData = "hello";

        UdpServer server = UdpServer.newBuilder()
            .handler(new UdpServerHandler() {
                @Override
                public void channelRead(
                    @Nonnull DatagramChannel channel, byte @Nonnull [] data, @Nonnull SocketAddress address
                ) {
                    received.add(new String(data, CharsKit.defaultCharset()));
                    readLatch.countDown();
                }

                @Override
                public void exceptionCaught(@Nullable DatagramChannel channel, @Nonnull Throwable cause) {
                    failure.compareAndSet(null, cause);
                }
            })
            .bind();

        UdpSender sender = UdpSender.newSender(true);
        try {
            assertNotNull(sender.broadcastAddress());
            assertNotNull(sender.refreshBroadcastAddress());
            assertNotNull(sender.broadcastAddress());
            sender.sendBroadcast(sentData, server.localAddress().getPort());
            assertTrue(readLatch.await(TIMEOUT_SECONDS, TimeUnit.SECONDS));
            assertTrue(received.contains(sentData));
            assertNull(failure.get());
        } finally {
            sender.close();
        }

        testNonBroadcastSenderExceptions(server.localAddress().getPort());
        server.close();
        server.await();
    }

    @Test
    public void testUdpSenderAfterClose() {
        UdpSender sender = UdpSender.newSender();
        sender.close();
        NetException exception = assertThrows(NetException.class, () ->
            sender.sendData(new byte[]{1}, new InetSocketAddress("127.0.0.1", 1))
        );
        assertTrue(exception.hasReason(NetException.Reason.IO));
    }

    @Test
    public void testUdpServerDoWork() throws Exception {
        List<Throwable> causes = new CopyOnWriteArrayList<>();
        UdpServer server = UdpServer.newBuilder()
            .handler(new UdpServerHandler() {
                @Override
                public void channelRead(
                    @Nonnull DatagramChannel channel, byte @Nonnull [] data, @Nonnull SocketAddress address
                ) {
                }

                @Override
                public void exceptionCaught(@Nullable DatagramChannel channel, @Nonnull Throwable cause) {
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
    public void testUdpServerCloseFromReceiveThread() throws Exception {
        AtomicReference<UdpServer> serverRef = new AtomicReference<>();
        CountDownLatch closeLatch = new CountDownLatch(1);
        CountDownLatch readLatch = new CountDownLatch(1);
        UdpServer server = UdpServer.newBuilder()
            .handler(new UdpServerHandler() {
                @Override
                public void channelRead(
                    @Nonnull DatagramChannel channel, byte @Nonnull [] data, @Nonnull SocketAddress address
                ) {
                    readLatch.countDown();
                    serverRef.get().close();
                    closeLatch.countDown();
                }

                @Override
                public void exceptionCaught(@Nullable DatagramChannel channel, @Nonnull Throwable cause) {
                }
            })
            .bind();
        serverRef.set(server);
        UdpSender sender = UdpSender.newSender();
        try {
            sender.sendString("close", new InetSocketAddress("127.0.0.1", server.localAddress().getPort()));
            assertTrue(readLatch.await(TIMEOUT_SECONDS, TimeUnit.SECONDS));
            assertTrue(closeLatch.await(TIMEOUT_SECONDS, TimeUnit.SECONDS));
            assertTrue(server.isClosed());
        } finally {
            sender.close();
            server.close();
        }
    }

    @Test
    public void testUdpServerAwaitInterrupted() throws Exception {
        UdpServer server = UdpServer.newBuilder().bind();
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
    public void testUdpServerCloseInterruptedWhenThreadEnded() throws Exception {
        UdpServer server = UdpServer.newBuilder()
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
    public void testUdpServerHandleReadWithoutPacket() throws Exception {
        AtomicInteger reads = new AtomicInteger();
        UdpServer server = UdpServer.newBuilder()
            .handler(new UdpServerHandler() {
                @Override
                public void channelRead(
                    @Nonnull DatagramChannel channel, byte @Nonnull [] data, @Nonnull SocketAddress address
                ) {
                    reads.incrementAndGet();
                }

                @Override
                public void exceptionCaught(@Nullable DatagramChannel channel, @Nonnull Throwable cause) {
                }
            })
            .bind();
        try {
            Method handleRead = server.getClass().getDeclaredMethod("handleRead", SelectionKey.class);
            handleRead.setAccessible(true);
            SelectionKey key = new ChannelSelectionKey(new NullReceiveChannel());
            assertDoesNotThrow(() -> handleRead.invoke(server, key));
            assertEquals(0, reads.get());
        } finally {
            server.close();
        }
    }

    @Test
    public void testUdpBroadcastInitializationFailure() throws Exception {
        Class<?> senderClass = Class.forName("space.sunqian.fj.net.udp.UdpSenderBack$BroadcastUdpSender");
        Method initializeBroadcast = senderClass.getDeclaredMethod("initializeBroadcast", DatagramChannel.class);
        initializeBroadcast.setAccessible(true);

        IOException optionFailure = new IOException("option");
        IOException closeFailure = new IOException("close");
        NullReceiveChannel closeFailing = new NullReceiveChannel(optionFailure, closeFailure);
        InvocationTargetException first = assertThrows(
            InvocationTargetException.class,
            () -> initializeBroadcast.invoke(null, closeFailing)
        );
        assertSame(optionFailure, first.getCause());
        assertEquals(1, first.getCause().getSuppressed().length);
        assertSame(closeFailure, first.getCause().getSuppressed()[0]);

        IOException onlyOptionFailure = new IOException("option");
        NullReceiveChannel closeSucceeding = new NullReceiveChannel(onlyOptionFailure, null);
        InvocationTargetException second = assertThrows(
            InvocationTargetException.class,
            () -> initializeBroadcast.invoke(null, closeSucceeding)
        );
        assertSame(onlyOptionFailure, second.getCause());
        assertEquals(0, second.getCause().getSuppressed().length);
    }

    @Test
    public void testUdpServerConstructorFailureCleansUp() {
        assertThrows(NetException.class, () ->
            UdpServer.newBuilder()
                .socketOption(StandardSocketOptions.IP_MULTICAST_IF, null)
                .bind()
        );
    }

    @Test
    public void testUdpServerCleanupAfterFailureHelper() throws Exception {
        Class<?> implClass = Class.forName("space.sunqian.fj.net.udp.UdpServerImpl");
        Method cleanup = implClass.getDeclaredMethod(
            "cleanupAfterFailure",
            DatagramChannel.class,
            NetSelector.class,
            Throwable.class
        );
        cleanup.setAccessible(true);
        Throwable noResourceFailure = new RuntimeException("none");
        assertDoesNotThrow(() -> cleanup.invoke(null, null, null, noResourceFailure));
        assertEquals(0, noResourceFailure.getSuppressed().length);

        IOException serverFailure = new IOException("server");
        Throwable failure = new RuntimeException("failure");
        cleanup.invoke(
            null,
            new NullReceiveChannel(null, serverFailure),
            new FailingNetSelector(),
            failure
        );
        assertEquals(2, failure.getSuppressed().length);
        assertTrue(failure.getSuppressed()[0] instanceof IllegalStateException);
        assertSame(serverFailure, failure.getSuppressed()[1]);
    }

    @Test
    public void testUdpServerFailureHelpers() throws Exception {
        Class<?> implClass = Class.forName("space.sunqian.fj.net.udp.UdpServerImpl");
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
    public void testUdpServerRunErrorCleansUp() throws Exception {
        for (boolean closeFails : new boolean[]{false, true}) {
            UdpServer server = UdpServer.newBuilder()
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
    public void testUdpServerCloseFailureCleanup() throws Exception {
        UdpServer server = UdpServer.newBuilder()
            .mainThreadFactory(r -> new Thread(() -> {
            }))
            .bind();
        ((DatagramChannel) getField(server, "server")).close();
        ((NetSelector) getField(server, "mainSelector")).close();
        IOException serverFailure = new IOException("server");
        setField(server, "server", new NullReceiveChannel(null, serverFailure));
        setField(server, "mainSelector", new FailingNetSelector());

        NetException exception = assertThrows(NetException.class, server::close);
        assertSame(serverFailure, exception.getCause());
        assertEquals(1, exception.getCause().getSuppressed().length);
        assertTrue(exception.getCause().getSuppressed()[0] instanceof IllegalStateException);
    }

    @Test
    public void testUdpServerCloseJoinInterrupted() throws Exception {
        UdpServer server = UdpServer.newBuilder()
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
    public void testUdpSenderConfigureBlockingFailure() throws Exception {
        Class<?> senderClass = Class.forName("space.sunqian.fj.net.udp.UdpSenderBack$AbstractUdpSender");
        Method configureBlocking = senderClass.getDeclaredMethod("configureBlocking", DatagramChannel.class);
        configureBlocking.setAccessible(true);

        IOException blockingFailure = new IOException("blocking");
        IOException closeFailure = new IOException("close");
        NullReceiveChannel failingClose = new NullReceiveChannel(null, closeFailure, blockingFailure);
        failingClose.configureBlocking(false);
        InvocationTargetException first = assertThrows(
            InvocationTargetException.class,
            () -> configureBlocking.invoke(null, failingClose)
        );
        assertSame(blockingFailure, first.getCause());
        assertEquals(1, first.getCause().getSuppressed().length);
        assertSame(closeFailure, first.getCause().getSuppressed()[0]);

        IOException onlyBlockingFailure = new IOException("blocking");
        NullReceiveChannel closeSucceeding = new NullReceiveChannel(null, null, onlyBlockingFailure);
        closeSucceeding.configureBlocking(false);
        InvocationTargetException second = assertThrows(
            InvocationTargetException.class,
            () -> configureBlocking.invoke(null, closeSucceeding)
        );
        assertSame(onlyBlockingFailure, second.getCause());
        assertEquals(0, second.getCause().getSuppressed().length);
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

    private void testNonBroadcastSenderExceptions(int port) {
        UdpSender sender = UdpSender.newSender();
        try {
            assertUnsupportedBroadcast(sender::broadcastAddress);
            assertUnsupportedBroadcast(sender::refreshBroadcastAddress);
            assertUnsupportedBroadcast(() -> sender.sendBroadcast(ByteBuffer.wrap(new byte[]{1}), port));
            assertUnsupportedBroadcast(() -> sender.sendBroadcast(new byte[]{1}, port));
            assertUnsupportedBroadcast(() -> sender.sendBroadcast("text", port));
            assertUnsupportedBroadcast(() -> sender.sendBroadcast("text", CharsKit.defaultCharset(), port));
        } finally {
            sender.close();
        }
    }

    private static void assertUnsupportedBroadcast(Executable executable) {
        NetException exception = assertThrows(NetException.class, executable);
        assertTrue(exception.hasReason(NetException.Reason.UNSUPPORTED_BROADCAST));
    }

    private static final class XException extends Exception {

        @SuppressWarnings("MissingSerialAnnotation")
        private static final long serialVersionUID = 1L;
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

    private static final class ChannelSelectionKey extends SelectionKey {

        private final DatagramChannel channel;

        private ChannelSelectionKey(DatagramChannel channel) {
            this.channel = channel;
        }

        @Override
        public DatagramChannel channel() {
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
            return SelectionKey.OP_READ;
        }

        @Override
        public SelectionKey interestOps(int ops) {
            return this;
        }

        @Override
        public int readyOps() {
            return SelectionKey.OP_READ;
        }
    }

    private static final class NullReceiveChannel extends DatagramChannel {

        private final IOException optionFailure;
        private final IOException closeFailure;
        private final IOException blockingFailure;

        private NullReceiveChannel() {
            this(null, null);
        }

        private NullReceiveChannel(IOException optionFailure, IOException closeFailure) {
            this(optionFailure, closeFailure, null);
        }

        private NullReceiveChannel(
            IOException optionFailure, IOException closeFailure, IOException blockingFailure
        ) {
            super(SelectorProvider.provider());
            this.optionFailure = optionFailure;
            this.closeFailure = closeFailure;
            this.blockingFailure = blockingFailure;
        }

        @Override
        protected void implCloseSelectableChannel() throws IOException {
            if (closeFailure != null) {
                throw closeFailure;
            }
        }

        @Override
        protected void implConfigureBlocking(boolean block) throws IOException {
            if (block && blockingFailure != null) {
                throw blockingFailure;
            }
        }

        @Override
        public DatagramChannel bind(SocketAddress local) {
            return this;
        }

        @Override
        public <T> DatagramChannel setOption(@Nonnull SocketOption<T> name, T value) throws IOException {
            if (optionFailure != null) {
                throw optionFailure;
            }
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
        public DatagramChannel connect(SocketAddress remote) {
            return this;
        }

        @Override
        public DatagramChannel disconnect() {
            return this;
        }

        @Override
        public boolean isConnected() {
            return false;
        }

        @Override
        public SocketAddress getRemoteAddress() {
            return null;
        }

        @Override
        public SocketAddress getLocalAddress() {
            return null;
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
        public SocketAddress receive(ByteBuffer dst) {
            return null;
        }

        @Override
        public int send(ByteBuffer src, SocketAddress target) {
            return 0;
        }

        @Override
        public DatagramSocket socket() {
            return null;
        }

        @Override
        public MembershipKey join(InetAddress group, java.net.NetworkInterface interf) {
            return null;
        }

        @Override
        public MembershipKey join(
            InetAddress group, java.net.NetworkInterface interf, InetAddress source
        ) {
            return null;
        }
    }
}
