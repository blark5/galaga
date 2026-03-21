package io.github.myProject.model.effects;

public abstract class Projectile extends GameEffect {
    protected float velocity;

    public Projectile(float damage, String ownerID, float velocity) {
        super(damage, ownerID);
        this.velocity = velocity;
    }

    public abstract void move();
    public abstract void onImpact();
}
