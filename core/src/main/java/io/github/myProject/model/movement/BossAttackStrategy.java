package io.github.myProject.model.movement;

import io.github.myProject.model.managers.EntityManager;
import io.github.myProject.model.factory.EffectCreator;
import io.github.myProject.model.effects.GameEffect;
import io.github.myProject.model.entities.Boss;
import io.github.myProject.model.entities.EnemyShip;
import io.github.myProject.model.entities.PlayerShip;
import io.github.myProject.util.GameConfig;

/**
 * Specialized behavior for Boss enemies to execute a tractor beam abduction.
 * The boss descends to a mid-screen position, deploys a beam, and waits 
 * for a capture event before returning to formation or carrying off the player.
 */
public class BossAttackStrategy implements MoveStrategy {
    /** Timer used to track the duration of the beam deployment and capture phase. */
    private float stateTime = 0f;
    
    /** Flag to ensure the tractor beam is only fired once per attack run. */
    private boolean beamFired = false;
    
    /** Reference to the spawned beam for cleanup after capture or timeout. */
    private GameEffect activeBeam = null;
    
    /** Factory for generating projectile and area effects. */
    private final EffectCreator effectCreator;
    
    /** Manager for adding/removing effects from the game world. */
    private final EntityManager entityManager;

    /**
     * Initializes the attack strategy with required dependency managers.
     * @param creator The EffectCreator factory.
     * @param entityManager The EntityManager.
     */
    public BossAttackStrategy(EffectCreator creator, EntityManager entityManager) {
        this.effectCreator = creator;
        this.entityManager = entityManager;
    }

    /**
     * Executes the boss attack sequence:
     * 1. Descends to a specific height.
     * 2. Fires the tractor beam.
     * 3. Drags a captured player off-screen or returns to formation if capture fails.
     * 
     * @param enemy The EnemyShip instance.
     * @param delta Seconds elapsed.
     */
    @Override
    public void update(EnemyShip enemy, float delta) {
        if (!(enemy instanceof Boss)) {
            enemy.setCurrentState(EnemyShip.ActionState.RETURNING);
            return;
        }
        Boss boss = (Boss) enemy;

        if (enemy.getPosition().y > 180 && !beamFired) {
            enemy.getPosition().y -= enemy.getSpeed() * delta;
        } else {
            if (!beamFired) {
                // Fire Tractor Beam
                GameEffect beam = (GameEffect) effectCreator.create("TractorBeam", boss.getPosition().x + GameConfig.TILE_SIZE/2f, boss.getPosition().y - 120f);
                if (beam != null) {
                    beam.setOwnerEntity(boss);
                    beam.setOwnerFaction(boss.getFaction());
                    entityManager.addEffect(beam);
                    this.activeBeam = beam;
                }
                beamFired = true;
                boss.setCurrentState(EnemyShip.ActionState.USING_TRACTOR_BEAM);
                stateTime = 0f;
            } else {
                stateTime += delta;
                if (boss.getCapturedPrize() != null) {
                    if (boss.hasFinishedDragging()) {
                         if (activeBeam != null) {
                             entityManager.getEffectRegistry().unregister(activeBeam);
                             entityManager.notifyObservers("EFFECT_DESTROYED:TractorBeam");
                             activeBeam = null;
                         }
                         // Drag down together through the bottom of the screen
                         enemy.getPosition().y -= (enemy.getSpeed() * 0.5f) * delta;
                         if (enemy.getPosition().y < -100) {
                             enemy.getPosition().y = GameConfig.WORLD_HEIGHT + 100f;
                             boss.setCurrentState(EnemyShip.ActionState.RETURNING);
                         }
                    }
                } else if (stateTime > 3.0f) {
                    // Beam finished and no player captured. Return sequence.
                    boss.setCurrentState(EnemyShip.ActionState.RETURNING);
                }
            }
        }
    }
}
