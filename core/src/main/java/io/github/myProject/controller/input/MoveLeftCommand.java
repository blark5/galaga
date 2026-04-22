package io.github.myProject.controller.input;

import io.github.myProject.model.entities.PlayerShip;

/**
 * Command to translate the player ship to the left.
 */
public class MoveLeftCommand implements Command {
    private final PlayerShip receiver;

    public MoveLeftCommand(PlayerShip receiver) {
        this.receiver = receiver;
    }

    @Override
    public void execute(float delta) {
        receiver.move(-1.0f, delta);
    }
}