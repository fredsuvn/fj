package tests.core.object.builder;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import org.junit.jupiter.api.Test;
import space.sunqian.fj.Fj;
import space.sunqian.fj.cache.SimpleCache;
import space.sunqian.fj.object.builder.BuilderFactory;
import space.sunqian.fj.object.builder.BuilderFactoryResolver;
import space.sunqian.fj.object.builder.ObjectBuilderException;
import space.sunqian.fj.object.builder.resolvers.CommonBuilderFactoryResolver;

import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class BuilderTest {

    @Test
    public void testException() {
        assertThrows(ObjectBuilderException.class, () -> {throw new ObjectBuilderException();});
        assertThrows(ObjectBuilderException.class, () -> {throw new ObjectBuilderException("");});
        assertThrows(ObjectBuilderException.class, () -> {
            throw new ObjectBuilderException("", new RuntimeException());
        });
        assertThrows(ObjectBuilderException.class, () -> {throw new ObjectBuilderException(new RuntimeException());});
    }

    @Test
    public void testDefaultResolver() {
        assertSame(BuilderFactoryResolver.defaultResolver(), BuilderFactoryResolver.defaultResolver());
        assertNotNull(BuilderFactory.of(Info.class));
        assertSame(BuilderFactory.of(Info.class), BuilderFactory.of(Info.class));
        testBuilderFunctionality(BuilderFactory.of(Info.class));
        assertNull(BuilderFactory.of(NoDefaultConstructor.class));
    }

    @Test
    public void testCompositeResolver() {
        BuilderFactoryResolver nullResolver = target -> null;
        assertNull(BuilderFactoryResolver.composite(nullResolver).resolve(Info.class));

        BuilderFactoryResolver[] resolvers = {
            nullResolver,
            CommonBuilderFactoryResolver.getInstance()
        };
        BuilderFactoryResolver composite = BuilderFactoryResolver.composite(resolvers);
        resolvers[0] = target -> {
            throw new ObjectBuilderException();
        };
        testBuilderFunctionality(composite.resolve(Info.class));
        assertNull(composite.resolve(NoDefaultConstructor.class));
    }

    @Test
    public void testCachingResolver() {
        AtomicInteger count = new AtomicInteger();
        BuilderFactoryResolver base = target -> {
            count.incrementAndGet();
            return CommonBuilderFactoryResolver.getInstance().resolve(target);
        };
        BuilderFactoryResolver cached = BuilderFactoryResolver.caching(SimpleCache.ofStrong(), base);
        BuilderFactory first = cached.resolve(Info.class);
        BuilderFactory second = cached.resolve(Info.class);
        assertSame(first, second);
        assertEquals(1, count.get());
    }

    @Test
    public void testCommonBuilderFactoryResolver() {
        assertSame(
            CommonBuilderFactoryResolver.getInstance(),
            CommonBuilderFactoryResolver.getInstance()
        );
        assertNull(CommonBuilderFactoryResolver.getInstance().resolve(Generic.class.getTypeParameters()[0]));
        assertNull(CommonBuilderFactoryResolver.getInstance().resolve(NoDefaultConstructor.class));
        BuilderFactory errFactory = CommonBuilderFactoryResolver.getInstance().resolve(Err.class);
        assertNotNull(errFactory);
        assertThrows(ObjectBuilderException.class, errFactory::createBuilder);
        BuilderFactory infoFactory = CommonBuilderFactoryResolver.getInstance().resolve(Info.class);
        testBuilderFunctionality(infoFactory);
    }

    @Test
    public void testResolverException() {
        BuilderFactoryResolver exceptionResolver = target -> {
            throw new ObjectBuilderException();
        };
        assertThrows(
            ObjectBuilderException.class,
            () -> BuilderFactoryResolver.composite(exceptionResolver).resolve(Info.class)
        );
        assertThrows(
            ObjectBuilderException.class,
            () -> BuilderFactoryResolver.caching(SimpleCache.ofStrong(), exceptionResolver).resolve(Info.class)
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
