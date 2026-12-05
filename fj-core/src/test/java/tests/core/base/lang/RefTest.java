package tests.core.base.lang;

import org.junit.jupiter.api.Test;
import space.sunqian.fj.base.lang.MRef;
import space.sunqian.fj.base.lang.Ref;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

public class RefTest {

    @Test
    public void testRef() {
        Ref<String> ref = Ref.of("foo");
        assertEquals("foo", ref.get());
        assertNull(Ref.ofNull().get());
        assertEquals("[foo]", ref.toString());
    }

    @Test
    public void testRefEquality() {
        Ref<String> ref = Ref.of("foo");
        assertEquals(ref, ref);
        assertEquals(Ref.of("foo"), Ref.of("foo"));
        assertEquals(Ref.of("foo").hashCode(), Ref.of("foo").hashCode());
        assertNotEquals(Ref.of("foo"), Ref.of("bar"));
        assertNotEquals(Ref.of("foo"), "foo");
        assertNotEquals(Ref.of("foo"), Ref.ofNull());
    }

    @Test
    public void testMRef() {
        MRef<String> ref = MRef.of("foo");
        assertEquals("foo", ref.get());
        assertSame(ref, ref.set("bar"));
        assertEquals("bar", ref.get());
        assertSame(ref, ref.clear());
        assertNull(ref.get());
    }

    @Test
    public void testMRefAsRef() {
        MRef<String> mutable = MRef.of("foo");
        Ref<String> readOnly = mutable;
        mutable.set("bar");
        assertEquals("bar", readOnly.get());
        assertEquals(readOnly, mutable);
        assertEquals(mutable, readOnly);
    }

    @Test
    public void testMRefClone() {
        MRef<String> ref = MRef.of("foo");
        MRef<String> clone = ref.clone();
        assertNotSame(ref, clone);
        assertEquals(ref, clone);
        clone.set("bar");
        assertEquals("foo", ref.get());
        assertEquals("bar", clone.get());
    }
}
