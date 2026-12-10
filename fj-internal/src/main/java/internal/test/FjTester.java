package internal.test;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.function.Executable;
import org.mockito.Mockito;
import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;

import java.io.IOException;
import java.io.PrintStream;
import java.lang.reflect.Array;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.CharBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.IntFunction;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Test helpers used across the modules: reflective assertions, random data, buffer copies, output, files and mocks.
 * <p>
 * The helpers are deliberately kept in one class: they are small and used from many tests, so a single entry point is
 * easier to find than several utility classes. The source separates them into sections with comments.
 *
 * @author sunqian
 */
public final class FjTester {

    /**
     * Tests the specified method via reflection and {@link Assertions#assertThrows(Class, Executable)}. This method is
     * equivalent to:
     * <pre>{@code
     * method.setAccessible(true);
     * return assertThrows(exception, () -> {
     *     try {
     *         method.invoke(inst, args);
     *          throw new NoThrows("No throws for: " + method + ".");
     *     } catch (InvocationTargetException e) {
     *         throw e.getCause();
     *     }
     * });
     * }</pre>
     *
     * @param exception the exception to be expected
     * @param method    the method to be tested
     * @param inst      the instance for the method
     * @param args      the arguments for the method
     * @param <T>       the type of the expected exception
     * @return the exception thrown by the method
     */
    public static <T extends Throwable> @Nonnull T invokeThrows(
        @Nonnull Class<T> exception,
        @Nonnull Method method,
        @Nullable Object inst,
        @Nullable Object @Nonnull ... args
    ) {
        method.setAccessible(true);
        return assertThrows(exception, () -> {
            try {
                method.invoke(inst, args);
                throw new NoThrows("No throws for: " + method + ".");
            } catch (InvocationTargetException e) {
                throw e.getCause();
            }
        });
    }

    /**
     * Tests the specified method via reflection and {@link Assertions#assertEquals(Object, Object)}. This method is
     * equivalent to:
     * <pre>{@code
     * method.setAccessible(true);
     * Object actual;
     * try {
     *     actual = method.invoke(inst, args);
     * } catch (Exception e) {
     *     throw new AssertionError(e);
     * }
     * assertEquals(expected, actual);
     * </pre>
     *
     * @param expected the expected result
     * @param method   the method to be tested
     * @param inst     the instance for the method
     * @param args     the arguments for the method
     */
    public static void invokeEquals(
        @Nonnull Object expected,
        @Nonnull Method method,
        @Nonnull Object inst,
        @Nullable Object @Nonnull ... args
    ) {
        method.setAccessible(true);
        Object actual;
        try {
            actual = method.invoke(inst, args);
        } catch (Exception e) {
            throw new AssertionError(e);
        }
        assertEquals(expected, actual);
    }

    /**
     * This exception is thrown when the specified run-body does not throw an exception.
     */
    public static final class NoThrows extends RuntimeException {

        private static final long serialVersionUID = 1L;

        private NoThrows(@Nonnull String message) {
            super(message);
        }
    }

    /**
     * Returns a new random bytes array of the specified length.
     *
     * @param length the specified length
     * @return a new random bytes array of the specified length
     * @throws NegativeArraySizeException if the length is negative
     */
    public static byte @Nonnull [] randomBytes(int length) throws NegativeArraySizeException {
        return fillRandomBytes(new byte[length]);
    }

    /**
     * Returns a new random bytes array of the specified length. The random value will in
     * {@code [startInclusive, endExclusive)}.
     *
     * @param length         the specified length
     * @param startInclusive the start value inclusive
     * @param endExclusive   the end value exclusive
     * @return a new random bytes array of the specified length
     * @throws NegativeArraySizeException if the length is negative
     * @throws IllegalArgumentException   if {@code startInclusive >= endExclusive}
     */
    public static byte @Nonnull [] randomBytes(
        int length, byte startInclusive, byte endExclusive
    ) throws NegativeArraySizeException, IllegalArgumentException {
        return fillRandomBytes(new byte[length], startInclusive, endExclusive);
    }

