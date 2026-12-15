package space.sunqian.fj.net.http;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.fj.Fj;
import space.sunqian.fj.io.IOKit;

import java.io.FilterInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.Proxy;
import java.net.ProxySelector;
import java.net.SocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

enum HttpServiceImplByJ11 implements HttpService {
    INST;

    @Override
    public @Nonnull HttpCaller newCaller(int bufSize, @Nonnull Proxy proxy) throws HttpNetException {
        return new CallerImpl(bufSize, proxy);
    }

    private static final class CallerImpl implements HttpCaller {

        private final int bufSize;
        private final @Nonnull ProxySelector proxySelector;
        private final @Nonnull HttpClient httpClient;

        CallerImpl(int bufSize, @Nonnull Proxy proxy) throws HttpNetException {
            this.bufSize = bufSize;
            ProxySelector proxySelector = new FixedProxySelector(proxy);
            this.proxySelector = proxySelector;
            this.httpClient = Fj.uncheck(() ->
                    HttpClient.newBuilder().proxy(proxySelector).build(),
                HttpNetException::new);
        }

        @Override
        public @Nonnull HttpResp request(@Nonnull HttpReq req) throws HttpNetException {
            return Fj.uncheck(() -> request0(req), HttpNetException::new);
        }

        //@SuppressWarnings("resource")
        private @Nonnull HttpResp request0(@Nonnull HttpReq req) throws Exception {
            String[] headers = req.headers().entrySet().stream().flatMap(entry -> {
                    List<String> values = entry.getValue();
                    String[] kvs = new String[values.size() * 2];
                    int i = 0;
                    for (String value : values) {
                        kvs[i++] = entry.getKey();
                        kvs[i++] = value;
                    }
                    return Arrays.stream(kvs);
                }
            ).toArray(String[]::new);
            HttpReq.Body body = req.body();
            HttpRequest.BodyPublisher bodyPublisher = body == null ?
                HttpRequest.BodyPublishers.noBody() : toBodyPublisher(body);
            HttpRequest request = HttpRequest.newBuilder()
                .uri(req.url().toURI())
                .headers(headers)
                .method(req.method(), bodyPublisher)
                .timeout(req.timeout())
                .build();
            HttpResponse<InputStream> response = httpClient.send(request, HttpResponse.BodyHandlers.ofInputStream());
            return new HttpResp() {

                @Override
                public @Nonnull String protocolVersion() {
                    return VERSION_TEXTS.getOrDefault(response.version(), "Unknown");
                }

                @Override
                public @Nonnull String statusCode() {
                    return Integer.toString(response.statusCode());
                }

                @Override
                public @Nonnull String statusText() {
                    return STATUS_TEXTS.getOrDefault(response.statusCode(), "Unknown");
                }

                @Override
                public @Nonnull Map<String, List<String>> headers() {
                    return response.headers().map();
                }

                @Override
                public @Nonnull InputStream body() {
                    return Fj.nonnull(response.body(), IOKit.emptyInputStream());
                }

                @Override
                public @Nullable String contentType() {
                    return response.headers().firstValue("Content-Type").orElse(null);
                }
            };
        }

        @SuppressWarnings("EnhancedSwitchMigration")
        private @Nonnull HttpRequest.BodyPublisher toBodyPublisher(@Nonnull HttpReq.Body body) {
            switch (body.type()) {
                case INPUT_STREAM:
                    return HttpRequest.BodyPublishers.ofInputStream(() -> limited(body.toInputStream(), bufSize));
                case TEXT:
                    return HttpRequest.BodyPublishers.ofString(body.toText());
                default:
                    return HttpRequest.BodyPublishers.ofByteArray(body.toByteArray());
            }
        }

        private static @Nonnull InputStream limited(@Nonnull InputStream src, int bufSize) {
            return new FilterInputStream(src) {

                @Override
                public int read(byte @Nonnull [] b, int off, int len) throws IOException {
                    return super.read(b, off, Math.min(len, bufSize));
                }
            };
        }
    }

