package tests.core.base.exception;

import org.junit.jupiter.api.Test;
import space.sunqian.fj.base.exception.AwaitingException;
import space.sunqian.fj.base.exception.FjException;
import space.sunqian.fj.base.exception.FjRuntimeException;
import space.sunqian.fj.base.exception.ThrowKit;
import space.sunqian.fj.base.exception.UnknownArrayTypeException;
import space.sunqian.fj.base.exception.UnknownPrimitiveTypeException;
import space.sunqian.fj.base.exception.UnknownTypeException;
import space.sunqian.fj.base.exception.UnreachablePointException;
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
    public void testUnreachablePointException() {
        RuntimeException cause = new RuntimeException("cause");
        {
            // no message and no cause
            UnreachablePointException exception = new UnreachablePointException();
            assertNull(exception.getMessage());
            assertNull(exception.getCause());
        }
        {
            // message only
            UnreachablePointException exception = new UnreachablePointException("message");
            assertEquals("message", exception.getMessage());
            assertNull(exception.getCause());
        }
        {
            // message and cause
            UnreachablePointException exception = new UnreachablePointException("message", cause);
            assertEquals("message", exception.getMessage());
            assertSame(cause, exception.getCause());
        }
        {
            // cause only
            UnreachablePointException exception = new UnreachablePointException(cause);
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
    public void testAwaitingException() {
        RuntimeException cause = new RuntimeException("cause");
        {
            // no message and no cause
            AwaitingException exception = new AwaitingException();
            assertNull(exception.getMessage());
            assertNull(exception.getCause());
        }
        {
            // message only
            AwaitingException exception = new AwaitingException("message");
            assertEquals("message", exception.getMessage());
            assertNull(exception.getCause());
        }
        {
            // message and cause
            AwaitingException exception = new AwaitingException("message", cause);
            assertEquals("message", exception.getMessage());
            assertSame(cause, exception.getCause());
        }
        {
            // cause only
            AwaitingException exception = new AwaitingException(cause);
            assertEquals(cause.toString(), exception.getMessage());
            assertSame(cause, exception.getCause());
        }
    }

    @Test
    public void testIsCausedByCancellation() {
        assertTrue(new AwaitingException(new CancellationException()).isCausedByCancellation());
        assertFalse(new AwaitingException().isCausedByCancellation());
    }

    @Test
    public void testIsCausedByExecution() {
        assertTrue(new AwaitingException(new ExecutionException(new RuntimeException())).isCausedByExecution());
        assertFalse(new AwaitingException().isCausedByExecution());
    }

    @Test
    public void testIsCausedByInterruption() {
        assertTrue(new AwaitingException(new InterruptedException()).isCausedByInterruption());
        assertFalse(new AwaitingException().isCausedByInterruption());
    }

    @Test
    public void testIsCausedByTimeout() {
        assertTrue(new AwaitingException(new TimeoutException()).isCausedByTimeout());
        assertFalse(new AwaitingException().isCausedByTimeout());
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
