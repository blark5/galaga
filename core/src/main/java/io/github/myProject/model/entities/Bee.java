package io.github.myProject.model.entities;

import io.github.myProject.util.Faction;
import io.github.myProject.util.GameConfig;
import com.badlogic.gdx.math.Rectangle;

/**
 * Low-level scout enemy (Bee).
 * Typically moves in erratic patterns during a dive.
 * Worth 100 points when destroyed.
 */
public class Bee extends EnemyShip {

    /**
     * Constructs a Bee enemy at the specified world position.
     * @param x Initial horizontal position.
     * @param y Initial vertical position.
     */
    public Bee(float x, float y) {
        super(x, y, Faction.ENEMY, 50, 100f); // 50 health, 100 speed
        this.hitBox.setSize(GameConfig.TILE_SIZE, GameConfig.TILE_SIZE);
    }

    @Override
    public int getPointValue() {
        return 300;
    }
}
