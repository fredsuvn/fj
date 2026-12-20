package tests.core.base.logging;

import internal.test.throwing.ThrowingAppender;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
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
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.regex.Pattern;
import java.util.stream.Stream;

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
    private static final @Nonnull RuntimeException LOGGING_CAUSE = new RuntimeException("cause");

    @Nested
    public class SimpleLoggerTest {

        @Test
        public void testSystemLogger() {
            SimpleLogger logger = SimpleLogger.system();
            {
                // the default level is INFO
                assertEquals(SimpleLogger.Level.INFO, logger.level());
            }
            {
                // the same shared logger is returned
                assertSame(logger, SimpleLogger.system());
            }
        }

        @ParameterizedTest
        @MethodSource("tests.core.base.logging.LoggingTest#levels")
        public void testNewLoggerLevel(SimpleLogger.Level level) {
            SimpleLogger logger = SimpleLogger.newLogger(level, new StringBuilder());
            assertEquals(level, logger.level());
        }

        @Test
        public void testInfoOutput() {
            StringBuilder output = new StringBuilder();
            SimpleLogger logger = SimpleLogger.newLogger(SimpleLogger.Level.INFO, output);
            logger.info("message");
            assertLogOutput(output, SimpleLogger.Level.INFO, "testInfoOutput", "message");
        }

        @ParameterizedTest
        @MethodSource("tests.core.base.logging.LoggingTest#levels")
        public void testEachLevelWritesOwnLevel(SimpleLogger.Level level) {
            StringBuilder output = new StringBuilder();
            SimpleLogger logger = SimpleLogger.newLogger(SimpleLogger.Level.TRACE, output);
            callLogMethod(logger, level, "message");
            assertLogOutput(output, level, "callLogMethod", "message");
        }

        @ParameterizedTest
        @MethodSource("tests.core.base.logging.LoggingTest#levelFilterCases")
        public void testIsEnabled(
            SimpleLogger.Level loggerLevel, SimpleLogger.Level messageLevel, boolean expected
        ) {
            SimpleLogger logger = SimpleLogger.newLogger(loggerLevel, new StringBuilder());
            assertEquals(expected, logger.isEnabled(messageLevel));
        }

        @ParameterizedTest
        @MethodSource("tests.core.base.logging.LoggingTest#shortcutCases")
        public void testShortcutMethods(
            SimpleLogger.Level loggerLevel, Predicate<SimpleLogger> shortcut, boolean expected
        ) {
            SimpleLogger logger = SimpleLogger.newLogger(loggerLevel, new StringBuilder());
            assertEquals(expected, shortcut.test(logger));
        }

        @ParameterizedTest
        @MethodSource("tests.core.base.logging.LoggingTest#levelFilterCases")
        public void testLogFiltersByLevel(
            SimpleLogger.Level loggerLevel, SimpleLogger.Level messageLevel, boolean expected
        ) {
            StringBuilder output = new StringBuilder();
            SimpleLogger logger = SimpleLogger.newLogger(loggerLevel, output);
            callLogMethod(logger, messageLevel, "message");
            if (expected) {
                assertLogOutput(output, messageLevel, "callLogMethod", "message");
            } else {
                assertEquals("", output.toString());
            }
        }

        @ParameterizedTest
        @MethodSource("tests.core.base.logging.LoggingTest#messageFormats")
        public void testMessageFormatting(Object[] message, String expected) {
            StringBuilder output = new StringBuilder();
            SimpleLogger logger = SimpleLogger.newLogger(SimpleLogger.Level.INFO, output);
            logger.info(message);
            assertLogOutput(output, SimpleLogger.Level.INFO, "testMessageFormatting", expected);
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

        @Test
        public void testDefaultConstructor() {
            LoggingException exception = new LoggingException();
            {
                // message and cause are unset
                assertNull(exception.getMessage());
                assertNull(exception.getCause());
            }
            {
                // it is a runtime fj exception
                assertTrue(exception instanceof FjRuntimeException);
            }
        }

        @Test
        public void testMessageConstructor() {
            LoggingException exception = new LoggingException("message");
            assertEquals("message", exception.getMessage());
            assertNull(exception.getCause());
        }

        @Test
        public void testMessageAndCauseConstructor() {
            LoggingException exception = new LoggingException("message", LOGGING_CAUSE);
            assertEquals("message", exception.getMessage());
            assertSame(LOGGING_CAUSE, exception.getCause());
        }

        @Test
        public void testCauseConstructor() {
            LoggingException exception = new LoggingException(LOGGING_CAUSE);
            assertEquals(LOGGING_CAUSE.toString(), exception.getMessage());
            assertSame(LOGGING_CAUSE, exception.getCause());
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

        @ParameterizedTest
        @MethodSource("tests.core.base.logging.LoggingTest#levelFilterCases")
        public void testLevelFiltering(
            SimpleLogger.Level loggerLevel, SimpleLogger.Level messageLevel, boolean expected
        ) {
            CapturingLogger logger = new CapturingLogger(loggerLevel);
            callLogMethod(logger, messageLevel, "message");
            assertEquals(expected ? 1 : 0, logger.logCount);
            if (expected) {
                assertEquals(messageLevel, logger.log.level());
                assertArrayEquals(new Object[]{"message"}, logger.log.message());
            }
        }

        @ParameterizedTest
        @MethodSource("tests.core.base.logging.LoggingTest#levels")
        public void testEachMethodDelegates(SimpleLogger.Level level) {
            CapturingLogger logger = new CapturingLogger(SimpleLogger.Level.TRACE);
            callLogMethod(logger, level, "message");
            assertEquals(level, logger.log.level());
            assertEquals(level.name().toLowerCase(Locale.ROOT), logger.method.getName());
            assertSame(AbstractSimpleLogger.class, logger.method.getDeclaringClass());
        }
    }

    @Nested
    public class LazyLogTest {

        @ParameterizedTest
        @MethodSource("tests.core.base.logging.LoggingTest#lazyLogOrigins")
        public void testOrigin(Object origin, LazyLog<?> lazyLog) {
            assertSame(origin, lazyLog.origin());
        }

        @ParameterizedTest
        @MethodSource("tests.core.base.logging.LoggingTest#countingLazyLogs")
        public void testConversionDeferred(Function<AtomicInteger, LazyLog<?>> factory) {
            AtomicInteger count = new AtomicInteger();
            LazyLog<?> lazyLog = factory.apply(count);
            assertEquals(0, count.get());
            assertEquals("value", lazyLog.toString());
            assertEquals(1, count.get());
        }

        @ParameterizedTest
        @MethodSource("tests.core.base.logging.LoggingTest#countingLazyLogs")
        public void testConversionCached(Function<AtomicInteger, LazyLog<?>> factory) {
            AtomicInteger count = new AtomicInteger();
            LazyLog<?> lazyLog = factory.apply(count);
            assertEquals("value", lazyLog.toString());
            assertEquals("value", lazyLog.toString());
            assertEquals(1, count.get());
        }

        @ParameterizedTest
        @MethodSource("tests.core.base.logging.LoggingTest#objectConversions")
        public void testObjectConversion(Object origin, String expected) {
            assertEquals(expected, LazyLog.wrap(origin).toString());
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
            CountDownLatch secondStarted = new CountDownLatch(1);
            Thread second = new Thread(() -> {
                secondStarted.countDown();
                secondValue.set(lazyLog.toString());
            });
            try {
                first.start();
                assertTrue(entered.await(5L, TimeUnit.SECONDS));
                second.start();
                assertTrue(secondStarted.await(5L, TimeUnit.SECONDS));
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

    private static Stream<SimpleLogger.Level> levels() {
        return Stream.of(SimpleLogger.Level.values());
    }

    private static Stream<Arguments> levelFilterCases() {
        return Stream.of(SimpleLogger.Level.values()).flatMap(loggerLevel ->
            Stream.of(SimpleLogger.Level.values()).map(messageLevel ->
                Arguments.of(loggerLevel, messageLevel, isLevelEnabled(loggerLevel, messageLevel))
            )
        );
    }

    private static boolean isLevelEnabled(
        SimpleLogger.Level loggerLevel, SimpleLogger.Level messageLevel
    ) {
        return messageLevel.ordinal() <= loggerLevel.ordinal();
    }

    private static Stream<Arguments> shortcutCases() {
        return Stream.of(SimpleLogger.Level.values()).flatMap(loggerLevel ->
            Stream.of(
                shortcutCase(loggerLevel, SimpleLogger.Level.FATAL, SimpleLogger::isFatalEnabled),
                shortcutCase(loggerLevel, SimpleLogger.Level.ERROR, SimpleLogger::isErrorEnabled),
                shortcutCase(loggerLevel, SimpleLogger.Level.WARN, SimpleLogger::isWarnEnabled),
                shortcutCase(loggerLevel, SimpleLogger.Level.INFO, SimpleLogger::isInfoEnabled),
                shortcutCase(loggerLevel, SimpleLogger.Level.DEBUG, SimpleLogger::isDebugEnabled),
                shortcutCase(loggerLevel, SimpleLogger.Level.TRACE, SimpleLogger::isTraceEnabled)
            )
        );
    }

    private static Arguments shortcutCase(
        SimpleLogger.Level loggerLevel,
        SimpleLogger.Level messageLevel,
        Predicate<SimpleLogger> shortcut
    ) {
        return Arguments.of(loggerLevel, shortcut, isLevelEnabled(loggerLevel, messageLevel));
    }

    private static Stream<Arguments> messageFormats() {
        return Stream.of(
            Arguments.of(new Object[]{"a", 1, true}, "a1true"),
            Arguments.of(new Object[]{"a", null, "b"}, "anullb"),
            Arguments.of(new Object[]{}, ""),
            Arguments.of(new Object[]{"a\nb"}, "a\nb")
        );
    }

    private static Stream<Arguments> lazyLogOrigins() {
        Object object = new Object();
        Supplier<String> supplier = () -> "value";
        return Stream.of(
            Arguments.of(object, LazyLog.wrap(object)),
            Arguments.of(supplier, LazyLog.wrap(supplier))
        );
    }

    private static Stream<Function<AtomicInteger, LazyLog<?>>> countingLazyLogs() {
        return Stream.<Function<AtomicInteger, LazyLog<?>>>of(
            count -> LazyLog.wrap(new Object() {

                @Override
                public String toString() {
                    count.incrementAndGet();
                    return "value";
                }
            }),
            count -> LazyLog.wrap((Supplier<String>) () -> {
                count.incrementAndGet();
                return "value";
            })
        );
    }

    private static Stream<Arguments> objectConversions() {
        return Stream.of(
            Arguments.of(new int[]{1, 2}, "[1, 2]"),
            Arguments.of(new int[][]{{1, 2}}, "[[1, 2]]"),
            Arguments.of((Object) null, "null")
        );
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
