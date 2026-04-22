package io.github.myProject.util.events;

import java.util.ArrayList;
import java.util.List;

public class SubscriptionHandler {
    private final GamePublisher parentPublisher;
    private transient List<GameObserver> observers;

    /**
     * @param parentPublisher The concrete publisher object that delegates its subscription mapping logic.
     */
    public SubscriptionHandler(GamePublisher parentPublisher) {
        this.parentPublisher = parentPublisher;
        this.observers = new ArrayList<>();
    }

    public void addObserver(GameObserver observer) {
        if (observers == null) observers = new ArrayList<>();
        if (!observers.contains(observer)) {
            observers.add(observer);
        }
    }

    public void removeObserver(GameObserver observer) {
        if (observers != null) {
            observers.remove(observer);
        }
    }

    public void notifyObservers(String event) {
        if (observers != null) {
            for (GameObserver observer : observers) {
                observer.update(parentPublisher, event);
            }
        }
    }
}
