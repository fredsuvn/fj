package tests.core.base.thread;

import org.junit.jupiter.api.Test;
import space.sunqian.fj.base.thread.ThreadVar;

import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

public class ThreadVarTest {

    @Test
    public void testInitialValue() {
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

    @Test
    public void testInitializerRunsInCurrentThread() throws Exception {
        ThreadVar<Thread> var = ThreadVar.of(() -> Thread.currentThread());
        assertSame(Thread.currentThread(), var.get());

        AtomicReference<Thread> otherValue = new AtomicReference<>();
        Thread other = new Thread(() -> otherValue.set(var.get()));
        other.start();
        other.join();
        assertSame(other, otherValue.get());
    }

    @Test
    public void testSetAndRemove() {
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

    @Test
    public void testThreadIsolation() throws Exception {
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
