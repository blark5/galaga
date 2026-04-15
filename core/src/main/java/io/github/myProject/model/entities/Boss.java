package io.github.myProject.model.entities;

import io.github.myProject.util.Faction;

public class Boss extends EnemyShip {
    private PlayerShip capturedPrize = null;

    public Boss(float x, float y) {
        super(x, y, Faction.ENEMY, 75, 120f);
        this.hitBox.setSize(io.github.myProject.util.GameConfig.TILE_SIZE, io.github.myProject.util.GameConfig.TILE_SIZE);
    }

    public void setCapturedPrize(PlayerShip prize) {
        this.capturedPrize = prize;
    }
    
    public PlayerShip getCapturedPrize() {
        return capturedPrize;
    }

    @Override
    public void update(float delta) {
        super.update(delta);
        if (capturedPrize != null && (capturedPrize.getState() == PlayerShip.State.BEING_CAPTURED || capturedPrize.getState() == PlayerShip.State.CAPTURED)) {
            if (capturedPrize.getState() == PlayerShip.State.BEING_CAPTURED) {
                float targetY = this.position.y + io.github.myProject.util.GameConfig.TILE_SIZE;
                float targetX = this.position.x;
                float px = capturedPrize.getPosition().x;
                float py = capturedPrize.getPosition().y;
                
                float moveSpeed = 60f * delta;
                
                if (px < targetX - 2f) px += moveSpeed;
                else if (px > targetX + 2f) px -= moveSpeed;
                
                if (py > targetY + 2f) py -= moveSpeed; 
                else if (py < targetY - 2f) py += moveSpeed;
                
                if (Math.abs(px - targetX) <= 2f && Math.abs(py - targetY) <= 2f) {
                    px = targetX;
                    py = targetY;
                    capturedPrize.setState(PlayerShip.State.CAPTURED);
                }
                
                capturedPrize.getPosition().set(px, py);
            } else {
                capturedPrize.getPosition().set(this.position.x, this.position.y + io.github.myProject.util.GameConfig.TILE_SIZE);
            }
        }
    }

    @Override
    public int getPointValue() {
        return 1000;
    }
}
