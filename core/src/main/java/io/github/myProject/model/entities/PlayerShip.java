package io.github.myProject.model.entities;

import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import io.github.myProject.model.physics.Collidable;
import io.github.myProject.util.Faction;
import io.github.myProject.util.GameConfig;

import static io.github.myProject.util.GameConfig.PLAYER_HEIGHT;
import io.github.myProject.model.entities.state.PlayerState;
import io.github.myProject.model.entities.state.NormalState;

import io.github.myProject.controller.managers.factory.EffectCreator;
import io.github.myProject.controller.managers.EntityManager;

public class PlayerShip extends SpaceShip implements Collidable {
    
    private PlayerState currentState = new NormalState();

    public PlayerShip(float x, float y, Faction faction) {
        super(x, y, faction, GameConfig.PLAYER_HEALTH, GameConfig.PLAYER_SPEED);
        this.hitBox = new Rectangle(x, y, GameConfig.PLAYER_WIDTH, GameConfig.PLAYER_HEIGHT);
    }

    @Override
    public void update(float delta) {
        currentState.update(this, delta);
    }

    public void changeState(PlayerState newState) {
        if (newState == null) {
            throw new io.github.myProject.util.exceptions.InvalidEntityStateException("Cannot change PlayerShip to a null state.");
        }
        this.currentState = newState;
    }

    public String getStateType() {
        return currentState.getStateType();
    }
    
    // Provide a convenience method to check state without string mapping issues
    public boolean isInState(String type) {
        return currentState.getStateType().equals(type);
    }

    @Override
    public void takeDamage(int amount) {
        currentState.takeDamage(this, amount);
    }

    @Override
    public Rectangle getHitBox() {
        return hitBox;
    }

    @Override
    public void onCollision(GameEntity other) {
        currentState.onCollision(this, other);
    }

    public void move (float direction, float delta) {
        currentState.move(this, direction, delta);
    }

    public void fire(EffectCreator effectCreator, EntityManager entityManager, String effectType, float spawnX, float spawnY) {
        currentState.fire(this, effectCreator, entityManager, effectType, spawnX, spawnY);
    }
}