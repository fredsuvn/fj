/**
 * Provides builders to rapidly build UDP server and sender with minimal effort, using codes similar to the following:
 * <pre>{@code
 * UdpServer server = UdpServer.newBuilder()
 *     .handler(handler)
 *     .bind();
 * UdpSender sender = UdpSender.newSender(true);
 * }</pre>
 * <p>
 * Core interfaces:
 * <ul>
 *     <li>{@link UdpServer}</li>
 *     <li>{@link UdpSender}</li>
 *     <li>{@link UdpServerHandler}</li>
 * </ul>
 *
 * @author sunqian
 */
package space.sunqian.fj.net.udp;

