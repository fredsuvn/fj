/**
 * Random value generation and weighted choices, such as generating random numbers with {@link Randomizer} and
 * choosing random objects with {@link Randomizer.PickerBuilder}.
 * <p>
 * Types:
 * <ul>
 *     <li>{@link Randomizer}: supplies random numbers, bytes and streams, and creates weighted random suppliers
 *     through {@link Randomizer.PickerBuilder}.</li>
 * </ul>
 *
 * <h2>Random values</h2>
 * <p>
 * {@link Randomizer} produces random int, long, float and double values, arrays, buffers and streams:
 *
 * <pre>{@code
 * Randomizer randomizer = Randomizer.of();
 * int value = randomizer.nextInt(0, 10);
 * }</pre>
 *
 * <h2>Weighted choices</h2>
 * <p>
 * {@link Randomizer#newPickerBuilder()} creates a new {@link Randomizer.PickerBuilder} that builds a supplier
 * selecting from weighted objects or suppliers:
 *
 * <pre>{@code
 * Supplier<String> picker = randomizer.<String>newPickerBuilder()
 *     .weight(10, "a")
 *     .weight(10, "b")
 *     .build();
 * String randomString = picker.get();
 * }</pre>
 *
 * @author sunqian
 */
package space.sunqian.fj.base.random;
