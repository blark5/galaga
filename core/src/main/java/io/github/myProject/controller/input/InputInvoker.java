// io/github/myProject/controller/input/InputInvoker.java
package io.github.myProject.controller.input;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import io.github.myProject.model.entities.PlayerShip;

public class InputInvoker {
    private final Command leftCommand;
    private final Command rightCommand;

    public InputInvoker(PlayerShip ship) {
        this.leftCommand = new MoveLeftCommand(ship);
        this.rightCommand = new MoveRightCommand(ship);
    }

    public void handleInput(float delta) {
        if (Gdx.input.isKeyPressed(Input.Keys.LEFT)) {
            leftCommand.execute(delta);
        }
        if (Gdx.input.isKeyPressed(Input.Keys.RIGHT)) {
            rightCommand.execute(delta);
        }
    }
}