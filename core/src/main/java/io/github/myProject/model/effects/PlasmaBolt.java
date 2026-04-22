package io.github.myProject.model.effects;

import io.github.myProject.model.entities.GameEntity;

/**
 * The standard projectile used by both the player and basic enemies.
 * Moves linearly and deals 10 points of base damage.
 */
public class PlasmaBolt extends Projectile {

    /**
     * Constructs a single plasma discharge at the specified world location.
     * @param x Spawn horizontal coordinate.
     * @param y Spawn vertical coordinate.
     */
    public PlasmaBolt(float x, float y) {
        super(x, y, 10f); // 10 Base damage
    }

    /**
     * Notifies the mediator that this bolt has struck a target, requesting damage application.
     * @param target The GameEntity hit by the projectile.
     */
    @Override
    public void applyEffect(GameEntity target) {
        if (this.mediator != null) {
            this.mediator.notify(this, "DEAL_DAMAGE", target);
        }
    }
}
