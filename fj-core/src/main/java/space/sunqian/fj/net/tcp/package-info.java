/**
 * Provides builders to rapidly build TCP server and client with minimal effort, using codes similar to the following:
 * <pre>{@code
 * TcpServer server = TcpServer.newBuilder()
 *     .handler(handler)
 *     .bind();
 * TcpClient client = TcpClient.newBuilder()
 *     .connect(address);
 * }</pre>
 * <p>
 * Builders:
 * <ul>
 *     <li>{@link TcpServerBuilder}</li>
 *     <li>{@link TcpClientBuilder}</li>
 * </ul>
 * Core interfaces:
 * <ul>
 *     <li>{@link TcpServer}</li>
 *     <li>{@link TcpClient}</li>
 *     <li>{@link TcpContext}</li>
 *     <li>{@link TcpServerHandler}</li>
 * </ul>
 * Utilities:
 * <ul>
 *     <li>{@link TcpKit}</li>
 * </ul>
 *
 * @author sunqian
 */
package space.sunqian.fj.net.tcp;

