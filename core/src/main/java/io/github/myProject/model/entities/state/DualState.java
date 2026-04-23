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
 * Power-up state representing two fighters linked together.
 * Doubles the player's firing capability and spatial hitbox size.
 * If fatal damage is taken in this state, the ship reverts to NormalState
 * instead of being destroyed (functioning as an extra life).
 */
public class DualState implements PlayerState {
    /**
     * Synchronizes the ship's dual hitbox and position.
     * @param ctx The PlayerShip instance.
     * @param delta Seconds elapsed.
     */
    @Override
    public void update(PlayerShip ctx, float delta) {
        ctx.getHitBox().setSize(GameConfig.PLAYER_WIDTH * 2, GameConfig.PLAYER_HEIGHT);
        ctx.getHitBox().setPosition(ctx.getPosition().x, ctx.getPosition().y);
    }

    /** (DualState.java)
     * Processes damage normally by reducing the ship's health.
     * If health reaches zero, the ship is marked as dead.
     * @param player The PlayerShip instance.
     * @param amount Damage amount to apply.
     */
    @Override
    public void takeDamage(PlayerShip player, int amount) {
        if (amount < 0) return;

        int health = player.getHealth() - amount;

        if (health <= 0) {
            player.changeState(new NormalState());
            player.setHealth(GameConfig.PLAYER_HEALTH);
        } else {
            player.setHealth(health);
        }
    }

    /** (DualState.java)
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
     * Executes horizontal movement adjusted for the larger dual footprint.
     * @param ctx The PlayerShip instance.
     * @param direction Input magnitude.
     * @param delta Seconds elapsed.
     */
    @Override
    public void move(PlayerShip ctx, float direction, float delta) {
        float nextX = ctx.getPosition().x + (direction * GameConfig.PLAYER_SPEED * delta);
        ctx.getPosition().x = MathUtils.clamp(nextX, 0, GameConfig.WORLD_WIDTH - (GameConfig.PLAYER_WIDTH * 2));
    }

    /**
     * Fires two projectiles simultaneously from either side of the dual ship.
     * @param ctx The PlayerShip instance.
     * @param effectCreator Factory for projectiles.
     * @param entityManager World manager.
     * @param effectType Projectile ID.
     * @param spawnX Horizontal center.
     * @param spawnY Vertical center.
     */
    @Override
    public void fire(PlayerShip ctx, EffectCreator effectCreator, EntityManager entityManager, String effectType, float spawnX, float spawnY) {
        GameEffect laser1 = (GameEffect) effectCreator.create(effectType, spawnX - 8f, spawnY);
        GameEffect laser2 = (GameEffect) effectCreator.create(effectType, spawnX + GameConfig.PLAYER_WIDTH + 8f, spawnY);
        
        if (laser1 != null && laser2 != null) {
            if (laser1 instanceof Projectile) {
                ((Projectile) laser1).setOwnerFaction(ctx.getFaction());
                ((Projectile) laser2).setOwnerFaction(ctx.getFaction());
            }
            entityManager.addEffect(laser1);
            entityManager.addEffect(laser2);
        }
    }

    @Override
    public String getStateType() { return "DUAL"; }
}
