package tests.core.base.lock;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import space.sunqian.fj.base.lock.LockerException;
import space.sunqian.fj.base.lock.SimpleLocker;

import java.time.Duration;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class SimpleLockerTest {

    @Nested
    public class MonitorLockerTest {

        private final SimpleLocker locker = SimpleLocker.newMonitor();

        @Test
        public void testCapabilities() {
            assertFalse(locker.supportsRead());
            assertFalse(locker.supportsTimeout());
        }

        @Test
        public void testRunAndCall() throws Exception {
            AtomicBoolean ran = new AtomicBoolean();
            locker.run(() -> ran.set(true));
            assertTrue(ran.get());
            assertEquals("value", locker.call(() -> "value"));
        }

        @Test
        public void testReentrant() throws Exception {
            assertEquals("nested", locker.call(() -> locker.call(() -> "nested")));
        }

        @Test
        public void testCallbackExceptions() throws Exception {
            IllegalStateException runtime = new IllegalStateException("runtime");
            LockerException runFailure =
                expect(LockerException.Reason.ACTION_FAILED, () -> locker.run(() -> {
                    throw runtime;
                }));
            assertSame(runtime, runFailure.getCause());

            Exception checked = new Exception("checked");
            LockerException callFailure =
                expect(LockerException.Reason.ACTION_FAILED, () -> locker.call(() -> {
                    throw checked;
                }));
            assertSame(checked, callFailure.getCause());
            assertEquals("after-failure", locker.call(() -> "after-failure"));
        }

        @Test
        public void testUnsupportedRead() {
            expect(LockerException.Reason.UNSUPPORTED_READ, () -> locker.runRead(() -> {
            }));
            expect(LockerException.Reason.UNSUPPORTED_READ, () -> locker.callRead(() -> "value"));
            expect(LockerException.Reason.UNSUPPORTED_READ,
                () -> locker.runRead(() -> {
                }, Duration.ZERO));
            expect(LockerException.Reason.UNSUPPORTED_READ,
                () -> locker.callRead(() -> "value", Duration.ZERO));
        }

        @Test
        public void testUnsupportedTimeout() {
            expect(LockerException.Reason.UNSUPPORTED_TIMEOUT,
                () -> locker.run(() -> {
                }, Duration.ZERO));
            expect(LockerException.Reason.UNSUPPORTED_TIMEOUT,
                () -> locker.call(() -> "value", Duration.ZERO));
        }

        @Test
        public void testErrorIsNotWrapped() throws Exception {
            AssertionError error = new AssertionError("error");
            assertSame(error, assertThrows(AssertionError.class, () -> locker.run(() -> {
                throw error;
            })));
            assertEquals("after-error", locker.call(() -> "after-error"));
        }
    }

    @Nested
    public class ReentrantLockerTest {

        private final SimpleLocker locker = SimpleLocker.newReentrant();

        @Test
        public void testCapabilities() {
            assertFalse(locker.supportsRead());
            assertTrue(locker.supportsTimeout());
        }

        @Test
        public void testRunCallAndReentrant() throws Exception {
            AtomicBoolean ran = new AtomicBoolean();
            locker.run(() -> ran.set(true));
            assertTrue(ran.get());
            assertEquals("nested", locker.call(() -> locker.call(() -> "nested")));
        }

        @Test
        public void testTimeoutOverloads() throws Exception {
            AtomicBoolean timed = new AtomicBoolean();
            locker.run(() -> timed.set(true), Duration.ZERO);
            assertTrue(timed.get());
            assertEquals(1, locker.call(() -> 1, Duration.ofMillis(1)));
            assertEquals(2, locker.call(() -> 2, Duration.ZERO));
            assertEquals(3, locker.call(() -> 3, Duration.ofSeconds(Long.MAX_VALUE)));
        }

        @Test
        public void testCallbackExceptions() throws Exception {
            IllegalStateException failure = new IllegalStateException("failure");
            LockerException exception =
                expect(LockerException.Reason.ACTION_FAILED, () -> locker.run(() -> {
                    throw failure;
                }, Duration.ZERO));
            assertSame(failure, exception.getCause());
            assertCanAcquireFromAnotherThread(locker);

            Exception checked = new Exception("checked");
            LockerException callException =
                expect(LockerException.Reason.ACTION_FAILED, () -> locker.call(() -> {
                    throw checked;
                }));
            assertSame(checked, callException.getCause());
            assertCanAcquireFromAnotherThread(locker);
        }

        @Test
        public void testUnsupportedRead() {
            expect(LockerException.Reason.UNSUPPORTED_READ, () -> locker.runRead(() -> {
            }));
            expect(LockerException.Reason.UNSUPPORTED_READ, () -> locker.callRead(() -> "value"));
            expect(LockerException.Reason.UNSUPPORTED_READ,
                () -> locker.runRead(() -> {
                }, Duration.ZERO));
            expect(LockerException.Reason.UNSUPPORTED_READ,
                () -> locker.callRead(() -> "value", Duration.ZERO));
        }

        @Test
        public void testTimeoutWhenHeld() throws InterruptedException {
            CountDownLatch locked = new CountDownLatch(1);
            CountDownLatch release = new CountDownLatch(1);
            Thread holder = new Thread(() -> locker.run(() -> {
                locked.countDown();
                awaitUnchecked(release);
            }));
            holder.start();
            try {
                assertTrue(locked.await(1, TimeUnit.SECONDS));
                expect(LockerException.Reason.TIMEOUT, () -> locker.run(() -> {
                }, Duration.ZERO));
                expect(LockerException.Reason.TIMEOUT,
                    () -> locker.call(() -> "value", Duration.ofMillis(10)));
            } finally {
                release.countDown();
                holder.join(1000);
            }
            assertFalse(holder.isAlive());
            assertCanAcquireFromAnotherThread(locker);
        }

        @Test
        public void testInterruptedWaiter() throws InterruptedException {
            CountDownLatch locked = new CountDownLatch(1);
            CountDownLatch release = new CountDownLatch(1);
            AtomicReference<LockerException> failure = new AtomicReference<>();
            AtomicBoolean interrupted = new AtomicBoolean();
            Thread holder = new Thread(() -> locker.run(() -> {
                locked.countDown();
                awaitUnchecked(release);
            }));
            holder.start();
            try {
                assertTrue(locked.await(1, TimeUnit.SECONDS));
                CountDownLatch waiterReady = new CountDownLatch(1);
                Thread waiter = new Thread(() -> {
                    waiterReady.countDown();
                    try {
                        locker.run(() -> {
                        }, Duration.ofSeconds(30));
                    } catch (LockerException e) {
                        failure.set(e);
                    } finally {
                        interrupted.set(Thread.currentThread().isInterrupted());
                    }
                });
                waiter.start();
                try {
                    assertTrue(waiterReady.await(1, TimeUnit.SECONDS));
                    waiter.interrupt();
                    waiter.join(1000);
                    assertFalse(waiter.isAlive());
                } finally {
                    waiter.interrupt();
                }
                LockerException exception = failure.get();
                assertNotNull(exception);
                assertEquals(LockerException.Reason.INTERRUPTED, exception.reason());
                assertTrue(exception.getCause() instanceof InterruptedException);
                assertTrue(interrupted.get());
            } finally {
                release.countDown();
                holder.join(1000);
            }
            assertFalse(holder.isAlive());
            assertCanAcquireFromAnotherThread(locker);
        }
    }

    @Nested
    public class ReadWriteLockerTest {

        private final SimpleLocker locker = SimpleLocker.newReadWrite();

        @Test
        public void testCapabilities() {
            assertTrue(locker.supportsRead());
            assertTrue(locker.supportsTimeout());
        }

        @Test
        public void testRunAndCallModes() throws Exception {
            AtomicBoolean ran = new AtomicBoolean();
            locker.runRead(() -> ran.set(true));
            assertTrue(ran.get());
            locker.runRead(() -> ran.set(false), Duration.ZERO);
            assertFalse(ran.get());
            assertEquals("write", locker.call(() -> "write"));
            assertEquals("read", locker.callRead(() -> "read"));
            assertEquals("read-timeout", locker.callRead(() -> "read-timeout", Duration.ZERO));
            assertEquals("write-timeout", locker.call(() -> "write-timeout", Duration.ofMillis(1)));
        }

        @Test
        public void testWriteCanAcquireRead() throws Exception {
            assertEquals("downgraded", locker.call(() -> locker.callRead(() -> "downgraded")));
        }

        @Test
        public void testConcurrentReaders() throws InterruptedException {
            CountDownLatch locked = new CountDownLatch(1);
            CountDownLatch release = new CountDownLatch(1);
            Thread reader = new Thread(() -> locker.runRead(() -> {
                locked.countDown();
                awaitUnchecked(release);
            }));
            reader.start();
            try {
                assertTrue(locked.await(1, TimeUnit.SECONDS));
                assertEquals("concurrent-read", locker.callRead(() -> "concurrent-read", Duration.ZERO));
                expect(LockerException.Reason.TIMEOUT, () -> locker.run(() -> {
                }, Duration.ZERO));
            } finally {
                release.countDown();
                reader.join(1000);
            }
            assertFalse(reader.isAlive());
        }

        @Test
        public void testWriterExcludesReadersAndWriters() throws InterruptedException {
            CountDownLatch locked = new CountDownLatch(1);
            CountDownLatch release = new CountDownLatch(1);
            Thread writer = new Thread(() -> locker.run(() -> {
                locked.countDown();
                awaitUnchecked(release);
            }));
            writer.start();
            try {
                assertTrue(locked.await(1, TimeUnit.SECONDS));
                expect(LockerException.Reason.TIMEOUT,
                    () -> locker.callRead(() -> "blocked", Duration.ZERO));
                expect(LockerException.Reason.TIMEOUT, () -> locker.run(() -> {
                }, Duration.ZERO));
            } finally {
                release.countDown();
                writer.join(1000);
            }
            assertFalse(writer.isAlive());
        }

        @Test
        public void testCallbackExceptions() throws InterruptedException {
            expect(LockerException.Reason.ACTION_FAILED, () -> locker.runRead(() -> {
                throw new IllegalStateException("read-failure");
            }));
            expect(LockerException.Reason.ACTION_FAILED, () -> locker.callRead(() -> {
                throw new Exception("read-call-failure");
            }));
            assertCanAcquireFromAnotherThread(locker);
        }
    }

    @Nested
    public class InvalidTimeoutTest {

        @Test
        public void testInvalidTimeout() {
            SimpleLocker locker = SimpleLocker.newReadWrite();
            expect(LockerException.Reason.INVALID_TIMEOUT,
                () -> locker.run(() -> {
                }, Duration.ofMillis(-1)));
            expect(LockerException.Reason.INVALID_TIMEOUT,
                () -> locker.call(() -> "value", Duration.ofMillis(-1)));
            expect(LockerException.Reason.INVALID_TIMEOUT,
                () -> locker.runRead(() -> {
                }, Duration.ofMillis(-1)));
            expect(LockerException.Reason.INVALID_TIMEOUT,
                () -> locker.callRead(() -> "value", Duration.ofMillis(-1)));
        }
    }

    @Nested
    public class LockerExceptionTest {

        @Test
        public void testWithoutCause() {
            LockerException withoutCause = new LockerException(LockerException.Reason.TIMEOUT);
            assertEquals(LockerException.Reason.TIMEOUT, withoutCause.reason());
            assertNull(withoutCause.getCause());
            assertTrue(withoutCause.hasReason(LockerException.Reason.TIMEOUT));
            assertFalse(withoutCause.hasReason(LockerException.Reason.ACTION_FAILED));
        }

        @Test
        public void testWithCause() {
            Exception cause = new Exception("cause");
            LockerException withCause = new LockerException(LockerException.Reason.ACTION_FAILED, cause);
            assertEquals(LockerException.Reason.ACTION_FAILED, withCause.reason());
            assertSame(cause, withCause.getCause());
            assertTrue(withCause.hasReason(LockerException.Reason.ACTION_FAILED));
        }
    }

    private static LockerException expect(LockerException.Reason reason, Executable executable) {
        LockerException exception = assertThrows(LockerException.class, executable);
        assertEquals(reason, exception.reason());
        return exception;
    }

    private static void assertCanAcquireFromAnotherThread(SimpleLocker locker) throws InterruptedException {
        AtomicReference<String> result = new AtomicReference<>();
        Thread thread = new Thread(() -> result.set(locker.call(() -> "acquired", Duration.ZERO)));
        thread.start();
        thread.join(1000);
        assertFalse(thread.isAlive());
        assertEquals("acquired", result.get());
    }

    private static void awaitUnchecked(CountDownLatch latch) {
        try {
            latch.await();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new AssertionError(e);
        }
    }
}
