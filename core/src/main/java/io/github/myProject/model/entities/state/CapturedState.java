package io.github.myProject.model.entities.state;

import io.github.myProject.model.entities.PlayerShip;
import io.github.myProject.model.entities.GameEntity;
import io.github.myProject.model.factory.EffectCreator;
import io.github.myProject.model.managers.EntityManager;
import io.github.myProject.util.GameConfig;

/**
 * State representing a player ship that has been successfully kidnapped by a Boss.
 * The ship is held in the enemy formation and becomes an additional target 
 * for the player unless rescued.
 * Internal logic disables all user input (movement/firing).
 */
public class CapturedState implements PlayerState {
    @Override
    public void update(PlayerShip ctx, float delta) {
        ctx.getHitBox().setSize(GameConfig.PLAYER_WIDTH, GameConfig.PLAYER_HEIGHT);
        ctx.getHitBox().setPosition(ctx.getPosition().x, ctx.getPosition().y);
    }

    @Override
    public void takeDamage(PlayerShip ctx, int amount) {
        // Invulnerable while captured or handled as an enemy entity
    }

    @Override
    public void move(PlayerShip ctx, float direction, float delta) {
        // Locked out
    }

    @Override
    public void onCollision(PlayerShip ctx, GameEntity other) {
        // Ignore collisions or handle as part of formation
    }

    @Override
    public void fire(PlayerShip ctx, EffectCreator effectCreator, EntityManager entityManager, String effectType, float spawnX, float spawnY) {
        // Cannot fire
    }

    @Override
    public String getStateType() { return "CAPTURED"; }
}