    /**
     * Fills random bytes to the given array, then returns the array.
     *
     * @param bytes the given array
     * @return the array
     */
    public static byte @Nonnull [] fillRandomBytes(byte @Nonnull [] bytes) {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        for (int i = 0; i < bytes.length; i++) {
            bytes[i] = (byte) random.nextInt();
        }
        return bytes;
    }

    /**
     * Fills random bytes to the given array, then returns the array. The random value will in
     * {@code [startInclusive, endExclusive)}.
     *
     * @param bytes          the given array
     * @param startInclusive the start value inclusive
     * @param endExclusive   the end value exclusive
     * @return the array
     * @throws IllegalArgumentException if {@code startInclusive >= endExclusive}
     */
    public static byte @Nonnull [] fillRandomBytes(
        byte @Nonnull [] bytes, byte startInclusive, byte endExclusive
    ) throws IllegalArgumentException {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        for (int i = 0; i < bytes.length; i++) {
            bytes[i] = (byte) random.nextInt(startInclusive, endExclusive);
        }
        return bytes;
    }

    /**
     * Returns a new random chars array of the specified length.
     *
     * @param length the specified length
     * @return a new random chars array of the specified length
     * @throws NegativeArraySizeException if the length is negative
     */
    public static char @Nonnull [] randomChars(int length) throws NegativeArraySizeException {
        return fillRandomChars(new char[length]);
    }

    /**
     * Returns a new random chars array of the specified length. The random value will in
     * {@code [startInclusive, endExclusive)}.
     *
     * @param length         the specified length
     * @param startInclusive the start value inclusive
     * @param endExclusive   the end value exclusive
     * @return a new random chars array of the specified length
     * @throws NegativeArraySizeException if the length is negative
     * @throws IllegalArgumentException   if {@code startInclusive >= endExclusive}
     */
    public static char @Nonnull [] randomChars(
        int length, char startInclusive, char endExclusive
    ) throws NegativeArraySizeException, IllegalArgumentException {
        return fillRandomChars(new char[length], startInclusive, endExclusive);
    }

    /**
     * Fills random chars to the given array, then returns the array.
     *
     * @param chars the given array
     * @return the array
     */
    public static char @Nonnull [] fillRandomChars(char @Nonnull [] chars) {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        for (int i = 0; i < chars.length; i++) {
            chars[i] = (char) random.nextInt();
        }
        return chars;
    }

    /**
     * Fills random chars to the given array, then returns the array. The random value will in
     * {@code [startInclusive, endExclusive)}.
     *
     * @param chars          the given array
     * @param startInclusive the start value inclusive
     * @param endExclusive   the end value exclusive
     * @return the array
     * @throws IllegalArgumentException if {@code startInclusive >= endExclusive}
     */
    public static char @Nonnull [] fillRandomChars(
        char @Nonnull [] chars, char startInclusive, char endExclusive
    ) throws IllegalArgumentException {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        for (int i = 0; i < chars.length; i++) {
            chars[i] = (char) random.nextInt(startInclusive & 0xFFFF, endExclusive & 0xFFFF);
        }
        return chars;
    }

    /**
     * Sets the printer for current thread. The printer may be {@code null}, in this case the printer will be set to
     * {@link System#out}, and it is the default printer.
     *
     * @param printer the printer
     */
    public static void setPrinter(@Nullable PrintStream printer) {
        if (printer == null) {
            Local.remove(Local.Key.PRINTER);
        } else {
            Local.set(Local.Key.PRINTER, printer);
        }
    }

    /**
     * Prints the given message. Each element of the message array will be concatenated as one to print.
     *
     * @param message the given message
     */
    public static void print(@Nullable Object @Nonnull ... message) {
        StringBuilder sb = new StringBuilder();
        for (Object o : message) {
            sb.append(o);
        }
        PrintStream printer = Local.get(Local.Key.PRINTER);
        printer = printer == null ? System.out : printer;
        printer.print(sb);
        printer.flush();
    }

