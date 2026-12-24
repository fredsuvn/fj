package tests.core.net.http;

import internal.test.throwing.ThrowingCharset;
import org.eclipse.jetty.server.Server;
import org.eclipse.jetty.servlet.ServletContextHandler;
import org.eclipse.jetty.servlet.ServletHolder;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import space.sunqian.annotation.Nonnull;
import space.sunqian.fj.base.chars.CharsKit;
import space.sunqian.fj.collect.ArrayKit;
import space.sunqian.fj.collect.MapKit;
import space.sunqian.fj.io.IOKit;
import space.sunqian.fj.net.NetException;
import space.sunqian.fj.net.http.HttpCaller;
import space.sunqian.fj.net.http.HttpKit;
import space.sunqian.fj.net.http.HttpNetException;
import space.sunqian.fj.net.http.HttpReq;
import space.sunqian.fj.net.http.HttpResp;

import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.InetSocketAddress;
import java.net.Proxy;
import java.net.URLEncoder;
import java.nio.ByteBuffer;
import java.nio.charset.IllegalCharsetNameException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class HttpTest {

    private static final String TEST_URL = "https://example.com/s";

    private Server httpServer;
    private AtomicReference<Map<String, List<String>>> requestHeaders;
    private AtomicReference<String> requestBody;

    @BeforeEach
    public void startHttpServer() throws Exception {
        requestHeaders = new AtomicReference<>();
        requestBody = new AtomicReference<>();
        httpServer = new Server(0);
        ServletContextHandler context = new ServletContextHandler();
        context.setContextPath("/");
        httpServer.setHandler(context);
        context.addServlet(new ServletHolder(new HttpServlet() {
            @Override
            protected void service(HttpServletRequest req, HttpServletResponse resp) throws IOException {
                String msg = IOKit.availableString(req.getInputStream());
                requestBody.set(msg);
                Map<String, List<String>> headers = new HashMap<>();
                Enumeration<String> namesIt = req.getHeaderNames();
                while (namesIt.hasMoreElements()) {
                    String headerName = namesIt.nextElement();
                    Enumeration<String> values = req.getHeaders(headerName);
                    List<String> list = new ArrayList<>();
                    while (values.hasMoreElements()) {
                        list.add(values.nextElement());
                    }
                    headers.put(headerName, list);
                }
                requestHeaders.set(headers);

                String respBody;
                if ("not-found".equals(msg)) {
                    resp.setStatus(404, "Not Found");
                    respBody = "missing";
                } else if ("no-code".equals(msg)) {
                    resp.setStatus(999, "Unknown");
                    respBody = "hello, world2!";
                } else if ("accepted".equals(msg)) {
                    resp.setStatus(202, "Accepted");
                    respBody = "hello, world2!";
                } else {
                    respBody = "no-body".equals(msg) ? null : "hello, world2!";
                }
                if ("no-content".equals(msg)) {
                    resp.setContentType(null);
                } else {
                    resp.setContentType("text/html;charset=UTF-8");
                }
                resp.setHeader("X-HEADER", "hello2!");
                if (respBody != null) {
                    resp.getWriter().write(respBody);
                }
            }
        }), "/*");
        httpServer.start();
    }

    @AfterEach
    public void stopServer() throws Exception {
        if (httpServer != null) {
            httpServer.stop();
        }
    }

    @Test
    public void testRequestWithoutBody() throws Exception {
        HttpReq req = createDefaultRequest()
            .method("GET")
            .timeout(Duration.ofSeconds(5))
            .build();
        HttpResp resp = HttpCaller.newHttpCaller().request(req);
        assertSuccessfulResponse(resp, "hello, world2!");
        assertRequestHeaders();
    }

    @Test
    public void testRequestWithHeaderMethod() throws Exception {
        HttpReq req = HttpReq.newBuilder()
            .url(baseUrl())
            .method("GET")
            .header("X-HEADER", "hello!")
            .header("X-HEADER2", "hello2-1!")
            .header("X-HEADER2", "hello2-2!")
            .timeout(Duration.ofSeconds(5))
            .build();
        HttpResp resp = HttpKit.request(req);
        assertSuccessfulResponse(resp, "hello, world2!");
        assertRequestHeaders();
    }

    @Test
    public void testRequestWithBody() throws Exception {
        HttpReq req = createDefaultRequest()
            .method("POST")
            .body("hello, world!")
            .timeout(Duration.ofSeconds(5))
            .build();
        HttpResp resp = HttpKit.request(req, null);
        assertSuccessfulResponse(resp, "hello, world2!");
        assertEquals("hello, world!", requestBody.get());
    }

    @Test
    public void testRequestWithEmptyBody() throws Exception {
        HttpReq req = createDefaultRequest()
            .method("GET")
            .body("")
            .timeout(Duration.ofSeconds(5))
            .build();
        HttpResp resp = HttpKit.request(req, Proxy.NO_PROXY);
        assertSuccessfulResponse(resp, "hello, world2!");
        assertNull(requestBody.get());
    }

    @Test
    public void testRequestWithNoBodyResponse() throws Exception {
        HttpReq req = createDefaultRequest()
            .method("GET")
            .body("no-body")
            .build();
        HttpResp resp = HttpKit.request(req);
        try {
            assertEquals(200, resp.statusCode());
            assertEquals("OK", resp.statusText());
            checkRespHeaders(resp);
            assertNull(resp.bodyString());
        } finally {
            resp.body().close();
        }
    }

    @Test
    public void testRequestWithCustomStatusCode() throws Exception {
        HttpReq req = createDefaultRequest()
            .method("GET")
            .body("no-code")
            .build();
        HttpResp resp = HttpKit.request(req);
        try {
            assertEquals(999, resp.statusCode());
            assertTrue(resp.statusText() == null || "Unknown".equals(resp.statusText()));
            checkRespHeaders(resp);
            assertEquals("hello, world2!", resp.bodyString());
        } finally {
            resp.body().close();
        }
    }

    @Test
    public void testRequestWithNotFoundStatus() throws Exception {
        HttpReq req = createDefaultRequest()
            .method("GET")
            .body("not-found")
            .build();
        HttpResp resp = HttpKit.request(req);
        try {
            assertEquals(404, resp.statusCode());
            assertEquals("Not Found", resp.statusText());
            checkRespHeaders(resp);
            assertEquals("missing", resp.bodyString());
        } finally {
            resp.body().close();
        }
    }

    @Test
    public void testRequestWithAcceptedStatusCode() throws Exception {
        HttpReq req = createDefaultRequest()
            .method("GET")
            .body("accepted")
            .build();
        HttpResp resp = HttpKit.request(req, null);
        try {
            assertEquals(202, resp.statusCode());
            assertEquals("Accepted", resp.statusText());
            checkRespHeaders(resp);
            assertEquals("hello, world2!", resp.bodyString());
        } finally {
            resp.body().close();
        }
    }

    @Test
    public void testRequestWithCustomBufferSize() throws Exception {
        HttpReq req = createDefaultRequest()
            .method("GET")
            .timeout(Duration.ofSeconds(5))
            .build();
        HttpResp resp = HttpCaller.newBuilder().bufSize(1024).build().request(req);
        assertSuccessfulResponse(resp, "hello, world2!");
    }

    @Test
    public void testRequestBodyHonorsBufferSize() throws Exception {
        byte[] body = "hello, world!".getBytes(CharsKit.defaultCharset());
        int[] maxRead = {0};
        boolean[] closed = {false};
        InputStream data = new ByteArrayInputStream(body) {

            @Override
            public synchronized int read(byte @Nonnull [] b, int off, int len) {
                maxRead[0] = Math.max(maxRead[0], len);
                return super.read(b, off, len);
            }

            @Override
            public void close() throws IOException {
                closed[0] = true;
                super.close();
            }
        };
        try {
            HttpReq req = createDefaultRequest()
                .method("POST")
                .body(data)
                .build();
            HttpResp resp = HttpCaller.newBuilder().bufSize(1).build().request(req);
            assertSuccessfulResponse(resp, "hello, world2!");
            assertTrue(maxRead[0] <= 1);
            assertFalse(closed[0]);
        } finally {
            data.close();
        }
    }

    @Test
    public void testRequestWithProxy() throws Exception {
        Proxy proxy = new Proxy(
            Proxy.Type.HTTP,
            new InetSocketAddress(httpServer.getURI().getHost(), httpServer.getURI().getPort())
        );
        HttpReq req = createDefaultRequest()
            .method("GET")
            .timeout(Duration.ofSeconds(5))
            .build();
        HttpResp resp = HttpKit.request(req, proxy);
        assertSuccessfulResponse(resp, "hello, world2!");
    }

    @Test
    public void testRequestFailure() throws Exception {
        HttpReq req = createDefaultRequest()
            .method("INVALID METHOD")
            .build();
        assertThrows(HttpNetException.class, () -> HttpKit.request(req));
    }

    @Test
    public void testBuilderValidation() {
        assertThrows(IllegalArgumentException.class, () -> HttpReq.newBuilder().build());
        assertThrows(IllegalArgumentException.class, () ->
            createDefaultRequest().timeout(Duration.ZERO)
        );
        assertThrows(IllegalArgumentException.class, () ->
            createDefaultRequest().timeout(Duration.ofSeconds(-1))
        );
        assertThrows(IllegalArgumentException.class, () ->
            HttpCaller.newBuilder().bufSize(0)
        );
        assertThrows(IllegalArgumentException.class, () ->
            HttpCaller.newBuilder().bufSize(-1)
        );
        assertThrows(HttpNetException.class, () ->
            HttpReq.newBuilder().url("://invalid")
        );
        assertThrows(HttpNetException.class, () ->
            HttpKit.buildUrl("bad url", MapKit.toMap())
        );
    }

    @Test
    public void testUrlBuilding() throws Exception {
        String url = TEST_URL + "?" +
            URLEncoder.encode("wd", "UTF-8") + "=" +
            URLEncoder.encode("hello, 中文", "UTF-8").replace("+", "%20") +
            "&" +
            URLEncoder.encode("pn", "UTF-8") + "=" + URLEncoder.encode("0", "UTF-8") +
            "&" +
            URLEncoder.encode("space", "UTF-8") + "=%20";
        assertEquals(
            url,
            HttpKit.buildUrl(
                TEST_URL,
                MapKit.toMap("wd", "hello, 中文", "pn", "0", "space", " ")
            ).toString()
        );
        assertEquals(TEST_URL + "?a=1", HttpKit.buildUrl(TEST_URL, MapKit.toMap("a", "1")).toString());
        assertEquals(TEST_URL, HttpKit.buildUrl(TEST_URL, MapKit.toMap()).toString());
    }

    @Test
    public void testUrlEncoding() throws Exception {
        assertEquals("%20%20%20", HttpKit.encodeUrl("   "));
        assertEquals("%20%20%20", HttpKit.encodeUrl("   ", CharsKit.defaultCharset()));
        assertEquals(TEST_URL, HttpKit.buildUrl(TEST_URL, MapKit.toMap()).toString());
        assertThrows(HttpNetException.class, () -> HttpKit.encodeUrl("abc", ThrowingCharset.SINGLETON));
    }

    @Test
    public void testContentTypeHandling() throws Exception {
        assertNull(HttpKit.contentCharset("no-content"));
        assertNull(HttpKit.contentCharset("text/html; foo=bar"));
        assertNull(HttpKit.contentCharset("text/html; xcharset=UTF-8"));
        assertEquals(StandardCharsets.UTF_8, HttpKit.contentCharset("text/html; charset=UTF-8"));
        assertEquals(StandardCharsets.UTF_8, HttpKit.contentCharset("text/html; CHARSET = utf-8"));
        assertEquals(StandardCharsets.UTF_8, HttpKit.contentCharset("text/html; charset=\"UTF-8\""));
        assertEquals(
            StandardCharsets.ISO_8859_1,
            HttpKit.contentCharset("text/html; charset=ISO-8859-1; charset=UTF-8")
        );
        assertThrows(IllegalCharsetNameException.class, () -> HttpKit.contentCharset("text/html; charset="));
        assertThrows(IllegalCharsetNameException.class, () -> HttpKit.contentCharset("text/html; charset=\"UTF-8"));

        HttpReq req = createDefaultRequest()
            .method("GET")
            .body("no-content")
            .build();
        HttpResp resp = HttpKit.request(req);
        try {
            assertNull(resp.contentType());
            assertNull(resp.bodyCharset());
            assertEquals("hello, world2!", resp.bodyString());
        } finally {
            resp.body().close();
        }
    }

    @Test
    public void testRequestBodyWithInputStream() throws Exception {
        String text = "hello, world!";
        byte[] bytes = text.getBytes(CharsKit.defaultCharset());
        ByteArrayInputStream data = new ByteArrayInputStream(bytes);
        try {
            HttpReq req = createDefaultRequest().method("POST").body(data).build();
            HttpReq.Body body = req.body();
            assertNotNull(body);
            assertEquals(HttpReq.Body.Type.INPUT_STREAM, body.type());
            assertSame(data, body.toInputStream());

            data.reset();
            assertArrayEquals(bytes, IOKit.read(body.toInputStream()));
            data.reset();
            assertEquals(text, body.toText());
            data.reset();
            assertArrayEquals(bytes, body.toByteArray());
            data.reset();
            assertEquals(ByteBuffer.wrap(bytes), body.toByteBuffer());
            data.reset();

            HttpResp resp = HttpKit.request(req, null);
            assertSuccessfulResponse(resp, "hello, world2!");
        } finally {
            data.close();
        }
    }

    @Test
    public void testRequestBodyWithText() throws Exception {
        String text = "hello, world!";
        byte[] bytes = text.getBytes(CharsKit.defaultCharset());
        HttpReq req = createDefaultRequest().method("POST").body(text).build();
        HttpReq.Body body = req.body();
        assertNotNull(body);
        assertEquals(HttpReq.Body.Type.TEXT, body.type());
        assertArrayEquals(bytes, IOKit.read(body.toInputStream()));
        assertEquals(text, body.toText());
        assertArrayEquals(bytes, body.toByteArray());
        assertEquals(ByteBuffer.wrap(bytes), body.toByteBuffer());

        HttpResp resp = HttpKit.request(req, null);
        assertSuccessfulResponse(resp, "hello, world2!");
    }

    @Test
    public void testRequestBodyWithByteArray() throws Exception {
        String text = "hello, world!";
        byte[] bytes = text.getBytes(CharsKit.defaultCharset());
        HttpReq req = createDefaultRequest().method("POST").body(bytes).build();
        HttpReq.Body body = req.body();
        assertNotNull(body);
        assertEquals(HttpReq.Body.Type.BYTE_ARRAY, body.type());
        assertSame(bytes, body.toByteArray());
        assertArrayEquals(bytes, IOKit.read(body.toInputStream()));
        assertEquals(text, body.toText());
        assertEquals(ByteBuffer.wrap(bytes), body.toByteBuffer());

        HttpResp resp = HttpKit.request(req, null);
        assertSuccessfulResponse(resp, "hello, world2!");
    }

    @Test
    public void testRequestBodyWithByteBuffer() throws Exception {
        String text = "hello, world!";
        byte[] bytes = text.getBytes(CharsKit.defaultCharset());
        ByteBuffer buffer = ByteBuffer.wrap(bytes);
        HttpReq req = createDefaultRequest().method("POST").body(buffer).build();
        HttpReq.Body body = req.body();
        assertNotNull(body);
        assertEquals(HttpReq.Body.Type.BYTE_BUFFER, body.type());
        assertSame(buffer, body.toByteBuffer());
        assertEquals(0, buffer.position());

        assertArrayEquals(bytes, IOKit.read(body.toInputStream()));
        assertEquals(bytes.length, buffer.position());
        buffer.rewind();
        assertEquals(text, body.toText());
        assertEquals(bytes.length, buffer.position());
        buffer.rewind();
        assertArrayEquals(bytes, body.toByteArray());
        assertEquals(bytes.length, buffer.position());
        buffer.rewind();

        HttpResp resp = HttpKit.request(req, null);
        assertSuccessfulResponse(resp, "hello, world2!");
    }

    @Test
    public void testEmptyStreamAndBufferBody() throws Exception {
        {
            // empty input stream
            HttpReq req = createDefaultRequest()
                .method("POST")
                .body(new ByteArrayInputStream(new byte[0]))
                .build();
            HttpReq.Body body = req.body();
            assertNotNull(body);
            assertArrayEquals(new byte[0], body.toByteArray());
            assertEquals(ByteBuffer.allocate(0), body.toByteBuffer());
            assertEquals("", body.toText());
            HttpResp resp = HttpKit.request(req);
            assertSuccessfulResponse(resp, "hello, world2!");
            assertNull(requestBody.get());
        }
        {
            // empty byte buffer
            ByteBuffer buffer = ByteBuffer.allocate(0);
            HttpReq req = createDefaultRequest()
                .method("POST")
                .body(buffer)
                .build();
            HttpReq.Body body = req.body();
            assertNotNull(body);
            assertSame(buffer, body.toByteBuffer());
            assertArrayEquals(new byte[0], body.toByteArray());
            assertEquals("", body.toText());
            HttpResp resp = HttpKit.request(req);
            assertSuccessfulResponse(resp, "hello, world2!");
            assertNull(requestBody.get());
        }
    }

    @Test
    public void testHttpNetException() {
        assertThrows(HttpNetException.class, () -> {
            throw new HttpNetException();
        });
        assertThrows(HttpNetException.class, () -> {
            throw new HttpNetException("");
        });
        assertThrows(HttpNetException.class, () -> {
            throw new HttpNetException("", new RuntimeException());
        });
        assertThrows(HttpNetException.class, () -> {
            throw new HttpNetException(new RuntimeException());
        });
        HttpNetException io = new HttpNetException(new IOException());
        assertTrue(io.hasReason(NetException.Reason.IO));
    }

    private String baseUrl() {
        return "http://localhost:" + httpServer.getURI().getPort();
    }

    private HttpReq.Builder createDefaultRequest() {
        return HttpReq.newBuilder()
            .url(baseUrl())
            .headers(MapKit.toMap(
                "X-HEADER", Collections.singletonList("hello!"),
                "X-HEADER2", ArrayKit.list("hello2-1!", "hello2-2!")
            ));
    }

    private void assertRequestHeaders() {
        Map<String, List<String>> headers = requestHeaders.get();
        assertNotNull(headers);
        assertEquals(Collections.singletonList("hello!"), headers.get("X-HEADER"));
        assertEquals(ArrayKit.list("hello2-1!", "hello2-2!"), headers.get("X-HEADER2"));
    }

    private void assertSuccessfulResponse(HttpResp resp, String expectedBody) throws Exception {
        try {
            assertEquals(200, resp.statusCode());
            assertEquals("OK", resp.statusText());
            checkRespHeaders(resp);
            assertThrows(
                UnsupportedOperationException.class,
                () -> resp.headers().put("X-OTHER", Collections.emptyList())
            );
            assertThrows(
                UnsupportedOperationException.class,
                () -> resp.headers().get("X-HEADER").add("value")
            );
            assertEquals(expectedBody, resp.bodyString());
        } finally {
            resp.body().close();
        }
    }

    private void checkRespHeaders(HttpResp resp) {
        assertEquals("HTTP/1.1", resp.protocolVersion());
        String contentType = resp.contentType();
        assertNotNull(contentType);
        assertEquals("text/html;charset=UTF-8".toLowerCase(), contentType.toLowerCase());
        assertEquals(StandardCharsets.UTF_8, resp.bodyCharset());
        assertEquals(Collections.singletonList("hello2!"), resp.headers().get("X-HEADER"));
    }
}
