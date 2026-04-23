package io.github.myProject.model.movement;

import com.badlogic.gdx.math.MathUtils;
import io.github.myProject.model.entities.EnemyShip;
import io.github.myProject.util.GameConfig;

/**
 * Movement behavior for enemies diving toward the player.
 * Implementation involves a high vertical speed combined with a sinusoidal horizontal sway.
 */
public class DiveStrategy implements MoveStrategy {
    private float stateTime = 0f;
    private final float waveAmplitude;
    private final float waveFrequency;

    /**
     * Initializes a dive strategy with randomized wave parameters for varied flight paths.
     */
    public DiveStrategy() {
        this.waveAmplitude = 200f + MathUtils.random(-50f, 50f);
        this.waveFrequency = 3f + MathUtils.random(-0.5f, 0.5f);
    }

    /** DiveStrategy.java
     * Updates the ship position to move downward while swaying horizontally.
     * Transitions the enemy to RETURNING state if it moves off-screen bottom.
     * @param enemy The EnemyShip instance.
     * @param delta Seconds elapsed.
     */
    @Override
    public void update(EnemyShip enemy, float delta) {
        stateTime += delta;

        float dropSpeed = enemy.getSpeed() * 1.5f;
        enemy.getPosition().y -= dropSpeed * delta;

        float sweep = waveAmplitude * MathUtils.cos(stateTime * waveFrequency) * delta;
        enemy.getPosition().x += sweep;

        if (enemy.getPosition().y < -100) {
            enemy.getPosition().y = GameConfig.WORLD_HEIGHT + 100f;
            enemy.setCurrentState(EnemyShip.ActionState.RETURNING); 
        }
    }
}
