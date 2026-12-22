package space.sunqian.fj.base.process;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.annotation.RetainedParam;
import space.sunqian.fj.Fj;
import space.sunqian.fj.base.exception.WaitException;
import space.sunqian.fj.base.function.CheckedRunnable;
import space.sunqian.fj.base.thread.ThreadGate;
import space.sunqian.fj.io.IOKit;

import java.io.InputStream;
import java.io.OutputStream;
import java.time.Duration;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

/**
 * A virtual process used for simulation. Its state is initially alive, which is represented by a {@code null} state. A
 * non-null state is the exit value of this terminated process; {@link #setState(Integer)} sets it directly.
 * <p>
 * The standard streams can be configured with fluent setters. Unless changed, a new instance uses
 * {@link IOKit#emptyInputStream()} for both input and error streams, uses {@link IOKit#nullOutputStream()} for the
 * output stream, has a generated positive {@link #pid()}, and supports normal termination.
 * <p>
 * The Java 9 methods with Java 8 expressible signatures ({@link #pid()}, {@link #supportsNormalTermination()}, and
 * {@link #onExit()}) are declared directly, so on Java 9 and later they override the matching methods of
 * {@link Process}. The Java 9 {@code Process} methods whose signatures use {@code ProcessHandle} ({@code toHandle()},
 * {@code info()}, {@code children()}, and {@code descendants()}) are not supported.
 *
 * @author sunqian
 */
public class VirtualProcess extends Process {

    private static final @Nonnull AtomicLong NEXT_PID = new AtomicLong(1L);

    private volatile @Nonnull InputStream input = IOKit.emptyInputStream();
    private volatile @Nonnull InputStream error = IOKit.emptyInputStream();
    private volatile @Nonnull OutputStream output = IOKit.nullOutputStream();
    private volatile @Nullable Integer state;
    private volatile long pid = NEXT_PID.getAndIncrement();
    private volatile boolean supportsNormalTermination = true;
    private final @Nonnull ThreadGate gate = ThreadGate.of();

    /**
     * Constructs an alive virtual process with the default streams, a generated positive pid, and support for normal
     * termination. The input and error streams are {@link IOKit#emptyInputStream()}, and the output stream is
     * {@link IOKit#nullOutputStream()}.
     */
    public VirtualProcess() {
    }

    /**
     * Sets the state of this process. A {@code null} state makes this process alive and closes its termination gate; a
     * non-null state is the exit value of this terminated process, opens the gate, and may be any {@code int}.
     * <p>
     * A wait already released by the gate is not resumed if the process becomes alive again; a later wait waits again.
     * If the process becomes alive again before a released waiter reads the exit value, that waiter throws
     * {@link IllegalThreadStateException}.
     *
     * @param state the new state, or {@code null} to make this process alive
     * @return this virtual process
     */
    public @Nonnull VirtualProcess setState(@Nullable Integer state) {
        this.state = state;
        if (state == null) {
            gate.close();
        } else {
            gate.open();
        }
        return this;
    }

    /**
     * Sets the process identifier returned by {@link #pid()}. Any {@code long} value is allowed.
     *
     * @param pid the process identifier
     * @return this virtual process
     */
    public @Nonnull VirtualProcess setPid(long pid) {
        this.pid = pid;
        return this;
    }

    /**
     * Sets whether {@link #destroy()} normally terminates this process. When set to {@code false},
     * {@link #destroy()} terminates an alive process with exit value {@code 1} instead of {@code 0}.
     *
     * @param supportsNormalTermination whether {@link #destroy()} normally terminates this process
     * @return this virtual process
     */
    public @Nonnull VirtualProcess setSupportsNormalTermination(boolean supportsNormalTermination) {
        this.supportsNormalTermination = supportsNormalTermination;
        return this;
    }

    /**
     * Sets the input stream of this process.
     *
     * @param input the input stream
     * @return this virtual process
     */
    public @Nonnull VirtualProcess setInputStream(@Nonnull @RetainedParam InputStream input) {
        this.input = input;
        return this;
    }

    /**
     * Sets the error stream of this process.
     *
     * @param error the error stream
     * @return this virtual process
     */
    public @Nonnull VirtualProcess setErrorStream(@Nonnull @RetainedParam InputStream error) {
        this.error = error;
        return this;
    }

    /**
     * Sets the output stream of this process.
     *
     * @param output the output stream
     * @return this virtual process
     */
    public @Nonnull VirtualProcess setOutputStream(@Nonnull @RetainedParam OutputStream output) {
        this.output = output;
        return this;
    }

