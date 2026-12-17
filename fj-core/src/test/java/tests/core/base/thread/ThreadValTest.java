package tests.core.base.thread;

import org.junit.jupiter.api.Test;
import space.sunqian.fj.base.thread.ThreadVal;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

public class ThreadValTest {

    @Test
    public void testInitialValue() throws Exception {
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
    public void testNullInitialValue() {
        ThreadVal<String> val = ThreadVal.ofNull();
        assertNull(val.get());
    }

    @Test
    public void testConstantInitialValue() throws Exception {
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
    public void testRemove() {
        AtomicInteger calls = new AtomicInteger();
        ThreadVal<String> val = ThreadVal.of(() -> "init" + calls.incrementAndGet());
        assertEquals("init1", val.get());
        val.remove();
        assertEquals("init2", val.get());
        assertEquals(2, calls.get());
    }
}
