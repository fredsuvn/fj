package tests.core.base.lang;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import space.sunqian.fj.base.lang.Option;
import space.sunqian.fj.base.lang.OptionKit;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static space.sunqian.fj.collect.ArrayKit.array;

public class OptionTest {

    private static Option<String, String>[] defaults() {
        return array(Option.of("a", "1"), Option.of("b", "2"), Option.of("c", "3"));
    }

    @Test
    public void testOptionOfWithValue() {
        Option<String, Integer> option = Option.of("a", 1);
        assertEquals("a", option.key());
        assertEquals(1, option.value());
    }

    @Test
    public void testOptionOfKeyOnly() {
        Option<String, ?> option = Option.of("a");
        assertEquals("a", option.key());
        assertNull(option.value());
    }

    @ParameterizedTest
    @MethodSource("equalityCases")
    public void testEquals(Option<?, ?> option, Object other, boolean expected) {
        assertEquals(expected, option.equals(other));
    }

    private static Stream<Arguments> equalityCases() {
        Option<?, ?> option = Option.of("a", 1);
        return Stream.of(
            Arguments.of(option, option, true),
            Arguments.of(option, Option.of("a", 1), true),
            Arguments.of(option, Option.of("a", 2), false),
            Arguments.of(option, Option.of("b", 1), false),
            Arguments.of(option, Option.of("b", 2), false),
            Arguments.of(option, new Object(), false)
        );
    }

    @Test
    public void testHashCode() {
        assertEquals(Option.of("a", 1).hashCode(), Option.of("a", 1).hashCode());
    }

    @Test
    public void testToString() {
        assertEquals("[a: 1]", Option.of("a", 1).toString());
    }

    @ParameterizedTest
    @MethodSource("findValueCases")
    public void testFindValue(Object key, Option<?, ?>[] options, Object expected) {
        assertEquals(expected, OptionKit.findValue(key, options));
    }

    private static Stream<Arguments> findValueCases() {
        Option<?, ?>[] empty = Option.emptyOptions();
        Option<?, ?>[] defaults = defaults();
        return Stream.of(
            Arguments.of("b", defaults, "2"),
            Arguments.of("d", defaults, (Object) null),
            Arguments.of("d", empty, (Object) null)
        );
    }

    @Test
    public void testEmptyOptions() {
        Option<?, ?>[] options = Option.emptyOptions();
        assertEquals(0, options.length);
        assertSame(options, Option.emptyOptions());
    }

    @ParameterizedTest
    @MethodSource("containsKeyCases")
    public void testContainsKey(Object key, boolean expected) {
        assertEquals(expected, OptionKit.containsKey(key, defaults()));
    }

    private static Stream<Arguments> containsKeyCases() {
        return Stream.of(
            Arguments.of("a", true),
            Arguments.of("d", false)
        );
    }

    @ParameterizedTest
    @MethodSource("unchangedMergeOptions")
    public void testMergeOptionsUnchanged(Option<?, ?>[] defaults, Option<?, ?>[] additional) {
        assertSame(defaults, OptionKit.mergeOptions(defaults, additional));
    }

    private static Stream<Arguments> unchangedMergeOptions() {
        Option<?, ?>[] defaults = defaults();
        Option<?, ?>[] empty = array();
        Option<?, ?>[] sameSubset = array(Option.of("a", "1"), Option.of("c", "3"));
        return Stream.of(
            Arguments.of(defaults, empty),
            Arguments.of(defaults, defaults),
            Arguments.of(defaults, sameSubset)
        );
    }

    @ParameterizedTest
    @MethodSource("mergedOptions")
    public void testMergeOptions(
        Option<?, ?>[] defaults, Option<?, ?>[] additional, Option<?, ?>[] expected
    ) {
        assertArrayEquals(expected, OptionKit.mergeOptions(defaults, additional));
    }

