package io.github.myProject.model.patterns.movement;

import io.github.myProject.model.entities.GameEntity;

/**
 * Strategy interface for enemy movement.
 * Allows switching behavior at runtime without changing the EnemyShip class.
 */
public interface MoveStrategy {
    /**
     * @param delta Time since last frame.
     * @param entity The entity to move.
     */
    void move(float delta, GameEntity entity);
}
