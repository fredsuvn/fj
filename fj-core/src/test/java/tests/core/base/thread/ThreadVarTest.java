package tests.core.base.thread;

import org.junit.jupiter.api.Test;
import space.sunqian.fj.base.thread.ThreadVal;
import space.sunqian.fj.base.thread.ThreadVar;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

public class ThreadVarTest {

    @Test
    public void testThreadVal() throws Exception {
        {
            // the initializer runs once per thread
            AtomicInteger calls = new AtomicInteger();
            ThreadVal<Thread> val = ThreadVal.of(() -> {
                calls.incrementAndGet();
                return Thread.currentThread();
            });
            assertEquals(0, calls.get());
            assertSame(Thread.currentThread(), val.get());
            assertSame(Thread.currentThread(), val.get());
            assertEquals(1, calls.get());

            AtomicReference<Thread> otherValue = new AtomicReference<>();
            Thread other = new Thread(() -> otherValue.set(val.get()));
            other.start();
            other.join();
            assertSame(other, otherValue.get());
            assertEquals(2, calls.get());
        }
        {
            // the null factory returns null
            ThreadVal<String> val = ThreadVal.ofNull();
            assertNull(val.get());
        }
        {
            // a constant value is shared by all threads and survives remove
            String value = new String("value");
            ThreadVal<String> val = ThreadVal.of(value);
            assertSame(value, val.get());
            val.remove();
            assertSame(value, val.get());

            AtomicReference<String> otherValue = new AtomicReference<>();
            Thread other = new Thread(() -> otherValue.set(val.get()));
            other.start();
            other.join();
            assertSame(value, otherValue.get());
        }
        {
            // remove causes the initializer to run again
            AtomicInteger calls = new AtomicInteger();
            ThreadVal<String> val = ThreadVal.of(() -> "init" + calls.incrementAndGet());
            assertEquals("init1", val.get());
            val.remove();
            assertEquals("init2", val.get());
            assertEquals(2, calls.get());
        }
    }

    @Test
    public void testThreadVar() throws Exception {
        {
            // supplier, constant and null factories provide initial values
            {
                // initializer
                ThreadVar<String> var = ThreadVar.of(() -> "init");
                assertEquals("init", var.get());
            }
            {
                // constant initial value
                ThreadVar<String> var = ThreadVar.of("value");
                assertEquals("value", var.get());
            }
            {
                // null initial value
                ThreadVar<String> var = ThreadVar.ofNull();
                assertNull(var.get());
                var.set("value");
                assertEquals("value", var.get());
                var.remove();
                assertNull(var.get());
            }
        }
        {
            // the initializer runs in each thread
            ThreadVar<Thread> var = ThreadVar.of(() -> Thread.currentThread());
            assertSame(Thread.currentThread(), var.get());

            AtomicReference<Thread> otherValue = new AtomicReference<>();
            Thread other = new Thread(() -> otherValue.set(var.get()));
            other.start();
            other.join();
            assertSame(other, otherValue.get());
        }
        {
            // set, set-null and remove change the current thread value
            {
                // set and remove
                ThreadVar<String> var = ThreadVar.of(() -> "init");
                var.set("value");
                assertEquals("value", var.get());
                var.remove();
                assertEquals("init", var.get());
            }
            {
                // set null
                ThreadVar<String> var = ThreadVar.of(() -> "init");
                var.set(null);
                assertNull(var.get());
            }
        }
        {
            // values are isolated between threads
            ThreadVar<String> var = ThreadVar.of(() -> "init");
            var.set("main");

            AtomicReference<String> otherValue = new AtomicReference<>();
            Thread other = new Thread(() -> otherValue.set(var.get()));
            other.start();
            other.join();

            assertEquals("init", otherValue.get());
            assertEquals("main", var.get());
        }
    }
}
