package io.github.myProject.controller.input;

import io.github.myProject.model.entities.PlayerShip;

public class MoveRightCommand implements Command {
    private final PlayerShip receiver;

    public MoveRightCommand(PlayerShip receiver) {
        this.receiver = receiver;
    }

    @Override
    public void execute(float delta) {
        receiver.move(1.0f, delta);
    }
}