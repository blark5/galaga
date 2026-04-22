package io.github.myProject.model.effects;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import io.github.myProject.util.Faction;

import io.github.myProject.model.entities.GameEntity;
import java.util.Set;
import java.util.HashSet;

/**
 * Represents a discrete moving object that travels through space.
 * Projectiles have velocity, specialized damage flags (critical/piercing), 
 * and track hit targets to prevent multi-hit bugs.
 */
public abstract class Projectile extends GameEffect {
    /** Vertical movement speed. Positive for upwards, negative for downwards. */
    protected float velocityY;
    
    /** Current spatial coordinates of the projectile */
    protected Vector2 position;
    
    /** Physical interaction boundary */
    protected Rectangle hitBox;
    
    /** Flag for doubled damage calculation */
    protected boolean isCritical = false;
    
    /** Flag indicating if the projectile passes through targets without being destroyed */
    protected boolean isPiercing = false;
    
    /** Set of entities already struck by this specific projectile instance */
    protected Set<GameEntity> hitTargets = new HashSet<>();

    /**
     * Initializes a projectile with base positioning and damage.
     * @param x Spawn horizontal coordinate.
     * @param y Spawn vertical coordinate.
     * @param damage Base hit power.
     */
    public Projectile(float x, float y, float damage) {
        super(damage);
        this.position = new Vector2(x, y);
        this.hitBox = new Rectangle(x, y, 16, 32);
    }
    
    /**
     * Checks if a target has already been processed by this projectile's logic.
     * @param target The entity to check.
     * @return true if already hit.
     */
    public boolean hasHit(GameEntity target) { return hitTargets.contains(target); }

    /**
     * Records a successful hit on an entity to prevent repeated damage frames.
     * @param target The entity struck.
     */
    public void registerHit(GameEntity target) { hitTargets.add(target); }
    
    /**
     * Returns whether this projectile continues moving after hitting a target.
     * @return true if piercing, false otherwise.
     */
    public boolean isPiercing() {
        return isPiercing;
    }

    /**
     * Sets the critical hit status for this projectile.
     * @param critical true to double damage, false for normal damage.
     */
    public void setCritical(boolean critical) {
        this.isCritical = critical;
    }

    public boolean isCritical() {
        return this.isCritical;
    }
/**
 * Sets the owner faction of the projectile and determines its vertical velocity based on the faction.
 * @param faction The faction of the projectile owner.
 */
    @Override
    public void setOwnerFaction(Faction faction) {
        super.setOwnerFaction(faction);
        this.velocityY = (faction == Faction.PLAYER) ? 500f : -300f;
    }

    /**
     * Updates the physical position of the projectile based on its velocity.
     * @param delta Seconds elapsed.
     */
    public void move(float delta) {
        this.position.y += this.velocityY * delta;
        this.hitBox.setPosition(position.x, position.y);
    }
    
    public Rectangle getHitBox() {
        return hitBox;
    }
}
