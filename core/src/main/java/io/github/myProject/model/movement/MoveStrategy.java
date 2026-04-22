package io.github.myProject.model.movement;

import io.github.myProject.model.entities.EnemyShip;

/**
 * Defines the contract for enemy movement behaviors via the Strategy Pattern.
 * Implementations define specific movement paths (diving, returning, etc.).
 */
public interface MoveStrategy {

    /**
     * Updates the enemy's position and internal strategy state according to the behavioral algorithm.
     * 
     * @param enemy The EnemyShip instance being controlled.
     * @param delta Time elapsed since the last frame in seconds.
     */
    void update(EnemyShip enemy, float delta);
}