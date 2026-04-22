package io.github.myProject.util.events;

/**
 * Interface for objects that can broadcast events to listeners.
 * Part of the Observer Pattern implementation.
 */
public interface GamePublisher {
    /**
     * Registers a new observer to receive future notifications.
     * @param observer The listener to add.
     */
    void addObserver(GameObserver observer);

    /**
     * Unregisters an observer so it no longer receives notifications.
     * @param observer The listener to remove.
     */
    void removeObserver(GameObserver observer);

    /**
     * Broadcasts an event message to all currently registered observers.
     * @param event The event identifier string.
     */
    void notifyObservers(String event);
}
