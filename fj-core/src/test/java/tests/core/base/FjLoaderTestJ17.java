package tests.core.base;

import internal.annotation.RequireJdk;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import space.sunqian.fj.base.FjLoader;
import space.sunqian.fj.base.exception.UnknownTypeException;
import space.sunqian.fj.base.system.JvmKit;
import space.sunqian.fj.object.bean.handlers.RecordMetaHandler;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@RequireJdk(17)
public class FjLoaderTestJ17 {

    @ParameterizedTest
    @MethodSource("selectedVersions")
    public void testLoadImplSelectsHighestVersion(int[] versions, String expected) {
        assertEquals(expected, FjLoader.loadImpl(PickService.class, versions).version());
    }

    private static Stream<Arguments> selectedVersions() {
        return Stream.of(
            Arguments.of(new int[]{9, 15}, "15"),
            Arguments.of(new int[]{15, 9}, "15"),
            Arguments.of(new int[]{9}, "9"),
            Arguments.of(new int[]{JvmKit.javaMajorVersion() + 1}, "8"),
            Arguments.of(new int[]{}, "8")
        );
    }

    @ParameterizedTest
    @MethodSource("unloadableSelections")
    public void testLoadImplDoesNotFallBack(Executable load, String expectedTypeName) {
        UnknownTypeException exception = assertThrows(UnknownTypeException.class, load);
        assertTrue(exception.getMessage().contains(expectedTypeName));
    }

    private static Stream<Arguments> unloadableSelections() {
        return Stream.of(
            Arguments.of(
                (Executable) () -> FjLoader.loadImpl(PickService.class, 17),
                "PickServiceImplByJ17"
            ),
            Arguments.of(
                (Executable) () -> FjLoader.loadImpl(BrokenService.class, 17),
                "BrokenServiceImplByJ17"
            )
        );
    }

    @Test
    public void testRecordMetaHandlerGetInstance() {
        assertSame(RecordMetaHandler.getInstance(), RecordMetaHandler.getInstance());
    }

    @ParameterizedTest
    @MethodSource("recordHandlerLoads")
    public void testTryLoadClassForRecordHandler(int minimumJdkVersion, Class<?> expected) {
        assertEquals(
            expected,
            FjLoader.tryLoadClass(RecordMetaHandler.class.getName(), minimumJdkVersion)
        );
    }

    private static Stream<Arguments> recordHandlerLoads() {
        return Stream.of(
            Arguments.of(16, RecordMetaHandler.class),
            Arguments.of(17, RecordMetaHandler.class),
            Arguments.of(JvmKit.javaMajorVersion() + 1, (Class<?>) null)
        );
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
