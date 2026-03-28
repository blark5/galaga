package io.github.myProject.model.effects;

import io.github.myProject.model.entities.GameEntity;


public class TractorBeam extends AreaEffect {

    public TractorBeam(float damage, float radius, float duration) {
        super(damage, radius, duration);
    }

    @Override
    public void applyEffect(GameEntity target) {
    }

    @Override
    public boolean isInside(GameEntity e) {
        return false;
    }
}
