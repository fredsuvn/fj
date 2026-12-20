package tests.core.base.lock;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import space.sunqian.fj.base.lock.LockerException;
import space.sunqian.fj.base.lock.SimpleLocker;

import java.time.Duration;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Stream;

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

        @ParameterizedTest
        @MethodSource("tests.core.base.lock.SimpleLockerTest#monitorCapabilities")
        public void testCapabilities(Predicate<SimpleLocker> capability, boolean expected) {
            assertEquals(expected, capability.test(locker));
        }

        @Test
        public void testRun() {
            AtomicBoolean ran = new AtomicBoolean();
            locker.run(() -> ran.set(true));
            assertTrue(ran.get());
        }

        @Test
        public void testCall() {
            assertEquals("value", locker.call(() -> "value"));
        }

        @Test
        public void testReentrant() {
            assertEquals("nested", locker.call(() -> locker.call(() -> "nested")));
        }

        @ParameterizedTest
        @MethodSource("tests.core.base.lock.SimpleLockerTest#monitorFailingOperations")
        public void testCallbackExceptionIsWrapped(
            Exception failure, Function<SimpleLocker, Executable> operation
        ) {
            LockerException exception = expect(LockerException.Reason.ACTION_FAILED, operation.apply(locker));
            assertSame(failure, exception.getCause());
        }

        @Test
        public void testFailureReleasesLock() {
            assertThrows(LockerException.class, () -> locker.call(() -> {
                throw new Exception("failure");
            }));
            assertEquals("after-failure", locker.call(() -> "after-failure"));
        }

        @ParameterizedTest
        @MethodSource("tests.core.base.lock.SimpleLockerTest#unsupportedReadOperations")
        public void testUnsupportedRead(
            Function<SimpleLocker, Executable> operation, LockerException.Reason expected
        ) {
            expect(expected, operation.apply(locker));
        }

        @ParameterizedTest
        @MethodSource("tests.core.base.lock.SimpleLockerTest#unsupportedTimeoutOperations")
        public void testUnsupportedTimeout(
            Function<SimpleLocker, Executable> operation, LockerException.Reason expected
        ) {
            expect(expected, operation.apply(locker));
        }

        @Test
        public void testErrorIsNotWrapped() {
            AssertionError error = new AssertionError("error");
            assertSame(error, assertThrows(AssertionError.class, () -> locker.run(() -> {
                throw error;
            })));
        }

        @Test
        public void testErrorReleasesLock() {
            assertThrows(AssertionError.class, () -> locker.run(() -> {
                throw new AssertionError("error");
            }));
            assertEquals("after-error", locker.call(() -> "after-error"));
        }
    }

    @Nested
    public class ReentrantLockerTest {

        private final SimpleLocker locker = SimpleLocker.newReentrant();

        @ParameterizedTest
        @MethodSource("tests.core.base.lock.SimpleLockerTest#reentrantCapabilities")
        public void testCapabilities(Predicate<SimpleLocker> capability, boolean expected) {
            assertEquals(expected, capability.test(locker));
        }

        @Test
        public void testRun() {
            AtomicBoolean ran = new AtomicBoolean();
            locker.run(() -> ran.set(true));
            assertTrue(ran.get());
        }

        @Test
        public void testReentrantCall() {
            assertEquals("nested", locker.call(() -> locker.call(() -> "nested")));
        }

        @Test
        public void testRunWithTimeout() {
            AtomicBoolean timed = new AtomicBoolean();
            locker.run(() -> timed.set(true), Duration.ZERO);
            assertTrue(timed.get());
        }

        @ParameterizedTest
        @MethodSource("tests.core.base.lock.SimpleLockerTest#callTimeouts")
        public void testCallWithTimeout(Callable<Integer> action, Duration timeout, int expected) {
            assertEquals(expected, locker.call(action, timeout));
        }

        @ParameterizedTest
        @MethodSource("tests.core.base.lock.SimpleLockerTest#reentrantFailingOperations")
        public void testCallbackExceptionIsWrapped(
            Exception failure, Function<SimpleLocker, Executable> operation
        ) {
            LockerException exception = expect(LockerException.Reason.ACTION_FAILED, operation.apply(locker));
            assertSame(failure, exception.getCause());
        }

        @ParameterizedTest
        @MethodSource("tests.core.base.lock.SimpleLockerTest#reentrantFailingActions")
        public void testFailureReleasesLock(Function<SimpleLocker, Executable> operation)
            throws InterruptedException {
            assertThrows(LockerException.class, operation.apply(locker));
            assertCanAcquireFromAnotherThread(locker);
        }

        @ParameterizedTest
        @MethodSource("tests.core.base.lock.SimpleLockerTest#unsupportedReadOperations")
        public void testUnsupportedRead(
            Function<SimpleLocker, Executable> operation, LockerException.Reason expected
        ) {
            expect(expected, operation.apply(locker));
        }

        @ParameterizedTest
        @MethodSource("tests.core.base.lock.SimpleLockerTest#timeoutWhenHeldOperations")
        public void testTimeoutWhenHeld(
            Function<SimpleLocker, Executable> operation, LockerException.Reason expected
        ) throws InterruptedException {
            CountDownLatch locked = new CountDownLatch(1);
            CountDownLatch release = new CountDownLatch(1);
            Thread holder = new Thread(() -> locker.run(() -> {
                locked.countDown();
                awaitUnchecked(release);
            }));
            holder.start();
            try {
                assertTrue(locked.await(1, TimeUnit.SECONDS));
                expect(expected, operation.apply(locker));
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

        @ParameterizedTest
        @MethodSource("tests.core.base.lock.SimpleLockerTest#readWriteCapabilities")
        public void testCapabilities(Predicate<SimpleLocker> capability, boolean expected) {
            assertEquals(expected, capability.test(locker));
        }

        @Test
        public void testRunRead() {
            AtomicBoolean ran = new AtomicBoolean();
            locker.runRead(() -> ran.set(true));
            assertTrue(ran.get());
        }

        @Test
        public void testRunReadWithTimeout() {
            AtomicBoolean ran = new AtomicBoolean(true);
            locker.runRead(() -> ran.set(false), Duration.ZERO);
            assertFalse(ran.get());
        }

        @Test
        public void testCall() {
            assertEquals("write", locker.call(() -> "write"));
        }

        @Test
        public void testCallWithTimeout() {
            assertEquals("write-timeout", locker.call(() -> "write-timeout", Duration.ofMillis(1)));
        }

        @Test
        public void testCallRead() {
            assertEquals("read", locker.callRead(() -> "read"));
        }

        @Test
        public void testCallReadWithTimeout() {
            assertEquals("read-timeout", locker.callRead(() -> "read-timeout", Duration.ZERO));
        }

        @Test
        public void testWriteCanAcquireRead() {
            assertEquals("downgraded", locker.call(() -> locker.callRead(() -> "downgraded")));
        }

        @Test
        public void testConcurrentReaders() throws InterruptedException {
            whileHoldingLock(true, () ->
                assertEquals("concurrent-read", locker.callRead(() -> "concurrent-read", Duration.ZERO)));
        }

        @Test
        public void testReadLockExcludesWriter() throws InterruptedException {
            whileHoldingLock(true, () ->
                expect(LockerException.Reason.TIMEOUT, () -> locker.run(() -> {
                }, Duration.ZERO)));
        }

        @ParameterizedTest
        @MethodSource("tests.core.base.lock.SimpleLockerTest#writerExclusionOperations")
        public void testWriterExcludesOtherOperations(
            Function<SimpleLocker, Executable> operation, LockerException.Reason expected
        ) throws InterruptedException {
            whileHoldingLock(false, () -> expect(expected, operation.apply(locker)));
        }

        @ParameterizedTest
        @MethodSource("tests.core.base.lock.SimpleLockerTest#readWriteFailingOperations")
        public void testCallbackExceptionIsWrapped(
            Exception failure, Function<SimpleLocker, Executable> operation
        ) {
            LockerException exception = expect(LockerException.Reason.ACTION_FAILED, operation.apply(locker));
            assertSame(failure, exception.getCause());
        }

        @ParameterizedTest
        @MethodSource("tests.core.base.lock.SimpleLockerTest#readWriteFailingActions")
        public void testFailureReleasesLock(Function<SimpleLocker, Executable> operation)
            throws InterruptedException {
            assertThrows(LockerException.class, operation.apply(locker));
            assertCanAcquireFromAnotherThread(locker);
        }

        private void whileHoldingLock(boolean read, Runnable check) throws InterruptedException {
            CountDownLatch locked = new CountDownLatch(1);
            CountDownLatch release = new CountDownLatch(1);
            Runnable action = () -> {
                locked.countDown();
                awaitUnchecked(release);
            };
            Thread holder = new Thread(() -> {
                if (read) {
                    locker.runRead(action);
                } else {
                    locker.run(action);
                }
            });
            holder.start();
            try {
                assertTrue(locked.await(1, TimeUnit.SECONDS));
                check.run();
            } finally {
                release.countDown();
                holder.join(1000);
            }
            assertFalse(holder.isAlive());
        }
    }

    @Nested
    public class InvalidTimeoutTest {

        @ParameterizedTest
        @MethodSource("tests.core.base.lock.SimpleLockerTest#invalidTimeoutOperations")
        public void testInvalidTimeout(
            Function<SimpleLocker, Executable> operation, LockerException.Reason expected
        ) {
            SimpleLocker locker = SimpleLocker.newReadWrite();
            expect(expected, operation.apply(locker));
        }
    }

    @Nested
    public class LockerExceptionTest {

        @Test
        public void testWithoutCause() {
            LockerException exception = new LockerException(LockerException.Reason.TIMEOUT);
            assertEquals(LockerException.Reason.TIMEOUT, exception.reason());
            assertNull(exception.getCause());
        }

        @Test
        public void testWithCause() {
            Exception cause = new Exception("cause");
            LockerException exception = new LockerException(LockerException.Reason.ACTION_FAILED, cause);
            assertEquals(LockerException.Reason.ACTION_FAILED, exception.reason());
            assertSame(cause, exception.getCause());
        }

        @ParameterizedTest
        @MethodSource("tests.core.base.lock.SimpleLockerTest#hasReasonCases")
        public void testHasReason(
            LockerException.Reason reason, LockerException.Reason query, boolean expected
        ) {
            assertEquals(expected, new LockerException(reason).hasReason(query));
        }
    }

    private static Stream<Arguments> capabilities(boolean supportsRead, boolean supportsTimeout) {
        return Stream.of(
            Arguments.of((Predicate<SimpleLocker>) SimpleLocker::supportsRead, supportsRead),
            Arguments.of((Predicate<SimpleLocker>) SimpleLocker::supportsTimeout, supportsTimeout)
        );
    }

    private static Stream<Arguments> monitorCapabilities() {
        return capabilities(false, false);
    }

    private static Stream<Arguments> reentrantCapabilities() {
        return capabilities(false, true);
    }

    private static Stream<Arguments> readWriteCapabilities() {
        return capabilities(true, true);
    }

    private static Stream<Arguments> unsupportedReadOperations() {
        return Stream.of(
            Arguments.of(
                (Function<SimpleLocker, Executable>) locker -> () -> locker.runRead(() -> {
                }),
                LockerException.Reason.UNSUPPORTED_READ
            ),
            Arguments.of(
                (Function<SimpleLocker, Executable>) locker -> () -> locker.callRead(() -> "value"),
                LockerException.Reason.UNSUPPORTED_READ
            ),
            Arguments.of(
                (Function<SimpleLocker, Executable>) locker -> () -> locker.runRead(() -> {
                }, Duration.ZERO),
                LockerException.Reason.UNSUPPORTED_READ
            ),
            Arguments.of(
                (Function<SimpleLocker, Executable>) locker -> () ->
                    locker.callRead(() -> "value", Duration.ZERO),
                LockerException.Reason.UNSUPPORTED_READ
            )
        );
    }

    private static Stream<Arguments> unsupportedTimeoutOperations() {
        return Stream.of(
            Arguments.of(
                (Function<SimpleLocker, Executable>) locker -> () -> locker.run(() -> {
                }, Duration.ZERO),
                LockerException.Reason.UNSUPPORTED_TIMEOUT
            ),
            Arguments.of(
                (Function<SimpleLocker, Executable>) locker -> () ->
                    locker.call(() -> "value", Duration.ZERO),
                LockerException.Reason.UNSUPPORTED_TIMEOUT
            )
        );
    }

    private static Stream<Arguments> invalidTimeoutOperations() {
        return Stream.of(
            Arguments.of(
                (Function<SimpleLocker, Executable>) locker -> () -> locker.run(() -> {
                }, Duration.ofMillis(-1)),
                LockerException.Reason.INVALID_TIMEOUT
            ),
            Arguments.of(
                (Function<SimpleLocker, Executable>) locker -> () ->
                    locker.call(() -> "value", Duration.ofMillis(-1)),
                LockerException.Reason.INVALID_TIMEOUT
            ),
            Arguments.of(
                (Function<SimpleLocker, Executable>) locker -> () -> locker.runRead(() -> {
                }, Duration.ofMillis(-1)),
                LockerException.Reason.INVALID_TIMEOUT
            ),
            Arguments.of(
                (Function<SimpleLocker, Executable>) locker -> () ->
                    locker.callRead(() -> "value", Duration.ofMillis(-1)),
                LockerException.Reason.INVALID_TIMEOUT
            )
        );
    }

    private static Stream<Arguments> callTimeouts() {
        return Stream.of(
            Arguments.of((Callable<Integer>) () -> 1, Duration.ofMillis(1), 1),
            Arguments.of((Callable<Integer>) () -> 2, Duration.ZERO, 2),
            Arguments.of((Callable<Integer>) () -> 3, Duration.ofSeconds(Long.MAX_VALUE), 3)
        );
    }

    private static Stream<Arguments> monitorFailingOperations() {
        IllegalStateException runtime = new IllegalStateException("runtime");
        Exception checked = new Exception("checked");
        return Stream.of(
            Arguments.of(
                runtime,
                (Function<SimpleLocker, Executable>) locker -> () -> locker.run(() -> {
                    throw runtime;
                })
            ),
            Arguments.of(
                checked,
                (Function<SimpleLocker, Executable>) locker -> () -> locker.call(() -> {
                    throw checked;
                })
            )
        );
    }

    private static Stream<Arguments> reentrantFailingOperations() {
        IllegalStateException failure = new IllegalStateException("failure");
        Exception checked = new Exception("checked");
        return Stream.of(
            Arguments.of(
                failure,
                (Function<SimpleLocker, Executable>) locker -> () -> locker.run(() -> {
                    throw failure;
                }, Duration.ZERO)
            ),
            Arguments.of(
                checked,
                (Function<SimpleLocker, Executable>) locker -> () -> locker.call(() -> {
                    throw checked;
                })
            )
        );
    }

    private static Stream<Function<SimpleLocker, Executable>> reentrantFailingActions() {
        IllegalStateException failure = new IllegalStateException("failure");
        Exception checked = new Exception("checked");
        return Stream.<Function<SimpleLocker, Executable>>of(
            locker -> () -> locker.run(() -> {
                throw failure;
            }, Duration.ZERO),
            locker -> () -> locker.call(() -> {
                throw checked;
            })
        );
    }

    private static Stream<Arguments> timeoutWhenHeldOperations() {
        return Stream.of(
            Arguments.of(
                (Function<SimpleLocker, Executable>) locker -> () -> locker.run(() -> {
                }, Duration.ZERO),
                LockerException.Reason.TIMEOUT
            ),
            Arguments.of(
                (Function<SimpleLocker, Executable>) locker -> () ->
                    locker.call(() -> "value", Duration.ofMillis(10)),
                LockerException.Reason.TIMEOUT
            )
        );
    }

    private static Stream<Arguments> readWriteFailingOperations() {
        IllegalStateException readFailure = new IllegalStateException("read-failure");
        Exception readCallFailure = new Exception("read-call-failure");
        return Stream.of(
            Arguments.of(
                readFailure,
                (Function<SimpleLocker, Executable>) locker -> () -> locker.runRead(() -> {
                    throw readFailure;
                })
            ),
            Arguments.of(
                readCallFailure,
                (Function<SimpleLocker, Executable>) locker -> () -> locker.callRead(() -> {
                    throw readCallFailure;
                })
            )
        );
    }

    private static Stream<Function<SimpleLocker, Executable>> readWriteFailingActions() {
        IllegalStateException readFailure = new IllegalStateException("read-failure");
        Exception readCallFailure = new Exception("read-call-failure");
        return Stream.<Function<SimpleLocker, Executable>>of(
            locker -> () -> locker.runRead(() -> {
                throw readFailure;
            }),
            locker -> () -> locker.callRead(() -> {
                throw readCallFailure;
            })
        );
    }

    private static Stream<Arguments> writerExclusionOperations() {
        return Stream.of(
            Arguments.of(
                (Function<SimpleLocker, Executable>) locker -> () ->
                    locker.callRead(() -> "blocked", Duration.ZERO),
                LockerException.Reason.TIMEOUT
            ),
            Arguments.of(
                (Function<SimpleLocker, Executable>) locker -> () -> locker.run(() -> {
                }, Duration.ZERO),
                LockerException.Reason.TIMEOUT
            )
        );
    }

    private static Stream<Arguments> hasReasonCases() {
        return Stream.of(
            Arguments.of(LockerException.Reason.TIMEOUT, LockerException.Reason.TIMEOUT, true),
            Arguments.of(LockerException.Reason.TIMEOUT, LockerException.Reason.ACTION_FAILED, false),
            Arguments.of(LockerException.Reason.ACTION_FAILED, LockerException.Reason.ACTION_FAILED, true)
        );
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