    /**
     * Prints the given message and adds a line-separator at the tail. Each element of the message array will be
     * concatenated as one to print.
     *
     * @param message the given message
     */
    public static void println(@Nullable Object @Nonnull ... message) {
        StringBuilder sb = new StringBuilder();
        for (Object o : message) {
            sb.append(o);
        }
        PrintStream printer = Local.get(Local.Key.PRINTER);
        printer = printer == null ? System.out : printer;
        printer.println(sb);
        printer.flush();
    }

    /**
     * Prints the content in this format: {@code title: message}, and adds a line-separator at the tail. Each element of
     * the message array will be concatenated as one to print.
     *
     * @param title   the given title
     * @param message the given message
     */
    public static void printFor(@Nonnull String title, @Nullable Object @Nonnull ... message) {
        Object[] msg = new Object[message.length + 1];
        msg[0] = title + ": ";
        System.arraycopy(message, 0, msg, 1, message.length);
        println(msg);
    }

    private static final class Local {

        private static final @Nonnull ThreadLocal<Map<Key, Object>> localMap = new ThreadLocal<Map<Key, Object>>() {
            @Override
            protected @Nonnull Map<Key, Object> initialValue() {
                return new HashMap<>();
            }
        };

        private Local() {
        }

        public static void set(@Nonnull Local.Key key, @Nonnull Object value) {
            localMap.get().put(key, value);
        }

        @SuppressWarnings("unchecked")
        public static <T> T get(@Nonnull Local.Key key) {
            return (T) localMap.get().get(key);
        }

        public static void remove(@Nonnull Local.Key key) {
            localMap.get().remove(key);
        }

        enum Key {

            PRINTER,
            ;
        }
    }

    /**
     * Returns a buffer backed by the middle of an extended array. The extended array is longer than and copied from the
     * given array, with the copied data positioned in the middle (not occupying the start or end of the extended
     * array). The returned buffer contains the portion of the extended array that holds the copied data. The buffer's
     * position is 0, and its limit and capacity is length of the given array.
     *
     * @param array the given array
     * @return a buffer backed by the middle of an extended array
     */
    public static @Nonnull ByteBuffer copyPadding(byte @Nonnull [] array) {
        byte[] back = new byte[array.length + 20];
        System.arraycopy(array, 0, back, 10, array.length);
        return ByteBuffer.wrap(back, 10, array.length).slice();
    }

    /**
     * Returns a direct buffer whose content are copied from the given array.
     *
     * @param array the given array
     * @return a direct buffer whose content are copied from the given array
     */
    public static @Nonnull ByteBuffer copyDirect(byte @Nonnull [] array) {
        ByteBuffer buffer = ByteBuffer.allocateDirect(array.length);
        buffer.put(array);
        buffer.flip();
        return buffer;
    }

    /**
     * Returns a heap buffer whose content are copied from the given array.
     *
     * @param array the given array
     * @return a heap buffer whose content are copied from the given array
     */
    public static @Nonnull ByteBuffer copyHeap(byte @Nonnull [] array) {
        ByteBuffer buffer = ByteBuffer.allocate(array.length);
        buffer.put(array);
        buffer.flip();
        return buffer;
    }

    /**
     * Returns a direct buffer whose content are copied from the given buffer.
     *
     * @param buffer the given buffer
     * @return a direct buffer whose content are copied from the given buffer
     */
    public static @Nonnull ByteBuffer copyDirect(@Nonnull ByteBuffer buffer) {
        return copyBuffer(buffer, true);
    }

    /**
     * Returns a heap buffer whose content are copied from the given buffer.
     *
     * @param buffer the given buffer
     * @return a heap buffer whose content are copied from the given buffer
     */
    public static @Nonnull ByteBuffer copyHeap(@Nonnull ByteBuffer buffer) {
        return copyBuffer(buffer, false);
    }

