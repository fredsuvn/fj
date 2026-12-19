/**
 * Utilities and types for threads, such as sleeping, gates and thread variables.
 * <p>
 * Types:
 * <ul>
 *     <li>{@link ThreadKit}: sleeping helpers;</li>
 *     <li>{@link TraceKit}: stack trace helpers;</li>
 *     <li>{@link ThreadGate}: a gate that blocks threads until opened;</li>
 *     <li>{@link ThreadVal}: a read-only value bound to each thread separately;</li>
 *     <li>{@link ThreadVar}: a mutable variable bound to each thread separately.</li>
 * </ul>
 *
 * <h2>Thread-local values</h2>
 * <p>
 * {@link ThreadVal} and {@link ThreadVar} bind a value to each thread; the value of the {@link ThreadVar} can
 * be replaced or removed for the current thread:
 *
 * <pre>{@code
 * ThreadVar<StringBuilder> builders = ThreadVar.of(StringBuilder::new);
 * builders.get().append("text");
 * }</pre>
 *
 * <h2>Gates</h2>
 * <p>
 * {@link ThreadGate} blocks waiting threads until another thread opens it:
 *
 * <pre>{@code
 * ThreadGate gate = ThreadGate.of();
 * gate.open();
 * gate.await();
 * }</pre>
 *
 * @author sunqian
 */
package space.sunqian.fj.base.thread;
