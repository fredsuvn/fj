/**
 * Language-level enhancements: types and utilities that fill gaps in the Java language, such as references, tuples,
 * ranges, slices, call results and options. They depend on the JDK, this library's annotations and a few shared base
 * utilities.
 * <p>
 * The package contains:
 * <ul>
 *     <li>references: {@link Val} and {@link Var};</li>
 *     <li>tuples: {@link Tuple2}, {@link Tuple3}, {@link Tuple4}, {@link Tuple5}, {@link TupleN} and their mutable
 *         versions {@link MTuple2}, {@link MTuple3}, {@link MTuple4}, {@link MTuple5} and {@link MTupleN};</li>
 *     <li>ranges and slices: {@link Range}, {@link LRange}, {@link Slice} and {@link LSlice};</li>
 *     <li>options: {@link Option} and {@link OptionKit};</li>
 *     <li>call results and utilities: {@link Ret}, {@link EnumKit} and {@link CodingKit}.</li>
 * </ul>
 *
 * <h2>References</h2>
 * <p>
 * {@link Val} is a read-only reference and {@link Var} is a mutable one. A read-only reference may still change when
 * it is backed by a mutable one; a reference created by {@link Val#of(Object)} never changes.
 * A lazy read-only reference created by {@link Val#ofLazy(Supplier)} computes its value on first
 * access and caches it.
 *
 * <pre>{@code
 * Var<String> name = Var.of("foo");
 * Val<String> view = name;          // read-only view
 * name.set("bar");                  // view.get() is now "bar"
 * }</pre>
 *
 * <h2>Tuples</h2>
 * <p>
 * {@link Tuple2} to {@link Tuple5} are read-only typed tuples of two to five elements; {@link MTuple2} to
 * {@link MTuple5} extend them with setters. {@link TupleN} is a typed tuple of any number of elements of one type,
 * accessed with {@link TupleN#get(int)}; {@link MTupleN} is its mutable version.
 *
 * <pre>{@code
 * Tuple2<String, Integer> pair = Tuple2.of("foo", 1);
 * MTuple2<String, Integer> mutablePair = MTuple2.of("foo", 1);
 * mutablePair.set1(2);
 *
 * TupleN<String> tuple = TupleN.of("foo", "bar");
 * String name = tuple.get(0);
 * MTupleN<String> mutableTuple = MTupleN.newTuple(2);
 * mutableTuple.set(0, "bar");
 * }</pre>
 *
 * <h2>Ranges and slices</h2>
 * <p>
 * {@link Range} is a half-open index interval {@code [startIndex, endIndex)}; {@link LRange} is its {@code long}
 * version. {@link Slice} combines a source object with an instance of {@link Range}, and {@link LSlice} does the same
 * with an instance of {@link LRange}.
 *
 * <pre>{@code
 * Range sliceRange = Range.of(1, 3);
 * Slice<String> slice = new Slice<String>() {
 *     @Override
 *     public String source() {
 *         return "abcd";
 *     }
 *
 *     @Override
 *     public Range range() {
 *         return sliceRange;
 *     }
 * };
 * String part = slice.source().substring(slice.range().startIndex(), slice.range().endIndex());
 * }</pre>
 *
 * <h2>Call results</h2>
 * <p>
 * {@link Ret} holds the result of a call: a return value or an error.
 *
 * <pre>{@code
 * Ret<String> ret = Ret.of("foo");
 * Ret<String> err = Ret.ofThrowable(new IllegalStateException("boom"));
 * }</pre>
 *
 * <h2>Options</h2>
 * <p>
 * {@link Option} is an immutable key-value pair. Options are often grouped into arrays; {@link OptionKit} provides
 * lookup and merging helpers.
 *
 * <pre>{@code
 * Option<String, String> heap = Option.of("Xms", "1G");
 * String value = OptionKit.findValue("Xms", heap);
 * }</pre>
 *
 * <h2>Utilities</h2>
 * <p>
 * {@link EnumKit} looks up enum constants by name or index; {@link CodingKit} composes a single value with a
 * collection.
 *
 * @author sunqian
 */
package space.sunqian.fj.base.lang;

import java.util.function.Supplier;
