package io.github.myProject.model.entities;

import io.github.myProject.util.Faction;
import io.github.myProject.util.GameConfig;
import io.github.myProject.model.entities.state.CapturedState;

public class Boss extends EnemyShip {
    private PlayerShip capturedPrize = null;

    public Boss(float x, float y) {
        super(x, y, Faction.ENEMY, 75, 120f);
        this.hitBox.setSize(GameConfig.TILE_SIZE, GameConfig.TILE_SIZE);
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
        if (capturedPrize != null && (capturedPrize.isInState("BEING_CAPTURED") || capturedPrize.isInState("CAPTURED"))) {
            if (capturedPrize.isInState("BEING_CAPTURED")) {
                float targetY = this.position.y - GameConfig.TILE_SIZE;
                float targetX = this.position.x;
                float px = capturedPrize.getPosition().x;
                float py = capturedPrize.getPosition().y;
                float moveSpeed = 150f * delta;
                
                if (px < targetX - 2f) px += moveSpeed;
                else if (px > targetX + 2f) px -= moveSpeed;
                
                if (py > targetY + 2f) py -= moveSpeed; 
                else if (py < targetY - 2f) py += moveSpeed;
                
                if (Math.abs(px - targetX) <= 2f && Math.abs(py - targetY) <= 2f) {
                    px = targetX;
                    py = targetY;
                    capturedPrize.changeState(new CapturedState());
                }
                
                capturedPrize.getPosition().set(px, py);
            } else {
                if (this.getCurrentState() == ActionState.RETURNING || this.getCurrentState() == ActionState.IN_FORMATION) {
                    capturedPrize.getPosition().set(this.position.x, this.position.y + io.github.myProject.util.GameConfig.TILE_SIZE);
                } else {
                    capturedPrize.getPosition().set(this.position.x, this.position.y - io.github.myProject.util.GameConfig.TILE_SIZE);
                }
            }
        }
    }

    @Override
    public int getPointValue() {
        return 1000;
    }
}
