package io.github.myProject.view.screens;

import com.badlogic.gdx.Screen;
import com.badlogic.gdx.utils.viewport.Viewport;
import io.github.myProject.Main;

public abstract class BaseScreen implements Screen {
    protected final Main game;
    protected Viewport viewport;
    public BaseScreen(Main game, Viewport viewport) {
        this.game = game;
        this.viewport = viewport;
    }
    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    @Override public void show() {}
    @Override public void hide() {}
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void dispose() {}
}
