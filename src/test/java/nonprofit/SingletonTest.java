package nonprofit;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;
import java.util.concurrent.CountDownLatch;

import nonprofit.patterns.observer.classes.EventBus;
import nonprofit.patterns.singleton.classes.Configuration;

/** Singleton: one Configuration and one EventBus, also when many threads ask at the same time. */
public class SingletonTest extends AppTestCase {

    public void testConfigurationIsOneSharedInstance() {
        assertSame(Configuration.getInstance(), Configuration.getInstance());
        assertEquals("EGP", Configuration.getInstance().currency());
        assertEquals("Nour Community Foundation", Configuration.getInstance().get("organisation.name"));
    }

    public void testEventBusIsOneSharedInstanceAndTheAppUsesIt() {
        assertSame(EventBus.getInstance(), EventBus.getInstance());
        assertSame(EventBus.getInstance(), app.bus);
    }

    public void testAChangeMadeThroughOneReferenceIsSeenThroughAnother() {
        Configuration first = Configuration.getInstance();
        first.set("receipt.prefix", "RCPT");
        assertEquals("RCPT", Configuration.getInstance().get("receipt.prefix"));
    }

    public void testConstructorsAreNotPublic() throws Exception {
        assertFalse(java.lang.reflect.Modifier.isPublic(Configuration.class.getDeclaredConstructor().getModifiers()));
        assertFalse(java.lang.reflect.Modifier.isPublic(EventBus.class.getDeclaredConstructor().getModifiers()));
    }

    /** Forget the instance, then let 40 threads race to create it: exactly one must be created. */
    public void testDoubleCheckedLockingCreatesOneInstanceUnderConcurrency() throws Exception {
        assertOneInstanceUnderRace(Configuration.class, Configuration::getInstance);
        assertOneInstanceUnderRace(EventBus.class, EventBus::getInstance);
        app = new App(dataDir);    // re-wire observers on the new bus for the remaining assertions
        assertSame(EventBus.getInstance(), app.bus);
    }

    private static void assertOneInstanceUnderRace(Class<?> type, java.util.function.Supplier<Object> getter)
            throws Exception {
        Field instance = type.getDeclaredField("instance");
        instance.setAccessible(true);
        instance.set(null, null);
        Set<Object> seen = Collections.synchronizedSet(Collections.newSetFromMap(new IdentityHashMap<>()));
        CountDownLatch start = new CountDownLatch(1);
        Thread[] threads = new Thread[40];
        for (int i = 0; i < threads.length; i++) {
            threads[i] = new Thread(() -> {
                try {
                    start.await();
                    seen.add(getter.get());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
            threads[i].start();
        }
        start.countDown();
        for (Thread thread : threads) {
            thread.join();
        }
        assertEquals(type.getSimpleName() + " instances", 1, seen.size());
    }
}
