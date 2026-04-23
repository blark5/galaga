package io.github.myProject.model.entities;

import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import io.github.myProject.model.physics.Collidable;
import io.github.myProject.util.Faction;
import io.github.myProject.util.GameConfig;

import static io.github.myProject.util.GameConfig.PLAYER_HEIGHT;
import io.github.myProject.model.entities.state.PlayerState;
import io.github.myProject.model.entities.state.NormalState;

import io.github.myProject.model.factory.EffectCreator;
import io.github.myProject.model.managers.EntityManager;
import io.github.myProject.util.exceptions.InvalidEntityStateException;

/**
 * The primary playable entity in the game world.
 * Manages player-specific logic such as state transitions (Normal, Dual, Captured),
 * input-driven movement, and weapon systems.
 * 
 * The behavior of the ship adapts dynamically based on its current {@link PlayerState}.
 */
public class PlayerShip extends SpaceShip implements Collidable {
    
    private PlayerState currentState = new NormalState();

    /**
     * Initializes a new player ship with standard starting health and speed.
     * @param x The starting horizontal position.
     * @param y The starting vertical position.
     * @param faction The faction (should always be {@link Faction#PLAYER}).
     */
    public PlayerShip(float x, float y, Faction faction) {
        super(x, y, faction, GameConfig.PLAYER_HEALTH, GameConfig.PLAYER_SPEED);
        this.hitBox = new Rectangle(x, y, GameConfig.PLAYER_WIDTH, GameConfig.PLAYER_HEIGHT);
    }

    @Override
    public void update(float delta) {
        currentState.update(this, delta);
    }

    /**
     * Transitions the ship to a new behavioral state.
     * @param newState The implementation of {@link PlayerState} to switch to.
     * @throws InvalidEntityStateException if the provided state is null.
     */
    public void changeState(PlayerState newState) {
        if (newState == null) {
            throw new InvalidEntityStateException("Cannot change PlayerShip to a null state.");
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
    //PlayerShip.java
    @Override
    public void onCollision(GameEntity other) {
        currentState.onCollision(this, other);
    }

    public void move (float direction, float delta) {
        currentState.move(this, direction, delta);
    }

    /**
     * Executes the firing logic, delegating coordinates and factory logic to the current state.
     * @param effectCreator Factory for creating projectiles.
     * @param entityManager Manager for effect registration.
     * @param effectType The identifier for the projectile type.
     * @param spawnX Horizontal spawn offset.
     * @param spawnY Vertical spawn offset.
     */
    public void fire(EffectCreator effectCreator, EntityManager entityManager, String effectType, float spawnX, float spawnY) {
        currentState.fire(this, effectCreator, entityManager, effectType, spawnX, spawnY);
    }
}