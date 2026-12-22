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
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class RetTest {

    @Test
    public void testValue() {
        Ret<String> ret = Ret.of("foo");
        {
            // get returns the value
            assertEquals("foo", ret.get());
        }
        {
            // get with handler returns the value
            assertEquals("foo", ret.get(error -> "fallback"));
        }
        {
            // toString shows the value
            assertEquals("[foo]", ret.toString());
        }
    }

    @Test
    public void testError() {
        IllegalStateException error = new IllegalStateException("boom");
        Ret<String> ret = Ret.ofThrowable(error);
        {
            // get throws the wrapped error
            WrappedException thrown = assertThrows(WrappedException.class, ret::get);
            assertSame(error, thrown.getCause());
        }
        {
            // get with handler receives the original error
            IllegalStateException[] received = new IllegalStateException[1];
            assertEquals("fallback", ret.get(e -> {
                received[0] = (IllegalStateException) e;
                return "fallback";
            }));
            assertSame(error, received[0]);
        }
        {
            // toString shows the error
            assertEquals("[err: " + error + "]", ret.toString());
        }
    }

    @Test
    public void testThrowableAsValue() {
        IllegalStateException throwable = new IllegalStateException("value");
        Ret<IllegalStateException> ret = Ret.of(throwable);
        {
            // a throwable passed as value is returned as a value
            assertSame(throwable, ret.get());
        }
        {
            // toString shows it as a value
            assertEquals("[" + throwable + "]", ret.toString());
        }
    }

    @Test
    public void testNullValue() {
        Ret<Object> ret = Ret.of(null);
        {
            // get returns null
            assertNull(ret.get());
        }
        {
            // get with handler returns null
            assertNull(ret.get(error -> "fallback"));
        }
        {
            // toString shows null as a value
            assertEquals("[null]", ret.toString());
        }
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
