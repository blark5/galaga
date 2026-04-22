package io.github.myProject.model.entities.state;

import io.github.myProject.model.entities.PlayerShip;
import io.github.myProject.model.entities.GameEntity;
import io.github.myProject.model.factory.EffectCreator;
import io.github.myProject.model.managers.EntityManager;

/**
 * Interface implementing the State Pattern for the PlayerShip's behavior.
 * Encapsulates all state-dependent logic including movement, firing, 
 * damage reception, and collision handling.
 * 
 * States are responsible for defining how the PlayerShip reacts to input,
 * environmental hazards, and game events.
 */
public interface PlayerState {
    /**
     * Logic update for the player in this specific state.
     * @param ctx Reference to the PlayerShip owning this state.
     * @param delta Seconds since last frame.
     */
    void update(PlayerShip ctx, float delta);

    /**
     * Processes damage based on state-specific rules (e.g. invulnerability).
     * @param ctx Reference to the PlayerShip.
     * @param amount Integer damage points.
     */
    void takeDamage(PlayerShip ctx, int amount);

    /**
     * Handles collisions while in this state.
     * @param ctx Reference to the PlayerShip.
     * @param other The entity collided with.
     */
    void onCollision(PlayerShip ctx, GameEntity other);

    /**
     * Executes movement logic, which may be restricted or modified by state.
     * @param ctx Reference to the PlayerShip.
     * @param direction Input magnitude (-1.0 to 1.0).
     * @param delta Seconds since last frame.
     */
    void move(PlayerShip ctx, float direction, float delta);

    /**
     * Handles firing sequences (single, dual, or none).
     * @param ctx Reference to the PlayerShip.
     * @param effectCreator Factory for creating projectiles.
     * @param entityManager Manager for effect registration.
     * @param effectType Class name or identifier of the effect.
     * @param spawnX Horizontal position offset.
     * @param spawnY Vertical position offset.
     */
    void fire(PlayerShip ctx, EffectCreator effectCreator, EntityManager entityManager, String effectType, float spawnX, float spawnY);

    /**
     * Returns a machine-readable string identifier for the state.
     * @return String constant (e.g., "NORMAL", "DUAL").
     */
    String getStateType();
}
