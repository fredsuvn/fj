package space.sunqian.fj.net;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Unmodifiable;

import java.util.List;

/**
 * This interface represents a network server.
 *
 * @param <A> the type of the address in the current network
 * @author sunqian
 */
public interface NetServer<A> {

    /**
     * Blocks the current thread until all threads of this server terminate. If the current thread is interrupted while
     * waiting, the interruption is reported through a {@link NetException} whose cause is the
     * {@link InterruptedException}.
     *
     * @throws NetException if any error occurs
     */
    void await() throws NetException;

    /**
     * Closes this server. This method interrupts all threads of the server and waits for them to terminate. If invoked
     * from one of the server's own threads, it does not wait for the invoking thread itself.
     *
     * @throws NetException if any error occurs
     */
    void close() throws NetException;

    /**
     * Returns the address this server is bound to.
     * <p>
     * If the server is closed, it still returns the address at which the server was alive.
     *
     * @return the address this server is bound to
     */
    @Nonnull
    A localAddress();

    /**
     * Returns all current workers of this server as an unmodifiable list. Protocols that do not use worker threads
     * return an empty list.
     *
     * @return all current workers of this server
     */
    @Nonnull
    @Unmodifiable
    List<@Nonnull Worker> workers();

    /**
     * Returns whether this server is closed.
     *
     * @return whether this server is closed
     */
    boolean isClosed();

    /**
     * Represents the worker of the server. A worker is typically responsible for handling connections with a dedicated
     * thread.
     *
     * @author sunqian
     */
    interface Worker {

        /**
         * Returns the number of connections this worker handles.
         *
         * @return the number of connections this worker handles
         */
        int connectionNumber();

        /**
         * Returns the thread this worker runs on.
         *
         * @return the thread this worker runs on
         */
        @Nonnull
        Thread thread();
    }
}
