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
    public void testThreadValInitializerRunsOncePerThread() throws Exception {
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

    @Test
    public void testThreadValNullFactory() {
        ThreadVal<String> val = ThreadVal.ofNull();
        assertNull(val.get());
    }

    @Test
    public void testThreadValConstant() throws Exception {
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

    @Test
    public void testThreadValRemove() {
        AtomicInteger calls = new AtomicInteger();
        ThreadVal<String> val = ThreadVal.of(() -> "init" + calls.incrementAndGet());
        assertEquals("init1", val.get());
        val.remove();
        assertEquals("init2", val.get());
        assertEquals(2, calls.get());
    }

    @Test
    public void testThreadVarOfSupplier() {
        ThreadVar<String> var = ThreadVar.of(() -> "init");
        assertEquals("init", var.get());
    }

    @Test
    public void testThreadVarOfConstant() {
        ThreadVar<String> var = ThreadVar.of("value");
        assertEquals("value", var.get());
    }

    @Test
    public void testThreadVarOfNull() {
        ThreadVar<String> var = ThreadVar.ofNull();
        assertNull(var.get());
        var.set("value");
        assertEquals("value", var.get());
        var.remove();
        assertNull(var.get());
    }

    @Test
    public void testThreadVarInitializerRunsInEachThread() throws Exception {
        ThreadVar<Thread> var = ThreadVar.of(() -> Thread.currentThread());
        assertSame(Thread.currentThread(), var.get());

        AtomicReference<Thread> otherValue = new AtomicReference<>();
        Thread other = new Thread(() -> otherValue.set(var.get()));
        other.start();
        other.join();
        assertSame(other, otherValue.get());
    }

    @Test
    public void testThreadVarSetAndRemove() {
        ThreadVar<String> var = ThreadVar.of(() -> "init");
        var.set("value");
        assertEquals("value", var.get());
        var.remove();
        assertEquals("init", var.get());
    }

    @Test
    public void testThreadVarSetNull() {
        ThreadVar<String> var = ThreadVar.of(() -> "init");
        var.set(null);
        assertNull(var.get());
    }

    @Test
    public void testThreadVarIsolationBetweenThreads() throws Exception {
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
