package io.github.myProject.controller.managers;

import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.DelayedRemovalArray;
import io.github.myProject.controller.managers.factory.EffectCreator;
import io.github.myProject.model.effects.GameEffect;
import io.github.myProject.model.effects.Projectile;
import io.github.myProject.model.entities.EnemyShip;
import io.github.myProject.model.entities.GameEntity;
import io.github.myProject.model.movement.DiveStrategy;
import io.github.myProject.model.movement.ReturnStrategy;
import io.github.myProject.util.GameConfig;


import io.github.myProject.util.events.GameObserver;
import io.github.myProject.util.events.GamePublisher;

public class EnemyAIController implements GameObserver {
    private final EntityManager entityManager;
    private final FormationManager formationManager;
    private final EffectCreator effectCreator;

    private float diveTimer = 0f;
    private float fireTimer = 0f;
    private float warmUpTimer = 4.0f; // Give swarm time to spawn into formation before attacking

    private final Array<EnemyShip> eligibleDivers = new Array<>();
    private final Array<EnemyShip> eligibleShooters = new Array<>();

    private static final float DIVE_INTERVAL_SEC = 2.0f;
    private static final float FIRE_INTERVAL_SEC = 0.8f;

    public EnemyAIController(EntityManager entityManager, FormationManager formationManager, EffectCreator effectCreator) {
        this.entityManager = entityManager;
        this.formationManager = formationManager;
        this.effectCreator = effectCreator;
    }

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

    public void update(float delta) {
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

    private boolean isPlayerDual() {
        Array<io.github.myProject.model.entities.PlayerShip> players = new Array<>();
        entityManager.getEntitiesByType(io.github.myProject.model.entities.PlayerShip.class, players);
        for (io.github.myProject.model.entities.PlayerShip p : players) {
            if (p.isAlive() && p.isInState("DUAL")) return true;
        }
        return false;
    }

    private void triggerRandomDive(DelayedRemovalArray<GameEntity> entities) {
        eligibleDivers.clear();
        
        boolean isAnyBossDiving = false;
        for (GameEntity entity : entities) {
            if (entity instanceof io.github.myProject.model.entities.Boss && entity.isAlive()) {
                if (((io.github.myProject.model.entities.Boss) entity).getCurrentState() != EnemyShip.ActionState.IN_FORMATION) {
                    isAnyBossDiving = true;
                    break;
                }
            }
        }

        for (GameEntity entity : entities) {
            if (entity instanceof EnemyShip && entity.isAlive()) {
                EnemyShip ship = (EnemyShip) entity;
                if (ship.getCurrentState() == EnemyShip.ActionState.IN_FORMATION && isPathClearToDive(ship)) {
                    if (ship instanceof io.github.myProject.model.entities.Boss) {
                        if (((io.github.myProject.model.entities.Boss) ship).getCapturedPrize() != null) continue; // Boss with player attached can't dive
                        if (isPlayerDual()) continue; // Boss cannot dive or use tractor beam if player is already dual!
                        if (isAnyBossDiving) continue; // Max one Boss allowed out of formation at a time
                    }
                    eligibleDivers.add(ship);
                }
            }
        }

        if (eligibleDivers.size > 0) {
            EnemyShip chosen = eligibleDivers.random();
            chosen.setCurrentState(EnemyShip.ActionState.DIVING);
            if (chosen instanceof io.github.myProject.model.entities.Boss) {
                 chosen.setMoveStrategy(new io.github.myProject.model.movement.BossAttackStrategy(effectCreator, entityManager));
            } else {
                chosen.setMoveStrategy(new DiveStrategy());
            }
        }
    }

    private LevelManager levelManager;
    
    public void setLevelManager(LevelManager levelManager) {
        this.levelManager = levelManager;
    }

    private void triggerRandomFire(DelayedRemovalArray<GameEntity> entities) {
        eligibleShooters.clear();
        for (GameEntity entity : entities) {
            if (entity instanceof EnemyShip && entity.isAlive()) {
                if (entity instanceof io.github.myProject.model.entities.Boss) continue; // Boss does not shoot standard bullets
                EnemyShip ship = (EnemyShip) entity;
                if (ship.getCurrentState() == EnemyShip.ActionState.DIVING) {
                    eligibleShooters.add(ship);
                }
            }
        }

        if (eligibleShooters.size > 0) {
            EnemyShip shooter = eligibleShooters.random();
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
                
                // Damage strictly scales multiplying by level number 
                prot.setDamage(prot.getDamage() * currentLevel);
                
                entityManager.addEffect(bullet);
            }
        }
    }
}
