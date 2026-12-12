package tests.core.utils.eventbus;

import space.sunqian.fj.collect.ArrayKit;

import org.junit.jupiter.api.Test;
import space.sunqian.fj.base.lang.MRef;
import space.sunqian.fj.collect.MapKit;
import space.sunqian.fj.utils.eventbus.EventBus;
import space.sunqian.fj.utils.eventbus.EventBusException;

import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class EventBusTest {

    @Test
    public void testEventBusWithIntegerEvents() throws Exception {
        EventBus eventBus = EventBus.newEventBus();
        MRef<Integer> iCounter = MRef.of(0);

        Consumer<Integer> iConsumer1 = integer -> {
            if (integer.equals(3)) {
                throw new EventBusException();
            }
            iCounter.set(iCounter.get() + integer);
        };
        Consumer<Integer> iConsumer2 = i -> iCounter.set(iCounter.get() + i);

        eventBus.register(Integer.class, iConsumer1);
        eventBus.register(Integer.class, iConsumer2);

        eventBus.post(1);
        assertEquals(2, iCounter.get());
        eventBus.post(2);
        assertEquals(6, iCounter.get());
    }

    @Test
    public void testEventBusWithExceptionHandling() throws Exception {
        EventBus eventBus = EventBus.newEventBus();
        MRef<Integer> iCounter = MRef.of(0);

        Consumer<Integer> iConsumer1 = integer -> {
            if (integer.equals(3)) {
                throw new EventBusException();
            }
            iCounter.set(iCounter.get() + integer);
        };
        Consumer<Integer> iConsumer2 = i -> iCounter.set(iCounter.get() + i);

        eventBus.register(Integer.class, iConsumer1);
        eventBus.register(Integer.class, iConsumer2);

        assertThrows(EventBusException.class, () -> eventBus.post(3));
    }

    @Test
    public void testEventBusWithChainDispatchMode() throws Exception {
        EventBus eventBus = EventBus.newEventBus();
        MRef<Integer> iCounter = MRef.of(0);

        Consumer<Integer> iConsumer1 = integer -> {
            if (integer.equals(3)) {
                throw new EventBusException();
            }
            iCounter.set(iCounter.get() + integer);
        };
        Consumer<Integer> iConsumer2 = i -> iCounter.set(iCounter.get() + i);

        eventBus.register(Integer.class, iConsumer1);
        eventBus.register(Integer.class, iConsumer2);

        eventBus.post(1, EventBus.DispatchMode.CHAIN);
        assertEquals(2, iCounter.get());
        eventBus.post(3, EventBus.DispatchMode.CHAIN);
        assertEquals(2, iCounter.get());
    }

    @Test
    public void testEventBusWithStringEvents() throws Exception {
        EventBus eventBus = EventBus.newEventBus();
        MRef<String> strVar = MRef.of("");

        Consumer<String> strConsumer = strVar::set;
        eventBus.register(MapKit.toMap(
            String.class, ArrayKit.list(strConsumer)
        ));

        eventBus.post("666");
        assertEquals("666", strVar.get());
        eventBus.post("999");
        assertEquals("999", strVar.get());
    }

    @Test
    public void testEventBusWithUnregister() throws Exception {
        EventBus eventBus = EventBus.newEventBus();
        MRef<Integer> iCounter = MRef.of(0);
        MRef<String> strVar = MRef.of("");

        Consumer<Integer> iConsumer1 = integer -> {
            if (integer.equals(3)) {
                throw new EventBusException();
            }
            iCounter.set(iCounter.get() + integer);
        };
        Consumer<Integer> iConsumer2 = i -> iCounter.set(iCounter.get() + i);
        Consumer<String> strConsumer = strVar::set;

        eventBus.register(Integer.class, iConsumer1);
        eventBus.register(Integer.class, iConsumer2);
        eventBus.register(MapKit.toMap(String.class, ArrayKit.list(strConsumer)));

        // Unregister iConsumer1
        eventBus.unregister(iConsumer1);
        eventBus.post(3);
        assertEquals(3, iCounter.get());
        eventBus.post(3, EventBus.DispatchMode.CHAIN);
        assertEquals(6, iCounter.get());

        // Unregister all consumers
        eventBus.unregister(ArrayKit.list(iConsumer2, strConsumer));
        eventBus.post(3);
        eventBus.post("666");
        eventBus.post(8L);
        assertEquals(6, iCounter.get());
        assertEquals("", strVar.get());
    }

    @Test
    public void testExceptions() {
        {
            // EventBusException
            assertThrows(EventBusException.class, () -> {
                throw new EventBusException();
            });
            assertThrows(EventBusException.class, () -> {
                throw new EventBusException("");
            });
            assertThrows(EventBusException.class, () -> {
                throw new EventBusException("", new RuntimeException());
            });
            assertThrows(EventBusException.class, () -> {
                throw new EventBusException(new RuntimeException());
            });
        }
    }
}
