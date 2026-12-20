package tests.core;

import org.junit.jupiter.api.Test;
import space.sunqian.annotation.Nonnull;
import space.sunqian.fj.Fj;

import java.io.File;
import java.lang.reflect.Modifier;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class GlobalTest {

    @Test
    public void testKitsArePublicFinal() throws Exception {
        URL url = Fj.class.getProtectionDomain().getCodeSource().getLocation();
        Path root = Paths.get(url.toURI());
        List<@Nonnull String> found = new ArrayList<>();
        List<@Nonnull String> notFinal = new ArrayList<>();
        try (Stream<Path> paths = Files.walk(root)) {
            paths.filter(path -> path.getFileName().toString().endsWith("Kit.class"))
                .filter(path -> !path.getFileName().toString().contains("$"))
                .forEach(path -> {
                    String relative = root.relativize(path).toString().replace(File.separatorChar, '.');
                    String name = relative.substring(0, relative.length() - ".class".length());
                    // the utils.sql and schedule packages are out of scope
                    if (name.startsWith("space.sunqian.fj.utils.sql.")
                        || name.startsWith("space.sunqian.fj.schedule.")) {
                        return;
                    }
                    try {
                        Class<?> type = Class.forName(name);
                        found.add(name);
                        if (!Modifier.isPublic(type.getModifiers()) || !Modifier.isFinal(type.getModifiers())) {
                            notFinal.add(name);
                        }
                    } catch (ClassNotFoundException e) {
                        throw new AssertionError(e);
                    }
                });
        }
        assertTrue(found.size() > 30, () -> "too few kits found: " + found.size());
        assertTrue(notFinal.isEmpty(), () -> "kits are not public final: " + notFinal);
    }
}
