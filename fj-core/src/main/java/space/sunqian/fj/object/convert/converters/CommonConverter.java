package space.sunqian.fj.object.convert.converters;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.annotation.ThreadSafe;
import space.sunqian.fj.Fj;
import space.sunqian.fj.base.date.DateFormatter;
import space.sunqian.fj.base.date.DatePattern;
import space.sunqian.fj.base.lang.EnumKit;
import space.sunqian.fj.base.lang.Option;
import space.sunqian.fj.base.lang.OptionKit;
import space.sunqian.fj.base.number.NumberFormatter;
import space.sunqian.fj.base.number.NumberKit;
import space.sunqian.fj.base.number.NumberPattern;
import space.sunqian.fj.object.bean.BeanBuilder;
import space.sunqian.fj.object.bean.BeanCopier;
import space.sunqian.fj.object.bean.BeanIntrospector;
import space.sunqian.fj.object.bean.BeanType;
import space.sunqian.fj.object.bean.PropertyType;
import space.sunqian.fj.collect.ArrayKit;
import space.sunqian.fj.collect.ArrayOps;
import space.sunqian.fj.collect.CollectKit;
import space.sunqian.fj.collect.generators.ListGenerator;
import space.sunqian.fj.collect.generators.MapGenerator;
import space.sunqian.fj.collect.generators.SetGenerator;
import space.sunqian.fj.io.BufferKit;
import space.sunqian.fj.io.ByteIO;
import space.sunqian.fj.object.convert.ConvertOption;
import space.sunqian.fj.object.convert.ObjectConverter;
import space.sunqian.fj.reflect.AnnotationEntry;
import space.sunqian.fj.reflect.ReflectionException;
import space.sunqian.fj.reflect.TypeKit;

import java.io.InputStream;
import java.io.Reader;
import java.lang.annotation.Annotation;
import java.lang.reflect.GenericArrayType;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.channels.ReadableByteChannel;
import java.nio.charset.Charset;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.temporal.TemporalAccessor;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.IntFunction;

