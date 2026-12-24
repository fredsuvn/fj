/**
 * Provides HTTP client utilities and interfaces.
 * <p>
 * {@link HttpCaller} sends requests and returns responses. A request is built as an {@link HttpReq} with its URL,
 * method, headers, body and timeout, and a response is exposed as an {@link HttpResp} with its status, headers and
 * body. {@link HttpKit} provides convenience request methods and URL helpers, and {@link HttpNetException} reports
 * HTTP failures.
 *
 * <h2>Sending a request</h2>
 * <pre>{@code
 * HttpResp response = HttpKit.request(
 *     HttpReq.newBuilder()
 *         .url("https://example.com/")
 *         .method("GET")
 *         .build()
 * );
 * }</pre>
 * {@link HttpCaller#newBuilder()} creates a caller with a custom proxy or buffer size.
 *
 * @author sunqian
 */
package space.sunqian.fj.net.http;
