package io.github.myProject.view.renderers;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Disposable;
import io.github.myProject.util.events.GameObserver;
import io.github.myProject.util.events.GamePublisher;
import io.github.myProject.controller.managers.LevelManager;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;

public class LevelTransitionRenderer implements GameObserver, Disposable {
    private final BitmapFont font;
    private final Skin skin;
    private final SpriteBatch uiBatch;
    
    private boolean isTransitioning = false;
    private int nextLevel = 1;

    public LevelTransitionRenderer() {
        this.skin = new Skin(com.badlogic.gdx.Gdx.files.internal("ui/uiskin.json"));
        this.font = this.skin.getFont("default");
        this.font.getRegion().getTexture().setFilter(com.badlogic.gdx.graphics.Texture.TextureFilter.Nearest, com.badlogic.gdx.graphics.Texture.TextureFilter.Nearest);
        this.font.setUseIntegerPositions(true); // Crisp pixel rendering
        this.font.setColor(Color.ORANGE);
        this.font.getData().setScale(3.0f); // Large POPUP text
        this.uiBatch = new SpriteBatch();
    }

    @Override
    public void update(GamePublisher publisher, String event) {
        if ("LEVEL_COMPLETED".equals(event)) {
            isTransitioning = true;
            if (publisher instanceof LevelManager) {
                // By the time LEVEL_COMPLETED triggers, LevelManager already advanced the internal index
                nextLevel = ((LevelManager) publisher).getCurrentLevel(); 
            }
        } else if ("WAVE_SPAWNED".equals(event)) {
            // Once the spawning completes and the timer finishes, hide the popup!
            isTransitioning = false;
        }
    }

    public void render() {
        if (isTransitioning) {
            uiBatch.begin();
            String text = "LEVEL COMPLETED!\nPREPARE FOR LEVEL " + nextLevel;
            
            float screenWidth = com.badlogic.gdx.Gdx.graphics.getWidth();
            float screenHeight = com.badlogic.gdx.Gdx.graphics.getHeight();
            
            // perfectly center the text utilizing LibGDX GlyphLayout native wrapping
            GlyphLayout layout = new GlyphLayout(font, text, Color.ORANGE, screenWidth, Align.center, false);
            
            font.draw(uiBatch, layout, 0, (screenHeight / 2f) + (layout.height / 2f) + 50f);
            
            uiBatch.end();
        }
    }

    @Override
    public void dispose() {
        skin.dispose();
        uiBatch.dispose();
    }
}