/**
 * The common implementation of {@link ObjectConverter}, and also the default last converter of
 * {@link ObjectConverter#defaultConverter()}. Using {@link #getInstance()} returns the same instance of this
 * converter.
 * <p>
 * This converter provides the common conversion logic for all types. This is a table showing the conversion logic of
 * this converter for different target types:
 * <table summary="Conversion Logic">
 * <tr>
 *     <th>Target</th>
 *     <th>Source</th>
 *     <th>Conversion Logic</th>
 * </tr>
 * <tr>
 *     <td rowspan="6">{@link String}, {@link CharSequence}</td>
 *     <td>{@link InputStream}, {@link ReadableByteChannel}, {@link Reader}, {@link ByteBuffer}, {@code byte[]}</td>
 *     <td>Using {@link ConvertOption#byteIO(ByteIO)}, {@link ConvertOption#charIO(CharIO)} and
 *     {@link ConvertOption#charset(Charset)} to decode to string.</td>
 * </tr>
 * <tr>
 *     <td>{@code char[]}</td>
 *     <td>Using {@link String#String(char[])} to construct to string.</td>
 * </tr>
 * <tr>
 *     <td>{@link BigDecimal}</td>
 *     <td>Using {@link BigDecimal#toPlainString()}.</td>
 * </tr>
 * <tr>
 *     <td>Date and Time Objects</td>
 *     <td>Using {@link ConvertOption#dateFormatter(DateFormatter)} to handle.</td>
 * </tr>
 * <tr>
 *     <td>Numbers</td>
 *     <td>Using {@link NumberFormatter#format(Number)}.</td>
 * </tr>
 * <tr>
 *     <td>Others</td>
 *     <td>Using {@link Object#toString()}.</td>
 * </tr>
 * <tr>
 *     <td>{@code byte[]}, {@code char[]}, {@link ByteBuffer}, {@link CharBuffer}</td>
 *     <td>{@link String}</td>
 *     <td>Using {@link String#getBytes(Charset)} or {@link String#toCharArray()}.</td>
 * </tr>
 * <tr>
 *     <td rowspan="2">Numbers</td>
 *     <td>{@link String}</td>
 *     <td>Using {@link NumberKit#parse(CharSequence, Class)}.</td>
 * </tr>
 * <tr>
 *     <td>Other Numbers</td>
 *     <td>Using {@link NumberKit#toNumber(Number, Class)}.</td>
 * </tr>
 * <tr>
 *     <td>{@code long} and {@link Long}</td>
 *     <td>Date and Time</td>
 *     <td>Returns epoch milliseconds of the date or time object.</td>
 * </tr>
 * <tr>
 *     <td rowspan="2">{@code boolean} and {@link Boolean}</td>
 *     <td>Numbers</td>
 *     <td>{@code false} for {@code 0}, otherwise {@code true}.</td>
 * </tr>
 * <tr>
 *     <td>{@link String}</td>
 *     <td>{@code true} for {@code equalsIgnoreCase("true")}, otherwise {@code false}.</td>
 * </tr>
 * <tr>
 *     <td rowspan="2">Date and Time</td>
 *     <td>{@link String} and Other Date Time Objects</td>
 *     <td>Using {@link ConvertOption#dateFormatter(DateFormatter)} to handle.</td>
 * </tr>
 * <tr>
 *     <td>{@code long} and {@link Long}</td>
 *     <td>Treated as an epoch milliseconds, then using {@link ConvertOption#dateFormatter(DateFormatter)} to
 *     handle.</td>
 * </tr>
 * <tr>
 *     <td>Enums</td>
 *     <td>Any Objects</td>
 *     <td>Using {@link EnumKit#findEnum(Class, String)} with the name from {@link Object#toString()}.</td>
 * </tr>
 * <tr>
 *     <td>Array and Collection Objects</td>
 *     <td>Array or Iterable Objects</td>
 *     <td>Array created using reflection. Collection created using {@link SetGenerator} or {@link ListGenerator}.
 *     After creating the container, uses the {@code converter} parameter to handle component types.
 *     </td>
 * </tr>
 * <tr>
 *     <td>Map and Data Objects</td>
 *     <td>Any Objects</td>
 *     <td>Generating data object is based on {@link ConvertOption#beanIntrospector(BeanIntrospector)},
 *     {@link BeanType#newBuilder()} and {@link ConvertOption#beanCopier(BeanCopier)}. Generating map using its
 *     constructor, and copying properties also using {@link ConvertOption#beanCopier(BeanCopier)}. Maps are created
 *     using {@link MapGenerator}.
 *     </td>
 * </tr>
 * </table>
 * <p>
 * Note:
 * <ul>
 *     <li>
 *         This converter typically creates new objects for each conversion, and does not perform the same handing as
 *         {@link AssignableConverter};
 *     </li>
 *     <li>
 *         This converter directly returns {@code null} when the source is {@code null};
 *     </li>
 * </ul>
 *
 * @author sunqian
 */
@ThreadSafe
public class CommonConverter implements ObjectConverter {

    private static final @Nonnull CommonConverter INST = new CommonConverter();

    /**
     * Returns the same instance of this converter.
     */
    public static @Nonnull CommonConverter getInstance() {
        return INST;
    }

