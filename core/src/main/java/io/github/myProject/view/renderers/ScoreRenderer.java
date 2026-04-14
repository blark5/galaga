package io.github.myProject.view.renderers;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.Disposable;
import io.github.myProject.util.GameConfig;
import io.github.myProject.util.events.GameObserver;
import io.github.myProject.model.ScoreManager;

public class ScoreRenderer implements GameObserver, Disposable {
    private final BitmapFont font;
    private final SpriteBatch uiBatch;
    private final ScoreManager scoreManager;
    private String scoreText;

    public ScoreRenderer(ScoreManager scoreManager) {
        this.scoreManager = scoreManager;
        this.font = new BitmapFont(); // use libGDX default font
        this.font.setColor(Color.WHITE);
        
        // Scale the font up slightly so it's readable
        this.font.getData().setScale(1.5f);
        
        this.uiBatch = new SpriteBatch();
        
        updateScoreText();
        this.scoreManager.addObserver(this);
    }

    private void updateScoreText() {
        this.scoreText = "SCORE: " + this.scoreManager.getCurrentScore();
    }

    @Override
    public void update(io.github.myProject.util.events.GamePublisher publisher, String event) {
        if ("SCORE_CHANGED".equals(event)) {
            // The subscriber fetches data directly from the publisher (if needed it can cast)
            if (publisher instanceof ScoreManager) {
                ScoreManager sm = (ScoreManager) publisher;
                this.scoreText = "SCORE: " + sm.getCurrentScore();
            } else {
                updateScoreText(); // Fallback to our existing reference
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
        font.dispose();
        uiBatch.dispose();
    }
}
