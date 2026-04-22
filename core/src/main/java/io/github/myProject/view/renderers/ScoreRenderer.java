package io.github.myProject.view.renderers;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.Disposable;
import io.github.myProject.util.GameConfig;
import io.github.myProject.util.events.GameObserver;
import io.github.myProject.model.managers.ScoreManager;

import com.badlogic.gdx.scenes.scene2d.ui.Skin;

public class ScoreRenderer implements GameObserver, Disposable {
    private final BitmapFont font;
    private final Skin skin;
    private final SpriteBatch uiBatch;
    private String scoreText;

    public ScoreRenderer() {
        this.skin = new Skin(com.badlogic.gdx.Gdx.files.internal("ui/uiskin.json"));
        this.font = this.skin.getFont("default");
        
        // Remove anti-aliasing blur to ensure maximum crispness and pixel density
        this.font.getRegion().getTexture().setFilter(com.badlogic.gdx.graphics.Texture.TextureFilter.Nearest, com.badlogic.gdx.graphics.Texture.TextureFilter.Nearest);
        this.font.setUseIntegerPositions(true); // Must be true for high-density crisp pixel art
        
        this.font.setColor(Color.WHITE);
        
        // Lock scale to exactly 2.0x (integer bounds) to eliminate subpixel smearing
        this.font.getData().setScale(2.0f);
        
        this.uiBatch = new SpriteBatch();
        
        updateScoreText(0);
    }

    private void updateScoreText(int score) {
        this.scoreText = "SCORE: " + score;
    }

    @Override
    public void update(io.github.myProject.util.events.GamePublisher publisher, String event) {
        if ("SCORE_CHANGED".equals(event)) {
            // The subscriber fetches data directly from the publisher (if needed it can cast)
            if (publisher instanceof ScoreManager) {
                ScoreManager sm = (ScoreManager) publisher;
                updateScoreText(sm.getCurrentScore());
            }
        }
    }

    public void render() {
        uiBatch.begin();
        // Render at top left of window. 
        // Note: SpriteBatch default coordinate system is Y-up, starting from bottom-left
        // Let's draw it near the top of the window
        // Assuming default window height is 600 or 800, we can use Gdx.graphics.getHeight()
        float x = 20;
        float y = com.badlogic.gdx.Gdx.graphics.getHeight() - 20;
        font.draw(uiBatch, scoreText, x, y);
        uiBatch.end();
    }

    @Override
    public void dispose() {
        skin.dispose();
        uiBatch.dispose();
    }
}
