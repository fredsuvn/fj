package space.sunqian.fj.base.exception;

import space.sunqian.annotation.Nonnull;

import java.lang.reflect.Type;

/**
 * Thrown when an unknown type is encountered.
 *
 * @author sunqian
 */
public class UnknownTypeException extends FjRuntimeException {

    @SuppressWarnings("MissingSerialAnnotation")
    private static final long serialVersionUID = 1L;

    private static @Nonnull String toMessage(@Nonnull Type type) {
        return "Unknown type: " + type + ".";
    }

    private static @Nonnull String toMessage(@Nonnull Type type, @Nonnull String keyword) {
        return "Unknown " + keyword + " type: " + type + ".";
    }

    private static @Nonnull String toMessage(@Nonnull String typeName) {
        return "Unknown type: " + typeName + ".";
    }

    /**
     * Constructs an exception with the unknown type.
     *
     * @param type the unknown type
     */
    public UnknownTypeException(@Nonnull Type type) {
        super(toMessage(type));
    }

    /**
     * Constructs an exception with the unknown type and the keyword describing it. The message is
     * {@code "Unknown " + keyword + " type: " + type + "."}.
     *
     * @param type    the unknown type
     * @param keyword the keyword describing the type
     */
    public UnknownTypeException(@Nonnull Type type, @Nonnull String keyword) {
        super(toMessage(type, keyword));
    }

    /**
     * Constructs an exception with the name of the unknown type.
     *
     * @param typeName the name of the unknown type
     */
    public UnknownTypeException(@Nonnull String typeName) {
        super(toMessage(typeName));
    }
}
