package io.github.myProject.model.entities.state;

import com.badlogic.gdx.math.MathUtils;
import io.github.myProject.model.entities.PlayerShip;
import io.github.myProject.model.entities.GameEntity;
import io.github.myProject.model.entities.EnemyShip;
import io.github.myProject.model.effects.GameEffect;
import io.github.myProject.model.effects.Projectile;
import io.github.myProject.model.factory.EffectCreator;
import io.github.myProject.model.managers.EntityManager;
import io.github.myProject.util.GameConfig;

/**
 * Standard operational state of the PlayerShip.
 * Allows full movement within screen boundaries and firing directed by user input.
 * Implements standard health reduction upon receiving damage.
 */
public class NormalState implements PlayerState {
    @Override
    public void update(PlayerShip ctx, float delta) {
        ctx.getHitBox().setSize(GameConfig.PLAYER_WIDTH, GameConfig.PLAYER_HEIGHT);
        ctx.getHitBox().setPosition(ctx.getPosition().x, ctx.getPosition().y);
    }

    /**
     * Processes damage normally by reducing the ship's health.
     * If health reaches zero, the ship is marked as dead.
     * @param ctx The PlayerShip instance.
     * @param amount Damage amount to apply.
     */
    @Override
    public void takeDamage(PlayerShip ctx, int amount) {
        if (amount < 0) return;
        int health = ctx.getHealth() - amount;
        if (health <= 0) {
            ctx.setHealth(0);
            ctx.setAlive(false);
        } else {
            ctx.setHealth(health);
        }
    }

    /**
     * Responds to collisions by notifying the mediator of a physical impact.
     * @param ctx The PlayerShip instance.
     * @param other The entity involved in the collision.
     */
    @Override
    public void onCollision(PlayerShip ctx, GameEntity other) {
        if (other instanceof EnemyShip) {
            if (ctx.getMediator() != null) {
                ctx.getMediator().notify(ctx, "PHYSICAL_IMPACT", other);
            }
        }
    }

    /**
     * Calculates horizontal movement based on speed and clamps it within screen bounds.
     * @param ctx The PlayerShip instance.
     * @param direction The movement direction (-1.0 to 1.0).
     * @param delta Time elapsed since the last frame.
     */
    @Override
    public void move(PlayerShip ctx, float direction, float delta) {
        float nextX = ctx.getPosition().x + (direction * GameConfig.PLAYER_SPEED * delta);
        ctx.getPosition().x = MathUtils.clamp(nextX, 0, GameConfig.WORLD_WIDTH - GameConfig.PLAYER_WIDTH);
    }

    /**
     * Creates and registers a projectile effect at the specified coordinates.
     * @param ctx The PlayerShip instance.
     * @param effectCreator Factory to generate the projectile.
     * @param entityManager Manager to register the new effect.
     * @param effectType The type of projectile to create.
     * @param spawnX The horizontal spawn coordinate.
     * @param spawnY The vertical spawn coordinate.
     */
    @Override
    public void fire(PlayerShip ctx, EffectCreator effectCreator, EntityManager entityManager, String effectType, float spawnX, float spawnY) {
        GameEffect laser = (GameEffect) effectCreator.create(effectType, spawnX, spawnY);
        if (laser != null) {
            if (laser instanceof Projectile) {
                ((Projectile) laser).setOwnerFaction(ctx.getFaction());
            }
            entityManager.addEffect(laser);
        }
    }

    @Override
    public String getStateType() { return "NORMAL"; }
}