    /**
     * Returns a buffer whose content are copied from the given buffer. The returned buffer is direct if, and only if
     * the given buffer is direct. The position of the given buffer will not be changed.
     *
     * @param buffer the given buffer
     * @return a buffer whose content are copied from the given buffer
     */
    public static @Nonnull ByteBuffer copyBuffer(@Nonnull ByteBuffer buffer) {
        return copyBuffer(buffer, buffer.isDirect());
    }

    private static @Nonnull ByteBuffer copyBuffer(@Nonnull ByteBuffer buffer, boolean direct) {
        ByteBuffer ret = direct ? ByteBuffer.allocateDirect(buffer.remaining())
            : ByteBuffer.allocate(buffer.remaining());
        int pos = buffer.position();
        ret.put(buffer);
        buffer.position(pos);
        ret.flip();
        return ret;
    }

    /**
     * Returns a new array whose content are copied from the given buffer. The position of the given buffer will not be
     * changed.
     *
     * @param buffer the given buffer
     * @return a new array whose content are copied from the given buffer
     */
    public static byte @Nonnull [] copyBytes(@Nonnull ByteBuffer buffer) {
        byte[] array = new byte[buffer.remaining()];
        int pos = buffer.position();
        buffer.get(array);
        buffer.position(pos);
        return array;
    }

    /**
     * Returns a buffer backed by the middle of an extended array. The extended array is longer than and copied from the
     * given array, with the copied data positioned in the middle (not occupying the start or end of the extended
     * array). The returned buffer contains the portion of the extended array that holds the copied data. The buffer's
     * position is 0, and its limit and capacity is length of the given array.
     *
     * @param array the given array
     * @return a buffer backed by the middle of an extended array
     */
    public static @Nonnull CharBuffer copyPadding(char @Nonnull [] array) {
        char[] back = new char[array.length + 20];
        System.arraycopy(array, 0, back, 10, array.length);
        return CharBuffer.wrap(back, 10, array.length).slice();
    }

    /**
     * Returns a direct buffer whose content are copied from the given array.
     *
     * @param array the given array
     * @return a direct buffer whose content are copied from the given array
     */
    public static @Nonnull CharBuffer copyDirect(char @Nonnull [] array) {
        CharBuffer buffer =
            ByteBuffer.allocateDirect(array.length * 2).order(ByteOrder.BIG_ENDIAN).asCharBuffer();
        buffer.put(array);
        buffer.flip();
        return buffer;
    }

    /**
     * Returns a heap buffer whose content are copied from the given array.
     *
     * @param array the given array
     * @return a heap buffer whose content are copied from the given array
     */
    public static @Nonnull CharBuffer copyHeap(char @Nonnull [] array) {
        CharBuffer buffer = CharBuffer.allocate(array.length);
        buffer.put(array);
        buffer.flip();
        return buffer;
    }

    /**
     * Returns a direct buffer whose content are copied from the given buffer.
     *
     * @param buffer the given buffer
     * @return a direct buffer whose content are copied from the given buffer
     */
    public static @Nonnull CharBuffer copyDirect(@Nonnull CharBuffer buffer) {
        return copyBuffer(buffer, true);
    }

    /**
     * Returns a heap buffer whose content are copied from the given buffer.
     *
     * @param buffer the given buffer
     * @return a heap buffer whose content are copied from the given buffer
     */
    public static @Nonnull CharBuffer copyHeap(@Nonnull CharBuffer buffer) {
        return copyBuffer(buffer, false);
    }

    /**
     * Returns a buffer whose content are copied from the given buffer. The returned buffer is direct if, and only if
     * the given buffer is direct. The position of the given buffer will not be changed.
     *
     * @param buffer the given buffer
     * @return a buffer whose content are copied from the given buffer
     */
    public static @Nonnull CharBuffer copyBuffer(@Nonnull CharBuffer buffer) {
        return copyBuffer(buffer, buffer.isDirect());
    }

