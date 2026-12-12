package tests.core.collect;

import space.sunqian.fj.collect.ArrayKit;
import space.sunqian.fj.reflect.TypeRef;

import org.junit.jupiter.api.Test;
import space.sunqian.fj.collect.ListKit;

import java.lang.reflect.Type;
import java.util.AbstractList;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.LinkedList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class ListTest {

    @Test
    public void testNewList() {
        assertEquals(ListKit.toArrayList(1, 2, 3), Arrays.asList(1, 2, 3));
        assertEquals(ArrayList.class, ListKit.toArrayList(1, 2, 3).getClass());
        assertEquals(ListKit.toLinkedList(1, 2, 3), Arrays.asList(1, 2, 3));
        assertEquals(LinkedList.class, ListKit.toLinkedList(1, 2, 3).getClass());

        // newList
        assertInstanceOf(ArrayList.class, ListKit.newList(Iterable.class, 10));
        assertInstanceOf(ArrayList.class, ListKit.newList(Collection.class, 10));
        assertInstanceOf(ArrayList.class, ListKit.newList(List.class, 10));
        assertInstanceOf(ArrayList.class, ListKit.newList(AbstractList.class, 10));
        assertInstanceOf(ArrayList.class, ListKit.newList(ArrayList.class, 10));
        assertInstanceOf(LinkedList.class, ListKit.newList(LinkedList.class, 10));
        assertInstanceOf(CopyOnWriteArrayList.class, ListKit.newList(CopyOnWriteArrayList.class, 10));
        assertNull(ListKit.newList(Object.class, 10));
        assertInstanceOf(ArrayList.class, ListKit.newList(new TypeRef<ArrayList<String>>() {}.type(), 10));
        assertThrows(IllegalArgumentException.class, () -> ListKit.newList(ArrayList.class, -1));
        assertNull(ListKit.newList(new Type() {}, 10));
    }

    @Test
    public void testToList() {
        {
            String[] array = {"a", "b"};
            List<String> list = ListKit.toList(array);
            array[0] = "c";
            assertEquals("a", list.get(0));
            assertThrows(UnsupportedOperationException.class, () -> list.set(0, "d"));
        }

        List<Integer> list = Arrays.asList(1, 2, 3);
        assertEquals(ListKit.toList(list), list);
        assertNotSame(ListKit.toList(list), list);
        assertThrows(UnsupportedOperationException.class, () -> ListKit.toList(list).set(0, 10));

        assertEquals(ListKit.toArrayList(list), list);
        assertNotSame(ListKit.toArrayList(list), list);
        assertEquals(ArrayList.class, ListKit.toArrayList(list).getClass());
        assertEquals(ListKit.toArrayList(list::iterator), list);
        assertNotSame(ListKit.toArrayList(list::iterator), list);
        assertEquals(ArrayList.class, ListKit.toArrayList(list::iterator).getClass());

        assertEquals(ListKit.toLinkedList(list), list);
        assertNotSame(ListKit.toLinkedList(list), list);
        assertEquals(LinkedList.class, ListKit.toLinkedList(list).getClass());
        assertEquals(ListKit.toLinkedList(list::iterator), list);
        assertNotSame(ListKit.toLinkedList(list::iterator), list);
        assertEquals(LinkedList.class, ListKit.toLinkedList(list::iterator).getClass());
    }

    @Test
    public void testCompositeView() {
        List<Integer> list123 = ListKit.toArrayList(1, 2, 3);
        List<Integer> list456 = ListKit.toArrayList(4, 5, 6);
        List<Integer> list789 = ListKit.toArrayList(7, 8, 9);
        List<Integer> arraysView = ListKit.compositeView(list123, list456, list789);
        List<Integer> listsView = ListKit.compositeView(Arrays.asList(list123, list456, list789));
        assertEquals(ArrayKit.intList(1, 2, 3, 4, 5, 6, 7, 8, 9), arraysView);
        assertEquals(ArrayKit.intList(1, 2, 3, 4, 5, 6, 7, 8, 9), listsView);
        list456.set(1, 10);
        assertEquals(ArrayKit.intList(1, 2, 3, 4, 10, 6, 7, 8, 9), arraysView);
        assertEquals(ArrayKit.intList(1, 2, 3, 4, 10, 6, 7, 8, 9), listsView);
        arraysView.replaceAll(integer -> integer + 1);
        assertEquals(ArrayKit.intList(2, 3, 4, 5, 11, 7, 8, 9, 10), arraysView);
        assertEquals(ArrayKit.intList(2, 3, 4), list123);
        assertEquals(ArrayKit.intList(5, 11, 7), list456);
        assertEquals(ArrayKit.intList(8, 9, 10), list789);
        listsView.replaceAll(integer -> integer + 1);
        assertEquals(ArrayKit.intList(3, 4, 5, 6, 12, 8, 9, 10, 11), listsView);
        assertEquals(ArrayKit.intList(3, 4, 5), list123);
        assertEquals(ArrayKit.intList(6, 12, 8), list456);
        assertEquals(ArrayKit.intList(9, 10, 11), list789);
        // exception
        assertThrows(IndexOutOfBoundsException.class, () -> arraysView.set(-1, 10));
        assertThrows(IndexOutOfBoundsException.class, () -> arraysView.set(100, 10));
        assertThrows(IndexOutOfBoundsException.class, () -> listsView.set(-1, 10));
        assertThrows(IndexOutOfBoundsException.class, () -> listsView.set(100, 10));
    }
}
