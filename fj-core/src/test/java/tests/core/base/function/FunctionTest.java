package tests.core.base.function;

import org.junit.jupiter.api.Test;
import space.sunqian.fj.base.function.BooleanCallable;
import space.sunqian.fj.base.function.DoubleCallable;
import space.sunqian.fj.base.function.IntCallable;
import space.sunqian.fj.base.function.LongCallable;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class FunctionTest {

    @Test
    public void testBooleanCallable() throws Exception {
        BooleanCallable call = () -> true;
        assertTrue(call.callAsBoolean());
        assertTrue(call.call());
    }

    @Test
    public void testIntCallable() throws Exception {
        IntCallable call = () -> 66;
        assertEquals(66, call.callAsInt());
        assertEquals(66, call.call().intValue());
    }

    @Test
    public void testLongCallable() throws Exception {
        LongCallable call = () -> 66;
        assertEquals(66L, call.callAsLong());
        assertEquals(66L, call.call().longValue());
    }

    @Test
    public void testDoubleCallable() throws Exception {
        DoubleCallable call = () -> 66;
        assertEquals(66.0, call.callAsDouble());
        assertEquals(66.0, call.call().doubleValue());
    }

    @Test
    public void testCallableExceptionPropagation() {
        Exception failure = new Exception("failure");
        BooleanCallable booleanCallable = () -> {
            throw failure;
        };
        assertSame(failure, assertThrows(Exception.class, booleanCallable::call));
        IntCallable intCallable = () -> {
            throw failure;
        };
        assertSame(failure, assertThrows(Exception.class, intCallable::call));
        LongCallable longCallable = () -> {
            throw failure;
        };
        assertSame(failure, assertThrows(Exception.class, longCallable::call));
        DoubleCallable doubleCallable = () -> {
            throw failure;
        };
        assertSame(failure, assertThrows(Exception.class, doubleCallable::call));
    }
}
