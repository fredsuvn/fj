package tests.core.base.string;

import internal.test.throwing.ThrowingAppender;
import org.junit.jupiter.api.Test;
import space.sunqian.fj.base.exception.FjRuntimeException;
import space.sunqian.fj.base.lang.Range;
import space.sunqian.fj.base.string.NameFormatException;
import space.sunqian.fj.base.string.NameFormatter;
import space.sunqian.fj.base.string.NameMapper;

import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class NameTest {

    @Test
    public void testFileNaming() {
        {
            // tokenize
            NameFormatter formatter = NameFormatter.fileNaming();
            assertArrayEquals(new String[]{"a.b", "c"}, formatter.parse("a.b.c"));
            assertArrayEquals(new String[]{"a", "b"}, formatter.parse("a.b"));
            assertArrayEquals(new String[]{"a"}, formatter.parse("a"));
            assertArrayEquals(new String[]{"a."}, formatter.parse("a."));
            assertArrayEquals(new String[]{"."}, formatter.parse("."));
            assertArrayEquals(new String[]{""}, formatter.parse(""));
            assertArrayEquals(new String[]{".", "a"}, formatter.parse("..a"));
        }
        {
            // format
            NameFormatter formatter = NameFormatter.fileNaming();
            assertEquals("ab.c", formatter.format("a", "b", "c"));
            assertEquals("a.b", formatter.format("a", "b"));
            assertEquals("a", formatter.format("a"));
            assertEquals("", formatter.format(""));
            assertEquals("", formatter.format());
            assertEquals("", formatter.format("", formatter));
            assertEquals("ab.c", formatter.format("abc", new Range[]{Range.of(0, 1), Range.of(1, 2), Range.of(2, 3)}));
            assertEquals("", formatter.format("abc", new Range[0]));
        }
    }

    @Test
    public void testDelimiterTokenize() {
        {
            // single-character and multi-character delimiters
            {
                // single-character delimiter
                NameFormatter formatter = NameFormatter.delimiter("-");
                assertArrayEquals(new String[]{"a", "b", "c"}, formatter.parse("a-b-c"));
                assertArrayEquals(new String[]{"a", "b"}, formatter.parse("a-b"));
                assertArrayEquals(new String[]{"a", "b", ""}, formatter.parse("a-b-"));
                assertArrayEquals(new String[]{"", "a", "b", ""}, formatter.parse("-a-b-"));
                assertArrayEquals(new String[]{"", ""}, formatter.parse("-"));
                assertArrayEquals(new String[]{"a"}, formatter.parse("a"));
                assertArrayEquals(new String[]{""}, formatter.parse(""));
            }
            {
                // multi-character delimiter
                NameFormatter formatter = NameFormatter.delimiter("--");
                assertArrayEquals(new String[]{"a", "b", "c"}, formatter.parse("a--b--c"));
                assertArrayEquals(new String[]{"a", "b"}, formatter.parse("a--b"));
                assertArrayEquals(new String[]{"a", "b", ""}, formatter.parse("a--b--"));
                assertArrayEquals(new String[]{"", "a", "b", ""}, formatter.parse("--a--b--"));
                assertArrayEquals(new String[]{"", ""}, formatter.parse("--"));
                assertArrayEquals(new String[]{"a"}, formatter.parse("a"));
                assertArrayEquals(new String[]{""}, formatter.parse(""));
                assertArrayEquals(new String[]{"-"}, formatter.parse("-"));
                assertArrayEquals(new String[]{"a", "b-c"}, formatter.parse("a--b-c"));
            }
        }
    }

    @Test
    public void testDelimiterRejectsEmptyDelimiter() {
        {
            // empty delimiter
            assertThrows(IllegalArgumentException.class, () -> NameFormatter.delimiter(""));
            assertThrows(IllegalArgumentException.class, () -> NameFormatter.delimiter("", true));
            assertThrows(IllegalArgumentException.class,
                () -> NameFormatter.delimiter("", NameFormatter.simpleAppender()));
            assertThrows(IllegalArgumentException.class, () -> NameFormatter.delimiter(new StringBuilder()));
        }
    }

    @Test
    public void testDelimiterFormat() {
        {
            // default separator formatting
            NameFormatter formatter = NameFormatter.delimiter("-");
            assertEquals("a-b-c", formatter.format("a", "b", "c"));
            assertEquals("a-b", formatter.format("a", "b"));
            assertEquals("a", formatter.format("a"));
            assertEquals("", formatter.format(""));
            assertEquals("", formatter.format());
            assertEquals("", formatter.format("", formatter));
            assertEquals("a-b-c", formatter.format("abc", new Range[]{Range.of(0, 1), Range.of(1, 2), Range.of(2, 3)}));
            assertEquals("a-b--c", formatter.format("abc",
                new Range[]{Range.of(0, 1), Range.of(1, 2), Range.of(2, 2), Range.of(2, 3)}));
            assertEquals("", formatter.format("abc", new Range[0]));
        }
        {
            // custom word appenders
            {
                // lower-case words with the simple appender
                NameFormatter formatter = NameFormatter.delimiter("-", true);
                assertEquals("some-name", formatter.format("Some", "Name"));
            }
            {
                // upper-case words with the simple appender
                NameFormatter formatter = NameFormatter.delimiter("_", false);
                assertEquals("SOME_NAME", formatter.format("some", "name"));
            }
            {
                // custom appender converting the original range to upper case
                NameFormatter formatter = NameFormatter.delimiter("-",
                    (dst, origin, range, index) -> dst.append(
                        origin.subSequence(range.startIndex(), range.endIndex()).toString().toUpperCase(Locale.ROOT)
                    ));
                assertEquals("SOME-NAME", formatter.format("some", "name"));
            }
            {
                // custom appender also writing the word index
                NameFormatter formatter = NameFormatter.delimiter("-",
                    (dst, origin, range, index) -> dst.append(
                        origin, range.startIndex(), range.endIndex()
                    ).append(Integer.toString(index)));
                assertEquals("some0-name1", formatter.format("some", "name"));
            }
        }
        {
            // delimiter snapshot is isolated from later source changes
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
        {
            // case conversion uses Locale.ROOT
            Locale original = Locale.getDefault();
            try {
                Locale.setDefault(Locale.forLanguageTag("tr-TR"));
                assertEquals("a-i", NameFormatter.delimiter("-", true).format("A", "I"));
                assertEquals("A-I", NameFormatter.delimiter("-", false).format("a", "i"));
            } finally {
                Locale.setDefault(original);
            }
        }
    }

    @Test
    public void testCamel() {
        {
            // lower camel tokenization
            assertCamelTokenize(NameFormatter.lowerCamel());
        }
        {
            // upper camel tokenization
            assertCamelTokenize(NameFormatter.upperCamel());
        }
        {
            // upper camel words
            NameFormatter formatter = NameFormatter.upperCamel();
            assertEquals("AaBCc", formatter.format("aa", "b", "cc"));
            assertEquals("AaBBCc", formatter.format("aa", "BB", "cc"));
            assertEquals("AB", formatter.format("a", "b"));
            assertEquals("A", formatter.format("a"));
            assertEquals("", formatter.format(""));
            assertEquals("", formatter.format());
            assertEquals("", formatter.format("", formatter));
        }
        {
            // upper camel ranges
            NameFormatter formatter = NameFormatter.upperCamel();
            assertEquals("SomeName", formatter.format("someName", new Range[]{Range.of(0, 4), Range.of(4, 8)}));
            assertEquals("SomeName", formatter.format("someName",
                new Range[]{Range.of(0, 4), Range.of(4, 4), Range.of(4, 8)}));
            assertEquals("SOMEName", formatter.format("SOMEName", new Range[]{Range.of(0, 4), Range.of(4, 8)}));
            assertEquals("SOMENAME", formatter.format("SOMENAME", new Range[]{Range.of(0, 4), Range.of(4, 8)}));
            assertEquals("SomeName", formatter.format("someName", new Range[]{Range.of(0, 8)}));
            assertEquals("", formatter.format("someName", new Range[0]));
        }
        {
            // lower camel words
            NameFormatter formatter = NameFormatter.lowerCamel();
            assertEquals("aaBCc", formatter.format("aa", "b", "cc"));
            assertEquals("aaBBCc", formatter.format("aa", "BB", "cc"));
            assertEquals("aB", formatter.format("a", "b"));
            assertEquals("a", formatter.format("a"));
            assertEquals("", formatter.format(""));
            assertEquals("", formatter.format());
            assertEquals("", formatter.format("", formatter));
        }
        {
            // lower camel ranges
            NameFormatter formatter = NameFormatter.lowerCamel();
            assertEquals("someName", formatter.format("someName", new Range[]{Range.of(0, 4), Range.of(4, 8)}));
            assertEquals("someName", formatter.format("someName",
                new Range[]{Range.of(0, 4), Range.of(4, 4), Range.of(4, 8)}));
            assertEquals("SOMEName", formatter.format("SOMEName", new Range[]{Range.of(0, 4), Range.of(4, 8)}));
            assertEquals("SOMENAME", formatter.format("SOMENAME", new Range[]{Range.of(0, 4), Range.of(4, 8)}));
            assertEquals("someName", formatter.format("someName", new Range[]{Range.of(0, 8)}));
            assertEquals("", formatter.format("someName", new Range[0]));
        }
    }

    @Test
    public void testFormatConversion() {
        {
            // conversion across formatters
            NameFormatter lowerCamel = NameFormatter.lowerCamel();
            NameFormatter upperCamel = NameFormatter.upperCamel();
            NameFormatter delimiter = NameFormatter.delimiter("-");
            NameFormatter delimiterLower = NameFormatter.delimiter("-", true);
            NameFormatter delimiterUpper = NameFormatter.delimiter("_", false);
            NameFormatter delimiterCustom = NameFormatter.delimiter("-",
                (dst, origin, range, index) -> dst.append(
                    origin.subSequence(range.startIndex(), range.endIndex()).toString().toUpperCase(Locale.ROOT)
                ));
            assertEquals("SomeName", lowerCamel.format("someName", upperCamel));
            assertEquals("some-Name", lowerCamel.format("someName", delimiter));
            assertEquals("some-name", lowerCamel.format("someName", delimiterLower));
            assertEquals("SOME_NAME", lowerCamel.format("someName", delimiterUpper));
            assertEquals("SOME-NAME", lowerCamel.format("someName", delimiterCustom));
            assertEquals("someName", upperCamel.format("someName", lowerCamel));
            assertEquals("someName", upperCamel.format("SomeName", lowerCamel));
            assertEquals("SOMEName", upperCamel.format("SOMEName", lowerCamel));
            assertEquals("a.b.c", delimiter.format("a-b-c", NameFormatter.delimiter(".")));
            assertEquals("a.b", delimiter.format("a-b", NameFormatter.delimiter(".")));
            assertEquals("a", delimiter.format("a", NameFormatter.delimiter(".")));
        }
        {
            // conversion to the same formatter always tokenizes and reformats
            NameFormatter lowerCamel = NameFormatter.lowerCamel();
            assertEquals("someName", lowerCamel.format("SomeName", lowerCamel));
            NameFormatter delimiter = NameFormatter.delimiter("-", true);
            assertEquals("some-name", delimiter.format("Some-Name", delimiter));
        }
        {
            // conversion between separate formatter instances
            NameFormatter source = NameFormatter.lowerCamel();
            NameFormatter target = NameFormatter.lowerCamel();
            assertEquals("someName", source.format("SomeName", target));
            NameFormatter delimiterSource = NameFormatter.delimiter("-", true);
            NameFormatter delimiterTarget = NameFormatter.delimiter("-", true);
            assertEquals("some-name", delimiterSource.format("Some-Name", delimiterTarget));
            NameFormatter fileNamingSource = NameFormatter.fileNaming();
            NameFormatter fileNamingTarget = NameFormatter.fileNaming();
            assertEquals("a.b.c", fileNamingSource.format("a.b.c", fileNamingTarget));
            assertEquals("a.b", fileNamingSource.format("a.b", fileNamingTarget));
            assertEquals("a", fileNamingSource.format("a", fileNamingTarget));
        }
    }

    @Test
    public void testFormatWrapsAppenderException() {
        NameFormatter fileNaming = NameFormatter.fileNaming();
        NameFormatter delimiter = NameFormatter.delimiter("-");
        NameFormatter upperCamel = NameFormatter.upperCamel();
        NameFormatter lowerCamel = NameFormatter.lowerCamel();
        assertThrows(NameFormatException.class, () -> fileNaming.format(new String[]{"a"}, new ThrowingAppender()));
        assertThrows(NameFormatException.class, () -> fileNaming.format("a",
            new Range[]{Range.of(0, 1)}, new ThrowingAppender()));
        assertThrows(NameFormatException.class, () -> delimiter.format(new String[]{"a"}, new ThrowingAppender()));
        assertThrows(NameFormatException.class, () -> delimiter.format("a",
            new Range[]{Range.of(0, 1)}, new ThrowingAppender()));
        assertThrows(NameFormatException.class, () -> upperCamel.format(new String[]{"a"}, new ThrowingAppender()));
        assertThrows(NameFormatException.class, () -> upperCamel.format("a",
            new Range[]{Range.of(0, 1)}, new ThrowingAppender()));
        assertThrows(NameFormatException.class, () -> lowerCamel.format(new String[]{"a"}, new ThrowingAppender()));
        assertThrows(NameFormatException.class, () -> lowerCamel.format("a",
            new Range[]{Range.of(0, 1)}, new ThrowingAppender()));
        NameFormatter failingAppender = NameFormatter.delimiter("-", (dst, origin, range, index) -> {
            throw new Exception();
        });
        assertThrows(NameFormatException.class, () -> failingAppender.format("a", "b"));
    }

    @Test
    public void testMapper() {
        NameMapper mapper = NameMapper.between(NameFormatter.lowerCamel(), NameFormatter.delimiter("-", true));
        assertEquals("some-mapper", mapper.map("someMapper"));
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
    public void testExceptionConstructors() {
        NameFormatException empty = new NameFormatException();
        assertNull(empty.getMessage());
        assertNull(empty.getCause());
        assertTrue(empty instanceof FjRuntimeException);

        NameFormatException message = new NameFormatException("message");
        assertEquals("message", message.getMessage());
        assertNull(message.getCause());

        RuntimeException cause = new RuntimeException("cause");
        NameFormatException messageAndCause = new NameFormatException("message", cause);
        assertEquals("message", messageAndCause.getMessage());
        assertSame(cause, messageAndCause.getCause());

        NameFormatException causeOnly = new NameFormatException(cause);
        assertEquals(cause.toString(), causeOnly.getMessage());
        assertSame(cause, causeOnly.getCause());
    }

    private void assertCamelTokenize(NameFormatter formatter) {
        assertArrayEquals(new String[]{"a", "Bc"}, formatter.parse("aBc"));
        assertArrayEquals(new String[]{"a", "Bc", "D"}, formatter.parse("aBcD"));
        assertArrayEquals(new String[]{"a", "Bc", "De"}, formatter.parse("aBcDe"));
        assertArrayEquals(new String[]{"a", "Bc", "D", "0"}, formatter.parse("aBcD0"));
        assertArrayEquals(new String[]{"a", "Bc", "De", "0"}, formatter.parse("aBcDe0"));
        assertArrayEquals(new String[]{"0", "a", "Bc", "De", "0"}, formatter.parse("0aBcDe0"));
        assertArrayEquals(new String[]{"01", "aa", "Bc", "De", "0"}, formatter.parse("01aaBcDe0"));
        assertArrayEquals(new String[]{"01", "AA", "Bc", "De", "0"}, formatter.parse("01AABcDe0"));
        assertArrayEquals(new String[]{"01", "Aa", "Bc", "De", "0"}, formatter.parse("01AaBcDe0"));
        assertArrayEquals(new String[]{"Aa", "Bc", "De", "0"}, formatter.parse("AaBcDe0"));
        assertArrayEquals(new String[]{"AA", "Bc", "De", "0"}, formatter.parse("AABcDe0"));
        assertArrayEquals(new String[]{"AA", "0", "Bc", "De", "0"}, formatter.parse("AA0BcDe0"));
        assertArrayEquals(new String[]{"AA", "00", "Bc", "De", "0"}, formatter.parse("AA00BcDe0"));
        assertArrayEquals(new String[]{"AA", "中", "Bc", "De", "0"}, formatter.parse("AA中BcDe0"));
        assertArrayEquals(new String[]{"AA", "0", "中", "Bc", "De", "0"}, formatter.parse("AA0中BcDe0"));
        assertArrayEquals(new String[]{"AA", "0", "中", "Bc", "De", "中"}, formatter.parse("AA0中BcDe中"));
        assertArrayEquals(new String[]{"Aa", "Bc", "De", "/中", "01", "Aab", "Bb", "12345", "abcde"},
            formatter.parse("AaBcDe/中01AabBb12345abcde"));
        assertArrayEquals(new String[]{"A", "Bc"}, formatter.parse("ABc"));
        assertArrayEquals(new String[]{"Aa", "Bc", "De"}, formatter.parse("AaBcDe"));
        assertArrayEquals(new String[]{""}, formatter.parse(""));
        assertArrayEquals(new String[]{"a"}, formatter.parse("a"));
        assertArrayEquals(new String[]{"A"}, formatter.parse("A"));
        assertArrayEquals(new String[]{"0"}, formatter.parse("0"));
        assertArrayEquals(new String[]{"中"}, formatter.parse("中"));
        assertArrayEquals(new String[]{"0", "中", "a"}, formatter.parse("0中a"));
    }
}
