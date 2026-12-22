package space.sunqian.fj.base.system;

import space.sunqian.annotation.Immutable;
import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.fj.Fj;
import space.sunqian.fj.collect.CollectKit;
import space.sunqian.fj.collect.SetKit;
import space.sunqian.fj.io.IORuntimeException;

import java.io.InputStream;
import java.net.URL;
import java.util.Enumeration;
import java.util.Set;

/**
 * Utilities for classpath resources. Resource paths are relative to the classpath root and must not start with "/"; for
 * example, {@code "data/config.properties"}.
 *
 * @author sunqian
 */
public final class ResourceKit {

    /**
     * Returns the resource URL of the given resource path. This method searches the classpath and does not expect the
     * given path to start with "/".
     *
     * @param path the given resource path
     * @return the resource URL of the given resource path, or {@code null} if not found
     */
    public static @Nullable URL findResource(@Nonnull String path) {
        ClassLoader classLoader = ClassLoader.getSystemClassLoader();
        return classLoader.getResource(path);
    }

    /**
     * Returns all resource URLs of the given resource path. This method searches the classpath and does not expect the
     * given path to start with "/".
     *
     * @param path the given resource path
     * @return an immutable set of all resource URLs of the given resource path, which may be empty if not found
     * @throws IORuntimeException if the classpath resources cannot be enumerated
     */
    public static @Nonnull @Immutable Set<@Nonnull URL> findResources(
        @Nonnull String path
    ) throws IORuntimeException {
        ClassLoader classLoader = ClassLoader.getSystemClassLoader();
        Enumeration<URL> urls = Fj.uncheck(() -> classLoader.getResources(path), IORuntimeException::new);
        return SetKit.toSet(() -> CollectKit.asIterator(urls));
    }

    /**
     * Returns the resource stream of the given resource path. This method searches the classpath and does not expect
     * the given path to start with "/".
     *
     * @param path the given resource path
     * @return the resource stream of the given resource path, or {@code null} if not found; the caller is responsible
     * for closing the returned stream
     */
    public static @Nullable InputStream findStream(@Nonnull String path) {
        ClassLoader classLoader = ClassLoader.getSystemClassLoader();
        return classLoader.getResourceAsStream(path);
    }

    private ResourceKit() {
    }
}
