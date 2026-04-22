package io.github.myProject.view.renderers;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Disposable;
import io.github.myProject.util.GameConfig;
import io.github.myProject.util.events.GameObserver;
import io.github.myProject.controller.managers.GameController;
import io.github.myProject.util.events.GamePublisher;

import com.badlogic.gdx.scenes.scene2d.ui.Skin;

public class LivesRenderer implements GameObserver, Disposable {
    private final SpriteBatch uiBatch;
    private final TextureManager textures;
    private final Skin skin;
    private final BitmapFont font;
    private int visibleLives;

    public LivesRenderer() {
        this.skin = new Skin(com.badlogic.gdx.Gdx.files.internal("ui/uiskin.json"));
        this.font = this.skin.getFont("default");
        
        // Remove anti-aliasing blur to ensure maximum crispness and pixel density
        this.font.getRegion().getTexture().setFilter(com.badlogic.gdx.graphics.Texture.TextureFilter.Nearest, com.badlogic.gdx.graphics.Texture.TextureFilter.Nearest);
        this.font.setUseIntegerPositions(true);
        
        this.font.setColor(Color.CYAN);
        this.font.getData().setScale(2.0f); // Exactly 2.0 to prevent subpixel smearing
        
        this.uiBatch = new SpriteBatch();
        this.textures = new TextureManager(); 
        this.visibleLives = 2; // Default fallback starting lives
    }

    @Override
    public void update(GamePublisher publisher, String event) {
        if ("LIVES_CHANGED".equals(event)) {
            if (publisher instanceof GameController) {
                GameController gc = (GameController) publisher;
                this.visibleLives = gc.getLives();
            }
        }
    }

    public void render() {
        uiBatch.begin();
        TextureRegion playerIcon = textures.playerIdle.getKeyFrame(0f);
        
        float x = com.badlogic.gdx.Gdx.graphics.getWidth() - 20 - GameConfig.PLAYER_WIDTH;
        float y = com.badlogic.gdx.Gdx.graphics.getHeight() - 20 - GameConfig.PLAYER_HEIGHT;
        float padding = 10f;
        
        // Draw the remaining lives as ships from right to left
        for (int i = 0; i < visibleLives; i++) {
            uiBatch.draw(playerIcon, x - (i * (GameConfig.PLAYER_WIDTH + padding)), y, GameConfig.PLAYER_WIDTH, GameConfig.PLAYER_HEIGHT);
        }
        
        uiBatch.end();
    }

    @Override
    public void dispose() {
        uiBatch.dispose();
        textures.dispose();
        skin.dispose();
    }
}
