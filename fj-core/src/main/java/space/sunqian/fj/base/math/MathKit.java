package space.sunqian.fj.base.math;

/**
 * Utilities for math.
 *
 * @author sunqian
 */
public final class MathKit {

    /**
     * Returns the maximum value of given three numbers.
     *
     * @param a the number a
     * @param b the number b
     * @param c the number c
     * @return the maximum value of given three numbers
     */
    public static int max(int a, int b, int c) {
        return Math.max(Math.max(a, b), c);
    }

    /**
     * Returns the maximum value of given three numbers.
     *
     * @param a the number a
     * @param b the number b
     * @param c the number c
     * @return the maximum value of given three numbers
     */
    public static long max(long a, long b, long c) {
        return Math.max(Math.max(a, b), c);
    }

    /**
     * Returns the minimum value of given three numbers.
     *
     * @param a the number a
     * @param b the number b
     * @param c the number c
     * @return the minimum value of given three numbers
     */
    public static int min(int a, int b, int c) {
        return Math.min(Math.min(a, b), c);
    }

    /**
     * Returns the minimum value of given three numbers.
     *
     * @param a the number a
     * @param b the number b
     * @param c the number c
     * @return the minimum value of given three numbers
     */
    public static long min(long a, long b, long c) {
        return Math.min(Math.min(a, b), c);
    }

    /**
     * Returns the given long value clamped to the {@code int} range.
     * <p>
     * If {@code value > Integer.MAX_VALUE}, returns {@link Integer#MAX_VALUE}; else if
     * {@code value < Integer.MIN_VALUE}, returns {@link Integer#MIN_VALUE}; otherwise, returns the value cast to
     * {@code int}.
     *
     * @param value the long value
     * @return the value clamped to the {@code int} range
     */
    public static int safeInt(long value) {
        return value == 0 ? 0 : (
            value > Integer.MAX_VALUE ? Integer.MAX_VALUE : (
                value < Integer.MIN_VALUE ? Integer.MIN_VALUE : (int) value
            ));
    }

    /**
     * Returns the number of portions of the given size needed to contain {@code total} items, rounded up.
     * <p>
     * For {@code total >= 0} and {@code size > 0}, it is equivalent to:
     * <pre>{@code
     * return total % size == 0 ? total / size : total / size + 1;
     * }</pre>
     *
     * @param total the total number of items; must not be negative
     * @param size  the number of items per portion; must be positive
     * @return the number of portions needed
     * @throws IllegalArgumentException if {@code total < 0} or {@code size <= 0}
     */
    public static int portionCount(int total, int size) throws IllegalArgumentException {
        if (total < 0) {
            throw new IllegalArgumentException("total must not be negative");
        }
        if (size <= 0) {
            throw new IllegalArgumentException("size must be positive");
        }
        return total / size + (total % size == 0 ? 0 : 1);
    }

    /**
     * Returns the number of portions of the given size needed to contain {@code total} items, rounded up.
     * <p>
     * For {@code total >= 0} and {@code size > 0}, it is equivalent to:
     * <pre>{@code
     * return total % size == 0 ? total / size : total / size + 1;
     * }</pre>
     *
     * @param total the total number of items; must not be negative
     * @param size  the number of items per portion; must be positive
     * @return the number of portions needed
     * @throws IllegalArgumentException if {@code total < 0} or {@code size <= 0}
     */
    public static long portionCount(long total, long size) throws IllegalArgumentException {
        if (total < 0) {
            throw new IllegalArgumentException("total must not be negative");
        }
        if (size <= 0) {
            throw new IllegalArgumentException("size must be positive");
        }
        return total / size + (total % size == 0 ? 0 : 1);
    }

    /**
     * Clamps the given value to the range {@code [startInclusive, endExclusive)}.
     * <p>
     * If {@code value <= startInclusive}, returns {@code startInclusive}; else if {@code value >= endExclusive},
     * returns {@code endExclusive - 1}. Otherwise, returns {@code value}. It is equivalent to:
     * <pre>{@code
     * if (value <= startInclusive) {
     *     return startInclusive;
     * }
     * if (value >= endExclusive) {
     *     return endExclusive - 1;
     * }
     * return value;
     * }</pre>
     *
     * @param value          the value
     * @param startInclusive the start value inclusive
     * @param endExclusive   the end value exclusive
     * @return a value in the range: {@code startInclusive <= value < endExclusive}
     * @throws IllegalArgumentException if {@code startInclusive >= endExclusive}
     */
    public static int clamp(int value, int startInclusive, int endExclusive) throws IllegalArgumentException {
        if (startInclusive >= endExclusive) {
            throw new IllegalArgumentException("startInclusive must be less than endExclusive");
        }
        if (value <= startInclusive) {
            return startInclusive;
        }
        if (value >= endExclusive) {
            return endExclusive - 1;
        }
        return value;
    }

