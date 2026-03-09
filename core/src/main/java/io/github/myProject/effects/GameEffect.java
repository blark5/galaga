package io.github.myProject.effects;

import io.github.myProject.entities.GameEntity;

/**
 * Root of the Effect hierarchy.
 */
public abstract class GameEffect {
    protected float damage;
    protected String ownerID;

    public GameEffect(float damage, String ownerID) {
        this.damage = damage;
        this.ownerID = ownerID;
    }

    /**
     * Applies the effect logic to a target GameEntity.
     */
    public abstract void applyEffect(GameEntity target);
}
