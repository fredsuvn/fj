package space.sunqian.fj.base.logging;

import space.sunqian.annotation.Nonnull;
import space.sunqian.fj.base.date.DateKit;
import space.sunqian.fj.base.thread.TraceKit;

import java.lang.reflect.Method;

final class SimpleLoggerImpl extends AbstractSimpleLogger {

    static @Nonnull SimpleLogger SYSTEM = new SimpleLoggerImpl(SimpleLogger.Level.INFO, System.out);

    private final @Nonnull Appendable appendable;

    SimpleLoggerImpl(@Nonnull Level level, @Nonnull Appendable appendable) {
        super(level);
        this.appendable = appendable;
    }

    @Override
    protected void log(@Nonnull SimpleLogger.Log log, @Nonnull Method method) {
        try {
            StackTraceElement caller = getCallerTrace(method, log.stackTrace());
            appendable.append(DateKit.format(log.timestamp()))
                .append("[")
                .append(log.level().name())
                .append("]");
            appendable.append("@")
                .append(caller.getClassName())
                .append(".")
                .append(caller.getMethodName())
                .append("(")
                .append(String.valueOf(caller.getLineNumber()))
                .append(")");
            appendable.append("-")
                .append("[")
                .append(log.thread().getName())
                .append("]: ");
            for (Object o : log.message()) {
                appendable.append(String.valueOf(o));
            }
            appendable.append(System.lineSeparator());
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    private @Nonnull StackTraceElement getCallerTrace(
        @Nonnull Method method,
        @Nonnull StackTraceElement[] stackElements
    ) {
        StackTraceElement caller = TraceKit.findCallerFrame(method, stackElements);
        return caller == null ? SimpleLogger.EMPTY_FRAME : caller;
    }
}
