package io.github.myProject.model.patterns.state;

import io.github.myProject.model.entities.PlayerShip;

/**
 * State when the ship is held by the Boss's tractor beam.
 * Movement is restricted/disabled, and the ship is pulled upward.
 */
public class CapturedState implements ShipState {

    @Override
    public void handleInput(PlayerShip ship, float delta) {
        // 1. Disable player movement (no Gdx.input checks!)

        // 2. Add "tractor beam pull" logic
        // The ship is slowly pulled toward the top of the screen
        ship.getPosition().y += 100 * delta;

        // 3. Optional: Add rotation or animation logic here
    }
}
