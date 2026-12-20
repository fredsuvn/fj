package space.sunqian.fj.base.logging;

import space.sunqian.annotation.CachedResult;
import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.RetainedParam;
import space.sunqian.annotation.ThreadSafe;
import space.sunqian.fj.Fj;
import space.sunqian.fj.base.date.DateKit;

import java.time.ZonedDateTime;

/**
 * A simplified logger interface that writes messages whose level is the same as or higher than the logger's level.
 * <p>
 * The message parts are appended in order without separators after converting each part with
 * {@link String#valueOf(Object)}; line breaks in the parts are not escaped. The default implementation writes the
 * timestamp formatted by {@link DateKit}, the level, the caller frame, the thread name, and the message, followed by
 * the platform line separator.
 * <p>
 * Loggers are thread-safe. If formatting or appending a message fails, a failure report is appended to the same
 * appender. If that report cannot be appended either, the log call throws {@link LoggingException}.
 *
 * @author sunqian
 */
@ThreadSafe
public interface SimpleLogger {

    /**
     * The frame used when the caller of a log method cannot be determined.
     */
    @Nonnull
    StackTraceElement EMPTY_FRAME = new StackTraceElement(
        Fj.NULL_STRING,
        Fj.NULL_STRING,
        null,
        -1
    );

    /**
     * Returns the shared system default logger, with level of {@link Level#INFO} and appender of {@link System#out}.
     *
     * @return the shared system default logger, with level of {@link Level#INFO} and appender of {@link System#out}
     */
    @CachedResult
    static @Nonnull SimpleLogger system() {
        return SimpleLoggerBack.system();
    }

    /**
     * Returns a new logger with the given log level and appender.
     *
     * @param level      the given log level
     * @param appendable the given appender
     * @return a new logger with the given log level and appender
     */
    static @Nonnull SimpleLogger newLogger(
        @Nonnull SimpleLogger.Level level, @Nonnull @RetainedParam Appendable appendable
    ) {
        return SimpleLoggerBack.newLogger(level, appendable);
    }

    /**
     * Creates a new {@link Log} instance with the given parameters.
     *
     * @param timestamp  the timestamp of the log message
     * @param level      the level of the log message
     * @param message    the message of the log message
     * @param stackTrace the stack trace of the log message
     * @param thread     the thread where the log message is logged
     * @return a new {@link Log} instance with the given parameters
     */
    static @Nonnull SimpleLogger.Log newLog(
        @Nonnull ZonedDateTime timestamp,
        @Nonnull SimpleLogger.Level level,
        Object @Nonnull @RetainedParam [] message,
        @Nonnull StackTraceElement @Nonnull @RetainedParam [] stackTrace,
        @Nonnull Thread thread
    ) {
        return SimpleLoggerBack.newLog(timestamp, level, message, stackTrace, thread);
    }

    /**
     * Logs the given message with {@link Level#FATAL} level. The message parts are converted with
     * {@link String#valueOf(Object)} and appended in order without separators; line breaks in the parts are not
     * escaped. The platform line separator is appended after the message.
     *
     * @param message the given message
     * @throws LoggingException if the failure report cannot be written
     */
    void fatal(Object @Nonnull ... message) throws LoggingException;

    /**
     * Logs the given message with {@link Level#ERROR} level. The message parts are converted with
     * {@link String#valueOf(Object)} and appended in order without separators; line breaks in the parts are not
     * escaped. The platform line separator is appended after the message.
     *
     * @param message the given message
     * @throws LoggingException if the failure report cannot be written
     */
    void error(Object @Nonnull ... message) throws LoggingException;

    /**
     * Logs the given message with {@link Level#WARN} level. The message parts are converted with
     * {@link String#valueOf(Object)} and appended in order without separators; line breaks in the parts are not
     * escaped. The platform line separator is appended after the message.
     *
     * @param message the given message
     * @throws LoggingException if the failure report cannot be written
     */
    void warn(Object @Nonnull ... message) throws LoggingException;

    /**
     * Logs the given message with {@link Level#INFO} level. The message parts are converted with
     * {@link String#valueOf(Object)} and appended in order without separators; line breaks in the parts are not
     * escaped. The platform line separator is appended after the message.
     *
     * @param message the given message
     * @throws LoggingException if the failure report cannot be written
     */
    void info(Object @Nonnull ... message) throws LoggingException;

    /**
     * Logs the given message with {@link Level#DEBUG} level. The message parts are converted with
     * {@link String#valueOf(Object)} and appended in order without separators; line breaks in the parts are not
     * escaped. The platform line separator is appended after the message.
     *
     * @param message the given message
     * @throws LoggingException if the failure report cannot be written
     */
    void debug(Object @Nonnull ... message) throws LoggingException;

