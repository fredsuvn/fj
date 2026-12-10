/**
 * Annotations that tag tests by the JDK version they run on.
 * <p>
 * Types:
 * <ul>
 *     <li>{@link J17Only}: the test runs only on JDK 17;</li>
 *     <li>{@link J17Also}: the test runs on JDK 8 and on JDK 17;</li>
 *     <li>{@link RequireJdk}: the test requires a minimum JDK version and is skipped on an older one.</li>
 * </ul>
 * {@link J17Only} and {@link J17Also} are JUnit tags selected by the build: the JDK 8 test task excludes
 * {@code J17Only}, and the JDK 17 test task includes both. {@link RequireJdk} is a runtime gate and works for any
 * version.
 *
 * @author sunqian
 */
package internal.annotation;
