package io.github.myProject.model.patterns.movement;

import io.github.myProject.model.entities.EnemyShip;

/**
 * Strategy interface for enemy movement behaviour.
 *
 * Each enemy holds one active MovementStrategy and delegates its positional
 * update to it.  Swapping the strategy at runtime (e.g. when an enemy dives
 * or returns to formation) is the only thing needed to change behaviour.
 */
public interface MoveStrategy {

    /**
     * Update the enemy's position (and any internal strategy state) for
     * this frame.
     *
     * @param enemy the enemy being moved – cast to your concrete type if needed
     * @param delta seconds since last frame
     */
    void update(EnemyShip enemy, float delta);
}