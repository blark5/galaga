package io.github.myProject.model.effects;

import io.github.myProject.model.entities.GameEntity;

/**
 * A projectile that pierces through targets.
 */
public class ArmorPiercingSlug extends Projectile {

    public ArmorPiercingSlug(float damage, String ownerID, float velocity) {
        super(damage, ownerID, velocity);
    }

    @Override
    public void applyEffect(GameEntity target) {
        // Logic: Apply damage regardless of target armor (if you add armor later)
    }

    @Override
    public void move() {
        // Logic for linear movement
    }
    @Override
    public void onImpact() {
        // Special logic: Don't destroy the slug, let it pass through
    }
}
