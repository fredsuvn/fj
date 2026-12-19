/**
 * Process utilities, such as starting an operating-system process with {@link ProcessKit} and simulating a process
 * with {@link VirtualProcess}.
 * <p>
 * Types:
 * <ul>
 *     <li>{@link ProcessKit}: starts new processes;</li>
 *     <li>{@link VirtualProcess}: a controllable process implementation for simulation.</li>
 * </ul>
 * <pre>{@code
 * VirtualProcess process = new VirtualProcess().setState(1);
 * int exitValue = process.exitValue();
 * }</pre>
 *
 * @author sunqian
 */
package space.sunqian.fj.base.process;
