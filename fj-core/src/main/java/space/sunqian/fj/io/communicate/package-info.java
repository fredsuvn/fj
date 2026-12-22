/**
 * Provides interfaces for IO communication, typically for network or IPC (Inter-Process Communication).
 * <p>
 * Interfaces:
 * <ul>
 *     <li>{@link ChannelHandler}</li>
 *     <li>{@link ChannelContext}</li>
 *     <li>{@link ChannelReader}</li>
 *     <li>{@link ChannelWriter}</li>
 * </ul>
 * Classes:
 * <ul>
 *     <li>{@link AbstractChannelContext}</li>
 * </ul>
 * <p>
 * {@link AbstractChannelContext} writes directly to the underlying channel and does not use a selector. Selector-driven
 * non-blocking implementations belong to the network layer.
 *
 * <h2>Handling channel events</h2>
 * <p>
 * An instance of {@link ChannelHandler} receives channel events with the corresponding {@link ChannelContext}, which
 * exposes the underlying channel and stores an attachment:
 *
 * <pre>{@code
 * import java.nio.channels.ByteChannel;
 *
 * void sendGreeting(ChannelContext<ByteChannel> context) {
 *     context.attach("greeting");
 *     context.writeString("hello");
 *     String response = context.availableString();
 * }
 * }</pre>
 *
 * @author sunqian
 */
package space.sunqian.fj.io.communicate;

