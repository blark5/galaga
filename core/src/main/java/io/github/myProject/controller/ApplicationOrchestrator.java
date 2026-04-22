package io.github.myProject.controller;

import com.badlogic.gdx.Gdx;
import io.github.myProject.Main;
import io.github.myProject.util.events.GameObserver;
import io.github.myProject.util.events.GamePublisher;
import io.github.myProject.view.screens.GameOverScreen;
import io.github.myProject.view.screens.GameScreen;
import io.github.myProject.view.screens.VictoryScreen;
import io.github.myProject.view.screens.WelcomeScreen;

/**
 * High-level overseer that coordinates screen transitions.
 * Listens for terminal events (Victory, Game Over, Exit) from the 
 * {@link GameController} and uses {@code Gdx.app.postRunnable} to 
 * switch the application's active Screen on the main thread.
 */
public class ApplicationOrchestrator implements GameObserver {
    private final Main game;
    private GameController gameController;

    /**
     * Initializes the orchestrator with the main game instance.
     * @param game The root application class.
     */
    public ApplicationOrchestrator(Main game) {
        this.game = game;
    }

    /**
     * Injects the active game controller and registers this orchestrator as an observer.
     * @param gameController The current game logic facade.
     */
    public void setGameController(GameController gameController) {
        this.gameController = gameController;
        this.gameController.addObserver(this);
    }

    /**
     * Initializes a new game session and transitions to the game screen.
     */
    public void startGame() {
        GameController controller = new GameController("levels.txt", game.getHighscoreDataHolder());
        setGameController(controller);
        Gdx.app.postRunnable(() -> game.setScreen(new GameScreen(game, controller)));
    }

    /**
     * Receives event signals from the game world and triggers UI transitions.
     */
    @Override
    public void update(GamePublisher publisher, String event) {
        if ("EXIT_REQUESTED".equals(event)) {
            Gdx.app.postRunnable(() -> game.setScreen(new WelcomeScreen(game)));
        } else if ("GAME_OVER".equals(event) && gameController != null) {
            final int score = gameController.getScoreManager().getCurrentScore();
            final java.util.Map<String, Integer> kills = gameController.getScoreManager().getCurrentSessionKills();
            Gdx.app.postRunnable(() -> game.setScreen(new GameOverScreen(game, score, kills)));
        } else if ("VICTORY".equals(event) && gameController != null) {
            final int score = gameController.getScoreManager().getCurrentScore();
            final java.util.Map<String, Integer> kills = gameController.getScoreManager().getCurrentSessionKills();
            Gdx.app.postRunnable(() -> game.setScreen(new VictoryScreen(game, score, kills)));
        }
    }
}
