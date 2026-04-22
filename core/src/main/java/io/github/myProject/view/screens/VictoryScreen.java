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

import java.util.Map;

public class VictoryScreen extends BaseScreen {
    private final Stage stage;

    public VictoryScreen(Main game, int finalScore, Map<String, Integer> sessionKills) {
        super(game, new com.badlogic.gdx.utils.viewport.FitViewport(
                io.github.myProject.util.GameConfig.WORLD_WIDTH,
                io.github.myProject.util.GameConfig.WORLD_HEIGHT
        ));
        stage = new Stage(viewport);

        Skin skin = new Skin(Gdx.files.internal("ui/uiskin.json"));

        Table table = new Table();
        table.setFillParent(true);
        stage.addActor(table);

        Label victoryLabel = new Label("MISSION ACCOMPLISHED", skin);
        victoryLabel.setFontScale(2.5f);
        victoryLabel.setColor(0.5f, 1.0f, 0.5f, 1.0f); // Triumphant green
        table.add(victoryLabel).pad(20).row();
        
        Label scoreLabel = new Label("Final Score: " + finalScore, skin);
        scoreLabel.setFontScale(1.5f);
        table.add(scoreLabel).padBottom(20).row();

        Label statsTitle = new Label("--- Enemies Destroyed ---", skin);
        table.add(statsTitle).padBottom(10).row();

        if (sessionKills.isEmpty()) {
            table.add(new Label("None", skin)).padBottom(5).row();
        } else {
            for (Map.Entry<String, Integer> entry : sessionKills.entrySet()) {
                table.add(new Label(entry.getKey() + ": " + entry.getValue(), skin)).padBottom(5).row();
            }
        }
        
        // Add dynamic spacing
        table.add().height(40).row();

        TextButton playAgainBtn = new TextButton("Play Again", skin);
        table.add(playAgainBtn).fillX().pad(10).row();

        TextButton menuBtn = new TextButton("Main Menu", skin);
        table.add(menuBtn).fillX().pad(10);

        playAgainBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(new GameScreen(game));
            }
        });
        
        menuBtn.addListener(new ClickListener() {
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
        Gdx.gl.glClearColor(0.05f, 0.15f, 0.05f, 1); // Dark green heroic tint for victory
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
