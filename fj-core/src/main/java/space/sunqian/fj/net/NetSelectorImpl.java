package space.sunqian.fj.net;

import space.sunqian.annotation.Nonnull;
import space.sunqian.fj.Fj;

import java.nio.channels.SelectableChannel;
import java.nio.channels.SelectionKey;
import java.nio.channels.Selector;
import java.util.Set;

final class NetSelectorImpl implements NetSelector {

    private final int EMPTY_SELECT_THRESHOLD;
    private volatile @Nonnull Selector selector;
    private int emptySelectCount = 0;

    NetSelectorImpl(int emptySelectThreshold) throws NetException {
        this.selector = Fj.uncheck(Selector::open, NetException::new);
        this.EMPTY_SELECT_THRESHOLD = emptySelectThreshold;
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
                if (emptySelectCount >= EMPTY_SELECT_THRESHOLD) {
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
        Fj.uncheck(() -> {
            Selector newSelector = Selector.open();
            for (SelectionKey key : selector.keys()) {
                if (key.isValid()) {
                    @SuppressWarnings("resource")
                    SelectableChannel channel = key.channel();
                    channel.register(newSelector, key.interestOps(), key.attachment());
                }
            }
            selector.close();
            selector = newSelector;
        }, NetException::new);
        emptySelectCount = 0;
    }
}