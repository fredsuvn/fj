package space.sunqian.fj.net;

import space.sunqian.annotation.Nonnull;

import java.nio.channels.SelectableChannel;
import java.nio.channels.SelectionKey;
import java.nio.channels.Selector;
import java.util.Set;

/**
 * A wrapper for {@link Selector} that provides protection against known {@link Selector} bugs, such as the epoll empty
 * poll bug on Linux systems.
 * <p>
 * The epoll empty poll bug is a known issue where {@link Selector#select()} may continuously return 0 without blocking,
 * causing high CPU usage. This interface provides a safe abstraction that automatically detects and mitigates such
 * issues by rebuilding the {@link Selector} when necessary.
 * <p>
 * Implementations of this interface should handle:
 * <ul>
 *   <li>Detection of empty poll cycles</li>
 *   <li>Automatic {@link Selector} rebuilding when thresholds are exceeded</li>
 *   <li>Migration of registered channels to the new {@link Selector}</li>
 * </ul>
 * <p>
 * Note this interface does not guarantee thread safety because the underlying {@link Selector} may be replaced
 * internally. Callers must ensure that all operations on this interface are synchronized.
 *
 * @author sunqian
 * @see Selector
 */
public interface NetSelector {

    /**
     * The default empty select threshold.
     */
    int DEFAULT_EMPTY_SELECT_THRESHOLD = 512;

    /**
     * Opens and returns a new {@link NetSelector} instance with the default empty select threshold.
     *
     * @return a new {@link NetSelector} instance
     * @throws NetException if an I/O error occurs
     */
    static @Nonnull NetSelector open() throws NetException {
        return open(DEFAULT_EMPTY_SELECT_THRESHOLD);
    }

    /**
     * Opens and returns a new {@link NetSelector} instance with the specified empty select threshold.
     *
     * @param emptySelectThreshold the empty select threshold to use, must be positive
     * @return a new {@link NetSelector} instance with the specified empty select threshold
     * @throws NetException if the threshold is not positive or an I/O error occurs
     */
    static @Nonnull NetSelector open(int emptySelectThreshold) throws NetException {
        if (emptySelectThreshold <= 0) {
            throw new NetException(
                NetException.Reason.INVALID_ARGUMENT,
                "Empty select threshold must be positive: " + emptySelectThreshold
            );
        }
        return new NetSelectorImpl(emptySelectThreshold);
    }

    /**
     * Returns the underlying {@link Selector} instance for advanced low-level operations. This method always returns a
     * valid {@link Selector} that is safe to use for channel registration and selection operations.
     * <p>
     * The returned {@link Selector} may be replaced internally if the implementation detects issues such as the epoll
     * empty poll bug, including during {@link #select(long)} or an explicit {@link #rebuildSelector()}. A reference
     * obtained before a replacement becomes stale and must not be reused. Callers must not retain the returned selector
     * across operations; call this method again whenever the current selector is needed.
     *
     * @return the underlying {@link Selector} instance, never {@code null}
     */
    @Nonnull
    Selector selector();

    /**
     * Performs a selection operation that may block for up to the specified timeout using the underlying
     * {@link Selector}, and rebuilds the selector when the configured threshold of empty selections is reached.
     *
     * @param timeout the timeout in milliseconds; if positive, block for up to timeout milliseconds, more or less,
     *                while waiting for a channel to become ready; if zero, block indefinitely; must not be negative
     * @return the number of keys, possibly zero, whose ready-operation sets were updated
     * @throws NetException if the timeout is negative (with reason {@link NetException.Reason#INVALID_TIMEOUT}) or an
     *                      I/O error occurs
     */
    int select(long timeout) throws NetException;

    /**
     * Returns this selector's selected-key set. This method is equivalent to calling {@link Selector#selectedKeys()} on
     * the underlying {@link Selector}.
     *
     * @return the selected-key set, never {@code null}
     * @throws NetException if an I/O error occurs
     */
    @Nonnull
    Set<@Nonnull SelectionKey> selectedKeys() throws NetException;

    /**
     * Returns this selector's key set. This method is equivalent to calling {@link Selector#keys()} on the underlying
     * {@link Selector}.
     *
     * @return the key set, never {@code null}
     * @throws NetException if an I/O error occurs
     */
    @Nonnull
    Set<@Nonnull SelectionKey> keys() throws NetException;

    /**
     * Wakes up the selector if it is currently blocked in a selection operation. This method is equivalent to calling
     * {@link Selector#wakeup()} on the underlying {@link Selector}.
     */
    void wakeup();

    /**
     * Closes the selector and releases any resources associated with it. This method is equivalent to calling
     * {@link Selector#close()} on the underlying {@link Selector}.
     *
     * @throws NetException if an I/O error occurs
     */
    void close() throws NetException;

    /**
     * Cancels the selection key for the specified channel. This method is equivalent to calling
     * {@link SelectionKey#cancel()} on the underlying {@link SelectionKey}.
     *
     * @param channel the channel to cancel
     * @throws NetException if an I/O error occurs
     */
    void cancel(@Nonnull SelectableChannel channel) throws NetException;

    /**
     * Rebuilds the underlying {@link Selector} instance by creating a new {@link Selector} instance and migrating all
     * registered channels to it.
     * <p>
     * This method should be invoked automatically by the implementation when the empty select thresholds are exceeded.
     * Any {@link Selector} reference obtained from {@link #selector()} before this call becomes stale; call
     * {@link #selector()} again to obtain the replacement.
     *
     * @throws NetException if an I/O error occurs
     */
    void rebuildSelector() throws NetException;
}