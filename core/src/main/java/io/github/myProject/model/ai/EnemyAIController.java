package io.github.myProject.model.ai;

import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.DelayedRemovalArray;
import io.github.myProject.model.factory.EffectCreator;
import io.github.myProject.model.effects.GameEffect;
import io.github.myProject.model.effects.Projectile;
import io.github.myProject.model.entities.EnemyShip;
import io.github.myProject.model.entities.GameEntity;
import io.github.myProject.model.movement.DiveStrategy;
import io.github.myProject.model.movement.ReturnStrategy;
import io.github.myProject.model.movement.BossAttackStrategy;
import io.github.myProject.model.entities.PlayerShip;
import io.github.myProject.model.entities.Boss;
import io.github.myProject.util.GameConfig;
import java.util.concurrent.ConcurrentLinkedQueue;


import io.github.myProject.util.events.GameObserver;
import io.github.myProject.util.events.GamePublisher;
import io.github.myProject.model.managers.EntityManager;
import io.github.myProject.model.level.FormationManager;
import io.github.myProject.model.level.LevelManager;

/**
 * Controller for enemy behavior.
 * Manages the global attack cadence, throttles dive attempts, uses multithreading
 * 
 * Implements {@link GameObserver} to reset its internal timers upon 
 * wave transitions.
 */
public class EnemyAIController implements GameObserver {
    private final EntityManager entityManager;
    private final FormationManager formationManager;
    private final EffectCreator effectCreator;

    private float diveTimer = 0f;
    private float fireTimer = 0f;
    private float warmUpTimer = 4.0f; // Give swarm time to spawn into formation before attacking

    private volatile boolean isCalculatingDive = false;
    private volatile boolean isCalculatingFire = false;
    
    /** Queue for tasks calculated on background threads to be executed on the main update loop. */
    private final ConcurrentLinkedQueue<Runnable> pendingTasks = new ConcurrentLinkedQueue<>();

    private static final float DIVE_INTERVAL_SEC = 2.0f;
    private static final float FIRE_INTERVAL_SEC = 0.8f;

    /**
     * Initializes the controller with necessary world managers.
     * @param entityManager Central entity registry.
     * @param formationManager Grid and alignment manager.
     * @param effectCreator Factory for spawning projectiles.
     */
    public EnemyAIController(EntityManager entityManager, FormationManager formationManager, EffectCreator effectCreator) {
        this.entityManager = entityManager;
        this.formationManager = formationManager;
        this.effectCreator = effectCreator;
    }

    /**
     * Responds to level events. Resets combat timers when a new wave spawns.
     * @param publisher The publisher of the event.
     * @param event The event string (e.g., "WAVE_SPAWNED").
     */
    @Override
    public void update(GamePublisher publisher, String event) {
        if ("WAVE_SPAWNED".equals(event)) {
            this.warmUpTimer = 4.0f;
            this.diveTimer = 0f;
            this.fireTimer = 0f;
        }
    }

    private boolean isPlayerActive() {
        Array<io.github.myProject.model.entities.PlayerShip> players = new Array<>();
        entityManager.getEntitiesByType(io.github.myProject.model.entities.PlayerShip.class, players);
        for (io.github.myProject.model.entities.PlayerShip p : players) {
            if (p.isAlive() && !p.isInState("CAPTURED") && !p.isInState("BEING_CAPTURED")) return true;
        }
        return false;
    }

    private boolean isPlayerCaptured() {
        Array<io.github.myProject.model.entities.PlayerShip> players = new Array<>();
        entityManager.getEntitiesByType(io.github.myProject.model.entities.PlayerShip.class, players);
        for (io.github.myProject.model.entities.PlayerShip p : players) {
            if (p.isAlive() && (p.isInState("CAPTURED") || p.isInState("BEING_CAPTURED"))) return true;
        }
        return false;
    }

