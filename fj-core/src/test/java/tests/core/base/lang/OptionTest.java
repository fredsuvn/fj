package tests.core.base.lang;

import org.junit.jupiter.api.Test;
import space.sunqian.fj.base.lang.Option;
import space.sunqian.fj.base.lang.OptionKit;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static space.sunqian.fj.collect.ArrayKit.array;

public class OptionTest {

    @Test
    public void testOptionOf() {
        {
            // key and value
            Option<String, Integer> option = Option.of("a", 1);
            assertEquals("a", option.key());
            assertEquals(1, option.value());
        }
        {
            // key only
            Option<String, ?> option = Option.of("a");
            assertEquals("a", option.key());
            assertNull(option.value());
        }
    }

    @Test
    public void testEqualsAndHashCode() {
        Option<?, ?> option = Option.of("a", 1);
        {
            // equal key and value
            assertEquals(option, option);
            assertEquals(option, Option.of("a", 1));
            assertEquals(option.hashCode(), Option.of("a", 1).hashCode());
        }
        {
            // different value, key, or both
            assertNotEquals(option, Option.of("a", 2));
            assertNotEquals(option, Option.of("b", 1));
            assertNotEquals(option, Option.of("b", 2));
        }
        {
            // different type
            assertNotEquals(option, new Object());
        }
    }

    @Test
    public void testToString() {
        assertEquals("[a: 1]", Option.of("a", 1).toString());
    }

    @Test
    public void testFindValue() {
        Option<?, ?>[] options = array(Option.of("a", "1"), Option.of("b", "2"), Option.of("c", "3"));
        assertEquals("2", OptionKit.findValue("b", options));
        assertNull(OptionKit.findValue("d", options));
        assertNull(OptionKit.findValue("d", Option.emptyOptions()));
    }

    @Test
    public void testEmptyOptions() {
        Option<?, ?>[] options = Option.emptyOptions();
        assertEquals(0, options.length);
        assertSame(options, Option.emptyOptions());
    }

    @Test
    public void testContainsKey() {
        Option<?, ?>[] options = array(Option.of("a", "1"), Option.of("b", "2"));
        assertTrue(OptionKit.containsKey("a", options));
        assertFalse(OptionKit.containsKey("d", options));
    }

    @Test
    public void testMergeOptions() {
        Option<String, String>[] defaults =
            array(Option.of("a", "1"), Option.of("b", "2"), Option.of("c", "3"));
        {
            // no additional options
            Option<String, String>[] empty = array();
            assertSame(defaults, OptionKit.mergeOptions(defaults, empty));
        }
        {
            // same options
            assertSame(defaults, OptionKit.mergeOptions(defaults, defaults));
            assertSame(defaults, OptionKit.mergeOptions(defaults, array(Option.of("a", "1"), Option.of("c", "3"))));
        }
        {
            // override
            assertArrayEquals(
                array(Option.of("a", "1"), Option.of("b", "22"), Option.of("c", "3")),
                OptionKit.mergeOptions(defaults, array(Option.of("b", "22")))
            );
        }
        {
            // append
            assertArrayEquals(
                array(
                    Option.of("a", "1"), Option.of("b", "2"), Option.of("c", "3"),
                    Option.of("d", "4"), Option.of("e", "5")
                ),
                OptionKit.mergeOptions(defaults, array(Option.of("d", "4"), Option.of("e", "5")))
            );
        }
        {
            // override and append
            assertArrayEquals(
                array(Option.of("a", "1"), Option.of("b", "2"), Option.of("c", "3"), Option.of("d", "4")),
                OptionKit.mergeOptions(defaults, array(Option.of("c", "3"), Option.of("d", "4")))
            );
        }
        {
            // empty defaults
            assertArrayEquals(
                array(Option.of("a", "1"), Option.of("b", "2")),
                OptionKit.mergeOptions(array(), array(Option.of("a", "1"), Option.of("b", "2")))
            );
        }
    }

    @Test
    public void testMergeOption() {
        Option<String, String>[] defaults = array(Option.of("a", "1"), Option.of("b", "2"), Option.of("c", "3"));
        {
            // already present
            assertSame(defaults, OptionKit.mergeOption(defaults, Option.of("b", "2")));
        }
        {
            // override
            assertArrayEquals(
                array(Option.of("a", "1"), Option.of("b", "3"), Option.of("c", "3")),
                OptionKit.mergeOption(defaults, Option.of("b", "3"))
            );
        }
        {
            // append
            assertArrayEquals(
                array(Option.of("a", "1"), Option.of("c", "3"), Option.of("b", "3")),
                OptionKit.mergeOption(array(Option.of("a", "1"), Option.of("c", "3")), Option.of("b", "3"))
            );
        }
        {
            // empty defaults
            assertArrayEquals(
                array(Option.of("b", "2")),
                OptionKit.mergeOption(array(), Option.of("b", "2"))
            );
        }
    }

    @Test
    public void testIsEnabled() {
        {
            // enabled values
            assertTrue(OptionKit.isEnabled("a", Option.of("a", "1"), Option.of("b", "2")));
            assertTrue(OptionKit.isEnabled("a", Option.of("a", 1), Option.of("b", "2")));
            assertTrue(OptionKit.isEnabled("a", Option.of("a", true), Option.of("b", "2")));
        }
        {
            // disabled values
            assertFalse(OptionKit.isEnabled("b", Option.of("a", "1"), Option.of("b", "2")));
            assertFalse(OptionKit.isEnabled("b", Option.of("a", "1"), Option.of("b", 2)));
            assertFalse(OptionKit.isEnabled("b", Option.of("a", "1"), Option.of("b", false)));
            assertFalse(OptionKit.isEnabled("b", Option.of("a", "1"), Option.of("b", new Object())));
            assertFalse(OptionKit.isEnabled("b", Option.of("a", "1"), Option.of("b", null)));
        }
        {
            // missing key
            assertFalse(OptionKit.isEnabled("c", Option.of("a", "1"), Option.of("b", "2")));
        }
    }
}
