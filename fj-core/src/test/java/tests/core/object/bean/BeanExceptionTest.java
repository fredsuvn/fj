package tests.core.object.bean;

import org.junit.jupiter.api.Test;
import space.sunqian.fj.object.bean.BeanException;

import static org.junit.jupiter.api.Assertions.assertThrows;

public class BeanExceptionTest {

    @Test
    public void testDataMetaExceptionConstructors() {
        assertThrows(BeanException.class, () -> {throw new BeanException();});
        assertThrows(BeanException.class, () -> {throw new BeanException("");});
        assertThrows(BeanException.class, () -> {throw new BeanException("", new RuntimeException());});
        assertThrows(BeanException.class, () -> {throw new BeanException(new RuntimeException());});
        assertThrows(BeanException.class, () -> {throw new BeanException(Object.class);});
        assertThrows(BeanException.class, () -> {
            throw new BeanException(Object.class, new RuntimeException());
        });
    }
}