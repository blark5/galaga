package io.github.myProject.model.entities;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import io.github.myProject.util.Faction;

/**
 * The base abstract class for all objects in the game world.
 */
public abstract class GameEntity {
    protected Faction faction;
    /** Current position of the entity in the world coordinate system. */
    protected Vector2 position;

    /** The hitBox used for collision detection. */
    protected Rectangle hitBox;

    /** Internal state tracking if the entity should remain in the game loop. */
    private boolean isAlive;

    /**
     * @param x Initial horizontal world position.
     * @param y Initial vertical world position.
     */
    public GameEntity(float x, float y, Faction faction) {
        this.position = new Vector2(x, y);
        this.hitBox = new Rectangle(x, y, 0, 0); // Size redefined by concrete subclass
        this.isAlive = true;
        this.faction = faction;
    }

    /**
     * Updates the entity's internal state (e.g., position, health, logic).
     * @param delta Time passed since the last frame in seconds.
     */
    public abstract void update(float delta);

    public boolean isAlive() {
        return isAlive;
    }

    public void setAlive(boolean isAlive) {
        this.isAlive = isAlive;
    }

    public Vector2 getPosition() {
        return position;
    }

    public void setPosition(Vector2 position) {
        this.position = position;
    }

    public Rectangle getHitBox() {
        return hitBox;
    }
    public Faction getFaction(){
        return faction;
    }
}