package io.github.myProject.view.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import io.github.myProject.Main;
import io.github.myProject.view.renderers.StarfieldBackground;

public class WelcomeScreen extends BaseScreen {
    private final Stage stage;
    private final StarfieldBackground starfield;

    public WelcomeScreen(Main game) {
        super(game, new com.badlogic.gdx.utils.viewport.FitViewport(io.github.myProject.util.GameConfig.WORLD_WIDTH, io.github.myProject.util.GameConfig.WORLD_HEIGHT));
        stage = new Stage(viewport);
        
        starfield = new StarfieldBackground(viewport, 120);

        Skin skin = new Skin(Gdx.files.internal("ui/uiskin.json"));

        Table table = new Table();
        table.setFillParent(true);
        stage.addActor(table);

        TextButton startBtn = new TextButton("Start Game", skin);
        TextButton statsBtn = new TextButton("Stats", skin);
        TextButton settingsBtn = new TextButton("Settings", skin);
        TextButton exitBtn = new TextButton("Exit", skin);

        table.add(startBtn).fillX().pad(10);
        table.row();
        table.add(statsBtn).fillX().pad(10);
        table.row();
        table.add(settingsBtn).fillX().pad(10);
        table.row();
        table.add(exitBtn).fillX().pad(10);

        startBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(new GameScreen(game));
            }
        });

        statsBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(new StatsScreen(game));
            }
        });

        settingsBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(new SettingsScreen(game));
            }
        });

        exitBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                Gdx.app.exit();
            }
        });
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(stage);
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0.02f, 0.02f, 0.05f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        starfield.render(delta);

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
        starfield.dispose();
    }
}
