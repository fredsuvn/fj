package tests.core.base.thread;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.opentest4j.AssertionFailedError;
import space.sunqian.annotation.Nonnull;
import space.sunqian.fj.base.thread.TraceKit;

import java.lang.reflect.Method;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class TraceTest {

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

    private static final @Nonnull StackTraceElement MATCHING =
        frame(TraceKit.class.getName(), FIND_CALLER_FRAME.getName());
    private static final @Nonnull StackTraceElement CALLER = frame("other.Class", "method");
    private static final @Nonnull StackTraceElement SAME_CLASS_NAME =
        frame(TraceKit.class.getName(), "otherMethod");
    private static final @Nonnull StackTraceElement SAME_METHOD_NAME =
        frame("otherClass", FIND_CALLER_FRAME.getName());

    @ParameterizedTest
    @MethodSource("stackTraces")
    public void testCallerFrame(StackTraceElement[] stackTrace, StackTraceElement expected) {
        assertEquals(expected, TraceKit.findCallerFrame(FIND_CALLER_FRAME, stackTrace));
    }

    private static Stream<Arguments> stackTraces() {
        return Stream.of(
            // matching frame followed by its caller
            Arguments.of(
                new StackTraceElement[]{SAME_CLASS_NAME, SAME_METHOD_NAME, MATCHING, CALLER},
                CALLER
            ),
            // no matching frame
            Arguments.of(new StackTraceElement[]{SAME_CLASS_NAME, SAME_METHOD_NAME}, null),
            // matching frame without a caller
            Arguments.of(new StackTraceElement[]{MATCHING}, null),
            // empty stack trace
            Arguments.of(new StackTraceElement[0], null)
        );
    }

    private static @Nonnull StackTraceElement frame(@Nonnull String className, @Nonnull String methodName) {
        return new StackTraceElement(className, methodName, "Class.java", 1);
    }
}
