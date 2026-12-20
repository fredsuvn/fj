package tests.core.base.process;

import internal.annotation.RequireJdk;
import org.junit.jupiter.api.Test;
import space.sunqian.fj.base.process.VirtualProcess;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;

@RequireJdk(9)
public class VirtualProcessTestJ9 {

    @Test
    public void testPid() {
        Process process = new VirtualProcess().setPid(1234L);
        assertEquals(1234L, process.pid());
    }

    @Test
    public void testSupportsNormalTermination() {
        Process process = new VirtualProcess().setSupportsNormalTermination(false);
        assertFalse(process.supportsNormalTermination());
    }

    @Test
    public void testOnExit() throws Exception {
        VirtualProcess virtual = new VirtualProcess();
        Process process = virtual;
        CompletableFuture<Process> exit = process.onExit();
        assertFalse(exit.isDone());
        virtual.setState(7);
        assertSame(virtual, exit.get(5L, TimeUnit.SECONDS));
    }
}
