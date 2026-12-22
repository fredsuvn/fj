package space.sunqian.fj.net.udp;

import space.sunqian.annotation.Nonnull;
import space.sunqian.fj.Fj;
import space.sunqian.fj.net.NetException;
import space.sunqian.fj.net.NetKit;

import java.net.InetAddress;
import java.net.SocketAddress;
import java.net.StandardSocketOptions;
import java.nio.ByteBuffer;
import java.nio.channels.DatagramChannel;

final class UdpSenderBack {

    static @Nonnull UdpSender newSender(boolean broadcast) throws Exception {
        return broadcast ? new BroadcastUdpSender() : new CommonUdpSender();
    }

    private static class AbstractUdpSender implements UdpSender {

        protected final @Nonnull DatagramChannel channel;

        private AbstractUdpSender() throws Exception {
            this.channel = DatagramChannel.open();
            channel.configureBlocking(true);
        }

        @Override
        public void sendData(@Nonnull ByteBuffer data, @Nonnull SocketAddress address) throws NetException {
            Fj.uncheck(() -> {
                channel.send(data, address);
            }, NetException::new);
        }

        @Override
        public @Nonnull InetAddress broadcastAddress() throws NetException {
            throw new NetException("This sender does not support broadcast.");
        }

        @Override
        public @Nonnull InetAddress refreshBroadcastAddress() throws NetException {
            throw new NetException("This sender does not support broadcast.");
        }

        @Override
        public void close() throws NetException {
            Fj.uncheck(channel::close, NetException::new);
        }

        @Override
        public @Nonnull DatagramChannel channel() {
            return channel;
        }
    }

    private static final class CommonUdpSender extends AbstractUdpSender {
        private CommonUdpSender() throws Exception {
        }
    }

    private static final class BroadcastUdpSender extends AbstractUdpSender {

        private @Nonnull InetAddress broadcastIp;

        private BroadcastUdpSender() throws Exception {
            super();
            channel.setOption(StandardSocketOptions.SO_BROADCAST, true);
            this.broadcastIp = NetKit.getBroadcastAddress();
        }

        @Override
        public @Nonnull InetAddress broadcastAddress() throws NetException {
            return broadcastIp;
        }

        @Override
        public @Nonnull InetAddress refreshBroadcastAddress() throws NetException {
            broadcastIp = NetKit.getBroadcastAddress();
            return broadcastIp;
        }
    }

    private UdpSenderBack() {
    }
}
