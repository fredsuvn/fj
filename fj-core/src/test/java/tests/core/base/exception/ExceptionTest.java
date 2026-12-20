package tests.core.base.exception;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import space.sunqian.fj.base.exception.FjException;
import space.sunqian.fj.base.exception.FjRuntimeException;
import space.sunqian.fj.base.exception.ThrowKit;
import space.sunqian.fj.base.exception.UnknownArrayTypeException;
import space.sunqian.fj.base.exception.UnknownPrimitiveTypeException;
import space.sunqian.fj.base.exception.UnknownTypeException;
import space.sunqian.fj.base.exception.UnreachableCodeException;
import space.sunqian.fj.base.exception.UnsupportedEnvException;
import space.sunqian.fj.base.exception.WaitException;
import space.sunqian.fj.base.exception.WrappedException;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeoutException;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class ExceptionTest {

    private static final RuntimeException CAUSE = new RuntimeException("cause");

    @Test
    public void testThrowKitToString() throws Exception {
        Exception exception = new Exception("boom");
        String expected;
        try (StringWriter writer = new StringWriter(); PrintWriter printer = new PrintWriter(writer)) {
            exception.printStackTrace(printer);
            printer.flush();
            expected = writer.toString();
        }
        assertEquals(expected, ThrowKit.toString(exception));
    }

    @ParameterizedTest
    @MethodSource("defaultConstructors")
    public void testDefaultConstructor(Supplier<Exception> constructor) {
        Exception exception = constructor.get();
        assertNull(exception.getMessage());
        assertNull(exception.getCause());
    }

    @ParameterizedTest
    @MethodSource("messageConstructors")
    public void testMessageConstructor(Supplier<Exception> constructor) {
        Exception exception = constructor.get();
        assertEquals("message", exception.getMessage());
        assertNull(exception.getCause());
    }

    @ParameterizedTest
    @MethodSource("messageAndCauseConstructors")
    public void testMessageAndCauseConstructor(Supplier<Exception> constructor) {
        Exception exception = constructor.get();
        assertEquals("message", exception.getMessage());
        assertSame(CAUSE, exception.getCause());
    }

    @ParameterizedTest
    @MethodSource("causeConstructors")
    public void testCauseConstructor(Supplier<Exception> constructor) {
        Exception exception = constructor.get();
        assertEquals(CAUSE.toString(), exception.getMessage());
        assertSame(CAUSE, exception.getCause());
    }

    private static Stream<Supplier<Exception>> defaultConstructors() {
        return Stream.<Supplier<Exception>>of(
            FjException::new,
            FjRuntimeException::new,
            UnreachableCodeException::new,
            UnsupportedEnvException::new
        );
    }

    private static Stream<Supplier<Exception>> messageConstructors() {
        return Stream.<Supplier<Exception>>of(
            () -> new FjException("message"),
            () -> new FjRuntimeException("message"),
            () -> new UnreachableCodeException("message"),
            () -> new UnsupportedEnvException("message")
        );
    }

    private static Stream<Supplier<Exception>> messageAndCauseConstructors() {
        return Stream.<Supplier<Exception>>of(
            () -> new FjException("message", CAUSE),
            () -> new FjRuntimeException("message", CAUSE),
            () -> new UnreachableCodeException("message", CAUSE),
            () -> new UnsupportedEnvException("message", CAUSE)
        );
    }

    private static Stream<Supplier<Exception>> causeConstructors() {
        return Stream.<Supplier<Exception>>of(
            () -> new FjException(CAUSE),
            () -> new FjRuntimeException(CAUSE),
            () -> new UnreachableCodeException(CAUSE),
            () -> new UnsupportedEnvException(CAUSE)
        );
    }

    @Test
    public void testWaitExceptionDefaultConstructor() {
        WaitException exception = new WaitException();
        assertNull(exception.getMessage());
        assertNull(exception.getCause());
        assertEquals(WaitException.Reason.OTHER, exception.reason());
    }

    @Test
    public void testWaitExceptionMessageConstructor() {
        WaitException exception = new WaitException("message");
        assertEquals("message", exception.getMessage());
        assertNull(exception.getCause());
        assertEquals(WaitException.Reason.OTHER, exception.reason());
    }

    @Test
    public void testWaitExceptionMessageAndCauseConstructor() {
        WaitException exception = new WaitException("message", CAUSE);
        assertEquals("message", exception.getMessage());
        assertSame(CAUSE, exception.getCause());
        assertEquals(WaitException.Reason.OTHER, exception.reason());
    }

    @Test
    public void testWaitExceptionCauseConstructor() {
        WaitException exception = new WaitException(CAUSE);
        assertEquals(CAUSE.toString(), exception.getMessage());
        assertSame(CAUSE, exception.getCause());
        assertEquals(WaitException.Reason.OTHER, exception.reason());
    }

    @Test
    public void testWaitExceptionReasonConstructor() {
        WaitException exception = new WaitException(WaitException.Reason.TIMEOUT);
        assertNull(exception.getMessage());
        assertNull(exception.getCause());
        assertEquals(WaitException.Reason.TIMEOUT, exception.reason());
    }

    @Test
    public void testWaitExceptionReasonAndCauseConstructor() {
        WaitException exception = new WaitException(WaitException.Reason.INTERRUPTED, CAUSE);
        assertSame(CAUSE, exception.getCause());
        assertEquals(WaitException.Reason.INTERRUPTED, exception.reason());
    }

    @ParameterizedTest
    @MethodSource("causesAndReasons")
    public void testWaitExceptionReasonDerivedFromCause(Throwable cause, WaitException.Reason expected) {
        assertEquals(expected, new WaitException(cause).reason());
        assertEquals(expected, new WaitException("message", cause).reason());
    }

    private static Stream<Arguments> causesAndReasons() {
        return Stream.of(
            Arguments.of(new CancellationException(), WaitException.Reason.CANCELLED),
            Arguments.of(
                new ExecutionException(new RuntimeException()),
                WaitException.Reason.EXECUTION_FAILED
            ),
            Arguments.of(new InterruptedException(), WaitException.Reason.INTERRUPTED),
            Arguments.of(new TimeoutException(), WaitException.Reason.TIMEOUT),
            Arguments.of(new RuntimeException(), WaitException.Reason.OTHER)
        );
    }

    @Test
    public void testWaitExceptionExplicitReasonKeepsCauseClassification() {
        WaitException exception = new WaitException(WaitException.Reason.OTHER, new TimeoutException());
        assertTrue(exception.isCausedByTimeout());
        assertTrue(exception.hasReason(WaitException.Reason.OTHER));
    }

    @Test
    public void testWaitExceptionHasReason() {
        WaitException exception = new WaitException(WaitException.Reason.TIMEOUT);
        assertTrue(exception.hasReason(WaitException.Reason.TIMEOUT));
        assertFalse(exception.hasReason(WaitException.Reason.OTHER));
    }

    @ParameterizedTest
    @MethodSource("causePredicates")
    public void testWaitExceptionIsCausedBy(
        Throwable cause, Predicate<WaitException> predicate, boolean expected
    ) {
        assertEquals(expected, predicate.test(new WaitException(cause)));
    }

    private static Stream<Arguments> causePredicates() {
        return Stream.of(
            Arguments.of(
                new CancellationException(),
                (Predicate<WaitException>) WaitException::isCausedByCancellation,
                true
            ),
            Arguments.of(
                new ExecutionException(new RuntimeException()),
                (Predicate<WaitException>) WaitException::isCausedByExecution,
                true
            ),
            Arguments.of(
                new InterruptedException(),
                (Predicate<WaitException>) WaitException::isCausedByInterruption,
                true
            ),
            Arguments.of(
                new TimeoutException(),
                (Predicate<WaitException>) WaitException::isCausedByTimeout,
                true
            ),
            Arguments.of(
                (Throwable) null,
                (Predicate<WaitException>) WaitException::isCausedByCancellation,
                false
            ),
            Arguments.of(
                (Throwable) null,
                (Predicate<WaitException>) WaitException::isCausedByExecution,
                false
            ),
            Arguments.of(
                (Throwable) null,
                (Predicate<WaitException>) WaitException::isCausedByInterruption,
                false
            ),
            Arguments.of(
                (Throwable) null,
                (Predicate<WaitException>) WaitException::isCausedByTimeout,
                false
            ),
            Arguments.of(
                new RuntimeException(),
                (Predicate<WaitException>) WaitException::isCausedByTimeout,
                false
            )
        );
    }

    @ParameterizedTest
    @MethodSource("unknownTypeExceptions")
    public void testUnknownTypeExceptionMessage(Exception exception, String expected) {
        assertEquals(expected, exception.getMessage());
    }

    private static Stream<Arguments> unknownTypeExceptions() {
        return Stream.of(
            Arguments.of(
                new UnknownTypeException(Object.class),
                "Unknown type: " + Object.class + "."
            ),
            Arguments.of(
                new UnknownTypeException(Object.class, "keyword"),
                "Unknown keyword type: " + Object.class + "."
            ),
            Arguments.of(
                new UnknownTypeException("unknown.type"),
                "Unknown type: unknown.type."
            ),
            Arguments.of(
                new UnknownArrayTypeException(Object.class),
                "Unknown array type: " + Object.class + "."
            ),
            Arguments.of(
                new UnknownPrimitiveTypeException(Object.class),
                "Unknown primitive type: " + Object.class + "."
            )
        );
    }

    @Test
    public void testWrappedException() {
        assertSame(CAUSE, new WrappedException(CAUSE).getCause());
    }
}
