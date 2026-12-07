package tests.core.collect;

import org.junit.jupiter.api.Test;
import space.sunqian.fj.Fj;
import space.sunqian.fj.collect.CollectKit;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Enumeration;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Vector;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class CollectTest {

    @Test
    public void testIsEmpty() {
        {
            // null
            assertTrue(CollectKit.isEmpty((Iterable<?>) null));
        }
        {
            // empty collection
            assertTrue(CollectKit.isEmpty(Collections.emptyList()));
        }
        {
            // non-empty collection
            assertFalse(CollectKit.isEmpty(Arrays.asList(1, 2, 3)));
        }
        {
            // empty iterable
            assertTrue(CollectKit.isEmpty(() -> new Iterator<Object>() {
                @Override
                public boolean hasNext() {
                    return false;
                }

                @Override
                public Object next() {
                    return null;
                }
            }));
        }
        {
            // non-empty iterable
            assertFalse(CollectKit.isEmpty(() -> new Iterator<Object>() {
                @Override
                public boolean hasNext() {
                    return true;
                }

                @Override
                public Object next() {
                    return 1;
                }
            }));
        }
    }

    @Test
    public void testToArray() {
        {
            // collection
            assertArrayEquals(Arrays.asList(1, 2, 3).toArray(), CollectKit.toArray(Arrays.asList(1, 2, 3)));
        }
        {
            // collection with component type
            assertArrayEquals(
                Arrays.asList(1, 2, 3).toArray(new Integer[0]),
                CollectKit.toArray(Arrays.asList(1, 2, 3), Integer.class)
            );
        }
        {
            // iterable
            assertArrayEquals(
                Arrays.asList(1, 2, 3).toArray(),
                CollectKit.toArray(() -> Fj.as(Arrays.asList(1, 2, 3).iterator()))
            );
        }
        {
            // iterable with component type
            assertArrayEquals(
                Arrays.asList(1, 2, 3).toArray(new Integer[0]),
                CollectKit.toArray(() -> Fj.as(Arrays.asList(1, 2, 3).iterator()), Integer.class)
            );
        }
    }

    @Test
    public void testAddAll() {
        {
            // varargs
            assertEquals(Arrays.asList(1, 2, 3), CollectKit.addAll(new ArrayList<>(), 1, 2, 3));
        }
        {
            // collection
            assertEquals(Arrays.asList(1, 2, 3), CollectKit.addAll(new ArrayList<>(), Arrays.asList(1, 2, 3)));
        }
        {
            // iterable
            assertEquals(
                Arrays.asList(1, 2, 3),
                CollectKit.addAll(new ArrayList<>(), () -> Arrays.asList(1, 2, 3).iterator())
            );
        }
    }

    @Test
    public void testAsEnumeration() {
        Iterator<Integer> iterator = Arrays.asList(1, 2, 3).iterator();
        Enumeration<Integer> enumeration = CollectKit.asEnumeration(iterator);
        assertTrue(enumeration.hasMoreElements());
        assertEquals(1, enumeration.nextElement());
        assertTrue(enumeration.hasMoreElements());
        assertEquals(2, enumeration.nextElement());
        assertTrue(enumeration.hasMoreElements());
        assertEquals(3, enumeration.nextElement());
        assertFalse(enumeration.hasMoreElements());
        assertThrows(NoSuchElementException.class, enumeration::nextElement);
    }

    @Test
    public void testAsIterator() {
        Vector<Integer> vector = new Vector<>();
        vector.add(1);
        vector.add(2);
        vector.add(3);
        Iterator<Integer> iterator = CollectKit.asIterator(vector.elements());
        assertTrue(iterator.hasNext());
        assertEquals(1, iterator.next());
        assertTrue(iterator.hasNext());
        assertEquals(2, iterator.next());
        assertTrue(iterator.hasNext());
        assertEquals(3, iterator.next());
        assertFalse(iterator.hasNext());
        assertThrows(NoSuchElementException.class, iterator::next);
    }
}