    private static Stream<Arguments> mergedOptions() {
        Option<?, ?>[] defaults = defaults();
        Option<?, ?>[] empty = array();
        Option<?, ?>[] override = array(Option.of("b", "22"));
        Option<?, ?>[] expectedOverride =
            array(Option.of("a", "1"), Option.of("b", "22"), Option.of("c", "3"));
        Option<?, ?>[] appended = array(Option.of("d", "4"), Option.of("e", "5"));
        Option<?, ?>[] expectedAppended = array(
            Option.of("a", "1"), Option.of("b", "2"), Option.of("c", "3"),
            Option.of("d", "4"), Option.of("e", "5")
        );
        Option<?, ?>[] overrideAndAppend = array(Option.of("c", "3"), Option.of("d", "4"));
        Option<?, ?>[] expectedOverrideAndAppend = array(
            Option.of("a", "1"), Option.of("b", "2"), Option.of("c", "3"), Option.of("d", "4")
        );
        Option<?, ?>[] additional = array(Option.of("a", "1"), Option.of("b", "2"));
        return Stream.of(
            Arguments.of(defaults, override, expectedOverride),
            Arguments.of(defaults, appended, expectedAppended),
            Arguments.of(defaults, overrideAndAppend, expectedOverrideAndAppend),
            Arguments.of(empty, additional, additional)
        );
    }

    @Test
    public void testMergeOptionUnchanged() {
        Option<?, ?>[] defaults = defaults();
        assertSame(defaults, OptionKit.mergeOption(defaults, Option.of("b", "2")));
    }

    @ParameterizedTest
    @MethodSource("mergedOptionCases")
    public void testMergeOption(
        Option<?, ?>[] defaults, Option<?, ?> additional, Option<?, ?>[] expected
    ) {
        assertArrayEquals(expected, OptionKit.mergeOption(defaults, additional));
    }

    private static Stream<Arguments> mergedOptionCases() {
        Option<?, ?>[] empty = array();
        return Stream.of(
            Arguments.of(
                defaults(),
                Option.of("b", "3"),
                array(Option.of("a", "1"), Option.of("b", "3"), Option.of("c", "3"))
            ),
            Arguments.of(
                array(Option.of("a", "1"), Option.of("c", "3")),
                Option.of("b", "3"),
                array(Option.of("a", "1"), Option.of("c", "3"), Option.of("b", "3"))
            ),
            Arguments.of(
                empty,
                Option.of("b", "2"),
                array(Option.of("b", "2"))
            )
        );
    }

    @ParameterizedTest
    @MethodSource("enabledCases")
    public void testIsEnabled(Object key, Option<?, ?>[] options, boolean expected) {
        assertEquals(expected, OptionKit.isEnabled(key, options));
    }

    private static Stream<Arguments> enabledCases() {
        Option<?, ?>[] mixed = array(Option.of("a", "1"), Option.of("b", "2"));
        Option<?, ?>[] numeric = array(Option.of("a", 1), Option.of("b", "2"));
        Option<?, ?>[] booleanTrue = array(Option.of("a", true), Option.of("b", "2"));
        Option<?, ?>[] disabledNumber = array(Option.of("a", "1"), Option.of("b", 2));
        Option<?, ?>[] disabledBoolean = array(Option.of("a", "1"), Option.of("b", false));
        Option<?, ?>[] disabledObject = array(Option.of("a", "1"), Option.of("b", new Object()));
        Option<?, ?>[] disabledNull = array(Option.of("a", "1"), Option.of("b", null));
        return Stream.of(
            Arguments.of("a", mixed, true),
            Arguments.of("a", numeric, true),
            Arguments.of("a", booleanTrue, true),
            Arguments.of("b", mixed, false),
            Arguments.of("b", disabledNumber, false),
            Arguments.of("b", disabledBoolean, false),
            Arguments.of("b", disabledObject, false),
            Arguments.of("b", disabledNull, false),
            Arguments.of("c", mixed, false)
        );
    }
}
