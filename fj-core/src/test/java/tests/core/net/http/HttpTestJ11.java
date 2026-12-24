package tests.core.net.http;

import internal.annotation.RequireJdk;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.lang.reflect.Constructor;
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
        ProxySelector selector = proxySelector(proxy);
        assertNotNull(selector);
        assertEquals(Collections.singletonList(proxy), selector.select(URI.create("http://localhost/")));
        assertEquals(proxy.type(), selector.select(URI.create("http://localhost/")).get(0).type());
    }

    @Test
    public void testProxySelectorConnectFailed() throws Exception {
        Proxy proxy = new Proxy(Proxy.Type.HTTP, new InetSocketAddress("127.0.0.1", 8080));
        ProxySelector selector = proxySelector(proxy);
        assertDoesNotThrow(() ->
            selector.connectFailed(URI.create("http://localhost/"), null, new IOException("test"))
        );
    }

    private static ProxySelector proxySelector(Proxy proxy) throws Exception {
        Class<?> selectorClass = Class.forName(
            "space.sunqian.fj.net.http.HttpProviderImplByJ11$FixedProxySelector"
        );
        Constructor<?> constructor = selectorClass.getDeclaredConstructor(Proxy.class);
        constructor.setAccessible(true);
        return (ProxySelector) constructor.newInstance(proxy);
    }
}
