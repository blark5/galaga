package io.github.myProject.model.entities;

/**
 * Generalization of all ships. Adds health and speed.
 */
public abstract class SpaceShip extends GameEntity {
    protected int health;
    protected float speed;

    public SpaceShip(float x, float y, int health, float speed) {
        super(x, y);
        this.health = health;
        this.speed = speed;
    }

    public abstract void fire();

    public void takeDamage(int amount) {
        this.health -= amount;
        if (this.health <= 0) setAlive(false);
    }
}
