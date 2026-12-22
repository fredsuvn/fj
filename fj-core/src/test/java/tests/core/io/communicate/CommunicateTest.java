package tests.core.io.communicate;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import space.sunqian.annotation.Nonnull;
import space.sunqian.fj.base.bytes.BytesBuilder;
import space.sunqian.fj.base.chars.CharsKit;
import space.sunqian.fj.io.BufferKit;
import space.sunqian.fj.io.ByteIO;
import space.sunqian.fj.io.IOKit;
import space.sunqian.fj.io.IORuntimeException;
import space.sunqian.fj.io.communicate.AbstractChannelContext;
import space.sunqian.fj.io.communicate.ChannelContext;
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
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class CommunicateTest {

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    public void testAvailableString(boolean abstractImpl) {
        byte[] data = "hello world".getBytes(CharsKit.defaultCharset());
        ChannelContext<ByteChannel> ctx = context(new TestByteChannel(data), abstractImpl);
        assertEquals("hello world", ctx.availableString());
        assertNull(ctx.availableString(CharsKit.defaultCharset()));
        assertNull(ctx.availableString());
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    public void testAvailableBytes(boolean abstractImpl) {
        byte[] data = "hello world".getBytes(CharsKit.defaultCharset());
        ChannelContext<ByteChannel> ctx = context(new TestByteChannel(data), abstractImpl);
        assertArrayEquals(data, ctx.availableBytes());
        assertNull(ctx.availableBytes());
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    public void testAvailableAfterClose(boolean abstractImpl) {
        byte[] data = "hello world".getBytes(CharsKit.defaultCharset());
        ChannelContext<ByteChannel> ctx = context(new TestByteChannel(data), abstractImpl);
        ctx.close();
        assertNull(ctx.availableBytes());
        assertNull(ctx.availableString());
        assertNull(ctx.availableString(CharsKit.defaultCharset()));
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    public void testWriteString(boolean abstractImpl) {
        BytesBuilder writer = new BytesBuilder();
        ChannelContext<ByteChannel> ctx = context(new TestByteChannel(null, writer), abstractImpl);
        ctx.writeString("hello world");
        assertEquals("hello world", writer.toString());
        writer.reset();
        ctx.writeString("hello world", CharsKit.defaultCharset());
        assertEquals("hello world", writer.toString());
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    public void testWriteBytes(boolean abstractImpl) {
        byte[] data = "hello world".getBytes(CharsKit.defaultCharset());
        BytesBuilder writer = new BytesBuilder();
        ChannelContext<ByteChannel> ctx = context(new TestByteChannel(null, writer), abstractImpl);
        ctx.writeBytes(data);
        assertEquals("hello world", writer.toString());
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    public void testWriteBuffer(boolean abstractImpl) {
        byte[] data = "hello world".getBytes(CharsKit.defaultCharset());
        BytesBuilder writer = new BytesBuilder();
        ChannelContext<ByteChannel> ctx = context(new TestByteChannel(null, writer), abstractImpl);
        ctx.writeBuffer(ByteBuffer.wrap(data));
        assertEquals("hello world", writer.toString());
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    public void testAttachment(boolean abstractImpl) {
        ChannelContext<ByteChannel> ctx = context(new TestByteChannel(null), abstractImpl);
        Object attachment = new Object();
        ctx.attach(attachment);
        assertSame(attachment, ctx.attachment());
        Object updated = new Object();
        ctx.attach(updated);
        assertSame(updated, ctx.attachment());
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    public void testClose(boolean abstractImpl) {
        ChannelContext<ByteChannel> ctx = context(new TestByteChannel(null), abstractImpl);
        assertTrue(ctx.channel().isOpen());
        ctx.close();
        assertFalse(ctx.channel().isOpen());
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    public void testWriteAfterClose(boolean abstractImpl) {
        ChannelContext<ByteChannel> ctx = context(new TestByteChannel(null), abstractImpl);
        ctx.close();
        assertThrows(IORuntimeException.class, () -> ctx.writeString("hello world"));
        assertNull(ctx.availableString());
    }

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
        AbstractChannelContext<ByteChannel> ctx = new AbstractChannelContext<ByteChannel>(partial) {

            @Override
            protected @Nonnull ByteIO byteIO() {
                return byteIO;
            }
        };
        ctx.writeBytes(data);
        assertEquals(1, writer.length());
        while (writer.length() < data.length) {
            ctx.flushWrites();
        }
        assertArrayEquals(data, writer.toByteArray());
    }

    @Test
    public void testAbstractChannelClose() {
        boolean[] closed = new boolean[1];
        ByteChannel partial = new ByteChannel() {

            @Override
            public int read(ByteBuffer dst) {
                return -1;
            }

            @Override
            public int write(ByteBuffer src) {
                return 0;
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
        AbstractChannelContext<ByteChannel> ctx = new AbstractChannelContext<ByteChannel>(partial) {

            @Override
            protected @Nonnull ByteIO byteIO() {
                return byteIO;
            }
        };
        ctx.close();
        assertFalse(partial.isOpen());
        ctx.close();
        assertFalse(partial.isOpen());
    }

    @Test
    public void testAbstractChannelCloseFailure() {
        ByteChannel failing = new ByteChannel() {

            @Override
            public int read(ByteBuffer dst) {
                return -1;
            }

            @Override
            public int write(ByteBuffer src) {
                return 0;
            }

            @Override
            public boolean isOpen() {
                return true;
            }

            @Override
            public void close() throws IOException {
                throw new IOException("test");
            }
        };
        ByteIO byteIO = ByteIO.defaultIO();
        boolean[] onClosed = new boolean[1];
        AbstractChannelContext<ByteChannel> ctx = new AbstractChannelContext<ByteChannel>(failing) {

            @Override
            protected @Nonnull ByteIO byteIO() {
                return byteIO;
            }

            @Override
            protected void onClose() {
                onClosed[0] = true;
            }
        };
        assertThrows(IORuntimeException.class, ctx::close);
        assertTrue(onClosed[0]);
    }

    @Test
    public void testAbstractChannelFlushIoError() {
        ByteChannel failing = new ByteChannel() {

            @Override
            public int read(ByteBuffer dst) {
                return -1;
            }

            @Override
            public int write(ByteBuffer src) throws IOException {
                throw new IOException("test");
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
        AbstractChannelContext<ByteChannel> ctx = new AbstractChannelContext<ByteChannel>(failing) {

            @Override
            protected @Nonnull ByteIO byteIO() {
                return byteIO;
            }
        };
        assertThrows(IORuntimeException.class, () -> ctx.writeBytes(new byte[]{1}));
    }

    @Test
    public void testAbstractChannelOnCloseFailure() {
        ByteIO byteIO = ByteIO.defaultIO();
        IllegalStateException failure = new IllegalStateException("onClose");
        AbstractChannelContext<ByteChannel> ctx =
            new AbstractChannelContext<ByteChannel>(new TestByteChannel(null)) {

                @Override
                protected @Nonnull ByteIO byteIO() {
                    return byteIO;
                }

                @Override
                protected void onClose() {
                    throw failure;
                }
            };
        assertSame(failure, assertThrows(IllegalStateException.class, ctx::close));
    }

    @Test
    public void testAbstractChannelCloseFailureSuppressesOnCloseFailure() {
        ByteChannel failing = new ByteChannel() {

            @Override
            public int read(ByteBuffer dst) {
                return -1;
            }

            @Override
            public int write(ByteBuffer src) {
                return 0;
            }

            @Override
            public boolean isOpen() {
                return true;
            }

            @Override
            public void close() throws IOException {
                throw new IOException("close");
            }
        };
        ByteIO byteIO = ByteIO.defaultIO();
        IllegalStateException onCloseFailure = new IllegalStateException("onClose");
        AbstractChannelContext<ByteChannel> ctx = new AbstractChannelContext<ByteChannel>(failing) {

            @Override
            protected @Nonnull ByteIO byteIO() {
                return byteIO;
            }

            @Override
            protected void onClose() {
                throw onCloseFailure;
            }
        };
        IORuntimeException thrown = assertThrows(IORuntimeException.class, ctx::close);
        assertSame(onCloseFailure, thrown.getCause().getSuppressed()[0]);
    }

    @Test
    public void testAbstractChannelOnCloseError() {
        ByteIO byteIO = ByteIO.defaultIO();
        AssertionError failure = new AssertionError("onClose");
        AbstractChannelContext<ByteChannel> ctx =
            new AbstractChannelContext<ByteChannel>(new TestByteChannel(null)) {

                @Override
                protected @Nonnull ByteIO byteIO() {
                    return byteIO;
                }

                @Override
                protected void onClose() {
                    throw failure;
                }
            };
        assertSame(failure, assertThrows(AssertionError.class, ctx::close));
    }

    @Test
    public void testAbstractChannelCloseFailureSuppressesCancelFailure() {
        ByteIO byteIO = ByteIO.defaultIO();
        SelectableChannel channel = new FailingSelectableChannel();
        NetSelector selector = new FailingCancelSelector();
        try {
            AbstractChannelContext<ByteChannel> ctx =
                new AbstractChannelContext<ByteChannel>((ByteChannel) channel) {

                    @Override
                    protected @Nonnull ByteIO byteIO() {
                        return byteIO;
                    }

                    @Override
                    protected @Nonnull NetSelector selector() {
                        return selector;
                    }
                };
            IORuntimeException thrown = assertThrows(IORuntimeException.class, ctx::close);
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
            AbstractChannelContext<ByteChannel> ctx = new AbstractChannelContext<ByteChannel>(channel) {

                @Override
                protected @Nonnull ByteIO byteIO() {
                    return byteIO;
                }

                @Override
                protected @Nonnull NetSelector selector() {
                    return selector;
                }
            };
            assertThrows(RuntimeException.class, ctx::close);
            assertFalse(channel.isOpen());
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
            AbstractChannelContext<ByteChannel> ctx = new AbstractChannelContext<ByteChannel>(partial) {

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
                AbstractChannelContext<ByteChannel> ctx =
                    new AbstractChannelContext<ByteChannel>(new ZeroWriteSocketChannel(sink)) {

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
                AbstractChannelContext<SocketChannel> ctx = new AbstractChannelContext<SocketChannel>(sink) {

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
                AbstractChannelContext<SocketChannel> ctx = new AbstractChannelContext<SocketChannel>(sink) {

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

    private static ChannelContext<ByteChannel> context(ByteChannel channel, boolean abstractImpl) {
        if (abstractImpl) {
            ByteIO byteIO = ByteIO.defaultIO();
            return new AbstractChannelContext<ByteChannel>(channel) {

                @Override
                protected @Nonnull ByteIO byteIO() {
                    return byteIO;
                }
            };
        }
        return new ChannelContext<ByteChannel>() {

            private Object attachment;

            @Override
            public @Nonnull ByteChannel channel() {
                return channel;
            }

            @Override
            public void attach(Object attachment) {
                this.attachment = attachment;
            }

            @Override
            public Object attachment() {
                return attachment;
            }

            @Override
            public void close() {
                IOKit.close(channel);
            }
        };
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

        @Override
        public void cancel(@Nonnull SelectableChannel channel) {
            throw new IllegalStateException("cancel");
        }
    }

    private static final class TestByteChannel implements ByteChannel {

        private final ByteBuffer reader;
        private final BytesBuilder writer;
        private boolean closed = false;

        private TestByteChannel(byte[] data) {
            this(data, new BytesBuilder());
        }

        private TestByteChannel(byte[] data, BytesBuilder writer) {
            this.reader = data == null ? ByteBuffer.allocate(0) : ByteBuffer.wrap(data);
            this.writer = writer;
        }

        @Override
        public int read(ByteBuffer dst) throws IOException {
            if (closed) {
                throw new ClosedChannelException();
            }
            return BufferKit.readTo(reader, dst);
        }

        @Override
        public int write(ByteBuffer src) throws IOException {
            if (closed) {
                throw new ClosedChannelException();
            }
            int remaining = src.remaining();
            writer.append(src);
            return remaining;
        }

        @Override
        public boolean isOpen() {
            return !closed;
        }

        @Override
        public void close() {
            closed = true;
        }
    }
}
