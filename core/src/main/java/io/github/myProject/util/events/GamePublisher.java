package io.github.myProject.util.events;

public interface GamePublisher {
    void addObserver(GameObserver observer);
    void removeObserver(GameObserver observer);
    void notifyObservers(String event);
}
