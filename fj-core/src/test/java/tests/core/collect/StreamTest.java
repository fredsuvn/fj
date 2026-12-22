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
    public void testSupplier(Supplier<Object> supplier, Object[] expected) {
        for (Object value : expected) {
            assertEquals(value, supplier.get());
        }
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
        Supplier<String> emptyObjectSupplier = StreamKit.toSupplier(Stream.<String>empty());
        IntSupplier emptyIntSupplier = StreamKit.toSupplier(IntStream.empty());
        LongSupplier emptyLongSupplier = StreamKit.toSupplier(LongStream.empty());
        DoubleSupplier emptyDoubleSupplier = StreamKit.toSupplier(DoubleStream.empty());
        return Stream.of(
            Arguments.of((Supplier<Object>) objectSupplier::get, new Object[]{"1", "2", "3"}),
            Arguments.of((Supplier<Object>) () -> intSupplier.getAsInt(), new Object[]{1, 2, 3}),
            Arguments.of((Supplier<Object>) () -> longSupplier.getAsLong(), new Object[]{1L, 2L, 3L}),
            Arguments.of((Supplier<Object>) () -> doubleSupplier.getAsDouble(), new Object[]{1.0, 2.0, 3.0}),
            Arguments.of((Supplier<Object>) emptyObjectSupplier::get, new Object[0]),
            Arguments.of((Supplier<Object>) () -> emptyIntSupplier.getAsInt(), new Object[0]),
            Arguments.of((Supplier<Object>) () -> emptyLongSupplier.getAsLong(), new Object[0]),
            Arguments.of((Supplier<Object>) () -> emptyDoubleSupplier.getAsDouble(), new Object[0])
        );
    }
}
