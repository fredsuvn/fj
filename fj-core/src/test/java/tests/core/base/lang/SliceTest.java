package tests.core.base.lang;

import org.junit.jupiter.api.Test;
import space.sunqian.annotation.Nonnull;
import space.sunqian.fj.base.lang.LRange;
import space.sunqian.fj.base.lang.LSlice;
import space.sunqian.fj.base.lang.Range;
import space.sunqian.fj.base.lang.Slice;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class SliceTest {

    @Test
    public void testSlice() {
        Slice<String> slice = new Slice<String>() {

            @Override
            public @Nonnull String source() {
                return "abcdef";
            }

            @Override
            public @Nonnull Range range() {
                return Range.of(1, 3);
            }
        };
        assertEquals("abcdef", slice.source());
        assertEquals(Range.of(1, 3), slice.range());
        assertEquals(2, slice.length());
    }

    @Test
    public void testLSlice() {
        LSlice<String> slice = new LSlice<String>() {

            @Override
            public @Nonnull String source() {
                return "abcdef";
            }

            @Override
            public @Nonnull LRange range() {
                return LRange.of(1L, 3L);
            }
        };
        assertEquals("abcdef", slice.source());
        assertEquals(LRange.of(1L, 3L), slice.range());
        assertEquals(2L, slice.length());
    }
}
