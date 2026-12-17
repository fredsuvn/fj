package tests.core.base.exception;

import org.junit.jupiter.api.Test;
import space.sunqian.fj.base.exception.WaitException;
import space.sunqian.fj.base.exception.FjException;
import space.sunqian.fj.base.exception.FjRuntimeException;
import space.sunqian.fj.base.exception.ThrowKit;
import space.sunqian.fj.base.exception.UnknownArrayTypeException;
import space.sunqian.fj.base.exception.UnknownPrimitiveTypeException;
import space.sunqian.fj.base.exception.UnknownTypeException;
import space.sunqian.fj.base.exception.UnreachableCodeException;
import space.sunqian.fj.base.exception.UnsupportedEnvException;
import space.sunqian.fj.base.exception.WrappedException;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeoutException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class ExceptionTest {

    @Test
    public void testThrowKit() throws Exception {
        Exception exception = new Exception("boom");
        String expected;
        try (StringWriter writer = new StringWriter(); PrintWriter printer = new PrintWriter(writer)) {
            exception.printStackTrace(printer);
            printer.flush();
            expected = writer.toString();
        }
        assertEquals(expected, ThrowKit.toString(exception));
    }

    @Test
    public void testFjException() {
        RuntimeException cause = new RuntimeException("cause");
        {
            // no message and no cause
            FjException exception = new FjException();
            assertNull(exception.getMessage());
            assertNull(exception.getCause());
        }
        {
            // message only
            FjException exception = new FjException("message");
            assertEquals("message", exception.getMessage());
            assertNull(exception.getCause());
        }
        {
            // message and cause
            FjException exception = new FjException("message", cause);
            assertEquals("message", exception.getMessage());
            assertSame(cause, exception.getCause());
        }
        {
            // cause only
            FjException exception = new FjException(cause);
            assertEquals(cause.toString(), exception.getMessage());
            assertSame(cause, exception.getCause());
        }
    }

    @Test
    public void testFjRuntimeException() {
        RuntimeException cause = new RuntimeException("cause");
        {
            // no message and no cause
            FjRuntimeException exception = new FjRuntimeException();
            assertNull(exception.getMessage());
            assertNull(exception.getCause());
        }
        {
            // message only
            FjRuntimeException exception = new FjRuntimeException("message");
            assertEquals("message", exception.getMessage());
            assertNull(exception.getCause());
        }
        {
            // message and cause
            FjRuntimeException exception = new FjRuntimeException("message", cause);
            assertEquals("message", exception.getMessage());
            assertSame(cause, exception.getCause());
        }
        {
            // cause only
            FjRuntimeException exception = new FjRuntimeException(cause);
            assertEquals(cause.toString(), exception.getMessage());
            assertSame(cause, exception.getCause());
        }
    }

    @Test
    public void testUnreachableCodeException() {
        RuntimeException cause = new RuntimeException("cause");
        {
            // no message and no cause
            UnreachableCodeException exception = new UnreachableCodeException();
            assertNull(exception.getMessage());
            assertNull(exception.getCause());
        }
        {
            // message only
            UnreachableCodeException exception = new UnreachableCodeException("message");
            assertEquals("message", exception.getMessage());
            assertNull(exception.getCause());
        }
        {
            // message and cause
            UnreachableCodeException exception = new UnreachableCodeException("message", cause);
            assertEquals("message", exception.getMessage());
            assertSame(cause, exception.getCause());
        }
        {
            // cause only
            UnreachableCodeException exception = new UnreachableCodeException(cause);
            assertEquals(cause.toString(), exception.getMessage());
            assertSame(cause, exception.getCause());
        }
    }

    @Test
    public void testUnsupportedEnvException() {
        RuntimeException cause = new RuntimeException("cause");
        {
            // no message and no cause
            UnsupportedEnvException exception = new UnsupportedEnvException();
            assertNull(exception.getMessage());
            assertNull(exception.getCause());
        }
        {
            // message only
            UnsupportedEnvException exception = new UnsupportedEnvException("message");
            assertEquals("message", exception.getMessage());
            assertNull(exception.getCause());
        }
        {
            // message and cause
            UnsupportedEnvException exception = new UnsupportedEnvException("message", cause);
            assertEquals("message", exception.getMessage());
            assertSame(cause, exception.getCause());
        }
        {
            // cause only
            UnsupportedEnvException exception = new UnsupportedEnvException(cause);
            assertEquals(cause.toString(), exception.getMessage());
            assertSame(cause, exception.getCause());
        }
    }

    @Test
    public void testWaitException() {
        RuntimeException cause = new RuntimeException("cause");
        {
            // no message and no cause
            WaitException exception = new WaitException();
            assertNull(exception.getMessage());
            assertNull(exception.getCause());
            assertEquals(WaitException.Reason.OTHER, exception.reason());
        }
        {
            // message only
            WaitException exception = new WaitException("message");
            assertEquals("message", exception.getMessage());
            assertNull(exception.getCause());
        }
        {
            // message and cause
            WaitException exception = new WaitException("message", cause);
            assertEquals("message", exception.getMessage());
            assertSame(cause, exception.getCause());
            assertEquals(WaitException.Reason.OTHER, exception.reason());
        }
        {
            // cause only
            WaitException exception = new WaitException(cause);
            assertEquals(cause.toString(), exception.getMessage());
            assertSame(cause, exception.getCause());
            assertEquals(WaitException.Reason.OTHER, exception.reason());
        }
        {
            // explicit reason
            WaitException exception = new WaitException(WaitException.Reason.TIMEOUT);
            assertNull(exception.getMessage());
            assertNull(exception.getCause());
            assertEquals(WaitException.Reason.TIMEOUT, exception.reason());
        }
        {
            // explicit reason and cause
            WaitException exception = new WaitException(WaitException.Reason.INTERRUPTED, cause);
            assertSame(cause, exception.getCause());
            assertEquals(WaitException.Reason.INTERRUPTED, exception.reason());
        }
        {
            // an explicit reason does not change the cause classification
            WaitException exception = new WaitException(WaitException.Reason.OTHER, new TimeoutException());
            assertTrue(exception.isCausedByTimeout());
            assertTrue(exception.hasReason(WaitException.Reason.OTHER));
        }
    }

    @Test
    public void testWaitReason() {
        assertEquals(WaitException.Reason.OTHER, new WaitException().reason());
        assertEquals(WaitException.Reason.OTHER, new WaitException("message").reason());
        assertEquals(WaitException.Reason.OTHER, new WaitException(new RuntimeException()).reason());
        assertEquals(WaitException.Reason.CANCELLED,
                new WaitException(new CancellationException()).reason());
        assertEquals(WaitException.Reason.EXECUTION_FAILED,
                new WaitException(new ExecutionException(new RuntimeException())).reason());
        assertEquals(WaitException.Reason.INTERRUPTED,
                new WaitException(new InterruptedException()).reason());
        assertEquals(WaitException.Reason.TIMEOUT, new WaitException(new TimeoutException()).reason());

        WaitException exception = new WaitException(WaitException.Reason.TIMEOUT);
        assertTrue(exception.hasReason(WaitException.Reason.TIMEOUT));
        assertFalse(exception.hasReason(WaitException.Reason.OTHER));
    }

    @Test
    public void testIsCausedByCancellation() {
        assertTrue(new WaitException(new CancellationException()).isCausedByCancellation());
        assertFalse(new WaitException().isCausedByCancellation());
    }

    @Test
    public void testIsCausedByExecution() {
        assertTrue(new WaitException(new ExecutionException(new RuntimeException())).isCausedByExecution());
        assertFalse(new WaitException().isCausedByExecution());
    }

    @Test
    public void testIsCausedByInterruption() {
        assertTrue(new WaitException(new InterruptedException()).isCausedByInterruption());
        assertFalse(new WaitException().isCausedByInterruption());
    }

    @Test
    public void testIsCausedByTimeout() {
        assertTrue(new WaitException(new TimeoutException()).isCausedByTimeout());
        assertFalse(new WaitException().isCausedByTimeout());
    }

    @Test
    public void testUnknownTypeException() {
        {
            // type only
            UnknownTypeException exception = new UnknownTypeException(Object.class);
            assertEquals("Unknown type: " + Object.class + ".", exception.getMessage());
        }
        {
            // type and keyword
            UnknownTypeException exception = new UnknownTypeException(Object.class, "keyword");
            assertEquals("Unknown keyword type: " + Object.class + ".", exception.getMessage());
        }
        {
            // type name
            UnknownTypeException exception = new UnknownTypeException("unknown.type");
            assertEquals("Unknown type: unknown.type.", exception.getMessage());
        }
    }

    @Test
    public void testUnknownArrayTypeException() {
        UnknownArrayTypeException exception = new UnknownArrayTypeException(Object.class);
        assertEquals("Unknown array type: " + Object.class + ".", exception.getMessage());
    }

    @Test
    public void testUnknownPrimitiveTypeException() {
        UnknownPrimitiveTypeException exception = new UnknownPrimitiveTypeException(Object.class);
        assertEquals("Unknown primitive type: " + Object.class + ".", exception.getMessage());
    }

    @Test
    public void testWrappedException() {
        Throwable cause = new RuntimeException("hello");
        assertSame(cause, new WrappedException(cause).getCause());
    }
}
