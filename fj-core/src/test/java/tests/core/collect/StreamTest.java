package tests.core.collect;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import space.sunqian.fj.collect.StreamKit;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.function.DoubleSupplier;
import java.util.function.IntSupplier;
import java.util.function.LongSupplier;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.DoubleStream;
import java.util.stream.IntStream;
import java.util.stream.LongStream;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class StreamTest {

    @ParameterizedTest
    @MethodSource("streamVarargsCases")
    public void testStreamVarargs(Object[] elements, List<Object> expected) {
        assertEquals(expected, StreamKit.stream(elements).collect(Collectors.toList()));
    }

    @ParameterizedTest
    @MethodSource("streamIterableCases")
    public void testStreamIterable(Iterable<Object> elements, List<Object> expected) {
        assertEquals(expected, StreamKit.stream(elements).collect(Collectors.toList()));
    }

    @ParameterizedTest
    @MethodSource("supplierCases")
    public void testSupplier(
        Supplier<Object> supplier, Object expected1, Object expected2, Object expected3
    ) {
        assertEquals(expected1, supplier.get());
        assertEquals(expected2, supplier.get());
        assertEquals(expected3, supplier.get());
        assertThrows(NoSuchElementException.class, supplier::get);
    }

    @ParameterizedTest
    @MethodSource("emptySupplierCases")
    public void testSupplierEmpty(Supplier<Object> supplier) {
        assertThrows(NoSuchElementException.class, supplier::get);
    }

    private static Stream<Arguments> streamVarargsCases() {
        return Stream.of(
            Arguments.of(new Object[]{1, 2, 3}, Arrays.asList(1, 2, 3)),
            Arguments.of(new Object[]{1, null, 3}, Arrays.asList(1, null, 3)),
            Arguments.of(new Object[0], Collections.emptyList())
        );
    }

    private static Stream<Arguments> streamIterableCases() {
        Iterable<Object> iterable = () -> Arrays.<Object>asList(1, 2, 3).iterator();
        Iterable<Object> emptyIterable = () -> Collections.<Object>emptyIterator();
        return Stream.of(
            Arguments.of(Arrays.asList(1, 2, 3), Arrays.asList(1, 2, 3)),
            Arguments.of(iterable, Arrays.asList(1, 2, 3)),
            Arguments.of(Collections.emptyList(), Collections.emptyList()),
            Arguments.of(emptyIterable, Collections.emptyList())
        );
    }

    private static Stream<Arguments> supplierCases() {
        Supplier<String> objectSupplier = StreamKit.toSupplier(StreamKit.stream("1", "2", "3"));
        IntSupplier intSupplier = StreamKit.toSupplier(IntStream.of(1, 2, 3));
        LongSupplier longSupplier = StreamKit.toSupplier(LongStream.of(1, 2, 3));
        DoubleSupplier doubleSupplier = StreamKit.toSupplier(DoubleStream.of(1, 2, 3));
        return Stream.of(
            Arguments.of((Supplier<Object>) objectSupplier::get, "1", "2", "3"),
            Arguments.of((Supplier<Object>) () -> intSupplier.getAsInt(), 1, 2, 3),
            Arguments.of((Supplier<Object>) () -> longSupplier.getAsLong(), 1L, 2L, 3L),
            Arguments.of((Supplier<Object>) () -> doubleSupplier.getAsDouble(), 1.0, 2.0, 3.0)
        );
    }

    private static Stream<Supplier<Object>> emptySupplierCases() {
        Supplier<String> objectSupplier = StreamKit.toSupplier(Stream.<String>empty());
        IntSupplier intSupplier = StreamKit.toSupplier(IntStream.empty());
        LongSupplier longSupplier = StreamKit.toSupplier(LongStream.empty());
        DoubleSupplier doubleSupplier = StreamKit.toSupplier(DoubleStream.empty());
        return Stream.of(
            (Supplier<Object>) objectSupplier::get,
            (Supplier<Object>) () -> intSupplier.getAsInt(),
            (Supplier<Object>) () -> longSupplier.getAsLong(),
            (Supplier<Object>) () -> doubleSupplier.getAsDouble()
        );
    }
}