    @Override
    public @Nullable Object convert(
        @Nullable Object src,
        @Nonnull Type srcType,
        @Nonnull Type targetType,
        @Nonnull ObjectConverter converter,
        @Nonnull Option<?, ?> @Nonnull ... options
    ) throws Exception {
        if (src == null) {
            return null;
        }
        if (targetType instanceof Class<?>) {
            @SuppressWarnings("PatternVariableCanBeUsed")
            Class<?> targetClass = (Class<?>) targetType;
            // to enum:
            if (targetClass.isEnum()) {
                String name = src.toString();
                return EnumKit.findEnum(Fj.as(targetClass), name);
            }
            // string to byte[], char[], ByteBuffer, CharBuffer:
            if (srcType.equals(String.class)) {
                if (targetType.equals(byte[].class) || targetType.equals(ByteBuffer.class)) {
                    Charset charset = ConvertOption.getCharset(options);
                    byte[] bytes = ((String) src).getBytes(charset);
                    return targetType.equals(ByteBuffer.class) ? ByteBuffer.wrap(bytes) : bytes;
                }
                if (targetType.equals(char[].class)) {
                    return ((String) src).toCharArray();
                }
                if (targetType.equals(CharBuffer.class)) {
                    return CharBuffer.wrap((String) src);
                }
            }
            // to array:
            if (targetClass.isArray()) {
                return toArray(src, srcType, targetClass, converter, options);
            }
            ClassConverter targetClassConverter = TargetClasses.get(targetClass);
            // to target class:
            if (targetClassConverter != null) {
                return targetClassConverter.convert(src, srcType, targetClass, converter, options);
            }
            IntFunction<Collection<Object>> collectionFactory = collectionFunction(targetType, targetClass);
            // to collection:
            if (collectionFactory != null) {
                return toCollection(
                    src, srcType, collectionFactory, collectionElementType(targetType), converter, options
                );
            }
            // to map or data object:
            return toDataObject(src, srcType, targetClass, targetType, converter, options);
        } else if (targetType instanceof GenericArrayType) {
            // to generic array:
            return toArray(src, srcType, (GenericArrayType) targetType, converter, options);
        } else if (targetType instanceof ParameterizedType) {
            @SuppressWarnings("PatternVariableCanBeUsed")
            ParameterizedType paramType = (ParameterizedType) targetType;
            Class<?> rawTarget = (Class<?>) paramType.getRawType();
            IntFunction<Collection<Object>> collectionFactory = collectionFunction(targetType, rawTarget);
            // to collection:
            if (collectionFactory != null) {
                return toCollection(
                    src, srcType, collectionFactory, collectionElementType(targetType), converter, options
                );
            }
            // to map or data object:
            return toDataObject(src, srcType, rawTarget, targetType, converter, options);
        }
        return ObjectConverter.UNSUPPORTED;
    }

    private @Nullable IntFunction<Collection<Object>> collectionFunction(
        @Nonnull Type collectionType, @Nonnull Class<?> rawClass
    ) {
        if (Set.class.isAssignableFrom(rawClass)) {
            return capacity -> Fj.as(SetGenerator.defaultGenerator().generate(collectionType, capacity));
        }
        if (Iterable.class.isAssignableFrom(rawClass)) {
            return capacity -> Fj.as(ListGenerator.defaultGenerator().generate(collectionType, capacity));
        }
        return null;
    }

    private @Nonnull Type collectionElementType(@Nonnull Type collectionType) throws ReflectionException {
        return TypeKit.resolveActualTypeArguments(collectionType, Iterable.class).get(0);
    }

    private Object toArray(
        @Nonnull Object src,
        @Nonnull Type srcType,
        @Nonnull Class<?> target,
        @Nonnull ObjectConverter converter,
        @Nonnull Option<?, ?> @Nonnull ... options
    ) {
        return toArray(
            src,
            srcType,
            target,
            target.getComponentType(),
            converter,
            options
        );
    }

    private Object toArray(
        @Nonnull Object src,
        @Nonnull Type srcType,
        @Nonnull GenericArrayType target,
        @Nonnull ObjectConverter converter,
        @Nonnull Option<?, ?> @Nonnull ... options
    ) {
        Class<?> targetClass = Fj.asNonnull(TypeKit.toRuntimeClass(target));
        return toArray(
            src,
            srcType,
            targetClass,
            target.getGenericComponentType(),
            converter,
            options
        );
    }

