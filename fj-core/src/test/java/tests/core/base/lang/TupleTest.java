package tests.core.base.lang;

import org.junit.jupiter.api.Nested;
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

    @Nested
    public class Tuple2Test {

        private final Tuple2<String, Integer> tuple = Tuple2.of("hello", 2026);

        @Test
        public void testElements() {
            assertEquals("hello", tuple.get0());
            assertEquals(2026, tuple.get1());
        }

        @Test
        public void testEquals() {
            assertEquals(tuple, tuple);
            assertEquals(tuple, Tuple2.of("hello", 2026));
            assertNotEquals(tuple, Tuple2.of("world", 2026));
            assertNotEquals(tuple, Tuple2.of("hello", 2027));
            assertNotEquals(tuple, "[hello, 2026]");
        }

        @Test
        public void testHashCode() {
            assertEquals(tuple.hashCode(), Tuple2.of("hello", 2026).hashCode());
            assertNotEquals(tuple.hashCode(), Tuple2.of("world", 2026).hashCode());
            assertNotEquals(tuple.hashCode(), Tuple2.of("hello", 2027).hashCode());
        }

        @Test
        public void testToString() {
            assertEquals("[hello, 2026]", tuple.toString());
            assertEquals("[world, 2027]", Tuple2.of("world", 2027).toString());
        }

        @Test
        public void testMutableElements() {
            MTuple2<String, Integer> mutable = MTuple2.of("hello", 2026);
            assertEquals("hello", mutable.get0());
            assertEquals(2026, mutable.get1());
            assertSame(mutable, mutable.set0("world"));
            assertSame(mutable, mutable.set1(2027));
            assertEquals("world", mutable.get0());
            assertEquals(2027, mutable.get1());
            assertEquals(MTuple2.of("world", 2027), mutable);
            assertEquals("[world, 2027]", mutable.toString());
        }

        @Test
        public void testClone() {
            MTuple2<String, Integer> mutable = MTuple2.of("hello", 2026);
            MTuple2<String, Integer> clone = mutable.clone();
            assertNotSame(mutable, clone);
            assertEquals(mutable, clone);
        }

        @Test
        public void testNewTuple() {
            MTuple2<String, Integer> empty = MTuple2.newTuple();
            assertNull(empty.get0());
            assertNull(empty.get1());
        }
    }

    @Nested
    public class Tuple3Test {

        private final Tuple3<String, Integer, Long> tuple = Tuple3.of("hello", 2026, 920L);

        @Test
        public void testElements() {
            assertEquals("hello", tuple.get0());
            assertEquals(2026, tuple.get1());
            assertEquals(920L, tuple.get2());
        }

        @Test
        public void testEquals() {
            assertEquals(tuple, tuple);
            assertEquals(tuple, Tuple3.of("hello", 2026, 920L));
            assertNotEquals(tuple, Tuple3.of("world", 2026, 920L));
            assertNotEquals(tuple, Tuple3.of("hello", 2027, 920L));
            assertNotEquals(tuple, Tuple3.of("hello", 2026, 930L));
            assertNotEquals(tuple, "[hello, 2026, 920]");
        }

        @Test
        public void testHashCode() {
            assertEquals(tuple.hashCode(), Tuple3.of("hello", 2026, 920L).hashCode());
            assertNotEquals(tuple.hashCode(), Tuple3.of("world", 2026, 920L).hashCode());
            assertNotEquals(tuple.hashCode(), Tuple3.of("hello", 2027, 920L).hashCode());
            assertNotEquals(tuple.hashCode(), Tuple3.of("hello", 2026, 930L).hashCode());
            assertNotEquals(tuple.hashCode(), Tuple3.of(2026, "hello", 920L).hashCode());
        }

        @Test
        public void testToString() {
            assertEquals("[hello, 2026, 920]", tuple.toString());
            assertEquals("[world, 2027, 920]", Tuple3.of("world", 2027, 920L).toString());
        }

        @Test
        public void testMutableElements() {
            MTuple3<String, Integer, Long> mutable = MTuple3.of("hello", 2026, 920L);
            assertEquals("hello", mutable.get0());
            assertEquals(2026, mutable.get1());
            assertEquals(920L, mutable.get2());
            assertSame(mutable, mutable.set0("world"));
            assertSame(mutable, mutable.set1(2027));
            assertSame(mutable, mutable.set2(930L));
            assertEquals("world", mutable.get0());
            assertEquals(2027, mutable.get1());
            assertEquals(930L, mutable.get2());
            assertEquals(MTuple3.of("world", 2027, 930L), mutable);
            assertEquals("[world, 2027, 930]", mutable.toString());
        }

        @Test
        public void testClone() {
            MTuple3<String, Integer, Long> mutable = MTuple3.of("hello", 2026, 920L);
            MTuple3<String, Integer, Long> clone = mutable.clone();
            assertNotSame(mutable, clone);
            assertEquals(mutable, clone);
        }

        @Test
        public void testNewTuple() {
            MTuple3<String, Integer, Long> empty = MTuple3.newTuple();
            assertNull(empty.get0());
            assertNull(empty.get1());
            assertNull(empty.get2());
        }
    }

    @Nested
    public class Tuple4Test {

        private final Tuple4<String, Integer, Long, Boolean> tuple =
            Tuple4.of("hello", 2026, 920L, true);

        @Test
        public void testElements() {
            assertEquals("hello", tuple.get0());
            assertEquals(2026, tuple.get1());
            assertEquals(920L, tuple.get2());
            assertEquals(true, tuple.get3());
        }

        @Test
        public void testEquals() {
            assertEquals(tuple, tuple);
            assertEquals(tuple, Tuple4.of("hello", 2026, 920L, true));
            assertNotEquals(tuple, Tuple4.of("world", 2026, 920L, true));
            assertNotEquals(tuple, Tuple4.of("hello", 2027, 920L, true));
            assertNotEquals(tuple, Tuple4.of("hello", 2026, 930L, true));
            assertNotEquals(tuple, Tuple4.of("hello", 2026, 920L, false));
            assertNotEquals(tuple, "[hello, 2026, 920, true]");
        }

        @Test
        public void testHashCode() {
            assertEquals(tuple.hashCode(), Tuple4.of("hello", 2026, 920L, true).hashCode());
            assertNotEquals(tuple.hashCode(), Tuple4.of("world", 2026, 920L, true).hashCode());
            assertNotEquals(tuple.hashCode(), Tuple4.of("hello", 2027, 920L, true).hashCode());
            assertNotEquals(tuple.hashCode(), Tuple4.of("hello", 2026, 930L, true).hashCode());
            assertNotEquals(tuple.hashCode(), Tuple4.of("hello", 2026, 920L, false).hashCode());
            assertNotEquals(tuple.hashCode(), Tuple4.of(2026, "hello", 920L, true).hashCode());
            assertNotEquals(tuple.hashCode(), Tuple4.of("hello", 920L, 2026, true).hashCode());
        }

        @Test
        public void testToString() {
            assertEquals("[hello, 2026, 920, true]", tuple.toString());
            assertEquals("[world, 2027, 920, true]", Tuple4.of("world", 2027, 920L, true).toString());
        }

        @Test
        public void testMutableElements() {
            MTuple4<String, Integer, Long, Boolean> mutable =
                MTuple4.of("hello", 2026, 920L, true);
            assertEquals("hello", mutable.get0());
            assertEquals(2026, mutable.get1());
            assertEquals(920L, mutable.get2());
            assertEquals(true, mutable.get3());
            assertSame(mutable, mutable.set0("world"));
            assertSame(mutable, mutable.set1(2027));
            assertSame(mutable, mutable.set2(930L));
            assertSame(mutable, mutable.set3(false));
            assertEquals("world", mutable.get0());
            assertEquals(2027, mutable.get1());
            assertEquals(930L, mutable.get2());
            assertEquals(false, mutable.get3());
            assertEquals(MTuple4.of("world", 2027, 930L, false), mutable);
            assertEquals("[world, 2027, 930, false]", mutable.toString());
        }

        @Test
        public void testClone() {
            MTuple4<String, Integer, Long, Boolean> mutable =
                MTuple4.of("hello", 2026, 920L, true);
            MTuple4<String, Integer, Long, Boolean> clone = mutable.clone();
            assertNotSame(mutable, clone);
            assertEquals(mutable, clone);
        }

        @Test
        public void testNewTuple() {
            MTuple4<String, Integer, Long, Boolean> empty = MTuple4.newTuple();
            assertNull(empty.get0());
            assertNull(empty.get1());
            assertNull(empty.get2());
            assertNull(empty.get3());
        }
    }

    @Nested
    public class Tuple5Test {

        private final Tuple5<String, Integer, Long, Boolean, Double> tuple =
            Tuple5.of("hello", 2026, 920L, true, 1.5);

        @Test
        public void testElements() {
            assertEquals("hello", tuple.get0());
            assertEquals(2026, tuple.get1());
            assertEquals(920L, tuple.get2());
            assertEquals(true, tuple.get3());
            assertEquals(1.5, tuple.get4());
        }

        @Test
        public void testEquals() {
            assertEquals(tuple, tuple);
            assertEquals(tuple, Tuple5.of("hello", 2026, 920L, true, 1.5));
            assertNotEquals(tuple, Tuple5.of("world", 2026, 920L, true, 1.5));
            assertNotEquals(tuple, Tuple5.of("hello", 2027, 920L, true, 1.5));
            assertNotEquals(tuple, Tuple5.of("hello", 2026, 930L, true, 1.5));
            assertNotEquals(tuple, Tuple5.of("hello", 2026, 920L, false, 1.5));
            assertNotEquals(tuple, Tuple5.of("hello", 2026, 920L, true, 2.5));
            assertNotEquals(tuple, "[hello, 2026, 920, true, 1.5]");
        }

        @Test
        public void testHashCode() {
            assertEquals(
                tuple.hashCode(), Tuple5.of("hello", 2026, 920L, true, 1.5).hashCode()
            );
        }

        @Test
        public void testToString() {
            assertEquals("[hello, 2026, 920, true, 1.5]", tuple.toString());
        }

        @Test
        public void testMutableElements() {
            MTuple5<String, Integer, Long, Boolean, Double> mutable =
                MTuple5.of("hello", 2026, 920L, true, 1.5);
            assertSame(mutable, mutable.set0("world"));
            assertEquals("world", mutable.get0());
            mutable.set1(2027).set2(930L).set3(false).set4(2.5);
            assertEquals("[world, 2027, 930, false, 2.5]", mutable.toString());
            assertEquals(MTuple5.of("world", 2027, 930L, false, 2.5), mutable.clone());
        }

        @Test
        public void testNewTuple() {
            MTuple5<String, Integer, Long, Boolean, Double> empty = MTuple5.newTuple();
            assertNull(empty.get0());
            assertNull(empty.get1());
            assertNull(empty.get2());
            assertNull(empty.get3());
            assertNull(empty.get4());
        }
    }

    @Nested
    public class TupleNTest {

        @Test
        public void testEmpty() {
            TupleN<String> empty = TupleN.of();
            assertEquals(0, empty.size());
            assertEquals("[]", empty.toString());
            assertEquals(0, empty.hashCode());
            assertEquals(TupleN.<String>of(), empty);
            assertThrows(IndexOutOfBoundsException.class, () -> empty.get(0));
            assertEquals(1, TupleN.of("hello").size());
        }

        @Test
        public void testElementsAndBounds() {
            TupleN<String> tuple = TupleN.of("hello", "world");
            assertEquals(2, tuple.size());
            assertEquals("hello", tuple.get(0));
            assertEquals("world", tuple.get(1));
            assertThrows(IndexOutOfBoundsException.class, () -> tuple.get(-1));
            assertThrows(IndexOutOfBoundsException.class, () -> tuple.get(2));
        }

        @Test
        public void testEquals() {
            TupleN<String> tuple = TupleN.of("hello", "world");
            assertEquals(tuple, tuple);
            assertEquals(TupleN.of("hello", "world"), tuple);
            assertNotEquals(TupleN.of("world", "hello"), tuple);
            assertNotEquals(TupleN.of("hello"), tuple);
            assertNotEquals(tuple, null);
            assertNotEquals(tuple, "[hello, world]");
        }

        @Test
        public void testHashCode() {
            TupleN<String> tuple = TupleN.of("hello", "world");
            assertEquals(tuple.hashCode(), TupleN.of("hello", "world").hashCode());
            assertNotEquals(
                TupleN.<Object>of("hello", null, 2026).hashCode(),
                TupleN.<Object>of("hello", null, 2027).hashCode()
            );
        }

        @Test
        public void testToString() {
            TupleN<String> tuple = TupleN.of("hello", "world");
            assertEquals("[hello, world]", tuple.toString());
            TupleN<String> nullable = TupleN.of("hello", null);
            assertNull(nullable.get(1));
            assertEquals("[hello, null]", nullable.toString());
            TupleN<Object> heterogeneous = TupleN.<Object>of("hello", 2026, null);
            assertNull(heterogeneous.get(2));
            assertEquals("[hello, 2026, null]", heterogeneous.toString());
        }

        @Test
        public void testDefensiveCopy() {
            Object[] source = {"hello", 2026};
            TupleN<Object> tuple = TupleN.of(source);
            String[] mutableSource = {"hello", "world"};
            MTupleN<String> mutable = MTupleN.of(mutableSource);
            source[0] = "changed";
            mutableSource[0] = "changed";
            assertEquals("hello", tuple.get(0));
            assertEquals("hello", mutable.get(0));
        }

        @Test
        public void testMutableElements() {
            MTupleN<Object> tuple = MTupleN.<Object>of("hello", 2026, null);
            assertEquals(3, tuple.size());
            assertEquals("hello", tuple.get(0));
            assertEquals(Integer.valueOf(2026), tuple.get(1));
            assertNull(tuple.get(2));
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

        @Test
        public void testMutableSubtypeRuntime() {
            Object[] source = new String[]{"hello", "world"};
            MTupleN<Object> tuple = MTupleN.of(source);
            tuple.set(0, 2026);
            assertEquals(Integer.valueOf(2026), tuple.get(0));
        }

        @Test
        public void testMutableClone() {
            MTupleN<String> original = MTupleN.of("hello", "world");
            MTupleN<String> clone = original.clone();
            assertNotSame(original, clone);
            assertEquals(original, clone);
            clone.set(0, "changed");
            assertEquals("hello", original.get(0));
            assertEquals("changed", clone.get(0));
            assertEquals("[changed, world]", clone.toString());

            MTupleN<String> empty = MTupleN.of();
            assertNotSame(empty, empty.clone());
            assertEquals(empty, empty.clone());
        }

        @Test
        public void testNewTuple() {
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
