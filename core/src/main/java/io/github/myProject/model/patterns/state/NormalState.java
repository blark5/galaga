package io.github.myProject.model.patterns.state;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import io.github.myProject.model.entities.PlayerShip;

public class NormalState implements ShipState {

    @Override
    public void handleInput(PlayerShip ship, float delta) {
        float speed = ship.getSpeed();

        if (Gdx.input.isKeyPressed(Input.Keys.LEFT)) {
            ship.getPosition().x -= speed * delta;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.RIGHT)) {
            ship.getPosition().x += speed * delta;
        }

        // Clamp to screen edges
        // (You can add clamp logic here using Gdx.graphics.getWidth())
    }
}
