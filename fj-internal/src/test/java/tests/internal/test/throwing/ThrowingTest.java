package tests.internal.test.throwing;

import internal.test.throwing.ThrowingAppender;
import internal.test.throwing.ThrowingCharset;
import internal.test.throwing.ThrowingList;
import internal.test.throwing.ThrowingMap;
import internal.test.throwing.ThrowingNumber;
import internal.test.throwing.ThrowingOutputStream;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.Charset;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class ThrowingTest {

    @Test
    public void testThrowingCharset() throws Exception {
        Charset err = ThrowingCharset.SINGLETON;
        assertThrows(UnsupportedOperationException.class, () -> "hello".getBytes(err));
        assertThrows(UnsupportedOperationException.class, () -> new String(new byte[10], err));
        assertFalse(err.contains(err));
    }

    @Test
    public void testThrowingCollection() throws Exception {
        // ThrowingList
        assertThrows(UnsupportedOperationException.class, () -> new ThrowingList<>().get(1));
        assertThrows(UnsupportedOperationException.class, () -> new ThrowingList<>().size());

        // ThrowingMap
        assertThrows(UnsupportedOperationException.class, () -> new ThrowingMap<>().get("key"));
        assertThrows(UnsupportedOperationException.class, () -> new ThrowingMap<>().size());
    }

    @Test
    public void testThrowingNumber() throws Exception {
        ThrowingNumber throwingNumber = new ThrowingNumber();
        assertThrows(UnsupportedOperationException.class, throwingNumber::intValue);
        assertThrows(UnsupportedOperationException.class, throwingNumber::longValue);
        assertThrows(UnsupportedOperationException.class, throwingNumber::floatValue);
        assertThrows(UnsupportedOperationException.class, throwingNumber::doubleValue);
    }

    @Test
    public void testThrowingOutputStream() throws Exception {
        OutputStream out = new ThrowingOutputStream();
        assertThrows(IOException.class, () -> out.write(new byte[1]));
        assertThrows(IOException.class, () -> out.write(new byte[1], 0, 1));
        assertThrows(IOException.class, () -> out.write(1));
        assertThrows(IOException.class, out::flush);
        assertThrows(IOException.class, out::close);
    }

    @Test
    public void testThrowingAppender() throws Exception {
        Appendable out = new ThrowingAppender();
        assertThrows(IOException.class, () -> out.append(""));
        assertThrows(IOException.class, () -> out.append("1", 0, 1));
        assertThrows(IOException.class, () -> out.append('c'));
    }
}
