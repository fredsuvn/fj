package tests.core.base.function;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import space.sunqian.fj.base.function.BooleanCallable;
import space.sunqian.fj.base.function.DoubleCallable;
import space.sunqian.fj.base.function.IntCallable;
import space.sunqian.fj.base.function.LongCallable;

import java.util.concurrent.Callable;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class FunctionTest {

    private static final Exception FAILURE = new Exception("failure");
    private static final BooleanCallable BOOLEAN_CALLABLE = () -> true;
    private static final IntCallable INT_CALLABLE = () -> 66;
    private static final LongCallable LONG_CALLABLE = () -> 66L;
    private static final DoubleCallable DOUBLE_CALLABLE = () -> 66.0;

    @ParameterizedTest
    @MethodSource("primitiveCallables")
    public void testCallAsPrimitive(Callable<?> callable, Object expected) throws Exception {
        assertEquals(expected, callable.call());
    }

    @ParameterizedTest
    @MethodSource("callables")
    public void testCall(Callable<?> callable, Object expected) throws Exception {
        assertEquals(expected, callable.call());
    }

    @ParameterizedTest
    @MethodSource("failingCallables")
    public void testCallableExceptionPropagation(Callable<?> callable) {
        assertSame(FAILURE, assertThrows(Exception.class, callable::call));
    }

    private static Stream<Arguments> primitiveCallables() {
        return Stream.of(
            Arguments.of((Callable<Object>) () -> BOOLEAN_CALLABLE.callAsBoolean(), true),
            Arguments.of((Callable<Object>) () -> INT_CALLABLE.callAsInt(), 66),
            Arguments.of((Callable<Object>) () -> LONG_CALLABLE.callAsLong(), 66L),
            Arguments.of((Callable<Object>) () -> DOUBLE_CALLABLE.callAsDouble(), 66.0)
        );
    }

    private static Stream<Arguments> callables() {
        return Stream.of(
            Arguments.of(BOOLEAN_CALLABLE, true),
            Arguments.of(INT_CALLABLE, 66),
            Arguments.of(LONG_CALLABLE, 66L),
            Arguments.of(DOUBLE_CALLABLE, 66.0)
        );
    }

    private static Stream<Callable<?>> failingCallables() {
        BooleanCallable booleanCallable = () -> {
            throw FAILURE;
        };
        IntCallable intCallable = () -> {
            throw FAILURE;
        };
        LongCallable longCallable = () -> {
            throw FAILURE;
        };
        DoubleCallable doubleCallable = () -> {
            throw FAILURE;
        };
        return Stream.<Callable<?>>of(
            booleanCallable,
            intCallable,
            longCallable,
            doubleCallable
        );
    }
}
