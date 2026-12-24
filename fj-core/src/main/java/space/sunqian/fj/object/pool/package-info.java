/**
 * Provides simple object pools.
 * <p>
 * {@link SimplePool} manages active and idle objects created by a supplier, validates objects before they are reused
 * and destroys them when they are discarded or the pool is closed. Instances are created with
 * {@link SimplePool#newBuilder()}, and failures are reported as {@link ObjectPoolException}.
 * <p>
 * The package contains:
 * <ul>
 *     <li>pool interface and builder: {@link SimplePool};</li>
 *     <li>runtime support: {@link ObjectPoolException}.</li>
 * </ul>
 *
 * <h2>Creating a pool</h2>
 * <pre>{@code
 * SimplePool<X> pool = SimplePool.newBuilder()
 *     .coreSize(2)
 *     .maxSize(5)
 *     .idleTimeout(Duration.ofSeconds(60))
 *     .supplier(() -> new X())
 *     .validator(x -> x.isValid())
 *     .destroyer(x -> x.close())
 *     .build();
 * }</pre>
 *
 * @author sunqian
 */
package space.sunqian.fj.object.pool;
