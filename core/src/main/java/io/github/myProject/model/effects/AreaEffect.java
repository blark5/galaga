package io.github.myProject.model.effects;

import io.github.myProject.model.entities.GameEntity;

public abstract class AreaEffect extends GameEffect {
    protected float x, y;
    protected float radius;
    protected float duration;
    protected float stateTime;

    public AreaEffect(float x, float y, float damage, float radius, float duration) {
        super(damage);
        this.x = x;
        this.y = y;
        this.radius = radius;
        this.duration = duration;
        this.stateTime = 0f;
    }

    public void update(float delta) {
        this.stateTime += delta;
    }

    public boolean isFinished() {
        return this.stateTime >= this.duration;
    }

    public float getX() { return x; }
    public float getY() { return y; }
    public float getRadius() { return radius; }
    public float getStateTime() { return stateTime; }

    public abstract boolean isInside(GameEntity e);
}