    private Object toArray(
        @Nonnull Object src,
        @Nonnull Type srcType,
        @Nonnull Class<?> target,
        @Nonnull Type targetComponentType,
        @Nonnull ObjectConverter converter,
        @Nonnull Option<?, ?> @Nonnull ... options
    ) {
        if (srcType instanceof Class<?>) {
            @SuppressWarnings("PatternVariableCanBeUsed")
            Class<?> srcClass = (Class<?>) srcType;
            if (srcClass.isArray()) {
                ArrayOps srcOperator = ArrayOps.of(srcClass);
                int length = srcOperator.length(src);
                Object newArray = ArrayKit.newArray(target.getComponentType(), length);
                Class<?> srcComponentType = srcClass.getComponentType();
                ArrayOps targetOperator = ArrayOps.of(target);
                for (int i = 0; i < length; i++) {
                    Object srcElement = srcOperator.get(src, i);
                    Object targetElement = converter.convert(
                        srcElement, srcComponentType, targetComponentType, options
                    );
                    targetOperator.set(newArray, i, targetElement);
                }
                return newArray;
            }
        }
        Type srcComponentType = resolveComponentType(srcType);
        if (srcComponentType == null) {
            return ObjectConverter.UNSUPPORTED;
        }
        Collection<?> srcCollection;
        if (src instanceof Collection<?>) {
            srcCollection = (Collection<?>) src;
        } else if (src instanceof Iterable<?>) {
            @SuppressWarnings("PatternVariableCanBeUsed")
            Iterable<?> iter = (Iterable<?>) src;
            srcCollection = CollectKit.addAll(new ArrayList<>(), iter);
        } else {
            return ObjectConverter.UNSUPPORTED;
        }
        int size = srcCollection.size();
        Object newArray = ArrayKit.newArray(target.getComponentType(), size);
        ArrayOps targetOperator = ArrayOps.of(target);
        int i = 0;
        for (Object srcElement : srcCollection) {
            Object targetElement = converter.convert(srcElement, srcComponentType, targetComponentType, options);
            targetOperator.set(newArray, i++, targetElement);
        }
        return newArray;
    }

    private Object toCollection(
        @Nonnull Object src,
        @Nonnull Type srcType,
        @Nonnull IntFunction<Collection<Object>> collectionFunc,
        @Nonnull Type targetComponentType,
        @Nonnull ObjectConverter converter,
        @Nonnull Option<?, ?> @Nonnull ... options
    ) {
        if (srcType instanceof Class<?>) {
            @SuppressWarnings("PatternVariableCanBeUsed")
            Class<?> srcClass = (Class<?>) srcType;
            if (srcClass.isArray()) {
                ArrayOps srcOperator = ArrayOps.of(srcClass);
                int size = srcOperator.length(src);
                Collection<Object> newCollection = collectionFunc.apply(size);
                if (newCollection == null) {
                    return ObjectConverter.UNSUPPORTED;
                }
                Class<?> srcComponentType = srcClass.getComponentType();
                for (int i = 0; i < size; i++) {
                    Object srcElement = srcOperator.get(src, i);
                    Object targetElement = converter.convert(
                        srcElement, srcComponentType, targetComponentType, options
                    );
                    newCollection.add(targetElement);
                }
                return newCollection;
            }
        }
        Type srcComponentType = resolveComponentType(srcType);
        if (srcComponentType == null) {
            return ObjectConverter.UNSUPPORTED;
        }
        Collection<?> srcCollection;
        if (src instanceof Collection<?>) {
            srcCollection = (Collection<?>) src;
        } else if (src instanceof Iterable<?>) {
            @SuppressWarnings("PatternVariableCanBeUsed")
            Iterable<?> iter = (Iterable<?>) src;
            srcCollection = CollectKit.addAll(new ArrayList<>(), iter);
        } else {
            return ObjectConverter.UNSUPPORTED;
        }
        int size = srcCollection.size();
        Collection<Object> newCollection = collectionFunc.apply(size);
        if (newCollection == null) {
            return ObjectConverter.UNSUPPORTED;
        }
        for (Object srcElement : srcCollection) {
            Object targetElement = converter.convert(srcElement, srcComponentType, targetComponentType, options);
            newCollection.add(targetElement);
        }
        return newCollection;
    }

    private @Nullable Type resolveComponentType(@Nonnull Type type) {
        try {
            return TypeKit.resolveActualTypeArguments(type, Iterable.class).get(0);
        } catch (ReflectionException e) {
            return null;
        }
    }

