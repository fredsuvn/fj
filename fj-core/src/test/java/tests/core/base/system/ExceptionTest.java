package tests.core.base.system;

import org.junit.jupiter.api.Test;
import space.sunqian.fj.base.system.JvmException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

public class ExceptionTest {

    @Test
    public void testJvmException() {
        RuntimeException cause = new RuntimeException("cause");
        {
            // no message and no cause
            JvmException exception = new JvmException();
            assertNull(exception.getMessage());
            assertNull(exception.getCause());
        }
        {
            // message only
            JvmException exception = new JvmException("message");
            assertEquals("message", exception.getMessage());
            assertNull(exception.getCause());
        }
        {
            // message and cause
            JvmException exception = new JvmException("message", cause);
            assertEquals("message", exception.getMessage());
            assertSame(cause, exception.getCause());
        }
        {
            // cause only
            JvmException exception = new JvmException(cause);
            assertSame(cause, exception.getCause());
        }
    }
}
