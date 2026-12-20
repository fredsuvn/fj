package tests.core.base.lang;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import space.sunqian.fj.Fj;
import space.sunqian.fj.base.lang.EnumKit;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

public class EnumTest {

    @ParameterizedTest
    @MethodSource("enumNames")
    public void testFindEnumByName(String name, Sample expected) {
        assertEquals(expected, EnumKit.findEnum(Sample.class, name));
    }

    private static Stream<Arguments> enumNames() {
        return Stream.of(
            Arguments.of("A", Sample.A),
            Arguments.of("B", Sample.B),
            Arguments.of("C", Sample.C)
        );
    }

    @Test
    public void testFindEnumByUnknownName() {
        assertNull(EnumKit.findEnum(Sample.class, "D"));
    }

    @Test
    public void testFindEnumByNameWithNonEnumType() {
        assertNull(EnumKit.findEnum(Fj.as(String.class), "A"));
    }

    @ParameterizedTest
    @MethodSource("enumIndexes")
    public void testFindEnumByIndex(int index, Sample expected) {
        assertEquals(expected, EnumKit.findEnum(Sample.class, index));
    }

    private static Stream<Arguments> enumIndexes() {
        return Stream.of(
            Arguments.of(0, Sample.A),
            Arguments.of(1, Sample.B),
            Arguments.of(2, Sample.C)
        );
    }

    @ParameterizedTest
    @MethodSource("outOfBoundsIndexes")
    public void testFindEnumByOutOfBoundsIndex(int index, Sample expected) {
        assertEquals(expected, EnumKit.findEnum(Sample.class, index));
    }

    private static Stream<Arguments> outOfBoundsIndexes() {
        return Stream.of(
            Arguments.of(3, (Sample) null),
            Arguments.of(-1, (Sample) null)
        );
    }

    @Test
    public void testFindEnumByIndexWithNonEnumType() {
        assertNull(EnumKit.findEnum(Fj.as(String.class), 0));
    }

    enum Sample {
        A, B, C;
    }
}
