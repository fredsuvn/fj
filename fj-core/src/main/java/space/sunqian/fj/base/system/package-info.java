/**
 * Utilities for the system, OS, JVM and resources, such as system properties and JVM signatures.
 * <p>
 * Utilities:
 * <ul>
 *     <li>{@link SystemKit}: system property helpers;</li>
 *     <li>{@link OSKit}: operating-system checks;</li>
 *     <li>{@link JvmKit}: JVM version, descriptor and signature helpers;</li>
 *     <li>{@link ResourceKit}: classpath resource helpers.</li>
 * </ul>
 * Exceptions:
 * <ul>
 *     <li>{@link JvmException}: wraps failures thrown during JVM operations.</li>
 * </ul>
 * <pre>{@code
 * String version = SystemKit.getJavaVersion();
 * }</pre>
 *
 * @author sunqian
 */
package space.sunqian.fj.base.system;
