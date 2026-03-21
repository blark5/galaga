package io.github.myProject.model.effects;

import io.github.myProject.model.entities.GameEntity;

/**
 * An area effect representing an explosion that damages everything in range.
 */
public class Explosion extends AreaEffect {
    private float currentAlpha;

    public Explosion(float damage, String ownerID, float radius, float duration) {
        super(damage, ownerID, radius, duration);
        this.currentAlpha = 1.0f;
    }

    @Override
    public void applyEffect(GameEntity target) {
        // Logic: Apply damage to any target inside the radius
    }

    @Override
    public boolean isInside(GameEntity e) {
        // Logic: Check if target is within explosion radius
        return false;
    }
}
