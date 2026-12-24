package tests.core.net;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import space.sunqian.fj.net.NetException;
import space.sunqian.fj.net.NetKit;
import space.sunqian.fj.net.NetSelector;
import space.sunqian.fj.net.SelectorLoop;

import java.io.IOException;
import java.io.InterruptedIOException;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.SelectionKey;
import java.nio.channels.Selector;
import java.nio.channels.ServerSocketChannel;
import java.nio.channels.SocketChannel;
import java.nio.channels.spi.SelectorProvider;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Timeout(20)
public class NetTest {

    @Test
    public void testBroadcastAddress() throws Exception {
        List<InetAddress> addresses = NetKit.allBroadcastAddresses();
        assertNotNull(addresses);
        assertNotNull(NetKit.getBroadcastAddress());
        assertNotNull(NetKit.INET_ADDR_255_255_255_255);
        assertNotNull(NetKit.INET_ADDR_0_0_0_0);
        assertThrows(UnsupportedOperationException.class, () -> addresses.add(null));
    }

    @ParameterizedTest
    @MethodSource("exceptionCauses")
    public void testNetExceptionReasonFromCause(Throwable cause, NetException.Reason expectedReason) {
        NetException exception = new NetException(cause);
        assertEquals(expectedReason, exception.reason());
        assertSame(cause, exception.getCause());
        NetException withMessage = new NetException("message", cause);
        assertEquals(expectedReason, withMessage.reason());
        assertEquals("message", withMessage.getMessage());
        assertSame(cause, withMessage.getCause());
    }

