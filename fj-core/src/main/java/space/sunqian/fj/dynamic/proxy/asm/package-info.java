/**
 * Provides proxy maker implementations by ASM, using codes similar to the following:
 * <pre>{@code
 * ProxySpec spec = ProxyMaker.byAsm().make(cls, interfaces, handler);
 * ProxyClass ac = spec.newInstance(target);
 * }</pre>
 * Core implementations:
 * <ul>
 *     <li>{@link AsmProxyMaker}</li>
 * </ul>
 */
package space.sunqian.fj.dynamic.proxy.asm;

