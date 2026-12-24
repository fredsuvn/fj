/**
 * Provides a simple object pool that manages active and idle objects.
 * <p>
 * {@link SimplePool} is built with {@link SimplePool#newBuilder()}. A supplier creates objects, a validator decides
 * whether an idle object can be reused, and a destroyer releases objects that are discarded or owned when the pool is
 * closed. Failures are reported as {@link ObjectPoolException}.
 *
 * <h2>Creating a pool</h2>
 * <pre>{@code
 * SimplePool<StringBuilder> pool = SimplePool.newBuilder()
 *     .coreSize(2)
 *     .maxSize(5)
 *     .idleTimeout(Duration.ofSeconds(60))
 *     .supplier(StringBuilder::new)
 *     .validator(builder -> builder.capacity() > 0)
 *     .destroyer(builder -> builder.setLength(0))
 *     .build();
 * }</pre>
 *
 * @author sunqian
 */
package space.sunqian.fj.object.pool;
