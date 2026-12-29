package space.sunqian.fj.object.bean;

import space.sunqian.annotation.Immutable;
import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.annotation.ThreadSafe;
import space.sunqian.fj.Fj;
import space.sunqian.fj.base.lang.Option;
import space.sunqian.fj.base.lang.OptionKit;
import space.sunqian.fj.object.convert.ConvertOption;
import space.sunqian.fj.object.convert.ObjectConverter;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@ThreadSafe
final class BeanCopierBack implements BeanCopier {

    private static final @Nonnull BeanCopier DEFAULT = new BeanCopierBack(Collections.emptyList());

    private final @Nonnull List<@Nonnull Option<?, ?>> defaultOptions;
    private final @Nonnull Option<?, ?> @Nonnull [] defaultOptionsArray;

    private BeanCopierBack(@Nonnull List<@Nonnull Option<?, ?>> defaultOptions) {
        this.defaultOptions = Collections.unmodifiableList(new ArrayList<>(defaultOptions));
        this.defaultOptionsArray = defaultOptions.toArray(new Option[0]);
    }

    static @Nonnull BeanCopier defaultCopier() {
        return DEFAULT;
    }

    static @Nonnull BeanCopier withDefaultOptions(
        @Nonnull BeanCopier copier,
        @Nonnull List<@Nonnull Option<?, ?>> defaultOptions
    ) {
        return new DefaultOptionsCopier(copier, defaultOptions);
    }

    @Override
    public void copyProperties(
        @Nonnull Object src,
        @Nonnull Type srcType,
        @Nonnull Object dst,
        @Nonnull Type dstType,
        @Nonnull ObjectConverter keyConverter,
        @Nonnull ObjectConverter valueConverter,
        @Nonnull Option<?, ?> @Nonnull ... options
    ) throws BeanCopyException {
        copyProperties0(
            src, srcType, dst, null, dstType, keyConverter, valueConverter, options
        );
    }

    @Override
    public void copyProperties(
        @Nonnull Object src,
        @Nonnull Type srcType,
        @Nonnull BeanBuilder dst,
        @Nonnull ObjectConverter keyConverter,
        @Nonnull ObjectConverter valueConverter,
        @Nonnull Option<?, ?> @Nonnull ... options
    ) throws BeanCopyException {
        BeanType dstMeta = dst.beanType();
        copyProperties0(
            src, srcType, dst, dstMeta, dstMeta.genericType(), keyConverter, valueConverter, options
        );
    }

    private void copyProperties0(
        @Nonnull Object src,
        @Nonnull Type srcType,
        @Nonnull Object dst,
        @Nullable BeanType dstMetaOverride,
        @Nonnull Type dstType,
        @Nonnull ObjectConverter keyConverter,
        @Nonnull ObjectConverter valueConverter,
        @Nonnull Option<?, ?> @Nonnull ... options
    ) throws BeanCopyException {
        try {
            @Nonnull Option<?, ?> @Nonnull [] actualOptions = OptionKit.mergeOptions(defaultOptionsArray, options);
            @Nonnull Option<?, ?> @Nonnull [] baseOptions = withoutMetadataOptions(actualOptions);
            boolean builderTarget = dstMetaOverride != null;
            if (src instanceof Map) {
                MapType srcMeta = introspectMap((Map<?, ?>) src, srcType, actualOptions);
                if (!builderTarget && dst instanceof Map) {
                    MapType dstMeta = introspectMap((Map<?, ?>) dst, dstType, actualOptions);
                    mapToMap(
                        Fj.as(src), srcMeta, Fj.as(dst), dstMeta, keyConverter, valueConverter, baseOptions
                    );
                } else {
                    BeanIntrospector dstIntrospector = ConvertOption.getBeanIntrospector(actualOptions);
                    BeanType dstMeta = builderTarget
                        ? Fj.asNonnull(dstMetaOverride)
                        : introspectObject(dst, dstIntrospector, dstType, actualOptions);
                    BeanBuilder dstBuilder = builderTarget ? (BeanBuilder) dst : null;
                    mapToObject(
                        Fj.as(src), srcMeta, dst, dstMeta, dstBuilder,
                        keyConverter, valueConverter, baseOptions
                    );
                }
            } else {
                BeanIntrospector srcIntrospector = ConvertOption.getBeanIntrospector(actualOptions);
                BeanType srcMeta = introspectObject(src, srcIntrospector, srcType, actualOptions);
                if (!builderTarget && dst instanceof Map) {
                    MapType dstMeta = introspectMap((Map<?, ?>) dst, dstType, actualOptions);
                    objectToMap(
                        src, srcMeta, Fj.as(dst), dstMeta, keyConverter, valueConverter, baseOptions
                    );
                } else {
                    BeanType dstMeta = builderTarget
                        ? Fj.asNonnull(dstMetaOverride)
                        : introspectObject(dst, srcIntrospector, dstType, actualOptions);
                    BeanBuilder dstBuilder = builderTarget ? (BeanBuilder) dst : null;
                    objectToObject(
                        src, srcMeta, dst, dstMeta, dstBuilder, keyConverter, valueConverter, baseOptions
                    );
                }
            }
        } catch (BeanCopyException e) {
            throw e;
        } catch (Exception e) {
            throw new BeanCopyException(e);
        }
    }

