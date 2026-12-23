package tests.core.net.http;

import internal.annotation.RequireJdk;
import org.junit.jupiter.api.Test;
import space.sunqian.fj.net.http.HttpCaller;

import java.io.IOException;
import java.lang.reflect.Field;
import java.net.InetSocketAddress;
import java.net.Proxy;
import java.net.ProxySelector;
import java.net.URI;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@RequireJdk(11)
public class HttpTestJ11 {

    @Test
    public void testProxySelectorPreservesProxyType() throws Exception {
        Proxy proxy = new Proxy(Proxy.Type.HTTP, new InetSocketAddress("127.0.0.1", 8080));
        ProxySelector selector = proxySelector(HttpCaller.newBuilder().proxy(proxy).build());
        assertNotNull(selector);
        assertEquals(Collections.singletonList(proxy), selector.select(URI.create("http://localhost/")));
        assertEquals(proxy.type(), selector.select(URI.create("http://localhost/")).get(0).type());
    }

    @Test
    public void testProxySelectorConnectFailed() throws Exception {
        Proxy proxy = new Proxy(Proxy.Type.HTTP, new InetSocketAddress("127.0.0.1", 8080));
        ProxySelector selector = proxySelector(HttpCaller.newBuilder().proxy(proxy).build());
        assertDoesNotThrow(() ->
            selector.connectFailed(URI.create("http://localhost/"), null, new IOException("test"))
        );
    }

    private static ProxySelector proxySelector(HttpCaller caller) throws Exception {
        Field field = caller.getClass().getDeclaredField("proxySelector");
        field.setAccessible(true);
        return (ProxySelector) field.get(caller);
    }
}
