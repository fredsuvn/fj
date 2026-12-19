package tests.core.base;

import internal.annotation.RequireJdk;
import org.junit.jupiter.api.Test;
import space.sunqian.fj.base.FjLoader;
import space.sunqian.fj.base.exception.UnknownTypeException;
import space.sunqian.fj.object.bean.handlers.RecordMetaHandler;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@RequireJdk(17)
public class FjLoaderTestJ17 {

    @Test
    public void testLoadImplSelectsHighestVersion() {
        {
            // the highest listed version not newer than the current JDK wins
            assertEquals("15", FjLoader.loadImpl(PickService.class, 9, 15).version());
            assertEquals("15", FjLoader.loadImpl(PickService.class, 15, 9).version());
        }
        {
            // only listed versions are considered
            assertEquals("9", FjLoader.loadImpl(PickService.class, 9).version());
        }
        {
            // versions newer than the current JDK do not apply
            assertEquals("8", FjLoader.loadImpl(PickService.class, 18).version());
            assertEquals("8", FjLoader.loadImpl(PickService.class).version());
        }
    }

    @Test
    public void testLoadImplDoesNotFallBack() {
        {
            // the selected version has no implementation class
            UnknownTypeException exception = assertThrows(
                UnknownTypeException.class,
                () -> FjLoader.loadImpl(PickService.class, 17)
            );
            assertTrue(exception.getMessage().contains("PickServiceImplByJ17"));
        }
        {
            // the selected implementation is invalid; the base implementation is not used
            assertThrows(
                UnknownTypeException.class,
                () -> FjLoader.loadImpl(BrokenService.class, 17)
            );
        }
    }

    @Test
    public void testTryLoadClassForRecordHandler() {
        assertSame(RecordMetaHandler.getInstance(), RecordMetaHandler.getInstance());
        assertEquals(
            RecordMetaHandler.class,
            FjLoader.tryLoadClass(RecordMetaHandler.class.getName(), 16)
        );
        assertEquals(
            RecordMetaHandler.class,
            FjLoader.tryLoadClass(RecordMetaHandler.class.getName(), 17)
        );
        assertNull(FjLoader.tryLoadClass(RecordMetaHandler.class.getName(), 18));
    }

    private interface PickService {
        String version();
    }

    private enum PickServiceImpl implements PickService {
        INST;

        @Override
        public String version() {
            return "8";
        }
    }

    private enum PickServiceImplByJ9 implements PickService {
        INST;

        @Override
        public String version() {
            return "9";
        }
    }

    private enum PickServiceImplByJ15 implements PickService {
        INST;

        @Override
        public String version() {
            return "15";
        }
    }

    private interface BrokenService {
        String version();
    }

    private enum BrokenServiceImpl implements BrokenService {
        INST;

        @Override
        public String version() {
            return "8";
        }
    }

    private enum BrokenServiceImplByJ17 {
        INST
    }
}
