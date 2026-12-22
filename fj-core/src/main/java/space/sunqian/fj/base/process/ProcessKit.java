package space.sunqian.fj.base.process;

import space.sunqian.annotation.Nonnull;
import space.sunqian.fj.Fj;
import space.sunqian.fj.io.IORuntimeException;

/**
 * Utilities for processes.
 *
 * @author sunqian
 */
public final class ProcessKit {

    /**
     * Starts a new process with the specified command string.
     * <p>
     * The command string is split into tokens on whitespace, and the tokens are passed as the command and its
     * arguments. This tokenization neither recognizes quotation marks as delimiters nor interprets escape characters.
     * To pass an argument containing whitespace or quotes, use {@link #start(String...)} with the executable and each
     * argument as separate elements rather than this overload.
     *
     * @param command the command string, with arguments separated by whitespace; must not be empty
     * @return the started process
     * @throws IORuntimeException if an error occurs while starting the process
     * @see #start(String...)
     */
    public static @Nonnull Process start(@Nonnull String command) throws IORuntimeException {
        return Fj.uncheck(() -> Runtime.getRuntime().exec(command), IORuntimeException::new);
    }

    /**
     * Starts a new process with the specified command and arguments.
     * <p>
     * The first element is the executable and each remaining element is passed as one argument without further
     * tokenization or quote processing.
     *
     * @param command the executable followed by its arguments; must not be empty
     * @return the started process
     * @throws IORuntimeException if an error occurs while starting the process
     */
    public static @Nonnull Process start(@Nonnull String @Nonnull ... command) throws IORuntimeException {
        return Fj.uncheck(() -> Runtime.getRuntime().exec(command), IORuntimeException::new);
    }

    private ProcessKit() {
    }
}
