package io.github.myProject.view.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.utils.viewport.FitViewport;
import io.github.myProject.Main;
import io.github.myProject.controller.managers.GameController;
import io.github.myProject.util.GameConfig;
import io.github.myProject.view.renderers.WorldRenderer;
import io.github.myProject.view.renderers.ScoreRenderer;
import io.github.myProject.view.renderers.LivesRenderer;
import io.github.myProject.view.renderers.SoundRenderer;
import io.github.myProject.view.renderers.LevelTransitionRenderer;

import io.github.myProject.util.events.GameObserver;
import io.github.myProject.util.events.GamePublisher;

/**
 * The MVC View wrapper for the core logic playing field.
 */
public class GameScreen extends BaseScreen implements GameObserver {
    private final GameController gameController;
    private final WorldRenderer worldRenderer;
    private final ScoreRenderer scoreRenderer;
    private final LivesRenderer livesRenderer;
    private final SoundRenderer soundRenderer;
    private final LevelTransitionRenderer levelTransitionRenderer;

    public GameScreen(Main game) {
        super(game, new FitViewport(GameConfig.WORLD_WIDTH, GameConfig.WORLD_HEIGHT));
        
        this.gameController = new GameController("levels.txt", game.getHighscoreDataHolder());
        
        // Let the Screen natively listen to the Controller's terminal events
        this.gameController.addObserver(this);

        this.worldRenderer = new WorldRenderer(gameController, viewport);
        
        this.scoreRenderer = new ScoreRenderer();
        gameController.getScoreManager().addObserver(this.scoreRenderer);
        
        this.livesRenderer = new LivesRenderer();
        gameController.addObserver(this.livesRenderer);
        
        this.soundRenderer = new SoundRenderer();
        gameController.getEntityManager().addObserver(this.soundRenderer);
        gameController.getCollisionManager().addObserver(this.soundRenderer);
        
        this.levelTransitionRenderer = new LevelTransitionRenderer();
        gameController.getLevelManager().addObserver(this.levelTransitionRenderer);
        
        gameController.getScoreManager().notifyObservers("SCORE_CHANGED");
        gameController.notifyObservers("LIVES_CHANGED");
    }

    @Override
    public void update(GamePublisher publisher, String event) {
        // Enqueue screen transitions on the native application thread to ensure 100% thread safety 
        // decoupled from the physical delta loops!
        if ("EXIT_REQUESTED".equals(event)) {
            Gdx.app.postRunnable(() -> game.setScreen(new WelcomeScreen(game)));
        } else if ("GAME_OVER".equals(event)) {
            Gdx.app.postRunnable(() -> game.setScreen(new GameOverScreen(
                game, 
                gameController.getScoreManager().getCurrentScore(), 
                gameController.getScoreManager().getCurrentSessionKills()
            )));
        } else if ("VICTORY".equals(event)) {
            Gdx.app.postRunnable(() -> game.setScreen(new VictoryScreen(
                game,
                gameController.getScoreManager().getCurrentScore(),
                gameController.getScoreManager().getCurrentSessionKills()
            )));
        }
    }

    @Override
    public void render(float delta) {
        // 1. Clear Screen
        Gdx.gl.glClearColor(0.05f, 0.05f, 0.1f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        
        // 2. Execute ONE absolute master loop logic step
        gameController.update(delta);
        
        // 3. Draw the resulting logic onto the screen
        worldRenderer.render(delta);
        
        // 4. Draw UI
        scoreRenderer.render();
        livesRenderer.render();
        
        // 5. Draw overlay UI (Level Transitions)
        levelTransitionRenderer.render();
    }

    @Override
    public void dispose() {
        worldRenderer.dispose();
        scoreRenderer.dispose();
        livesRenderer.dispose();
        soundRenderer.dispose();
        levelTransitionRenderer.dispose();
    }
}
