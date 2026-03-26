package io.github.myProject.model.entities;

import io.github.myProject.util.Faction;
//import io.github.myProject.util.exceptions.InvalidEntityStateException;

/**
 * Abstract base class for all ships (Player and Enemy).
 * Contains pure game logic related to health and movement capabilities.
 */
public abstract class SpaceShip extends GameEntity {

    /** Current health points of the ship. */
    protected int health;

    /** The speed factor used for movement calculations. */
    protected float speed;

    /**
     * @param x Initial horizontal world position.
     * @param y Initial vertical world position.
     * @param health Starting health.
     * @param speed Base movement speed.
     */
    public SpaceShip(float x, float y, Faction faction, int health, float speed) {
        super(x, y, faction);
        this.health = health;
        this.speed = speed;
    }

    /**
     * Triggers the firing logic.
     * Specific firing patterns (e.g., lasers vs bullets) are defined in subclasses.
     */
    public abstract void fire();

    /**
     * Reduces the ship's health.
     *
     * @param amount The amount of damage to inflict.
     * @throws InvalidEntityStateException If the damage value is negative.
     */
    public void takeDamage(int amount) {
        if (amount < 0) {
            return;
            //throw new InvalidEntityStateException("Attempted to apply negative damage: " + amount);
        }

        this.health -= amount;

        if (this.health <= 0) {
            this.health = 0; // Ensure health doesn't stay negative for UI display
            setAlive(false); // GameEntity logic: mark for removal by EntityManager
        }
    }

    // --- Encapsulation: Getters and Setters ---

    public int getHealth() {
        return health;
    }

    public void setHealth(int health) {
        this.health = health;
    }

    public float getSpeed() {
        return speed;
    }

    public void setSpeed(float speed) {
        this.speed = speed;
    }
}