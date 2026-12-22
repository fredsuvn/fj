package space.sunqian.fj.base.string;

import space.sunqian.annotation.CachedResult;
import space.sunqian.annotation.Immutable;
import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.OutParam;
import space.sunqian.annotation.RetainedParam;
import space.sunqian.annotation.ThreadSafe;
import space.sunqian.fj.base.CheckKit;
import space.sunqian.fj.base.lang.Range;
import space.sunqian.fj.collect.ArrayKit;

import java.util.Arrays;
import java.util.Locale;

final class NameFormatterBack {

    static @Nonnull NameFormatter camelCase(boolean upperFirst) {
        return new CamelCaseFormatter(upperFirst);
    }

    static @Nonnull NameFormatter delimiter(@Nonnull CharSequence delimiter) throws IllegalArgumentException {
        return delimiter(delimiter, simpleAppender());
    }

    static @Nonnull NameFormatter delimiter(
        @Nonnull CharSequence delimiter, boolean lower
    ) throws IllegalArgumentException {
        return delimiter(delimiter, lower ? LowerAppender.INST : UpperAppender.INST);
    }

    static @Nonnull NameFormatter delimiter(
        @Nonnull CharSequence delimiter, @Nonnull @RetainedParam NameFormatter.Appender appender
    ) throws IllegalArgumentException {
        return new DelimiterFormatter(delimiter, appender);
    }

    static @Nonnull NameFormatter fileNaming() {
        return new FileNamingFormatter();
    }

    @CachedResult
    static @Nonnull NameFormatter.Appender simpleAppender() {
        return SimpleAppender.INST;
    }

    @Immutable
    @ThreadSafe
    private static final class CamelCaseFormatter implements NameFormatter {

        private static final int LOWER = 1;
        private static final int UPPER = 2;
        private static final int NUM = 4;
        private static final int OTHER = 8;

        private final boolean upperFirst;

        private CamelCaseFormatter(boolean upperFirst) {
            this.upperFirst = upperFirst;
        }

        @Override
        public @Nonnull Range @Nonnull [] tokenize(@Nonnull CharSequence name) {
            int len = name.length();
            if (len == 0) {
                return new Range[]{Range.empty()};
            }
            if (len == 1) {
                return new Range[]{Range.of(0, 1)};
            }
            Range[] spans = new Range[len];
            int size = 0;
            int start = 0;
            int i = 1;
            int t1 = charType(name.charAt(0));
            while (i < len) {
                int t2 = charType(name.charAt(i));
                if (t1 == t2) {
                    i++;
                    continue;
                }
                // Aa: check AAa and aAa
                if (t1 == UPPER && t2 == LOWER) {
                    if (start == i - 1) {
                        // Aa: one word
                        i++;
                        t1 = t2;
                        continue;
                    }
                    // AAa: split as A + Aa
                    spans[size++] = Range.of(start, i - 1);
                    start = i - 1;
                } else {
                    // others start from current char and add one word
                    spans[size++] = Range.of(start, i);
                    start = i;
                }
                i++;
                t1 = t2;
            }
            spans[size++] = Range.of(start, len);
            return size == spans.length ? spans : Arrays.copyOf(spans, size);
        }

        @Override
        public void format(
            @Nonnull CharSequence @Nonnull [] words, @Nonnull @OutParam Appendable dst
        ) throws NameFormatException {
            if (words.length == 0) {
                return;
            }
            try {
                StringBuilder buffer = new StringBuilder();
                format0(words, buffer);
                dst.append(buffer);
            } catch (Exception e) {
                throw new NameFormatException(e);
            }
        }

        private void format0(
            @Nonnull CharSequence @Nonnull [] words, @Nonnull @OutParam Appendable dst
        ) throws Exception {
            CharSequence first = words[0];
            appendFirstWord(dst, first, Range.of(0, first.length()));
            if (words.length > 1) {
                for (int i = 1; i < words.length; i++) {
                    appendWord(dst, words[i], Range.of(0, words[i].length()));
                }
            }
        }

        @Override
        public void format(
            @Nonnull CharSequence origin,
            @Nonnull Range @Nonnull [] wordSpans,
            @Nonnull @OutParam Appendable dst
        ) throws NameFormatException {
            if (wordSpans.length == 0) {
                return;
            }
            try {
                StringBuilder buffer = new StringBuilder();
                format0(origin, wordSpans, buffer);
                dst.append(buffer);
            } catch (Exception e) {
                throw new NameFormatException(e);
            }
        }

        private void format0(
            @Nonnull CharSequence originalName,
            @Nonnull Range @Nonnull [] wordSpans,
            @Nonnull @OutParam Appendable dst
        ) throws Exception {
            Range first = wordSpans[0];
            appendFirstWord(dst, originalName, first);
            if (wordSpans.length > 1) {
                for (int i = 1; i < wordSpans.length; i++) {
                    appendWord(dst, originalName, wordSpans[i]);
                }
            }
        }

