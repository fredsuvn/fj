package space.sunqian.fj.net.udp;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.OutParam;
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

    private static abstract class AbstractUdpSender implements UdpSender {

        protected final @Nonnull DatagramChannel channel;

        private AbstractUdpSender() throws Exception {
            this.channel = openChannel();
        }

        private static @Nonnull DatagramChannel openChannel() throws Exception {
            DatagramChannel channel = DatagramChannel.open();
            configureBlocking(channel);
            return channel;
        }

        private static void configureBlocking(@Nonnull DatagramChannel channel) throws Exception {
            try {
                channel.configureBlocking(true);
            } catch (Exception | Error e) {
                try {
                    channel.close();
                } catch (Exception closeError) {
                    e.addSuppressed(closeError);
                }
                throw e;
            }
        }

        @Override
        public void sendData(@Nonnull @OutParam ByteBuffer data, @Nonnull SocketAddress address) throws NetException {
            Fj.uncheck(() -> {
                channel.send(data, address);
            }, NetException::new);
        }

        @Override
        public @Nonnull InetAddress broadcastAddress() throws NetException {
            throw new NetException(
                NetException.Reason.UNSUPPORTED_BROADCAST,
                "This sender does not support broadcast."
            );
        }

        @Override
        public @Nonnull InetAddress refreshBroadcastAddress() throws NetException {
            throw new NetException(
                NetException.Reason.UNSUPPORTED_BROADCAST,
                "This sender does not support broadcast."
            );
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
            this.broadcastIp = initializeBroadcast(channel);
        }

        private static @Nonnull InetAddress initializeBroadcast(@Nonnull DatagramChannel channel) throws Exception {
            try {
                channel.setOption(StandardSocketOptions.SO_BROADCAST, true);
                return NetKit.getBroadcastAddress();
            } catch (Exception | Error e) {
                try {
                    channel.close();
                } catch (Exception closeError) {
                    e.addSuppressed(closeError);
                }
                throw e;
            }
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
