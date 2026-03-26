package io.github.myProject.model.entities;

import io.github.myProject.util.Faction;
import io.github.myProject.model.patterns.movement.MoveStrategy;

/**
 * Abstract class representing a generic enemy.
 * Orchestrates movement using the Strategy pattern.
 */
public abstract class EnemyShip extends SpaceShip {
    protected MoveStrategy moveStrategy;

    public EnemyShip(float x, float y, Faction faction, int health, float speed) {
        super(x, y, faction, health, speed);
    }

    /**
     * Updates the enemy's position based on the assigned strategy.
     * @param delta Time passed since last frame.
     */
    @Override
    public void update(float delta) {
        if (moveStrategy != null) {
            moveStrategy.update(this, delta);
        }
    }

    public void setMoveStrategy(MoveStrategy ms) {
        this.moveStrategy = ms;
    }
}
