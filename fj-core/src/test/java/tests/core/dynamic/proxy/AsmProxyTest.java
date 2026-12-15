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
import space.sunqian.fj.dynamic.proxy.asm.AsmProxyMaker;
import tests.utils.LotsOfMethods;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class AsmProxyTest {

    @Test
    public void testProxyClass() throws Exception {
        MRef<Integer> counter = MRef.of(0);
        {
            // interface with abstract and default methods
            ProxySpec pc = generateProxy(null, Fj.list(InterA.class), counter);
            InterA target = new InterAImpl();
            InterA proxy = pc.newInstance(target);
            testObjectMethods(proxy, target, counter);
            assertEquals(3, counter.get());
            assertEquals(target.a1("a"), proxy.a1("a"));
            assertEquals(4, counter.get());
            assertEquals(target.a2(), proxy.a2());
            assertEquals(5, counter.get());
            counter.set(0);
        }
        {
            // every parameter and return kind
            ProxySpec pc = generateProxy(null, Fj.list(TypeInter.class), counter);
            TypeImpl target = new TypeImpl();
            TypeInter proxy = pc.newInstance(target);
            assertEquals(target.echoBoolean(true), proxy.echoBoolean(true));
            assertEquals(target.echoByte((byte) 1), proxy.echoByte((byte) 1));
            assertEquals(target.echoChar('2'), proxy.echoChar('2'));
            assertEquals(target.echoShort((short) 3), proxy.echoShort((short) 3));
            assertEquals(target.echoInt(4), proxy.echoInt(4));
            assertEquals(target.echoLong(5L), proxy.echoLong(5L));
            assertEquals(target.echoFloat(6.0F), proxy.echoFloat(6.0F));
            assertEquals(target.echoDouble(7.0), proxy.echoDouble(7.0));
            assertEquals(target.echoString("8"), proxy.echoString("8"));
            assertArrayEquals(target.echoIntArray(new int[]{1, 2}), proxy.echoIntArray(new int[]{1, 2}));
            assertArrayEquals(
                target.echoLongArray(new long[]{3L, 4L}), proxy.echoLongArray(new long[]{3L, 4L})
            );
            assertEquals("x", proxy.generic("x"));
            assertEquals(
                target.echoAll(true, (byte) 1, '2', (short) 3, 4, 5L, 6.0F, 7.0, "8"),
                proxy.echoAll(true, (byte) 1, '2', (short) 3, 4, 5L, 6.0F, 7.0, "8")
            );
            counter.set(0);
        }
        {
            // class proxy with target state
            ProxySpec pc = generateProxy(StateCls.class, Fj.list(), counter);
            StateCls target = new StateCls("target");
            StateCls proxy = pc.newInstance(target);
            assertEquals(target.value(), proxy.value());
            assertEquals("target", proxy.value());
            testObjectMethods(proxy, target, counter);
            counter.set(0);
        }
        {
            // class and interfaces
            ProxySpec pc = generateProxy(CombinedCls.class, Fj.list(InterA.class), counter);
            CombinedCls target = new CombinedCls();
            CombinedCls proxy = pc.newInstance(target);
            assertEquals(target.a1("a"), proxy.a1("a"));
            assertEquals(target.a2(), ((InterA) proxy).a2());
            testObjectMethods(proxy, target, counter);
            counter.set(0);
        }
        {
            // same method from different interfaces
            MRef<Class<?>> invokedOwner = MRef.of(null);
            ProxyMaker proxyMaker = ProxyMaker.byAsm();
            ProxySpec pc = proxyMaker.make(
                null, Fj.list(SameMethodA.class, SameMethodB.class),
                new ProxyHandler() {

                    @Override
                    public boolean needsProxy(@Nonnull Method method) {
                        return method.getDeclaringClass().equals(SameMethodA.class)
                            || method.getDeclaringClass().equals(SameMethodB.class);
                    }

                    @Override
                    public @Nullable Object invoke(
                        @Nonnull Object target,
                        @Nonnull Method method,
                        @Nonnull ProxyInvoker invoker,
                        @Nullable Object @Nonnull ... args
                    ) throws Throwable {
                        invokedOwner.set(method.getDeclaringClass());
                        incrementAndGet(counter);
                        return invoker.invokeSuper(target, args);
                    }
                }
            );
            SameTarget target = new SameTarget();
            SameMethodA proxy = pc.newInstance(target);
            assertEquals(target.ss(66), proxy.ss(66));
            assertEquals(66, proxy.ss(66));
            assertEquals(2, counter.get());
            assertEquals(SameMethodA.class, invokedOwner.get());
            counter.set(0);
        }
        {
            // generated constructors
            ProxySpec pc = generateProxy(StateCls.class, Fj.list(), counter);
            Class<?> pcClass = pc.proxyClass();
            Constructor<?>[] constructors = pcClass.getConstructors();
            assertEquals(1, constructors.length);
            assertEquals(
                Fj.list(constructors[0].getParameterTypes()),
                Fj.list(StateCls.class, ProxyHandler.class, Method[].class)
            );
            assertTrue(Modifier.isPublic(constructors[0].getModifiers()));
            counter.set(0);
        }
    }

    @Test
    public void testProxyInvoker() {
        {
            // invokeSuper
            MRef<Integer> counter = MRef.of(0);
            ProxyHandler handler = new ProxyHandler() {

                @Override
                public boolean needsProxy(@Nonnull Method method) {
                    return method.getDeclaringClass().equals(ClsA.class)
                        || method.getDeclaringClass().equals(DefaultInter.class);
                }

                @Override
                public @Nullable Object invoke(
                    @Nonnull Object target,
                    @Nonnull Method method,
                    @Nonnull ProxyInvoker invoker,
                    @Nullable Object @Nonnull ... args
                ) throws Throwable {
                    incrementAndGet(counter);
                    return invoker.invokeSuper(target, args);
                }
            };
            ProxySpec pc = ProxyMaker.byAsm().make(
                ClsA.class, Fj.list(DefaultInter.class), handler
            );
            class ClaAProxy extends ClsA implements DefaultInter {
            }
            ClaAProxy target = new ClaAProxy();
            ClsA proxy = pc.newInstance(target);
            assertEquals(target.a1("666"), proxy.a1("666"));
            assertEquals(1, counter.get());
            assertEquals(target.defaultInt(999), ((DefaultInter) proxy).defaultInt(999));
            assertEquals(2, counter.get());
        }
        {
            // invoke
            MRef<Integer> counter = MRef.of(0);
            class ClaAProxy extends ClsA implements DefaultInter {
                @Override
                public String a1(String a0) {
                    return super.a1(a0) + "888";
                }

                @Override
                public int defaultInt(int i) {
                    return i + 1;
                }
            }
            ClaAProxy target = new ClaAProxy();
            ProxySpec pc = ProxyMaker.byAsm().make(
                ClsA.class, Fj.list(DefaultInter.class),
                new ProxyHandler() {

                    @Override
                    public boolean needsProxy(@Nonnull Method method) {
                        return method.getDeclaringClass().equals(ClsA.class)
                            || method.getDeclaringClass().equals(DefaultInter.class);
                    }

                    @Override
                    public @Nullable Object invoke(
                        @Nonnull Object target,
                        @Nonnull Method method,
                        @Nonnull ProxyInvoker invoker,
                        @Nullable Object @Nonnull ... args
                    ) throws Throwable {
                        incrementAndGet(counter);
                        return invoker.invoke(target, args);
                    }
                }
            );
            ClsA proxy = pc.newInstance(target);
            assertEquals(target.a1("666"), proxy.a1("666"));
            assertEquals("cls:666888", proxy.a1("666"));
            assertEquals(2, counter.get());
            assertEquals(target.defaultInt(999), ((DefaultInter) proxy).defaultInt(999));
            assertEquals(3, counter.get());
            assertEquals(1000, ((DefaultInter) proxy).defaultInt(999));
            assertEquals(4, counter.get());
        }
        {
            // throws directly
            ProxySpec pc1 = ProxyMaker.byAsm().make(
                ClsA.class, Fj.list(DefaultInter.class),
                new ProxyHandler() {

                    @Override
                    public boolean needsProxy(@Nonnull Method method) {
                        return method.getDeclaringClass().equals(ClsA.class)
                            || method.getDeclaringClass().equals(DefaultInter.class);
                    }

                    @Override
                    public @Nullable Object invoke(
                        @Nonnull Object target,
                        @Nonnull Method method,
                        @Nonnull ProxyInvoker invoker,
                        @Nullable Object @Nonnull ... args
                    ) throws Throwable {
                        throw new ProxyTestException();
                    }
                }
            );
            class ClaAProxy extends ClsA implements DefaultInter {
            }
            ClaAProxy target = new ClaAProxy();
            ClsA a1 = pc1.newInstance(target);
            assertThrows(ProxyTestException.class, () -> a1.a1(""));
            DefaultInter s1 = pc1.newInstance(target);
            assertThrows(ProxyTestException.class, () -> s1.defaultInt(1));
            ProxySpec pc2 = ProxyMaker.byAsm().make(
                ClsA.class, Fj.list(DefaultInter.class),
                new ProxyHandler() {

                    @Override
                    public boolean needsProxy(@Nonnull Method method) {
                        return method.getDeclaringClass().equals(ClsA.class)
                            || method.getDeclaringClass().equals(DefaultInter.class);
                    }

                    @Override
                    public @Nullable Object invoke(
                        @Nonnull Object target,
                        @Nonnull Method method,
                        @Nonnull ProxyInvoker invoker,
                        @Nullable Object @Nonnull ... args
                    ) throws Throwable {
                        return invoker.invokeSuper(target, args);
                    }
                }
            );
            ClsA a2 = pc2.newInstance(target);
            assertThrows(ProxyTestException.class, a2::throwEx);
        }
        {
            // class and interface methods
            ClsD cd = new ClsD();
            ProxySpec pc1 = ProxyMaker.byAsm().make(
                ClsD.class, Fj.list(),
                new ProxyHandler() {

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
                        return invoker.invoke(target, args);
                    }
                }
            );
            ClsD cdp = pc1.newInstance(cd);
            assertEquals(cdp.b3(), cd.b3());
            InterE ie = new ClsE();
            ProxySpec pc3 = ProxyMaker.byAsm().make(
                null, Fj.list(InterE.class),
                new ProxyHandler() {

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
                        return invoker.invokeSuper(target, args);
                    }
                }
            );
            InterE iep = pc3.newInstance(ie);
            assertEquals(iep.ooi(), ie.ooi());
            assertEquals(iep.defaultInt(5), ie.defaultInt(5));
        }
        {
            // invoke filtered
            class F extends ClsA implements InterC {
            }
            ProxyMaker proxyMaker = ProxyMaker.byAsm();
            ProxySpec pc = proxyMaker.make(
                ClsA.class, Fj.list(InterC.class),
                new ProxyHandler() {

                    @Override
                    public boolean needsProxy(@Nonnull Method method) {
                        return !method.getName().startsWith("filtered");
                    }

                    @Override
                    public @Nullable Object invoke(
                        @Nonnull Object target,
                        @Nonnull Method method,
                        @Nonnull ProxyInvoker invoker,
                        @Nullable Object @Nonnull ... args
                    ) throws Throwable {
                        return invoker.invoke(target, args);
                    }
                }
            );
            F target = new F();
            ClsA ca = pc.newInstance(target);
            assertEquals(target.a1("a"), ca.a1("a"));
            assertEquals(target.filteredA(), ca.filteredA());
            InterC<String> ic = pc.newInstance(target);
            assertEquals(target.c1("c"), ic.c1("c"));
            assertEquals(target.filteredC(), ic.filteredC());
        }
    }

    @Test
    public void testAllDelegated() {
        ProxySpec pc = ProxyMaker.byAsm().make(
            null, Fj.list(InterA.class),
            new ProxyHandler() {

                @Override
                public boolean needsProxy(@Nonnull Method method) {
                    return false;
                }

                @Override
                public @Nullable Object invoke(
                    @Nonnull Object target,
                    @Nonnull Method method,
                    @Nonnull ProxyInvoker invoker,
                    @Nullable Object @Nonnull ... args
                ) {
                    throw new AssertionError();
                }
            }
        );
        InterA target = new InterAImpl();
        InterA proxy = pc.newInstance(target);
        assertEquals(target.a1("a"), proxy.a1("a"));
        assertEquals(target.a2(), proxy.a2());
        assertFalse(proxy.equals(""));
        assertEquals(target.hashCode(), proxy.hashCode());
        assertEquals(target.toString(), proxy.toString());
    }

    @Test
    public void testBigParameters() throws Exception {
        MRef<Integer> counter = MRef.of(0);
        ProxySpec pc = generateProxy(LotsOfMethods.class, Fj.list(), counter);
        LotsOfMethods target = new LotsOfMethods();
        LotsOfMethods proxy = pc.newInstance(target);
        List<Method> methods = Fj.stream(target.getClass().getMethods())
            .filter(m -> m.getName().startsWith("instanceMethod") && m.getParameterCount() > 0)
            .collect(Collectors.toList());
        for (Method method : methods) {
            assertEquals(
                method.invoke(target, LotsOfMethods.buildArgsForLotsOfMethods(method)),
                method.invoke(proxy, LotsOfMethods.buildArgsForLotsOfMethods(method))
            );
        }
        counter.set(0);
    }

    @Test
    public void testOverpass() {
        ProxyMaker proxyMaker = ProxyMaker.byAsm();
        ProxySpec pc = proxyMaker.make(
            ClsOverpass3.class, Fj.list(InterOverpass2.class),
            new ProxyHandler() {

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
                    return invoker.invokeSuper(target, args);
                }
            }
        );
        ClsOverpass3 target = new ClsOverpass3();
        ClsOverpass3 proxy = pc.newInstance(target);
        assertEquals(target.ooc(), proxy.ooc());
        ProxySpec ipc = proxyMaker.make(
            null, Fj.list(InterOverpass2.class),
            new ProxyHandler() {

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
                    return invoker.invokeSuper(target, args);
                }
            }
        );
        InterOverpass2 itarget = new InterOverpass2() {
        };
        InterOverpass2 iproxy = ipc.newInstance(itarget);
        assertEquals(itarget.ooi(), iproxy.ooi());
    }

    @Test
    public void testException() {
        assertThrows(AsmProxyMaker.AsmProxyException.class, () ->
            ProxyMaker.byAsm().make(null, Fj.list(), null));
    }

    private ProxySpec generateProxy(Class<?> superclass, List<Class<?>> interfaces, MRef<Integer> counter) {
        ProxyMaker proxyMaker = ProxyMaker.byAsm();
        ProxyHandler proxyHandler = new ProxyHandler() {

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
                return invoker.invokeSuper(target, args);
            }
        };
        ProxySpec spec = proxyMaker.make(superclass, interfaces, proxyHandler);
        assertEquals(spec.proxiedClass(), superclass == null ? Object.class : superclass);
        assertEquals(spec.proxiedInterfaces(), interfaces);
        assertEquals(spec.proxyHandler(), proxyHandler);
        return spec;
    }

    private void testObjectMethods(Object proxy, Object target, MRef<Integer> counter) {
        assertFalse(proxy.equals(""));
        assertEquals(target.hashCode(), proxy.hashCode());
        assertEquals(target.toString(), proxy.toString());
    }

    @Test
    public void testSimple() {
        MRef<Integer> count = MRef.of(0);
        MRef<Boolean> replace = MRef.of(false);
        ProxyHandler handler = createSimpleProxyHandler(count, replace);
        testStringMethod(handler, count, replace);
        testVoidMethod(handler, count, replace);
        testBooleanMethod(handler, count, replace);
        testLongMethod(handler, count, replace);
        testDoubleMethod(handler, count, replace);
        testThrowMethod(handler, count, replace);
    }

    private ProxyHandler createSimpleProxyHandler(MRef<Integer> count, MRef<Boolean> replace) {
        return new ProxyHandler() {
            @Override
            public boolean needsProxy(@Nonnull Method method) {
                return true;
            }

            @Override
            public @Nullable Object invoke(
                @Nonnull Object target, @Nonnull Method method, @Nonnull ProxyInvoker invoker, @Nullable Object @Nonnull ... args
            ) throws Throwable {
                try {
                    beforeInvoking(method, args, target);
                    Object ret = invoker.invokeSuper(target, args);
                    return afterReturning(ret, method, args, target);
                } catch (Throwable ex) {
                    return afterThrowing(ex, method, args, target);
                }
            }

            private void beforeInvoking(
                @Nonnull Method method, @Nullable Object @Nonnull [] args, @Nonnull Object target
            ) throws Throwable {
                if (replace.get()) {
                    args[0] = "b";
                }
                getAndIncrement(count);
            }

            private @Nullable Object afterReturning(
                @Nullable Object result, @Nonnull Method method, @Nullable Object @Nonnull [] args, @Nonnull Object target
            ) throws Throwable {
                if (replace.get()) {
                    assertEquals("b", args[0]);
                } else {
                    assertEquals("a", args[0]);
                }
                getAndIncrement(count);
                return result;
            }

            private @Nullable Object afterThrowing(
                @Nonnull Throwable ex, @Nonnull Method method, @Nullable Object @Nonnull [] args, @Nonnull Object target
            ) {
                if (replace.get()) {
                    assertEquals("b", args[0]);
                } else {
                    assertEquals("a", args[0]);
                }
                getAndIncrement(count);
                Object[] result = (Object[]) args[args.length - 1];
                return result[0];
            }
        };
    }

    private void testStringMethod(ProxyHandler handler, MRef<Integer> count, MRef<Boolean> replace) {
        ProxySpec spec = ProxyMaker.byAsm().make(SimpleCls.class, Collections.emptyList(), handler);
        SimpleCls sc = spec.newInstance(new SimpleCls());
        assertEquals(0, count.get());
        assertEquals(
            "atrue234567.08.0",
            sc.getString("a", true, (byte) 2, '3', (short) 4, 5, 6L, 7.0f, 8.0d)
        );
        assertEquals(2, count.get());
        replace.set(true);
        assertEquals(
            "btrue234567.08.0",
            sc.getString("a", true, (byte) 2, '3', (short) 4, 5, 6L, 7.0f, 8.0d)
        );
        assertEquals(4, count.get());
        count.set(0);
        replace.set(false);
    }

    private void testVoidMethod(ProxyHandler handler, MRef<Integer> count, MRef<Boolean> replace) {
        ProxySpec spec = ProxyMaker.byAsm().make(SimpleCls.class, Collections.emptyList(), handler);
        SimpleCls sc = spec.newInstance(new SimpleCls());
        assertEquals(0, count.get());
        Object[] result = new Object[1];
        sc.getVoid("a", true, (byte) 2, '3', (short) 4, 5, 6L, 7.0f, 8.0d, result);
        assertEquals(
            "atrue234567.08.0",
            result[0]
        );
        assertEquals(2, count.get());
        replace.set(true);
        result[0] = null;
        sc.getVoid("a", true, (byte) 2, '3', (short) 4, 5, 6L, 7.0f, 8.0d, result);
        assertEquals(
            "btrue234567.08.0",
            result[0]
        );
        assertEquals(4, count.get());
        count.set(0);
        replace.set(false);
    }

    private void testBooleanMethod(ProxyHandler handler, MRef<Integer> count, MRef<Boolean> replace) {
        ProxySpec spec = ProxyMaker.byAsm().make(SimpleCls.class, Collections.emptyList(), handler);
        SimpleCls sc = spec.newInstance(new SimpleCls());
        assertEquals(0, count.get());
        assertEquals(
            true,
            sc.getBoolean("a", true, (byte) 2, '3', (short) 4, 5, 6L, 7.0f, 8.0d)
        );
        assertEquals(2, count.get());
        assertEquals(
            false,
            sc.getBoolean("a", false, (byte) 2, '3', (short) 4, 5, 6L, 7.0f, 8.0d)
        );
        assertEquals(4, count.get());
        count.set(0);
        replace.set(false);
    }

    private void testLongMethod(ProxyHandler handler, MRef<Integer> count, MRef<Boolean> replace) {
        ProxySpec spec = ProxyMaker.byAsm().make(SimpleCls.class, Collections.emptyList(), handler);
        SimpleCls sc = spec.newInstance(new SimpleCls());
        assertEquals(0, count.get());
        assertEquals(
            6L,
            sc.getLong("a", true, (byte) 2, '3', (short) 4, 5, 6L, 7.0f, 8.0d)
        );
        assertEquals(2, count.get());
        assertEquals(
            60L,
            sc.getLong("a", true, (byte) 2, '3', (short) 4, 5, 60L, 7.0f, 8.0d)
        );
        assertEquals(4, count.get());
        count.set(0);
        replace.set(false);
    }

    private void testDoubleMethod(ProxyHandler handler, MRef<Integer> count, MRef<Boolean> replace) {
        ProxySpec spec = ProxyMaker.byAsm().make(SimpleCls.class, Collections.emptyList(), handler);
        SimpleCls sc = spec.newInstance(new SimpleCls());
        assertEquals(0, count.get());
        assertEquals(
            8.0,
            sc.getDouble("a", true, (byte) 2, '3', (short) 4, 5, 6L, 7.0f, 8.0d)
        );
        assertEquals(2, count.get());
        assertEquals(
            80.0,
            sc.getDouble("a", true, (byte) 2, '3', (short) 4, 5, 6L, 7.0f, 80.0d)
        );
        assertEquals(4, count.get());
        count.set(0);
        replace.set(false);
    }

    private void testThrowMethod(ProxyHandler handler, MRef<Integer> count, MRef<Boolean> replace) {
        ProxySpec spec = ProxyMaker.byAsm().make(SimpleCls.class, Collections.emptyList(), handler);
        SimpleCls sc = spec.newInstance(new SimpleCls());
        assertEquals(0, count.get());
        Object[] result = new Object[1];
        assertEquals(
            8.0,
            sc.throwDouble("a", true, (byte) 2, '3', (short) 4, 5, 6L, 7.0f, 8.0d, result)
        );
        assertEquals(
            8.0,
            result[0]
        );
        assertEquals(2, count.get());
        count.set(0);
        replace.set(false);
        testDirectThrow();
    }

    private void testDirectThrow() {
        ProxySpec spec2 = ProxyMaker.byAsm().make(SimpleCls.class, Collections.emptyList(), new ProxyHandler() {
            @Override
            public boolean needsProxy(@Nonnull Method method) {
                return true;
            }

            @Override
            public @Nullable Object invoke(
                @Nonnull Object target, @Nonnull Method method, @Nonnull ProxyInvoker invoker, @Nullable Object @Nonnull ... args) {
                throw new ProxyTestException("hello!");
            }
        });
        SimpleCls sc2 = spec2.newInstance(new SimpleCls());
        ProxyTestException ex = assertThrows(ProxyTestException.class, () ->
            sc2.throwDouble("a", true, (byte) 2, '3', (short) 4, 5, 6L, 7.0f, 8.0d, null)
        );
        assertEquals("hello!", ex.getMessage());
    }

    public interface InterA {

        String a1(String a0);

        default String a2() {
            return "a2";
        }
    }

    public static class InterAImpl implements InterA {

        @Override
        public String a1(String a0) {
            return "a1:" + a0;
        }
    }

    public interface TypeInter {

        boolean echoBoolean(boolean v);

        byte echoByte(byte v);

        char echoChar(char v);

        short echoShort(short v);

        int echoInt(int v);

        long echoLong(long v);

        float echoFloat(float v);

        double echoDouble(double v);

        String echoString(String v);

        int[] echoIntArray(int[] v);

        long[] echoLongArray(long[] v);

        <T> T generic(T v);

        String echoAll(
            boolean b, byte y, char c, short s, int i, long l, float f, double d, String str
        );
    }

    public static class TypeImpl implements TypeInter {

        @Override
        public boolean echoBoolean(boolean v) {
            return v;
        }

        @Override
        public byte echoByte(byte v) {
            return v;
        }

        @Override
        public char echoChar(char v) {
            return v;
        }

        @Override
        public short echoShort(short v) {
            return v;
        }

        @Override
        public int echoInt(int v) {
            return v;
        }

        @Override
        public long echoLong(long v) {
            return v;
        }

        @Override
        public float echoFloat(float v) {
            return v;
        }

        @Override
        public double echoDouble(double v) {
            return v;
        }

        @Override
        public String echoString(String v) {
            return v;
        }

        @Override
        public int[] echoIntArray(int[] v) {
            return v;
        }

        @Override
        public long[] echoLongArray(long[] v) {
            return v;
        }

        @Override
        public <T> T generic(T v) {
            return v;
        }

        @Override
        public String echoAll(
            boolean b, byte y, char c, short s, int i, long l, float f, double d, String str
        ) {
            return "" + b + y + c + s + i + l + f + d + str;
        }
    }

    public static class ClsA {

        public String a1(String a0) {
            return "cls:" + a0;
        }

        public String filteredA() {
            return "filteredA";
        }

        protected String cp(String a0) {
            return a0;
        }

        public void throwEx() {
            throw new ProxyTestException();
        }
    }

    public static class StateCls {

        private final String value;

        public StateCls() {
            this("default");
        }

        public StateCls(String value) {
            this.value = value;
        }

        public String value() {
            return value;
        }
    }

    public static class CombinedCls extends ClsA implements InterA {
    }

    public interface InterC<T> {

        default String filteredC() {
            return "filteredC";
        }

        default T c1(T a0) {
            return a0;
        }
    }

    public interface DefaultInter {
        default int defaultInt(int i) {
            return i;
        }
    }

    public static class ClsD implements DefaultInter {
        public String b3() {
            return "b3";
        }
    }

    public interface InterE extends DefaultInter {
        default String ooi() {
            return "ooi";
        }
    }

    public static class ClsE implements InterE {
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

    public static class SameTarget implements SameMethodA, SameMethodB {
        @Override
        public int ss(int i) {
            return i;
        }
    }

    public interface InterOverpass1 {
        default String ooi() {
            return "ooi";
        }
    }

    public interface InterOverpass2 extends InterOverpass1 {
    }

    public static class ClsOverpass1 {
        public String ooc() {
            return "ooc";
        }
    }

    public static class ClsOverpass2 extends ClsOverpass1 {}

    public static class ClsOverpass3 extends ClsOverpass2 {}

    public static class SimpleCls {
        public String getString(String a, boolean p1, byte p2, char p3, short p4, int p5, long p6, float p7, double p8) {
            return a + p1 + p2 + p3 + p4 + p5 + p6 + p7 + p8;
        }

        public void getVoid(String a, boolean p1, byte p2, char p3, short p4, int p5, long p6, float p7, double p8, Object[] result) {
            result[0] = a + p1 + p2 + p3 + p4 + p5 + p6 + p7 + p8;
        }

        public boolean getBoolean(String a, boolean p1, byte p2, char p3, short p4, int p5, long p6, float p7, double p8) {
            return p1;
        }

        public long getLong(String a, boolean p1, byte p2, char p3, short p4, int p5, long p6, float p7, double p8) {
            return p6;
        }

        public double getDouble(String a, boolean p1, byte p2, char p3, short p4, int p5, long p6, float p7, double p8) {
            return p8;
        }

        public double throwDouble(String a, boolean p1, byte p2, char p3, short p4, int p5, long p6, float p7, double p8, Object[] result) {
            result[0] = p8;
            throw new ProxyTestException();
        }
    }

    private static class ProxyTestException extends RuntimeException {

        public ProxyTestException() {
        }

        public ProxyTestException(String msg) {
            super(msg);
        }
    }

    private static int incrementAndGet(MRef<Integer> ref) {
        int value = ref.get() + 1;
        ref.set(value);
        return value;
    }

    private static int getAndIncrement(MRef<Integer> ref) {
        int value = ref.get();
        ref.set(value + 1);
        return value;
    }
}
