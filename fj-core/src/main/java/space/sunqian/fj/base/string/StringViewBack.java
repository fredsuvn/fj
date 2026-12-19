package space.sunqian.fj.base.string;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.RetainedParam;
import space.sunqian.annotation.Unmodifiable;
import space.sunqian.fj.base.CheckKit;
import space.sunqian.fj.base.exception.UnreachableCodeException;

import java.util.List;

final class StringViewBack {

    static @Nonnull StringView newView(@Nonnull CharSequence @Nonnull @RetainedParam ... strings) {
        return new OfMultiCharSequence(strings);
    }

    static @Nonnull StringView newView(@Nonnull List<? extends @Nonnull CharSequence> strings) {
        return newView(strings.toArray(new CharSequence[0]));
    }

    static @Nonnull StringView newView(char @Nonnull @RetainedParam [] chars) {
        return newView(chars, 0, chars.length);
    }

    static @Nonnull StringView newView(
        char @Nonnull @RetainedParam [] chars,
        int start,
        int end
    ) throws IndexOutOfBoundsException {
        return new OfCharArray(chars, start, end);
    }

    @Unmodifiable
    private static final class OfMultiCharSequence implements StringView {

        private final @Nonnull CharSequence @Nonnull [] sequences;

        private OfMultiCharSequence(@Nonnull CharSequence @Nonnull [] sequences) {
            this.sequences = sequences;
        }

        @Override
        public int length() {
            int length = 0;
            for (CharSequence sequence : sequences) {
                length += sequence.length();
            }
            return length;
        }

        @Override
        public char charAt(int index) {
            CheckKit.checkInBounds(index, 0, length());
            Node node = findNode(index);
            return sequences[node.sequenceIndex].charAt(node.charIndex);
        }

        @Override
        public @Nonnull CharSequence subSequence(int start, int end) {
            CheckKit.checkInBounds(start, end, 0, length());
            if (start == end) {
                return new OfMultiCharSequence(new CharSequence[0]);
            }
            Node startNode = findNode(start);
            Node endNode = findNode(end - 1);
            if (startNode.sequenceIndex == endNode.sequenceIndex) {
                return sequences[startNode.sequenceIndex].subSequence(
                    startNode.charIndex, endNode.charIndex + 1
                );
            }
            CharSequence[] subSequences = new CharSequence[
                endNode.sequenceIndex - startNode.sequenceIndex + 1
            ];
            CharSequence startSequence = sequences[startNode.sequenceIndex];
            subSequences[0] = startSequence.subSequence(startNode.charIndex, startSequence.length());
            CharSequence endSequence = sequences[endNode.sequenceIndex];
            subSequences[subSequences.length - 1] = endSequence.subSequence(0, endNode.charIndex + 1);
            for (int i = 1, j = startNode.sequenceIndex + 1; i < subSequences.length - 1; i++, j++) {
                subSequences[i] = sequences[j];
            }
            return new OfMultiCharSequence(subSequences);
        }

        @Override
        public @Nonnull String toString() {
            StringBuilder sb = new StringBuilder(length());
            for (CharSequence sequence : sequences) {
                sb.append(sequence);
            }
            return sb.toString();
        }

        private @Nonnull Node findNode(int index) {
            int length = 0;
            for (int i = 0; i < sequences.length; i++) {
                CharSequence sequence = sequences[i];
                int sequenceLength = sequence.length();
                if (index < length + sequenceLength) {
                    return new Node(i, index - length);
                }
                length += sequenceLength;
            }
            throw new UnreachableCodeException("index: " + index);
        }

        @SuppressWarnings("ClassCanBeRecord")
        private static final class Node {

            private final int sequenceIndex;
            private final int charIndex;

            private Node(int sequenceIndex, int charIndex) {
                this.sequenceIndex = sequenceIndex;
                this.charIndex = charIndex;
            }
        }
    }

    @Unmodifiable
    private static final class OfCharArray implements StringView {

        private final char @Nonnull [] chars;
        private final int start;
        private final int end;

        private OfCharArray(
            char @Nonnull @RetainedParam [] chars,
            int start,
            int end
        ) throws IndexOutOfBoundsException {
            CheckKit.checkInBounds(start, end, 0, chars.length);
            this.chars = chars;
            this.start = start;
            this.end = end;
        }

        @Override
        public int length() {
            return end - start;
        }

        @Override
        public char charAt(int index) {
            CheckKit.checkInBounds(index, 0, length());
            return chars[start + index];
        }

        @Override
        public @Nonnull CharSequence subSequence(int start, int end) {
            CheckKit.checkInBounds(start, end, 0, length());
            return new OfCharArray(chars, this.start + start, this.start + end);
        }

        @Override
        public @Nonnull String toString() {
            return new String(chars, start, end - start);
        }
    }

    private StringViewBack() {
    }
}
