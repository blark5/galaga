package io.github.myProject.model.entities;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import io.github.myProject.model.patterns.state.ShipState;

/**
 * The player-controlled entity.
 * Uses the State Pattern to handle movement modes (Normal, Captured, etc.).
 */
public class PlayerShip extends SpaceShip implements Collidable {

    private ShipState currentState;

    public PlayerShip(float x, float y) {
        super(x, y, 100, 400f); // 100 health, 400 move speed
    }

    @Override
    public void update(float delta) {
        if (currentState != null) {
            currentState.handleInput(this, delta);
        }
    }

    @Override
    public void render(SpriteBatch batch) {
        // Drawing logic goes here
    }

    @Override
    public void fire() {
        // Firing logic
    }

    public void setState(ShipState state) {
        this.currentState = state;
    }

    @Override
    public void onCollision(GameEntity other) {
        // Collision logic
    }
}
