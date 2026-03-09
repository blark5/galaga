package io.github.myProject.effects;

import io.github.myProject.entities.GameEntity;

public abstract class AreaEffect extends GameEffect {
    protected float radius;
    protected float duration;

    public AreaEffect(float damage, String ownerID, float radius, float duration) {
        super(damage, ownerID);
        this.radius = radius;
        this.duration = duration;
    }

    public abstract boolean isInside(GameEntity e);
}
