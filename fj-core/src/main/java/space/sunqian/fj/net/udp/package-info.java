/**
 * Provides UDP server, sender and handler types.
 * <p>
 * {@link UdpServerBuilder} binds a {@link UdpServer} that receives datagrams and invokes a
 * {@link UdpServerHandler} for each packet. {@link UdpSender} sends datagrams to a target address and supports local
 * broadcasts when broadcast is enabled. {@link UdpKit} contains the package-internal helper that routes handler
 * exceptions to {@link UdpServerHandler#exceptionCaught(DatagramChannel, Throwable)}.
 *
 * <h2>Receiving and sending datagrams</h2>
 * <pre>{@code
 * UdpServer server = UdpServer.newBuilder()
 *     .handler(UdpServerHandler.nullHandler())
 *     .bind();
 * UdpSender sender = UdpSender.newSender();
 * sender.sendString("ping", server.localAddress());
 * }</pre>
 * A real server supplies its own {@link UdpServerHandler} to process received packets.
 *
 * @author sunqian
 */
package space.sunqian.fj.net.udp;

import java.nio.channels.DatagramChannel;