    private Object toDataObject(
        @Nonnull Object src,
        @Nonnull Type srcType,
        @Nonnull Class<?> rawTarget,
        @Nonnull Type target,
        @Nonnull ObjectConverter converter,
        @Nonnull Option<?, ?> @Nonnull ... options
    ) throws Exception {
        BeanCopier beanCopier = ConvertOption.getBeanCopier(options);
        if (Map.class.isAssignableFrom(rawTarget)) {
            Object targetObject = MapGenerator.defaultGenerator().generate(rawTarget, 0);
            if (targetObject == null) {
                return ObjectConverter.UNSUPPORTED;
            }
            beanCopier.copyProperties(src, srcType, targetObject, target, converter, converter, options);
            return targetObject;
        }
        BeanIntrospector introspector = ConvertOption.getBeanIntrospector(options);
        BeanType targetBeanType = introspector.introspect(target);
        if (targetBeanType == null) {
            return ObjectConverter.UNSUPPORTED;
        }
        BeanBuilder targetBuilder = targetBeanType.newBuilder();
        if (targetBuilder == null) {
            return ObjectConverter.UNSUPPORTED;
        }
        beanCopier.copyProperties(
            src, srcType, targetBuilder, converter, converter, options
        );
        return targetBuilder.build();
    }

    private interface ClassConverter {
        @Nullable Object convert(
            @Nonnull Object src,
            @Nonnull Type srcType,
            @Nonnull Class<?> target,
            @Nonnull ObjectConverter converter,
            @Nonnull Option<?, ?> @Nonnull ... options
        ) throws Exception;
    }

    private static final class TargetClasses {

        private static final @Nonnull Map<@Nonnull Type, @Nonnull ClassConverter> TARGET_CONVERTERS;

        static {
            TARGET_CONVERTERS = new HashMap<>();
            TARGET_CONVERTERS.put(String.class, StringClassConverter.INST);
            TARGET_CONVERTERS.put(CharSequence.class, StringClassConverter.INST);
            TARGET_CONVERTERS.put(boolean.class, BooleanClassConverter.INST);
            TARGET_CONVERTERS.put(byte.class, NumberClassConverter.INST);
            TARGET_CONVERTERS.put(short.class, NumberClassConverter.INST);
            TARGET_CONVERTERS.put(char.class, NumberClassConverter.INST);
            TARGET_CONVERTERS.put(int.class, NumberClassConverter.INST);
            TARGET_CONVERTERS.put(long.class, NumberClassConverter.INST);
            TARGET_CONVERTERS.put(float.class, NumberClassConverter.INST);
            TARGET_CONVERTERS.put(double.class, NumberClassConverter.INST);
            TARGET_CONVERTERS.put(Boolean.class, BooleanClassConverter.INST);
            TARGET_CONVERTERS.put(Byte.class, NumberClassConverter.INST);
            TARGET_CONVERTERS.put(Short.class, NumberClassConverter.INST);
            TARGET_CONVERTERS.put(Character.class, NumberClassConverter.INST);
            TARGET_CONVERTERS.put(Integer.class, NumberClassConverter.INST);
            TARGET_CONVERTERS.put(Long.class, NumberClassConverter.INST);
            TARGET_CONVERTERS.put(Float.class, NumberClassConverter.INST);
            TARGET_CONVERTERS.put(Double.class, NumberClassConverter.INST);
            TARGET_CONVERTERS.put(BigInteger.class, NumberClassConverter.INST);
            TARGET_CONVERTERS.put(BigDecimal.class, NumberClassConverter.INST);
            TARGET_CONVERTERS.put(Number.class, NumberClassConverter.INST);
            TARGET_CONVERTERS.put(Date.class, DateClassConverter.INST);
            TARGET_CONVERTERS.put(Instant.class, DateClassConverter.INST);
            TARGET_CONVERTERS.put(LocalDateTime.class, DateClassConverter.INST);
            TARGET_CONVERTERS.put(ZonedDateTime.class, DateClassConverter.INST);
            TARGET_CONVERTERS.put(OffsetDateTime.class, DateClassConverter.INST);
            TARGET_CONVERTERS.put(LocalDate.class, DateClassConverter.INST);
            TARGET_CONVERTERS.put(LocalTime.class, DateClassConverter.INST);
        }

