package space.sunqian.fj.base.function;

/**
 * An interface similar to {@link Runnable} that may throw a checked exception.
 *
 * @author sunqian
 */
@FunctionalInterface
public interface CheckedRunnable {

    /**
     * Runs this action, or throws an exception if unable to do so.
     *
     * @throws Exception if unable to run
     */
    void run() throws Exception;
}
