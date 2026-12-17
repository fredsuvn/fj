package tests.core.base.lang;

import org.junit.jupiter.api.Test;
import space.sunqian.fj.base.lang.Val;
import space.sunqian.fj.base.lang.Var;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class VarTest {

    @Test
    public void testVal() {
        {
            // value and null value
            Val<String> value = Val.of("foo");
            assertEquals("foo", value.get());
            assertNull(Val.ofNull().get());
            assertEquals("[foo]", value.toString());
        }
        {
            // equality and hash code
            Val<String> value = Val.of("foo");
            assertEquals(value, value);
            assertEquals(Val.of("foo"), Val.of("foo"));
            assertEquals("foo".hashCode(), value.hashCode());
            assertNotEquals(Val.of("foo"), Val.of("bar"));
            assertNotEquals(Val.of("foo"), "foo");
            assertNotEquals(Val.of("foo"), Val.ofNull());
        }
    }

    @Test
    public void testLazyVal() {
        {
            // the supplier runs once on first access and the result is cached
            AtomicInteger calls = new AtomicInteger();
            Val<String> lazy = Val.ofLazy(() -> {
                calls.incrementAndGet();
                return "lazy";
            });
            assertEquals(0, calls.get());
            assertEquals("lazy", lazy.get());
            assertEquals("lazy", lazy.get());
            assertEquals(1, calls.get());
        }
        {
            // a null result is cached too
            AtomicInteger calls = new AtomicInteger();
            Val<String> lazy = Val.ofLazy(() -> {
                calls.incrementAndGet();
                return null;
            });
            assertNull(lazy.get());
            assertNull(lazy.get());
            assertEquals(1, calls.get());
        }
        {
            // lazy values use the same value semantics as other references
            AtomicInteger calls = new AtomicInteger();
            Val<String> lazy = Val.ofLazy(() -> {
                calls.incrementAndGet();
                return "foo";
            });
            assertEquals(Val.of("foo"), lazy);
            assertEquals("foo".hashCode(), lazy.hashCode());
            assertEquals("[foo]", lazy.toString());
            assertEquals(1, calls.get());
        }
        {
            // the two-argument overload can explicitly keep the non-thread-safe behavior
            Val<String> lazy = Val.ofLazy(() -> "lazy", false);
            assertEquals("lazy", lazy.get());
            assertEquals("lazy", lazy.get());
        }
    }

    @Test
    public void testLazyValFailure() {
        AtomicInteger calls = new AtomicInteger();
        Val<String> lazy = Val.ofLazy(() -> {
            if (calls.getAndIncrement() == 0) {
                throw new IllegalStateException("boom");
            }
            return "ok";
        });
        IllegalStateException error = assertThrows(IllegalStateException.class, lazy::get);
        assertEquals("boom", error.getMessage());
        assertEquals("ok", lazy.get());
        assertEquals(2, calls.get());
    }

    @Test
    public void testThreadSafeLazyVal() throws Exception {
        {
            AtomicInteger calls = new AtomicInteger();
            Val<String> lazy = Val.ofLazy(() -> {
                calls.incrementAndGet();
                return "safe";
            }, true);
            assertEquals(0, calls.get());
            assertEquals("safe", lazy.get());
            assertEquals("safe", lazy.get());
            assertEquals(1, calls.get());
        }
        {
            AtomicInteger calls = new AtomicInteger();
            Val<String> lazy = Val.ofLazy(() -> {
                calls.incrementAndGet();
                return null;
            }, true);
            assertNull(lazy.get());
            assertNull(lazy.get());
            assertEquals(1, calls.get());
        }
        {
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
    }

    @Test
    public void testThreadSafeLazyValFailure() {
        AtomicInteger calls = new AtomicInteger();
        Val<String> lazy = Val.ofLazy(() -> {
            if (calls.getAndIncrement() == 0) {
                throw new IllegalStateException("boom");
            }
            return "ok";
        }, true);
        IllegalStateException error = assertThrows(IllegalStateException.class, lazy::get);
        assertEquals("boom", error.getMessage());
        assertEquals("ok", lazy.get());
        assertEquals(2, calls.get());
    }

    @Test
    public void testVar() {
        {
            // set and clear
            Var<String> variable = Var.of("foo");
            assertEquals("foo", variable.get());
            assertSame(variable, variable.set("bar"));
            assertEquals("bar", variable.get());
            assertSame(variable, variable.clear());
            assertNull(variable.get());
        }
        {
            // null initial value
            Var<String> variable = Var.ofNull();
            assertNull(variable.get());
        }
        {
            // mutable variable viewed as a read-only value
            Var<String> mutable = Var.of("foo");
            Val<String> readOnly = mutable;
            mutable.set("bar");
            assertEquals("bar", readOnly.get());
            assertEquals(readOnly, mutable);
            assertEquals(mutable, readOnly);
        }
        {
            // clone keeps an independent value
            Var<String> variable = Var.of("foo");
            Var<String> clone = variable.clone();
            assertNotSame(variable, clone);
            assertEquals(variable, clone);
            clone.set("bar");
            assertEquals("foo", variable.get());
            assertEquals("bar", clone.get());
        }
    }
}
