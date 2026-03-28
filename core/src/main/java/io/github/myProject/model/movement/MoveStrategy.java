package io.github.myProject.model.movement;

import io.github.myProject.model.entities.EnemyShip;

public interface MoveStrategy {

    /**
     * Update the enemy's position && any internal strategy state
     *
     * @param enemy the enemy being moved
     * @param delta seconds since last frame
     */
    void update(EnemyShip enemy, float delta);
}