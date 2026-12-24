package tests.core.object.pool;

import org.junit.jupiter.api.Test;
import space.sunqian.fj.base.lang.Var;
import space.sunqian.fj.collect.SetKit;
import space.sunqian.fj.object.pool.ObjectPoolException;
import space.sunqian.fj.object.pool.SimplePool;

import java.time.Duration;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class PoolTest {

    @Test
    public void testException() {
        assertThrows(ObjectPoolException.class, () -> {throw new ObjectPoolException();});
        assertThrows(ObjectPoolException.class, () -> {throw new ObjectPoolException("");});
        assertThrows(ObjectPoolException.class, () -> {throw new ObjectPoolException("", new RuntimeException());});
        assertThrows(ObjectPoolException.class, () -> {throw new ObjectPoolException(new RuntimeException());});
    }

    @Test
    public void testNormalCase() throws Exception {
        class X {}

        Var<Integer> counter = Var.of(0);
        Var<Integer> destroyCounter = Var.of(0);
        X[] xs = new X[5];
        SimplePool<X> pool = SimplePool.newBuilder()
            .coreSize(2)
            .maxSize(5)
            .idleTimeout(Duration.ofHours(99))
            .supplier(() -> {
                incrementAndGet(counter);
                return new X();
            })
            .destroyer(t -> incrementAndGet(destroyCounter))
            .build();

        assertFalse(pool.isClosed());
        assertEquals(2, counter.get());
        assertEquals(2, pool.size());
        assertEquals(2, pool.idleSize());
        assertEquals(0, pool.activeSize());

        for (int i = 0; i < 5; i++) {
            X obj = pool.get();
            assertNotNull(obj);
            xs[i] = obj;
        }

        assertEquals(5, pool.size());
        assertEquals(0, pool.idleSize());
        assertEquals(5, pool.activeSize());

        pool.clean();
        assertEquals(5, pool.size());
        assertEquals(0, pool.idleSize());
        assertEquals(5, pool.activeSize());
        assertEquals(5, counter.get());

        assertNull(pool.get());
        assertNull(pool.get());
        assertEquals(5, counter.get());

        assertTrue(pool.release(xs[2]));
        assertEquals(1, pool.idleSize());
        assertEquals(4, pool.activeSize());
        assertEquals(5, pool.size());

        assertSame(xs[2], pool.get());
        assertNull(pool.get());

        assertFalse(pool.release(new X()));
        assertEquals(0, pool.idleSize());
        assertEquals(5, pool.activeSize());
        assertEquals(5, pool.size());
        assertNull(pool.get());
        assertEquals(5, counter.get());

        pool.clean();
        Map<X, ? extends Throwable> unreleased = pool.close();

        assertTrue(pool.isClosed());
        assertEquals(0, pool.size());
        assertThrows(ObjectPoolException.class, pool::get);
        assertThrows(ObjectPoolException.class, () -> pool.release(xs[2]));
        assertThrows(ObjectPoolException.class, pool::clean);

        assertTrue(pool.close().isEmpty());
        assertTrue(pool.isClosed());
        assertEquals(0, pool.size());
        assertEquals(SetKit.toSet(xs), SetKit.toSet(unreleased.keySet()));
    }

    @Test
    public void testInitFailed() {
        class X {}

        Var<Integer> counter = Var.of(0);
        X[] xs = new X[5];
        SimplePool<X> pool = SimplePool.newBuilder()
            .coreSize(5)
            .idleTimeout(Duration.ofHours(99).toMillis())
            .supplier(() -> {
                int count = getAndIncrement(counter);
                if (count >= 2) {
                    throw new ObjectPoolException();
                }
                return xs[count] = new X();
            })
            .validator(t -> true)
            .build();

        assertTrue(pool.isClosed());
        assertTrue(pool.close().isEmpty());
        assertNotNull(xs[0]);
        assertNotNull(xs[1]);
        assertNull(xs[2]);
        assertNull(xs[3]);
        assertNull(xs[4]);
    }

    @Test
    public void testInitFailedAndDiscardFailed() {
        class X {}

        Var<Integer> counter = Var.of(0);
        X[] xs = new X[5];
        SimplePool<X> pool = SimplePool.newBuilder()
            .coreSize(5)
            .idleTimeout(Duration.ofHours(99).toMillis())
            .supplier(() -> {
                int count = getAndIncrement(counter);
                if (count >= 2) {
                    throw new ObjectPoolException();
                }
                return xs[count] = new X();
            })
            .destroyer(t -> {throw new ObjectPoolException();})
            .build();

        assertTrue(pool.isClosed());
        assertTrue(pool.close().isEmpty());
        assertNotNull(xs[0]);
        assertNotNull(xs[1]);
        assertNull(xs[2]);
        assertNull(xs[3]);
        assertNull(xs[4]);
    }

    @Test
    public void testDestroyFailed() {
        class X {}

        Var<Integer> counter = Var.of(0);
        X[] xs = new X[5];
        SimplePool<X> pool = SimplePool.newBuilder()
            .coreSize(5)
            .idleTimeout(Duration.ofHours(99))
            .supplier(() -> {
                int count = getAndIncrement(counter);
                if (count >= 2) {
                    throw new ObjectPoolException();
                }
                return xs[count] = new X();
            })
            .validator(t -> true)
            .destroyer(t -> {throw new ObjectPoolException();})
            .build();

        assertTrue(pool.isClosed());
        assertEquals(0, pool.size());
        assertTrue(pool.close().isEmpty());
    }

    @Test
    public void testValidatorFalse() {
        class X {}

        Var<Integer> counter = Var.of(0);
        X[] xs = new X[5];
        SimplePool<X> pool = SimplePool.newBuilder()
            .coreSize(2)
            .idleTimeout(Duration.ofHours(99))
            .supplier(() -> {
                int count = getAndIncrement(counter);
                if (count >= 3) {
                    throw new ObjectPoolException();
                }
                return xs[count] = new X();
            })
            .validator(t -> false)
            .build();

        assertNotNull(xs[0]);
        assertNotNull(xs[1]);
        assertNull(xs[2]);
        X o = pool.get();
        assertNotNull(o);
        assertSame(xs[2], o);
        assertFalse(pool.isClosed());
        assertThrows(ObjectPoolException.class, pool::get);
        assertNull(xs[3]);
        assertNull(xs[4]);
        assertTrue(pool.isClosed());
    }

    @Test
    public void testReleaseValidatorFalse() {
        class X {}

        Var<Integer> counter = Var.of(0);
        SimplePool<X> pool = SimplePool.newBuilder()
            .coreSize(5)
            .idleTimeout(Duration.ofHours(99))
            .supplier(() -> new X())
            .validator(t -> {
                int count = getAndIncrement(counter);
                return count == 0;
            })
            .build();

        assertEquals(5, pool.size());
        X x = pool.get();
        assertNotNull(x);
        assertTrue(pool.release(x));
        assertEquals(4, pool.size());
    }

    @Test
    public void testReleaseError() {
        class X {}

        Var<Integer> counter = Var.of(0);
        SimplePool<X> pool = SimplePool.newBuilder()
            .coreSize(5)
            .idleTimeout(Duration.ofHours(99))
            .supplier(() -> new X())
            .validator(t -> {
                int count = getAndIncrement(counter);
                if (count == 0) {
                    return true;
                } else {
                    throw new ObjectPoolException();
                }
            })
            .build();

        assertEquals(5, pool.size());
        X x = pool.get();
        assertNotNull(x);
        assertThrows(ObjectPoolException.class, () -> pool.release(x));
        assertTrue(pool.isClosed());
        assertEquals(0, pool.size());
        assertTrue(pool.close().isEmpty());
    }

    @Test
    public void testCleanNormal() throws Exception {
        class X {}

        X[] xs = new X[5];
        SimplePool<X> pool = SimplePool.newBuilder()
            .coreSize(1)
            .maxSize(5)
            .idleTimeout(1)
            .supplier(() -> new X())
            .build();

        assertFalse(pool.isClosed());
        for (int i = 0; i < xs.length; i++) {
            X x = pool.get();
            assertNotNull(x);
            xs[i] = x;
        }

        assertEquals(5, pool.size());
        assertEquals(0, pool.idleSize());
        assertEquals(5, pool.activeSize());

        assertTrue(pool.release(xs[0]));
        assertEquals(5, pool.size());
        assertEquals(1, pool.idleSize());
        assertEquals(4, pool.activeSize());

        Thread.sleep(10L);
        pool.clean();
        assertEquals(4, pool.size());
        assertEquals(0, pool.idleSize());
        assertEquals(4, pool.activeSize());

        for (int i = 0; i < xs.length; i++) {
            if (i > 0) {
                assertTrue(pool.release(xs[i]));
            } else {
                assertFalse(pool.release(xs[i]));
            }
        }

        Thread.sleep(10L);
        pool.clean();
        assertEquals(1, pool.size());
        assertEquals(1, pool.idleSize());
        assertEquals(0, pool.activeSize());
        assertFalse(pool.isClosed());
    }

    @Test
    public void testCleanValidatorFalse() {
        class X {}

        Var<Integer> counter = Var.of(0);
        SimplePool<X> pool = SimplePool.newBuilder()
            .coreSize(5)
            .idleTimeout(1)
            .supplier(() -> {
                getAndIncrement(counter);
                return new X();
            })
            .validator(t -> false)
            .build();

        assertFalse(pool.isClosed());
        assertEquals(5, pool.size());
        assertEquals(5, pool.idleSize());
        assertEquals(0, pool.activeSize());
        assertEquals(5, counter.get());

        pool.clean();
        assertEquals(5, pool.size());
        assertEquals(5, pool.idleSize());
        assertEquals(0, pool.activeSize());
        assertEquals(10, counter.get());
    }

    @Test
    public void testCleanNoTimeout() {
        class X {}

        Var<Integer> counter = Var.of(0);
        X[] xs = new X[5];
        SimplePool<X> pool = SimplePool.newBuilder()
            .coreSize(1)
            .maxSize(5)
            .idleTimeout(Duration.ofHours(99))
            .supplier(() -> {
                getAndIncrement(counter);
                return new X();
            })
            .build();

        for (int i = 0; i < xs.length; i++) {
            xs[i] = pool.get();
            assertNotNull(xs[i]);
        }

        for (X x : xs) {
            assertTrue(pool.release(x));
        }

        assertFalse(pool.isClosed());
        assertEquals(5, pool.size());
        assertEquals(5, pool.idleSize());
        assertEquals(0, pool.activeSize());
        assertEquals(5, counter.get());

        pool.clean();
        assertEquals(5, pool.size());
        assertEquals(5, pool.idleSize());
        assertEquals(0, pool.activeSize());
        assertEquals(5, counter.get());
    }

    @Test
    public void testCleanError() {
        class X {}

        Var<Integer> counter = Var.of(0);
        X[] xs = new X[5];
        SimplePool<X> pool = SimplePool.newBuilder()
            .coreSize(5)
            .idleTimeout(Duration.ofHours(99))
            .supplier(() -> {
                int c = getAndIncrement(counter);
                xs[c] = new X();
                return xs[c];
            })
            .validator(t -> {throw new ObjectPoolException();})
            .build();

        for (X value : xs) {
            assertNotNull(value);
        }

        assertFalse(pool.isClosed());
        assertEquals(5, pool.size());
        assertEquals(5, pool.idleSize());
        assertEquals(0, pool.activeSize());
        assertEquals(5, counter.get());

        assertThrows(ObjectPoolException.class, pool::clean);
        assertTrue(pool.isClosed());
        assertEquals(0, pool.size());
        assertEquals(0, pool.idleSize());
        assertEquals(0, pool.activeSize());
        assertEquals(5, counter.get());
        assertTrue(pool.close().isEmpty());
    }

    @Test
    public void testIllegalArguments() {
        assertThrows(IllegalArgumentException.class, () -> SimplePool.newBuilder().coreSize(-1));
        assertThrows(IllegalArgumentException.class, () -> SimplePool.newBuilder().coreSize(10).maxSize(5));
        assertThrows(IllegalArgumentException.class, () -> SimplePool.newBuilder().maxSize(5).coreSize(10));
        assertThrows(IllegalArgumentException.class, () -> SimplePool.newBuilder().idleTimeout(-1));
        assertThrows(IllegalArgumentException.class, () -> SimplePool.newBuilder().idleTimeout(Duration.ofHours(-1)));
        assertThrows(IllegalArgumentException.class, () -> SimplePool.newBuilder().idleTimeout(Duration.ZERO));
        assertThrows(IllegalArgumentException.class, () -> SimplePool.newBuilder().build());
    }

    @Test
    public void testMaxSizeBeforeCoreSize() {
        class X {}

        SimplePool<X> pool = SimplePool.newBuilder()
            .maxSize(5)
            .coreSize(3)
            .supplier(() -> new X())
            .build();

        assertFalse(pool.isClosed());
        assertEquals(3, pool.size());
    }

    @Test
    public void testGetInvalidDestroyFailed() {
        class X {}

        Var<Integer> destroyCount = Var.of(0);
        SimplePool<X> pool = SimplePool.newBuilder()
            .coreSize(1)
            .supplier(() -> new X())
            .validator(x -> false)
            .destroyer(x -> {
                incrementAndGet(destroyCount);
                throw new XException();
            })
            .build();

        assertThrows(ObjectPoolException.class, pool::get);
        assertEquals(1, destroyCount.get());
        assertTrue(pool.isClosed());
    }

    @Test
    public void testCleanInvalidDestroyFailed() {
        class X {}

        Var<Integer> destroyCount = Var.of(0);
        SimplePool<X> pool = SimplePool.newBuilder()
            .coreSize(1)
            .supplier(() -> new X())
            .validator(x -> false)
            .destroyer(x -> {
                incrementAndGet(destroyCount);
                throw new XException();
            })
            .build();

        assertThrows(ObjectPoolException.class, pool::clean);
        assertEquals(1, destroyCount.get());
        assertTrue(pool.isClosed());
    }

    @Test
    public void testCleanTimeoutDestroyFailed() throws Exception {
        class X {}

        Var<Integer> destroyCount = Var.of(0);
        SimplePool<X> pool = SimplePool.newBuilder()
            .coreSize(1)
            .maxSize(2)
            .idleTimeout(1)
            .supplier(() -> new X())
            .destroyer(x -> {
                incrementAndGet(destroyCount);
                throw new XException();
            })
            .build();

        X first = pool.get();
        X second = pool.get();
        assertNotNull(first);
        assertNotNull(second);
        assertTrue(pool.release(first));
        assertTrue(pool.release(second));
        Thread.sleep(10L);

        assertThrows(ObjectPoolException.class, pool::clean);
        assertEquals(2, destroyCount.get());
        assertTrue(pool.isClosed());
    }

    @Test
    public void testClose() {
        class X {}
        {
            SimplePool<X> pool = SimplePool.newBuilder()
                .supplier(() -> new X())
                .build();
            Map<X, ? extends Throwable> unreleased = pool.close();
            assertEquals(1, unreleased.size());
            assertNull(unreleased.values().iterator().next());
            assertTrue(pool.close().isEmpty());
        }
        {
            SimplePool<X> pool = SimplePool.newBuilder()
                .supplier(() -> new X())
                .coreSize(5)
                .maxSize(5)
                .destroyer(x -> {throw new XException();})
                .build();
            Map<X, ? extends Throwable> unreleased = pool.close();
            assertEquals(5, unreleased.size());
            unreleased.forEach((x, e) -> {
                assertInstanceOf(XException.class, e);
            });
            assertTrue(pool.close().isEmpty());
        }
    }

    private static final class XException extends RuntimeException {
    }

    private static int incrementAndGet(Var<Integer> ref) {
        int value = ref.get() + 1;
        ref.set(value);
        return value;
    }

    private static int getAndIncrement(Var<Integer> ref) {
        int value = ref.get();
        ref.set(value + 1);
        return value;
    }
}
