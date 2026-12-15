/**
 * Provides proxy maker implementations by JDK, using codes similar to the following:
 * <pre>{@code
 * ProxySpec spec = ProxyMaker.byJdk().make(cls, interfaces, handler);
 * ProxyClass ac = spec.newInstance(target);
 * }</pre>
 * Core implementations:
 * <ul>
 *     <li>{@link JdkProxyMaker}</li>
 * </ul>
 */
package space.sunqian.fj.dynamic.proxy.jdk;