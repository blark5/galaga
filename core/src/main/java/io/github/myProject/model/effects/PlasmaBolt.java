package io.github.myProject.model.effects;

import io.github.myProject.model.entities.GameEntity;

public class PlasmaBolt extends Projectile {

    public PlasmaBolt(float x, float y) {
        super(x, y, 10f); // 10 Base damage
    }

    @Override
    public void applyEffect(GameEntity target) {
        if (target instanceof io.github.myProject.model.entities.SpaceShip) {
            ((io.github.myProject.model.entities.SpaceShip) target).takeDamage((int) this.damage, this.isCritical);
        }
    }
}
