package tests.core.third.asm;

import org.junit.jupiter.api.Test;
import space.sunqian.fj.third.asm.AsmKit;

import java.lang.reflect.Method;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class AsmKitSlotTest {

    @Test
    public void testVarSize() {
        for (Class<?> type : AsmTestTypes.ALL_TYPES) {
            int expected = type.equals(long.class) || type.equals(double.class) ? 2 : 1;
            assertEquals(expected, AsmKit.varSize(type), type.getName());
        }
    }

    @Test
    public void testParamSize() throws Exception {
        assertEquals(15, AsmKit.paramSize(allParamsMethod().getParameters()));
        assertEquals(0, AsmKit.paramSize(noParamsMethod().getParameters()));
        assertEquals(4, AsmKit.paramSize(twoSlotsMethod().getParameters()));
        assertEquals(1, AsmKit.paramSize(oneSlotMethod().getParameters()));
    }

    @Test
    public void testCountParamSlots() throws Exception {
        assertEquals(15, AsmKit.countParamSlots(allParamsMethod()));
        assertEquals(0, AsmKit.countParamSlots(noParamsMethod()));
        assertEquals(4, AsmKit.countParamSlots(twoSlotsMethod()));
        assertEquals(1, AsmKit.countParamSlots(oneSlotMethod()));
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
