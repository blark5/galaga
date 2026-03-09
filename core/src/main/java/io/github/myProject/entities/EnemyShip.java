package io.github.myProject.entities;

import io.github.myProject.patterns.movement.MoveStrategy;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

/**
 * Abstract class representing a generic enemy.
 * Orchestrates movement using the Strategy pattern.
 */
public abstract class EnemyShip extends SpaceShip {
    protected MoveStrategy moveStrategy;

    public EnemyShip(float x, float y, int health, float speed) {
        super(x, y, health, speed);
    }

    /**
     * Updates the enemy's position based on the assigned strategy.
     * @param delta Time passed since last frame.
     */
    @Override
    public void update(float delta) {
        if (moveStrategy != null) {
            moveStrategy.move(delta, this);
        }
    }

    public void setMoveStrategy(MoveStrategy ms) {
        this.moveStrategy = ms;
    }
}
