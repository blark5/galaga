package io.github.myProject.controller.input;

import io.github.myProject.model.entities.PlayerShip;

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