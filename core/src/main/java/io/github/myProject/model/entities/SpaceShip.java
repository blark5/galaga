package io.github.myProject.model.entities;

import io.github.myProject.util.Faction;
/**
 * Abstract representation of a spaceship with health and speed attributes.
 * Serves as the parent for both PlayerShip and EnemyShip.
 * Provides basic damage processing and survivability logic.
 */
public abstract class SpaceShip extends GameEntity {

    /** Current health of the ship. Entities are destroyed when this hits 0. */
    protected int health;

    /** Movement speed in world units per second. */
    protected float speed;

    /**
     * Constructs a spaceship with defined combat and movement stats.
     * @param x Initial horizontal world position.
     * @param y Initial vertical world position.
     * @param faction Ownership faction (PLAYER/ENEMY).
     * @param health Starting health
     * @param speed speed in world units.
     */
    public SpaceShip(float x, float y, Faction faction, int health, float speed) {
        super(x, y, faction);
        this.health = health;
        this.speed = speed;
    }
    /**
     * Processes standard incoming damage and updates alive status.
     * @param amount The integer amount to subtract from current health.
     */
    public void takeDamage(int amount) {
        if (amount < 0) {
            return;
        }

        this.health -= amount;

        if (this.health <= 0) {
            this.health = 0;
            setAlive(false);
        }
    }

    /**
     * Advanced damage processing with critical hit support.
     * Method Overloading: Same method name 'takeDamage', but different parameter signature.
     * Applies a multiplier if the incoming damage is marked as a critical hit.
     * 
     * @param baseAmount The raw damage amount.
     * @param isCritical Whether this hit should be doubled (multiplied by 2).
     */
    public void takeDamage(int baseAmount, boolean isCritical) {
        int finalDamage = isCritical ? baseAmount * 2 : baseAmount;
        this.takeDamage(finalDamage); // Delegates to the primary takeDamage method
    }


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