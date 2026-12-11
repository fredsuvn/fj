package tests.internal.test.io;

import internal.test.io.IOTestingException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;

public class IOTest {

    @Test
    public void testIOTestingException() {
        // Test IOTestingException constructors
        assertThrows(IOTestingException.class, () -> {
            throw new IOTestingException();
        });
        assertThrows(IOTestingException.class, () -> {
            throw new IOTestingException("");
        });
        assertThrows(IOTestingException.class, () -> {
            throw new IOTestingException("", new RuntimeException());
        });
        assertThrows(IOTestingException.class, () -> {
            throw new IOTestingException(new RuntimeException());
        });
    }
}
