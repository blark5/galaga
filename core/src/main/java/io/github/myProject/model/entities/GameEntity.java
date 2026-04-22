package io.github.myProject.model.entities;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import io.github.myProject.util.Faction;
import io.github.myProject.model.physics.CollisionMediator;

/**
 * Abstract root class for all interactive objects in the game world.
 * Provides core spatial tracking (position, hitbox) and faction-based identification.
 * Utilizes the Mediator pattern for decoupled collision handling.
 */
public abstract class GameEntity {
    /** The faction this entity belongs to (e.g., PLAYER, ENEMY) */
    protected Faction faction;
    
    /** The current world coordinates of the entity */
    protected Vector2 position;
    
    /** The physical boundaries used for collision detection */
    protected Rectangle hitBox;
    
    /** Life status flag; entities are removed from the simulation when false */
    private boolean isAlive;
    
    /** Reference to the mediator that resolves physical impacts and interactions */
    protected CollisionMediator mediator;

    /**
     * Initializes a new game entity at the specified coordinates.
     * @param x The horizontal starting position.
     * @param y The vertical starting position.
     * @param faction The owner faction for this entity.
     */
    public GameEntity(float x, float y, Faction faction) {
        this.position = new Vector2(x, y);
        this.hitBox = new Rectangle(x, y, 0, 0); // Size redefined by concrete subclass
        this.isAlive = true;
        this.faction = faction;
    }

    /**
     * Updates the entity's logic state for a single simulation step.
     * Implementing classes define movement and behavior here.
     * @param delta The time elapsed since the last frame in seconds.
     */
    public abstract void update(float delta);

    /**
     * Assigns a collision mediator to handle physical events for this entity.
     * @param mediator The manager implementing the CollisionMediator interface.
     */
    public void setMediator(CollisionMediator mediator) {
        this.mediator = mediator;
    }

    public CollisionMediator getMediator() {
        return this.mediator;
    }

    public boolean isAlive() {
        return isAlive;
    }

    public void setAlive(boolean isAlive) {
        this.isAlive = isAlive;
    }

    public Vector2 getPosition() {
        return position;
    }

    public Rectangle getHitBox() {
        return hitBox;
    }
    public Faction getFaction(){
        return faction;
    }
    public void setPosition(Vector2 position) {
        this.position = position;
    }
}