    private @Nonnull BeanType introspectObject(
        @Nonnull Object object,
        @Nonnull BeanIntrospector introspector,
        @Nonnull Type type,
        @Nonnull Option<?, ?> @Nonnull ... options
    ) {
        try {
            return requireBeanType(introspector, type);
        } catch (BeanException e) {
            if (ConvertOption.isStrictSourceTypeMode(options)) {
                throw e;
            }
            Type objType = object.getClass();
            if (Objects.equals(objType, type)) {
                throw e;
            }
            return requireBeanType(introspector, objType);
        }
    }

    private static @Nonnull BeanType requireBeanType(
        @Nonnull BeanIntrospector introspector,
        @Nonnull Type type
    ) {
        BeanType meta = introspector.introspect(type);
        if (meta == null) {
            throw new BeanException(type);
        }
        return meta;
    }

    private @Nonnull MapType introspectMap(
        @Nonnull Map<?, ?> object,
        @Nonnull Type type,
        @Nonnull Option<?, ?> @Nonnull ... options
    ) {
        try {
            return MapType.of(type);
        } catch (BeanException e) {
            if (ConvertOption.isStrictSourceTypeMode(options)) {
                throw e;
            }
            return MapType.of(object.getClass());
        }
    }

    private void mapToMap(
        @Nonnull Map<Object, Object> src,
        @Nonnull MapType srcMeta,
        @Nonnull Map<Object, Object> dst,
        @Nonnull MapType dstMeta,
        @Nonnull ObjectConverter keyConverter,
        @Nonnull ObjectConverter valueConverter,
        @Nonnull Option<?, ?> @Nonnull [] baseOptions
    ) {
        for (Map.Entry<Object, Object> entry : src.entrySet()) {
            Object srcKey = entry.getKey();
            Object srcValue = entry.getValue();
            if (BeanOption.isIgnoreProperty(srcKey, baseOptions)) {
                continue;
            }
            if (srcValue == null && BeanOption.isIgnoreNull(baseOptions)) {
                continue;
            }
            Object dstKey = keyConverter.convert(
                srcKey,
                srcMeta.keyType(),
                dstMeta.keyType(),
                metadataOptions(baseOptions, null, null, null, null)
            );
            Object dstValue = valueConverter.convert(
                srcValue,
                srcMeta.valueType(),
                dstMeta.valueType(),
                metadataOptions(baseOptions, null, null, null, null)
            );
            dst.put(dstKey, dstValue);
        }
    }

    private void mapToObject(
        @Nonnull Map<Object, Object> src,
        @Nonnull MapType srcMeta,
        @Nonnull Object dst,
        @Nonnull BeanType dstMeta,
        @Nullable BeanBuilder dstBuilder,
        @Nonnull ObjectConverter keyConverter,
        @Nonnull ObjectConverter valueConverter,
        @Nonnull Option<?, ?> @Nonnull [] baseOptions
    ) {
        for (Map.Entry<Object, Object> entry : src.entrySet()) {
            Object srcKey = entry.getKey();
            Object srcValue = entry.getValue();
            if (BeanOption.isIgnoreProperty(srcKey, baseOptions)) {
                continue;
            }
            if (srcValue == null && BeanOption.isIgnoreNull(baseOptions)) {
                continue;
            }
            String dstPropertyName = propertyNameOf(keyConverter.convert(
                srcKey,
                srcMeta.keyType(),
                String.class,
                metadataOptions(baseOptions, null, null, dstMeta, null)
            ));
            if (dstPropertyName == null) {
                continue;
            }
            PropertyType dstProperty = dstMeta.getProperty(dstPropertyName);
            if (dstProperty == null || (dstBuilder == null && !dstProperty.isWritable())) {
                continue;
            }
            Object dstValue = valueConverter.convert(
                srcValue,
                srcMeta.valueType(),
                dstProperty.genericType(),
                metadataOptions(baseOptions, null, null, dstMeta, dstProperty)
            );
            setValue(dstProperty, dst, dstBuilder, dstValue);
        }
    }

