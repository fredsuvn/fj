/**
 * Random value generation and weighted choices, such as generating random numbers with {@link Randomizer} and
 * choosing random objects with {@link Randomizer.PickerBuilder}.
 * <p>
 * Types:
 * <ul>
 *     <li>{@link Randomizer}: supplies random numbers, bytes and streams, and creates weighted random suppliers
 *     through {@link Randomizer.PickerBuilder}.</li>
 * </ul>
 * <pre>{@code
 * Randomizer randomizer = Randomizer.of();
 * int value = randomizer.nextInt(0, 10);
 *
 * String randomString = randomizer.<String>newPickerBuilder()
 *     .weight(10, "a")
 *     .weight(10, "b")
 *     .build()
 *     .get();
 * }</pre>
 *
 * @author sunqian
 */
package space.sunqian.fj.base.random;