        private void appendFirstWord(
            @Nonnull @OutParam Appendable dst, @Nonnull CharSequence str, @Nonnull Range range
        ) throws Exception {
            if (range.isEmpty()) {
                return;
            }
            if (isAcronym(str, range)) {
                dst.append(str, range.startIndex(), range.endIndex());
                return;
            }
            dst.append(upperFirst ?
                Character.toUpperCase(str.charAt(range.startIndex()))
                :
                Character.toLowerCase(str.charAt(range.startIndex()))
            );
            if (range.endIndex() - range.startIndex() == 1) {
                return;
            }
            dst.append(str, range.startIndex() + 1, range.endIndex());
        }

        private void appendWord(
            @Nonnull @OutParam Appendable dst, @Nonnull CharSequence str, @Nonnull Range range
        ) throws Exception {
            if (range.isEmpty()) {
                return;
            }
            if (isAcronym(str, range)) {
                dst.append(str, range.startIndex(), range.endIndex());
                return;
            }
            dst.append(Character.toUpperCase(str.charAt(range.startIndex())));
            if (range.endIndex() - range.startIndex() == 1) {
                return;
            }
            dst.append(str, range.startIndex() + 1, range.endIndex());
        }

        private boolean isAcronym(@Nonnull CharSequence str, @Nonnull Range range) {
            if (range.length() < 2) {
                return false;
            }
            return charType(str.charAt(range.startIndex())) == UPPER
                && charType(str.charAt(range.startIndex() + 1)) == UPPER;
        }

        private int charType(char c) {
            if (c >= 'a' && c <= 'z') {
                return LOWER;
            }
            if (c >= 'A' && c <= 'Z') {
                return UPPER;
            }
            if (c >= '0' && c <= '9') {
                return NUM;
            }
            return OTHER;
        }
    }

    private static final class DelimiterFormatter implements NameFormatter {

        private final @Nonnull String delimiter;
        private final @Nonnull NameFormatter.Appender appender;

        private DelimiterFormatter(
            @Nonnull CharSequence delimiter, @Nonnull @RetainedParam NameFormatter.Appender appender
        ) throws IllegalArgumentException {
            String delimiterString = delimiter.toString();
            CheckKit.checkArgument(delimiterString.length() > 0, "The delimiter must not be empty.");
            this.delimiter = delimiterString;
            this.appender = appender;
        }

        @Override
        public @Nonnull Range @Nonnull [] tokenize(@Nonnull CharSequence name) {
            if (name.length() < delimiter.length()) {
                return new Range[]{Range.of(0, name.length())};
            }
            int size = 1;
            int start = 0;
            while (start < name.length()) {
                int index = StringKit.indexOf(name, delimiter, start);
                if (index < 0) {
                    break;
                }
                size++;
                start = index + delimiter.length();
            }
            Range[] spans = new Range[size];
            int i = 0;
            start = 0;
            while (start < name.length()) {
                int index = StringKit.indexOf(name, delimiter, start);
                if (index < 0) {
                    break;
                }
                spans[i++] = Range.of(start, index);
                start = index + delimiter.length();
            }
            spans[i] = start < name.length() ? Range.of(start, name.length()) : Range.empty();
            return spans;
        }

        @Override
        public void format(
            @Nonnull CharSequence @Nonnull [] words, @Nonnull @OutParam Appendable dst
        ) throws NameFormatException {
            if (words.length == 0) {
                return;
            }
            try {
                StringBuilder buffer = new StringBuilder();
                format0(words, buffer);
                dst.append(buffer);
            } catch (Exception e) {
                throw new NameFormatException(e);
            }
        }

        private void format0(
            @Nonnull CharSequence @Nonnull [] words, @Nonnull @OutParam Appendable dst
        ) throws Exception {
            appender.append(dst, words[0], 0);
            for (int i = 1; i < words.length; i++) {
                dst.append(delimiter);
                appender.append(dst, words[i], i);
            }
        }

        @Override
        public void format(
            @Nonnull CharSequence origin,
            @Nonnull Range @Nonnull [] wordSpans,
            @Nonnull @OutParam Appendable dst
        ) throws NameFormatException {
            if (wordSpans.length == 0) {
                return;
            }
            try {
                StringBuilder buffer = new StringBuilder();
                format0(origin, wordSpans, buffer);
                dst.append(buffer);
            } catch (Exception e) {
                throw new NameFormatException(e);
            }
        }

