package tests.core.net;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import space.sunqian.annotation.Nonnull;
import space.sunqian.fj.base.bytes.BytesBuilder;
import space.sunqian.fj.base.chars.CharsKit;
import space.sunqian.fj.io.ByteIO;
import space.sunqian.fj.io.IORuntimeException;
import space.sunqian.fj.net.AbstractSelectorChannelContext;
import space.sunqian.fj.net.NetException;
import space.sunqian.fj.net.NetSelector;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.ByteChannel;
import java.nio.channels.ClosedChannelException;
import java.nio.channels.SelectableChannel;
import java.nio.channels.SelectionKey;
import java.nio.channels.Selector;
import java.nio.channels.ServerSocketChannel;
import java.nio.channels.SocketChannel;
import java.nio.channels.spi.SelectorProvider;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class AbstractSelectorChannelContextTest {

    @Test
    public void testAbstractChannelFlushPartialWrites() {
        byte[] data = "hello".getBytes(CharsKit.defaultCharset());
        BytesBuilder writer = new BytesBuilder();
        boolean[] closed = new boolean[1];
        ByteChannel partial = new ByteChannel() {

            @Override
            public int read(ByteBuffer dst) {
                return -1;
            }

            @Override
            public int write(ByteBuffer src) throws IOException {
                if (closed[0]) {
                    throw new ClosedChannelException();
                }
                int len = Math.min(1, src.remaining());
                byte[] bytes = new byte[len];
                src.get(bytes);
                writer.append(bytes);
                return len;
            }

            @Override
            public boolean isOpen() {
                return !closed[0];
            }

            @Override
            public void close() {
                closed[0] = true;
            }
        };
        ByteIO byteIO = ByteIO.defaultIO();
        NetSelector selector = new TestNetSelector();
        try {
            AbstractSelectorChannelContext<ByteChannel> ctx =
                new AbstractSelectorChannelContext<ByteChannel>(partial) {

                    @Override
                    protected @Nonnull ByteIO byteIO() {
                        return byteIO;
                    }

                    @Override
                    protected @Nonnull NetSelector selector() {
                        return selector;
                    }
                };
            ctx.writeBytes(data);
            assertEquals(1, writer.length());
            while (writer.length() < data.length) {
                ctx.flushWrites();
            }
            assertArrayEquals(data, writer.toByteArray());
            ctx.close();
        } finally {
            selector.close();
        }
    }

    @Test
    public void testAbstractChannelCloseFailureSuppressesCancelFailure() {
        ByteIO byteIO = ByteIO.defaultIO();
        SelectableChannel channel = new FailingSelectableChannel();
        NetSelector selector = new FailingCancelSelector();
        try {
            AbstractSelectorChannelContext<ByteChannel> ctx =
                new AbstractSelectorChannelContext<ByteChannel>((ByteChannel) channel) {

                    @Override
                    protected @Nonnull ByteIO byteIO() {
                        return byteIO;
                    }

                    @Override
                    protected @Nonnull NetSelector selector() {
                        return selector;
                    }
                };
            NetException thrown = assertThrows(NetException.class, ctx::close);
            assertTrue(thrown.getCause().getSuppressed()[0] instanceof IllegalStateException);
        } finally {
            selector.close();
        }
    }

    @Test
    public void testAbstractChannelCloseSelectorCancelFailure() throws Exception {
        ByteIO byteIO = ByteIO.defaultIO();
        SocketChannel channel = SocketChannel.open();
        NetSelector selector = new FailingCancelSelector();
        try {
            AbstractSelectorChannelContext<ByteChannel> ctx = new AbstractSelectorChannelContext<ByteChannel>(channel) {

                @Override
                protected @Nonnull ByteIO byteIO() {
                    return byteIO;
                }

                @Override
                protected @Nonnull NetSelector selector() {
                    return selector;
                }
            };
            NetException thrown = assertThrows(NetException.class, ctx::close);
            assertTrue(thrown.getCause() instanceof IllegalStateException);
            assertFalse(channel.isOpen());
        } finally {
            selector.close();
        }
    }

    @Test
    public void testAbstractChannelCloseRethrowsNetException() throws Exception {
        NetException failure = new NetException(NetException.Reason.IO, "cancel");
        ByteIO byteIO = ByteIO.defaultIO();
        SocketChannel channel = SocketChannel.open();
        NetSelector selector = new FailingCancelSelector(failure);
        try {
            AbstractSelectorChannelContext<ByteChannel> ctx =
                new AbstractSelectorChannelContext<ByteChannel>(channel) {

                    @Override
                    protected @Nonnull ByteIO byteIO() {
                        return byteIO;
                    }

                    @Override
                    protected @Nonnull NetSelector selector() {
                        return selector;
                    }
                };
            NetException thrown = assertThrows(NetException.class, ctx::close);
            assertSame(failure, thrown);
            assertFalse(channel.isOpen());
        } finally {
            selector.close();
        }
    }

    @Test
    public void testAbstractChannelCloseWrapsIoRuntimeExceptionWithoutCause() {
        ByteIO byteIO = ByteIO.defaultIO();
        NetSelector selector = new TestNetSelector();
        try {
            AbstractSelectorChannelContext<ByteChannel> ctx =
                new AbstractSelectorChannelContext<ByteChannel>(new ByteChannel() {

                    @Override
                    public int read(ByteBuffer dst) {
                        return -1;
                    }

                    @Override
                    public int write(ByteBuffer src) {
                        return src.remaining();
                    }

                    @Override
                    public boolean isOpen() {
                        return true;
                    }

                    @Override
                    public void close() {
                    }
                }) {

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
                        throw new IORuntimeException("close");
                    }
                };
            NetException thrown = assertThrows(NetException.class, ctx::close);
            assertTrue(thrown.getCause() instanceof IORuntimeException);
        } finally {
            selector.close();
        }
    }

    @Test
    public void testPartialWriteWithSelectorAndPlainChannel() {
        byte[] data = "hello".getBytes(CharsKit.defaultCharset());
        BytesBuilder writer = new BytesBuilder();
        ByteChannel partial = new ByteChannel() {

            @Override
            public int read(ByteBuffer dst) {
                return -1;
            }

            @Override
            public int write(ByteBuffer src) {
                int len = Math.min(1, src.remaining());
                byte[] bytes = new byte[len];
                src.get(bytes);
                writer.append(bytes);
                return len;
            }

            @Override
            public boolean isOpen() {
                return true;
            }

            @Override
            public void close() {
            }
        };
        ByteIO byteIO = ByteIO.defaultIO();
        NetSelector selector = new TestNetSelector();
        try {
            AbstractSelectorChannelContext<ByteChannel> ctx = new AbstractSelectorChannelContext<ByteChannel>(partial) {

                @Override
                protected @Nonnull ByteIO byteIO() {
                    return byteIO;
                }

                @Override
                protected @Nonnull NetSelector selector() {
                    return selector;
                }
            };
            ctx.writeBytes(data);
            while (writer.length() < data.length) {
                ctx.flushWrites();
            }
            assertArrayEquals(data, writer.toByteArray());
            ctx.close();
        } finally {
            selector.close();
        }
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    public void testWriteWithSelector(boolean preRegistered) throws Exception {
        ByteIO byteIO = ByteIO.defaultIO();
        SocketChannel[] pair = openSocketPair();
        SocketChannel sink = pair[0];
        try {
            sink.configureBlocking(false);
            NetSelector selector = new TestNetSelector();
            try {
                Object marker = new Object();
                SelectionKey existing = preRegistered
                    ? sink.register(selector.selector(), SelectionKey.OP_READ, marker)
                    : null;
                AbstractSelectorChannelContext<ByteChannel> ctx =
                    new AbstractSelectorChannelContext<ByteChannel>(new ZeroWriteSocketChannel(sink)) {

                        @Override
                        protected @Nonnull ByteIO byteIO() {
                            return byteIO;
                        }

                        @Override
                        protected @Nonnull NetSelector selector() {
                            return selector;
                        }
                    };
                if (!preRegistered) {
                    ctx.writeBytes(new byte[]{1});
                }
                ctx.writeBytes(new byte[]{2});
                SelectionKey key = sink.keyFor(selector.selector());
                assertNotNull(key);
                assertTrue(key.isValid());
                assertEquals(SelectionKey.OP_READ | SelectionKey.OP_WRITE, key.interestOps());
                if (preRegistered) {
                    assertSame(existing, key);
                    assertSame(marker, key.attachment());
                }
                ctx.close();
            } finally {
                selector.close();
            }
        } finally {
            pair[0].close();
            pair[1].close();
        }
    }

    @Test
    public void testUnregisterWriteWithInvalidKey() throws Exception {
        ByteIO byteIO = ByteIO.defaultIO();
        SocketChannel[] pair = openSocketPair();
        SocketChannel sink = pair[0];
        try {
            sink.configureBlocking(false);
            NetSelector selector = new TestNetSelector();
            try {
                sink.register(selector.selector(), SelectionKey.OP_READ, new Object());
                AbstractSelectorChannelContext<SocketChannel> ctx =
                    new AbstractSelectorChannelContext<SocketChannel>(sink) {

                    @Override
                    protected @Nonnull ByteIO byteIO() {
                        return byteIO;
                    }

                    @Override
                    protected @Nonnull NetSelector selector() {
                        return selector;
                    }
                };
                sink.close();
                ctx.flushWrites();
            } finally {
                selector.close();
            }
        } finally {
            pair[0].close();
            pair[1].close();
        }
    }

    @Test
    public void testUnregisterWriteWithValidKey() throws Exception {
        ByteIO byteIO = ByteIO.defaultIO();
        SocketChannel[] pair = openSocketPair();
        SocketChannel sink = pair[0];
        try {
            sink.configureBlocking(false);
            NetSelector selector = new TestNetSelector();
            try {
                SelectionKey key = sink.register(selector.selector(), SelectionKey.OP_READ, new Object());
                key.interestOps(SelectionKey.OP_READ | SelectionKey.OP_WRITE);
                AbstractSelectorChannelContext<SocketChannel> ctx =
                    new AbstractSelectorChannelContext<SocketChannel>(sink) {

                    @Override
                    protected @Nonnull ByteIO byteIO() {
                        return byteIO;
                    }

                    @Override
                    protected @Nonnull NetSelector selector() {
                        return selector;
                    }
                };
                ctx.flushWrites();
                assertEquals(SelectionKey.OP_READ, key.interestOps());
                ctx.close();
            } finally {
                selector.close();
            }
        } finally {
            pair[0].close();
            pair[1].close();
        }
    }
    @Test
    public void testFlushWritesFailure() {
        ByteIO byteIO = ByteIO.defaultIO();
        NetSelector selector = new TestNetSelector();
        IOException failure = new IOException("write");
        try {
            AbstractSelectorChannelContext<ByteChannel> ctx =
                new AbstractSelectorChannelContext<ByteChannel>(new ByteChannel() {

                    @Override
                    public int read(ByteBuffer dst) {
                        return -1;
                    }

                    @Override
                    public int write(ByteBuffer src) throws IOException {
                        throw failure;
                    }

                    @Override
                    public boolean isOpen() {
                        return true;
                    }

                    @Override
                    public void close() {
                    }
                }) {

                    @Override
                    protected @Nonnull ByteIO byteIO() {
                        return byteIO;
                    }

                    @Override
                    protected @Nonnull NetSelector selector() {
                        return selector;
                    }
                };
            IORuntimeException thrown = assertThrows(
                IORuntimeException.class,
                () -> ctx.writeBytes(new byte[]{1})
            );
            assertSame(failure, thrown.getCause());
        } finally {
            selector.close();
        }
    }

    @Test
    public void testUnregisterWriteWithCanceledKey() throws Exception {
        ByteIO byteIO = ByteIO.defaultIO();
        SocketChannel[] pair = openSocketPair();
        SocketChannel sink = pair[0];
        try {
            sink.configureBlocking(false);
            NetSelector selector = new TestNetSelector();
            try {
                SelectionKey key = sink.register(selector.selector(), SelectionKey.OP_READ, new Object());
                key.cancel();
                AbstractSelectorChannelContext<SocketChannel> ctx =
                    new AbstractSelectorChannelContext<SocketChannel>(sink) {

                        @Override
                        protected @Nonnull ByteIO byteIO() {
                            return byteIO;
                        }

                        @Override
                        protected @Nonnull NetSelector selector() {
                            return selector;
                        }
                    };
                ctx.flushWrites();
                assertFalse(key.isValid());
            } finally {
                selector.close();
            }
        } finally {
            pair[0].close();
            pair[1].close();
        }
    }

    @Test
    public void testUnregisterWriteWithNonValidKey() {
        testUnregisterWriteWithKey(new NonValidKeyChannel());
    }

    @Test
    public void testUnregisterWriteWithoutKey() {
        testUnregisterWriteWithKey(new NonValidKeyChannel(false));
    }

    private static void testUnregisterWriteWithKey(SelectableChannel channel) {
        ByteIO byteIO = ByteIO.defaultIO();
        NetSelector selector = new TestNetSelector();
        try {
            AbstractSelectorChannelContext<ByteChannel> ctx =
                new AbstractSelectorChannelContext<ByteChannel>((ByteChannel) channel) {

                    @Override
                    protected @Nonnull ByteIO byteIO() {
                        return byteIO;
                    }

                    @Override
                    protected @Nonnull NetSelector selector() {
                        return selector;
                    }
                };
            ctx.flushWrites();
        } finally {
            selector.close();
        }
    }

    @Test
    public void testWriteStringAndWriteBuffer() {
        byte[] data = "hello".getBytes(CharsKit.defaultCharset());
        BytesBuilder writer = new BytesBuilder();
        ByteChannel channel = new ByteChannel() {

            @Override
            public int read(ByteBuffer dst) {
                return -1;
            }

            @Override
            public int write(ByteBuffer src) {
                int len = src.remaining();
                byte[] bytes = new byte[len];
                src.get(bytes);
                writer.append(bytes);
                return len;
            }

            @Override
            public boolean isOpen() {
                return true;
            }

            @Override
            public void close() {
            }
        };
        ByteIO byteIO = ByteIO.defaultIO();
        NetSelector selector = new TestNetSelector();
        try {
            AbstractSelectorChannelContext<ByteChannel> ctx =
                new AbstractSelectorChannelContext<ByteChannel>(channel) {

                    @Override
                    protected @Nonnull ByteIO byteIO() {
                        return byteIO;
                    }

                    @Override
                    protected @Nonnull NetSelector selector() {
                        return selector;
                    }
                };
            ctx.writeString("abc");
            ByteBuffer buffer = ByteBuffer.wrap(data, 1, 4);
            ctx.writeBuffer(buffer);
            assertArrayEquals("abcello".getBytes(CharsKit.defaultCharset()), writer.toByteArray());
            assertEquals(buffer.limit(), buffer.position());
            ctx.writeString("def", CharsKit.defaultCharset());
            assertEquals("abcello" + "def", writer.toString());
            ctx.close();
        } finally {
            selector.close();
        }
    }

    @Test
    public void testWriteAfterClose() {
        ByteIO byteIO = ByteIO.defaultIO();
        NetSelector selector = new TestNetSelector();
        try {
            AbstractSelectorChannelContext<ByteChannel> ctx =
                new AbstractSelectorChannelContext<ByteChannel>(new ByteChannel() {

                    @Override
                    public int read(ByteBuffer dst) {
                        return -1;
                    }

                    @Override
                    public int write(ByteBuffer src) {
                        return src.remaining();
                    }

                    @Override
                    public boolean isOpen() {
                        return true;
                    }

                    @Override
                    public void close() {
                    }
                }) {

                    @Override
                    protected @Nonnull ByteIO byteIO() {
                        return byteIO;
                    }

                    @Override
                    protected @Nonnull NetSelector selector() {
                        return selector;
                    }
                };
            ctx.close();
            IORuntimeException thrown = assertThrows(
                IORuntimeException.class,
                () -> ctx.writeBytes(new byte[]{1})
            );
            assertEquals("Context closed.", thrown.getMessage());
        } finally {
            selector.close();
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
    private static final class ZeroWriteSocketChannel extends SelectableChannel
        implements ByteChannel {

        private final @Nonnull SocketChannel delegate;

        private ZeroWriteSocketChannel(@Nonnull SocketChannel delegate) {
            this.delegate = delegate;
        }

        @Override
        protected void implCloseChannel() throws IOException {
            delegate.close();
        }

        @Override
        public int read(ByteBuffer dst) throws IOException {
            return delegate.read(dst);
        }

        @Override
        public int write(ByteBuffer src) {
            return 0;
        }

        @Override
        public SelectorProvider provider() {
            return delegate.provider();
        }

        @Override
        public Object blockingLock() {
            return delegate.blockingLock();
        }

        @Override
        public SelectableChannel configureBlocking(boolean block) throws IOException {
            delegate.configureBlocking(block);
            return this;
        }

        @Override
        public SelectionKey register(Selector sel, int ops, Object att) throws ClosedChannelException {
            return delegate.register(sel, ops, att);
        }

        @Override
        public boolean isRegistered() {
            return delegate.isRegistered();
        }

        @Override
        public SelectionKey keyFor(Selector sel) {
            return delegate.keyFor(sel);
        }

        @Override
        public boolean isBlocking() {
            return delegate.isBlocking();
        }

        @Override
        public int validOps() {
            return delegate.validOps();
        }
    }

    private static final class NonValidKeyChannel extends SelectableChannel
        implements ByteChannel {

        private final boolean returnKey;

        private NonValidKeyChannel() {
            this(true);
        }

        private NonValidKeyChannel(boolean returnKey) {
            this.returnKey = returnKey;
        }

        private static final SelectionKey KEY = new SelectionKey() {

            @Override
            public SelectableChannel channel() {
                return null;
            }

            @Override
            public Selector selector() {
                return null;
            }

            @Override
            public boolean isValid() {
                return false;
            }

            @Override
            public void cancel() {
            }

            @Override
            public int interestOps() {
                return 0;
            }

            @Override
            public SelectionKey interestOps(int ops) {
                return this;
            }

            @Override
            public int readyOps() {
                return 0;
            }
        };

        @Override
        protected void implCloseChannel() {
        }

        @Override
        public int read(ByteBuffer dst) {
            return -1;
        }

        @Override
        public int write(ByteBuffer src) {
            return src.remaining();
        }

        @Override
        public Object blockingLock() {
            return this;
        }

        @Override
        public SelectableChannel configureBlocking(boolean block) {
            return this;
        }

        @Override
        public SelectionKey register(Selector sel, int ops, Object att) {
            return KEY;
        }

        @Override
        public SelectorProvider provider() {
            return SelectorProvider.provider();
        }

        @Override
        public boolean isRegistered() {
            return true;
        }

        @Override
        public SelectionKey keyFor(Selector sel) {
            return returnKey ? KEY : null;
        }

        @Override
        public boolean isBlocking() {
            return false;
        }

        @Override
        public int validOps() {
            return 0;
        }
    }

    private static final class FailingSelectableChannel extends SelectableChannel
        implements ByteChannel {

        @Override
        protected void implCloseChannel() throws IOException {
            throw new IOException("close");
        }

        @Override
        public int read(ByteBuffer dst) {
            return -1;
        }

        @Override
        public int write(ByteBuffer src) {
            return 0;
        }

        @Override
        public Object blockingLock() {
            return this;
        }

        @Override
        public SelectableChannel configureBlocking(boolean block) {
            return this;
        }

        @Override
        public SelectionKey register(Selector sel, int ops, Object att) {
            return null;
        }

        @Override
        public SelectorProvider provider() {
            return SelectorProvider.provider();
        }

        @Override
        public boolean isRegistered() {
            return false;
        }

        @Override
        public SelectionKey keyFor(Selector sel) {
            return null;
        }

        @Override
        public boolean isBlocking() {
            return true;
        }

        @Override
        public int validOps() {
            return 0;
        }
    }

    private static class TestNetSelector implements NetSelector {

        private final @Nonnull Selector selector;

        private TestNetSelector() {
            try {
                selector = Selector.open();
            } catch (IOException e) {
                throw new IORuntimeException(e);
            }
        }

        @Override
        public @Nonnull Selector selector() {
            return selector;
        }

        @Override
        public int select(long timeout) {
            try {
                return selector.select(timeout);
            } catch (IOException e) {
                throw new IORuntimeException(e);
            }
        }

        @Override
        public @Nonnull Set<SelectionKey> selectedKeys() {
            return selector.selectedKeys();
        }

        @Override
        public @Nonnull Set<SelectionKey> keys() {
            return selector.keys();
        }

        @Override
        public void wakeup() {
            selector.wakeup();
        }

        @Override
        public void close() {
            try {
                selector.close();
            } catch (IOException e) {
                throw new IORuntimeException(e);
            }
        }

        @Override
        public void cancel(@Nonnull SelectableChannel channel) {
            SelectionKey key = channel.keyFor(selector);
            if (key != null) {
                key.cancel();
            }
        }

        @Override
        public void rebuildSelector() {
        }
    }

    private static final class FailingCancelSelector extends TestNetSelector {

        private final @Nonnull RuntimeException failure;

        private FailingCancelSelector() {
            this(new IllegalStateException("cancel"));
        }

        private FailingCancelSelector(@Nonnull RuntimeException failure) {
            this.failure = failure;
        }

        @Override
        public void cancel(@Nonnull SelectableChannel channel) {
            throw failure;
        }
    }

}
