package tests.core.dynamic.proxy;

import org.junit.jupiter.api.Test;
import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.fj.Fj;
import space.sunqian.fj.base.lang.MRef;
import space.sunqian.fj.dynamic.proxy.ProxyHandler;
import space.sunqian.fj.dynamic.proxy.ProxyInvoker;
import space.sunqian.fj.dynamic.proxy.ProxyMaker;
import space.sunqian.fj.dynamic.proxy.ProxySpec;
import space.sunqian.fj.dynamic.proxy.jdk.JdkProxyMaker;

import java.lang.reflect.Method;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class JdkProxyTest {

    @Test
    public void testJdkProxy() {
        ProxyMaker proxyMaker = ProxyMaker.byJdk();
        MRef<Integer> counter = MRef.of(0);
        String result = "66666";
        testBasicProxy(proxyMaker, counter, result);
        testInvokeWithTarget(proxyMaker, counter);
        testFilteredMethods(proxyMaker, counter);
        testOverpassInterfaces(proxyMaker, counter);
    }

    private void testBasicProxy(ProxyMaker proxyMaker, MRef<Integer> counter, String result) {
        ProxyHandler proxyHandler = createBasicProxyHandler(counter, result);
        ProxySpec spec = proxyMaker.make(
            null, Fj.list(InterA.class, InterB.class, InterC.class), proxyHandler
        );
        assertEquals(Object.class, spec.proxiedClass());
        assertEquals(spec.proxiedInterfaces(), Fj.list(InterA.class, InterB.class, InterC.class));
        assertEquals(spec.proxyHandler(), proxyHandler);
        assertNotNull(spec.proxyClass());
        AllTarget target = new AllTarget();
        InterA a = spec.newInstance(target);
        assertSame(result, a.aa("11", 11));
        assertEquals(1, counter.get());
        InterB b = spec.newInstance(target);
        assertSame(result, b.bb("11", 11));
        assertEquals(2, counter.get());
        InterC c = spec.newInstance(target);
        assertSame(result, c.cc("11", 11));
        assertEquals(3, counter.get());
        counter.set(0);
    }

    private ProxyHandler createBasicProxyHandler(MRef<Integer> counter, String result) {
        return new ProxyHandler() {
            @Override
            public boolean needsProxy(@Nonnull Method method) {
                return true;
            }

            @Override
            public @Nullable Object invoke(
                @Nonnull Object target,
                @Nonnull Method method,
                @Nonnull ProxyInvoker invoker,
                @Nullable Object @Nonnull ... args
            ) throws Throwable {
                incrementAndGet(counter);
                return result;
            }
        };
    }

    private void testInvokeWithTarget(ProxyMaker proxyMaker, MRef<Integer> counter) {
        class Cls implements InterA, InterB, InterC<String> {
            @Override
            public String aa(String a0, int a1) {
                return "777";
            }
        }
        Cls target = new Cls();
        ProxyHandler proxyHandler = new ProxyHandler() {
            @Override
            public boolean needsProxy(@Nonnull Method method) {
                return true;
            }

            @Override
            public @Nullable Object invoke(
                @Nonnull Object proxy,
                @Nonnull Method method,
                @Nonnull ProxyInvoker invoker,
                @Nullable Object @Nonnull ... args
            ) throws Throwable {
                incrementAndGet(counter);
                return invoker.invoke(proxy, args);
            }
        };
        ProxySpec spec = proxyMaker.make(
            null, Fj.list(InterA.class, InterB.class, InterC.class), proxyHandler
        );
        InterA pa2 = spec.newInstance(target);
        assertEquals(target.aa("11", 11), pa2.aa("11", 11));
        counter.set(0);
    }

    private void testFilteredMethods(ProxyMaker proxyMaker, MRef<Integer> counter) {
        class Cls implements InterA, InterB, InterC<String> {
            @Override
            public String aa(String a0, int a1) {
                return "777";
            }
        }
        Cls target = new Cls();
        ProxyHandler proxyHandler = new ProxyHandler() {
            @Override
            public boolean needsProxy(@Nonnull Method method) {
                return !method.getName().startsWith("filtered");
            }

            @Override
            public @Nullable Object invoke(
                @Nonnull Object proxy,
                @Nonnull Method method,
                @Nonnull ProxyInvoker invoker,
                @Nullable Object @Nonnull ... args
            ) throws Throwable {
                incrementAndGet(counter);
                return invoker.invoke(proxy, args);
            }
        };
        ProxySpec spec = proxyMaker.make(
            null, Fj.list(InterA.class, InterB.class, InterC.class), proxyHandler
        );
        InterA paA = spec.newInstance(target);
        InterB paB = spec.newInstance(target);
        InterC paC = spec.newInstance(target);
        assertEquals(target.aa("11", 11), paA.aa("11", 11));
        assertEquals(target.bb("11", 11), paB.bb("11", 11));
        assertEquals(target.cc("11", 11), paC.cc("11", 11));
        counter.set(0);
        assertEquals(paA.filteredA(), target.filteredA());
        assertEquals(paB.filteredB(), target.filteredB());
        assertEquals(paC.filteredC(), target.filteredC());
        assertEquals(0, counter.get());
    }

    private void testOverpassInterfaces(ProxyMaker proxyMaker, MRef<Integer> counter) {
        ProxyHandler proxyHandler = new ProxyHandler() {
            @Override
            public boolean needsProxy(@Nonnull Method method) {
                return true;
            }

            @Override
            public @Nullable Object invoke(
                @Nonnull Object proxy,
                @Nonnull Method method,
                @Nonnull ProxyInvoker invoker,
                @Nullable Object @Nonnull ... args
            ) throws Throwable {
                incrementAndGet(counter);
                return null;
            }
        };
        ProxySpec spec = proxyMaker.make(
            null, Fj.list(InterOverpass1.class, InterOverpass2.class, InterOverpass3.class), proxyHandler
        );
        InterOverpass1 target = new InterOverpass3() {
        };
        InterOverpass1 po = spec.newInstance(target);
        assertNull(po.ooi("11", 11));
        assertEquals(1, counter.get());
        counter.set(0);
    }

    @Test
    public void testInvokeSuper() throws Exception {
        ProxyMaker proxyMaker = ProxyMaker.byJdk();
        MRef<Integer> counter = MRef.of(0);
        SuperInter target = new SuperInter() {
            @Override
            public String si2() {
                return "";
            }
        };
        ProxySpec pc = proxyMaker.make(
            null, Fj.list(SuperInter.class),
            new ProxyHandler() {

                @Override
                public boolean needsProxy(@Nonnull Method method) {
                    return true;
                }

                @Override
                public @Nullable Object invoke(
                    @Nonnull Object proxy,
                    @Nonnull Method method,
                    @Nonnull ProxyInvoker invoker,
                    @Nullable Object @Nonnull ... args
                ) throws Throwable {
                    incrementAndGet(counter);
                    return invoker.invokeSuper(proxy, args);
                }
            }
        );
        SuperInter psi = pc.newInstance(target);
        assertEquals(target.si1(), psi.si1());
        assertEquals(1, counter.get());
        assertEquals(target.si2(), psi.si2());
        assertEquals(2, counter.get());
        counter.set(0);
    }

    @Test
    public void testSameMethod() {
        ProxyMaker proxyMaker = ProxyMaker.byJdk();
        MRef<Integer> counter = MRef.of(0);
        MRef<Boolean> isA = MRef.of(false);
        ProxySpec pc = proxyMaker.make(
            null, Fj.list(SameMethodA.class, SameMethodB.class),
            new ProxyHandler() {

                private boolean encounter = false;

                @Override
                public boolean needsProxy(@Nonnull Method method) {
                    if (method.getDeclaringClass().equals(SameMethodA.class)) {
                        if (encounter) {
                            return true;
                        } else {
                            encounter = true;
                        }
                        isA.set(true);
                        return true;
                    }
                    if (method.getDeclaringClass().equals(SameMethodB.class)) {
                        if (encounter) {
                            return true;
                        } else {
                            encounter = true;
                        }
                        isA.set(false);
                        return true;
                    }
                    return false;
                }

                @Override
                public @Nullable Object invoke(
                    @Nonnull Object proxy,
                    @Nonnull Method method,
                    @Nonnull ProxyInvoker invoker,
                    @Nullable Object @Nonnull ... args
                ) throws Throwable {
                    incrementAndGet(counter);
                    return invoker.invokeSuper(proxy, args);
                }
            }
        );
        SameTarget target = new SameTarget();
        assertEquals(0, counter.get());
        SameMethodA sa = pc.newInstance(target);
        if (isA.get()) {
            assertEquals(66 * 2, sa.ss(66));
        } else {
            assertEquals(66 * 4, sa.ss(66));
        }
        assertEquals(1, counter.get());
        SameMethodA sb = pc.newInstance(target);
        if (isA.get()) {
            assertEquals(66 * 2, sb.ss(66));
        } else {
            assertEquals(66 * 4, sb.ss(66));
        }
        assertEquals(2, counter.get());
        counter.set(0);
    }

    @Test
    public void testObjectMethods() {
        ProxyMaker proxyMaker = ProxyMaker.byJdk();
        AllTarget target = new AllTarget();
        MRef<Integer> counter = MRef.of(0);
        ProxySpec proxiedSpec = proxyMaker.make(
            null, Fj.list(InterA.class),
            new ProxyHandler() {
                @Override
                public boolean needsProxy(@Nonnull Method method) {
                    return true;
                }

                @Override
                public @Nullable Object invoke(
                    @Nonnull Object proxy,
                    @Nonnull Method method,
                    @Nonnull ProxyInvoker invoker,
                    @Nullable Object @Nonnull ... args
                ) throws Throwable {
                    incrementAndGet(counter);
                    return invoker.invokeSuper(proxy, args);
                }
            }
        );
        InterA proxied = proxiedSpec.newInstance(target);
        assertFalse(proxied.equals(""));
        assertEquals(1, counter.get());
        assertEquals(target.hashCode(), proxied.hashCode());
        assertEquals(2, counter.get());
        assertEquals(target.toString(), proxied.toString());
        assertEquals(3, counter.get());
        assertEquals(target.toString(), proxied.toString());
        assertEquals(4, counter.get());
        counter.set(0);

        ProxySpec delegatedSpec = proxyMaker.make(
            null, Fj.list(InterA.class),
            new ProxyHandler() {
                @Override
                public boolean needsProxy(@Nonnull Method method) {
                    return false;
                }

                @Override
                public @Nullable Object invoke(
                    @Nonnull Object proxy,
                    @Nonnull Method method,
                    @Nonnull ProxyInvoker invoker,
                    @Nullable Object @Nonnull ... args
                ) {
                    throw new AssertionError();
                }
            }
        );
        InterA delegated = delegatedSpec.newInstance(target);
        assertFalse(delegated.equals(""));
        assertEquals(target.hashCode(), delegated.hashCode());
        assertEquals(target.toString(), delegated.toString());
        assertEquals(target.toString(), delegated.toString());
        assertEquals(target.aa("1", 2), delegated.aa("1", 2));
    }

    @Test
    public void testException() {
        // JdkProxyMaker.JdkProxyException
        assertThrows(JdkProxyMaker.JdkProxyException.class, () -> {
            throw new JdkProxyMaker.JdkProxyException(new Exception());
        });
    }

    public static class AllTarget implements InterA, InterB, InterC<String> {

        @Override
        public String aa(String a0, int a1) {
            return a0 + a1;
        }
    }

    public static class SameTarget implements SameMethodA, SameMethodB {

        @Override
        public int ss(int i) {
            return i;
        }
    }

    public interface InterA {

        static void staticA() {
        }

        String aa(String a0, int a1);

        default String filteredA() {
            return "filteredA";
        }
    }

    public interface InterB {

        static void staticB() {
        }

        default String bb(String a0, int a1) {
            return a0 + a1;
        }

        default String filteredB() {
            return "filteredB";
        }
    }

    public interface InterC<T> {

        static void staticC() {
        }

        default T cc(T a0, int a1) {
            return a0;
        }

        default String filteredC() {
            return "filteredC";
        }
    }

    public interface InterOverpass1 {
        default String ooi(String a0, int a1) {
            return a0 + a1;
        }
    }

    public interface InterOverpass2 extends InterOverpass1 {}

    public interface InterOverpass3 extends InterOverpass2 {}

    public interface SuperInter {

        default String si1() {
            return "t1";
        }

        String si2();
    }

    public interface SameMethodA {

        default int ss(int i) {
            return i * 2;
        }
    }

    public interface SameMethodB {

        default int ss(int i) {
            return i * 4;
        }
    }

    private static int incrementAndGet(MRef<Integer> ref) {
        int value = ref.get() + 1;
        ref.set(value);
        return value;
    }
}
