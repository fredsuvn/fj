package tests.internal.test.io.tester;

import internal.test.io.tester.IOTester;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.List;

import static internal.test.io.tester.IOTester.chunkSizes;
import static internal.test.io.tester.IOTester.closeable;
import static internal.test.io.tester.IOTester.dataSize;
import static internal.test.io.tester.IOTester.exactAvailable;
import static internal.test.io.tester.IOTester.exactReady;
import static internal.test.io.tester.IOTester.offsets;
import static internal.test.io.tester.IOTester.resetWithoutMarkThrows;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class IOTesterTest {

    @Test
    public void testSettings() {
        {
            // data size must be positive
            assertThrows(IllegalArgumentException.class, () -> dataSize(0));
            assertThrows(IllegalArgumentException.class, () -> dataSize(-1));
        }
        {
            // chunk sizes must be non-empty and positive
            assertThrows(IllegalArgumentException.class, () -> chunkSizes());
            assertThrows(IllegalArgumentException.class, () -> chunkSizes(1, 0));
            assertThrows(IllegalArgumentException.class, () -> chunkSizes(-1));
        }
        {
            // offsets must be non-empty and non-negative
            assertThrows(IllegalArgumentException.class, () -> offsets());
            assertThrows(IllegalArgumentException.class, () -> offsets(-1));
        }
        {
            // an option that does not apply to the entry point is rejected
            assertThrows(
                IllegalArgumentException.class,
                () -> IOTester.testInputStream(ByteArrayInputStream::new, exactReady(true))
            );
            assertThrows(
                IllegalArgumentException.class,
                () -> IOTester.testOutputStream(ByteArrayOutputStream::new, () -> new byte[0], exactAvailable(true))
            );
        }
        {
            // a null option is rejected
            assertThrows(
                NullPointerException.class,
                () -> IOTester.testInputStream(ByteArrayInputStream::new, (IOTester.Option) null)
            );
        }
    }

    @Test
    public void testLastOptionWins() throws Exception {
        List<Integer> sizes = new ArrayList<>();
        IOTester.testInputStream(
            data -> {
                sizes.add(data.length);
                return new ByteArrayInputStream(data);
            },
            dataSize(8), dataSize(1),
            exactAvailable(true), closeable(false), resetWithoutMarkThrows(false)
        );
        assertEquals(1, sizes.get(0));
    }
}
