package io.github.myProject.controller.input;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import io.github.myProject.model.entities.PlayerShip;
import io.github.myProject.model.managers.EntityManager;
import io.github.myProject.model.factory.EffectCreator;
import io.github.myProject.controller.GameController;

/**
 * The game commands, wraps commands into objects using Command Pattern
 */
public class InputInvoker {
    private final Command leftCommand;
    private final Command rightCommand;
    private final Command fireCommand;
    private final Command exitCommand;

    /**
     * Maps physical keys to their respective logical commands.
     * @param ship The player's current ship.
     * @param effectCreator Factory for projectile spawning.
     * @param entityManager World manager for entity registration.
     * @param gameController Root facade for systemic commands (Exit).
     */
    public InputInvoker(PlayerShip ship, EffectCreator effectCreator, EntityManager entityManager, GameController gameController) {
        this.leftCommand = new MoveLeftCommand(ship);
        this.rightCommand = new MoveRightCommand(ship);
        this.fireCommand = new FireCommand(ship, effectCreator, entityManager);
        this.exitCommand = new ExitCommand(gameController);
    }

    /**
     * Polls the active input device (Keyboard) and executes mapped commands.
     * @param delta Seconds elapsed since last polling.
     */
    public void handleInput(float delta) {
        if (Gdx.input.isKeyPressed(Input.Keys.LEFT)) {
            leftCommand.execute(delta);
        }
        if (Gdx.input.isKeyPressed(Input.Keys.RIGHT)) {
            rightCommand.execute(delta);
        }
        if (Gdx.input.isKeyPressed(Input.Keys.SPACE)) {
            fireCommand.execute(delta);
        }
        // Control + E secret exit trap
        if ((Gdx.input.isKeyPressed(Input.Keys.CONTROL_LEFT) || Gdx.input.isKeyPressed(Input.Keys.CONTROL_RIGHT)) && Gdx.input.isKeyJustPressed(Input.Keys.E)) {
            exitCommand.execute(delta);
        }
    }
}
