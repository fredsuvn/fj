package tests.core.base.thread;

import org.junit.jupiter.api.Test;
import org.opentest4j.AssertionFailedError;
import space.sunqian.annotation.Nonnull;
import space.sunqian.fj.base.thread.TraceKit;

import java.lang.reflect.Method;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

public class TraceKitTest {

    private static final @Nonnull Method FIND_CALLER_FRAME;

    static {
        try {
            FIND_CALLER_FRAME = TraceKit.class.getDeclaredMethod(
                "findCallerFrame",
                Method.class,
                StackTraceElement[].class
            );
        } catch (NoSuchMethodException e) {
            throw new AssertionFailedError(e.getMessage(), e);
        }
    }

    @Test
    public void testCallerFrame() {
        StackTraceElement matching = frame(TraceKit.class.getName(), FIND_CALLER_FRAME.getName());
        StackTraceElement caller = frame("other.Class", "method");
        StackTraceElement sameClassName = frame(TraceKit.class.getName(), "otherMethod");
        StackTraceElement sameMethodName = frame("otherClass", FIND_CALLER_FRAME.getName());
        {
            // matching frame followed by its caller
            assertEquals(
                caller,
                TraceKit.findCallerFrame(
                    FIND_CALLER_FRAME,
                    new StackTraceElement[]{sameClassName, sameMethodName, matching, caller}
                )
            );
        }
        {
            // no matching frame
            assertNull(TraceKit.findCallerFrame(
                FIND_CALLER_FRAME,
                new StackTraceElement[]{sameClassName, sameMethodName}
            ));
        }
        {
            // matching frame without a caller
            assertNull(TraceKit.findCallerFrame(FIND_CALLER_FRAME, new StackTraceElement[]{matching}));
        }
        {
            // empty stack trace
            assertNull(TraceKit.findCallerFrame(FIND_CALLER_FRAME, new StackTraceElement[0]));
        }
    }

    private static @Nonnull StackTraceElement frame(@Nonnull String className, @Nonnull String methodName) {
        return new StackTraceElement(className, methodName, "Class.java", 1);
    }
}
