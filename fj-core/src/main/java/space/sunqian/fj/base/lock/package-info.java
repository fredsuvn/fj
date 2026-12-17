/**
 * Business-level locking utilities for executing actions under exclusive or shared locks, such as reading state or
 * updating shared state atomically.
 * <p>
 * Types:
 * <ul>
 *     <li>{@link SimpleLocker}: executes actions under exclusive or shared locks;</li>
 *     <li>{@link LockerException}: reports why a locker operation failed.</li>
 * </ul>
 *
 * <pre>{@code
 * SimpleLocker locker = SimpleLocker.newReadWrite();
 * locker.run(() -> updateState());
 * String value = locker.callRead(() -> readState());
 * }</pre>
 *
 * @author sunqian
 */
package space.sunqian.fj.base.lock;
