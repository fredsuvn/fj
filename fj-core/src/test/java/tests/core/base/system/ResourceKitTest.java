package tests.core.base.system;

import org.junit.jupiter.api.Test;
import space.sunqian.fj.base.system.ResourceKit;
import space.sunqian.fj.io.IOKit;

import java.io.InputStream;
import java.net.URL;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class ResourceKitTest {

    @Test
    public void testFindResource() throws Exception {
        URL res1 = ResourceKit.findResource("res/res1.txt");
        URL res2 = ResourceKit.findResource("res/res2.txt");
        try (InputStream in = res1.openStream()) {
            assertEquals("res1", IOKit.string(in));
        }
        try (InputStream in = res2.openStream()) {
            assertEquals("res2", IOKit.string(in));
        }
        assertNull(ResourceKit.findResource("res/res11.txt"));
    }

    @Test
    public void testFindStream() throws Exception {
        try (InputStream in = ResourceKit.findStream("res/res1.txt")) {
            assertEquals("res1", IOKit.string(in));
        }
        try (InputStream in = ResourceKit.findStream("res/res2.txt")) {
            assertEquals("res2", IOKit.string(in));
        }
        assertNull(ResourceKit.findStream("res/res11.txt"));
    }

    @Test
    public void testFindResources() throws Exception {
        Set<URL> resources = ResourceKit.findResources("res/res1.txt");
        assertEquals(1, resources.size());
        URL resource = resources.iterator().next();
        try (InputStream in = resource.openStream()) {
            assertEquals("res1", IOKit.string(in));
        }
        assertTrue(ResourceKit.findResources("res/res11.txt").isEmpty());
    }
}