        private void format0(
            @Nonnull CharSequence originalName,
            @Nonnull Range @Nonnull [] wordSpans,
            @Nonnull @OutParam Appendable dst
        ) throws Exception {
            if (wordSpans.length == 1) {
                appender.append(dst, originalName, wordSpans[0], 0);
                return;
            }
            appender.append(dst, originalName, wordSpans[0], 0);
            for (int i = 1; i < wordSpans.length; i++) {
                dst.append(delimiter);
                appender.append(dst, originalName, wordSpans[i], i);
            }
        }
    }

    @Immutable
    @ThreadSafe
    private static final class FileNamingFormatter implements NameFormatter {

        private static final @Nonnull NameFormatter.Appender APPENDER = simpleAppender();

        @Override
        public @Nonnull Range @Nonnull [] tokenize(@Nonnull CharSequence name) {
            int lastDot = StringKit.lastIndexOf(name, '.');
            if (lastDot < 0 || lastDot == name.length() - 1) {
                return new Range[]{Range.of(0, name.length())};
            }
            return ArrayKit.array(
                Range.of(0, lastDot),
                Range.of(lastDot + 1, name.length())
            );
        }

        @Override
        public void format(
            @Nonnull CharSequence @Nonnull [] words, @Nonnull @OutParam Appendable dst
        ) throws NameFormatException {
            if (words.length == 0) {
                return;
            }
            try {
                StringBuilder buffer = new StringBuilder();
                format0(words, buffer);
                dst.append(buffer);
            } catch (Exception e) {
                throw new NameFormatException(e);
            }
        }

        private void format0(
            @Nonnull CharSequence @Nonnull [] words, @Nonnull @OutParam Appendable dst
        ) throws Exception {
            if (words.length == 1) {
                CharSequence first = words[0];
                dst.append(first);
                return;
            }
            if (words.length == 2) {
                CharSequence prefix = words[0];
                CharSequence suffix = words[1];
                dst.append(prefix);
                dst.append('.');
                dst.append(suffix);
                return;
            }
            for (int i = 0; i < words.length - 1; i++) {
                dst.append(words[i]);
            }
            dst.append('.');
            CharSequence suffix = words[words.length - 1];
            dst.append(suffix);
        }

        @Override
        public void format(
            @Nonnull CharSequence origin,
            @Nonnull Range @Nonnull [] wordSpans,
            @Nonnull @OutParam Appendable dst
        ) throws NameFormatException {
            if (wordSpans.length == 0) {
                return;
            }
            try {
                StringBuilder buffer = new StringBuilder();
                format0(origin, wordSpans, buffer);
                dst.append(buffer);
            } catch (Exception e) {
                throw new NameFormatException(e);
            }
        }

        private void format0(
            @Nonnull CharSequence originalName,
            @Nonnull Range @Nonnull [] wordSpans,
            @Nonnull @OutParam Appendable dst
        ) throws Exception {
            if (wordSpans.length == 1) {
                Range first = wordSpans[0];
                APPENDER.append(dst, originalName, first, 0);
                return;
            }
            if (wordSpans.length == 2) {
                Range prefix = wordSpans[0];
                Range suffix = wordSpans[1];
                APPENDER.append(dst, originalName, prefix, 0);
                dst.append('.');
                APPENDER.append(dst, originalName, suffix, 1);
                return;
            }
            for (int i = 0; i < wordSpans.length - 1; i++) {
                APPENDER.append(dst, originalName, wordSpans[i], i);
            }
            dst.append('.');
            Range suffix = wordSpans[wordSpans.length - 1];
            APPENDER.append(dst, originalName, suffix, wordSpans.length - 1);
        }
    }

    @Immutable
    @ThreadSafe
    private enum SimpleAppender implements NameFormatter.Appender {

        INST;

        @Override
        public void append(
            @Nonnull @OutParam Appendable dst, @Nonnull CharSequence origin, @Nonnull Range range, int index
        ) throws Exception {
            dst.append(origin, range.startIndex(), range.endIndex());
        }
    }

    @Immutable
    @ThreadSafe
    private enum LowerAppender implements NameFormatter.Appender {

        INST;

        @Override
        public void append(
            @Nonnull @OutParam Appendable dst, @Nonnull CharSequence origin, @Nonnull Range range, int index
        ) throws Exception {
            dst.append(
                origin.subSequence(range.startIndex(), range.endIndex()).toString().toLowerCase(Locale.ROOT)
            );
        }
    }

    @Immutable
    @ThreadSafe
    private enum UpperAppender implements NameFormatter.Appender {

        INST;

        @Override
        public void append(
            @Nonnull @OutParam Appendable dst, @Nonnull CharSequence origin, @Nonnull Range range, int index
        ) throws Exception {
            dst.append(
                origin.subSequence(range.startIndex(), range.endIndex()).toString().toUpperCase(Locale.ROOT)
            );
        }
    }

    private NameFormatterBack() {
    }
}