    private void objectToMap(
        @Nonnull Object src,
        @Nonnull BeanType srcMeta,
        @Nonnull Map<Object, Object> dst,
        @Nonnull MapType dstMeta,
        @Nonnull ObjectConverter keyConverter,
        @Nonnull ObjectConverter valueConverter,
        @Nonnull Option<?, ?> @Nonnull [] baseOptions
    ) {
        for (Map.Entry<String, PropertyType> entry : srcMeta.properties().entrySet()) {
            String srcPropertyName = entry.getKey();
            PropertyType srcProperty = entry.getValue();
            if (BeanOption.isIgnoreProperty(srcProperty.name(), baseOptions)) {
                continue;
            }
            if (!srcProperty.isReadable()) {
                continue;
            }
            if ("class".equals(srcPropertyName) && !BeanOption.isIncludeClass(baseOptions)) {
                continue;
            }
            Object srcValue = srcProperty.getValue(src);
            if (srcValue == null && BeanOption.isIgnoreNull(baseOptions)) {
                continue;
            }
            Object dstKey = keyConverter.convert(
                srcPropertyName,
                String.class,
                dstMeta.keyType(),
                metadataOptions(baseOptions, srcMeta, null, null, null)
            );
            Object dstValue = valueConverter.convert(
                srcValue,
                srcProperty.genericType(),
                dstMeta.valueType(),
                metadataOptions(baseOptions, srcMeta, srcProperty, null, null)
            );
            dst.put(dstKey, dstValue);
        }
    }

    private void objectToObject(
        @Nonnull Object src,
        @Nonnull BeanType srcMeta,
        @Nonnull Object dst,
        @Nonnull BeanType dstMeta,
        @Nullable BeanBuilder dstBuilder,
        @Nonnull ObjectConverter keyConverter,
        @Nonnull ObjectConverter valueConverter,
        @Nonnull Option<?, ?> @Nonnull [] baseOptions
    ) {
        for (Map.Entry<String, PropertyType> entry : srcMeta.properties().entrySet()) {
            String srcPropertyName = entry.getKey();
            PropertyType srcProperty = entry.getValue();
            if (BeanOption.isIgnoreProperty(srcProperty.name(), baseOptions)) {
                continue;
            }
            if (!srcProperty.isReadable()) {
                continue;
            }
            if ("class".equals(srcPropertyName) && !BeanOption.isIncludeClass(baseOptions)) {
                continue;
            }
            Object srcValue = srcProperty.getValue(src);
            if (srcValue == null && BeanOption.isIgnoreNull(baseOptions)) {
                continue;
            }
            String dstPropertyName = propertyNameOf(keyConverter.convert(
                srcPropertyName,
                String.class,
                String.class,
                metadataOptions(baseOptions, srcMeta, null, dstMeta, null)
            ));
            if (dstPropertyName == null) {
                continue;
            }
            PropertyType dstProperty = dstMeta.getProperty(dstPropertyName);
            if (dstProperty == null || (dstBuilder == null && !dstProperty.isWritable())) {
                continue;
            }
            Object dstValue = valueConverter.convert(
                srcValue,
                srcProperty.genericType(),
                dstProperty.genericType(),
                metadataOptions(baseOptions, srcMeta, srcProperty, dstMeta, dstProperty)
            );
            setValue(dstProperty, dst, dstBuilder, dstValue);
        }
    }

    private static void setValue(
        @Nonnull PropertyType property,
        @Nonnull Object dst,
        @Nullable BeanBuilder builder,
        @Nullable Object value
    ) {
        if (builder == null) {
            property.setValue(dst, value);
        } else {
            builder.set(property.name(), value);
        }
    }

