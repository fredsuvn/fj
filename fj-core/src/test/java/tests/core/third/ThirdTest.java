package tests.core.third;

import internal.test.FjTester;
import static internal.test.FjTester.*;

import org.junit.jupiter.api.Test;
import space.sunqian.fj.third.ThirdKit;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class ThirdTest {

    @Test
    public void testThirdClassNameGeneration() throws Exception {
        String className = ThirdKit.thirdClassName("protobuf", "ProtobufSchemaHandler");
        assertEquals(ThirdKit.class.getPackage().getName() + ".protobuf.ProtobufSchemaHandler", className);
    }
}
