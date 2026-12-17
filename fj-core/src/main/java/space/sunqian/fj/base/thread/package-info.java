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
 * @author sunqian
 */
package space.sunqian.fj.base.thread;
