package tests.core.object.builder;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import org.junit.jupiter.api.Test;
import space.sunqian.fj.Fj;
import space.sunqian.fj.cache.SimpleCache;
import space.sunqian.fj.object.builder.BuilderFactory;
import space.sunqian.fj.object.builder.BuilderProvider;
import space.sunqian.fj.object.builder.BuilderException;
import space.sunqian.fj.object.builder.providers.CommonBuilderProvider;

import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class BuilderTest {

    @Test
    public void testException() {
        assertThrows(BuilderException.class, () -> {throw new BuilderException();});
        assertThrows(BuilderException.class, () -> {throw new BuilderException("");});
        assertThrows(BuilderException.class, () -> {
            throw new BuilderException("", new RuntimeException());
        });
        assertThrows(BuilderException.class, () -> {throw new BuilderException(new RuntimeException());});
    }

    @Test
    public void testDefaultProvider() {
        assertSame(BuilderProvider.defaultProvider(), BuilderProvider.defaultProvider());
        assertNotNull(BuilderFactory.of(Info.class));
        assertSame(BuilderFactory.of(Info.class), BuilderFactory.of(Info.class));
        testBuilderFunctionality(BuilderFactory.of(Info.class));
        assertNull(BuilderFactory.of(NoDefaultConstructor.class));
    }

    @Test
    public void testCompositeProvider() {
        BuilderProvider nullProvider = target -> null;
        assertNull(BuilderProvider.composite(nullProvider).getFactory(Info.class));

        BuilderProvider[] providers = {
            nullProvider,
            CommonBuilderProvider.getInstance()
        };
        BuilderProvider composite = BuilderProvider.composite(providers);
        providers[0] = target -> {
            throw new BuilderException();
        };
        testBuilderFunctionality(composite.getFactory(Info.class));
        assertNull(composite.getFactory(NoDefaultConstructor.class));
    }

    @Test
    public void testCachingProvider() {
        AtomicInteger count = new AtomicInteger();
        BuilderProvider base = target -> {
            count.incrementAndGet();
            return CommonBuilderProvider.getInstance().getFactory(target);
        };
        BuilderProvider cached = BuilderProvider.caching(SimpleCache.ofStrong(), base);
        BuilderFactory first = cached.getFactory(Info.class);
        BuilderFactory second = cached.getFactory(Info.class);
        assertSame(first, second);
        assertEquals(1, count.get());
    }

    @Test
    public void testCommonBuilderProvider() {
        assertSame(
            CommonBuilderProvider.getInstance(),
            CommonBuilderProvider.getInstance()
        );
        assertNull(CommonBuilderProvider.getInstance().getFactory(Generic.class.getTypeParameters()[0]));
        assertNull(CommonBuilderProvider.getInstance().getFactory(NoDefaultConstructor.class));
        BuilderFactory errFactory = CommonBuilderProvider.getInstance().getFactory(Err.class);
        assertNotNull(errFactory);
        assertThrows(BuilderException.class, errFactory::createBuilder);
        BuilderFactory infoFactory = CommonBuilderProvider.getInstance().getFactory(Info.class);
        testBuilderFunctionality(infoFactory);
    }

    @Test
    public void testProviderException() {
        BuilderProvider exceptionProvider = target -> {
            throw new BuilderException();
        };
        assertThrows(
            BuilderException.class,
            () -> BuilderProvider.composite(exceptionProvider).getFactory(Info.class)
        );
        assertThrows(
            BuilderException.class,
            () -> BuilderProvider.caching(SimpleCache.ofStrong(), exceptionProvider).getFactory(Info.class)
        );
    }

    private void testBuilderFunctionality(BuilderFactory builder) {
        assertNotNull(builder);
        Info info = Fj.as(builder.createBuilder());
        info.setIntValue(6);
        info.setStringValue("str666");
        assertEquals(new Info(6, "str666"), builder.buildTarget(info));
        assertEquals(Info.class, builder.targetType());
        assertEquals(Info.class, builder.builderType());
    }

    private static class Generic<T> {
    }

    public static class NoDefaultConstructor {
        public NoDefaultConstructor(int value) {
        }
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @EqualsAndHashCode(callSuper = false)
    public static class Info {
        private int intValue;
        private String stringValue;
    }

    public static class Err {
        public Err() {
            throw new RuntimeException();
        }
    }
}
