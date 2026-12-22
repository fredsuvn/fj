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

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.ByteChannel;
import java.nio.channels.ClosedChannelException;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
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
