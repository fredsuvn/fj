package space.sunqian.fj.base.exception;

import space.sunqian.annotation.Nonnull;

import java.lang.reflect.Type;

/**
 * Thrown when an unknown primitive type is encountered.
 *
 * @author sunqian
 */
public class UnknownPrimitiveTypeException extends UnknownTypeException {

    @SuppressWarnings("MissingSerialAnnotation")
    private static final long serialVersionUID = 1L;

    /**
     * Constructs an exception with the unknown primitive type.
     *
     * @param type the unknown primitive type
     */
    public UnknownPrimitiveTypeException(@Nonnull Type type) {
        super(type, "primitive");
    }
}
