package io.github.myProject.model.entities.state;

import io.github.myProject.model.entities.PlayerShip;
import io.github.myProject.model.entities.GameEntity;
import io.github.myProject.controller.managers.factory.EffectCreator;
import io.github.myProject.controller.managers.EntityManager;

public interface PlayerState {
    void update(PlayerShip ctx, float delta);
    void takeDamage(PlayerShip ctx, int amount);
    void onCollision(PlayerShip ctx, GameEntity other);
    void move(PlayerShip ctx, float direction, float delta);
    void fire(PlayerShip ctx, EffectCreator effectCreator, EntityManager entityManager, String effectType, float spawnX, float spawnY);
    String getStateType();
}
