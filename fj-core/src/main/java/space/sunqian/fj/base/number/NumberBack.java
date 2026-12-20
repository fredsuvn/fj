package space.sunqian.fj.base.number;

import space.sunqian.annotation.CachedResult;
import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.RetainedParam;
import space.sunqian.fj.Fj;
import space.sunqian.fj.base.lang.TupleN;
import space.sunqian.fj.base.thread.ThreadVal;
import space.sunqian.fj.cache.SimpleCache;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.NumberFormat;
import java.text.ParsePosition;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.function.Supplier;

final class NumberBack {

    static @Nonnull Locale defaultLocale() {
        return Locale.getDefault(Locale.Category.FORMAT);
    }

    @CachedResult
    static @Nonnull NumberFormatter common() {
        return Common.INST;
    }

    @CachedResult
    static @Nonnull NumberFormatter getFormatter(@Nonnull String pattern) throws IllegalArgumentException {
        return getFormatter(pattern, defaultLocale());
    }

    @CachedResult
    static @Nonnull NumberFormatter getFormatter(
        @Nonnull String pattern, @Nonnull Locale locale
    ) throws IllegalArgumentException {
        return Cache.get(pattern, locale);
    }

    static @Nonnull NumberFormatter newFormatter(@Nonnull String pattern) throws IllegalArgumentException {
        return newFormatter(pattern, defaultLocale());
    }

    static @Nonnull NumberFormatter newFormatter(
        @Nonnull String pattern, @Nonnull Locale locale
    ) throws IllegalArgumentException {
        ThreadVal<DecimalFormat> format = ThreadVal.of(
            () -> new DecimalFormat(pattern, DecimalFormatSymbols.getInstance(locale))
        );
        // DecimalFormat is not thread-safe; validate the pattern eagerly and keep one format per thread.
        format.get();
        return newFormatter(format::get);
    }

    static @Nonnull NumberFormatter newFormatter(
        @Nonnull @RetainedParam Supplier<? extends @Nonnull NumberFormat> formatSupplier
    ) {
        return new NumberFormatterImpl(formatSupplier);
    }

    static <T> @Nonnull T parse(
        @Nonnull CharSequence str, @Nonnull Class<T> numType
    ) throws NumberException {
        try {
            if (byte.class.equals(numType) || Byte.class.equals(numType)) {
                return Fj.as(Byte.parseByte(str.toString()));
            }
            if (short.class.equals(numType) || Short.class.equals(numType)) {
                return Fj.as(Short.parseShort(str.toString()));
            }
            if (char.class.equals(numType) || Character.class.equals(numType)) {
                int i = Integer.parseInt(str.toString());
                if (i < 0 || i > Character.MAX_VALUE) {
                    throw new IllegalArgumentException("Value out of char range: " + i);
                }
                return Fj.as((char) i);
            }
            if (int.class.equals(numType) || Integer.class.equals(numType)) {
                return Fj.as(Integer.parseInt(str.toString()));
            }
            if (long.class.equals(numType) || Long.class.equals(numType)) {
                return Fj.as(Long.parseLong(str.toString()));
            }
            if (float.class.equals(numType) || Float.class.equals(numType)) {
                return Fj.as(Float.parseFloat(str.toString()));
            }
            if (double.class.equals(numType) || Double.class.equals(numType)) {
                return Fj.as(Double.parseDouble(str.toString()));
            }
            if (BigInteger.class.equals(numType)) {
                return Fj.as(new BigInteger(str.toString()));
            }
            if (BigDecimal.class.equals(numType)) {
                return Fj.as(new BigDecimal(str.toString()));
            }
        } catch (Exception e) {
            throw new NumberException(e);
        }
        throw new NumberException("Failed to convert " + str + " to " + numType + ".");
    }

    static @Nonnull Number parseNumber(@Nonnull CharSequence cs) throws NumberException {
        try {
            String str = cs.toString();
            if (str.indexOf('.') >= 0 || str.indexOf('e') >= 0 || str.indexOf('E') >= 0) {
                return new BigDecimal(str);
            }
            int len = str.length();
            if (len > 0) {
                char first = str.charAt(0);
                if (first == '-' || first == '+') {
                    len--;
                }
            }
            if (len <= 9) {
                return Integer.parseInt(str);
            }
            if (len <= 18) {
                return Long.parseLong(str);
            }
            return new BigInteger(str);
        } catch (Exception e) {
            throw new NumberException(e);
        }
    }

