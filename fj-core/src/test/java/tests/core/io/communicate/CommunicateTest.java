package tests.core.io.communicate;

import internal.test.FjTester;
import static internal.test.FjTester.*;

import org.junit.jupiter.api.Test;
import space.sunqian.annotation.Nonnull;
import space.sunqian.fj.base.bytes.BytesBuilder;
import space.sunqian.fj.base.chars.CharsKit;
import space.sunqian.fj.io.BufferKit;
import space.sunqian.fj.io.ByteIO;
import space.sunqian.fj.io.IORuntimeException;
import space.sunqian.fj.io.IOKit;
import space.sunqian.fj.io.communicate.AbstractChannelContext;
import space.sunqian.fj.io.communicate.ChannelContext;
import space.sunqian.fj.net.NetSelector;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.ByteChannel;
import java.nio.channels.ClosedChannelException;
import java.nio.channels.SelectionKey;
import java.nio.channels.ServerSocketChannel;
import java.nio.channels.SocketChannel;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class CommunicateTest {

    @Test
    public void testChannel() throws Exception {
        byte[] data = "hello world".getBytes(CharsKit.defaultCharset());
        ByteBuffer reader = ByteBuffer.wrap(data);
        BytesBuilder writer = new BytesBuilder();
        class ByteChannelImpl implements ByteChannel {

            private boolean closed = false;

            @Override
            public int read(ByteBuffer dst) {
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
        {
            // interface
            ByteChannel bc = new ByteChannelImpl();
            ChannelContext<ByteChannel> ic = new ChannelContext<ByteChannel>() {

                private Object attachment;

                @Override
                public @Nonnull ByteChannel channel() {
                    return bc;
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
                    IOKit.close(bc);
                }
            };
            testChannelContext(ic, reader, writer, data);
        }
        {
            // abstract
            ByteChannel bc = new ByteChannelImpl();
            ByteIO byteIO = ByteIO.defaultIO();
            ChannelContext<ByteChannel> ic = new AbstractChannelContext<ByteChannel>(bc) {

                @Override
                protected @Nonnull ByteIO byteIO() {
                    return byteIO;
                }
            };
            testChannelContext(ic, reader, writer, data);
        }
    }

    @Test
    public void testAbstractChannelCloseAndPartialWrites() {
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
        ctx.close();
        assertFalse(partial.isOpen());
        ctx.close();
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
        AbstractChannelContext<ByteChannel> ctx = new AbstractChannelContext<ByteChannel>(failing) {

            @Override
            protected @Nonnull ByteIO byteIO() {
                return byteIO;
            }
        };
        assertThrows(IORuntimeException.class, ctx::close);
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
        NetSelector selector = NetSelector.open();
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

    @Test
    public void testWriteWithSelector() throws Exception {
        ByteIO byteIO = ByteIO.defaultIO();
        SocketChannel[] pair = openSocketPair();
        SocketChannel sink = pair[0];
        try {
            sink.configureBlocking(false);
            NetSelector selector = NetSelector.open();
            try {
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
                // The channel is unregistered and writable; the write completes and clears OP_WRITE without a key.
                ctx.writeBytes(new byte[]{1});
                // Fill the connection so the next write stays queued.
                fill(sink);
                // The channel is unregistered, so OP_READ | OP_WRITE is registered with this context.
                ctx.writeBytes(new byte[]{2});
                SelectionKey key = sink.keyFor(selector.selector());
                assertNotNull(key);
                assertTrue(key.isValid());
                assertEquals(SelectionKey.OP_READ | SelectionKey.OP_WRITE, key.interestOps());
                ctx.close();
            } finally {
                selector.close();
            }
        } finally {
            pair[0].close();
            pair[1].close();
        }
        pair = openSocketPair();
        sink = pair[0];
        try {
            sink.configureBlocking(false);
            NetSelector selector = NetSelector.open();
            try {
                SelectionKey key = sink.register(selector.selector(), SelectionKey.OP_READ, new Object());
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
                fill(sink);
                ctx.writeBytes(new byte[]{2});
                assertTrue(key.isValid());
                assertEquals(SelectionKey.OP_READ | SelectionKey.OP_WRITE, key.interestOps());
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
            NetSelector selector = NetSelector.open();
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

    private static void fill(SocketChannel channel) throws IOException {
        ByteBuffer buffer = ByteBuffer.allocate(64 * 1024);
        while (true) {
            buffer.clear();
            if (channel.write(buffer) == 0) {
                break;
            }
        }
    }

    private void testChannelContext(
        ChannelContext<ByteChannel> ic, ByteBuffer reader, BytesBuilder writer, byte[] data
    ) throws Exception {
        reader.clear();
        writer.reset();
        Object attachment = new Object();
        ic.attach(attachment);
        assertTrue(ic.channel().isOpen());
        assertEquals("hello world", ic.availableString());
        assertTrue(ic.channel().isOpen());
        assertNull(ic.availableString(CharsKit.defaultCharset()));
        reader.clear();
        assertArrayEquals(ic.availableBytes(), data);
        assertNull(ic.availableBytes());
        reader.clear();
        assertArrayEquals(ic.availableBytes(), data);
        assertNull(ic.availableBytes());
        ic.writeString("hello world");
        assertEquals("hello world", writer.toString());
        writer.reset();
        ic.writeString("hello world", CharsKit.defaultCharset());
        assertEquals("hello world", writer.toString());
        writer.reset();
        ic.writeBytes(data);
        assertEquals("hello world", writer.toString());
        writer.reset();
        ic.writeBuffer(ByteBuffer.wrap(data));
        assertEquals("hello world", writer.toString());
        writer.reset();
        assertNull(ic.availableString());
        assertTrue(ic.channel().isOpen());
        ic.channel().close();
        assertFalse(ic.channel().isOpen());
        assertThrows(IORuntimeException.class, () -> ic.writeString("hello world"));
        assertNull(ic.availableString());
        assertSame(ic.attachment(), attachment);
    }
}
