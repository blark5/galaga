package io.github.myProject.model.entities;

import io.github.myProject.util.Faction;

public class Boss extends EnemyShip{
    public Boss(float x, float y) {
        super(x, y, Faction.ENEMY, 75, 120f);
        this.hitBox.setSize(io.github.myProject.util.GameConfig.TILE_SIZE, io.github.myProject.util.GameConfig.TILE_SIZE);
    }

    @Override
    public int getPointValue() {
        return 1000;
    }
}
