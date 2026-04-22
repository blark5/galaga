package io.github.myProject.controller.managers;

public interface CollisionMediator {
    void notify(Object sender, String event, Object... context);
}
