// io/github/myProject/controller/managers/GameController.java
package io.github.myProject.controller.managers;

import io.github.myProject.controller.input.InputInvoker;
import io.github.myProject.controller.managers.factory.EffectCreator;
import io.github.myProject.model.entities.PlayerShip;
import io.github.myProject.model.ScoreManager;
import io.github.myProject.model.HighscoreDataHolder;
import io.github.myProject.util.Faction;

/**
 * The Master Controller (Facade) that orchestrates all managers.
 */
public class GameController {
    
    private final EntityManager entityManager;
    private final FormationManager formationManager;
    private final CollisionManager collisionManager;
    private final LevelManager levelManager;
    private final EffectCreator effectCreator;
    private final EnemyAIController enemyAIController; // Governs dynamic swarm tactics
    
    private final ScoreManager scoreManager;
    private final HighscoreDataHolder highscoreDataHolder;
    
    private InputInvoker inputInvoker;
    private PlayerShip player;
    
    private int lives = 3;
    private float respawnTimer = 0f;

    public GameController(String levelFilePath, HighscoreDataHolder globalStats) {
        this.scoreManager = new ScoreManager();
        this.highscoreDataHolder = globalStats;
        this.scoreManager.addObserver(this.highscoreDataHolder);
        
        this.formationManager = new FormationManager();
        this.effectCreator = new EffectCreator();
        this.entityManager = new EntityManager(this.formationManager, this.scoreManager, this.effectCreator);
        
        this.enemyAIController = new EnemyAIController(this.entityManager, this.formationManager, this.effectCreator);
        
        this.levelManager = new LevelManager(this.entityManager, this.formationManager, levelFilePath);
        this.collisionManager = new CollisionManager();
        
        this.player = new PlayerShip(300, 50, Faction.PLAYER);
        
        this.inputInvoker = new InputInvoker(this.player, this.effectCreator, this.entityManager);
        
        this.entityManager.addEntity(this.player);
    }

    public void update(float delta) {
        if (!player.isAlive() || player.getState() == PlayerShip.State.CAPTURED) {
            respawnTimer += delta;
            if (respawnTimer >= 2.0f && lives > 0) {
                lives--;
                this.player = new PlayerShip(300, 50, Faction.PLAYER);
                this.inputInvoker = new InputInvoker(this.player, this.effectCreator, this.entityManager);
                this.entityManager.addEntity(this.player);
                respawnTimer = 0f;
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

    public int getLives() {
        return lives;
    }

    public ScoreManager getScoreManager() {
        return scoreManager;
    }

    public HighscoreDataHolder getHighscoreDataHolder() {
        return highscoreDataHolder;
    }

    public EntityManager getEntityManager() {
        return entityManager;
    }

    public PlayerShip getPlayer() {
        return player;
    }
}
