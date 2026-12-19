package tests.core.base.string;

import org.junit.jupiter.api.Test;
import space.sunqian.fj.base.string.StringSlice;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class StringSliceTest {

    @Test
    public void testSlice() {
        {
            // partial slice contents and source range
            String string = "abcde";
            StringSlice slice = StringSlice.of(string, 1, 4);

            assertSame(string, slice.source());
            assertEquals(1, slice.range().startIndex());
            assertEquals(4, slice.range().endIndex());
            assertEquals(3, slice.length());
            assertEquals('b', slice.charAt(0));
            assertEquals('c', slice.charAt(1));
            assertEquals('d', slice.charAt(2));
            assertEquals("bcd", slice.asString());
        }
        {
            // toString representation
            String string = "abcde";
            assertEquals("[1, 4)", StringSlice.of(string, 1, 4).toString());
            assertEquals("[0, 5)", StringSlice.of(string, 0, string.length()).toString());
            assertEquals("[2, 2)", StringSlice.of(string, 2, 2).toString());
            assertEquals("[5, 5)", StringSlice.of(string, string.length(), string.length()).toString());
        }
        {
            // full and empty slices
            String string = "abcde";
            StringSlice full = StringSlice.of(string, 0, string.length());
            assertEquals(string, full.asString());
            assertEquals(5, full.length());
            assertEquals('a', full.charAt(0));
            assertEquals('e', full.charAt(4));

            StringSlice empty = StringSlice.of(string, 2, 2);
            assertEquals("", empty.asString());
            assertEquals(0, empty.length());
        }
    }

    @Test
    public void testBounds() {
        String string = "abcde";
        StringSlice slice = StringSlice.of(string, 1, 4);
        assertThrows(IndexOutOfBoundsException.class, () -> slice.charAt(-1));
        assertThrows(IndexOutOfBoundsException.class, () -> slice.charAt(3));
        assertThrows(IndexOutOfBoundsException.class, () -> StringSlice.of(string, 3, 2));
        assertThrows(IndexOutOfBoundsException.class, () -> StringSlice.of(string, 1, 100));
        assertThrows(IndexOutOfBoundsException.class, () -> StringSlice.of(string, -1, 2));
        assertThrows(IndexOutOfBoundsException.class, () -> StringSlice.of(string, 0, 6));
    }
}
