package tests.core.invoke;

import org.junit.jupiter.api.Test;
import space.sunqian.fj.invoke.InvocationException;

import java.lang.reflect.InvocationTargetException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class InvokeExceptionTest {

    @Test
    public void testExceptionConstructors() {
        String message = "hello";
        Throwable cause = new RuntimeException(message);
        InvocationTargetException targetException = new InvocationTargetException(cause);

        InvocationException messageException = new InvocationException(message);
        assertEquals(message, messageException.getMessage());
        assertNull(messageException.getCause());

        InvocationException causeException = new InvocationException(cause);
        assertSame(cause, causeException.getCause());

        InvocationException targetExceptionInstance = new InvocationException(targetException);
        assertSame(cause, targetExceptionInstance.getCause());
        assertThrows(InvocationException.class, () -> {
            throw new InvocationException(targetException);
        });
    }
}
