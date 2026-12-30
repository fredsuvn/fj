/**
 * Generators for creating map, list and set instances from runtime types.
 * <p>
 * The package contains:
 * <ul>
 *     <li>{@link MapGenerator}: creates maps;</li>
 *     <li>{@link ListGenerator}: creates lists;</li>
 *     <li>{@link SetGenerator}: creates sets;</li>
 *     <li>{@link CapacityMode}: selects constructor behavior for non-preset concrete collection classes.</li>
 * </ul>
 * Preset collection types use built-in factories; other concrete public collection classes are instantiated through
 * their public no-argument constructor, or their public single-{@code int} constructor when
 * {@link CapacityMode#INT_CONSTRUCTOR} is specified.
 *
 * <h2>Generating collections</h2>
 * <p>
 * A generator resolves the target collection implementation from the given {@code Type} and returns {@code null}
 * when the type is unsupported:
 *
 * <pre>{@code
 * Map<String, Integer> map = MapGenerator.defaultGenerator().generate(
 *     new TypeRef<Map<String, Integer>>() {}.type(), 16
 * );
 * }</pre>
 *
 * @author sunqian
 */
package space.sunqian.fj.collect.generators;
