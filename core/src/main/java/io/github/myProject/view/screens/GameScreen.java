package io.github.myProject.view.screens;


import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.viewport.FitViewport;
import io.github.myProject.Main;
import io.github.myProject.controller.managers.EntityManager;
import io.github.myProject.util.GameConfig;

public class GameScreen extends BaseScreen {
    private final SpriteBatch batch;
    private final EntityManager entityManager;
    public GameScreen(Main game) {
        super(game, new FitViewport(GameConfig.WORLD_WIDTH, GameConfig.WORLD_HEIGHT));
        this.batch = new SpriteBatch();
        this.entityManager = new EntityManager();

    }
    @Override
    public void render(float delta) {
        //Clear screen
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        //Update
        entityManager.update(delta);

        batch.setProjectionMatrix(viewport.getCamera().combined);
        //draw
        batch.begin();
        entityManager.render(batch);
        batch.end();
    }

    @Override
    public void dispose() {
        batch.dispose();
    }
}
