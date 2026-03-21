package io.github.myProject.view.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import io.github.myProject.Main;

public class WelcomeScreen extends BaseScreen {

    public WelcomeScreen(Main game) {
        super(game);
    }

    @Override
    public void render(float delta) {
        // 1. Clear screen
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        // 2. Input handling (Controller)
        if (Gdx.input.justTouched()) {
            // Switch to GameScreen (We will build this next)
            // game.setScreen(new GameScreen(game));
        }
    }

    @Override public void resize(int width, int height) {}
}
