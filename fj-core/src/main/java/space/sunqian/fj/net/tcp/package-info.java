/**
 * Provides TCP server and client builders and their runtime interfaces.
 * <p>
 * {@link TcpServerBuilder} binds a {@link TcpServer} that accepts connections and dispatches events to a
 * {@link TcpServerHandler} with a per-channel {@link TcpContext}. {@link TcpClientBuilder} connects a
 * {@link TcpClient} to a remote address. {@link TcpKit} contains the package-internal helpers that guard handler
 * callbacks and route exceptions to {@link TcpServerHandler#exceptionCaught(TcpContext, Throwable)}.
 *
 * <h2>Starting a server and connecting a client</h2>
 * <pre>{@code
 * TcpServer server = TcpServer.newBuilder()
 *     .handler(TcpServerHandler.nullHandler())
 *     .bind();
 * TcpClient client = TcpClient.newBuilder()
 *     .connect(server.localAddress());
 * }</pre>
 * A real server supplies its own {@link TcpServerHandler} to process {@code channelOpen}, {@code channelRead},
 * {@code channelClose} and {@code channelLoop} events.
 *
 * @author sunqian
 */
package space.sunqian.fj.net.tcp;