    /**
     * Clamps the given value to the range {@code [startInclusive, endExclusive)}.
     * <p>
     * If {@code value <= startInclusive}, returns {@code startInclusive}; else if {@code value >= endExclusive},
     * returns {@code endExclusive - 1}. Otherwise, returns {@code value}. It is equivalent to:
     * <pre>{@code
     * if (value <= startInclusive) {
     *     return startInclusive;
     * }
     * if (value >= endExclusive) {
     *     return endExclusive - 1;
     * }
     * return value;
     * }</pre>
     *
     * @param value          the value
     * @param startInclusive the start value inclusive
     * @param endExclusive   the end value exclusive
     * @return a value in the range: {@code startInclusive <= value < endExclusive}
     * @throws IllegalArgumentException if {@code startInclusive >= endExclusive}
     */
    public static long clamp(long value, long startInclusive, long endExclusive) throws IllegalArgumentException {
        if (startInclusive >= endExclusive) {
            throw new IllegalArgumentException("startInclusive must be less than endExclusive");
        }
        if (value <= startInclusive) {
            return startInclusive;
        }
        if (value >= endExclusive) {
            return endExclusive - 1;
        }
        return value;
    }

    /**
     * Clamps the given value to the range {@code [startInclusive, endExclusive)}.
     * <p>
     * If {@code value <= startInclusive}, returns {@code startInclusive}; else if {@code value >= endExclusive},
     * returns {@link Math#nextDown(float)} for the {@code endExclusive}. Otherwise, returns {@code value}. It is
     * equivalent to:
     * <pre>{@code
     * if (value <= startInclusive) {
     *     return startInclusive;
     * }
     * if (value >= endExclusive) {
     *     return Math.nextDown(endExclusive);
     * }
     * return value;
     * }</pre>
     *
     * @param value          the value
     * @param startInclusive the start value inclusive
     * @param endExclusive   the end value exclusive
     * @return a value in the range: {@code startInclusive <= value < endExclusive}
     * @throws IllegalArgumentException if any argument is NaN or {@code startInclusive >= endExclusive}
     */
    public static float clamp(
        float value, float startInclusive, float endExclusive
    ) throws IllegalArgumentException {
        if (Float.isNaN(value)) {
            throw new IllegalArgumentException("value must not be NaN");
        }
        if (!(startInclusive < endExclusive)) {
            throw new IllegalArgumentException("startInclusive must be less than endExclusive");
        }
        if (value <= startInclusive) {
            return startInclusive;
        }
        if (value >= endExclusive) {
            return Math.nextDown(endExclusive);
        }
        return value;
    }

    /**
     * Clamps the given value to the range {@code [startInclusive, endExclusive)}.
     * <p>
     * If {@code value <= startInclusive}, returns {@code startInclusive}; else if {@code value >= endExclusive},
     * returns {@link Math#nextDown(double)} for the {@code endExclusive}. Otherwise, returns {@code value}. It is
     * equivalent to:
     * <pre>{@code
     * if (value <= startInclusive) {
     *     return startInclusive;
     * }
     * if (value >= endExclusive) {
     *     return Math.nextDown(endExclusive);
     * }
     * return value;
     * }</pre>
     *
     * @param value          the value
     * @param startInclusive the start value inclusive
     * @param endExclusive   the end value exclusive
     * @return a value in the range: {@code startInclusive <= value < endExclusive}
     * @throws IllegalArgumentException if any argument is NaN or {@code startInclusive >= endExclusive}
     */
    public static double clamp(
        double value, double startInclusive, double endExclusive
    ) throws IllegalArgumentException {
        if (Double.isNaN(value)) {
            throw new IllegalArgumentException("value must not be NaN");
        }
        if (!(startInclusive < endExclusive)) {
            throw new IllegalArgumentException("startInclusive must be less than endExclusive");
        }
        if (value <= startInclusive) {
            return startInclusive;
        }
        if (value >= endExclusive) {
            return Math.nextDown(endExclusive);
        }
        return value;
    }

    private MathKit() {
    }
}
