package tests.core.base.logging;

import internal.test.throwing.ThrowingAppender;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import space.sunqian.annotation.Nonnull;
import space.sunqian.fj.Fj;
import space.sunqian.fj.base.exception.FjRuntimeException;
import space.sunqian.fj.base.logging.AbstractSimpleLogger;
import space.sunqian.fj.base.logging.LazyLog;
import space.sunqian.fj.base.logging.LoggingException;
import space.sunqian.fj.base.logging.SimpleLogger;

import java.io.IOException;
import java.lang.reflect.Method;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Supplier;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class LoggingTest {

    private static final @Nonnull String TIMESTAMP_PATTERN =
        "\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}\\.\\d{3}";

    @Nested
    public class SimpleLoggerTest {

        @Test
        public void testSystemLogger() {
            SimpleLogger logger = SimpleLogger.system();
            assertEquals(SimpleLogger.Level.INFO, logger.level());
            assertSame(logger, SimpleLogger.system());
        }

        @Test
        public void testNewLoggerLevel() {
            for (SimpleLogger.Level level : SimpleLogger.Level.values()) {
                SimpleLogger logger = SimpleLogger.newLogger(level, new StringBuilder());
                assertEquals(level, logger.level());
            }
        }

        @Test
        public void testInfoOutput() {
            StringBuilder output = new StringBuilder();
            SimpleLogger logger = SimpleLogger.newLogger(SimpleLogger.Level.INFO, output);
            logger.info("message");
            assertLogOutput(output, SimpleLogger.Level.INFO, "testInfoOutput", "message");
        }

        @Test
        public void testEachLevelWritesOwnLevel() {
            for (SimpleLogger.Level level : SimpleLogger.Level.values()) {
                StringBuilder output = new StringBuilder();
                SimpleLogger logger = SimpleLogger.newLogger(SimpleLogger.Level.TRACE, output);
                callLogMethod(logger, level, "message");
                assertLogOutput(output, level, "callLogMethod", "message");
            }
        }

        @Test
        public void testLevelFilteringAndShortcuts() {
            for (SimpleLogger.Level loggerLevel : SimpleLogger.Level.values()) {
                for (SimpleLogger.Level messageLevel : SimpleLogger.Level.values()) {
                    StringBuilder output = new StringBuilder();
                    SimpleLogger logger = SimpleLogger.newLogger(loggerLevel, output);
                    assertEquals(messageLevel.ordinal() <= loggerLevel.ordinal(), logger.isEnabled(messageLevel));
                    assertEquals(logger.isEnabled(SimpleLogger.Level.FATAL), logger.isFatalEnabled());
                    assertEquals(logger.isEnabled(SimpleLogger.Level.ERROR), logger.isErrorEnabled());
                    assertEquals(logger.isEnabled(SimpleLogger.Level.WARN), logger.isWarnEnabled());
                    assertEquals(logger.isEnabled(SimpleLogger.Level.INFO), logger.isInfoEnabled());
                    assertEquals(logger.isEnabled(SimpleLogger.Level.DEBUG), logger.isDebugEnabled());
                    assertEquals(logger.isEnabled(SimpleLogger.Level.TRACE), logger.isTraceEnabled());
                    callLogMethod(logger, messageLevel, "message");
                    if (messageLevel.ordinal() <= loggerLevel.ordinal()) {
                        assertLogOutput(output, messageLevel, "callLogMethod", "message");
                    } else {
                        assertEquals("", output.toString());
                    }
                }
            }
        }

        @Test
        public void testMessagePartsConvertedInOrder() {
            StringBuilder output = new StringBuilder();
            SimpleLogger logger = SimpleLogger.newLogger(SimpleLogger.Level.INFO, output);
            logger.info("a", 1, true);
            assertLogOutput(output, SimpleLogger.Level.INFO, "testMessagePartsConvertedInOrder", "a1true");
        }

        @Test
        public void testNullMessagePart() {
            StringBuilder output = new StringBuilder();
            SimpleLogger logger = SimpleLogger.newLogger(SimpleLogger.Level.INFO, output);
            logger.info("a", (Object) null, "b");
            assertLogOutput(output, SimpleLogger.Level.INFO, "testNullMessagePart", "anullb");
        }

        @Test
        public void testEmptyMessage() {
            StringBuilder output = new StringBuilder();
            SimpleLogger logger = SimpleLogger.newLogger(SimpleLogger.Level.INFO, output);
            logger.info();
            assertLogOutput(output, SimpleLogger.Level.INFO, "testEmptyMessage", "");
        }

        @Test
        public void testLineBreakNotEscaped() {
            StringBuilder output = new StringBuilder();
            SimpleLogger logger = SimpleLogger.newLogger(SimpleLogger.Level.INFO, output);
            logger.info("a\nb");
            assertLogOutput(output, SimpleLogger.Level.INFO, "testLineBreakNotEscaped", "a\nb");
        }
    }

    @Nested
    public class LogFailureTest {

        @Test
        public void testFormattingFailureReport() {
            StringBuilder output = new StringBuilder();
            SimpleLogger logger = SimpleLogger.newLogger(SimpleLogger.Level.INFO, output);
            Object failingMessage = new Object() {

                @Override
                public String toString() {
                    throw new IllegalStateException("message failure");
                }
            };
            assertDoesNotThrow(() -> logger.info(failingMessage));
            String report = output.toString();
            assertTrue(report.startsWith("Failed to write log message:"));
            assertTrue(report.contains("IllegalStateException: message failure"));
        }

        @Test
        public void testAppendFailureReport() {
            FailOnceAppendable output = new FailOnceAppendable();
            SimpleLogger logger = SimpleLogger.newLogger(SimpleLogger.Level.INFO, output);
            assertDoesNotThrow(() -> logger.info("message"));
            String report = output.toString();
            assertTrue(report.startsWith("Failed to write log message:"));
            assertTrue(report.contains("IOException: append failure"));
        }

        @Test
        public void testFailureReportFailure() {
            SimpleLogger logger = SimpleLogger.newLogger(SimpleLogger.Level.INFO, new ThrowingAppender());
            LoggingException exception = assertThrows(LoggingException.class, () -> logger.info("message"));
            assertTrue(exception.getCause() instanceof IOException);
            assertEquals(1, exception.getSuppressed().length);
            assertTrue(exception.getSuppressed()[0] instanceof IOException);
        }

        @Test
        public void testSameExceptionIsNotSuppressedTwice() {
            IOException failure = new IOException("same failure");
            Appendable appendable = new Appendable() {

                @Override
                public Appendable append(CharSequence csq) throws IOException {
                    throw failure;
                }

                @Override
                public Appendable append(CharSequence csq, int start, int end) throws IOException {
                    throw failure;
                }

                @Override
                public Appendable append(char c) throws IOException {
                    throw failure;
                }
            };
            SimpleLogger logger = SimpleLogger.newLogger(SimpleLogger.Level.INFO, appendable);
            LoggingException exception = assertThrows(LoggingException.class, () -> logger.info("message"));
            assertSame(failure, exception.getCause());
            assertEquals(0, exception.getSuppressed().length);
        }
    }

    @Nested
    public class LoggingExceptionTest {

        private final RuntimeException cause = new RuntimeException("cause");

        @Test
        public void testDefaultConstructor() {
            LoggingException exception = new LoggingException();
            assertNull(exception.getMessage());
            assertNull(exception.getCause());
            assertTrue(exception instanceof FjRuntimeException);
        }

        @Test
        public void testMessageConstructor() {
            LoggingException exception = new LoggingException("message");
            assertEquals("message", exception.getMessage());
            assertNull(exception.getCause());
        }

        @Test
        public void testMessageAndCauseConstructor() {
            LoggingException exception = new LoggingException("message", cause);
            assertEquals("message", exception.getMessage());
            assertSame(cause, exception.getCause());
        }

        @Test
        public void testCauseConstructor() {
            LoggingException exception = new LoggingException(cause);
            assertEquals(cause.toString(), exception.getMessage());
            assertSame(cause, exception.getCause());
        }
    }

    @Nested
    public class LogDataTest {

        @Test
        public void testNewLogFields() {
            ZonedDateTime timestamp = ZonedDateTime.of(2024, 1, 2, 3, 4, 5, 6, ZoneOffset.UTC);
            Object[] message = {"a", 1};
            StackTraceElement[] stackTrace = {new StackTraceElement("Cls", "method", "Cls.java", 7)};
            Thread thread = Thread.currentThread();
            SimpleLogger.Log log = SimpleLogger.newLog(
                timestamp,
                SimpleLogger.Level.WARN,
                message,
                stackTrace,
                thread
            );
            assertEquals(timestamp, log.timestamp());
            assertEquals(SimpleLogger.Level.WARN, log.level());
            assertArrayEquals(message, log.message());
            assertArrayEquals(stackTrace, log.stackTrace());
            assertSame(thread, log.thread());
        }

        @Test
        public void testEmptyFrame() {
            assertEquals(Fj.NULL_STRING, SimpleLogger.EMPTY_FRAME.getClassName());
            assertEquals(Fj.NULL_STRING, SimpleLogger.EMPTY_FRAME.getMethodName());
            assertNull(SimpleLogger.EMPTY_FRAME.getFileName());
            assertEquals(-1, SimpleLogger.EMPTY_FRAME.getLineNumber());
        }
    }

    @Nested
    public class AbstractSimpleLoggerTest {

        @Test
        public void testAcceptedLogs() throws Exception {
            CapturingLogger logger = new CapturingLogger(SimpleLogger.Level.DEBUG);
            logger.info("a", 1);
            assertEquals(1, logger.logCount);
            assertNotNull(logger.log);
            assertEquals(SimpleLogger.Level.INFO, logger.log.level());
            assertArrayEquals(new Object[]{"a", 1}, logger.log.message());
            assertSame(Thread.currentThread(), logger.log.thread());
            assertNotNull(logger.log.timestamp());
            assertTrue(logger.log.stackTrace().length > 0);
            assertEquals(AbstractSimpleLogger.class.getMethod("info", Object[].class), logger.method);
        }

        @Test
        public void testFilteredLogs() {
            CapturingLogger logger = new CapturingLogger(SimpleLogger.Level.WARN);
            logger.info("filtered");
            assertEquals(0, logger.logCount);
            logger.warn("same");
            assertEquals(1, logger.logCount);
            logger.error("higher");
            assertEquals(2, logger.logCount);
            assertEquals(SimpleLogger.Level.ERROR, logger.log.level());
            assertArrayEquals(new Object[]{"higher"}, logger.log.message());
        }

        @Test
        public void testEachMethodDelegates() {
            CapturingLogger logger = new CapturingLogger(SimpleLogger.Level.TRACE);
            for (SimpleLogger.Level level : SimpleLogger.Level.values()) {
                callLogMethod(logger, level, "message");
                assertEquals(level, logger.log.level());
                assertEquals(level.name().toLowerCase(Locale.ROOT), logger.method.getName());
                assertSame(AbstractSimpleLogger.class, logger.method.getDeclaringClass());
            }
        }
    }

    @Nested
    public class LazyLogTest {

        @Test
        public void testOrigin() {
            Object object = new Object();
            assertSame(object, LazyLog.wrap(object).origin());
            Supplier<String> supplier = () -> "value";
            assertSame(supplier, LazyLog.wrap(supplier).origin());
        }

        @Test
        public void testObjectConversionDeferred() {
            AtomicInteger count = new AtomicInteger();
            Object origin = new Object() {
                @Override
                public String toString() {
                    count.incrementAndGet();
                    return "value";
                }
            };
            LazyLog<Object> lazyLog = LazyLog.wrap(origin);
            assertEquals(0, count.get());
            assertEquals("value", lazyLog.toString());
            assertEquals(1, count.get());
        }

        @Test
        public void testObjectConversionCached() {
            AtomicInteger count = new AtomicInteger();
            Object origin = new Object() {
                @Override
                public String toString() {
                    count.incrementAndGet();
                    return "value";
                }
            };
            LazyLog<Object> lazyLog = LazyLog.wrap(origin);
            assertEquals("value", lazyLog.toString());
            assertEquals("value", lazyLog.toString());
            assertEquals(1, count.get());
        }

        @Test
        public void testSupplierEvaluationDeferred() {
            AtomicInteger count = new AtomicInteger();
            Supplier<String> supplier = () -> {
                count.incrementAndGet();
                return "value";
            };
            LazyLog<Supplier<String>> lazyLog = LazyLog.wrap(supplier);
            assertEquals(0, count.get());
            assertEquals("value", lazyLog.toString());
            assertEquals(1, count.get());
        }

        @Test
        public void testSupplierEvaluationCached() {
            AtomicInteger count = new AtomicInteger();
            Supplier<String> supplier = () -> {
                count.incrementAndGet();
                return "value";
            };
            LazyLog<Supplier<String>> lazyLog = LazyLog.wrap(supplier);
            assertEquals("value", lazyLog.toString());
            assertEquals("value", lazyLog.toString());
            assertEquals(1, count.get());
        }

        @Test
        public void testArrayAndNullConversion() {
            assertEquals("[1, 2]", LazyLog.wrap(new int[]{1, 2}).toString());
            assertEquals("[[1, 2]]", LazyLog.wrap(new int[][]{{1, 2}}).toString());
            assertEquals("null", LazyLog.wrap((Object) null).toString());
        }

        @Test
        public void testSupplierFailureIsNotCached() {
            IllegalStateException failure = new IllegalStateException("failure");
            AtomicInteger calls = new AtomicInteger();
            LazyLog<Supplier<String>> lazyLog = LazyLog.wrap(() -> {
                calls.incrementAndGet();
                throw failure;
            });
            assertSame(failure, assertThrows(IllegalStateException.class, lazyLog::toString));
            assertSame(failure, assertThrows(IllegalStateException.class, lazyLog::toString));
            assertEquals(2, calls.get());
        }

        @Test
        public void testFilteredMessageConversionDeferred() {
            StringBuilder output = new StringBuilder();
            SimpleLogger logger = SimpleLogger.newLogger(SimpleLogger.Level.INFO, output);
            AtomicInteger count = new AtomicInteger();
            Supplier<String> supplier = () -> {
                count.incrementAndGet();
                return "lazy";
            };
            LazyLog<Supplier<String>> message = LazyLog.wrap(supplier);
            logger.debug(message);
            assertEquals(0, count.get());
            assertEquals("", output.toString());
            logger.info(message);
            assertEquals(1, count.get());
            assertLogOutput(output, SimpleLogger.Level.INFO, "testFilteredMessageConversionDeferred", "lazy");
        }

        @Test
        public void testMessageConversionCachedAcrossLoggers() {
            AtomicInteger count = new AtomicInteger();
            Supplier<String> supplier = () -> {
                count.incrementAndGet();
                return "cached";
            };
            LazyLog<Supplier<String>> message = LazyLog.wrap(supplier);
            StringBuilder firstOutput = new StringBuilder();
            SimpleLogger firstLogger = SimpleLogger.newLogger(SimpleLogger.Level.INFO, firstOutput);
            firstLogger.info(message);
            assertEquals(1, count.get());
            assertLogOutput(
                firstOutput, SimpleLogger.Level.INFO, "testMessageConversionCachedAcrossLoggers", "cached"
            );
            StringBuilder secondOutput = new StringBuilder();
            SimpleLogger secondLogger = SimpleLogger.newLogger(SimpleLogger.Level.INFO, secondOutput);
            secondLogger.info(message);
            assertEquals(1, count.get());
            assertLogOutput(
                secondOutput, SimpleLogger.Level.INFO, "testMessageConversionCachedAcrossLoggers", "cached"
            );
        }

        @Test
        public void testConcurrentConversion() throws Exception {
            AtomicInteger calls = new AtomicInteger();
            CountDownLatch entered = new CountDownLatch(1);
            CountDownLatch release = new CountDownLatch(1);
            Supplier<String> supplier = () -> {
                calls.incrementAndGet();
                entered.countDown();
                try {
                    if (!release.await(5L, TimeUnit.SECONDS)) {
                        throw new AssertionError("Timed out before release");
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    throw new AssertionError(e);
                }
                return "value";
            };
            LazyLog<Supplier<String>> lazyLog = LazyLog.wrap(supplier);
            AtomicReference<String> firstValue = new AtomicReference<>();
            Thread first = new Thread(() -> firstValue.set(lazyLog.toString()));
            AtomicReference<String> secondValue = new AtomicReference<>();
            Thread second = new Thread(() -> secondValue.set(lazyLog.toString()));
            try {
                first.start();
                assertTrue(entered.await(5L, TimeUnit.SECONDS));
                second.start();
                long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(5);
                while (second.getState() != Thread.State.BLOCKED) {
                    assertTrue(System.nanoTime() < deadline);
                    Thread.sleep(1L);
                }
            } finally {
                release.countDown();
                first.join(5000L);
                second.join(5000L);
            }
            assertFalse(first.isAlive());
            assertFalse(second.isAlive());
            assertEquals("value", firstValue.get());
            assertEquals("value", secondValue.get());
            assertEquals(1, calls.get());
        }
    }

    @Test
    public void testConcurrentLogging() throws Exception {
        OverlapDetectingAppendable output = new OverlapDetectingAppendable();
        SimpleLogger logger = SimpleLogger.newLogger(SimpleLogger.Level.INFO, output);
        ExecutorService executor = Executors.newFixedThreadPool(4);
        CountDownLatch start = new CountDownLatch(1);
        try {
            List<Future<?>> futures = new ArrayList<>();
            for (int thread = 0; thread < 4; thread++) {
                int id = thread;
                futures.add(executor.submit(() -> {
                    start.await();
                    for (int i = 0; i < 25; i++) {
                        logger.info("thread-", id, "-message-", i);
                    }
                    return null;
                }));
            }
            start.countDown();
            for (Future<?> future : futures) {
                future.get(5L, TimeUnit.SECONDS);
            }
        } finally {
            executor.shutdownNow();
        }
        assertFalse(output.overlapped());
        String text = output.toString();
        String[] lines = text.split(Pattern.quote(System.lineSeparator()));
        assertEquals(100, lines.length);
        for (String line : lines) {
            assertTrue(line.matches(TIMESTAMP_PATTERN + "\\[INFO\\]@.*\\]: thread-\\d-message-\\d+"));
        }
    }

    private static void assertLogOutput(
        @Nonnull StringBuilder output,
        @Nonnull SimpleLogger.Level level,
        @Nonnull String callerMethod,
        @Nonnull String message
    ) {
        String classNamePattern = Pattern.quote(LoggingTest.class.getName()) + "(?:\\$[\\w$]+)?";
        String pattern = TIMESTAMP_PATTERN
            + "\\[" + Pattern.quote(level.name()) + "\\]@"
            + classNamePattern + "\\."
            + Pattern.quote(callerMethod)
            + "\\(\\d+\\)-\\["
            + Pattern.quote(Thread.currentThread().getName())
            + "\\]: "
            + Pattern.quote(message)
            + Pattern.quote(System.lineSeparator());
        assertTrue(Pattern.matches(pattern, output), output.toString());
    }

    private static void callLogMethod(
        @Nonnull SimpleLogger logger,
        @Nonnull SimpleLogger.Level level,
        Object @Nonnull ... message
    ) {
        switch (level) {
            case FATAL:
                logger.fatal(message);
                break;
            case ERROR:
                logger.error(message);
                break;
            case WARN:
                logger.warn(message);
                break;
            case INFO:
                logger.info(message);
                break;
            case DEBUG:
                logger.debug(message);
                break;
            case TRACE:
                logger.trace(message);
                break;
            default:
                throw new AssertionError(level);
        }
    }

    private static final class FailOnceAppendable implements Appendable {

        private final @Nonnull StringBuilder output = new StringBuilder();
        private boolean failed;

        @Override
        public Appendable append(CharSequence csq) throws IOException {
            if (!failed) {
                failed = true;
                throw new IOException("append failure");
            }
            output.append(csq);
            return this;
        }

        @Override
        public Appendable append(CharSequence csq, int start, int end) throws IOException {
            return append(csq.subSequence(start, end));
        }

        @Override
        public Appendable append(char c) throws IOException {
            return append(String.valueOf(c));
        }

        @Override
        public String toString() {
            return output.toString();
        }
    }

    private static final class OverlapDetectingAppendable implements Appendable {

        private final @Nonnull StringBuilder output = new StringBuilder();
        private final @Nonnull AtomicInteger active = new AtomicInteger();
        private final @Nonnull AtomicBoolean overlapped = new AtomicBoolean();

        @Override
        public Appendable append(CharSequence csq) {
            if (active.incrementAndGet() > 1) {
                overlapped.set(true);
            }
            try {
                Thread.sleep(1L);
                output.append(csq);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } finally {
                active.decrementAndGet();
            }
            return this;
        }

        @Override
        public Appendable append(CharSequence csq, int start, int end) {
            return append(csq.subSequence(start, end));
        }

        @Override
        public Appendable append(char c) {
            return append(String.valueOf(c));
        }

        private boolean overlapped() {
            return overlapped.get();
        }

        @Override
        public String toString() {
            return output.toString();
        }
    }

    private static final class CapturingLogger extends AbstractSimpleLogger {

        private SimpleLogger.Log log;
        private Method method;
        private int logCount;

        private CapturingLogger(@Nonnull SimpleLogger.Level level) {
            super(level);
        }

        @Override
        protected void log(@Nonnull SimpleLogger.Log log, @Nonnull Method method) {
            this.log = log;
            this.method = method;
            logCount++;
        }
    }
}
