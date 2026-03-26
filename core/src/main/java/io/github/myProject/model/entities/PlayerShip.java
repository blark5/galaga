package io.github.myProject.model.entities;

import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import io.github.myProject.model.Collidable;
import io.github.myProject.util.Faction;
import io.github.myProject.model.patterns.state.ShipState;
import io.github.myProject.model.patterns.state.NormalState;
import io.github.myProject.util.GameConfig;

/**
 * Model representing the player's ship.
 * Uses the State Pattern to handle different gameplay modes (Normal, Captured, etc.).
 */
public class PlayerShip extends SpaceShip implements Collidable {

    /** Current behavior state of the player ship. */
    private ShipState currentState;

    /**
     * Constructs a new player ship.
     * @param x Initial X world position.
     * @param y Initial Y world position.
     */
    public PlayerShip(int x, float y, Faction faction) {
        super(x, y, faction, 100, GameConfig.PLAYER_SPEED); // 100 HP, 300f speed
        this.hitBox = new Rectangle(x, y, 32, 32); // Default size
        this.currentState = new NormalState(); // Default to normal movement
    }

    /**
     * Delegates input handling to the current state.
     * This decouples the ship logic from the specific input hardware.
     */
    @Override
    public void update(float delta) {
        if (currentState != null) {
            currentState.update(this, delta);
        }
    }

    /**
     * Executes the firing logic.
     * In a full implementation, this would trigger the ProjectileFactory.
     */
    @Override
    public void fire() {
        // Logic to spawn a projectile at current position
    }

    /**
     * Allows dynamic switching of ship behavior (e.g., when caught in a tractor beam).
     * @param state The new state to adopt.
     */
    public void setState(ShipState state) {
        this.currentState = state;
    }

    // --- Interface Implementation: Collidable ---

    @Override
    public Rectangle getHitBox() {
        return hitBox;
    }

    @Override
    public void onCollision(GameEntity other) {
        // Logic for taking damage from enemies or projectiles
        // If 'other' is an Enemy, reduce health
        if (other instanceof EnemyShip) {
            this.takeDamage(50);
        }
    }
    public void move (float direction, float delta) {
        float nextX = this.position.x + (direction * GameConfig.PLAYER_SPEED * delta);
        this.position.x = MathUtils.clamp( // so that we don't get ouside the borders
                nextX,
                0,
                GameConfig.WORLD_WIDTH - GameConfig.PLAYER_WIDTH
        );
    }
}