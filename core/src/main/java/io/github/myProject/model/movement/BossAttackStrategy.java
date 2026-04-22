package io.github.myProject.model.movement;

import io.github.myProject.controller.managers.EntityManager;
import io.github.myProject.controller.managers.factory.EffectCreator;
import io.github.myProject.model.effects.GameEffect;
import io.github.myProject.model.entities.Boss;
import io.github.myProject.model.entities.EnemyShip;
import io.github.myProject.model.entities.PlayerShip;
import io.github.myProject.util.GameConfig;

public class BossAttackStrategy implements MoveStrategy {
    private float stateTime = 0f;
    private boolean beamFired = false;
    private GameEffect activeBeam = null;
    private final EffectCreator effectCreator;
    private final EntityManager entityManager;

    public BossAttackStrategy(EffectCreator creator, EntityManager entityManager) {
        this.effectCreator = creator;
        this.entityManager = entityManager;
    }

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
                    entityManager.addEffect(beam);
                    this.activeBeam = beam;
                }
                beamFired = true;
                boss.setCurrentState(EnemyShip.ActionState.USING_TRACTOR_BEAM);
                stateTime = 0f;
            } else {
                stateTime += delta;
                
                if (boss.getCapturedPrize() == null) {
                    com.badlogic.gdx.utils.Array<PlayerShip> players = new com.badlogic.gdx.utils.Array<>();
                    entityManager.getEntitiesByType(PlayerShip.class, players);
                    for (PlayerShip p : players) {
                        if (p.isAlive() && p.isInState("BEING_CAPTURED")) {
                            boss.setCapturedPrize(p);
                            break;
                        }
                    }
                }
                
                if (boss.getCapturedPrize() != null) {
                    if (boss.getCapturedPrize().isInState("CAPTURED")) {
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
