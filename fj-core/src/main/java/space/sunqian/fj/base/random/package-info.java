/**
 * Provides interfaces for random, including random number-{@code Rng} and random object-{@code Rog}. Using codes
 * similar to the following can easily generate random objects:
 * <pre>{@code
 * Rog<String> rog = Rog.newBuilder()
 *     .weight(10, "a")
 *     .weight(10, "b")
 *     .build();
 * String randomString = rog.next();
 * }</pre>
 * <p>
 * Interfaces:
 * <ul>
 *     <li>{@link Rng}</li>
 *     <li>{@link Rog}</li>
 * </ul>
 */
package space.sunqian.fj.base.random;