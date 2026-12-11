package tests.internal.test.io.tester;

import internal.test.io.tester.InputStreamTester;
import internal.test.io.scripted.ScriptedOp;
import internal.test.io.tester.OutputStreamTester;
import internal.test.io.tester.ReaderTester;
import internal.test.io.scripted.ScriptedInputStream;
import internal.test.io.scripted.ScriptedOutputStream;
import internal.test.io.scripted.ScriptedReader;
import internal.test.io.scripted.ScriptedWriter;
import internal.test.io.tester.TesterConfig;
import internal.test.io.tester.WriterTester;
import org.junit.jupiter.api.Test;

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
                ScriptedInputStream in = new ScriptedInputStream(data);
                if (!config.exactAvailable()) {
                    in.nextOp(ScriptedOp.available(0), ScriptedOp.ALWAYS);
                }
                if (config.closeable()) {
                    in.nextOp(ScriptedOp.closeable());
                }
                if (config.resetWithoutMarkThrows()) {
                    in.nextOp(ScriptedOp.resetWithoutMarkThrows(), ScriptedOp.ALWAYS);
                }
                return in;
            }
        ).config(config);
    }

    private static OutputStreamTester outputStreamTester(TesterConfig config) {
        AtomicReference<ScriptedOutputStream> reference = new AtomicReference<>();
        return new OutputStreamTester(
            () -> {
                ScriptedOutputStream out = new ScriptedOutputStream();
                if (config.closeable()) {
                    out.nextOp(ScriptedOp.closeable());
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
                ScriptedReader test = new ScriptedReader(data);
                if (!config.exactReady()) {
                    test.nextOp(ScriptedOp.ready(true), ScriptedOp.ALWAYS);
                }
                if (config.closeable()) {
                    test.nextOp(ScriptedOp.closeable());
                }
                if (config.resetWithoutMarkThrows()) {
                    test.nextOp(ScriptedOp.resetWithoutMarkThrows(), ScriptedOp.ALWAYS);
                }
                return test;
            }
        ).config(config);
    }

    private static WriterTester writerTester(TesterConfig config) {
        AtomicReference<ScriptedWriter> reference = new AtomicReference<>();
        return new WriterTester(
            () -> {
                ScriptedWriter writer = new ScriptedWriter();
                if (config.closeable()) {
                    writer.nextOp(ScriptedOp.closeable());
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
