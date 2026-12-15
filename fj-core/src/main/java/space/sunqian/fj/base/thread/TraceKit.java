package space.sunqian.fj.base.thread;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;

import java.lang.reflect.Method;

/**
 * Utilities for thread stack traces.
 *
 * @author sunqian
 */
public final class TraceKit {

    /**
     * Returns the frame that calls the given method in the given stack trace.
     * <p>
     * The first frame matching the declaring class and the name of the given method is located, and the frame after it
     * is returned.
     *
     * @param method     the given method
     * @param stackTrace the given stack trace
     * @return the frame after the given method, or {@code null} if the method is not in the trace or has no caller
     */
    public static @Nullable StackTraceElement findCallerFrame(
        @Nonnull Method method, @Nonnull StackTraceElement @Nonnull [] stackTrace
    ) {
        String className = method.getDeclaringClass().getName();
        String methodName = method.getName();
        for (int i = 0; i + 1 < stackTrace.length; i++) {
            StackTraceElement element = stackTrace[i];
            if (className.equals(element.getClassName()) && methodName.equals(element.getMethodName())) {
                return stackTrace[i + 1];
            }
        }
        return null;
    }

    private TraceKit() {
    }
}
