package io.github.myProject.model.effects;

import io.github.myProject.model.entities.GameEntity;

/**
 * Represents a tractor beam effect that pulls entities toward its center.
 * The beam uses a proximity-based detection system where the effective radius
 * is doubled to allow for a wider capture zone before the entity is fully 
 * within the core beam area.
 */
public class TractorBeam extends AreaEffect {
    public TractorBeam(float x, float y) {
        super(x, y, 0f, 60f, 3.0f); 
    }

    /**
     * Notifies the mediator that a tractor beam has successfully hit a target.
     * @param target The GameEntity (usually PlayerShip) that entered the beam.
     */
    @Override
    public void applyEffect(GameEntity target) {
        if (this.mediator != null) {
            this.mediator.notify(this, "TRACTOR_BEAM_HIT", target);
        }
    }

    @Override
    public boolean isInside(GameEntity e) {
        // Broadcast proximity for any entity, let the Mediator decide logic
        return e.getPosition().dst(this.x, this.y) < this.radius * 2;
    }
}
