package io.github.myProject.model.entities.state;

import com.badlogic.gdx.math.MathUtils;
import io.github.myProject.model.entities.PlayerShip;
import io.github.myProject.model.entities.GameEntity;
import io.github.myProject.model.entities.EnemyShip;
import io.github.myProject.model.effects.GameEffect;
import io.github.myProject.model.effects.Projectile;
import io.github.myProject.controller.managers.factory.EffectCreator;
import io.github.myProject.controller.managers.EntityManager;
import io.github.myProject.util.GameConfig;

public class DualState implements PlayerState {
    @Override
    public void update(PlayerShip ctx, float delta) {
        ctx.getHitBox().setSize(GameConfig.PLAYER_WIDTH * 2, GameConfig.PLAYER_HEIGHT);
        ctx.getHitBox().setPosition(ctx.getPosition().x, ctx.getPosition().y);
    }

    @Override
    public void takeDamage(PlayerShip ctx, int amount) {
        if (amount < 0) return;
        int health = ctx.getHealth() - amount;
        if (health <= 0) {
            ctx.changeState(new NormalState());
            ctx.setHealth(GameConfig.PLAYER_HEALTH);
        } else {
            ctx.setHealth(health);
        }
    }

    @Override
    public void onCollision(PlayerShip ctx, GameEntity other) {
        if (other instanceof EnemyShip) {
            if (ctx.getMediator() != null) {
                ctx.getMediator().notify(ctx, "PHYSICAL_IMPACT", other);
            }
        }
    }

    @Override
    public void move(PlayerShip ctx, float direction, float delta) {
        float nextX = ctx.getPosition().x + (direction * GameConfig.PLAYER_SPEED * delta);
        ctx.getPosition().x = MathUtils.clamp(nextX, 0, GameConfig.WORLD_WIDTH - (GameConfig.PLAYER_WIDTH * 2));
    }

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
