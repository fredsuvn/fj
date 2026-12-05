package tests.core.base.lang;

import org.junit.jupiter.api.Test;
import space.sunqian.fj.Fj;
import space.sunqian.fj.base.lang.EnumKit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

public class EnumTest {

    @Test
    public void testFindEnumByName() {
        {
            // existing names
            assertEquals(Sample.A, EnumKit.findEnum(Sample.class, "A"));
            assertEquals(Sample.B, EnumKit.findEnum(Sample.class, "B"));
            assertEquals(Sample.C, EnumKit.findEnum(Sample.class, "C"));
        }
        {
            // unknown name
            assertNull(EnumKit.findEnum(Sample.class, "D"));
        }
        {
            // non-enum type
            assertNull(EnumKit.findEnum(Fj.as(String.class), "A"));
        }
    }

    @Test
    public void testFindEnumByIndex() {
        {
            // existing indexes
            assertEquals(Sample.A, EnumKit.findEnum(Sample.class, 0));
            assertEquals(Sample.B, EnumKit.findEnum(Sample.class, 1));
            assertEquals(Sample.C, EnumKit.findEnum(Sample.class, 2));
        }
        {
            // out-of-bounds indexes
            assertNull(EnumKit.findEnum(Sample.class, 3));
            assertNull(EnumKit.findEnum(Sample.class, -1));
        }
        {
            // non-enum type
            assertNull(EnumKit.findEnum(Fj.as(String.class), 0));
        }
    }

    enum Sample {
        A, B, C;
    }
}
