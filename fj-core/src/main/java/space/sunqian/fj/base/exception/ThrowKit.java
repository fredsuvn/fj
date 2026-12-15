package space.sunqian.fj.base.exception;

import space.sunqian.annotation.Nonnull;

import java.io.PrintWriter;
import java.io.StringWriter;

/**
 * Utilities for {@link Throwable}.
 *
 * @author sunqian
 */
public final class ThrowKit {

    /**
     * Returns the stack trace of the given throwable as a string, in the same format as
     * {@link Throwable#printStackTrace()}.
     *
     * @param throwable the given throwable
     * @return the stack trace of the given throwable as a string
     */
    public static @Nonnull String toString(@Nonnull Throwable throwable) {
        StringWriter sw = new StringWriter();
        PrintWriter pw = new PrintWriter(sw);
        throwable.printStackTrace(pw);
        pw.flush();
        return sw.toString();
    }

    private ThrowKit() {
    }
}
