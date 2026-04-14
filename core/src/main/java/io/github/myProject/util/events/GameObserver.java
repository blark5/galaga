package io.github.myProject.util.events;

public interface GameObserver {
    void update(GamePublisher publisher, String event);
}