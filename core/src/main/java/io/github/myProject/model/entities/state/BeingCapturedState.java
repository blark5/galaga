package io.github.myProject.model.entities.state;

import io.github.myProject.model.entities.PlayerShip;
import io.github.myProject.model.entities.GameEntity;
import io.github.myProject.controller.managers.factory.EffectCreator;
import io.github.myProject.controller.managers.EntityManager;
import io.github.myProject.util.GameConfig;

public class BeingCapturedState implements PlayerState {
    @Override
    public void update(PlayerShip ctx, float delta) {
        ctx.getHitBox().setSize(GameConfig.PLAYER_WIDTH, GameConfig.PLAYER_HEIGHT);
        ctx.getHitBox().setPosition(ctx.getPosition().x, ctx.getPosition().y);
    }

    @Override
    public void takeDamage(PlayerShip ctx, int amount) {
        // Invulnerable while being captured
    }

    @Override
    public void move(PlayerShip ctx, float direction, float delta) {
        // Locked out
    }

    @Override
    public void onCollision(PlayerShip ctx, GameEntity other) {
        // Ignore collisions
    }

    @Override
    public void fire(PlayerShip ctx, EffectCreator effectCreator, EntityManager entityManager, String effectType, float spawnX, float spawnY) {
        // Cannot fire
    }

    @Override
    public String getStateType() { return "BEING_CAPTURED"; }
}
