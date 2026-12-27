package space.sunqian.fj.object.convert;

import space.sunqian.annotation.Immutable;
import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.annotation.ThreadSafe;
import space.sunqian.fj.base.FjLoader;
import space.sunqian.fj.base.lang.Option;
import space.sunqian.fj.object.convert.converters.AssignableConverter;
import space.sunqian.fj.object.convert.converters.CommonConverter;
import space.sunqian.fj.third.ThirdKit;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@ThreadSafe
final class ObjectConverterBack implements ObjectConverter {

    static final @Nonnull ObjectConverter DEFAULT = new ObjectConverterBack(
        FjLoader.loadInstances(
            FjLoader.tryLoadClass(
                ThirdKit.thirdClassName("protobuf", "ProtobufConverter"),
                "com.google.protobuf.Message"
            ),
            AssignableConverter.getInstance(),
            CommonConverter.getInstance()
        ),
        Collections.emptyList()
    );

    private final @Nonnull List<@Nonnull ObjectConverter> converters;
    private final @Nonnull List<@Nonnull Option<?, ?>> defaultOptions;

    ObjectConverterBack(
        @Nonnull List<@Nonnull ObjectConverter> converters,
        @Nonnull List<@Nonnull Option<?, ?>> defaultOptions
    ) {
        this.converters = Collections.unmodifiableList(new ArrayList<>(converters));
        this.defaultOptions = Collections.unmodifiableList(new ArrayList<>(defaultOptions));
    }

    @Override
    public @Nullable Object convert(
        @Nullable Object src,
        @Nonnull Type srcType,
        @Nonnull Type targetType,
        @Nonnull ObjectConverter converter,
        @Nonnull Option<?, ?> @Nonnull ... options
    ) throws Exception {
        for (ObjectConverter child : converters) {
            Object ret = child.convert(src, srcType, targetType, converter, options);
            if (ret != UNSUPPORTED) {
                return ret;
            }
        }
        return UNSUPPORTED;
    }

    @Override
    public @Nonnull @Immutable List<@Nonnull ObjectConverter> converters() {
        return converters;
    }

    @Override
    public @Nonnull @Immutable List<@Nonnull Option<?, ?>> defaultOptions() {
        return defaultOptions;
    }
}
