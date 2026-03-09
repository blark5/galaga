package io.github.myProject.patterns.state;

import io.github.myProject.entities.PlayerShip;

/**
 * Interface for the State pattern. Defines how a ship handles input/logic
 * based on its current status.
 */
public interface ShipState {
    void handleInput(PlayerShip ship, float delta);
}
