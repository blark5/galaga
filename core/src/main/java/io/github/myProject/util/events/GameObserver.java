package io.github.myProject.util.events;

/**
 * Interface for objects that want to listen for game-world events.
 * Part of the Observer Pattern implementation.
 */
public interface GameObserver {
    /**
     * Called when a publisher notifies its observers of a state change or event.
     * @param publisher The source of the event.
     * @param event A string identifier representing the event (e.g., "ENTITY_DIED", "VICTORY").
     */
    void update(GamePublisher publisher, String event);
}