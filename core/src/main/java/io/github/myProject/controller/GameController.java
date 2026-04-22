package io.github.myProject.controller;

import io.github.myProject.controller.input.InputInvoker;
import io.github.myProject.model.factory.EffectCreator;
import io.github.myProject.model.entities.PlayerShip;
import io.github.myProject.model.managers.ScoreManager;
import io.github.myProject.model.HighscoreDataHolder;
import io.github.myProject.util.Faction;
import io.github.myProject.util.events.GamePublisher;
import io.github.myProject.util.events.GameObserver;
import java.util.List;
import java.util.ArrayList;
import io.github.myProject.model.managers.EntityManager;
import io.github.myProject.model.level.FormationManager;
import io.github.myProject.model.physics.CollisionManager;
import io.github.myProject.model.level.LevelManager;
import io.github.myProject.model.ai.EnemyAIController;
import io.github.myProject.util.events.SubscriptionHandler;
/**
 * Master Controller of the application.
 * Responsibility:
 * 1. Orchestrates the initialization and update sequence of all sub-managers.
 * 2. Manages the player's lifecycle (lives, respawn timers).
 * 3. Bridges communication between game events (Level progression) and UI state.
 */
public class GameController implements GamePublisher, GameObserver {
    
    private final EntityManager entityManager;
    private final FormationManager formationManager;
    private final CollisionManager collisionManager;
    private final LevelManager levelManager;
    private final EffectCreator effectCreator;
    private final EnemyAIController enemyAIController;
    
    private final ScoreManager scoreManager;
    private final HighscoreDataHolder highscoreDataHolder;
    
    private InputInvoker inputInvoker;
    private PlayerShip player;
    
    private int lives = 2;
    private float respawnTimer = 0f;
    private boolean isGameOver = false;
    private boolean isVictory = false;

    /**
     * Bootstraps the entire game world and its governing logic.
     * @param levelFilePath Path to the txt definition of waves.
     * @param globalStats Statistics holder for long-term tracking.
     */
    public GameController(String levelFilePath, HighscoreDataHolder globalStats) {
        this.scoreManager = new ScoreManager();
        this.highscoreDataHolder = globalStats;
        this.scoreManager.addObserver(this.highscoreDataHolder);
        
        this.collisionManager = new CollisionManager();
        this.formationManager = new FormationManager();
        this.effectCreator = new EffectCreator(this.collisionManager);
        this.entityManager = new EntityManager(this.formationManager, this.scoreManager, this.effectCreator);
        
        this.enemyAIController = new EnemyAIController(this.entityManager, this.formationManager, this.effectCreator);
        
        this.levelManager = new LevelManager(this.entityManager, this.formationManager, levelFilePath, this.collisionManager);
        this.levelManager.addObserver(this.enemyAIController);
        this.levelManager.addObserver(this);
        
        this.enemyAIController.setLevelManager(this.levelManager);
        
        this.player = new PlayerShip(300, 50, Faction.PLAYER);
        this.player.setMediator(this.collisionManager);
        
        this.inputInvoker = new InputInvoker(this.player, this.effectCreator, this.entityManager, this);
        
        this.entityManager.addEntity(this.player);
    }

    /**
     * Maintains the game heartbeat.
     * Executes the manager update chain in a strictly defined order:
     * Input -> Level -> Formation -> AI -> Entities -> Physics.
     * @param delta Seconds elapsed since last frame.
     */
    public void update(float delta) {
        if (!player.isAlive() || player.isInState("CAPTURED")) {
            respawnTimer += delta;
            if (respawnTimer >= 5.0f && !isGameOver) {
                if (lives > 0) {
                    lives--;
                    this.player = new PlayerShip(300, 50, Faction.PLAYER);
                    this.player.setMediator(this.collisionManager);
                    this.inputInvoker = new InputInvoker(this.player, this.effectCreator, this.entityManager, this);
                    this.entityManager.addEntity(this.player);
                    respawnTimer = 0f;
                    notifyObservers("LIVES_CHANGED");
                } else if (!isGameOver) {
                    isGameOver = true;
                    notifyObservers("GAME_OVER");
                }
            }
        } else {
            // 1. Process Keyboard Input
            inputInvoker.handleInput(delta);
        }
        
        // 2. Progress the Level (Spawn waves, check if waves are dead)
        levelManager.update(delta);
        
        // 3. Move the Enemy Formation Anchor
        formationManager.update(delta);
        
        // 4. Run AI
        enemyAIController.update(delta);
        
        // 5. Core logic for all entities and effects
        entityManager.update(delta);
        
        // 6. Detect and resolve Hits/Collisions
        collisionManager.resolve(entityManager.getEntityRegistry(), entityManager.getEffectRegistry());
    }

    private final SubscriptionHandler subscriptions = new SubscriptionHandler(this);
    
    @Override
    public void addObserver(GameObserver observer) { subscriptions.addObserver(observer); }
    @Override
    public void removeObserver(GameObserver observer) { subscriptions.removeObserver(observer); }
    @Override
    public void notifyObservers(String event) { subscriptions.notifyObservers(event); }

    /**
     * Responds to sub-system triggers.
     * Processes victory conditions and re-publishes level events to UI observers.
     */
    @Override
    public void update(GamePublisher publisher, String event) {
        if ("VICTORY".equals(event) && !isVictory) {
            isVictory = true;
            notifyObservers("VICTORY");
        } else if ("LEVEL_COMPLETED".equals(event) || "WAVE_SPAWNED".equals(event)) {
            notifyObservers(event);
        }
    }

    public int getLives() { return lives; }
    public ScoreManager getScoreManager() { return scoreManager; }
    public HighscoreDataHolder getHighscoreDataHolder() { return highscoreDataHolder; }
    public EntityManager getEntityManager() { return entityManager; }
    public CollisionManager getCollisionManager() { return collisionManager; }
    public LevelManager getLevelManager() { return levelManager; }
    public PlayerShip getPlayer() { return player; }
    
    /**
     * Signals that the user intends to exit the game session.
     */
    public void requestExit() { notifyObservers("EXIT_REQUESTED"); }
}
