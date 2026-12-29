package space.sunqian.fj.third.protobuf;

import com.google.protobuf.ByteString;
import com.google.protobuf.LazyStringArrayList;
import com.google.protobuf.ProtocolStringList;
import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.fj.Fj;
import space.sunqian.fj.base.exception.UnsupportedEnvException;
import space.sunqian.fj.base.lang.Option;
import space.sunqian.fj.object.convert.ObjectConverter;

import java.lang.reflect.Type;
import java.util.List;

/**
 * {@link ObjectConverter} implementation for
 * <a href="https://github.com/protocolbuffers/protobuf">Protocol Buffers</a>, can be quickly used through similar
 * codes:
 * <pre>{@code
 * ObjectConverter converter = ...;
 * ObjectConverter protoConverter = converter
 *     .withFirstConverter(ProtobufConverter.getInstance());
 * }</pre>
 * <p>
 * This converter provides support for {@link ProtocolStringList} and {@link ByteString}.
 * <p>
 * To use this class, the protobuf package {@code com.google.protobuf} must in the runtime environment. And in this
 * environment, the {@link ObjectConverter#defaultConverter()} will automatically load this converter.
 *
 * @author sunqian
 */
public class ProtobufConverter implements ObjectConverter {

    private static final @Nonnull ProtobufConverter INST = new ProtobufConverter();

    /**
     * Returns a same one instance of this converter.
     */
    public static @Nonnull ProtobufConverter getInstance() {
        return INST;
    }

    /**
     * Constructs a new converter instance. This constructor will check whether the protobuf package is available in the
     * current environment.
     *
     * @throws UnsupportedEnvException if the protobuf package is not available in the current environment.
     */
    public ProtobufConverter() throws UnsupportedEnvException {
        Fj.uncheck(() -> Class.forName("com.google.protobuf.Message"), UnsupportedEnvException::new);
    }

    @Override
    public Object convert(
        @Nullable Object src,
        @Nonnull Type srcType,
        @Nonnull Type targetType,
        @Nonnull ObjectConverter converter,
        @Nonnull Option<?, ?> @Nonnull ... options
    ) throws Exception {
        if (src == null) {
            return ObjectConverter.UNSUPPORTED;
        }
        if (src instanceof ByteString) {
            @SuppressWarnings("PatternVariableCanBeUsed")
            ByteString bs = (ByteString) src;
            return converter.convert(bs.asReadOnlyByteBuffer(), srcType, targetType, converter, options);
        } else if (targetType.equals(ByteString.class)) {
            Object ret = converter.convert(src, srcType, byte[].class, converter, options);
            if (ret instanceof byte[]) {
                return ByteString.copyFrom((byte[]) ret);
            }
        } else if (targetType.equals(ProtocolStringList.class)) {
            Object ret = converter.convert(
                src, srcType, ProtobufBeanIntrospector.StringListTypeRef.SINGLETON.type(), converter, options
            );
            if (ret instanceof List) {
                List<String> list = Fj.as(ret);
                return new LazyStringArrayList(list);
            }
        }
        return ObjectConverter.UNSUPPORTED;
    }
}
