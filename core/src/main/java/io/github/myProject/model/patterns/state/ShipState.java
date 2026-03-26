// io/github/myProject/model/patterns/state/ShipState.java
package io.github.myProject.model.patterns.state;
import io.github.myProject.model.entities.PlayerShip;

/** State Pattern: Manages ship behavior modes. */
public interface ShipState {
    void update(PlayerShip ship, float delta);
}