package tests.core.base.string;

import internal.test.throwing.ThrowingAppender;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.OutParam;
import space.sunqian.fj.base.exception.FjRuntimeException;
import space.sunqian.fj.base.lang.Range;
import space.sunqian.fj.base.string.NameFormatException;
import space.sunqian.fj.base.string.NameFormatter;
import space.sunqian.fj.base.string.NameMapper;

import java.util.Locale;
import java.util.function.Consumer;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class NameTest {

    private static final NameFormatter.Appender UPPER_APPENDER = (dst, origin, range, index) ->
        dst.append(origin.subSequence(range.startIndex(), range.endIndex()).toString().toUpperCase(Locale.ROOT));
    private static final NameFormatter.Appender INDEX_APPENDER = (dst, origin, range, index) ->
        dst.append(origin, range.startIndex(), range.endIndex()).append(Integer.toString(index));

    @ParameterizedTest
    @MethodSource("fileNamingParses")
    public void testFileNamingParse(String name, String[] expected) {
        assertArrayEquals(expected, NameFormatter.fileNaming().parse(name));
    }

    private static Stream<Arguments> fileNamingParses() {
        return Stream.of(
            Arguments.of("a.b.c", new String[]{"a.b", "c"}),
            Arguments.of("a.b", new String[]{"a", "b"}),
            Arguments.of("a", new String[]{"a"}),
            Arguments.of("a.", new String[]{"a."}),
            Arguments.of(".", new String[]{"."}),
            Arguments.of("", new String[]{""}),
            Arguments.of("..a", new String[]{".", "a"})
        );
    }

    @ParameterizedTest
    @MethodSource("fileNamingWordFormats")
    public void testFileNamingFormatWords(String[] words, String expected) {
        assertEquals(expected, NameFormatter.fileNaming().format(words));
    }

    private static Stream<Arguments> fileNamingWordFormats() {
        return Stream.of(
            Arguments.of(new String[]{"a", "b", "c"}, "ab.c"),
            Arguments.of(new String[]{"a", "b"}, "a.b"),
            Arguments.of(new String[]{"a"}, "a"),
            Arguments.of(new String[]{""}, ""),
            Arguments.of(new String[0], "")
        );
    }

    @ParameterizedTest
    @MethodSource("fileNamingSpanFormats")
    public void testFileNamingFormatSpans(String origin, Range[] spans, String expected) {
        assertEquals(expected, NameFormatter.fileNaming().format(origin, spans));
    }

    private static Stream<Arguments> fileNamingSpanFormats() {
        return Stream.of(
            Arguments.of(
                "abc",
                new Range[]{Range.of(0, 1), Range.of(1, 2), Range.of(2, 3)},
                "ab.c"
            ),
            Arguments.of("abc", new Range[0], "")
        );
    }

    @ParameterizedTest
    @MethodSource("delimiterParses")
    public void testDelimiterParse(String delimiter, String name, String[] expected) {
        assertArrayEquals(expected, NameFormatter.delimiter(delimiter).parse(name));
    }

    private static Stream<Arguments> delimiterParses() {
        return Stream.of(
            // single-character delimiter
            Arguments.of("-", "a-b-c", new String[]{"a", "b", "c"}),
            Arguments.of("-", "a-b", new String[]{"a", "b"}),
            Arguments.of("-", "a-b-", new String[]{"a", "b", ""}),
            Arguments.of("-", "-a-b-", new String[]{"", "a", "b", ""}),
            Arguments.of("-", "-", new String[]{"", ""}),
            Arguments.of("-", "a", new String[]{"a"}),
            Arguments.of("-", "", new String[]{""}),
            // multi-character delimiter
            Arguments.of("--", "a--b--c", new String[]{"a", "b", "c"}),
            Arguments.of("--", "a--b", new String[]{"a", "b"}),
            Arguments.of("--", "a--b--", new String[]{"a", "b", ""}),
            Arguments.of("--", "--a--b--", new String[]{"", "a", "b", ""}),
            Arguments.of("--", "--", new String[]{"", ""}),
            Arguments.of("--", "a", new String[]{"a"}),
            Arguments.of("--", "", new String[]{""}),
            Arguments.of("--", "-", new String[]{"-"}),
            Arguments.of("--", "a--b-c", new String[]{"a", "b-c"})
        );
    }

    @ParameterizedTest
    @MethodSource("emptyDelimiterFactories")
    public void testDelimiterRejectsEmptyDelimiter(Executable factory) {
        assertThrows(IllegalArgumentException.class, factory);
    }

    private static Stream<Executable> emptyDelimiterFactories() {
        return Stream.of(
            () -> NameFormatter.delimiter(""),
            () -> NameFormatter.delimiter("", true),
            () -> NameFormatter.delimiter("", NameFormatter.simpleAppender()),
            () -> NameFormatter.delimiter(new StringBuilder())
        );
    }

    @ParameterizedTest
    @MethodSource("delimiterWordFormats")
    public void testDelimiterFormatWords(NameFormatter formatter, String[] words, String expected) {
        assertEquals(expected, formatter.format(words));
    }

    private static Stream<Arguments> delimiterWordFormats() {
        return Stream.of(
            Arguments.of(NameFormatter.delimiter("-"), new String[]{"a", "b", "c"}, "a-b-c"),
            Arguments.of(NameFormatter.delimiter("-"), new String[]{"a", "b"}, "a-b"),
            Arguments.of(NameFormatter.delimiter("-"), new String[]{"a"}, "a"),
            Arguments.of(NameFormatter.delimiter("-"), new String[]{""}, ""),
            Arguments.of(NameFormatter.delimiter("-"), new String[0], ""),
            Arguments.of(NameFormatter.delimiter("-", true), new String[]{"Some", "Name"}, "some-name"),
            Arguments.of(NameFormatter.delimiter("_", false), new String[]{"some", "name"}, "SOME_NAME"),
            Arguments.of(
                NameFormatter.delimiter("-", UPPER_APPENDER),
                new String[]{"some", "name"},
                "SOME-NAME"
            ),
            Arguments.of(
                NameFormatter.delimiter("-", INDEX_APPENDER),
                new String[]{"some", "name"},
                "some0-name1"
            )
        );
    }

    @ParameterizedTest
    @MethodSource("delimiterSpanFormats")
    public void testDelimiterFormatSpans(String origin, Range[] spans, String expected) {
        assertEquals(expected, NameFormatter.delimiter("-").format(origin, spans));
    }

    private static Stream<Arguments> delimiterSpanFormats() {
        return Stream.of(
            Arguments.of(
                "abc",
                new Range[]{Range.of(0, 1), Range.of(1, 2), Range.of(2, 3)},
                "a-b-c"
            ),
            Arguments.of(
                "abc",
                new Range[]{Range.of(0, 1), Range.of(1, 2), Range.of(2, 2), Range.of(2, 3)},
                "a-b--c"
            ),
            Arguments.of("abc", new Range[0], "")
        );
    }

    @Test
    public void testDelimiterCapturesDelimiter() {
        StringBuilder delimiter = new StringBuilder("-");
        NameFormatter formatter = NameFormatter.delimiter(delimiter);
        delimiter.setLength(0);
        assertEquals("a-b", formatter.format("a", "b"));
        assertEquals("a-b", formatter.format("a-b", new Range[]{Range.of(0, 1), Range.of(2, 3)}));
        assertArrayEquals(new String[]{"a", "b"}, formatter.parse("a-b"));
        delimiter.append("--");
        assertEquals("a-b", formatter.format("a", "b"));
        assertArrayEquals(new String[]{"a", "b"}, formatter.parse("a-b"));
    }

    @ParameterizedTest
    @MethodSource("localeRootFormats")
    public void testDelimiterCaseConversionUsesLocaleRoot(
        NameFormatter formatter, String[] words, String expected
    ) {
        Locale original = Locale.getDefault();
        try {
            Locale.setDefault(Locale.forLanguageTag("tr-TR"));
            assertEquals(expected, formatter.format(words));
        } finally {
            Locale.setDefault(original);
        }
    }

    private static Stream<Arguments> localeRootFormats() {
        return Stream.of(
            Arguments.of(NameFormatter.delimiter("-", true), new String[]{"A", "I"}, "a-i"),
            Arguments.of(NameFormatter.delimiter("-", false), new String[]{"a", "i"}, "A-I")
        );
    }

    @ParameterizedTest
    @MethodSource("camelParses")
    public void testCamelParse(NameFormatter formatter, String name, String[] expected) {
        assertArrayEquals(expected, formatter.parse(name));
    }

    private static Stream<Arguments> camelParses() {
        return Stream.of(NameFormatter.lowerCamel(), NameFormatter.upperCamel())
            .flatMap(formatter -> Stream.of(
                Arguments.of(formatter, "aBc", new String[]{"a", "Bc"}),
                Arguments.of(formatter, "aBcD", new String[]{"a", "Bc", "D"}),
                Arguments.of(formatter, "aBcDe", new String[]{"a", "Bc", "De"}),
                Arguments.of(formatter, "aBcD0", new String[]{"a", "Bc", "D", "0"}),
                Arguments.of(formatter, "aBcDe0", new String[]{"a", "Bc", "De", "0"}),
                Arguments.of(formatter, "0aBcDe0", new String[]{"0", "a", "Bc", "De", "0"}),
                Arguments.of(formatter, "01aaBcDe0", new String[]{"01", "aa", "Bc", "De", "0"}),
                Arguments.of(formatter, "01AABcDe0", new String[]{"01", "AA", "Bc", "De", "0"}),
                Arguments.of(formatter, "01AaBcDe0", new String[]{"01", "Aa", "Bc", "De", "0"}),
                Arguments.of(formatter, "AaBcDe0", new String[]{"Aa", "Bc", "De", "0"}),
                Arguments.of(formatter, "AABcDe0", new String[]{"AA", "Bc", "De", "0"}),
                Arguments.of(formatter, "AA0BcDe0", new String[]{"AA", "0", "Bc", "De", "0"}),
                Arguments.of(formatter, "AA00BcDe0", new String[]{"AA", "00", "Bc", "De", "0"}),
                Arguments.of(formatter, "AA中BcDe0", new String[]{"AA", "中", "Bc", "De", "0"}),
                Arguments.of(formatter, "AA0中BcDe0", new String[]{"AA", "0", "中", "Bc", "De", "0"}),
                Arguments.of(formatter, "AA0中BcDe中", new String[]{"AA", "0", "中", "Bc", "De", "中"}),
                Arguments.of(
                    formatter,
                    "AaBcDe/中01AabBb12345abcde",
                    new String[]{"Aa", "Bc", "De", "/中", "01", "Aab", "Bb", "12345", "abcde"}
                ),
                Arguments.of(formatter, "ABc", new String[]{"A", "Bc"}),
                Arguments.of(formatter, "AaBcDe", new String[]{"Aa", "Bc", "De"}),
                Arguments.of(formatter, "", new String[]{""}),
                Arguments.of(formatter, "a", new String[]{"a"}),
                Arguments.of(formatter, "A", new String[]{"A"}),
                Arguments.of(formatter, "0", new String[]{"0"}),
                Arguments.of(formatter, "中", new String[]{"中"}),
                Arguments.of(formatter, "0中a", new String[]{"0", "中", "a"})
            ));
    }

    @ParameterizedTest
    @MethodSource("camelWordFormats")
    public void testCamelFormatWords(NameFormatter formatter, String[] words, String expected) {
        assertEquals(expected, formatter.format(words));
    }

    private static Stream<Arguments> camelWordFormats() {
        NameFormatter upperCamel = NameFormatter.upperCamel();
        NameFormatter lowerCamel = NameFormatter.lowerCamel();
        return Stream.of(
            Arguments.of(upperCamel, new String[]{"aa", "b", "cc"}, "AaBCc"),
            Arguments.of(upperCamel, new String[]{"aa", "BB", "cc"}, "AaBBCc"),
            Arguments.of(upperCamel, new String[]{"a", "b"}, "AB"),
            Arguments.of(upperCamel, new String[]{"a"}, "A"),
            Arguments.of(upperCamel, new String[]{""}, ""),
            Arguments.of(upperCamel, new String[0], ""),
            Arguments.of(lowerCamel, new String[]{"aa", "b", "cc"}, "aaBCc"),
            Arguments.of(lowerCamel, new String[]{"aa", "BB", "cc"}, "aaBBCc"),
            Arguments.of(lowerCamel, new String[]{"a", "b"}, "aB"),
            Arguments.of(lowerCamel, new String[]{"a"}, "a"),
            Arguments.of(lowerCamel, new String[]{""}, ""),
            Arguments.of(lowerCamel, new String[0], "")
        );
    }

    @ParameterizedTest
    @MethodSource("camelSpanFormats")
    public void testCamelFormatSpans(
        NameFormatter formatter, String origin, Range[] spans, String expected
    ) {
        assertEquals(expected, formatter.format(origin, spans));
    }

    private static Stream<Arguments> camelSpanFormats() {
        NameFormatter upperCamel = NameFormatter.upperCamel();
        NameFormatter lowerCamel = NameFormatter.lowerCamel();
        return Stream.of(
            Arguments.of(
                upperCamel,
                "someName",
                new Range[]{Range.of(0, 4), Range.of(4, 8)},
                "SomeName"
            ),
            Arguments.of(
                upperCamel,
                "someName",
                new Range[]{Range.of(0, 4), Range.of(4, 4), Range.of(4, 8)},
                "SomeName"
            ),
            Arguments.of(
                upperCamel,
                "SOMEName",
                new Range[]{Range.of(0, 4), Range.of(4, 8)},
                "SOMEName"
            ),
            Arguments.of(
                upperCamel,
                "SOMENAME",
                new Range[]{Range.of(0, 4), Range.of(4, 8)},
                "SOMENAME"
            ),
            Arguments.of(upperCamel, "someName", new Range[]{Range.of(0, 8)}, "SomeName"),
            Arguments.of(upperCamel, "someName", new Range[0], ""),
            Arguments.of(
                lowerCamel,
                "someName",
                new Range[]{Range.of(0, 4), Range.of(4, 8)},
                "someName"
            ),
            Arguments.of(
                lowerCamel,
                "someName",
                new Range[]{Range.of(0, 4), Range.of(4, 4), Range.of(4, 8)},
                "someName"
            ),
            Arguments.of(
                lowerCamel,
                "SOMEName",
                new Range[]{Range.of(0, 4), Range.of(4, 8)},
                "SOMEName"
            ),
            Arguments.of(
                lowerCamel,
                "SOMENAME",
                new Range[]{Range.of(0, 4), Range.of(4, 8)},
                "SOMENAME"
            ),
            Arguments.of(lowerCamel, "someName", new Range[]{Range.of(0, 8)}, "someName"),
            Arguments.of(lowerCamel, "someName", new Range[0], "")
        );
    }

    @ParameterizedTest
    @MethodSource("formatConversions")
    public void testFormatConversion(
        NameFormatter source, String origin, NameFormatter target, String expected
    ) {
        assertEquals(expected, source.format(origin, target));
    }

    private static Stream<Arguments> formatConversions() {
        NameFormatter lowerCamel = NameFormatter.lowerCamel();
        NameFormatter upperCamel = NameFormatter.upperCamel();
        NameFormatter delimiter = NameFormatter.delimiter("-");
        NameFormatter delimiterLower = NameFormatter.delimiter("-", true);
        NameFormatter delimiterUpper = NameFormatter.delimiter("_", false);
        NameFormatter delimiterCustom = NameFormatter.delimiter("-", UPPER_APPENDER);
        NameFormatter fileNaming = NameFormatter.fileNaming();
        NameFormatter separateLowerCamel = NameFormatter.lowerCamel();
        NameFormatter separateDelimiterLower = NameFormatter.delimiter("-", true);
        NameFormatter separateFileNaming = NameFormatter.fileNaming();
        return Stream.of(
            Arguments.of(lowerCamel, "someName", upperCamel, "SomeName"),
            Arguments.of(lowerCamel, "someName", delimiter, "some-Name"),
            Arguments.of(lowerCamel, "someName", delimiterLower, "some-name"),
            Arguments.of(lowerCamel, "someName", delimiterUpper, "SOME_NAME"),
            Arguments.of(lowerCamel, "someName", delimiterCustom, "SOME-NAME"),
            Arguments.of(upperCamel, "someName", lowerCamel, "someName"),
            Arguments.of(upperCamel, "SomeName", lowerCamel, "someName"),
            Arguments.of(upperCamel, "SOMEName", lowerCamel, "SOMEName"),
            Arguments.of(delimiter, "a-b-c", NameFormatter.delimiter("."), "a.b.c"),
            Arguments.of(delimiter, "a-b", NameFormatter.delimiter("."), "a.b"),
            Arguments.of(delimiter, "a", NameFormatter.delimiter("."), "a"),
            Arguments.of(lowerCamel, "SomeName", lowerCamel, "someName"),
            Arguments.of(delimiterLower, "Some-Name", delimiterLower, "some-name"),
            Arguments.of(lowerCamel, "SomeName", separateLowerCamel, "someName"),
            Arguments.of(delimiterLower, "Some-Name", separateDelimiterLower, "some-name"),
            Arguments.of(fileNaming, "a.b.c", separateFileNaming, "a.b.c"),
            Arguments.of(fileNaming, "a.b", separateFileNaming, "a.b"),
            Arguments.of(fileNaming, "a", separateFileNaming, "a"),
            Arguments.of(fileNaming, "", fileNaming, ""),
            Arguments.of(delimiter, "", delimiter, ""),
            Arguments.of(upperCamel, "", upperCamel, ""),
            Arguments.of(lowerCamel, "", lowerCamel, "")
        );
    }

    @ParameterizedTest
    @MethodSource("appenderFailures")
    public void testFormatWrapsAppenderException(Executable formatting) {
        assertThrows(NameFormatException.class, formatting);
    }

    private static Stream<Executable> appenderFailures() {
        NameFormatter fileNaming = NameFormatter.fileNaming();
        NameFormatter delimiter = NameFormatter.delimiter("-");
        NameFormatter upperCamel = NameFormatter.upperCamel();
        NameFormatter lowerCamel = NameFormatter.lowerCamel();
        NameFormatter failingAppender = NameFormatter.delimiter("-", (dst, origin, range, index) -> {
            throw new Exception();
        });
        return Stream.of(
            () -> fileNaming.format(new String[]{"a"}, new ThrowingAppender()),
            () -> fileNaming.format("a", new Range[]{Range.of(0, 1)}, new ThrowingAppender()),
            () -> delimiter.format(new String[]{"a"}, new ThrowingAppender()),
            () -> delimiter.format("a", new Range[]{Range.of(0, 1)}, new ThrowingAppender()),
            () -> upperCamel.format(new String[]{"a"}, new ThrowingAppender()),
            () -> upperCamel.format("a", new Range[]{Range.of(0, 1)}, new ThrowingAppender()),
            () -> lowerCamel.format(new String[]{"a"}, new ThrowingAppender()),
            () -> lowerCamel.format("a", new Range[]{Range.of(0, 1)}, new ThrowingAppender()),
            () -> failingAppender.format("a", "b")
        );
    }

    @ParameterizedTest
    @MethodSource("partialFormats")
    public void testFormatFailureLeavesDestinationUnchanged(Consumer<StringBuilder> formatting) {
        StringBuilder destination = new StringBuilder();
        assertThrows(NameFormatException.class, () -> formatting.accept(destination));
        assertEquals("", destination.toString());
    }

    private static Stream<Consumer<StringBuilder>> partialFormats() {
        NameFormatter failingOnSecondWord = NameFormatter.delimiter("-", (dst, origin, range, index) -> {
            if (index == 1) {
                throw new Exception("failure");
            }
            dst.append(origin, range.startIndex(), range.endIndex());
        });
        return Stream.of(
            destination -> failingOnSecondWord.format(new String[]{"a", "b"}, destination),
            destination -> failingOnSecondWord.format(
                "ab", new Range[]{Range.of(0, 1), Range.of(1, 2)}, destination
            )
        );
    }

    @Test
    public void testParseSingleSpan() {
        NameFormatter formatter = new NameFormatter() {

            @Override
            public @Nonnull Range @Nonnull [] tokenize(@Nonnull CharSequence name) {
                return new Range[]{Range.of(3, 5)};
            }

            @Override
            public void format(
                @Nonnull CharSequence @Nonnull [] words, @Nonnull @OutParam Appendable dst
            ) {
            }

            @Override
            public void format(
                @Nonnull CharSequence origin,
                @Nonnull Range @Nonnull [] wordSpans,
                @Nonnull @OutParam Appendable dst
            ) {
            }
        };
        assertArrayEquals(new String[]{"cd"}, formatter.parse("ab cd"));
    }

    @Test
    public void testMapperBetween() {
        NameMapper mapper = NameMapper.between(NameFormatter.lowerCamel(), NameFormatter.delimiter("-", true));
        assertEquals("some-mapper", mapper.map("someMapper"));
    }

    @Test
    public void testMapperKeep() {
        assertSame("1qaz!QAZ", NameMapper.keep().map("1qaz!QAZ"));
    }

    @Test
    public void testMapperFailure() {
        NameFormatter failing = NameFormatter.delimiter("-", (dst, origin, range, index) -> {
            throw new Exception("failure");
        });
        NameMapper mapper = NameMapper.between(NameFormatter.lowerCamel(), failing);
        assertThrows(NameFormatException.class, () -> mapper.map("someName"));
    }

    @Test
    public void testExceptionDefaultConstructor() {
        NameFormatException exception = new NameFormatException();
        assertNull(exception.getMessage());
        assertNull(exception.getCause());
        assertTrue(exception instanceof FjRuntimeException);
    }

    @Test
    public void testExceptionMessageConstructor() {
        NameFormatException exception = new NameFormatException("message");
        assertEquals("message", exception.getMessage());
        assertNull(exception.getCause());
    }

    @Test
    public void testExceptionMessageAndCauseConstructor() {
        RuntimeException cause = new RuntimeException("cause");
        NameFormatException exception = new NameFormatException("message", cause);
        assertEquals("message", exception.getMessage());
        assertSame(cause, exception.getCause());
    }

    @Test
    public void testExceptionCauseConstructor() {
        RuntimeException cause = new RuntimeException("cause");
        NameFormatException exception = new NameFormatException(cause);
        assertEquals(cause.toString(), exception.getMessage());
        assertSame(cause, exception.getCause());
    }
}
