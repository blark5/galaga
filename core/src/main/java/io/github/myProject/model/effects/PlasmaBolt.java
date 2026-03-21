package io.github.myProject.model.effects;

import io.github.myProject.model.entities.GameEntity;

public class PlasmaBolt extends Projectile {

    public PlasmaBolt(float damage, String ownerID, float velocity) {
        super(damage, ownerID, velocity);
    }

    @Override
    public void applyEffect(GameEntity target) {
        // Here you link Effect to Entity: apply damage
        // target.takeDamage(damage);
    }

    @Override
    public void move() {
        // Logic to update position
    }
@Override
    public void onImpact() {
        // Implementation for what happens on hit
    }
}
