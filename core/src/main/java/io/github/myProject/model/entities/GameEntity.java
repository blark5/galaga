package io.github.myProject.model.entities;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

/**
 * Root of the hierarchy. Defines what makes an object an "entity" in Galaga.
 */
public abstract class GameEntity {
    protected Vector2 position;
    protected Rectangle hitBox;
    private boolean isAlive;

    public GameEntity(float x, float y) {
        this.position = new Vector2(x, y);
        this.hitBox = new Rectangle(x, y, 1, 1);
        this.isAlive = true;
    }

    public abstract void update(float delta);
    public abstract void render(SpriteBatch batch);

    public boolean isAlive() { return isAlive; }
    public void setAlive(boolean alive) { this.isAlive = alive; }
    public Vector2 getPosition() {
        return position;
    }
    public Rectangle getHitBox() { return hitBox; }
}
