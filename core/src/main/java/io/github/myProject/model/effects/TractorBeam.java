package io.github.myProject.model.effects;

import io.github.myProject.model.entities.GameEntity;


public class TractorBeam extends AreaEffect {

    public TractorBeam(float x, float y) {
        super(x, y, 0f, 60f, 2.0f);
    }

    @Override
    public void applyEffect(GameEntity target) {
    }

    @Override
    public boolean isInside(GameEntity e) {
        return false;
    }
}
