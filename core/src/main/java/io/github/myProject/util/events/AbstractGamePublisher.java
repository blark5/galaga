package io.github.myProject.util.events;

import java.util.ArrayList;
import java.util.List;

public abstract class AbstractGamePublisher implements GamePublisher {
    protected transient List<GameObserver> observers = new ArrayList<>();

    @Override
    public void addObserver(GameObserver observer) {
        if (observers == null) observers = new ArrayList<>();
        if (!observers.contains(observer)) {
            observers.add(observer);
        }
    }

    @Override
    public void removeObserver(GameObserver observer) {
        if (observers != null) {
            observers.remove(observer);
        }
    }

    @Override
    public void notifyObservers(String event) {
        if (observers != null) {
            for (GameObserver observer : observers) {
                observer.update(this, event);
            }
        }
    }
}
