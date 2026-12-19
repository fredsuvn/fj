package space.sunqian.fj.base.logging;

import space.sunqian.annotation.CachedResult;
import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.RetainedParam;
import space.sunqian.annotation.ThreadSafe;
import space.sunqian.fj.Fj;
import space.sunqian.fj.base.date.DateKit;
import space.sunqian.fj.base.exception.ThrowKit;
import space.sunqian.fj.base.lock.LockerException;
import space.sunqian.fj.base.lock.SimpleLocker;
import space.sunqian.fj.base.thread.TraceKit;

import java.lang.reflect.Method;
import java.time.ZonedDateTime;

final class SimpleLoggerBack {

    private static final @Nonnull SimpleLogger SYSTEM =
        new SimpleLoggerImpl(SimpleLogger.Level.INFO, System.out);

    @CachedResult
    static @Nonnull SimpleLogger system() {
        return SYSTEM;
    }

    static @Nonnull SimpleLogger newLogger(
        @Nonnull SimpleLogger.Level level, @Nonnull @RetainedParam Appendable appendable
    ) {
        return new SimpleLoggerImpl(level, appendable);
    }

    static @Nonnull SimpleLogger.Log newLog(
        @Nonnull ZonedDateTime timestamp,
        @Nonnull SimpleLogger.Level level,
        Object @Nonnull @RetainedParam [] message,
        @Nonnull StackTraceElement @Nonnull @RetainedParam [] stackTrace,
        @Nonnull Thread thread
    ) {
        return new LogImpl(timestamp, level, message, stackTrace, thread);
    }

    private static @Nonnull String failureReport(@Nonnull Exception failure) {
        return "Failed to write log message:"
            + System.lineSeparator()
            + ThrowKit.toString(failure);
    }

    /**
     * Appends a failure report while the caller holds the logger lock.
     *
     * @param appendable the target appender
     * @param failure    the original logging failure
     * @throws LoggingException if the failure report cannot be written
     */
    private static void appendFailureReport(@Nonnull Appendable appendable, @Nonnull Exception failure)
        throws LoggingException {
        try {
            appendable.append(failureReport(failure));
        } catch (Exception e) {
            LoggingException exception = new LoggingException(e);
            if (failure != e) {
                exception.addSuppressed(failure);
            }
            throw exception;
        }
    }

    @ThreadSafe
    private static final class SimpleLoggerImpl extends AbstractSimpleLogger {

        private final @Nonnull Appendable appendable;
        private final @Nonnull SimpleLocker locker = SimpleLocker.newMonitor();

        private SimpleLoggerImpl(
            @Nonnull SimpleLogger.Level level, @Nonnull @RetainedParam Appendable appendable
        ) {
            super(level);
            this.appendable = appendable;
        }

        @Override
        protected void log(@Nonnull SimpleLogger.Log log, @Nonnull Method method) throws LoggingException {
            final String line;
            try {
                line = formatLine(log, method);
            } catch (Exception e) {
                runLocked(() -> appendFailureReport(appendable, e));
                return;
            }
            runLocked(() -> {
                try {
                    appendable.append(line);
                } catch (Exception e) {
                    appendFailureReport(appendable, e);
                }
            });
        }

        private @Nonnull String formatLine(@Nonnull SimpleLogger.Log log, @Nonnull Method method) {
            StackTraceElement caller = getCallerTrace(method, log.stackTrace());
            StringBuilder line = new StringBuilder();
            line.append(DateKit.format(log.timestamp()))
                .append("[")
                .append(log.level().name())
                .append("]");
            line.append("@")
                .append(caller.getClassName())
                .append(".")
                .append(caller.getMethodName())
                .append("(")
                .append(caller.getLineNumber())
                .append(")");
            line.append("-")
                .append("[")
                .append(log.thread().getName())
                .append("]: ");
            for (Object o : log.message()) {
                line.append(o);
            }
            line.append(System.lineSeparator());
            return line.toString();
        }

        /**
         * Runs the given append action while holding the logger lock.
         *
         * @param action the append action
         * @throws LoggingException if the failure report cannot be written
         */
        private void runLocked(@Nonnull Runnable action) throws LoggingException {
            try {
                locker.run(action);
            } catch (LockerException e) {
                throw (LoggingException) e.getCause();
            }
        }

        private @Nonnull StackTraceElement getCallerTrace(
            @Nonnull Method method,
            @Nonnull StackTraceElement @Nonnull [] stackElements
        ) {
            StackTraceElement caller = TraceKit.findCallerFrame(method, stackElements);
            return Fj.nonnull(caller, SimpleLogger.EMPTY_FRAME);
        }
    }

    private static final class LogImpl implements SimpleLogger.Log {

        private final @Nonnull ZonedDateTime timestamp;
        private final @Nonnull SimpleLogger.Level level;
        private final Object @Nonnull [] message;
        private final @Nonnull StackTraceElement @Nonnull [] stackTrace;
        private final @Nonnull Thread thread;

        private LogImpl(
            @Nonnull ZonedDateTime timestamp,
            @Nonnull SimpleLogger.Level level,
            Object @Nonnull @RetainedParam [] message,
            @Nonnull StackTraceElement @Nonnull @RetainedParam [] stackTrace,
            @Nonnull Thread thread
        ) {
            this.timestamp = timestamp;
            this.level = level;
            this.message = message;
            this.stackTrace = stackTrace;
            this.thread = thread;
        }

        @Override
        public @Nonnull ZonedDateTime timestamp() {
            return timestamp;
        }

        @Override
        public @Nonnull SimpleLogger.Level level() {
            return level;
        }

        @Override
        public Object @Nonnull [] message() {
            return message;
        }

        @Override
        public @Nonnull StackTraceElement @Nonnull [] stackTrace() {
            return stackTrace;
        }

        @Override
        public @Nonnull Thread thread() {
            return thread;
        }
    }

    private SimpleLoggerBack() {
    }
}
