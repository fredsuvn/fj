package space.sunqian.fj.base.logging;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.ThreadSafe;
import space.sunqian.fj.Fj;
import space.sunqian.fj.base.exception.UnreachableCodeException;

import java.lang.reflect.Method;
import java.time.ZonedDateTime;

/**
 * Skeletal implementation of {@link SimpleLogger}. It filters messages by level, creates a new {@link Log} for each
 * accepted message, and passes the log with the invoked log method to {@link #log(Log, Method)}. Subclasses only need
 * to implement {@link #log(Log, Method)} in a thread-safe way.
 *
 * @author sunqian
 */
@ThreadSafe
public abstract class AbstractSimpleLogger implements SimpleLogger {

    private static final @Nonnull Method FATAL_METHOD = Fj.uncheck(
        () -> AbstractSimpleLogger.class.getMethod("fatal", Object[].class),
        UnreachableCodeException::new);
    private static final @Nonnull Method ERROR_METHOD = Fj.uncheck(
        () -> AbstractSimpleLogger.class.getMethod("error", Object[].class),
        UnreachableCodeException::new);
    private static final @Nonnull Method WARN_METHOD = Fj.uncheck(
        () -> AbstractSimpleLogger.class.getMethod("warn", Object[].class),
        UnreachableCodeException::new);
    private static final @Nonnull Method INFO_METHOD = Fj.uncheck(
        () -> AbstractSimpleLogger.class.getMethod("info", Object[].class),
        UnreachableCodeException::new);
    private static final @Nonnull Method DEBUG_METHOD = Fj.uncheck(
        () -> AbstractSimpleLogger.class.getMethod("debug", Object[].class),
        UnreachableCodeException::new);
    private static final @Nonnull Method TRACE_METHOD = Fj.uncheck(
        () -> AbstractSimpleLogger.class.getMethod("trace", Object[].class),
        UnreachableCodeException::new);

    private final @Nonnull Level level;

    /**
     * Constructs a logger with the given level. Messages with a lower level than the given level are discarded. The
     * level can be read by {@link #level()}.
     *
     * @param level the level of this logger
     */
    protected AbstractSimpleLogger(@Nonnull Level level) {
        this.level = level;
    }

    @Override
    public void fatal(Object @Nonnull ... message) throws LoggingException {
        log(Level.FATAL, FATAL_METHOD, message);
    }

    @Override
    public void error(Object @Nonnull ... message) throws LoggingException {
        log(Level.ERROR, ERROR_METHOD, message);
    }

    @Override
    public void warn(Object @Nonnull ... message) throws LoggingException {
        log(Level.WARN, WARN_METHOD, message);
    }

    @Override
    public void info(Object @Nonnull ... message) throws LoggingException {
        log(Level.INFO, INFO_METHOD, message);
    }

    @Override
    public void debug(Object @Nonnull ... message) throws LoggingException {
        log(Level.DEBUG, DEBUG_METHOD, message);
    }

    @Override
    public void trace(Object @Nonnull ... message) throws LoggingException {
        log(Level.TRACE, TRACE_METHOD, message);
    }

    @Override
    public @Nonnull Level level() {
        return level;
    }

    @Override
    public boolean isEnabled(@Nonnull Level level) {
        return level.value() >= this.level.value();
    }

    private void log(@Nonnull Level level, @Nonnull Method method, Object @Nonnull ... message)
        throws LoggingException {
        if (!isEnabled(level)) {
            return;
        }
        ZonedDateTime now = ZonedDateTime.now();
        Thread currentThread = Thread.currentThread();
        StackTraceElement[] stackElements = currentThread.getStackTrace();
        SimpleLogger.Log log = SimpleLogger.newLog(now, level, message, stackElements, currentThread);
        log(log, method);
    }

    /**
     * Logs the given message with the given log method. This method is called only when the level of the given log is
     * the same as or higher than the level of this logger.
     *
     * @param log    the log message
     * @param method the method of this class that was called to log the message, one of
     *               {@link SimpleLogger#fatal(Object...)}, {@link SimpleLogger#error(Object...)},
     *               {@link SimpleLogger#warn(Object...)}, {@link SimpleLogger#info(Object...)},
     *               {@link SimpleLogger#debug(Object...)}, and {@link SimpleLogger#trace(Object...)}
     * @throws LoggingException if the failure report cannot be written
     */
    protected abstract void log(@Nonnull SimpleLogger.Log log, @Nonnull Method method) throws LoggingException;
}