    static <T> @Nonnull T toNumber(
        @Nonnull Number num, @Nonnull Class<T> numType
    ) throws NumberException {
        try {
            if (numType.isAssignableFrom(num.getClass())) {
                return numType.cast(num);
            }
            if (byte.class.equals(numType) || Byte.class.equals(numType)) {
                return Fj.as(num.byteValue());
            }
            if (short.class.equals(numType) || Short.class.equals(numType)) {
                return Fj.as(num.shortValue());
            }
            if (char.class.equals(numType) || Character.class.equals(numType)) {
                int i = num.intValue();
                char c = (char) i;
                return Fj.as(c);
            }
            if (int.class.equals(numType) || Integer.class.equals(numType)) {
                return Fj.as(num.intValue());
            }
            if (long.class.equals(numType) || Long.class.equals(numType)) {
                return Fj.as(num.longValue());
            }
            if (float.class.equals(numType) || Float.class.equals(numType)) {
                return Fj.as(num.floatValue());
            }
            if (double.class.equals(numType) || Double.class.equals(numType)) {
                return Fj.as(num.doubleValue());
            }
            if (BigInteger.class.equals(numType)) {
                if (num instanceof BigDecimal) {
                    @SuppressWarnings("PatternVariableCanBeUsed")
                    BigDecimal decimal = (BigDecimal) num;
                    return Fj.as(decimal.toBigInteger());
                }
                if (num instanceof Double) {
                    double value = (Double) num;
                    if (!Double.isFinite(value)) {
                        throw new NumberException("Cannot convert non-finite value " + num + " to BigInteger.");
                    }
                    return Fj.as(BigDecimal.valueOf(value).toBigInteger());
                }
                if (num instanceof Float) {
                    float value = (Float) num;
                    if (!Float.isFinite(value)) {
                        throw new NumberException("Cannot convert non-finite value " + num + " to BigInteger.");
                    }
                    return Fj.as(new BigDecimal(Float.toString(value)).toBigInteger());
                }
                return Fj.as(new BigInteger(num.toString()));
            }
            if (BigDecimal.class.equals(numType)) {
                if (num instanceof BigInteger) {
                    @SuppressWarnings("PatternVariableCanBeUsed")
                    BigInteger integer = (BigInteger) num;
                    return Fj.as(new BigDecimal(integer));
                }
                return Fj.as(new BigDecimal(num.toString()));
            }
        } catch (NumberException e) {
            throw e;
        } catch (Exception e) {
            throw new NumberException(e);
        }
        throw new NumberException("Failed to convert " + num + " to type: " + numType + ".");
    }

    @SuppressWarnings("ClassCanBeRecord")
    private static final class NumberFormatterImpl implements NumberFormatter {

        private static final @Nonnull List<@Nonnull Class<?>> INTEGRAL_TYPES = Arrays.asList(
            byte.class, Byte.class, short.class, Short.class, char.class, Character.class,
            int.class, Integer.class, long.class, Long.class, BigInteger.class
        );

        private final @Nonnull Supplier<? extends @Nonnull NumberFormat> formatSupplier;

        private NumberFormatterImpl(
            @Nonnull @RetainedParam Supplier<? extends @Nonnull NumberFormat> formatSupplier
        ) {
            this.formatSupplier = formatSupplier;
        }

        @Override
        public @Nonnull String format(@Nonnull Number num) throws NumberException {
            try {
                return formatSupplier.get().format(num);
            } catch (Exception e) {
                throw new NumberException(e);
            }
        }

        @Override
        public <T> @Nonnull T parse(
            @Nonnull CharSequence numStr, @Nonnull Class<T> numType
        ) throws NumberException {
            try {
                Number num = parseNumber0(numStr);
                if (INTEGRAL_TYPES.contains(numType)) {
                    BigInteger integer = new BigDecimal(num.toString()).toBigIntegerExact();
                    return NumberBack.parse(integer.toString(), numType);
                }
                return NumberBack.toNumber(num, numType);
            } catch (Exception e) {
                throw new NumberException(e);
            }
        }

        @Override
        public @Nonnull Number parseNumber(@Nonnull CharSequence numStr) throws NumberException {
            try {
                return parseNumber0(numStr);
            } catch (Exception e) {
                throw new NumberException(e);
            }
        }

        private @Nonnull Number parseNumber0(@Nonnull CharSequence numStr) throws Exception {
            String str = numStr.toString();
            ParsePosition position = new ParsePosition(0);
            Number num = formatSupplier.get().parse(str, position);
            if (num == null || position.getIndex() != str.length()) {
                throw new IllegalArgumentException("Failed to parse the complete string: " + str);
            }
            return num;
        }

        @Override
        public <T> @Nonnull T toNumber(
            @Nonnull Number num, @Nonnull Class<T> numType
        ) throws NumberException {
            return NumberBack.toNumber(num, numType);
        }
    }

    private enum Common implements NumberFormatter {

        INST;

        @Override
        public @Nonnull String format(@Nonnull Number num) throws NumberException {
            return num.toString();
        }

        @Override
        public <T> @Nonnull T parse(
            @Nonnull CharSequence numStr, @Nonnull Class<T> numType
        ) throws NumberException {
            return NumberBack.parse(numStr, numType);
        }

        @Override
        public @Nonnull Number parseNumber(@Nonnull CharSequence numStr) throws NumberException {
            return NumberBack.parseNumber(numStr);
        }

        @Override
        public <T> @Nonnull T toNumber(
            @Nonnull Number num, @Nonnull Class<T> numType
        ) throws NumberException {
            return NumberBack.toNumber(num, numType);
        }
    }

    private static final class Cache {

        private static final @Nonnull SimpleCache<
            @Nonnull TupleN<?>,
            @Nonnull NumberFormatter
            > CACHE = SimpleCache.ofSoft();

        static {
            Fj.registerGlobalCache(CACHE);
        }

        @CachedResult
        private static @Nonnull NumberFormatter get(
            @Nonnull String pattern, @Nonnull Locale locale
        ) {
            TupleN<?> key = TupleN.of(pattern, locale);
            return CACHE.get(key, k -> {
                String p = (String) k.get(0);
                Locale l = (Locale) k.get(1);
                return newFormatter(p, l);
            });
        }

        private Cache() {
        }
    }

    private NumberBack() {
    }
}
