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
        ThreadVar<String> var = ThreadVar.of(thread -> "init");
        assertEquals("init", var.get());
    }

    @Test
    public void testInitializerReceivesThread() {
        AtomicReference<Thread> seen = new AtomicReference<>();
        ThreadVar<String> var = ThreadVar.of(thread -> {
            seen.set(thread);
            return "value";
        });
        assertEquals("value", var.get());
        assertSame(Thread.currentThread(), seen.get());
    }

    @Test
    public void testSetAndRemove() {
        ThreadVar<String> var = ThreadVar.of(thread -> "init");
        var.set("value");
        assertEquals("value", var.get());
        var.remove();
        assertEquals("init", var.get());
    }

    @Test
    public void testNullValue() {
        ThreadVar<String> var = ThreadVar.of(thread -> "init");
        var.set(null);
        assertNull(var.get());
    }

    @Test
    public void testThreadIsolation() throws Exception {
        ThreadVar<String> var = ThreadVar.of(thread -> "init");
        var.set("main");

        AtomicReference<String> otherValue = new AtomicReference<>();
        Thread other = new Thread(() -> otherValue.set(var.get()));
        other.start();
        other.join();

        assertEquals("init", otherValue.get());
        assertEquals("main", var.get());
    }
}
