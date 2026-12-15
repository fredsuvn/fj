package space.sunqian.fj.object.bean.handlers;

import space.sunqian.annotation.Nonnull;
import space.sunqian.fj.base.FjLoader;
import space.sunqian.fj.object.bean.BeanIntrospector;

/**
 * This implementation of {@link BeanIntrospector.Handler} is used to introspect {@code record} classes, and it is
 * automatically loaded if the current JVM version supports {@code record} classes (typically JVM version 16 or
 * higher).
 * <p>
 * Using {@link #getInstance()} method can obtain the same instance.
 *
 * @author sunqian
 */
public class RecordMetaHandler implements BeanIntrospector.Handler {

    private static final @Nonnull RecordMetaHandler INST = new RecordMetaHandler();

    private static final BeanIntrospector.@Nonnull Handler HANDLER = FjLoader.loadImplByJvm(
        RecordMetaHandler.class, BeanIntrospector.Handler.class, 16
    );

    /**
     * Returns an instance of this handler. This method always returns the same instance.
     *
     * @return an instance of this handler
     */
    public static @Nonnull RecordMetaHandler getInstance() {
        return INST;
    }

    @Override
    public boolean introspect(BeanIntrospector.@Nonnull Context context) throws Exception {
        return HANDLER.introspect(context);
    }
}
