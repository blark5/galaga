package io.github.myProject.screens;

import com.badlogic.gdx.Screen;
import io.github.myProject.Main;

public abstract class BaseScreen implements Screen {
    protected final Main game;

    public BaseScreen(Main game) {
        this.game = game;
    }

    @Override public void show() {}
    @Override public void hide() {}
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void dispose() {}
}
