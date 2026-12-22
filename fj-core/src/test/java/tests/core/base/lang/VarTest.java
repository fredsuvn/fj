package tests.core.base.lang;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import space.sunqian.fj.base.lang.Val;
import space.sunqian.fj.base.lang.Var;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Supplier;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class VarTest {

    @Test
    public void testValGet() {
        assertEquals("foo", Val.of("foo").get());
    }

    @Test
    public void testValNullGet() {
        assertNull(Val.ofNull().get());
    }

    @Test
    public void testValToString() {
        assertEquals("[foo]", Val.of("foo").toString());
    }

    @ParameterizedTest
    @MethodSource("valEqualityCases")
    public void testValEquals(Val<?> val, Object other, boolean expected) {
        assertEquals(expected, val.equals(other));
    }

    private static Stream<Arguments> valEqualityCases() {
        Val<String> val = Val.of("foo");
        return Stream.of(
            Arguments.of(val, val, true),
            Arguments.of(val, Val.of("foo"), true),
            Arguments.of(val, Val.of("bar"), false),
            Arguments.of(val, "foo", false),
            Arguments.of(val, Val.ofNull(), false)
        );
    }

    @Test
    public void testValHashCode() {
        assertEquals("foo".hashCode(), Val.of("foo").hashCode());
    }

    @ParameterizedTest
    @MethodSource("lazyValues")
    public void testLazyValCachesResult(Boolean threadSafe, String expected) {
        AtomicInteger calls = new AtomicInteger();
        Supplier<String> supplier = () -> {
            calls.incrementAndGet();
            return expected;
        };
        Val<String> lazy = threadSafe == null ? Val.ofLazy(supplier) : Val.ofLazy(supplier, threadSafe);
        assertEquals(0, calls.get());
        assertEquals(expected, lazy.get());
        assertEquals(expected, lazy.get());
        assertEquals(1, calls.get());
    }

    private static Stream<Arguments> lazyValues() {
        return Stream.of(null, false, true).flatMap(threadSafe -> Stream.of(
            Arguments.of(threadSafe, "lazy"),
            Arguments.of(threadSafe, null)
        ));
    }

    @Test
    public void testLazyValEquals() {
        AtomicInteger calls = new AtomicInteger();
        Val<String> lazy = Val.ofLazy(() -> {
            calls.incrementAndGet();
            return "foo";
        });
        assertEquals(Val.of("foo"), lazy);
        assertEquals(1, calls.get());
    }

    @Test
    public void testLazyValHashCode() {
        AtomicInteger calls = new AtomicInteger();
        Val<String> lazy = Val.ofLazy(() -> {
            calls.incrementAndGet();
            return "foo";
        });
        assertEquals("foo".hashCode(), lazy.hashCode());
        assertEquals(1, calls.get());
    }

    @Test
    public void testLazyValToString() {
        AtomicInteger calls = new AtomicInteger();
        Val<String> lazy = Val.ofLazy(() -> {
            calls.incrementAndGet();
            return "foo";
        });
        assertEquals("[foo]", lazy.toString());
        assertEquals(1, calls.get());
    }

    @ParameterizedTest
    @MethodSource("lazyFailureModes")
    public void testLazyValFailure(Boolean threadSafe) {
        AtomicInteger calls = new AtomicInteger();
        Supplier<String> supplier = () -> {
            if (calls.getAndIncrement() == 0) {
                throw new IllegalStateException("boom");
            }
            return "ok";
        };
        Val<String> lazy = threadSafe == null ? Val.ofLazy(supplier) : Val.ofLazy(supplier, threadSafe);
        IllegalStateException error = assertThrows(IllegalStateException.class, lazy::get);
        assertEquals("boom", error.getMessage());
        assertEquals("ok", lazy.get());
        assertEquals(2, calls.get());
    }

    private static Stream<Boolean> lazyFailureModes() {
        return Stream.of(null, false, true);
    }

    @Test
    public void testThreadSafeLazyValConcurrent() throws Exception {
        AtomicInteger calls = new AtomicInteger();
        Val<String> lazy = Val.ofLazy(() -> {
            calls.incrementAndGet();
            try {
                Thread.sleep(20);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            return "shared";
        }, true);
        CountDownLatch ready = new CountDownLatch(4);
        CountDownLatch start = new CountDownLatch(1);
        CountDownLatch done = new CountDownLatch(4);
        AtomicReference<String> value = new AtomicReference<>();
        for (int i = 0; i < 4; i++) {
            new Thread(() -> {
                ready.countDown();
                try {
                    start.await();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                }
                value.set(lazy.get());
                done.countDown();
            }).start();
        }
        assertTrue(ready.await(1, TimeUnit.SECONDS));
        start.countDown();
        assertTrue(done.await(1, TimeUnit.SECONDS));
        assertEquals("shared", value.get());
        assertEquals(1, calls.get());
    }

    @Test
    public void testVarSet() {
        Var<String> variable = Var.of("foo");
        assertEquals("foo", variable.get());
        assertSame(variable, variable.set("bar"));
        assertEquals("bar", variable.get());
    }

    @Test
    public void testVarClear() {
        Var<String> variable = Var.of("foo");
        variable.set("bar");
        assertSame(variable, variable.clear());
        assertNull(variable.get());
    }

    @Test
    public void testVarNull() {
        assertNull(Var.ofNull().get());
    }

    @Test
    public void testVarAsVal() {
        Var<String> mutable = Var.of("foo");
        Val<String> readOnly = mutable;
        mutable.set("bar");
        assertEquals("bar", readOnly.get());
        assertEquals(readOnly, mutable);
        assertEquals(mutable, readOnly);
    }

    @Test
    public void testVarClone() {
        Var<String> variable = Var.of("foo");
        Var<String> clone = variable.clone();
        assertNotSame(variable, clone);
        assertEquals(variable, clone);
        clone.set("bar");
        assertEquals("foo", variable.get());
        assertEquals("bar", clone.get());
    }
}
