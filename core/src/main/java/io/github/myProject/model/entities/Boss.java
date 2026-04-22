package io.github.myProject.model.entities;

import io.github.myProject.util.Faction;
import io.github.myProject.util.GameConfig;
public class Boss extends EnemyShip {
    private GameEntity capturedPrize = null;
    private boolean isDraggingTarget = false;

    public Boss(float x, float y) {
        super(x, y, Faction.ENEMY, 75, 120f);
        this.hitBox.setSize(GameConfig.TILE_SIZE, GameConfig.TILE_SIZE);
    }

    public void setCapturedPrize(GameEntity prize) {
        this.capturedPrize = prize;
        this.isDraggingTarget = (prize != null);
    }
    
    public GameEntity getCapturedPrize() {
        return capturedPrize;
    }

    public boolean hasFinishedDragging() {
        return capturedPrize != null && !isDraggingTarget;
    }

    @Override
    public void update(float delta) {
        super.update(delta);
        if (capturedPrize != null) {
            if (isDraggingTarget) {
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
                    isDraggingTarget = false;
                    if (this.mediator != null) {
                        this.mediator.notify(this, "CAPTURE_DRAG_COMPLETE", capturedPrize);
                    }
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
