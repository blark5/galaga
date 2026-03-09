package io.github.myProject.effects;

import io.github.myProject.effects.GameEffect;

public abstract class Projectile extends GameEffect {
    protected float velocity;

    public Projectile(float damage, String ownerID, float velocity) {
        super(damage, ownerID);
        this.velocity = velocity;
    }

    public abstract void move();
    public abstract void onImpact();
}
