package io.github.myProject.model.entities;

import io.github.myProject.util.Faction;


public class Bee extends EnemyShip {

    public Bee(float x, float y) {
        super(x, y, Faction.ENEMY, 50, 100f); // 50 health, 100 speed
        this.hitBox.setSize(io.github.myProject.util.GameConfig.TILE_SIZE, io.github.myProject.util.GameConfig.TILE_SIZE);
    }

    @Override
    public int getPointValue() {
        return 300;
    }
}
