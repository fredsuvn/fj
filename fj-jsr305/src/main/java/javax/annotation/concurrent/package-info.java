/**
 * Concurrency annotations: they document the thread-safety policy of a type and do not enforce it.
 * <p>
 * Types:
 * <ul>
 *     <li>{@link Immutable}: every instance is immutable and may be shared without synchronization;</li>
 *     <li>{@link ThreadSafe}: concurrent calls need no synchronization by the caller;</li>
 *     <li>{@link NotThreadSafe}: concurrent calls need synchronization by the caller.</li>
 * </ul>
 * <p>
 * The annotations are documentation only, not runtime enforcement, such as:
 *
 * <pre>{@code
 * @ThreadSafe
 * public final class Counter {
 *
 *     private final AtomicInteger value = new AtomicInteger();
 * }
 * }</pre>
 *
 * @author sunqian
 */
package javax.annotation.concurrent;
