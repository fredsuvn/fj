package space.sunqian.fj.object.bean;

import space.sunqian.annotation.Immutable;
import space.sunqian.annotation.Nonnull;
import space.sunqian.fj.Fj;
import space.sunqian.fj.reflect.TypeKit;

import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.Map;

/**
 * Top interface of {@link MapMeta} and {@link BeanType}, presents the meta info of a data object.
 * <p>
 * A data object may be an instance of {@link Map} which can be introspected by {@link MapMetaIntrospector}, or a
 * non-map object which can be introspected by {@link BeanIntrospector}.
 *
 * @author sunqian
 */
@Immutable
public interface DataMeta {

    /**
     * Returns the type of the data object described by this {@link DataMeta}, typically is an instance of {@link Class}
     * or {@link ParameterizedType}.
     *
     * @return the type of the data object described by this {@link DataMeta}
     */
    @Nonnull
    Type genericType();

    /**
     * Returns the raw type of the {@link #genericType()}. The default implementation is:
     * <pre>{@code
     * return Kit.nonnull(TypeKit.getRawClass(genericType()), Object.class);
     * }</pre>
     *
     * @return the raw type of the {@link #genericType()}
     */
    default @Nonnull Class<?> rawType() {
        return Fj.nonnull(TypeKit.getRawClass(genericType()), Object.class);
    }

    /**
     * Returns whether this meta is an instance of {@link MapMeta}.
     *
     * @return whether this meta is an instance of {@link MapMeta}.
     */
    boolean isMapMeta();

    /**
     * Returns this instance as an instance of {@link MapMeta}.
     *
     * @return this instance as an instance of {@link MapMeta}
     * @throws ClassCastException if this meta is not an instance of {@link MapMeta}
     */
    default @Nonnull MapMeta asMapMeta() throws ClassCastException {
        return (MapMeta) this;
    }

    /**
     * Returns whether this meta is an instance of {@link BeanType}.
     *
     * @return whether this meta is an instance of {@link BeanType}.
     */
    boolean isObjectMeta();

    /**
     * Returns this instance as an instance of {@link BeanType}.
     *
     * @return this instance as an instance of{@link BeanType}
     * @throws ClassCastException if this meta is not an instance of {@link BeanType}
     */
    default @Nonnull BeanType asObjectMeta() throws ClassCastException {
        return (BeanType) this;
    }
}
