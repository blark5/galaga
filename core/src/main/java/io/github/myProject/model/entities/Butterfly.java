package io.github.myProject.model.entities;

import io.github.myProject.util.Faction;

public class Butterfly extends EnemyShip {

    public Butterfly(float x, float y) {
        super(x, y, Faction.ENEMY, 75, 120f); // 75 health, 120 speed
        this.hitBox.setSize(io.github.myProject.util.GameConfig.TILE_SIZE, io.github.myProject.util.GameConfig.TILE_SIZE);
    }

    @Override
    public boolean rollCriticalHit() {
        // Butterflies are vicious! 25% chance to land a critical strike!
        return com.badlogic.gdx.math.MathUtils.randomBoolean(0.25f);
    }

    @Override
    public int getPointValue() {
        return 500;
    }
}
