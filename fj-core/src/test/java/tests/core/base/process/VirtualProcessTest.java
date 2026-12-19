package tests.core.base.process;

import org.junit.jupiter.api.Test;
import space.sunqian.fj.base.process.VirtualProcess;
import space.sunqian.fj.io.IOKit;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class VirtualProcessTest {

    @Test
    public void testState() {
        VirtualProcess process = new VirtualProcess();
        assertTrue(process.isAlive());
        assertThrows(IllegalThreadStateException.class, process::exitValue);
        assertSame(process, process.setState(0));
        assertFalse(process.isAlive());
        assertEquals(0, process.exitValue());
        assertSame(process, process.setState(42));
        assertEquals(42, process.exitValue());
        assertSame(process, process.setState(Integer.MIN_VALUE));
        assertEquals(Integer.MIN_VALUE, process.exitValue());
        assertSame(process, process.setState(null));
        assertTrue(process.isAlive());
        assertThrows(IllegalThreadStateException.class, process::exitValue);
        assertSame(process, process.setState(null));
        assertTrue(process.isAlive());
    }

    @Test
    public void testStreams() {
        {
            // the default streams are the shared empty input, empty error and null output streams
            VirtualProcess process = new VirtualProcess();
            assertSame(IOKit.emptyInputStream(), process.getInputStream());
            assertSame(IOKit.emptyInputStream(), process.getErrorStream());
            assertSame(IOKit.nullOutputStream(), process.getOutputStream());
        }
        {
            // setters replace the input, error and output streams and return this process
            {
                // separate input, error and output streams
                InputStream input = new ByteArrayInputStream(new byte[] {1});
                InputStream error = new ByteArrayInputStream(new byte[] {2});
                OutputStream output = new ByteArrayOutputStream();
                VirtualProcess process = new VirtualProcess()
                    .setInputStream(input)
                    .setErrorStream(error)
                    .setOutputStream(output);
                assertSame(input, process.getInputStream());
                assertSame(error, process.getErrorStream());
                assertSame(output, process.getOutputStream());
            }
            {
                // input stream used for both input and error
                InputStream input = new ByteArrayInputStream(new byte[] {1});
                OutputStream output = new ByteArrayOutputStream();
                VirtualProcess process = new VirtualProcess()
                    .setInputStream(input)
                    .setErrorStream(input)
                    .setOutputStream(output);
                assertSame(input, process.getInputStream());
                assertSame(input, process.getErrorStream());
                assertSame(output, process.getOutputStream());
            }
        }
    }

    @Test
    public void testTermination() throws Exception {
        {
            // destroy ends an alive process with exit value 0 or the configured value; a terminated process keeps its
            // exit value
            VirtualProcess process = new VirtualProcess();
            process.destroy();
            assertFalse(process.isAlive());
            assertEquals(0, process.exitValue());
            assertEquals(0, process.waitFor());
            VirtualProcess terminated = new VirtualProcess().setState(7);
            terminated.destroy();
            assertEquals(7, terminated.exitValue());
            VirtualProcess unsupported = new VirtualProcess().setSupportsNormalTermination(false);
            unsupported.destroy();
            assertFalse(unsupported.isAlive());
            assertEquals(1, unsupported.exitValue());
        }
        {
            // destroyForcibly ends an alive process with exit value 1; a terminated process keeps its exit value
            VirtualProcess process = new VirtualProcess();
            assertSame(process, process.destroyForcibly());
            assertFalse(process.isAlive());
            assertEquals(1, process.exitValue());
            assertEquals(1, process.waitFor());
            VirtualProcess terminated = new VirtualProcess().setState(7);
            assertSame(terminated, terminated.destroyForcibly());
            assertEquals(7, terminated.exitValue());
        }
    }

    @Test
    public void testWaitFor() throws Exception {
        {
            // zero timeout while alive
            VirtualProcess process = new VirtualProcess();
            assertFalse(process.waitFor(0L, TimeUnit.MILLISECONDS));
            assertTrue(process.isAlive());
        }
        {
            // nonzero timeout elapses while alive
            VirtualProcess process = new VirtualProcess();
            assertFalse(process.waitFor(20L, TimeUnit.MILLISECONDS));
            assertTrue(process.isAlive());
        }
        {
            // already terminated
            VirtualProcess process = new VirtualProcess();
            process.setState(0);
            assertTrue(process.waitFor(0L, TimeUnit.MILLISECONDS));
        }
        {
            // terminates while waiting
            VirtualProcess process = new VirtualProcess();
            FutureTask<Boolean> result = new FutureTask<>(() -> process.waitFor(5L, TimeUnit.SECONDS));
            Thread waiter = new Thread(result);
            waiter.start();
            awaitWaiting(waiter);
            process.setState(0);
            assertTrue(result.get(5L, TimeUnit.SECONDS));
            waiter.join(5000L);
            assertFalse(waiter.isAlive());
        }
        {
            // an untimed wait wakes when the process terminates
            VirtualProcess process = new VirtualProcess();
            FutureTask<Integer> result = new FutureTask<>(() -> process.waitFor());
            Thread waiter = new Thread(result);
            waiter.start();
            awaitWaiting(waiter);
            process.setState(0);
            assertEquals(0, result.get(5L, TimeUnit.SECONDS));
            waiter.join(5000L);
            assertFalse(waiter.isAlive());
        }
        {
            // a terminated state followed by alive makes the next wait block again
            VirtualProcess process = new VirtualProcess();
            process.setState(0);
            assertTrue(process.waitFor(0L, TimeUnit.MILLISECONDS));
            process.setState(null);
            assertFalse(process.waitFor(0L, TimeUnit.MILLISECONDS));
            assertTrue(process.isAlive());
        }
        {
            // an untimed wait propagates interruption
            assertWaitForInterrupted(false);
        }
        {
            // a timed wait propagates interruption
            assertWaitForInterrupted(true);
        }
    }

    @Test
    public void testProcessCapabilities() throws Exception {
        {
            // pid and normal termination capability values are configurable
            VirtualProcess process = new VirtualProcess();
            assertTrue(process.pid() > 0L);
            assertTrue(process.supportsNormalTermination());
            assertSame(process, process.setPid(1234L));
            assertEquals(1234L, process.pid());
            assertSame(process, process.setPid(-1L));
            assertEquals(-1L, process.pid());
            assertSame(process, process.setSupportsNormalTermination(false));
            assertFalse(process.supportsNormalTermination());
            assertSame(process, process.setSupportsNormalTermination(true));
            assertTrue(process.supportsNormalTermination());
        }
        {
            // onExit completes after the process terminates
            VirtualProcess process = new VirtualProcess();
            assertTrue(process.pid() > 0L);
            assertEquals(process.pid(), process.pid());
            assertTrue(process.supportsNormalTermination());
            CompletableFuture<Process> exit = process.onExit();
            assertFalse(exit.isDone());
            process.setState(0);
            assertSame(process, exit.get(5L, TimeUnit.SECONDS));
            VirtualProcess terminated = new VirtualProcess();
            terminated.setState(0);
            assertSame(terminated, terminated.onExit().get(5L, TimeUnit.SECONDS));
        }
    }

    private static void awaitWaiting(Thread thread) throws InterruptedException {
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(5);
        while (thread.getState() != Thread.State.WAITING && thread.getState() != Thread.State.TIMED_WAITING) {
            assertTrue(System.nanoTime() < deadline);
            Thread.sleep(1L);
        }
    }

    private static void assertWaitForInterrupted(boolean timed) throws Exception {
        VirtualProcess process = new VirtualProcess();
        AtomicReference<Throwable> thrown = new AtomicReference<>();
        Thread waiter = new Thread(() -> {
            try {
                if (timed) {
                    process.waitFor(1L, TimeUnit.DAYS);
                } else {
                    process.waitFor();
                }
            } catch (Throwable e) {
                thrown.set(e);
            }
        });
        waiter.setDaemon(true);
        waiter.start();
        awaitWaiting(waiter);
        waiter.interrupt();
        waiter.join(5000L);
        assertFalse(waiter.isAlive());
        assertTrue(thrown.get() instanceof InterruptedException);
    }
}
