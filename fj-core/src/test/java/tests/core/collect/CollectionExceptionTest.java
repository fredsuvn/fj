package tests.core.collect;

import org.junit.jupiter.api.Test;
import space.sunqian.fj.collect.CollectionException;

import static org.junit.jupiter.api.Assertions.assertThrows;

public class CollectionExceptionTest {

    @Test
    public void testCollectionExceptionConstructors() {
        assertThrows(CollectionException.class, () -> {
            throw new CollectionException();
        });
        assertThrows(CollectionException.class, () -> {
            throw new CollectionException("");
        });
        assertThrows(CollectionException.class, () -> {
            throw new CollectionException("", new RuntimeException());
        });
        assertThrows(CollectionException.class, () -> {
            throw new CollectionException(new RuntimeException());
        });
    }
}
