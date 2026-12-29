package tests.core.object.bean;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import org.junit.jupiter.api.Test;
import space.sunqian.annotation.Nonnull;
import space.sunqian.annotation.Nullable;
import space.sunqian.fj.invoke.Invocable;
import space.sunqian.fj.object.bean.BeanBuilder;
import space.sunqian.fj.object.bean.BeanIntrospector;
import space.sunqian.fj.object.bean.BeanType;
import space.sunqian.fj.object.bean.BeanTypeBuilder;
import space.sunqian.fj.object.bean.BeanBuilderException;
import space.sunqian.fj.reflect.AnnotationEntry;

import java.lang.reflect.Type;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class BeanBuilderTest {

    @Test
    public void testException() {
        assertThrows(BeanBuilderException.class, () -> {
            throw new BeanBuilderException();
        });
        assertThrows(BeanBuilderException.class, () -> {
            throw new BeanBuilderException("");
        });
        assertThrows(BeanBuilderException.class, () -> {
            throw new BeanBuilderException("", new RuntimeException());
        });
        assertThrows(BeanBuilderException.class, () -> {
            throw new BeanBuilderException(new RuntimeException());
        });
    }

    @Test
    public void testMutableBeanBuilder() {
        BeanType beanType = BeanType.of(Info.class);
        BeanBuilder builder = beanType.newBuilder();
        assertNotNull(builder);
        BeanBuilder chained = builder.set("intValue", 6).set("stringValue", "str666");
        assertSame(builder, chained);
        Info info = (Info) builder.build();
        assertEquals(new Info(6, "str666"), info);
        assertSame(info, builder.build());
        assertSame(builder, builder.set("class", "x"));
        assertThrows(BeanBuilderException.class, () -> builder.set("missing", 1));

        Map<String, Object> properties = new HashMap<>();
        properties.put("intValue", 7);
        properties.put("stringValue", "next");
        BeanBuilder batchBuilder = beanType.newBuilder();
        assertNotNull(batchBuilder);
        assertSame(batchBuilder, batchBuilder.set(properties));
        assertEquals(new Info(7, "next"), batchBuilder.build());

        assertNull(BeanType.of(NoDefaultConstructor.class).newBuilder());

        BeanType errType = BeanType.of(Err.class);
        assertThrows(BeanBuilderException.class, errType::newBuilder);

        BeanBuilder errSetterBuilder = BeanType.of(ErrSetter.class).newBuilder();
        assertNotNull(errSetterBuilder);
        assertThrows(BeanBuilderException.class, () -> errSetterBuilder.set("value", "x"));
    }

    @Test
    public void testBeanTypeBuilder() {
        @SuppressWarnings("unchecked")
        AnnotationEntry<Deprecated> annotation =
            (AnnotationEntry<Deprecated>) AnnotationEntry.from(Custom.class).get(0);
        BeanIntrospector introspector = new BeanIntrospector() {
            @Override
            public @Nullable BeanType introspect(@Nonnull Type type) {
                if (!type.equals(Custom.class)) {
                    return null;
                }
                BeanTypeBuilder typeBuilder = BeanTypeBuilder.of(type);
                typeBuilder.property("value", String.class)
                    .getter(null, null)
                    .setter(null, null)
                    .field(null)
                    .annotation(annotation)
                    .annotations(Collections.singletonList(annotation));
                typeBuilder
                    .annotation(annotation)
                    .annotations(Collections.singletonList(annotation))
                    .builder(CustomBeanBuilder::new);
                return typeBuilder.build(this);
            }
        };
        BeanType customType = introspector.introspect(Custom.class);
        assertNotNull(customType);
        assertSame(introspector, customType.introspector());
        assertEquals(Custom.class, customType.genericType());
        assertEquals(2, customType.annotations().size());
        assertSame(annotation, customType.getAnnotation(Deprecated.class));
        assertNotNull(customType.getProperty("value"));
        assertEquals(2, customType.getProperty("value").annotations().size());
        assertNull(customType.getProperty("value").getter());
        assertNull(customType.getProperty("value").setter());
        assertNull(customType.getProperty("value").field());
        BeanBuilder customBuilder = customType.newBuilder();
        assertNotNull(customBuilder);
        assertSame(customBuilder, customBuilder.set("value", "ok"));
        assertEquals("ok", customBuilder.build());
        assertNull(introspector.introspect(Info.class));
    }

    @Deprecated
    private static class Custom {
    }

    private static class CustomBeanBuilder implements BeanBuilder {

        private final @Nonnull BeanType beanType;
        private String value;

        private CustomBeanBuilder(@Nonnull BeanType beanType) {
            this.beanType = beanType;
        }

        @Override
        public @Nonnull BeanType beanType() {
            return beanType;
        }

        @Override
        public @Nonnull BeanBuilder set(@Nonnull String propertyName, @Nullable Object value) {
            this.value = (String) value;
            return this;
        }

        @Override
        public @Nonnull Object build() {
            return value;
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

    public static class NoDefaultConstructor {
        public NoDefaultConstructor(int value) {
        }
    }

    public static class Err {
        public Err() {
            throw new RuntimeException();
        }
    }

    @Data
    @NoArgsConstructor
    public static class ErrSetter {
        private String value;

        public void setValue(String value) {
            throw new RuntimeException();
        }
    }
}
