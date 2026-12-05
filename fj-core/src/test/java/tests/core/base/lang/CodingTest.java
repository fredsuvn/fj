package tests.core.base.lang;

import org.junit.jupiter.api.Test;
import space.sunqian.fj.base.lang.CodingKit;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

public class CodingTest {

    @Test
    public void testIfAdd() {
        {
            // both null
            assertNull(CodingKit.ifAdd(null, null));
        }
        {
            // one null input
            assertEquals("111", CodingKit.ifAdd(null, "111"));
            assertEquals("222", CodingKit.ifAdd("222", null));
        }
        {
            // two non-null values
            assertEquals(Arrays.asList("111", "222"), CodingKit.ifAdd("111", "222"));
        }
        {
            // accumulate into a collection
            Object target = null;
            target = CodingKit.ifAdd(target, "111");
            target = CodingKit.ifAdd(target, "222");
            target = CodingKit.ifAdd(target, null);
            target = CodingKit.ifAdd(target, "333");
            assertEquals(Arrays.asList("111", "222", "333"), target);
        }
        {
            // null values only
            Object target = null;
            target = CodingKit.ifAdd(target, null);
            target = CodingKit.ifAdd(target, null);
            assertNull(target);
        }
    }

    @Test
    public void testIfMerge() {
        {
            // null input
            assertEquals("666", CodingKit.ifMerge(null, collection -> {
                assertEquals(Collections.emptyList(), collection);
                return "666";
            }));
        }
        {
            // single value
            assertEquals("111", CodingKit.ifMerge("111", collection -> {
                assertEquals(Arrays.asList("111"), collection);
                return "111";
            }));
        }
        {
            // collection
            assertEquals("111222", CodingKit.ifMerge(Arrays.asList("111", "222"), collection -> {
                assertEquals(Arrays.asList("111", "222"), collection);
                return "111222";
            }));
        }
    }
}
