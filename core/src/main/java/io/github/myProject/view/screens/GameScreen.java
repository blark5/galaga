package io.github.myProject.view.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.utils.viewport.FitViewport;
import io.github.myProject.Main;
import io.github.myProject.controller.managers.GameController;
import io.github.myProject.util.GameConfig;
import io.github.myProject.view.renderers.WorldRenderer;

/**
 * The MVC View wrapper for the core logic playing field.
 */
public class GameScreen extends BaseScreen {
    private final GameController gameController;
    private final WorldRenderer worldRenderer;

    public GameScreen(Main game) {
        super(game, new FitViewport(GameConfig.WORLD_WIDTH, GameConfig.WORLD_HEIGHT));
        
        this.gameController = new GameController("levels.txt");

        this.worldRenderer = new WorldRenderer(gameController, viewport);
    }

    @Override
    public void render(float delta) {
        // 1. Clear Screen
        Gdx.gl.glClearColor(0.05f, 0.05f, 0.1f, 1); // Dark space blue
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        
        // 2. Execute ONE absolute master loop logic step
        gameController.update(delta);

        // 3. Draw the resulting logic onto the screen
        worldRenderer.render(delta);
    }

    @Override
    public void dispose() {
        worldRenderer.dispose();
    }
}
