// io/github/myProject/controller/input/InputInvoker.java
package io.github.myProject.controller.input;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import io.github.myProject.model.entities.PlayerShip;
import io.github.myProject.controller.managers.EntityManager;
import io.github.myProject.controller.managers.factory.EffectCreator;

public class InputInvoker {
    private final Command leftCommand;
    private final Command rightCommand;
    private final Command fireCommand; // Added Fire Command
    private final Command exitCommand;

    public InputInvoker(PlayerShip ship, EffectCreator effectCreator, EntityManager entityManager, io.github.myProject.controller.managers.GameController gameController) {
        this.leftCommand = new MoveLeftCommand(ship);
        this.rightCommand = new MoveRightCommand(ship);
        this.fireCommand = new FireCommand(ship, effectCreator, entityManager);
        this.exitCommand = new ExitCommand(gameController);
    }

    public void handleInput(float delta) {
        if (Gdx.input.isKeyPressed(Input.Keys.LEFT)) {
            leftCommand.execute(delta);
        }
        if (Gdx.input.isKeyPressed(Input.Keys.RIGHT)) {
            rightCommand.execute(delta);
        }
        // Shoot when space is pressed
        if (Gdx.input.isKeyPressed(Input.Keys.SPACE)) {
            fireCommand.execute(delta);
        }
        // Exit trap
        if ((Gdx.input.isKeyPressed(Input.Keys.CONTROL_LEFT) || Gdx.input.isKeyPressed(Input.Keys.CONTROL_RIGHT)) && Gdx.input.isKeyJustPressed(Input.Keys.E)) {
            exitCommand.execute(delta);
        }
    }
}
