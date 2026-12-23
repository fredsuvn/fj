package tests.core.asm;

import org.junit.jupiter.api.Test;
import space.sunqian.fj.asm.AsmKit;

import java.lang.reflect.Method;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class AsmKitSlotTest {

    @Test
    public void testCountSlotsOfType() {
        for (Class<?> type : AsmTestTypes.ALL_TYPES) {
            int expected = type.equals(long.class) || type.equals(double.class) ? 2 : 1;
            assertEquals(expected, AsmKit.countSlots(type), type.getName());
        }
        assertEquals(0, AsmKit.countSlots(void.class));
    }

    @Test
    public void testCountSlotsOfParameters() throws Exception {
        assertEquals(15, AsmKit.countSlots(allParamsMethod().getParameters()));
        assertEquals(0, AsmKit.countSlots(noParamsMethod().getParameters()));
        assertEquals(4, AsmKit.countSlots(twoSlotsMethod().getParameters()));
        assertEquals(1, AsmKit.countSlots(oneSlotMethod().getParameters()));
    }

    @Test
    public void testCountSlotsOfMethod() throws Exception {
        assertEquals(15, AsmKit.countSlots(allParamsMethod()));
        assertEquals(0, AsmKit.countSlots(noParamsMethod()));
        assertEquals(4, AsmKit.countSlots(twoSlotsMethod()));
        assertEquals(1, AsmKit.countSlots(oneSlotMethod()));
    }

    private static Method allParamsMethod() throws Exception {
        return AsmKitSlotTest.class.getDeclaredMethod(
            "allParams",
            boolean.class,
            byte.class,
            char.class,
            short.class,
            int.class,
            long.class,
            float.class,
            double.class,
            String.class,
            Object.class,
            int[].class,
            long[].class,
            String[].class
        );
    }

    private static Method noParamsMethod() throws Exception {
        return AsmKitSlotTest.class.getDeclaredMethod("noParams");
    }

    private static Method twoSlotsMethod() throws Exception {
        return AsmKitSlotTest.class.getDeclaredMethod("twoSlots", long.class, double.class);
    }

    private static Method oneSlotMethod() throws Exception {
        return AsmKitSlotTest.class.getDeclaredMethod("oneSlot", int.class);
    }

    private void allParams(
        boolean b,
        byte y,
        char c,
        short s,
        int i,
        long l,
        float f,
        double d,
        String str,
        Object object,
        int[] ints,
        long[] longs,
        String[] strings
    ) {
    }

    private void noParams() {
    }

    private void twoSlots(long l, double d) {
    }

    private void oneSlot(int i) {
    }
}