        public static @Nullable CommonConverter.ClassConverter get(@Nonnull Class<?> target) {
            return TARGET_CONVERTERS.get(target);
        }
    }

    private enum StringClassConverter implements ClassConverter {

        INST;

        @Override
        public @Nullable Object convert(
            @Nonnull Object src,
            @Nonnull Type srcType,
            @Nonnull Class<?> target,
            @Nonnull ObjectConverter converter,
            @Nonnull Option<?, ?> @Nonnull ... options
        ) throws Exception {
            if (src instanceof char[]) {
                return new String((char[]) src);
            }
            if (src instanceof Number) {
                NumberFormatter formatter = numberFormatter(options);
                return formatter.format((Number) src);
            }
            if (src instanceof Date) {
                DateFormatter formatter = dateFormatter(options);
                return formatter.format((Date) src);
            }
            if (src instanceof TemporalAccessor) {
                DateFormatter formatter = dateFormatter(options);
                return formatter.format((TemporalAccessor) src);
            }
            if (src instanceof byte[]) {
                return new String((byte[]) src, ConvertOption.getCharset(options));
            }
            if (src instanceof ByteBuffer) {
                return BufferKit.string((ByteBuffer) src, ConvertOption.getCharset(options));
            }
            if (src instanceof Reader) {
                return ConvertOption.getCharIO(options).string((Reader) src);
            }
            if (src instanceof InputStream) {
                return ConvertOption.getByteIO(options).string((InputStream) src, ConvertOption.getCharset(options));
            }
            if (src instanceof ReadableByteChannel) {
                return ConvertOption.getByteIO(options).string(
                    (ReadableByteChannel) src, ConvertOption.getCharset(options)
                );
            }
            return src.toString();
        }
    }

    private enum NumberClassConverter implements ClassConverter {

        INST;

        @Override
        public @Nullable Object convert(
            @Nonnull Object src,
            @Nonnull Type srcType,
            @Nonnull Class<?> target,
            @Nonnull ObjectConverter converter,
            @Nonnull Option<?, ?> @Nonnull ... options
        ) {
            if (src instanceof String) {
                return NumberKit.parse((String) src, target);
            }
            // date to long
            if (target.equals(Long.class) || target.equals(long.class)) {
                if (src instanceof Date) {
                    return ((Date) src).getTime();
                }
                if (src instanceof TemporalAccessor) {
                    @SuppressWarnings("PatternVariableCanBeUsed")
                    TemporalAccessor ta = (TemporalAccessor) src;
                    DateFormatter formatter = dateFormatter(options);
                    Date date = formatter.toDate(ta);
                    return date.getTime();
                }
            }
            if (src instanceof Number) {
                @SuppressWarnings("PatternVariableCanBeUsed")
                Number srcNum = (Number) src;
                return NumberKit.toNumber(srcNum, target);
            }
            return ObjectConverter.UNSUPPORTED;
        }
    }

    private enum BooleanClassConverter implements ClassConverter {

        INST;

        @Override
        public @Nullable Object convert(
            @Nonnull Object src,
            @Nonnull Type srcType,
            @Nonnull Class<?> target,
            @Nonnull ObjectConverter converter,
            @Nonnull Option<?, ?> @Nonnull ... options
        ) {
            if (src instanceof Boolean) {
                return src;
            }
            if (src instanceof Number) {
                return ((Number) src).intValue() != 0;
            }
            if (src instanceof String) {
                return "true".equalsIgnoreCase((String) src);
            }
            return ObjectConverter.UNSUPPORTED;
        }
    }

    private enum DateClassConverter implements ClassConverter {

        INST;

