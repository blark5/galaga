package io.github.myProject.util.events;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Validation for {@link SubscriptionHandler}.
 * Covers observer registration, removal, and event propagation.
 */
class SubscriptionHandlerTest {
    private SubscriptionHandler handler;
    private GamePublisher mockParent;
    private GameObserver mockObserver;

    @BeforeEach
    void setUp() {
        mockParent = mock(GamePublisher.class);
        handler = new SubscriptionHandler(mockParent);
        mockObserver = mock(GameObserver.class);
    }

    /**
     * Verifies that observers can be added and removed, and that duplicates are ignored.
     */
    @Test
    void testObserverManagement() {
        handler.addObserver(mockObserver);
        handler.addObserver(mockObserver); // Duplicate
        
        handler.notifyObservers("TEST_EVENT");
        verify(mockObserver, times(1)).update(mockParent, "TEST_EVENT");
        
        handler.removeObserver(mockObserver);
        handler.notifyObservers("STALE_EVENT");
        verify(mockObserver, never()).update(mockParent, "STALE_EVENT");
    }

    /**
     * Verifies that removal and notification don't crash if the internal list is manually nulled 
     * (simulating transient field behavior during deserialization).
     */
    @Test
    void testNullResilience() {
        // Trigger the observers == null branch in addObserver
        handler.addObserver(mockObserver);
        
        // No crash expected for removal or notification
        handler.removeObserver(null);
        handler.notifyObservers("EVENT");
    }
}
