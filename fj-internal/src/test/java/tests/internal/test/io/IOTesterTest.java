package tests.internal.test.io;

import internal.test.io.InputStreamTester;
import internal.test.io.NextOp;
import internal.test.io.OutputStreamTester;
import internal.test.io.ReaderTester;
import internal.test.io.TestInputStream;
import internal.test.io.TestOutputStream;
import internal.test.io.TestReader;
import internal.test.io.TestWriter;
import internal.test.io.TesterConfig;
import internal.test.io.WriterTester;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.CharArrayReader;
import java.io.Reader;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class IOTesterTest {

    private static final int[] DATA_SIZES = {1, 3, 8, 64};
    private static final int[][] CHUNK_SIZES = {{1}, {1, 2, 3}, {7, 64}};
    private static final int[][] OFFSETS = {{0}, {1, 3, 7}};

    @Test
    public void testTesterConfig() {
        {
            // defaults
            TesterConfig config = TesterConfig.defaults();
            assertEquals(256, config.dataSize());
            assertArrayEquals(new int[]{1, 2, 3, 7, 64}, config.chunkSizes());
            assertArrayEquals(new int[]{1, 3, 7}, config.offsets());
            assertFalse(config.exactAvailable());
            assertFalse(config.exactReady());
            assertTrue(config.closeable());
            assertTrue(config.resetWithoutMarkThrows());
        }
        {
            // properties
            TesterConfig config = TesterConfig.defaults()
                .dataSize(1)
                .chunkSizes(new int[]{5, 9})
                .offsets(new int[]{0, 4})
                .exactAvailable(true)
                .exactReady(true)
                .closeable(false)
                .resetWithoutMarkThrows(false);
            assertEquals(1, config.dataSize());
            assertArrayEquals(new int[]{5, 9}, config.chunkSizes());
            assertArrayEquals(new int[]{0, 4}, config.offsets());
            assertTrue(config.exactAvailable());
            assertTrue(config.exactReady());
            assertFalse(config.closeable());
            assertFalse(config.resetWithoutMarkThrows());
        }
        {
            // data size must be positive
            assertThrows(IllegalArgumentException.class, () -> TesterConfig.defaults().dataSize(0));
            assertThrows(IllegalArgumentException.class, () -> TesterConfig.defaults().dataSize(-1));
            // chunk sizes must be non-empty and positive
            assertThrows(IllegalArgumentException.class, () -> TesterConfig.defaults().chunkSizes(new int[0]));
            assertThrows(IllegalArgumentException.class, () -> TesterConfig.defaults().chunkSizes(new int[]{1, 0}));
            assertThrows(IllegalArgumentException.class, () -> TesterConfig.defaults().chunkSizes(new int[]{-1}));
            // offsets must be non-empty and non-negative
            assertThrows(IllegalArgumentException.class, () -> TesterConfig.defaults().offsets(new int[0]));
            assertThrows(IllegalArgumentException.class, () -> TesterConfig.defaults().offsets(new int[]{-1}));
        }
    }

    @Test
    public void testInputStreamTester() throws Exception {
        for (TesterConfig config : configs()) {
            {
                // exact available, not closeable, reset without mark does not throw
                config.exactAvailable(true).closeable(false).resetWithoutMarkThrows(false);
                inputStreamTester(config).testAll();
            }
            {
                // inexact available, closeable, reset without mark throws
                config.exactAvailable(false).closeable(true).resetWithoutMarkThrows(true);
                inputStreamTester(config).testAll();
            }
            {
                // inexact available, not closeable, reset without mark does not throw
                config.exactAvailable(false).closeable(false).resetWithoutMarkThrows(false);
                inputStreamTester(config).testAll();
            }
        }
    }

    @Test
    public void testOutputStreamTester() throws Exception {
        for (TesterConfig config : configs()) {
            {
                // not closeable
                config.closeable(false);
                outputStreamTester(config).testAll();
            }
            {
                // closeable
                config.closeable(true);
                outputStreamTester(config).testAll();
            }
        }
    }

    @Test
    public void testReaderTester() throws Exception {
        for (TesterConfig config : configs()) {
            {
                // not exact ready, closeable, reset without mark does not throw
                config.exactReady(false).closeable(true).resetWithoutMarkThrows(false);
                readerTester(config).testAll();
            }
            {
                // exact ready, closeable, reset without mark throws
                config.exactReady(true).closeable(true).resetWithoutMarkThrows(true);
                readerTester(config).testAll();
            }
            {
                // exact ready, not closeable, reset without mark does not throw
                config.exactReady(true).closeable(false).resetWithoutMarkThrows(false);
                readerTester(config).testAll();
            }
        }
    }

    @Test
    public void testWriterTester() throws Exception {
        for (TesterConfig config : configs()) {
            {
                // not closeable
                config.closeable(false);
                writerTester(config).testAll();
            }
            {
                // closeable
                config.closeable(true);
                writerTester(config).testAll();
            }
        }
    }

    private static InputStreamTester inputStreamTester(TesterConfig config) {
        return new InputStreamTester(
            data -> {
                TestInputStream in = new TestInputStream(new ByteArrayInputStream(data));
                if (!config.exactAvailable()) {
                    in.nextOp(NextOp.available(0), NextOp.ALWAYS);
                }
                if (config.closeable()) {
                    in.nextOp(NextOp.closeable());
                }
                if (config.resetWithoutMarkThrows()) {
                    in.nextOp(NextOp.resetWithoutMarkThrows(), NextOp.ALWAYS);
                }
                return in;
            }
        ).config(config);
    }

    private static OutputStreamTester outputStreamTester(TesterConfig config) {
        AtomicReference<TestOutputStream> reference = new AtomicReference<>();
        return new OutputStreamTester(
            () -> {
                TestOutputStream out = new TestOutputStream();
                if (config.closeable()) {
                    out.nextOp(NextOp.closeable());
                }
                reference.set(out);
                return out;
            },
            () -> reference.get().toByteArray()
        ).config(config);
    }

    private static ReaderTester readerTester(TesterConfig config) {
        return new ReaderTester(
            data -> {
                Reader reader = config.exactReady()
                    ? new CharArrayReader(data)
                    : new StringReader(new String(data));
                TestReader test = new TestReader(reader);
                if (config.closeable()) {
                    test.nextOp(NextOp.closeable());
                }
                if (config.resetWithoutMarkThrows()) {
                    test.nextOp(NextOp.resetWithoutMarkThrows(), NextOp.ALWAYS);
                }
                return test;
            }
        ).config(config);
    }

    private static WriterTester writerTester(TesterConfig config) {
        AtomicReference<TestWriter> reference = new AtomicReference<>();
        return new WriterTester(
            () -> {
                TestWriter writer = new TestWriter();
                if (config.closeable()) {
                    writer.nextOp(NextOp.closeable());
                }
                reference.set(writer);
                return writer;
            },
            () -> reference.get().toString()
        ).config(config);
    }

    private static List<TesterConfig> configs() {
        List<TesterConfig> configs = new ArrayList<>();
        for (int dataSize : DATA_SIZES) {
            for (int[] chunkSizes : CHUNK_SIZES) {
                for (int[] offsets : OFFSETS) {
                    configs.add(
                        TesterConfig.defaults()
                            .dataSize(dataSize)
                            .chunkSizes(chunkSizes)
                            .offsets(offsets)
                    );
                }
            }
        }
        return configs;
    }
}
