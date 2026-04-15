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


public class EnemyAIController {
    private final EntityManager entityManager;
    private final FormationManager formationManager;
    private final EffectCreator effectCreator;

    private float diveTimer = 0f;
    private float fireTimer = 0f;

    private final Array<EnemyShip> eligibleDivers = new Array<>();
    private final Array<EnemyShip> eligibleShooters = new Array<>();

    private static final float DIVE_INTERVAL_SEC = 2.0f;
    private static final float FIRE_INTERVAL_SEC = 0.8f;

    public EnemyAIController(EntityManager entityManager, FormationManager formationManager, EffectCreator effectCreator) {
        this.entityManager = entityManager;
        this.formationManager = formationManager;
        this.effectCreator = effectCreator;
    }

    public void update(float delta) {
        diveTimer += delta;
        fireTimer += delta;

        DelayedRemovalArray<GameEntity> entities = entityManager.getEntityRegistry().getItems();

        if (diveTimer >= DIVE_INTERVAL_SEC) {
            diveTimer = 0f;
            triggerRandomDive(entities);
        }

        if (fireTimer >= FIRE_INTERVAL_SEC) {
            fireTimer = 0f;
            triggerRandomFire(entities);
        }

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
                        if (((io.github.myProject.model.entities.Boss) ship).getCapturedPrize() != null) continue;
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

            float spawnX = shooter.getPosition().x + (GameConfig.TILE_SIZE / 2f) - 8f; 
            float spawnY = shooter.getPosition().y - 10f;

            GameEffect bullet = (GameEffect) effectCreator.create("PlasmaBolt", spawnX, spawnY);
            if (bullet instanceof Projectile) {
                Projectile prot = (Projectile) bullet;
                prot.setOwnerFaction(shooter.getFaction());
                prot.setCritical(shooter.rollCriticalHit());
                entityManager.addEffect(bullet);
            }
        }
    }
}
