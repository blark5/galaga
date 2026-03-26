package io.github.myProject.model.patterns.state;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import io.github.myProject.model.entities.PlayerShip;

/**
 * Concrete State: Represents the player's ship in its standard functional mode.
 * Logic here allows for movement and firing inputs.
 */
public class NormalState implements ShipState {

    @Override
    public void update(PlayerShip ship, float delta) {
        float speed = ship.getSpeed();
        float positionX = ship.getPosition().x;

        // 1. Handle Movement Logic
        if (Gdx.input.isKeyPressed(Input.Keys.LEFT)) {
            positionX -= speed * delta;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.RIGHT)) {
            positionX += speed * delta;
        }

        // 2. Clamping Logic (Prevent ship from leaving screen)
        // Assuming 800 is your viewport width, and 32 is ship width
        float minX = 0;
        float maxX = 800 - 32;

        if (positionX < minX) positionX = minX;
        if (positionX > maxX) positionX = maxX;

        // 3. Update Model
        ship.getPosition().x = positionX;

        // 4. Handle Firing (Logic only, no graphical drawing here)
        if (Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) {
            ship.fire();
        }
    }
}