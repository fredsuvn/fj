package space.sunqian.fj.base.exception;

import space.sunqian.annotation.Nonnull;

import java.lang.reflect.Type;

/**
 * Thrown when an unknown array type is encountered.
 *
 * @author sunqian
 */
public class UnknownArrayTypeException extends UnknownTypeException {

    @SuppressWarnings("MissingSerialAnnotation")
    private static final long serialVersionUID = 1L;

    /**
     * Constructs an exception with the unknown array type.
     *
     * @param type the unknown array type
     */
    public UnknownArrayTypeException(@Nonnull Type type) {
        super(type, "array");
    }
}
