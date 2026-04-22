package io.github.myProject.model.entities;

import io.github.myProject.util.Faction;

/**
 * A standard enemy unit that follows basic flight patterns.
 * Butterflies are slightly more durable than Bees and have a chance to 
 * deliver critical hits when attacking (if it's the 2nd level - butterflies shoot AP Slug instead of regular Plasmabolts,
 * when rollCriticalHit returns true).
 */
public class Butterfly extends EnemyShip {

    public Butterfly(float x, float y) {
        super(x, y, Faction.ENEMY, 75, 120f); // 75 health, 120 speed
        this.hitBox.setSize(io.github.myProject.util.GameConfig.TILE_SIZE, io.github.myProject.util.GameConfig.TILE_SIZE);
    }

    @Override
    public boolean rollCriticalHit() {
        return com.badlogic.gdx.math.MathUtils.randomBoolean(0.25f);
    }

    @Override
    public int getPointValue() {
        return 500;
    }
}
