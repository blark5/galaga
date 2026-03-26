package io.github.myProject.model.effects;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector2;

public abstract class Projectile extends GameEffect {
    protected float velocity;
    protected Vector2 position;

    public Projectile(int x, float y, float damage, String ownerID, float velocity) {
        super(damage, ownerID);
        this.position = new Vector2(x, y);
        this.velocity = velocity;
    }

    public abstract void move(float delta);
    public abstract void render(SpriteBatch batch);
}