    private static final class FixedProxySelector extends ProxySelector {

        private final @Nonnull Proxy proxy;

        private FixedProxySelector(@Nonnull Proxy proxy) {
            this.proxy = proxy;
        }

        @Override
        public @Nonnull List<Proxy> select(@Nonnull URI uri) {
            return Collections.singletonList(proxy);
        }

        @Override
        public void connectFailed(URI uri, SocketAddress sa, IOException ioe) {
        }
    }

    private static final @Nonnull Map<HttpClient.Version, String> VERSION_TEXTS = Map.of(
        HttpClient.Version.HTTP_1_1, "HTTP/1.1",
        HttpClient.Version.HTTP_2, "HTTP/2"
    );

    private static final @Nonnull Map<Integer, String> STATUS_TEXTS = Map.ofEntries(
        Map.entry(100, "Continue"),
        Map.entry(101, "Switching Protocols"),
        Map.entry(102, "Processing"),
        Map.entry(103, "Early Hints"),
        Map.entry(200, "OK"),
        Map.entry(201, "Created"),
        Map.entry(202, "Accepted"),
        Map.entry(203, "Non-Authoritative Information"),
        Map.entry(204, "No Content"),
        Map.entry(205, "Reset Content"),
        Map.entry(206, "Partial Content"),
        Map.entry(207, "Multi-Status"),
        Map.entry(208, "Already Reported"),
        Map.entry(226, "IM Used"),
        Map.entry(300, "Multiple Choices"),
        Map.entry(301, "Moved Permanently"),
        Map.entry(302, "Found"),
        Map.entry(303, "See Other"),
        Map.entry(304, "Not Modified"),
        Map.entry(305, "Use Proxy"),
        Map.entry(307, "Temporary Redirect"),
        Map.entry(308, "Permanent Redirect"),
        Map.entry(400, "Bad Request"),
        Map.entry(401, "Unauthorized"),
        Map.entry(402, "Payment Required"),
        Map.entry(403, "Forbidden"),
        Map.entry(404, "Not Found"),
        Map.entry(405, "Method Not Allowed"),
        Map.entry(406, "Not Acceptable"),
        Map.entry(407, "Proxy Authentication Required"),
        Map.entry(408, "Request Timeout"),
        Map.entry(409, "Conflict"),
        Map.entry(410, "Gone"),
        Map.entry(411, "Length Required"),
        Map.entry(412, "Precondition Failed"),
        Map.entry(413, "Payload Too Large"),
        Map.entry(414, "URI Too Long"),
        Map.entry(415, "Unsupported Media Type"),
        Map.entry(416, "Range Not Satisfiable"),
        Map.entry(417, "Expectation Failed"),
        Map.entry(418, "I'm a Teapot"),
        Map.entry(421, "Misdirected Request"),
        Map.entry(422, "Unprocessable Entity"),
        Map.entry(423, "Locked"),
        Map.entry(424, "Failed Dependency"),
        Map.entry(425, "Too Early"),
        Map.entry(426, "Upgrade Required"),
        Map.entry(428, "Precondition Required"),
        Map.entry(429, "Too Many Requests"),
        Map.entry(431, "Request Header Fields Too Large"),
        Map.entry(451, "Unavailable For Legal Reasons"),
        Map.entry(500, "Internal Server Error"),
        Map.entry(501, "Not Implemented"),
        Map.entry(502, "Bad Gateway"),
        Map.entry(503, "Service Unavailable"),
        Map.entry(504, "Gateway Timeout"),
        Map.entry(505, "HTTP Version Not Supported"),
        Map.entry(506, "Variant Also Negotiates"),
        Map.entry(507, "Insufficient Storage"),
        Map.entry(508, "Loop Detected"),
        Map.entry(510, "Not Extended"),
        Map.entry(511, "Network Authentication Required")
    );
}