    private static @Nullable String propertyNameOf(@Nullable Object converted) {
        if (converted == null) {
            return null;
        }
        if (!(converted instanceof String)) {
            throw new BeanCopyException("Converted property name is not a String: " + converted);
        }
        return (String) converted;
    }

    private static @Nonnull Option<?, ?> @Nonnull [] metadataOptions(
        @Nonnull Option<?, ?> @Nonnull [] baseOptions,
        @Nullable BeanType srcBeanType,
        @Nullable PropertyType srcPropertyType,
        @Nullable BeanType dstBeanType,
        @Nullable PropertyType dstPropertyType
    ) {
        Option<?, ?>[] result = baseOptions;
        if (srcBeanType != null) {
            result = OptionKit.mergeOptions(result, ConvertOption.sourceBeanType(srcBeanType));
        }
        if (srcPropertyType != null) {
            result = OptionKit.mergeOptions(result, ConvertOption.sourcePropertyType(srcPropertyType));
        }
        if (dstBeanType != null) {
            result = OptionKit.mergeOptions(result, ConvertOption.targetBeanType(dstBeanType));
        }
        if (dstPropertyType != null) {
            result = OptionKit.mergeOptions(result, ConvertOption.targetPropertyType(dstPropertyType));
        }
        return result;
    }

    private static @Nonnull Option<?, ?> @Nonnull [] withoutMetadataOptions(
        @Nonnull Option<?, ?> @Nonnull [] options
    ) {
        boolean hasMetadata = false;
        for (Option<?, ?> option : options) {
            if (isMetadataKey(option.key())) {
                hasMetadata = true;
                break;
            }
        }
        if (!hasMetadata) {
            return options;
        }
        List<Option<?, ?>> result = new ArrayList<>(options.length);
        for (Option<?, ?> option : options) {
            if (!isMetadataKey(option.key())) {
                result.add(option);
            }
        }
        return result.toArray(new Option[0]);
    }

    private static boolean isMetadataKey(@Nonnull Object key) {
        return key == ConvertOption.SOURCE_BEAN_TYPE
            || key == ConvertOption.TARGET_BEAN_TYPE
            || key == ConvertOption.SOURCE_PROPERTY_TYPE
            || key == ConvertOption.TARGET_PROPERTY_TYPE;
    }

    @Override
    public @Nonnull @Immutable List<@Nonnull Option<?, ?>> defaultOptions() {
        return defaultOptions;
    }

    @ThreadSafe
    private static final class DefaultOptionsCopier implements BeanCopier {

        private final @Nonnull BeanCopier copier;
        private final @Nonnull List<@Nonnull Option<?, ?>> defaultOptions;
        private final @Nonnull Option<?, ?> @Nonnull [] defaultOptionsArray;

        private DefaultOptionsCopier(
            @Nonnull BeanCopier copier,
            @Nonnull List<@Nonnull Option<?, ?>> defaultOptions
        ) {
            this.copier = copier;
            this.defaultOptions = Collections.unmodifiableList(new ArrayList<>(defaultOptions));
            this.defaultOptionsArray = defaultOptions.toArray(new Option[0]);
        }

        @Override
        public void copyProperties(
            @Nonnull Object src,
            @Nonnull Type srcType,
            @Nonnull Object dst,
            @Nonnull Type dstType,
            @Nonnull ObjectConverter keyConverter,
            @Nonnull ObjectConverter valueConverter,
            @Nonnull Option<?, ?> @Nonnull ... options
        ) throws BeanCopyException {
            @Nonnull Option<?, ?> @Nonnull [] actualOptions = OptionKit.mergeOptions(defaultOptionsArray, options);
            copier.copyProperties(src, srcType, dst, dstType, keyConverter, valueConverter, actualOptions);
        }

        @Override
        public void copyProperties(
            @Nonnull Object src,
            @Nonnull Type srcType,
            @Nonnull BeanBuilder dst,
            @Nonnull ObjectConverter keyConverter,
            @Nonnull ObjectConverter valueConverter,
            @Nonnull Option<?, ?> @Nonnull ... options
        ) throws BeanCopyException {
            @Nonnull Option<?, ?> @Nonnull [] actualOptions = OptionKit.mergeOptions(defaultOptionsArray, options);
            copier.copyProperties(src, srcType, dst, keyConverter, valueConverter, actualOptions);
        }

        @Override
        public @Nonnull @Immutable List<@Nonnull Option<?, ?>> defaultOptions() {
            return defaultOptions;
        }
    }
}
