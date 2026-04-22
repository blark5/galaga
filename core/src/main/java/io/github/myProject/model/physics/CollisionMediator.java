package io.github.myProject.model.physics;

public interface CollisionMediator {
    void notify(Object sender, String event, Object... context);
}
