package io.github.myProject.model.effects;

import io.github.myProject.model.entities.GameEntity;

public abstract class AreaEffect extends GameEffect {
    protected float radius;
    protected float duration;

    public AreaEffect(float damage, float radius, float duration) {
        super(damage);
        this.radius = radius;
        this.duration = duration;
    }

    public abstract boolean isInside(GameEntity e);
}
