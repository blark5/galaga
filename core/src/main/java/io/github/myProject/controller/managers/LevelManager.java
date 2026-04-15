// io/github/myProject/controller/managers/LevelManager.java
package io.github.myProject.controller.managers;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.utils.Queue;
import io.github.myProject.controller.managers.factory.EnemyCreator;
import io.github.myProject.controller.managers.factory.EntityCreator;
import io.github.myProject.util.exceptions.LevelLoadException;
import io.github.myProject.model.level.Wave;
import io.github.myProject.model.entities.EnemyShip;
import io.github.myProject.model.level.FormationTile;
import io.github.myProject.model.movement.FormationStrategy;

import java.util.*;
public class LevelManager {
    private final Queue<Wave> waveQueue = new Queue<>();
    private final EntityManager entityManager;
    private final FormationManager formationManager;
    private final EntityCreator enemyFactory;
    
    private final com.badlogic.gdx.utils.Array<EnemyShip> activeEnemies = new com.badlogic.gdx.utils.Array<>(false, 50);

    private boolean isWaiting = false;
    private float delayTimer = 0;
    private static final float WAVE_DELAY = 2.0f;

    public LevelManager(EntityManager em, FormationManager fm, String filePath) {
        this.entityManager = em;
        this.formationManager = fm;
        this.enemyFactory = new EnemyCreator();
        loadLevels(filePath);
    }

    private void loadLevels(String path) {
        FileHandle file = Gdx.files.internal(path);
        if (!file.exists()) throw new LevelLoadException("Level file missing: " + path);

        String[] lines = file.readString().split("\\r?\\n");
        for (String line : lines) {
            if (line.trim().isEmpty() || line.startsWith("#")) continue;
            try {
                String[] parts = line.split(":");
                Map<String, Integer> counts = new HashMap<>();
                for (String entry : parts[1].split(";")) {
                    String[] e = entry.trim().split(",");
                    counts.put(e[0].trim(), Integer.parseInt(e[1].trim()));
                }
                waveQueue.addLast(new Wave(waveQueue.size + 1, counts));
            } catch (Exception e) {
                throw new LevelLoadException("Malformed level config: " + line, e);
            }
        }
    }

    public void update(float delta) {
        entityManager.getEntitiesByType(EnemyShip.class, activeEnemies);
        boolean waveCleared = activeEnemies.size == 0;

        if (waveCleared && !isWaiting && waveQueue.size > 0) {
            isWaiting = true;
            delayTimer = WAVE_DELAY;
        }

        if (isWaiting) {
            delayTimer -= delta;
            if (delayTimer <= 0) {
                spawnWave(waveQueue.removeFirst());
                isWaiting = false;
            }
        }
    }

    private void spawnWave(Wave wave) {
        formationManager.resetCascade();
        for (Map.Entry<String, Integer> entry : wave.enemyCounts().entrySet()) {
            for (int i = 0; i < entry.getValue(); i++) {
                FormationTile tile = formationManager.getAvailableTile(entry.getKey());
                if (tile != null) {
                    EnemyShip enemy = (EnemyShip) enemyFactory.create(entry.getKey(), 0, 0);
                    
                    tile.occupant = enemy;
                    enemy.setAssignedTile(tile); // <-- CRITICAL FIX

                    enemy.setMoveStrategy(new FormationStrategy(formationManager, tile));
                    entityManager.addEntity(enemy);
                } else {
                    System.err.println("WARNING: Not enough formation tiles to spawn all: " + entry.getKey());
                }
            }
        }
    }
}