    /**
     * Executes the global AI logic.
     * Processes pending results from background threads and checks combat intervals.
     * @param delta Seconds elapsed since the last frame.
     */
    public void update(float delta) {
        Runnable task;
        while ((task = pendingTasks.poll()) != null) {
            task.run();
        }

        DelayedRemovalArray<GameEntity> entities = entityManager.getEntityRegistry().getItems();

        // Pause combat logic while formation is actively flying onto the screen
        if (warmUpTimer > 0) {
            warmUpTimer -= delta;
        } else if (isPlayerActive()) {
            diveTimer += delta;
            fireTimer += delta;

            if (diveTimer >= DIVE_INTERVAL_SEC) {
                diveTimer = 0f;
                triggerRandomDive(entities);
            }

            if (fireTimer >= FIRE_INTERVAL_SEC) {
                fireTimer = 0f;
                triggerRandomFire(entities);
            }
        } else {
            // Player is natively dead or captured: Hard-abort all active attacker movements instantly!
            diveTimer = 0f;
            fireTimer = 0f;
            abortAllAttacks(entities, !isPlayerCaptured());
        }

        // Process active return vectors regardless of combat state
        for (int i = 0; i < entities.size; i++) {
            GameEntity entity = entities.get(i);
            if (!entity.isAlive() || !(entity instanceof EnemyShip)) continue;
            
            EnemyShip ship = (EnemyShip) entity;
            if (ship.getCurrentState() == EnemyShip.ActionState.RETURNING) {
                if (!(ship.getMoveStrategy() instanceof ReturnStrategy )) {
                    ship.setMoveStrategy(new ReturnStrategy(formationManager, ship.getAssignedTile()));
                }
            }
        }
    }

    /**
     * Forces all attackers to switch to 'RETURNING' state.
     * Used when the player is destroyed or kidnapped.
     * @param entities Current snapshot of world entities.
     * @param isPhysicalDeath True if the player was destroyed; false if captured.
     */
    private void abortAllAttacks(DelayedRemovalArray<GameEntity> entities, boolean isPhysicalDeath) {
        for (int i = 0; i < entities.size; i++) {
            GameEntity entity = entities.get(i);
            if (!(entity instanceof EnemyShip) || !entity.isAlive()) continue;

            EnemyShip ship = (EnemyShip) entity;
            if (ship.getCurrentState() != EnemyShip.ActionState.DIVING && 
                ship.getCurrentState() != EnemyShip.ActionState.USING_TRACTOR_BEAM) {
                continue;
            }

            if (ship instanceof io.github.myProject.model.entities.Boss) {
                io.github.myProject.model.entities.Boss boss = (io.github.myProject.model.entities.Boss) ship;
                
                // Do NOT abort the Boss actively executing the capture animation!
                if (!isPhysicalDeath && (boss.getCapturedPrize() != null || boss.getCurrentState() == EnemyShip.ActionState.USING_TRACTOR_BEAM)) {
                    continue; 
                }

                // If it's a physical death abort, clean up any lingering visual tractor beams immediately
                if (isPhysicalDeath) {
                    boss.setCapturedPrize(null);
                    cleanupTractorBeams();
                }
            }
            
            ship.setCurrentState(EnemyShip.ActionState.RETURNING);
        }
    }

    /**
     * Wipes any orphaned tractor beam effects from the registry.
     */
    private void cleanupTractorBeams() {
        DelayedRemovalArray<GameEffect> effects = entityManager.getEffectRegistry().getItems();
        for (int j = 0; j < effects.size; j++) {
            GameEffect e = effects.get(j);
            if (e.getClass().getSimpleName().equals("TractorBeam")) {
                entityManager.getEffectRegistry().unregister(e);
                entityManager.notifyObservers("EFFECT_DESTROYED:TractorBeam");
            }
        }
    }

    /**
     * Checks if an enemy unit can dive without flying through allies below it.
     * @param ship The candidate ship.
     * @return True if the vertical path downward is clear.
     */
    private boolean isPathClearToDive(EnemyShip ship) {
        if (ship.getAssignedTile() == null) return false;
        
        io.github.myProject.model.level.FormationTile[] tiles = formationManager.getTiles();
        
        // Derive col and row mathematically from the tile's relative anchors
        int col = (int) (ship.getAssignedTile().relX / GameConfig.TILE_SIZE);
        int row = 3 - (int) (ship.getAssignedTile().relY / GameConfig.TILE_SIZE);
        
        for (int r = row + 1; r < 4; r++) {
            int checkIndex = r * 10 + col;
            EnemyShip occupant = tiles[checkIndex].occupant;
            // If the tile below has a living occupant resting in formation, path is blocked
            if (occupant != null && occupant.isAlive() && occupant.getCurrentState() == EnemyShip.ActionState.IN_FORMATION) {
                return false;
            }
        }
        return true;
    }

    private boolean isPlayerDual(Array<GameEntity> snapshot) {
        for (int i = 0; i < snapshot.size; i++) {
            GameEntity e = snapshot.get(i);
            if (e instanceof PlayerShip) {
                PlayerShip p = (PlayerShip) e;
                if (p.isAlive() && p.isInState("DUAL")) return true;
            }
        }
        return false;
    }