    private static @Nonnull CharBuffer copyBuffer(@Nonnull CharBuffer buffer, boolean direct) {
        if (direct) {
            char[] chars = copyChars(buffer);
            ByteBuffer bb = ByteBuffer.allocateDirect(chars.length * 2);
            CharBuffer ret = bb.asCharBuffer();
            ret.put(chars);
            ret.flip();
            return ret;
        }
        CharBuffer ret = CharBuffer.allocate(buffer.remaining());
        int pos = buffer.position();
        ret.put(buffer);
        buffer.position(pos);
        ret.flip();
        return ret;
    }

    /**
     * Returns a new array whose content are copied from the given buffer. The position of the given buffer will not be
     * changed.
     *
     * @param buffer the given buffer
     * @return a new array whose content are copied from the given buffer
     */
    public static char @Nonnull [] copyChars(@Nonnull CharBuffer buffer) {
        char[] array = new char[buffer.remaining()];
        int pos = buffer.position();
        buffer.get(array);
        buffer.position(pos);
        return array;
    }

    /**
     * Creates a new file with the specified path and data.
     *
     * @param path the specified path
     * @param data the specified data
     * @throws IllegalStateException if the file already exists
     */
    public static void newFile(@Nonnull Path path, byte @Nonnull [] data) {
        try {
            Files.write(path, data, StandardOpenOption.CREATE_NEW);
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    /**
     * Mocks a class, including private types.
     *
     * @param clazz the class to mock
     * @param <T>   the type of the class
     * @return the mocked instance, or {@code null} if the given class is final
     */
    @SuppressWarnings("unchecked")
    public static <T> @Nullable T mock(@Nonnull Class<T> clazz) {
        return (T) mock0(clazz);
    }

    private static Object mock0(@Nonnull Class<?> clazz) {
        if (clazz.isPrimitive() || Number.class.isAssignableFrom(clazz)) {
            if (Objects.equals(clazz, int.class) || Objects.equals(clazz, Integer.class)) {
                return 0;
            }
            if (Objects.equals(clazz, long.class) || Objects.equals(clazz, Long.class)) {
                return 0L;
            }
            if (Objects.equals(clazz, float.class) || Objects.equals(clazz, Float.class)) {
                return 0.0f;
            }
            if (Objects.equals(clazz, double.class) || Objects.equals(clazz, Double.class)) {
                return 0.0;
            }
            if (Objects.equals(clazz, char.class)) {
                return (char) 0;
            }
            if (Objects.equals(clazz, boolean.class)) {
                return false;
            }
            if (Objects.equals(clazz, byte.class) || Objects.equals(clazz, Byte.class)) {
                return (byte) 0;
            }
            if (Objects.equals(clazz, short.class) || Objects.equals(clazz, Short.class)) {
                return (short) 0;
            }
            if (Objects.equals(clazz, BigDecimal.class)) {
                return BigDecimal.ZERO;
            }
            if (Objects.equals(clazz, BigInteger.class)) {
                return BigInteger.ZERO;
            }
            return null;
        }
        if (Objects.equals(clazz, String.class)) {
            return "";
        }
        if (Objects.equals(clazz, Character.class)) {
            return (char) 0;
        }
        if (Objects.equals(clazz, Boolean.class)) {
            return false;
        }
        if (clazz.isArray()) {
            return Array.newInstance(clazz.getComponentType(), 0);
        }
        if (clazz.isEnum()) {
            Object[] constants = clazz.getEnumConstants();
            return constants.length > 0 ? constants[0] : null;
        }
        if (Objects.equals(clazz, Collection.class)) {
            return Collections.emptyList();
        }
        if (Objects.equals(clazz, IntFunction.class)) {
            return (IntFunction<Object>) Object[]::new;
        }
        if (Modifier.isFinal(clazz.getModifiers())) {
            return null;
        }
        return Mockito.mock(clazz);
    }

    private FjTester() {
    }
}