package io.github.myProject.util.events;

import java.util.ArrayList;
import java.util.List;

/**
 * Helper class that implements the boilerplate logic for the Observer pattern.
 * This class can be used by concrete {@link GamePublisher} implementations 
 * to manage their observer lists and dispatch notifications.
 */
public class SubscriptionHandler {
    private final GamePublisher parentPublisher;
    private transient List<GameObserver> observers;

    /**
     * Initializes the handler with a reference to the publisher it serves.
     * @param parentPublisher The concrete publisher object that delegates its logic to this handler.
     */
    public SubscriptionHandler(GamePublisher parentPublisher) {
        this.parentPublisher = parentPublisher;
        this.observers = new ArrayList<>();
    }

    /**
     * Adds an observer to the subscription list if it's not already present.
     * @param observer The observer to register.
     */
    public void addObserver(GameObserver observer) {
        if (observers == null) observers = new ArrayList<>();
        if (!observers.contains(observer)) {
            observers.add(observer);
        }
    }

    /**
     * Removes an observer from the subscription list.
     * @param observer The observer to unregister.
     */
    public void removeObserver(GameObserver observer) {
        if (observers != null) {
            observers.remove(observer);
        }
    }

    /**
     * Iterates through all registered observers and triggers their {@code update} method.
     * @param event The event identifier string to broadcast.
     */
    public void notifyObservers(String event) {
        if (observers != null) {
            for (GameObserver observer : observers) {
                observer.update(parentPublisher, event);
            }
        }
    }
}
