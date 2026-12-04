/**
 * Provides simple cache interfaces, with soft/weak reference implementation by default. Example usage:
 * <pre>{@code
 * SimpleCache soft = SimpleCache.ofSoft();
 * SimpleCache weak = SimpleCache.ofWeak();
 * }</pre>
 * And cache function:
 * <pre>{@code
 * CacheFunction.ofMap(new HashMap<>());
 * }</pre>
 * <p>
 * Cache interfaces:
 * <ul>
 *     <li>{@link SimpleCache}</li>
 *     <li>{@link CacheFunction}</li>
 * </ul>
 */
package space.sunqian.fj.cache;

