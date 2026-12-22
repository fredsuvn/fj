package tests.core.base.lang;

import org.junit.jupiter.api.Test;
import space.sunqian.annotation.Nonnull;
import space.sunqian.fj.base.lang.LRange;
import space.sunqian.fj.base.lang.LSlice;
import space.sunqian.fj.base.lang.Range;
import space.sunqian.fj.base.lang.Slice;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class SliceTest {

    private static final Slice<String> SLICE = new Slice<String>() {

        @Override
        public @Nonnull String source() {
            return "abcdef";
        }

        @Override
        public @Nonnull Range range() {
            return Range.of(1, 3);
        }
    };

    private static final LSlice<String> LSLICE = new LSlice<String>() {

        @Override
        public @Nonnull String source() {
            return "abcdef";
        }

        @Override
        public @Nonnull LRange range() {
            return LRange.of(1L, 3L);
        }
    };

    @Test
    public void testSlice() {
        {
            // source is the original object
            assertEquals("abcdef", SLICE.source());
        }
        {
            // range is the slice bounds
            assertEquals(Range.of(1, 3), SLICE.range());
        }
        {
            // length is derived from the range
            assertEquals(2, SLICE.length());
        }
    }

    @Test
    public void testSliceLengthOverflow() {
        Slice<String> slice = new Slice<String>() {

            @Override
            public @Nonnull String source() {
                return "abcdef";
            }

            @Override
            public @Nonnull Range range() {
                return Range.of(Integer.MIN_VALUE, Integer.MAX_VALUE);
            }
        };
        assertEquals(-1, slice.length());
    }

    @Test
    public void testLSlice() {
        {
            // source is the original object
            assertEquals("abcdef", LSLICE.source());
        }
        {
            // range is the slice bounds
            assertEquals(LRange.of(1L, 3L), LSLICE.range());
        }
        {
            // length is derived from the range
            assertEquals(2L, LSLICE.length());
        }
    }
}
