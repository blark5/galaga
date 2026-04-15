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

    private void triggerRandomDive(DelayedRemovalArray<GameEntity> entities) {
        eligibleDivers.clear();
        for (GameEntity entity : entities) {
            if (entity instanceof EnemyShip && entity.isAlive()) {
                EnemyShip ship = (EnemyShip) entity;
                if (ship.getCurrentState() == EnemyShip.ActionState.IN_FORMATION) {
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
