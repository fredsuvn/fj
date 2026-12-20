package tests.core.base.lang;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import space.sunqian.fj.base.exception.WrappedException;
import space.sunqian.fj.base.lang.Ret;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class RetTest {

    @Test
    public void testGetValue() {
        assertEquals("foo", Ret.of("foo").get());
    }

    @Test
    public void testGetValueWithHandler() {
        assertEquals("foo", Ret.of("foo").get(error -> "fallback"));
    }

    @Test
    public void testValueToString() {
        assertEquals("[foo]", Ret.of("foo").toString());
    }

    @Test
    public void testGetError() {
        IllegalStateException error = new IllegalStateException("boom");
        Ret<String> ret = Ret.ofThrowable(error);
        assertThrows(WrappedException.class, ret::get);
    }

    @Test
    public void testGetErrorWithHandler() {
        IllegalStateException error = new IllegalStateException("boom");
        Ret<String> ret = Ret.ofThrowable(error);
        assertEquals("fallback", ret.get(e -> "fallback"));
    }

    @Test
    public void testErrorToString() {
        IllegalStateException error = new IllegalStateException("boom");
        Ret<String> ret = Ret.ofThrowable(error);
        assertEquals("[err: " + error + "]", ret.toString());
    }

    @Test
    public void testGetThrowableAsValue() {
        IllegalStateException throwable = new IllegalStateException("value");
        Ret<IllegalStateException> ret = Ret.of(throwable);
        assertEquals(throwable, ret.get());
    }

    @Test
    public void testThrowableAsValueToString() {
        IllegalStateException throwable = new IllegalStateException("value");
        Ret<IllegalStateException> ret = Ret.of(throwable);
        assertEquals("[" + throwable + "]", ret.toString());
    }

    @Test
    public void testGetNullValue() {
        Ret<Object> ret = Ret.of(null);
        assertNull(ret.get());
    }

    @Test
    public void testGetNullValueWithHandler() {
        Ret<Object> ret = Ret.of(null);
        assertNull(ret.get(error -> "fallback"));
    }

    @Test
    public void testNullValueToString() {
        Ret<Object> ret = Ret.of(null);
        assertEquals("[null]", ret.toString());
    }

    @ParameterizedTest
    @MethodSource("equalityCases")
    public void testEquals(Ret<?> ret, Object other, boolean expected) {
        assertEquals(expected, ret.equals(other));
    }

    private static Stream<Arguments> equalityCases() {
        Ret<String> valueRet = Ret.of("foo");
        Throwable error = new IllegalStateException("boom");
        Ret<String> errorRet = Ret.ofThrowable(error);
        return Stream.of(
            Arguments.of(valueRet, valueRet, true),
            Arguments.of(Ret.of("foo"), Ret.of("foo"), true),
            Arguments.of(Ret.of("foo"), Ret.of("bar"), false),
            Arguments.of(Ret.of("foo"), "foo", false),
            Arguments.of(errorRet, errorRet, true),
            Arguments.of(Ret.ofThrowable(error), Ret.ofThrowable(error), true),
            Arguments.of(
                Ret.ofThrowable(error),
                Ret.ofThrowable(new IllegalStateException("boom")),
                false
            ),
            Arguments.of(Ret.ofThrowable(error), Ret.of("foo"), false),
            Arguments.of(Ret.of("foo"), Ret.ofThrowable(error), false)
        );
    }

    @ParameterizedTest
    @MethodSource("equalRets")
    public void testHashCode(Ret<?> ret, Ret<?> equalRet) {
        assertEquals(ret.hashCode(), equalRet.hashCode());
    }

    private static Stream<Arguments> equalRets() {
        Throwable error = new IllegalStateException("boom");
        return Stream.of(
            Arguments.of(Ret.of("foo"), Ret.of("foo")),
            Arguments.of(Ret.ofThrowable(error), Ret.ofThrowable(error))
        );
    }
}