        @Override
        public @Nullable Object convert(
            @Nonnull Object src,
            @Nonnull Type srcType,
            @Nonnull Class<?> target,
            @Nonnull ObjectConverter converter,
            @Nonnull Option<?, ?> @Nonnull ... options
        ) {
            if (src instanceof String) {
                return dateFormatter(options).parse((String) src, target);
            }
            if (src instanceof Date) {
                return dateFormatter(options).toDate((Date) src, target);
            }
            if (src instanceof Long) {
                Date date = new Date((Long) src);
                return dateFormatter(options).toDate(date, target);
            }
            if (src instanceof TemporalAccessor) {
                return dateFormatter(options).toDate((TemporalAccessor) src, target);
            }
            return ObjectConverter.UNSUPPORTED;
        }
    }

    private static @Nonnull DateFormatter dateFormatter(@Nonnull Option<?, ?> @Nonnull [] options) {
        DateFormatter formatter = OptionKit.findValue(ConvertOption.DATE_FORMATTER, options);
        if (formatter != null) {
            return formatter;
        }
        DatePattern pattern = findDatePattern(options);
        if (pattern == null) {
            return DateFormatter.defaultFormatter();
        }
        ZoneId zoneId = pattern.zoneId().isEmpty() ? ZoneId.systemDefault() : ZoneId.of(pattern.zoneId());
        return pattern.locale().isEmpty()
            ? DateFormatter.ofPattern(pattern.value(), zoneId)
            : DateFormatter.ofPattern(pattern.value(), zoneId, Locale.forLanguageTag(pattern.locale()));
    }

    private static @Nullable DatePattern findDatePattern(@Nonnull Option<?, ?> @Nonnull [] options) {
        DatePattern pattern = annotationOf(ConvertOption.getTargetPropertyType(options), DatePattern.class);
        if (pattern != null) {
            return pattern;
        }
        pattern = annotationOf(ConvertOption.getSourcePropertyType(options), DatePattern.class);
        if (pattern != null) {
            return pattern;
        }
        pattern = annotationOf(ConvertOption.getTargetBeanType(options), DatePattern.class);
        if (pattern != null) {
            return pattern;
        }
        return annotationOf(ConvertOption.getSourceBeanType(options), DatePattern.class);
    }

    private static @Nonnull NumberFormatter numberFormatter(@Nonnull Option<?, ?> @Nonnull [] options) {
        NumberFormatter formatter = OptionKit.findValue(ConvertOption.NUMBER_FORMATTER, options);
        if (formatter != null) {
            return formatter;
        }
        NumberPattern pattern = findNumberPattern(options);
        if (pattern == null) {
            return NumberFormatter.common();
        }
        return pattern.locale().isEmpty()
            ? NumberFormatter.ofPattern(pattern.value())
            : NumberFormatter.ofPattern(pattern.value(), Locale.forLanguageTag(pattern.locale()));
    }

    private static @Nullable NumberPattern findNumberPattern(@Nonnull Option<?, ?> @Nonnull [] options) {
        NumberPattern pattern = annotationOf(ConvertOption.getTargetPropertyType(options), NumberPattern.class);
        if (pattern != null) {
            return pattern;
        }
        pattern = annotationOf(ConvertOption.getSourcePropertyType(options), NumberPattern.class);
        if (pattern != null) {
            return pattern;
        }
        pattern = annotationOf(ConvertOption.getTargetBeanType(options), NumberPattern.class);
        if (pattern != null) {
            return pattern;
        }
        return annotationOf(ConvertOption.getSourceBeanType(options), NumberPattern.class);
    }

    private static <A extends Annotation> @Nullable A annotationOf(
        @Nullable PropertyType property,
        @Nonnull Class<A> annotationType
    ) {
        if (property == null) {
            return null;
        }
        AnnotationEntry<A> entry = property.getAnnotation(annotationType);
        return entry == null ? null : entry.annotation();
    }

    private static <A extends Annotation> @Nullable A annotationOf(
        @Nullable BeanType beanType,
        @Nonnull Class<A> annotationType
    ) {
        if (beanType == null) {
            return null;
        }
        AnnotationEntry<A> entry = beanType.getAnnotation(annotationType);
        return entry == null ? null : entry.annotation();
    }
}
