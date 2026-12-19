/**
 * Lightweight logging: the {@link SimpleLogger} interface with its skeletal {@link AbstractSimpleLogger}
 * implementation, and {@link LazyLog} for lazy log messages.
 * <p>
 * Types:
 * <ul>
 *     <li>{@link SimpleLogger}: logger interface, log levels, and log content;</li>
 *     <li>{@link AbstractSimpleLogger}: skeletal logger implementation that filters messages by level;</li>
 *     <li>{@link LoggingException}: thrown when a log message and its failure report cannot be written;</li>
 *     <li>{@link LazyLog}: lazy and cached string representation for log messages.</li>
 * </ul>
 * <pre>{@code
 * SimpleLogger logger = SimpleLogger.newLogger(SimpleLogger.Level.INFO, new StringBuilder());
 * logger.info("value=", 42);
 * }</pre>
 *
 * @author sunqian
 */
package space.sunqian.fj.base.logging;
