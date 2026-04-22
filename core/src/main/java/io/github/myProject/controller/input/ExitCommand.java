package io.github.myProject.controller.input;

import io.github.myProject.controller.GameController;

/**
 * Command to request a terminal exit from the game session.
 */
public class ExitCommand implements Command {
    private final GameController receiver;

    public ExitCommand(GameController receiver) {
        this.receiver = receiver;
    }

    @Override
    public void execute(float delta) {
        receiver.requestExit();
    }
}
