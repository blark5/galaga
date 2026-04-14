package io.github.myProject.view.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import io.github.myProject.Main;
import io.github.myProject.model.HighscoreDataHolder;

import java.util.Map;

public class StatsScreen extends BaseScreen {
    private final Stage stage;

    public StatsScreen(Main game) {
        super(game, new com.badlogic.gdx.utils.viewport.FitViewport(
                io.github.myProject.util.GameConfig.WORLD_WIDTH,
                io.github.myProject.util.GameConfig.WORLD_HEIGHT
        ));
        stage = new Stage(viewport);

        Skin skin = new Skin(Gdx.files.internal("ui/uiskin.json"));

        Table table = new Table();
        table.setFillParent(true);
        stage.addActor(table);

        HighscoreDataHolder stats = game.getHighscoreDataHolder();

        Label titleLabel = new Label("--- GLOBAL STATS ---", skin);
        Label highScoreLabel = new Label("Highest Score: " + stats.getHighestScore(), skin);
        
        table.add(titleLabel).padBottom(20).colspan(2);
        table.row();
        table.add(highScoreLabel).padBottom(20).colspan(2);
        table.row();

        // Total Kills Section
        table.add(new Label("--- Total Kills ---", skin)).colspan(2).padBottom(10);
        table.row();
        for (Map.Entry<String, Integer> entry : stats.getTotalKills().entrySet()) {
            table.add(new Label(entry.getKey() + ": ", skin)).right();
            table.add(new Label(String.valueOf(entry.getValue()), skin)).left().padLeft(10);
            table.row();
        }

        // Record Kills in 1 Game Section
        table.add(new Label("--- Record Kills (Single Game) ---", skin)).colspan(2).padTop(20).padBottom(10);
        table.row();
        for (Map.Entry<String, Integer> entry : stats.getRecordSessionKills().entrySet()) {
            table.add(new Label(entry.getKey() + ": ", skin)).right();
            table.add(new Label(String.valueOf(entry.getValue()), skin)).left().padLeft(10);
            table.row();
        }

        TextButton backBtn = new TextButton("Back to Menu", skin);
        table.add(backBtn).colspan(2).fillX().padTop(30).pad(10);

        backBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(new WelcomeScreen(game));
            }
        });
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(stage);
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0.1f, 0.1f, 0.2f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        stage.act(delta);
        stage.draw();
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    @Override
    public void hide() {
        Gdx.input.setInputProcessor(null);
    }

    @Override
    public void dispose() {
        stage.dispose();
    }
}
