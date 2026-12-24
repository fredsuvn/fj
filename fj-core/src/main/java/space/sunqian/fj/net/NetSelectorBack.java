package space.sunqian.fj.net;

import space.sunqian.annotation.Nonnull;
import space.sunqian.fj.Fj;

import java.nio.channels.SelectableChannel;
import java.nio.channels.SelectionKey;
import java.nio.channels.Selector;
import java.util.Set;

final class NetSelectorBack {

    static @Nonnull NetSelector open() throws NetException {
        return open(NetSelector.DEFAULT_EMPTY_SELECT_THRESHOLD);
    }

    static @Nonnull NetSelector open(int emptySelectThreshold) throws NetException {
        if (emptySelectThreshold <= 0) {
            throw new NetException(
                NetException.Reason.INVALID_ARGUMENT,
                "Empty select threshold must be positive: " + emptySelectThreshold
            );
        }
        return new NetSelectorImpl(emptySelectThreshold);
    }

    private static final class NetSelectorImpl implements NetSelector {

        private final int emptySelectThreshold;
        private volatile @Nonnull Selector selector;
        private int emptySelectCount = 0;

        private NetSelectorImpl(int emptySelectThreshold) throws NetException {
            this.selector = Fj.uncheck(Selector::open, NetException::new);
            this.emptySelectThreshold = emptySelectThreshold;
        }

        @Override
        public @Nonnull Selector selector() {
            return selector;
        }

        @Override
        public int select(long timeout) throws NetException {
            if (timeout < 0) {
                throw new NetException(
                    NetException.Reason.INVALID_TIMEOUT,
                    "Timeout must not be negative: " + timeout
                );
            }
            return Fj.uncheck(() -> {
                int keysNum = selector.select(timeout);
                if (keysNum == 0) {
                    emptySelectCount++;
                    if (emptySelectCount >= emptySelectThreshold) {
                        rebuildSelector();
                    }
                } else {
                    emptySelectCount = 0;
                }
                return keysNum;
            }, NetException::new);
        }

        @Override
        public @Nonnull Set<@Nonnull SelectionKey> selectedKeys() throws NetException {
            return Fj.uncheck(selector::selectedKeys, NetException::new);
        }

        @Override
        public @Nonnull Set<@Nonnull SelectionKey> keys() throws NetException {
            return Fj.uncheck(selector::keys, NetException::new);
        }

        @Override
        public void wakeup() {
            selector.wakeup();
        }

        @Override
        public void close() throws NetException {
            Fj.uncheck(selector::close, NetException::new);
        }

        @Override
        public void cancel(@Nonnull SelectableChannel channel) throws NetException {
            Fj.uncheck(() -> {
                SelectionKey key = channel.keyFor(selector);
                if (key != null) {
                    key.cancel();
                }
            }, NetException::new);
        }

        @Override
        public void rebuildSelector() throws NetException {
            Selector oldSelector = selector;
            Selector newSelector = Fj.uncheck(Selector::open, NetException::new);
            try {
                for (SelectionKey key : oldSelector.keys()) {
                    if (key.isValid()) {
                        @SuppressWarnings("resource")
                        SelectableChannel channel = key.channel();
                        channel.register(newSelector, key.interestOps(), key.attachment());
                    }
                }
                oldSelector.close();
                selector = newSelector;
                emptySelectCount = 0;
            } catch (Exception e) {
                closeSelectorQuietly(newSelector, e);
                throw new NetException(e);
            } catch (Error e) {
                closeSelectorQuietly(newSelector, e);
                throw e;
            }
        }

        private static void closeSelectorQuietly(@Nonnull Selector selector, @Nonnull Throwable failure) {
            try {
                selector.close();
            } catch (Exception e) {
                failure.addSuppressed(e);
            }
        }
    }

    private NetSelectorBack() {
    }
}