    /**
     * Returns whether this process is alive.
     *
     * @return {@code true} if this process is alive, or {@code false} otherwise
     */
    @Override
    public boolean isAlive() {
        return state == null;
    }

    /**
     * Returns the output stream of this process.
     *
     * @return the output stream of this process
     */
    @Override
    public @Nonnull OutputStream getOutputStream() {
        return output;
    }

    /**
     * Returns the input stream of this process.
     *
     * @return the input stream of this process
     */
    @Override
    public @Nonnull InputStream getInputStream() {
        return input;
    }

    /**
     * Returns the error stream of this process.
     *
     * @return the error stream of this process
     */
    @Override
    public @Nonnull InputStream getErrorStream() {
        return error;
    }

    /**
     * Waits until this process terminates.
     *
     * @return the exit value of this process
     * @throws InterruptedException         if the current thread is interrupted while waiting
     * @throws IllegalThreadStateException if this process becomes alive again after the wait is released and before
     *                                      the exit value is read
     */
    @Override
    public int waitFor() throws InterruptedException, IllegalThreadStateException {
        try {
            gate.await();
        } catch (WaitException e) {
            throw interrupted(e);
        }
        return exitValue();
    }

    /**
     * Waits up to the specified time for this process to terminate.
     *
     * A timeout too large to represent in nanoseconds is saturated to {@code Long.MAX_VALUE} nanoseconds.
     *
     * @param timeout the maximum time to wait
     * @param unit    the time unit of the timeout argument
     * @return {@code true} if this process has terminated, or {@code false} if the waiting time elapsed first
     * @throws InterruptedException if the current thread is interrupted while waiting
     */
    @Override
    public boolean waitFor(long timeout, @Nonnull TimeUnit unit) throws InterruptedException {
        try {
            return gate.await(Duration.ofNanos(unit.toNanos(timeout)));
        } catch (WaitException e) {
            throw interrupted(e);
        }
    }

    /**
     * Returns the exit value of this process.
     *
     * @return the exit value of this process
     * @throws IllegalThreadStateException if this process is still alive
     */
    @Override
    public int exitValue() throws IllegalThreadStateException {
        Integer current = state;
        if (current == null) {
            throw new IllegalThreadStateException();
        }
        return current;
    }

    /**
     * Terminates this alive process with exit value {@code 0} when normal termination is supported, or with exit value
     * {@code 1} otherwise. Does nothing if this process has already terminated.
     */
    @Override
    public void destroy() {
        if (isAlive()) {
            setState(supportsNormalTermination ? 0 : 1);
        }
    }

    /**
     * Terminates this process forcibly with exit value {@code 1} if it is alive.
     *
     * @return this virtual process
     */
    @Override
    public @Nonnull Process destroyForcibly() {
        if (isAlive()) {
            setState(1);
        }
        return this;
    }

    // Java 8 compilation cannot see these Process methods, so @Override is unavailable here. On Java 9+ the JVM
    // matches the same name and descriptor as real overrides.
    /**
     * Returns the process identifier of this virtual process. The initial value is a generated positive id and can be
     * changed by {@link #setPid(long)}. On Java 9 and later, this method overrides {@code Process.pid()}.
     *
     * @return the process identifier of this virtual process
     */
    public long pid() {
        return pid;
    }

    /**
     * Returns whether {@link #destroy()} normally terminates this virtual process. The initial value is {@code true}
     * and can be changed by {@link #setSupportsNormalTermination(boolean)}. On Java 9 and later, this method overrides
     * {@code Process.supportsNormalTermination()}.
     *
     * @return whether {@link #destroy()} normally terminates this virtual process
     */
    public boolean supportsNormalTermination() {
        return supportsNormalTermination;
    }

    /**
     * Returns a future that completes after this process terminates. The future completes with this virtual process.
     * On Java 9 and later, this method overrides {@code Process.onExit()}.
     *
     * @return a future that completes after this process terminates
     */
    public @Nonnull CompletableFuture<Process> onExit() {
        return CompletableFuture.<Process>supplyAsync(() -> {
            Fj.uncheck((CheckedRunnable) () -> waitFor());
            return this;
        });
    }

    private static @Nonnull InterruptedException interrupted(@Nonnull WaitException exception) {
        Thread.interrupted();
        return (InterruptedException) exception.getCause();
    }
}
