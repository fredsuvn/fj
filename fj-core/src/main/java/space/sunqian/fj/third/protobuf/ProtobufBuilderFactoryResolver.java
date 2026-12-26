package space.sunqian.fj.third.protobuf;

import com.google.protobuf.Message;
import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.annotation.ThreadSafe;
import space.sunqian.fj.Fj;
import space.sunqian.fj.base.exception.UnsupportedEnvException;
import space.sunqian.fj.invoke.Invocable;
import space.sunqian.fj.object.builder.BuilderFactory;
import space.sunqian.fj.object.builder.BuilderFactoryResolver;
import space.sunqian.fj.object.builder.ObjectBuilderException;

import java.lang.reflect.Method;
import java.lang.reflect.Type;

/**
 * {@link BuilderFactoryResolver} implementation for
 * <a href="https://github.com/protocolbuffers/protobuf">Protocol Buffers</a>, which can be used as follows:
 * <pre>{@code
 * BuilderFactoryResolver baseResolver = ...;
 * BuilderFactoryResolver protoResolver = BuilderFactoryResolver.composite(
 *     ProtobufBuilderFactoryResolver.getInstance(),
 *     baseResolver
 * );
 * }</pre>
 * To use this class, the {@code com.google.protobuf} package must be available in the runtime environment. In this
 * environment, the {@link BuilderFactoryResolver#defaultResolver()} will automatically load this resolver.
 *
 * @author sunqian
 */
@ThreadSafe
public class ProtobufBuilderFactoryResolver implements BuilderFactoryResolver {

    private static final @Nonnull ProtobufBuilderFactoryResolver INST = new ProtobufBuilderFactoryResolver();

    /**
     * Returns the same instance of this resolver.
     *
     * @return the same instance of this resolver
     */
    public static @Nonnull ProtobufBuilderFactoryResolver getInstance() {
        return INST;
    }

    /**
     * Constructs a new resolver instance. This constructor will check whether the protobuf package is available in the
     * current environment.
     *
     * @throws UnsupportedEnvException if the protobuf package is not available in the current environment.
     */
    public ProtobufBuilderFactoryResolver() throws UnsupportedEnvException {
        Fj.uncheck(() -> Class.forName("com.google.protobuf.Message"), UnsupportedEnvException::new);
    }

    @Override
    public @Nullable BuilderFactory resolve(@Nonnull Type target) throws ObjectBuilderException {
        // Check whether it is a protobuf object
        if (!(target instanceof Class<?>)) {
            return null;
        }
        @SuppressWarnings("PatternVariableCanBeUsed")
        Class<?> rawTarget = (Class<?>) target;
        boolean isBuilder = Message.Builder.class.isAssignableFrom(rawTarget);
        boolean isProtobuf = isBuilder || Message.class.isAssignableFrom(rawTarget);
        if (!isProtobuf) {
            return null;
        }
        return Fj.uncheck(() -> {
            if (isBuilder) {
                Method buildMethod = rawTarget.getMethod("build");
                Class<?> messageType = buildMethod.getReturnType();
                Method builderMethod = messageType.getMethod("newBuilder");
                return new ImplForBuilder(builderMethod, target);
            } else {
                Method builderMethod = rawTarget.getMethod("newBuilder");
                Class<?> builderType = builderMethod.getReturnType();
                Method buildMethod = builderType.getMethod("build");
                return new ImplForMessage(builderMethod, buildMethod, builderType);
            }
        }, ObjectBuilderException::new);
    }

    @ThreadSafe
    private static final class ImplForBuilder implements BuilderFactory {

        private final @Nonnull Invocable builder;
        private final @Nonnull Type builderType;

        private ImplForBuilder(@Nonnull Method builderMethod, @Nonnull Type builderType) {
            this.builder = Invocable.of(builderMethod);
            this.builderType = builderType;
        }

        @Override
        public @Nonnull Type builderType() {
            return builderType;
        }

        @Override
        public @Nonnull Type targetType() {
            return builderType;
        }

        @Override
        public @Nonnull Object createBuilder() throws ObjectBuilderException {
            return Fj.uncheck(() -> builder.invoke(null), ObjectBuilderException::new);
        }

        @Override
        public @Nonnull Object buildTarget(@Nonnull Object builder) throws ObjectBuilderException {
            return builder;
        }
    }

    @ThreadSafe
    private static final class ImplForMessage implements BuilderFactory {

        private final @Nonnull Invocable builder;
        private final @Nonnull Invocable build;
        private final @Nonnull Type builderType;
        private final @Nonnull Type messageType;

        private ImplForMessage(
            @Nonnull Method builderMethod, @Nonnull Method buildMethod, @Nonnull Type builderType
        ) {
            this.builder = Invocable.of(builderMethod);
            this.build = Invocable.of(buildMethod);
            this.builderType = builderType;
            this.messageType = buildMethod.getReturnType();
        }

        @Override
        public @Nonnull Type builderType() {
            return builderType;
        }

        @Override
        public @Nonnull Type targetType() {
            return messageType;
        }

        @Override
        public @Nonnull Object createBuilder() throws ObjectBuilderException {
            return Fj.uncheck(() -> builder.invoke(null), ObjectBuilderException::new);
        }

        @Override
        public @Nonnull Object buildTarget(@Nonnull Object builder) throws ObjectBuilderException {
            return Fj.uncheck(() -> build.invoke(builder), ObjectBuilderException::new);
        }
    }
}
