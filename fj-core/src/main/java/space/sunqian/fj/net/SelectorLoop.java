package space.sunqian.fj.net;

import space.sunqian.annotation.Internal;
import space.sunqian.annotation.Nonnull;

import java.nio.channels.SelectionKey;
import java.util.Iterator;
import java.util.Set;

/**
 * Internal helper for dispatching selected keys from a {@link NetSelector}.
 *
 * @author sunqian
 */
@Internal
public final class SelectorLoop {

    /**
     * Waits for selected keys and dispatches each one, removing it from the selected-key set.
     *
     * @param selector the selector to wait on
     * @param handler  the handler for each selected key
     * @throws Exception if selecting or handling a key fails
     */
    public static void dispatch(@Nonnull NetSelector selector, @Nonnull KeyHandler handler) throws Exception {
        selector.select(0);
        Set<SelectionKey> selectedKeys = selector.selectedKeys();
        Iterator<SelectionKey> keys = selectedKeys.iterator();
        while (keys.hasNext()) {
            SelectionKey key = keys.next();
            keys.remove();
            handler.handle(key);
        }
    }

    /**
     * Handles one selected key.
     *
     * @author sunqian
     */
    @FunctionalInterface
    public interface KeyHandler {

        /**
         * Handles the given selected key.
         *
         * @param key the selected key
         * @throws Exception if handling fails
         */
        void handle(@Nonnull SelectionKey key) throws Exception;
    }

    private SelectorLoop() {
    }
}
