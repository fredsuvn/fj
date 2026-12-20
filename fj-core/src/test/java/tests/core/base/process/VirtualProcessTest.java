package tests.core.base.process;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import space.sunqian.fj.base.process.VirtualProcess;
import space.sunqian.fj.io.IOKit;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class VirtualProcessTest {

    @Test
    public void testInitialState() {
        VirtualProcess process = new VirtualProcess();
        assertTrue(process.isAlive());
        assertThrows(IllegalThreadStateException.class, process::exitValue);
    }

    @ParameterizedTest
    @MethodSource("exitValues")
    public void testSetExitValue(int exitValue) {
        VirtualProcess process = new VirtualProcess();
        assertSame(process, process.setState(exitValue));
        assertFalse(process.isAlive());
        assertEquals(exitValue, process.exitValue());
    }

    private static Stream<Arguments> exitValues() {
        return Stream.of(
            Arguments.of(0),
            Arguments.of(42),
            Arguments.of(Integer.MIN_VALUE)
        );
    }

    @Test
    public void testSetAliveState() {
        VirtualProcess process = new VirtualProcess().setState(0);
        assertSame(process, process.setState(null));
        assertTrue(process.isAlive());
        assertThrows(IllegalThreadStateException.class, process::exitValue);
        assertSame(process, process.setState(null));
        assertTrue(process.isAlive());
    }

    @Test
    public void testDefaultStreams() {
        VirtualProcess process = new VirtualProcess();
        assertSame(IOKit.emptyInputStream(), process.getInputStream());
        assertSame(IOKit.emptyInputStream(), process.getErrorStream());
        assertSame(IOKit.nullOutputStream(), process.getOutputStream());
    }

    @ParameterizedTest
    @MethodSource("streamSets")
    public void testSetStreams(InputStream input, InputStream error, OutputStream output) {
        VirtualProcess process = new VirtualProcess();
        assertSame(process, process.setInputStream(input));
        assertSame(process, process.setErrorStream(error));
        assertSame(process, process.setOutputStream(output));
        assertSame(input, process.getInputStream());
        assertSame(error, process.getErrorStream());
        assertSame(output, process.getOutputStream());
    }

    private static Stream<Arguments> streamSets() {
        InputStream shared = new ByteArrayInputStream(new byte[]{1});
        return Stream.of(
            Arguments.of(
                new ByteArrayInputStream(new byte[]{1}),
                new ByteArrayInputStream(new byte[]{2}),
                new ByteArrayOutputStream()
            ),
            Arguments.of(shared, shared, new ByteArrayOutputStream())
        );
    }

    @ParameterizedTest
    @MethodSource("destroyExitValues")
    public void testDestroy(boolean supportsNormalTermination, int expectedExitValue) throws Exception {
        VirtualProcess process = new VirtualProcess()
            .setSupportsNormalTermination(supportsNormalTermination);
        process.destroy();
        assertFalse(process.isAlive());
        assertEquals(expectedExitValue, process.exitValue());
        assertEquals(expectedExitValue, process.waitFor());
    }

    private static Stream<Arguments> destroyExitValues() {
        return Stream.of(
            Arguments.of(true, 0),
            Arguments.of(false, 1)
        );
    }

    @Test
    public void testDestroyTerminated() {
        VirtualProcess process = new VirtualProcess().setState(7);
        process.destroy();
        assertFalse(process.isAlive());
        assertEquals(7, process.exitValue());
    }

    @Test
    public void testDestroyForcibly() throws Exception {
        VirtualProcess process = new VirtualProcess();
        assertSame(process, process.destroyForcibly());
        assertFalse(process.isAlive());
        assertEquals(1, process.exitValue());
        assertEquals(1, process.waitFor());
    }

    @Test
    public void testDestroyForciblyTerminated() {
        VirtualProcess process = new VirtualProcess().setState(7);
        assertSame(process, process.destroyForcibly());
        assertFalse(process.isAlive());
        assertEquals(7, process.exitValue());
    }

    @ParameterizedTest
    @MethodSource("aliveTimeouts")
    public void testWaitForAliveTimeout(long timeout, boolean expected) throws Exception {
        VirtualProcess process = new VirtualProcess();
        assertEquals(expected, process.waitFor(timeout, TimeUnit.MILLISECONDS));
        assertTrue(process.isAlive());
    }

    private static Stream<Arguments> aliveTimeouts() {
        return Stream.of(
            Arguments.of(0L, false),
            Arguments.of(20L, false)
        );
    }

    @Test
    public void testWaitForAlreadyTerminated() throws Exception {
        VirtualProcess process = new VirtualProcess();
        process.setState(0);
        assertTrue(process.waitFor(0L, TimeUnit.MILLISECONDS));
    }

    @Test
    public void testWaitForTimedWakesOnTermination() throws Exception {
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

    @Test
    public void testWaitForUntimedWakesOnTermination() throws Exception {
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

    @Test
    public void testWaitForReopenedProcess() throws Exception {
        VirtualProcess process = new VirtualProcess();
        process.setState(0);
        assertTrue(process.waitFor(0L, TimeUnit.MILLISECONDS));
        process.setState(null);
        assertFalse(process.waitFor(0L, TimeUnit.MILLISECONDS));
        assertTrue(process.isAlive());
    }

    @ParameterizedTest
    @MethodSource("waitForInterruptions")
    public void testWaitForInterrupted(boolean timed, Class<? extends Throwable> expected) throws Exception {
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
        assertTrue(expected.isInstance(thrown.get()));
    }

    private static Stream<Arguments> waitForInterruptions() {
        return Stream.of(
            Arguments.of(false, InterruptedException.class),
            Arguments.of(true, InterruptedException.class)
        );
    }

    @Test
    public void testDefaultCapabilities() {
        VirtualProcess process = new VirtualProcess();
        assertTrue(process.pid() > 0L);
        assertTrue(process.supportsNormalTermination());
    }

    @ParameterizedTest
    @MethodSource("pids")
    public void testSetPid(long pid) {
        VirtualProcess process = new VirtualProcess();
        assertSame(process, process.setPid(pid));
        assertEquals(pid, process.pid());
    }

    private static Stream<Long> pids() {
        return Stream.of(1234L, -1L);
    }

    @ParameterizedTest
    @MethodSource("normalTerminationSupports")
    public void testSetSupportsNormalTermination(boolean supported) {
        VirtualProcess process = new VirtualProcess();
        assertSame(process, process.setSupportsNormalTermination(supported));
        assertEquals(supported, process.supportsNormalTermination());
    }

    private static Stream<Boolean> normalTerminationSupports() {
        return Stream.of(false, true);
    }

    @Test
    public void testOnExit() throws Exception {
        VirtualProcess process = new VirtualProcess();
        CompletableFuture<Process> exit = process.onExit();
        assertFalse(exit.isDone());
        process.setState(0);
        assertSame(process, exit.get(5L, TimeUnit.SECONDS));
    }

    @Test
    public void testOnExitAlreadyTerminated() throws Exception {
        VirtualProcess process = new VirtualProcess();
        process.setState(0);
        assertSame(process, process.onExit().get(5L, TimeUnit.SECONDS));
    }

    private static void awaitWaiting(Thread thread) throws InterruptedException {
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(5);
        while (thread.getState() != Thread.State.WAITING && thread.getState() != Thread.State.TIMED_WAITING) {
            assertTrue(System.nanoTime() < deadline);
            Thread.sleep(1L);
        }
    }
}
