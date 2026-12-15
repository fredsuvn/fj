/**
 * Provides makers to rapidly create proxy class with minimal effort, using codes similar to the following:
 * <pre>{@code
 * ProxySpec spec = ProxyMaker.byAsm().make(cls, interfaces, handler);
 * ProxyClass ac = spec.newInstance(target);
 * }</pre>
 * <p>
 * Utilities:
 * <ul>
 *     <li>{@link ProxyKit}</li>
 * </ul>
 * Core interfaces:
 * <ul>
 *     <li>{@link ProxyMaker}</li>
 *     <li>{@link ProxySpec}</li>
 *     <li>{@link ProxyHandler}</li>
 *     <li>{@link ProxyInvoker}</li>
 *     <li>{@link ProxyException}</li>
 * </ul>
 */
package space.sunqian.fj.dynamic.proxy;
