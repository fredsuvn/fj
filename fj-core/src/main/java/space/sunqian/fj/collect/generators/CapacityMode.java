package space.sunqian.fj.collect.generators;

/**
 * Specifies how a collection generator creates a non-preset concrete collection class.
 *
 * @author sunqian
 */
public enum CapacityMode {

    /**
     * Creates the collection with its public no-argument constructor and ignores the initial capacity.
     */
    NO_ARG,

    /**
     * Creates the collection with its public constructor accepting one {@code int} when available, otherwise falls
     * back to its public no-argument constructor.
     */
    INT_CONSTRUCTOR
}
