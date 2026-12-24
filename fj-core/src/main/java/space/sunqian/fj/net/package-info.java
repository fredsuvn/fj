/**
 * Provides core abstractions and utilities for network communication.
 * <p>
 * {@link NetClient} and {@link NetServer} define the common client and server contracts, while {@link NetKit}
 * provides local broadcast address helpers and {@link NetException} reports failures with a
 * {@link NetException.Reason}. Protocol implementations live in the subpackages:
 * <ul>
 *     <li>{@link space.sunqian.fj.net.http}: HTTP requests, responses and callers;</li>
 *     <li>{@link space.sunqian.fj.net.tcp}: TCP servers, clients, handlers and contexts;</li>
 *     <li>{@link space.sunqian.fj.net.udp}: UDP servers, senders and handlers.</li>
 * </ul>
 *
 * <h2>Selectors and channel contexts</h2>
 * <p>
 * {@link NetSelector} wraps a JDK {@link Selector} and rebuilds it when empty selections reach a configured threshold,
 * protecting callers from the epoll empty poll issue. {@link AbstractSelectorChannelContext} queues outbound writes and
 * registers write interest on a {@link NetSelector}; ordinary non-selector channel contexts belong to the IO
 * communication package. {@link SelectorLoop} is the internal helper that dispatches selected keys.
 * <pre>{@code
 * NetSelector selector = NetSelector.open();
 * try {
 *     selector.select(1000);
 *     for (SelectionKey key : selector.selectedKeys()) {
 *         // handle the ready channel
 *     }
 * } finally {
 *     selector.close();
 * }
 * }</pre>
 *
 * @author sunqian
 */
package space.sunqian.fj.net;

import java.nio.channels.Selector;