    /**
     * Logs the given message with {@link Level#TRACE} level. The message parts are converted with
     * {@link String#valueOf(Object)} and appended in order without separators; line breaks in the parts are not
     * escaped. The platform line separator is appended after the message.
     *
     * @param message the given message
     * @throws LoggingException if the failure report cannot be written
     */
    void trace(Object @Nonnull ... message) throws LoggingException;

    /**
     * Returns the level of this logger.
     *
     * @return the level of this logger
     */
    @Nonnull
    Level level();

    /**
     * Returns whether a message with the given level would be logged by this logger.
     *
     * @param level the given level
     * @return {@code true} if a message with the given level would be logged, or {@code false} otherwise
     */
    boolean isEnabled(@Nonnull Level level);

    /**
     * Returns whether messages with {@link Level#FATAL} level would be logged.
     *
     * @return {@code true} if messages with {@link Level#FATAL} level would be logged, or {@code false} otherwise
     */
    default boolean isFatalEnabled() {
        return isEnabled(Level.FATAL);
    }

    /**
     * Returns whether messages with {@link Level#ERROR} level would be logged.
     *
     * @return {@code true} if messages with {@link Level#ERROR} level would be logged, or {@code false} otherwise
     */
    default boolean isErrorEnabled() {
        return isEnabled(Level.ERROR);
    }

    /**
     * Returns whether messages with {@link Level#WARN} level would be logged.
     *
     * @return {@code true} if messages with {@link Level#WARN} level would be logged, or {@code false} otherwise
     */
    default boolean isWarnEnabled() {
        return isEnabled(Level.WARN);
    }

    /**
     * Returns whether messages with {@link Level#INFO} level would be logged.
     *
     * @return {@code true} if messages with {@link Level#INFO} level would be logged, or {@code false} otherwise
     */
    default boolean isInfoEnabled() {
        return isEnabled(Level.INFO);
    }

    /**
     * Returns whether messages with {@link Level#DEBUG} level would be logged.
     *
     * @return {@code true} if messages with {@link Level#DEBUG} level would be logged, or {@code false} otherwise
     */
    default boolean isDebugEnabled() {
        return isEnabled(Level.DEBUG);
    }

    /**
     * Returns whether messages with {@link Level#TRACE} level would be logged.
     *
     * @return {@code true} if messages with {@link Level#TRACE} level would be logged, or {@code false} otherwise
     */
    default boolean isTraceEnabled() {
        return isEnabled(Level.TRACE);
    }

    /**
     * Represents the log content of the {@link SimpleLogger} interface, to provide the necessary information for
     * logging.
     *
     * @author sunqian
     */
    interface Log {

        /**
         * Returns the timestamp of this log message.
         *
         * @return the timestamp of this log message
         */
        @Nonnull
        ZonedDateTime timestamp();

        /**
         * Returns the level of this log message.
         *
         * @return the level of this log message
         */
        @Nonnull
        SimpleLogger.Level level();

        /**
         * Returns the message of this log message.
         *
         * @return the message of this log message
         */
        Object @Nonnull [] message();

        /**
         * Returns the stack trace of this log message.
         *
         * @return the stack trace of this log message
         */
        @Nonnull
        StackTraceElement @Nonnull [] stackTrace();

        /**
         * Returns the thread where this log message is logged.
         *
         * @return the thread where this log message is logged
         */
        @Nonnull
        Thread thread();
    }

    /**
     * Level of {@link SimpleLogger}, including: {@link #FATAL}, {@link #ERROR}, {@link #WARN}, {@link #INFO},
     * {@link #DEBUG}, and {@link #TRACE}, from highest to lowest level.
     *
     * @author sunqian
     */
    enum Level {

        /**
         * The level for fatal error, it is the highest level.
         */
        FATAL(5),

        /**
         * The error level.
         */
        ERROR(4),

        /**
         * The level for warning.
         */
        WARN(3),

        /**
         * The info level.
         */
        INFO(2),

        /**
         * The level for debug.
         */
        DEBUG(1),

        /**
         * The level for tracing, it is the lowest level.
         */
        TRACE(0),
        ;

        private final int value;

        Level(int value) {
            this.value = value;
        }

        /**
         * Returns the value of this level. The more severe, the higher the value (e.g. {@link #FATAL} has the highest
         * value 5, while {@link #TRACE} has the lowest value 0).
         *
         * @return the value of this level
         */
        int value() {
            return value;
        }
    }
}
