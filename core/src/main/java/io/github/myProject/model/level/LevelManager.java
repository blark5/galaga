package io.github.myProject.model.level;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.utils.Queue;
import io.github.myProject.model.factory.EnemyCreator;
import io.github.myProject.model.factory.EntityCreator;
import io.github.myProject.util.exceptions.LevelLoadException;
import io.github.myProject.model.level.Wave;
import io.github.myProject.model.entities.EnemyShip;
import io.github.myProject.model.level.FormationTile;
import io.github.myProject.model.movement.FormationStrategy;

import io.github.myProject.util.events.GamePublisher;
import io.github.myProject.util.events.GameObserver;
import io.github.myProject.util.events.SubscriptionHandler;
import io.github.myProject.model.managers.EntityManager;
import io.github.myProject.model.physics.CollisionMediator;
import java.util.*;

/**
 * Manages the high-level progression of the game, including loading levels from 
 * external configuration files, spawning waves of enemies, and tracking completion.
 * Utilizes the Publisher/Observer pattern to notify the game of state changes 
 * (e.g., WAVE_SPAWNED, LEVEL_COMPLETED, VICTORY).
 */
public class LevelManager implements GamePublisher {
    private final List<Queue<Wave>> levels = new ArrayList<>();
    private int currentLevelIndex = 0;
    
    private final EntityManager entityManager;
    private final FormationManager formationManager;
    private final EntityCreator enemyFactory;
    
    private final com.badlogic.gdx.utils.Array<EnemyShip> activeEnemies = new com.badlogic.gdx.utils.Array<>(false, 50);

    private boolean isWaiting = false;
    private float delayTimer = 0;
    private static final float WAVE_DELAY = 2.0f;
    
    private final SubscriptionHandler subscriptions = new SubscriptionHandler(this);

    /**
     * Initializes the manager with core dependencies and loads level data.
     * @param em The EntityManager for entity lifecycle management.
     * @param fm The FormationManager for coordinate registration.
     * @param filePath Path to the level configuration asset.
     * @param mediator The CollisionMediator to inject into spawned enemies.
     */
    public LevelManager(EntityManager em, FormationManager fm, String filePath, CollisionMediator mediator) {
        this.entityManager = em;
        this.formationManager = fm;
        this.enemyFactory = new EnemyCreator(mediator);
        loadLevels(filePath);
    }
    
    @Override
    public void addObserver(GameObserver observer) { subscriptions.addObserver(observer); }
    @Override
    public void removeObserver(GameObserver observer) { subscriptions.removeObserver(observer); }
    @Override
    public void notifyObservers(String event) { subscriptions.notifyObservers(event); }

    public int getCurrentLevel() { return currentLevelIndex + 1; }

    /**
     * Parses the level configuration file.
     * Expected format:
     * LEVEL:
     * EnemyType,Count;EnemyType2,Count2
     *
     * @param path Internal path to the levels file.
     * @throws LevelLoadException if the file is missing or contains syntax errors.
     */
    private void loadLevels(String path) {
        FileHandle file = Gdx.files.internal(path);
        if (!file.exists()) throw new LevelLoadException("Level file missing: " + path);

        String[] lines = file.readString().split("\\r?\\n");
        Queue<Wave> currentQueue = null;
        for (String line : lines) {
            if (line.trim().isEmpty() || line.startsWith("#")) continue;
            try {
                if (line.startsWith("LEVEL:")) {
                    currentQueue = new Queue<>();
                    levels.add(currentQueue);
                    continue;
                }
                if (currentQueue == null) {
                    currentQueue = new Queue<>();
                    levels.add(currentQueue);
                }
                String[] parts = line.split(":");
                Map<String, Integer> counts = new HashMap<>();
                for (String entry : parts[1].split(";")) {
                    String[] e = entry.trim().split(",");
                    counts.put(e[0].trim(), Integer.parseInt(e[1].trim()));
                }
                currentQueue.addLast(new Wave(currentQueue.size + 1, counts));
            } catch (Exception e) {
                throw new LevelLoadException("Malformed level config: " + line, e);
            }
        }
    }

    /**
     * Executes the logic loop for level progression.
     * Monitors active enemy counts to trigger wave transitions or victory scenarios.
     * @param delta Seconds elapsed.
     */
    public void update(float delta) {
        if (currentLevelIndex >= levels.size()) return;

        Queue<Wave> currentQueue = levels.get(currentLevelIndex);
        
        entityManager.getEntitiesByType(EnemyShip.class, activeEnemies);
        boolean waveCleared = activeEnemies.size == 0;

        if (waveCleared && !isWaiting) {
            if (currentQueue.size > 0) {
                isWaiting = true;
                delayTimer = WAVE_DELAY;
            } else {
                currentLevelIndex++;
                if (currentLevelIndex >= levels.size()) {
                    notifyObservers("VICTORY");
                } else {
                    notifyObservers("LEVEL_COMPLETED");
                    isWaiting = true;
                    delayTimer = WAVE_DELAY * 2; // longer pause between levels
                }
            }
        }

        if (isWaiting && currentLevelIndex < levels.size()) {
            delayTimer -= delta;
            if (delayTimer <= 0) {
                spawnWave(levels.get(currentLevelIndex).removeFirst());
                isWaiting = false;
            }
        }
    }

    /**
     * Spawns a configured wave by requesting appropriate tiles and 
     * instantiating enemy vessels via the enemy factory.
     * @param wave The Wave data object containing enemy types and counts.
     */
    private void spawnWave(Wave wave) {
        formationManager.resetCascade();
        for (Map.Entry<String, Integer> entry : wave.enemyCounts().entrySet()) {
            for (int i = 0; i < entry.getValue(); i++) {
                FormationTile tile = formationManager.getAvailableTile(entry.getKey());
                if (tile != null) {
                    EnemyShip enemy = (EnemyShip) enemyFactory.create(entry.getKey(), 0, 0);
                    
                    tile.occupant = enemy;
                    enemy.setAssignedTile(tile);
                    enemy.setMoveStrategy(new FormationStrategy(formationManager, tile));
                    entityManager.addEntity(enemy);
                } else {
                    System.err.println("WARNING: Not enough formation tiles to spawn all: " + entry.getKey());
                }
            }
        }
        
        notifyObservers("WAVE_SPAWNED");
    }
}