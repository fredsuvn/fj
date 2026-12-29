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
import space.sunqian.fj.object.bean.BuilderException;
import space.sunqian.fj.object.bean.PropertyTypeInfo;
import space.sunqian.fj.reflect.AnnotationEntry;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Type;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class BeanBuilderTest {

    @Test
    public void testException() {
        assertThrows(BuilderException.class, () -> {
            throw new BuilderException();
        });
        assertThrows(BuilderException.class, () -> {
            throw new BuilderException("");
        });
        assertThrows(BuilderException.class, () -> {
            throw new BuilderException("", new RuntimeException());
        });
        assertThrows(BuilderException.class, () -> {
            throw new BuilderException(new RuntimeException());
        });
    }

    @Test
    public void testMutableBeanBuilder() {
        BeanType beanType = BeanType.of(Info.class);
        BeanBuilder builder = beanType.newBuilder();
        assertNotNull(builder);
        assertTrue(builder.isWritable("intValue"));
        assertTrue(builder.isWritable("stringValue"));
        assertFalse(builder.isWritable("class"));
        assertFalse(builder.isWritable("missing"));
        builder.set("intValue", 6);
        builder.set("stringValue", "str666");
        Info info = (Info) builder.build();
        assertEquals(new Info(6, "str666"), info);
        assertSame(info, builder.build());
        assertThrows(BuilderException.class, () -> builder.set("missing", 1));
        assertThrows(BuilderException.class, () -> builder.set("class", "x"));

        assertNull(BeanType.of(NoDefaultConstructor.class).newBuilder());

        BeanType errType = BeanType.of(Err.class);
        assertThrows(BuilderException.class, errType::newBuilder);

        BeanBuilder errSetterBuilder = BeanType.of(ErrSetter.class).newBuilder();
        assertNotNull(errSetterBuilder);
        assertTrue(errSetterBuilder.isWritable("value"));
        assertThrows(BuilderException.class, () -> errSetterBuilder.set("value", "x"));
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
                return BeanTypeBuilder.of(type)
                    .property(new CustomPropertyInfo())
                    .annotation(annotation)
                    .annotations(Collections.singletonList(annotation))
                    .builder(() -> new CustomBeanBuilder())
                    .build(this);
            }
        };
        BeanType customType = introspector.introspect(Custom.class);
        assertNotNull(customType);
        assertSame(introspector, customType.introspector());
        assertEquals(Custom.class, customType.genericType());
        assertEquals(2, customType.annotations().size());
        assertSame(annotation, customType.getAnnotation(Deprecated.class));
        assertNotNull(customType.getProperty("value"));
        BeanBuilder customBuilder = customType.newBuilder();
        assertNotNull(customBuilder);
        customBuilder.set("value", "ok");
        assertEquals("ok", customBuilder.build());
        assertNull(introspector.introspect(Info.class));
    }

    @Deprecated
    private static class Custom {
    }

    private static class CustomPropertyInfo implements PropertyTypeInfo {

        @Override
        public @Nonnull String name() {
            return "value";
        }

        @Override
        public @Nonnull Type genericType() {
            return String.class;
        }

        @Override
        public @Nullable Method getterMethod() {
            return null;
        }

        @Override
        public @Nullable Method setterMethod() {
            return null;
        }

        @Override
        public @Nullable Field field() {
            return null;
        }

        @Override
        public @Nullable Invocable getter() {
            return null;
        }

        @Override
        public @Nullable Invocable setter() {
            return null;
        }
    }

    private static class CustomBeanBuilder implements BeanBuilder {

        private String value;

        @Override
        public boolean isWritable(@Nonnull String propertyName) {
            return "value".equals(propertyName);
        }

        @Override
        public void set(@Nonnull String propertyName, @Nullable Object value) {
            this.value = (String) value;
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
