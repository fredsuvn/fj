/**
 * Utilities for the system, OS, JVM and resources, such as system properties and JVM signatures.
 * <p>
 * Types:
 * <ul>
 *     <li>{@link SystemKit}: system property helpers;</li>
 *     <li>{@link SystemKeys}: keys of the system properties read by {@link SystemKit};</li>
 *     <li>{@link OSKit}: operating-system checks;</li>
 *     <li>{@link JvmKit}: JVM version, descriptor and signature helpers;</li>
 *     <li>{@link ResourceKit}: classpath resource helpers.</li>
 * </ul>
 * Exceptions:
 * <ul>
 *     <li>{@link JvmException}: wraps failures thrown during JVM operations.</li>
 * </ul>
 *
 * <h2>System properties</h2>
 * <p>
 * {@link SystemKit} reads values from {@link System#getProperty(String)} using the keys in {@link SystemKeys}:
 *
 * <pre>{@code
 * String version = SystemKit.getJavaVersion();
 * }</pre>
 *
 * <h2>JVM metadata and resources</h2>
 * <p>
 * {@link JvmKit} produces JVM descriptors and signatures, and {@link ResourceKit} finds classpath resources:
 *
 * <pre>{@code
 * String descriptor = JvmKit.toDescriptor(String.class);
 * URL resource = ResourceKit.findResource("data/config.properties");
 * }</pre>
 *
 * @author sunqian
 */
package space.sunqian.fj.base.system;
