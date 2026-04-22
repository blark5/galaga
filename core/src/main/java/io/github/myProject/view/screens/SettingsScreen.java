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

public class SettingsScreen extends BaseScreen {
    private final Stage stage;

    public SettingsScreen(Main game) {
        super(game, new com.badlogic.gdx.utils.viewport.FitViewport(
                io.github.myProject.util.GameConfig.WORLD_WIDTH,
                io.github.myProject.util.GameConfig.WORLD_HEIGHT
        ));
        stage = new Stage(viewport);

        Skin skin = new Skin(Gdx.files.internal("ui/uiskin.json"));

        Table table = new Table();
        table.setFillParent(true);
        stage.addActor(table);

        String sfxText = io.github.myProject.util.GameConfig.SFX_ENABLED ? "SFX: ON" : "SFX: OFF";
        TextButton sfxBtn = new TextButton(sfxText, skin);
        
        TextButton backBtn = new TextButton("Back to Menu", skin);

        sfxBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                io.github.myProject.util.GameConfig.SFX_ENABLED = !io.github.myProject.util.GameConfig.SFX_ENABLED;
                sfxBtn.setText(io.github.myProject.util.GameConfig.SFX_ENABLED ? "SFX: ON" : "SFX: OFF");
            }
        });

        table.add(sfxBtn).fillX().pad(10).row();
        table.add(backBtn).fillX().pad(10);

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
