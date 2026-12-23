/**
 * Provides http utilities and interfaces to request http server with minimal effort, using codes similar to the
 * following:
 * <pre>{@code
 * HttpResp resp = HttpKit.request(
 *     HttpReq.newBuilder()
 *         .url("http://localhost:" + httpServer.localAddress().getPort())
 *         .method("GET")
 *         .header(key, value)
 *         .header(key, value)
 *         .build()
 *     )
 * );
 * }</pre>
 * or
 * <pre>{@code
 * HttpResp resp = HttpCaller.newHttpCaller().request(
 *     HttpReq.newBuilder()
 *         .url("http://localhost:" + httpServer.localAddress().getPort())
 *         .method("GET")
 *         .header(key, value)
 *         .header(key, value)
 *         .build()
 *     )
 * );
 * }</pre>
 * <p>
 * Utilities:
 * <ul>
 *     <li>{@link HttpKit}</li>
 * </ul>
 * Core interfaces:
 * <ul>
 *     <li>{@link HttpCaller}</li>
 *     <li>{@link HttpReq}</li>
 *     <li>{@link HttpResp}</li>
 * </ul>
 * Runtime support:
 * <ul>
 *     <li>{@link HttpNetException}: the runtime exception for HTTP failures.</li>
 * </ul>
 *
 * @author sunqian
 */
package space.sunqian.fj.net.http;

