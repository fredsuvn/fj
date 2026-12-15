package tests.core.dynamic.proxy;

import org.junit.jupiter.api.Test;
import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.fj.Fj;
import space.sunqian.fj.dynamic.proxy.ProxyException;
import space.sunqian.fj.dynamic.proxy.ProxyHandler;
import space.sunqian.fj.dynamic.proxy.ProxyInvoker;
import space.sunqian.fj.dynamic.proxy.ProxyMaker;
import space.sunqian.fj.dynamic.proxy.ProxySpec;

import java.lang.reflect.Method;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class ProxyTest {

    @Test
    public void testProxy() throws Exception {
        testProxyWithMaker(ProxyMaker.byAsm());
        testProxyWithMaker(ProxyMaker.byJdk());
    }

    private void testProxyWithMaker(ProxyMaker maker) throws Exception {
        String result = "ssssssss";
        ProxyHandler handler = createProxyHandler(result);
        ProxySpec spec = maker.make(null, Fj.list(InterA.class), handler);
        InterA target = new InterA() {
            @Override
            public String a1() {
                return "a1-target";
            }
        };
        InterA proxy = spec.newInstance(target);
        testProxyBehavior(proxy, result);
    }

    private ProxyHandler createProxyHandler(String result) {
        return new ProxyHandler() {
            @Override
            public boolean needsProxy(@Nonnull Method method) {
                return !method.getName().equals("a1");
            }

            @Override
            public @Nonnull Object invoke(
                @Nonnull Object proxy,
                @Nonnull Method method,
                @Nonnull ProxyInvoker invoker,
                @Nullable Object @Nonnull ... args
            ) throws Throwable {
                return result;
            }
        };
    }

    private void testProxyBehavior(InterA proxy, String result) {
        assertEquals("a1-target", proxy.a1());
        assertSame(proxy.a2(), result);
    }

    @Test
    public void testProxyException() {
        assertThrows(ProxyException.class, () -> {throw new ProxyException();});
        assertThrows(ProxyException.class, () -> {throw new ProxyException("");});
        assertThrows(ProxyException.class, () -> {throw new ProxyException("", new RuntimeException());});
        assertThrows(ProxyException.class, () -> {throw new ProxyException(new RuntimeException());});
    }

    public interface InterA {

        String a1();

        default String a2() {
            return "a2";
        }
    }
}
