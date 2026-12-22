package space.sunqian.fj.collect;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.annotation.OutParam;

final class ArrayOpsBack {

    static @Nonnull ArrayOps of(@Nonnull Class<?> arrayType) throws IllegalArgumentException {
        if (!arrayType.isArray()) {
            throw new IllegalArgumentException("Not an array type: " + arrayType.getTypeName() + ".");
        }
        if (boolean[].class.equals(arrayType)) {
            return BooleanArrayOps.INST;
        }
        if (byte[].class.equals(arrayType)) {
            return ByteArrayOps.INST;
        }
        if (short[].class.equals(arrayType)) {
            return ShortArrayOps.INST;
        }
        if (char[].class.equals(arrayType)) {
            return CharArrayOps.INST;
        }
        if (int[].class.equals(arrayType)) {
            return IntArrayOps.INST;
        }
        if (long[].class.equals(arrayType)) {
            return LongArrayOps.INST;
        }
        if (float[].class.equals(arrayType)) {
            return FloatArrayOps.INST;
        }
        if (double[].class.equals(arrayType)) {
            return DoubleArrayOps.INST;
        }
        return ObjectArrayOps.INST;
    }

    private enum BooleanArrayOps implements ArrayOps {

        INST;

        @Override
        public @Nonnull Object get(@Nonnull Object array, int index) throws ArrayIndexOutOfBoundsException {
            return ((boolean[]) array)[index];
        }

        @Override
        public void set(
            @Nonnull @OutParam Object array, int index, @Nonnull Object value
        ) throws ArrayIndexOutOfBoundsException {
            ((boolean[]) array)[index] = (boolean) value;
        }

        @Override
        public int length(@Nonnull Object array) {
            return ((boolean[]) array).length;
        }
    }

    private enum ByteArrayOps implements ArrayOps {

        INST;

        @Override
        public @Nonnull Object get(@Nonnull Object array, int index) throws ArrayIndexOutOfBoundsException {
            return ((byte[]) array)[index];
        }

        @Override
        public void set(
            @Nonnull @OutParam Object array, int index, @Nonnull Object value
        ) throws ArrayIndexOutOfBoundsException {
            ((byte[]) array)[index] = (byte) value;
        }

        @Override
        public int length(@Nonnull Object array) {
            return ((byte[]) array).length;
        }
    }

    private enum ShortArrayOps implements ArrayOps {

        INST;

        @Override
        public @Nonnull Object get(@Nonnull Object array, int index) throws ArrayIndexOutOfBoundsException {
            return ((short[]) array)[index];
        }

        @Override
        public void set(
            @Nonnull @OutParam Object array, int index, @Nonnull Object value
        ) throws ArrayIndexOutOfBoundsException {
            ((short[]) array)[index] = (short) value;
        }

        @Override
        public int length(@Nonnull Object array) {
            return ((short[]) array).length;
        }
    }

    private enum CharArrayOps implements ArrayOps {

        INST;

        @Override
        public @Nonnull Object get(@Nonnull Object array, int index) throws ArrayIndexOutOfBoundsException {
            return ((char[]) array)[index];
        }

        @Override
        public void set(
            @Nonnull @OutParam Object array, int index, @Nonnull Object value
        ) throws ArrayIndexOutOfBoundsException {
            ((char[]) array)[index] = (char) value;
        }

        @Override
        public int length(@Nonnull Object array) {
            return ((char[]) array).length;
        }
    }

    private enum IntArrayOps implements ArrayOps {

        INST;

        @Override
        public @Nonnull Object get(@Nonnull Object array, int index) throws ArrayIndexOutOfBoundsException {
            return ((int[]) array)[index];
        }

        @Override
        public void set(
            @Nonnull @OutParam Object array, int index, @Nonnull Object value
        ) throws ArrayIndexOutOfBoundsException {
            ((int[]) array)[index] = (int) value;
        }

        @Override
        public int length(@Nonnull Object array) {
            return ((int[]) array).length;
        }
    }

    private enum LongArrayOps implements ArrayOps {

        INST;

        @Override
        public @Nonnull Object get(@Nonnull Object array, int index) throws ArrayIndexOutOfBoundsException {
            return ((long[]) array)[index];
        }

        @Override
        public void set(
            @Nonnull @OutParam Object array, int index, @Nonnull Object value
        ) throws ArrayIndexOutOfBoundsException {
            ((long[]) array)[index] = (long) value;
        }

        @Override
        public int length(@Nonnull Object array) {
            return ((long[]) array).length;
        }
    }

    private enum FloatArrayOps implements ArrayOps {

        INST;

        @Override
        public @Nonnull Object get(@Nonnull Object array, int index) throws ArrayIndexOutOfBoundsException {
            return ((float[]) array)[index];
        }

        @Override
        public void set(
            @Nonnull @OutParam Object array, int index, @Nonnull Object value
        ) throws ArrayIndexOutOfBoundsException {
            ((float[]) array)[index] = (float) value;
        }

        @Override
        public int length(@Nonnull Object array) {
            return ((float[]) array).length;
        }
    }

    private enum DoubleArrayOps implements ArrayOps {

        INST;

        @Override
        public @Nonnull Object get(@Nonnull Object array, int index) throws ArrayIndexOutOfBoundsException {
            return ((double[]) array)[index];
        }

        @Override
        public void set(
            @Nonnull @OutParam Object array, int index, @Nonnull Object value
        ) throws ArrayIndexOutOfBoundsException {
            ((double[]) array)[index] = (double) value;
        }

        @Override
        public int length(@Nonnull Object array) {
            return ((double[]) array).length;
        }
    }

    private enum ObjectArrayOps implements ArrayOps {

        INST;

        @Override
        public @Nullable Object get(@Nonnull Object array, int index) throws ArrayIndexOutOfBoundsException {
            return ((Object[]) array)[index];
        }

        @Override
        public void set(
            @Nonnull @OutParam Object array, int index, @Nullable Object value
        ) throws ArrayIndexOutOfBoundsException {
            ((Object[]) array)[index] = value;
        }

        @Override
        public int length(@Nonnull Object array) {
            return ((Object[]) array).length;
        }
    }

    private ArrayOpsBack() {
    }
}
