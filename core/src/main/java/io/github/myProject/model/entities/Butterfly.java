package io.github.myProject.model.entities;

import io.github.myProject.util.Faction;

public class Butterfly extends EnemyShip {

    public Butterfly(float x, float y) {
        super(x, y, Faction.ENEMY, 75, 120f); // 75 health, 120 speed
        this.hitBox.setSize(io.github.myProject.util.GameConfig.TILE_SIZE, io.github.myProject.util.GameConfig.TILE_SIZE);
    }
}