    @Test
    public void testNetExceptionConstructors() {
        NetException empty = new NetException();
        assertEquals(NetException.Reason.OTHER, empty.reason());
        assertEquals(NetException.Reason.OTHER, new NetException("message").reason());
        assertEquals("message", new NetException("message").getMessage());

        NetException explicit = new NetException(NetException.Reason.IO);
        assertEquals(NetException.Reason.IO, explicit.reason());
        assertTrue(explicit.hasReason(NetException.Reason.IO));
        assertFalse(explicit.hasReason(NetException.Reason.INVALID_TIMEOUT));

        RuntimeException cause = new RuntimeException("cause");
        NetException withReasonAndCause = new NetException(NetException.Reason.OTHER, cause);
        assertSame(cause, withReasonAndCause.getCause());
        assertEquals(NetException.Reason.OTHER, withReasonAndCause.reason());

        NetException withReasonAndMessage = new NetException(NetException.Reason.INVALID_TIMEOUT, "timeout");
        assertEquals("timeout", withReasonAndMessage.getMessage());
        assertEquals(NetException.Reason.INVALID_TIMEOUT, withReasonAndMessage.reason());
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1})
    public void testNetSelectorOpenRejectsNonPositiveThreshold(int threshold) {
        NetException exception = assertThrows(NetException.class, () -> NetSelector.open(threshold));
        assertTrue(exception.hasReason(NetException.Reason.INVALID_ARGUMENT));
    }

    @Test
    public void testNetSelectorRebuildFailurePreservesOldSelector() throws Exception {
        NetSelector selector = NetSelector.open(512);
        Field field = selector.getClass().getDeclaredField("selector");
        field.setAccessible(true);
        Selector original = (Selector) field.get(selector);
        original.close();
        IOException failure = new IOException("old");
        FakeSelector fake = new FakeSelector(failure);
        field.set(selector, fake);

        NetException thrown = assertThrows(NetException.class, selector::rebuildSelector);
        assertSame(failure, thrown.getCause());
        assertSame(fake, selector.selector());
    }

    @Test
    public void testNetSelectorRebuildErrorPreservesOldSelector() throws Exception {
        NetSelector selector = NetSelector.open(512);
        Field field = selector.getClass().getDeclaredField("selector");
        field.setAccessible(true);
        Selector original = (Selector) field.get(selector);
        original.close();
        AssertionError error = new AssertionError("old");
        FakeSelector fake = new FakeSelector(error);
        field.set(selector, fake);

        AssertionError thrown = assertThrows(AssertionError.class, selector::rebuildSelector);
        assertSame(error, thrown);
        assertSame(fake, selector.selector());
    }

    @Test
    public void testNetSelectorCloseAfterFailureSuppressesCloseError() throws Exception {
        Method method = Class.forName("space.sunqian.fj.net.NetSelectorBack$NetSelectorImpl").getDeclaredMethod(
            "closeSelectorQuietly",
            Selector.class,
            Throwable.class
        );
        method.setAccessible(true);
        IOException closeFailure = new IOException("close");
        IOException mainFailure = new IOException("main");
        method.invoke(null, new FakeSelector(closeFailure), mainFailure);
        assertEquals(1, mainFailure.getSuppressed().length);
        assertSame(closeFailure, mainFailure.getSuppressed()[0]);
    }

    @Test
    public void testNetSelectorBasicOperations() throws Exception {
        NetSelector selector = NetSelector.open();
        try {
            assertNotNull(selector.selector());
            assertEquals(0, selector.keys().size());
            assertEquals(0, selector.selectedKeys().size());

            SocketChannel unregistered = SocketChannel.open();
            try {
                selector.cancel(unregistered);
            } finally {
                unregistered.close();
            }

            SocketChannel channel = SocketChannel.open();
            try {
                channel.configureBlocking(false);
                SelectionKey key = channel.register(selector.selector(), SelectionKey.OP_READ);
                assertEquals(1, selector.keys().size());
                assertSame(channel, selector.keys().iterator().next().channel());
                selector.cancel(channel);
                assertFalse(key.isValid());
                assertEquals(0, selector.select(1));
                assertEquals(0, selector.keys().size());
            } finally {
                channel.close();
            }
        } finally {
            selector.close();
        }
    }

    @Test
    public void testNetSelectorNegativeTimeout() throws Exception {
        NetSelector selector = NetSelector.open();
        try {
            NetException exception = assertThrows(NetException.class, () -> selector.select(-1));
            assertTrue(exception.hasReason(NetException.Reason.INVALID_TIMEOUT));
        } finally {
            selector.close();
        }
    }

    @Test
    public void testNetSelectorSelectsReadyKey() throws Exception {
        NetSelector selector = NetSelector.open();
        SocketChannel[] pair = openSocketPair();
        try {
            pair[0].configureBlocking(false);
            SelectionKey key = pair[0].register(selector.selector(), SelectionKey.OP_READ);
            assertEquals(0, selector.select(1));
            pair[1].write(ByteBuffer.wrap(new byte[]{1}));
            assertEquals(1, selector.select(1000));
            assertTrue(selector.selectedKeys().contains(key));
            selector.selectedKeys().clear();
        } finally {
            close(pair);
            selector.close();
        }
    }

    @Test
    public void testNetSelectorRebuildsOnEmptySelectThreshold() throws Exception {
        NetSelector selector = NetSelector.open(2);
        SocketChannel first = SocketChannel.open();
        SocketChannel second = SocketChannel.open();
        try {
            first.configureBlocking(false);
            second.configureBlocking(false);
            Selector original = selector.selector();
            Object attachment = new Object();
            first.register(original, SelectionKey.OP_READ, attachment);
            second.register(original, SelectionKey.OP_READ);
            selector.cancel(second);

            selector.select(1);
            assertSame(original, selector.selector());
            assertEquals(0, selector.select(1));
            Selector rebuilt = selector.selector();
            assertNotSame(original, rebuilt);
            assertEquals(1, rebuilt.keys().size());
            SelectionKey key = rebuilt.keys().iterator().next();
            assertSame(first, key.channel());
            assertSame(attachment, key.attachment());
            assertEquals(SelectionKey.OP_READ, key.interestOps());
        } finally {
            first.close();
            second.close();
            selector.close();
        }
    }

    @Test
    public void testNetSelectorExplicitRebuild() throws Exception {
        NetSelector selector = NetSelector.open(512);
        SocketChannel first = SocketChannel.open();
        SocketChannel second = SocketChannel.open();
        try {
            first.configureBlocking(false);
            second.configureBlocking(false);
            Selector original = selector.selector();
            Object attachment = new Object();
            first.register(original, SelectionKey.OP_READ, attachment);
            second.register(original, SelectionKey.OP_READ);
            selector.cancel(second);

            selector.rebuildSelector();
            Selector rebuilt = selector.selector();
            assertNotSame(original, rebuilt);
            assertEquals(1, rebuilt.keys().size());
            SelectionKey key = rebuilt.keys().iterator().next();
            assertSame(first, key.channel());
            assertSame(attachment, key.attachment());
            assertEquals(SelectionKey.OP_READ, key.interestOps());
        } finally {
            first.close();
            second.close();
            selector.close();
        }
    }

    @Test
    public void testNetSelectorWakeup() throws Exception {
        NetSelector selector = NetSelector.open();
        ExecutorService executor = Executors.newSingleThreadExecutor();
        try {
            Future<Integer> future = executor.submit(() -> selector.select(30_000));
            selector.wakeup();
            assertEquals(0, future.get(2, TimeUnit.SECONDS));
        } finally {
            executor.shutdownNow();
            selector.close();
        }
    }

    @Test
    public void testNetSelectorClosed() throws Exception {
        NetSelector selector = NetSelector.open();
        selector.close();
        selector.close();
        assertThrows(NetException.class, () -> selector.select(1));
    }

    @Test
    public void testSelectorLoopDispatch() throws Exception {
        NetSelector selector = NetSelector.open();
        SocketChannel[] pair = openSocketPair();
        try {
            pair[0].configureBlocking(false);
            SelectionKey key = pair[0].register(selector.selector(), SelectionKey.OP_READ);
            pair[1].write(ByteBuffer.wrap(new byte[]{1}));
            AtomicReference<SelectionKey> handled = new AtomicReference<>();
            SelectorLoop.dispatch(selector, handled::set);
            assertSame(key, handled.get());
            assertTrue(selector.selectedKeys().isEmpty());

            pair[1].write(ByteBuffer.wrap(new byte[]{2}));
            IOException failure = new IOException("failure");
            IOException thrown = assertThrows(
                IOException.class,
                () -> SelectorLoop.dispatch(selector, ignored -> {
                    throw failure;
                })
            );
            assertSame(failure, thrown);
            assertTrue(selector.selectedKeys().isEmpty());
        } finally {
            close(pair);
            selector.close();
        }
    }

    private static Stream<Arguments> exceptionCauses() {
        return Stream.of(
            Arguments.of(new NetException(NetException.Reason.IO), NetException.Reason.IO),
            Arguments.of(new InterruptedException(), NetException.Reason.INTERRUPTED),
            Arguments.of(new InterruptedIOException(), NetException.Reason.INTERRUPTED),
            Arguments.of(new IllegalArgumentException(), NetException.Reason.INVALID_ARGUMENT),
            Arguments.of(new IOException(), NetException.Reason.IO),
            Arguments.of(new RuntimeException(), NetException.Reason.OTHER),
            Arguments.of(null, NetException.Reason.OTHER)
        );
    }

    private static final class FakeSelector extends Selector {

        private final Throwable closeFailure;

        private FakeSelector(Throwable closeFailure) {
            this.closeFailure = closeFailure;
        }

        @Override
        public boolean isOpen() {
            return true;
        }

        @Override
        public SelectorProvider provider() {
            return SelectorProvider.provider();
        }

        @Override
        public Set<SelectionKey> keys() {
            return Collections.emptySet();
        }

        @Override
        public Set<SelectionKey> selectedKeys() {
            return Collections.emptySet();
        }

        @Override
        public int selectNow() {
            return 0;
        }

        @Override
        public int select(long timeout) {
            return 0;
        }

        @Override
        public int select() {
            return 0;
        }

        @Override
        public Selector wakeup() {
            return this;
        }

        @Override
        public void close() throws IOException {
            if (closeFailure instanceof IOException) {
                throw (IOException) closeFailure;
            }
            if (closeFailure instanceof RuntimeException) {
                throw (RuntimeException) closeFailure;
            }
            if (closeFailure instanceof Error) {
                throw (Error) closeFailure;
            }
        }
    }

    private static SocketChannel[] openSocketPair() throws IOException {
        ServerSocketChannel server = ServerSocketChannel.open();
        try {
            server.bind(new InetSocketAddress("127.0.0.1", 0));
            SocketChannel client = SocketChannel.open(server.getLocalAddress());
            SocketChannel peer = server.accept();
            return new SocketChannel[]{client, peer};
        } finally {
            server.close();
        }
    }

    private static void close(SocketChannel[] channels) throws IOException {
        for (SocketChannel channel : channels) {
            channel.close();
        }
    }
}
