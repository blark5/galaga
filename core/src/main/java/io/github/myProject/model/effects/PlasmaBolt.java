package io.github.myProject.model.effects;

import io.github.myProject.model.entities.GameEntity;

public class PlasmaBolt extends Projectile {

    public PlasmaBolt(float x, float y) {
        super(x, y, 10f); // 10 Base damage
    }

    @Override
    public void applyEffect(GameEntity target) {
        if (this.mediator != null) {
            this.mediator.notify(this, "DEAL_DAMAGE", target);
        }
    }
}
