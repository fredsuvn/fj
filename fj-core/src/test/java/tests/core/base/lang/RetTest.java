package tests.core.base.lang;

import org.junit.jupiter.api.Test;
import space.sunqian.fj.base.exception.WrappedException;
import space.sunqian.fj.base.lang.Ret;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class RetTest {

    @Test
    public void testValue() {
        Ret<String> ret = Ret.of("foo");
        assertEquals("foo", ret.get());
        assertEquals("foo", ret.get(error -> "fallback"));
        assertEquals("[foo]", ret.toString());
    }

    @Test
    public void testError() {
        IllegalStateException error = new IllegalStateException("boom");
        Ret<String> ret = Ret.ofThrowable(error);
        assertThrows(WrappedException.class, ret::get);
        assertEquals("fallback", ret.get(e -> "fallback"));
        assertEquals("[err: " + error + "]", ret.toString());
    }

    @Test
    public void testThrowableAsValue() {
        IllegalStateException throwable = new IllegalStateException("value");
        Ret<IllegalStateException> ret = Ret.of(throwable);
        assertEquals(throwable, ret.get());
        assertEquals("[" + throwable + "]", ret.toString());
    }

    @Test
    public void testNullValue() {
        Ret<Object> ret = Ret.of(null);
        assertNull(ret.get());
        assertNull(ret.get(error -> "fallback"));
        assertEquals("[null]", ret.toString());
    }

    @Test
    public void testEquality() {
        Ret<String> ret = Ret.of("foo");
        assertEquals(ret, ret);
        assertEquals(Ret.of("foo"), Ret.of("foo"));
        assertEquals(Ret.of("foo").hashCode(), Ret.of("foo").hashCode());
        assertNotEquals(Ret.of("foo"), Ret.of("bar"));
        assertNotEquals(Ret.of("foo"), "foo");
        Throwable error = new IllegalStateException("boom");
        Ret<String> errorRet = Ret.ofThrowable(error);
        assertEquals(errorRet, errorRet);
        assertEquals(Ret.ofThrowable(error), Ret.ofThrowable(error));
        assertEquals(Ret.ofThrowable(error).hashCode(), Ret.ofThrowable(error).hashCode());
        assertNotEquals(Ret.ofThrowable(error), Ret.ofThrowable(new IllegalStateException("boom")));
        assertNotEquals(Ret.ofThrowable(error), Ret.of("foo"));
        assertNotEquals(Ret.of("foo"), Ret.ofThrowable(error));
    }
}
