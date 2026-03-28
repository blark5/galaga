package io.github.myProject.model.entities;

import io.github.myProject.util.Faction;
public abstract class SpaceShip extends GameEntity {

    protected int health;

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