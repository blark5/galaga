package io.github.myProject.util;

import io.github.myProject.util.events.RegistryListener;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Validation for {@link Registry}.
 * Covers duplicate registration, listener callbacks, and iteration safety.
 */
class RegistryTest {
    private Registry<String> registry;

    @BeforeEach
    void setUp() {
        registry = new Registry<>();
    }

    /**
     * Verifies that items are correctly added and duplicates are ignored.
     */
    @Test
    void testRegistration() {
        String item = "TestItem";
        registry.register(item);
        assertEquals(1, registry.getItems().size);
        
        // Duplicate registration should be ignored
        registry.register(item);
        assertEquals(1, registry.getItems().size);
    }

    /**
     * Verifies that listeners are notified on registration and unregistration.
     */
    @Test
    @SuppressWarnings("unchecked")
    void testListenerCallbacks() {
        RegistryListener<String> mockListener = mock(RegistryListener.class);
        registry.addListener(mockListener);
        
        String item = "TestItem";
        registry.register(item);
        verify(mockListener).onRegistered(item);
        
        registry.unregister(item);
        verify(mockListener).onUnregistered(item);
    }

    /**
     * Verifies that updateAll correctly processes all items.
     */
    @Test
    void testUpdateAll() {
        registry.register("A");
        registry.register("B");
        registry.register("C");
        
        AtomicInteger count = new AtomicInteger(0);
        registry.updateAll(s -> count.incrementAndGet());
        
        assertEquals(3, count.get());
    }

    /**
     * Verifies that unregistering during updateAll is safe (via DelayedRemovalArray).
     */
    @Test
    void testSafeDeleteDuringIteration() {
        registry.register("RemoveMe");
        registry.register("KeepMe");
        
        registry.updateAll(s -> {
            if (s.equals("RemoveMe")) {
                registry.unregister(s);
            }
        });
        
        assertEquals(1, registry.getItems().size);
        assertEquals("KeepMe", registry.getItems().get(0));
    }
}
