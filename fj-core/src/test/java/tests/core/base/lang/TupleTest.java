package tests.core.base.lang;

import org.junit.jupiter.api.Test;
import space.sunqian.fj.base.lang.MTuple2;
import space.sunqian.fj.base.lang.MTuple3;
import space.sunqian.fj.base.lang.MTuple4;
import space.sunqian.fj.base.lang.MTuple5;
import space.sunqian.fj.base.lang.MTupleN;
import space.sunqian.fj.base.lang.Tuple2;
import space.sunqian.fj.base.lang.Tuple3;
import space.sunqian.fj.base.lang.Tuple4;
import space.sunqian.fj.base.lang.Tuple5;
import space.sunqian.fj.base.lang.TupleN;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class TupleTest {

    @Test
    public void testTuple2() {
        {
            // test read-only
            Tuple2<String, Integer> tuple = Tuple2.of("hello", 2026);
            assertEquals("hello", tuple.get0());
            assertEquals(2026, tuple.get1());

            // test equals
            assertEquals(tuple, tuple);
            assertEquals(tuple, Tuple2.of("hello", 2026));
            assertNotEquals(tuple, Tuple2.of("hello", 2027));
            assertNotEquals(tuple, Tuple2.of("world", 2026));
            assertNotEquals(tuple, "[hello, 2026]");

            // test hashCode
            assertEquals(tuple.hashCode(), tuple.hashCode());
            assertEquals(tuple.hashCode(), Tuple2.of("hello", 2026).hashCode());
            assertNotEquals(tuple.hashCode(), Tuple2.of("hello", 2027).hashCode());
            assertNotEquals(tuple.hashCode(), Tuple2.of("world", 2026).hashCode());

            // test toString
            assertEquals("[hello, 2026]", tuple.toString());
            assertEquals("[world, 2027]", Tuple2.of("world", 2027).toString());
        }
        {
            // test mutable
            MTuple2<String, Integer> tuple = MTuple2.of("hello", 2026);
            assertEquals("hello", tuple.get0());
            assertEquals(2026, tuple.get1());

            // test equals
            assertEquals(tuple, tuple);
            assertEquals(tuple, MTuple2.of("hello", 2026));
            assertNotEquals(tuple, MTuple2.of("hello", 2027));
            assertNotEquals(tuple, MTuple2.of("world", 2026));
            assertNotEquals(tuple, "[hello, 2026]");

            // test hashCode
            assertEquals(tuple.hashCode(), tuple.hashCode());
            assertEquals(tuple.hashCode(), MTuple2.of("hello", 2026).hashCode());
            assertNotEquals(tuple.hashCode(), MTuple2.of("hello", 2027).hashCode());
            assertNotEquals(tuple.hashCode(), MTuple2.of("world", 2026).hashCode());

            // test toString
            assertEquals("[hello, 2026]", tuple.toString());
            assertEquals("[world, 2027]", MTuple2.of("world", 2027).toString());

            // clone
            assertEquals(tuple, tuple.clone());
            assertNotSame(tuple, tuple.clone());

            // change elements:
            assertSame(tuple, tuple.set0("world"));
            assertSame(tuple, tuple.set1(2027));
            assertEquals("world", tuple.get0());
            assertEquals(2027, tuple.get1());

            // test equals
            assertEquals(tuple, tuple);
            assertEquals(tuple, MTuple2.of("world", 2027));
            assertNotEquals(tuple, MTuple2.of("hello", 2027));
            assertNotEquals(tuple, MTuple2.of("world", 2026));
            assertNotEquals(tuple, "[world, 2027]");

            // test hashCode
            assertEquals(tuple.hashCode(), tuple.hashCode());
            assertEquals(tuple.hashCode(), MTuple2.of("world", 2027).hashCode());
            assertNotEquals(tuple.hashCode(), MTuple2.of("hello", 2027).hashCode());
            assertNotEquals(tuple.hashCode(), MTuple2.of("world", 2026).hashCode());

            // test toString
            assertEquals("[world, 2027]", tuple.toString());
            assertEquals("[hello, 2026]", MTuple2.of("hello", 2026).toString());

            // clone
            assertEquals(tuple, tuple.clone());
            assertNotSame(tuple, tuple.clone());

            // test empty
            MTuple2<String, Integer> emptyTuple = MTuple2.newTuple();
            assertNull(emptyTuple.get0());
            assertNull(emptyTuple.get1());
        }
    }

    @Test
    public void testTuple3() {
        {
            // test read-only
            Tuple3<String, Integer, Long> tuple = Tuple3.of("hello", 2026, 920L);
            assertEquals("hello", tuple.get0());
            assertEquals(2026, tuple.get1());
            assertEquals(920L, tuple.get2());

            // test equals
            assertEquals(tuple, tuple);
            assertEquals(tuple, Tuple3.of("hello", 2026, 920L));
            assertNotEquals(tuple, Tuple3.of("world", 2026, 920L));
            assertNotEquals(tuple, Tuple3.of("hello", 2027, 920L));
            assertNotEquals(tuple, Tuple3.of("hello", 2026, 930L));
            assertNotEquals(tuple, "[hello, 2026, 920]");

            // test hashCode
            assertEquals(tuple.hashCode(), tuple.hashCode());
            assertEquals(tuple.hashCode(), Tuple3.of("hello", 2026, 920L).hashCode());
            assertNotEquals(tuple.hashCode(), Tuple3.of("world", 2026, 920L).hashCode());
            assertNotEquals(tuple.hashCode(), Tuple3.of("hello", 2027, 920L).hashCode());
            assertNotEquals(tuple.hashCode(), Tuple3.of("hello", 2026, 930L).hashCode());
            assertNotEquals(tuple.hashCode(), Tuple3.of(2026, "hello", 920L).hashCode());

            // test toString
            assertEquals("[hello, 2026, 920]", tuple.toString());
            assertEquals("[world, 2027, 920]", Tuple3.of("world", 2027, 920L).toString());
        }
        {
            // test mutable
            MTuple3<String, Integer, Long> tuple = MTuple3.of("hello", 2026, 920L);
            assertEquals("hello", tuple.get0());
            assertEquals(2026, tuple.get1());
            assertEquals(920L, tuple.get2());

            // test equals
            assertEquals(tuple, tuple);
            assertEquals(tuple, MTuple3.of("hello", 2026, 920L));
            assertNotEquals(tuple, MTuple3.of("world", 2026, 920L));
            assertNotEquals(tuple, MTuple3.of("hello", 2027, 920L));
            assertNotEquals(tuple, MTuple3.of("hello", 2026, 930L));
            assertNotEquals(tuple, "[hello, 2026, 920]");

            // test hashCode
            assertEquals(tuple.hashCode(), tuple.hashCode());
            assertEquals(tuple.hashCode(), MTuple3.of("hello", 2026, 920L).hashCode());
            assertNotEquals(tuple.hashCode(), MTuple3.of("world", 2026, 920L).hashCode());
            assertNotEquals(tuple.hashCode(), MTuple3.of("hello", 2027, 920L).hashCode());
            assertNotEquals(tuple.hashCode(), MTuple3.of("hello", 2026, 930L).hashCode());
            assertNotEquals(tuple.hashCode(), MTuple3.of(2026, "hello", 920L).hashCode());

            // test toString
            assertEquals("[hello, 2026, 920]", tuple.toString());
            assertEquals("[world, 2027, 920]", MTuple3.of("world", 2027, 920L).toString());

            // clone
            assertEquals(tuple, tuple.clone());
            assertNotSame(tuple, tuple.clone());

            // change elements:
            assertSame(tuple, tuple.set0("world"));
            assertSame(tuple, tuple.set1(2027));
            assertSame(tuple, tuple.set2(930L));
            assertEquals("world", tuple.get0());
            assertEquals(2027, tuple.get1());
            assertEquals(930L, tuple.get2());

            // test equals
            assertEquals(tuple, tuple);
            assertEquals(tuple, MTuple3.of("world", 2027, 930L));
            assertNotEquals(tuple, MTuple3.of("hello", 2027, 930L));
            assertNotEquals(tuple, MTuple3.of("world", 2026, 930L));
            assertNotEquals(tuple, MTuple3.of("world", 2027, 920L));
            assertNotEquals(tuple, "[world, 2027, 930]");

            // test hashCode
            assertEquals(tuple.hashCode(), tuple.hashCode());
            assertEquals(tuple.hashCode(), MTuple3.of("world", 2027, 930L).hashCode());
            assertNotEquals(tuple.hashCode(), MTuple3.of("hello", 2027, 930L).hashCode());
            assertNotEquals(tuple.hashCode(), MTuple3.of("world", 2026, 930L).hashCode());
            assertNotEquals(tuple.hashCode(), MTuple3.of("world", 2027, 920L).hashCode());

            // test toString
            assertEquals("[world, 2027, 930]", tuple.toString());
            assertEquals("[hello, 2026, 920]", MTuple3.of("hello", 2026, 920L).toString());

            // clone
            assertEquals(tuple, tuple.clone());
            assertNotSame(tuple, tuple.clone());

            // test empty
            MTuple3<String, Integer, Long> emptyTuple = MTuple3.newTuple();
            assertNull(emptyTuple.get0());
            assertNull(emptyTuple.get1());
            assertNull(emptyTuple.get2());
        }
    }

    @Test
    public void testTuple4() {
        {
            // test read-only
            Tuple4<String, Integer, Long, Boolean> tuple = Tuple4.of("hello", 2026, 920L, true);
            assertEquals("hello", tuple.get0());
            assertEquals(2026, tuple.get1());
            assertEquals(920L, tuple.get2());
            assertEquals(true, tuple.get3());

            // test equals
            assertEquals(tuple, tuple);
            assertEquals(tuple, Tuple4.of("hello", 2026, 920L, true));
            assertNotEquals(tuple, Tuple4.of("world", 2026, 920L, true));
            assertNotEquals(tuple, Tuple4.of("hello", 2027, 920L, true));
            assertNotEquals(tuple, Tuple4.of("hello", 2026, 930L, true));
            assertNotEquals(tuple, Tuple4.of("hello", 2026, 920L, false));
            assertNotEquals(tuple, "[hello, 2026, 920, true]");

            // test hashCode
            assertEquals(tuple.hashCode(), tuple.hashCode());
            assertEquals(tuple.hashCode(), Tuple4.of("hello", 2026, 920L, true).hashCode());
            assertNotEquals(tuple.hashCode(), Tuple4.of("world", 2026, 920L, true).hashCode());
            assertNotEquals(tuple.hashCode(), Tuple4.of("hello", 2027, 920L, true).hashCode());
            assertNotEquals(tuple.hashCode(), Tuple4.of("hello", 2026, 930L, true).hashCode());
            assertNotEquals(tuple.hashCode(), Tuple4.of("hello", 2026, 920L, false).hashCode());
            assertNotEquals(tuple.hashCode(), Tuple4.of(2026, "hello", 920L, true).hashCode());
            assertNotEquals(tuple.hashCode(), Tuple4.of("hello", 920L, 2026, true).hashCode());

            // test toString
            assertEquals("[hello, 2026, 920, true]", tuple.toString());
            assertEquals("[world, 2027, 920, true]", Tuple4.of("world", 2027, 920L, true).toString());
        }
        {
            // test mutable
            MTuple4<String, Integer, Long, Boolean> tuple = MTuple4.of("hello", 2026, 920L, true);
            assertEquals("hello", tuple.get0());
            assertEquals(2026, tuple.get1());
            assertEquals(920L, tuple.get2());
            assertEquals(true, tuple.get3());

            // test equals
            assertEquals(tuple, tuple);
            assertEquals(tuple, MTuple4.of("hello", 2026, 920L, true));
            assertNotEquals(tuple, MTuple4.of("world", 2026, 920L, true));
            assertNotEquals(tuple, MTuple4.of("hello", 2027, 920L, true));
            assertNotEquals(tuple, MTuple4.of("hello", 2026, 930L, true));
            assertNotEquals(tuple, MTuple4.of("hello", 2026, 920L, false));
            assertNotEquals(tuple, "[hello, 2026, 920, true]");

            // test hashCode
            assertEquals(tuple.hashCode(), tuple.hashCode());
            assertEquals(tuple.hashCode(), MTuple4.of("hello", 2026, 920L, true).hashCode());
            assertNotEquals(tuple.hashCode(), MTuple4.of("world", 2026, 920L, true).hashCode());
            assertNotEquals(tuple.hashCode(), MTuple4.of("hello", 2027, 920L, true).hashCode());
            assertNotEquals(tuple.hashCode(), MTuple4.of("hello", 2026, 930L, true).hashCode());
            assertNotEquals(tuple.hashCode(), MTuple4.of("hello", 2026, 920L, false).hashCode());
            assertNotEquals(tuple.hashCode(), MTuple4.of(2026, "hello", 920L, true).hashCode());
            assertNotEquals(tuple.hashCode(), MTuple4.of("hello", 920L, 2026, true).hashCode());

            // test toString
            assertEquals("[hello, 2026, 920, true]", tuple.toString());
            assertEquals("[world, 2027, 920, true]", MTuple4.of("world", 2027, 920L, true).toString());

            // clone
            assertEquals(tuple, tuple.clone());
            assertNotSame(tuple, tuple.clone());

            // change elements:
            assertSame(tuple, tuple.set0("world"));
            assertSame(tuple, tuple.set1(2027));
            assertSame(tuple, tuple.set2(930L));
            assertSame(tuple, tuple.set3(false));
            assertEquals("world", tuple.get0());
            assertEquals(2027, tuple.get1());
            assertEquals(930L, tuple.get2());
            assertEquals(false, tuple.get3());

            // test equals
            assertEquals(tuple, tuple);
            assertEquals(tuple, MTuple4.of("world", 2027, 930L, false));
            assertNotEquals(tuple, MTuple4.of("hello", 2027, 930L, false));
            assertNotEquals(tuple, MTuple4.of("world", 2026, 930L, false));
            assertNotEquals(tuple, MTuple4.of("world", 2027, 920L, false));
            assertNotEquals(tuple, MTuple4.of("world", 2027, 930L, true));
            assertNotEquals(tuple, "[world, 2027, 930, false]");

            // test hashCode
            assertEquals(tuple.hashCode(), tuple.hashCode());
            assertEquals(tuple.hashCode(), MTuple4.of("world", 2027, 930L, false).hashCode());
            assertNotEquals(tuple.hashCode(), MTuple4.of("hello", 2027, 930L, false).hashCode());
            assertNotEquals(tuple.hashCode(), MTuple4.of("world", 2026, 930L, false).hashCode());
            assertNotEquals(tuple.hashCode(), MTuple4.of("world", 2027, 920L, false).hashCode());
            assertNotEquals(tuple.hashCode(), MTuple4.of("world", 2027, 930L, true).hashCode());

            // test toString
            assertEquals("[world, 2027, 930, false]", tuple.toString());
            assertEquals("[hello, 2026, 920, false]", MTuple4.of("hello", 2026, 920L, false).toString());

            // clone
            assertEquals(tuple, tuple.clone());
            assertNotSame(tuple, tuple.clone());

            // test empty
            MTuple4<String, Integer, Long, Boolean> emptyTuple = MTuple4.newTuple();
            assertNull(emptyTuple.get0());
            assertNull(emptyTuple.get1());
            assertNull(emptyTuple.get2());
            assertNull(emptyTuple.get3());
        }
    }

    @Test
    public void testTuple5() {
        {
            // test read-only
            Tuple5<String, Integer, Long, Boolean, Double> tuple = Tuple5.of("hello", 2026, 920L, true, 1.5);
            assertEquals("hello", tuple.get0());
            assertEquals(2026, tuple.get1());
            assertEquals(920L, tuple.get2());
            assertEquals(true, tuple.get3());
            assertEquals(1.5, tuple.get4());
            assertEquals(tuple, tuple);
            assertEquals(tuple, Tuple5.of("hello", 2026, 920L, true, 1.5));
            assertNotEquals(tuple, Tuple5.of("world", 2026, 920L, true, 1.5));
            assertNotEquals(tuple, Tuple5.of("hello", 2027, 920L, true, 1.5));
            assertNotEquals(tuple, Tuple5.of("hello", 2026, 930L, true, 1.5));
            assertNotEquals(tuple, Tuple5.of("hello", 2026, 920L, false, 1.5));
            assertNotEquals(tuple, Tuple5.of("hello", 2026, 920L, true, 2.5));
            assertNotEquals(tuple, "[hello, 2026, 920, true, 1.5]");
            assertEquals(tuple.hashCode(), Tuple5.of("hello", 2026, 920L, true, 1.5).hashCode());
            assertEquals("[hello, 2026, 920, true, 1.5]", tuple.toString());
        }
        {
            // test mutable
            MTuple5<String, Integer, Long, Boolean, Double> tuple = MTuple5.of("hello", 2026, 920L, true, 1.5);
            assertSame(tuple, tuple.set0("world"));
            assertEquals("world", tuple.get0());
            tuple.set1(2027).set2(930L).set3(false).set4(2.5);
            assertEquals("[world, 2027, 930, false, 2.5]", tuple.toString());
            assertEquals(MTuple5.of("world", 2027, 930L, false, 2.5), tuple.clone());
            MTuple5<String, Integer, Long, Boolean, Double> empty = MTuple5.newTuple();
            assertNull(empty.get0());
            assertNull(empty.get1());
            assertNull(empty.get2());
            assertNull(empty.get3());
            assertNull(empty.get4());
        }
    }

    @Test
    public void testTupleN() {
        {
            // test empty
            TupleN<String> empty = TupleN.of();
            assertEquals(0, empty.size());
            assertEquals("[]", empty.toString());
            assertEquals(0, empty.hashCode());
            assertEquals(TupleN.<String>of(), empty);
            assertThrows(IndexOutOfBoundsException.class, () -> empty.get(0));
            assertEquals(1, TupleN.of("hello").size());
        }
        {
            // test read-only
            TupleN<String> tuple = TupleN.of("hello", "world");
            assertEquals(2, tuple.size());
            assertEquals("hello", tuple.get(0));
            assertEquals("world", tuple.get(1));
            assertThrows(IndexOutOfBoundsException.class, () -> tuple.get(-1));
            assertThrows(IndexOutOfBoundsException.class, () -> tuple.get(2));

            assertEquals(tuple, tuple);
            assertEquals(TupleN.of("hello", "world"), tuple);
            assertNotEquals(TupleN.of("world", "hello"), tuple);
            assertNotEquals(TupleN.of("hello"), tuple);
            assertNotEquals(tuple, null);
            assertNotEquals(tuple, "[hello, world]");
            assertEquals(tuple.hashCode(), TupleN.of("hello", "world").hashCode());
            assertEquals(
                Tuple2.of("hello", null).hashCode(),
                TupleN.<Object>of("hello", null).hashCode()
            );
            assertNotEquals(
                TupleN.<Object>of("hello", null, 2026).hashCode(),
                TupleN.<Object>of("hello", null, 2027).hashCode()
            );
            assertEquals("[hello, world]", tuple.toString());
        }
        {
            // test null and heterogeneous elements
            TupleN<String> nullable = TupleN.of("hello", null);
            assertNull(nullable.get(1));
            assertEquals("[hello, null]", nullable.toString());
            TupleN<Object> tuple = TupleN.<Object>of("hello", 2026, null);
            assertEquals("hello", tuple.get(0));
            assertEquals(Integer.valueOf(2026), tuple.get(1));
            assertNull(tuple.get(2));
            assertEquals("[hello, 2026, null]", tuple.toString());
            assertEquals(tuple, MTupleN.<Object>of("hello", 2026, null));
        }
        {
            // test defensive copy
            Object[] source = {"hello", 2026};
            TupleN<Object> tuple = TupleN.of(source);
            String[] mutableSource = {"hello", "world"};
            MTupleN<String> mutable = MTupleN.of(mutableSource);
            source[0] = "changed";
            mutableSource[0] = "changed";
            assertEquals("hello", tuple.get(0));
            assertEquals("hello", mutable.get(0));
        }
        {
            // test mutable
            MTupleN<Object> tuple = MTupleN.<Object>of("hello", 2026, null);
            assertEquals(3, tuple.size());
            assertEquals("hello", tuple.get(0));
            assertEquals(Integer.valueOf(2026), tuple.get(1));
            assertNull(tuple.get(2));
            assertEquals("[hello, 2026, null]", tuple.toString());
            assertSame(tuple, tuple.set(1, "world"));
            assertEquals("world", tuple.get(1));
            assertSame(tuple, tuple.set(2, "value"));
            assertEquals("value", tuple.get(2));
            assertSame(tuple, tuple.set(2, null));
            assertNull(tuple.get(2));
            assertEquals(TupleN.<Object>of("hello", "world", null), tuple);
            assertThrows(IndexOutOfBoundsException.class, () -> tuple.set(-1, "x"));
            assertThrows(IndexOutOfBoundsException.class, () -> tuple.set(3, "x"));
            assertEquals("[hello, world, null]", tuple.toString());
        }
        {
            // test mutable array argument with a subtype runtime type
            Object[] source = new String[]{"hello", "world"};
            MTupleN<Object> tuple = MTupleN.of(source);
            tuple.set(0, 2026);
            assertEquals(Integer.valueOf(2026), tuple.get(0));
        }
        {
            // test clone
            MTupleN<String> original = MTupleN.of("hello", "world");
            MTupleN<String> clone = original.clone();
            assertNotSame(original, clone);
            assertEquals(original, clone);
            assertEquals(original.hashCode(), clone.hashCode());
            clone.set(0, "changed");
            assertEquals("hello", original.get(0));
            assertEquals("changed", clone.get(0));
            assertEquals("[changed, world]", clone.toString());

            MTupleN<String> empty = MTupleN.of();
            assertNotSame(empty, empty.clone());
            assertEquals(empty, empty.clone());
        }
        {
            // test new tuple
            MTupleN<String> tuple = MTupleN.newTuple(3);
            assertEquals(3, tuple.size());
            assertNull(tuple.get(0));
            assertNull(tuple.get(1));
            assertNull(tuple.get(2));
            assertEquals("[null, null, null]", tuple.toString());
            assertThrows(NegativeArraySizeException.class, () -> MTupleN.newTuple(-1));
            assertThrows(IndexOutOfBoundsException.class, () -> MTupleN.newTuple(0).set(0, "value"));
        }
    }
}