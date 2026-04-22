package io.github.myProject.model.effects;

import io.github.myProject.model.entities.GameEntity;

/**
 * Represents an effect that occupies a spatial volume over a period of time.
 * Unlike projectiles, area effects are stationary and apply impact logic 
 * based on distance or intersection with their radius.
 * Examples: Explosions, Tractor Beams.
 */
public abstract class AreaEffect extends GameEffect {
    /** Horizontal center of the effect area */
    protected float x;
    
    /** Vertical center of the effect area */
    protected float y;
    
    /** The effective range (radius) of the interaction area */
    protected float radius;
    
    /** The total lifespan of the effect in seconds */
    protected float duration;
    
    /** The accumulated time since the effect was spawned */
    protected float stateTime;

    /**
     * Initializes a spatial effect with defined bounds and timeline.
     * @param x Horizontal center.
     * @param y Vertical center.
     * @param damage Hit power (if applicable).
     * @param radius Effective radius.
     * @param duration Lifespan in seconds.
     */
    public AreaEffect(float x, float y, float damage, float radius, float duration) {
        super(damage);
        this.x = x;
        this.y = y;
        this.radius = radius;
        this.duration = duration;
        this.stateTime = 0f;
    }

    /**
     * Updates the internal timer of the effect.
     * @param delta Seconds elapsed.
     */
    public void update(float delta) {
        this.stateTime += delta;
    }

    /**
     * Determines if the effect has exceeded its intended duration.
     * @return true if the effect should be removed from the simulation.
     */
    public boolean isFinished() {
        return this.stateTime >= this.duration;
    }

    public float getX() { return x; }
    public float getY() { return y; }
    public float getRadius() { return radius; }
    public float getStateTime() { return stateTime; }

    /**
     * Geometry check to determine if a specific entity is within the effect's influence.
     * @param e The entity to test.
     * @return true if the entity's position is within the radius.
     */
    public abstract boolean isInside(GameEntity e);
}
