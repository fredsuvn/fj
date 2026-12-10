package internal.test.io;

import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * The armed {@link NextOp} behaviors of one test stream. A behavior is armed for a number of matching operations and
 * removed when that number is reached; the most recently armed behavior wins when several target the same operation.
 *
 * @author sunqian
 */
final class NextOps {

    private static final class Script {

        private final @Nonnull NextOp op;
        private int remaining;

        private Script(@Nonnull NextOp op, int remaining) {
            this.op = op;
            this.remaining = remaining;
        }
    }

    private final @Nonnull List<Script> scripts = new ArrayList<>();

    void set(@Nonnull NextOp op, int times) {
        if (times <= 0) {
            throw new IllegalArgumentException("times must be positive");
        }
        if (op.isNormal()) {
            scripts.clear();
            return;
        }
        scripts.add(0, new Script(op, times));
    }

    @Nullable
    NextOp match(@Nonnull NextOp.Target target) {
        Iterator<Script> iterator = scripts.iterator();
        while (iterator.hasNext()) {
            Script script = iterator.next();
            if (!script.op.matches(target)) {
                continue;
            }
            script.remaining--;
            if (script.remaining <= 0) {
                iterator.remove();
            }
            return script.op;
        }
        return null;
    }
}
