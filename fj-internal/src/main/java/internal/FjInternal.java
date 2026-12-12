package internal;

import space.sunqian.annotation.Nonnull;

/**
 * Helpers shared by the internal modules.
 *
 * @author sunqian
 */
public final class FjInternal {

    /**
     * Resolves the JDK feature version from the value of {@code java.specification.version}.
     *
     * @param version the specification version, such as {@code "1.8"} or {@code "17"}
     * @return the feature version, such as {@code 8} or {@code 17}
     * @throws NumberFormatException if the version is not a number
     */
    public static int resolveJdkVersion(@Nonnull String version) throws NumberFormatException {
        if (version.startsWith("1.")) {
            version = version.substring(2);
        }
        return Integer.parseInt(version);
    }

    /**
     * Clamps the required JDK version to the minimum supported version.
     *
     * @param version the required JDK feature version
     * @return the version, or {@code 8} if it is less than {@code 8}
     */
    public static int clampJdkVersion(int version) {
        return Math.max(version, 8);
    }

    private FjInternal() {
    }
}
