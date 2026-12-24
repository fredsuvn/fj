package space.sunqian.fj.object.convert;

import space.sunqian.annotation.Immutable;
import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.annotation.RetainedParam;
import space.sunqian.annotation.ThreadSafe;
import space.sunqian.fj.Fj;
import space.sunqian.fj.base.FjLoader;
import space.sunqian.fj.base.lang.Option;
import space.sunqian.fj.base.lang.OptionKit;
import space.sunqian.fj.object.convert.handlers.AssignableConvertHandler;
import space.sunqian.fj.object.convert.handlers.CommonConvertHandler;
import space.sunqian.fj.third.ThirdKit;

import java.lang.reflect.Type;
import java.util.Collections;
import java.util.List;

@ThreadSafe
final class ObjectConverterBack implements ObjectConverter, ObjectConverter.Handler {

    static final @Nonnull ObjectConverterBack DEFAULT = new ObjectConverterBack(FjLoader.loadInstances(
        FjLoader.tryLoadClass(
            ThirdKit.thirdClassName("protobuf", "ProtobufConvertHandler"),
            "com.google.protobuf.Message"
        ),
        AssignableConvertHandler.getInstance(),
        CommonConvertHandler.getInstance()
    ), Collections.emptyList());

    private final @Nonnull List<ObjectConverter.@Nonnull Handler> handlers;
    private final @Nonnull List<@Nonnull Option<?, ?>> defaultOptions;
    private final @Nonnull Option<?, ?> @Nonnull [] defaultOptionsArray;

    ObjectConverterBack(
        @Nonnull @RetainedParam List<ObjectConverter.@Nonnull Handler> handlers,
        @Nonnull @RetainedParam List<@Nonnull Option<?, ?>> defaultOptions
    ) {
        this.handlers = Collections.unmodifiableList(handlers);
        this.defaultOptions = Collections.unmodifiableList(defaultOptions);
        this.defaultOptionsArray = defaultOptions.toArray(new Option[0]);
    }

    @Override
    public @Nullable Object convert(
        @Nullable Object src,
        @Nonnull Type srcType,
        @Nonnull Type targetType,
        @Nonnull Option<?, ?> @Nonnull ... options
    ) throws ObjectConvertException {
        @Nonnull Option<?, ?> @Nonnull [] actualOptions = OptionKit.mergeOptions(defaultOptionsArray, options);
        for (Handler handler : handlers()) {
            Object ret;
            try {
                ret = handler.convert(src, srcType, targetType, this, actualOptions);
            } catch (Exception e) {
                throw new ObjectConvertException(e);
            }
            if (ret == Status.HANDLER_CONTINUE) {
                continue;
            }
            if (ret == Status.HANDLER_BREAK) {
                throw new UnsupportedObjectConvertException(src, srcType, targetType, this, actualOptions);
            }
            return Fj.as(ret);
        }
        throw new UnsupportedObjectConvertException(src, srcType, targetType, this, actualOptions);
    }

    @Override
    public @Nonnull @Immutable List<@Nonnull Handler> handlers() {
        return handlers;
    }

    @Override
    public @Nonnull @Immutable List<@Nonnull Option<?, ?>> defaultOptions() {
        return defaultOptions;
    }

    @Override
    public @Nonnull Handler asHandler() {
        return this;
    }

    @Override
    public @Nullable Object convert(
        @Nullable Object src,
        @Nonnull Type srcType,
        @Nonnull Type targetType,
        @Nonnull ObjectConverter converter,
        @Nonnull Option<?, ?> @Nonnull ... options
    ) throws Exception {
        try {
            return convert(src, srcType, targetType, options);
        } catch (UnsupportedObjectConvertException e) {
            return Status.HANDLER_CONTINUE;
        }
    }
}