    /**
     * Spawns a background thread to identify a random eligible attacker.
     * @param entities Current snapshot for candidate selection.
     */
    private void triggerRandomDive(DelayedRemovalArray<GameEntity> entities) {
        if (isCalculatingDive) return;
        isCalculatingDive = true;
        
        final Array<GameEntity> snapshot = new Array<>(entities);
        
        new Thread(new Runnable() {
            @Override
            public void run() {
                Array<EnemyShip> eligible = new Array<>();
                boolean isAnyBossDiving = false;
                for (int i = 0; i < snapshot.size; i++) {
                    GameEntity entity = snapshot.get(i);
                    if (entity instanceof Boss && entity.isAlive()) {
                        if (((Boss) entity).getCurrentState() != EnemyShip.ActionState.IN_FORMATION) {
                            isAnyBossDiving = true;
                            break;
                        }
                    }
                }

                for (int i = 0; i < snapshot.size; i++) {
                    GameEntity entity = snapshot.get(i);
                    if (entity instanceof EnemyShip && entity.isAlive()) {
                        EnemyShip ship = (EnemyShip) entity;
                        if (ship.getCurrentState() == EnemyShip.ActionState.IN_FORMATION && isPathClearToDive(ship)) {
                            if (ship instanceof Boss) {
                                if (((Boss) ship).getCapturedPrize() != null) continue; // Boss with player attached can't dive
                                if (isPlayerDual(snapshot)) continue; // Boss cannot dive or use tractor beam if player is already dual!
                                if (isAnyBossDiving) continue; // Max one Boss allowed out of formation at a time
                            }
                            eligible.add(ship);
                        }
                    }
                }
                
                final EnemyShip chosen = (eligible.size > 0) ? eligible.random() : null;
                
                pendingTasks.add(new Runnable() {
                    @Override
                    public void run() {
                        if (chosen != null && chosen.isAlive()) {
                            chosen.setCurrentState(EnemyShip.ActionState.DIVING);
                            if (chosen instanceof Boss) {
                                chosen.setMoveStrategy(new BossAttackStrategy(effectCreator, entityManager));
                            } else {
                                chosen.setMoveStrategy(new DiveStrategy());
                            }
                        }
                        isCalculatingDive = false;
                    }
                });
            }
        }).start();
    }

    private LevelManager levelManager;
    
    /**
     * Injects the LevelManager to allow level-based difficulty scaling.
     * @param levelManager The active level controller.
     */
    public void setLevelManager(LevelManager levelManager) {
        this.levelManager = levelManager;
    }

    /**
     * Spawns a background thread to pick a diving enemy to fire a projectile.
     * Handles level-based ammo logic and damage scaling.
     * @param entities Current entity snapshot.
     */
    private void triggerRandomFire(DelayedRemovalArray<GameEntity> entities) {
        if (isCalculatingFire) return;
        isCalculatingFire = true;
        
        final Array<GameEntity> snapshot = new Array<>(entities);
        
        new Thread(new Runnable() {
            @Override
            public void run() {
                Array<EnemyShip> eligible = new Array<>();
                for (int i = 0; i < snapshot.size; i++) {
                    GameEntity entity = snapshot.get(i);
                    if (entity instanceof EnemyShip && entity.isAlive()) {
                        if (entity instanceof io.github.myProject.model.entities.Boss) continue; // Boss does not shoot standard bullets
                        EnemyShip ship = (EnemyShip) entity;
                        if (ship.getCurrentState() == EnemyShip.ActionState.DIVING) {
                            eligible.add(ship);
                        }
                    }
                }
                
                final EnemyShip shooter = (eligible.size > 0) ? eligible.random() : null;
                
                pendingTasks.add(new Runnable() {
                    @Override
                    public void run() {
                        if (shooter != null && shooter.isAlive()) {
                            int currentLevel = (levelManager != null) ? levelManager.getCurrentLevel() : 1;
                            boolean isCrit = shooter.rollCriticalHit();

                            float spawnX = shooter.getPosition().x + (GameConfig.TILE_SIZE / 2f) - 8f; 
                            float spawnY = shooter.getPosition().y - 10f;
                            
                            String ammoType = "PlasmaBolt";
                            if (currentLevel >= 2 && shooter instanceof io.github.myProject.model.entities.Butterfly && isCrit) {
                                ammoType = "ArmorPiercingSlug";
                            }

                            GameEffect bullet = (GameEffect) effectCreator.create(ammoType, spawnX, spawnY);
                            if (bullet instanceof Projectile) {
                                Projectile prot = (Projectile) bullet;
                                prot.setOwnerFaction(shooter.getFaction());
                                prot.setCritical(isCrit);
                                prot.setDamage(prot.getDamage() * currentLevel);
                                
                                entityManager.addEffect(bullet);
                            }
                        }
                        isCalculatingFire = false;
                    }
                });
            }
        }).start();
    }
}
