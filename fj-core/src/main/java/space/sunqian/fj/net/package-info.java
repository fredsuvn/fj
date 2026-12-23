/**
 * Provides utilities and interfaces for network communication, including HTTP client, TCP client and server, and UDP
 * sender and server.
 * <p>
 * The package contains:
 * <ul>
 *     <li>network utilities: {@link NetKit};</li>
 *     <li>client and server abstractions: {@link NetClient}, {@link NetServer};</li>
 *     <li>selector support: {@link NetSelector}, {@link AbstractSelectorChannelContext}, {@link SelectorLoop};</li>
 *     <li>runtime support: {@link NetException}.</li>
 * </ul>
 *
 * <h2>Clients and servers</h2>
 * <p>
 * {@link NetClient} and {@link NetServer} are base abstractions shared by protocols. Protocol-specific interfaces and
 * builders are in the subpackages:
 * <ul>
 *     <li>{@link space.sunqian.fj.net.http}</li>
 *     <li>{@link space.sunqian.fj.net.tcp}</li>
 *     <li>{@link space.sunqian.fj.net.udp}</li>
 * </ul>
 *
 * <h2>Selectors and channel contexts</h2>
 * <p>
 * {@link NetSelector} wraps a JDK {@link Selector} to protect against known empty-poll issues.
 * {@link AbstractSelectorChannelContext} queues outbound writes and registers write interest on a {@link NetSelector};
 * ordinary non-selector channel contexts belong to the IO communication package.
 *
 * <pre>{@code
 * NetSelector selector = NetSelector.open();
 * SelectableChannel channel = ...;
 * selector.cancel(channel);
 * selector.close();
 * }</pre>
 *
 * @author sunqian
 */
package space.sunqian.fj.net;

import java.nio.channels.Selector;
