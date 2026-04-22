package io.github.myProject.model.effects;

import io.github.myProject.model.entities.GameEntity;

public class TractorBeam extends AreaEffect {
    public TractorBeam(float x, float y) {
        super(x, y, 0f, 60f, 3.0f); 
    }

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
