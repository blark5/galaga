package io.github.myProject.model.entities;

import io.github.myProject.util.Faction;
import io.github.myProject.util.GameConfig;

/**
 * Represents the Boss enemy ship.
 * The Boss is a high-value target that can capture other game entities.
 * It features a unique dragging mechanic where it transports captured prizes
 * to a specific position before holding them in formation.
 */
public class Boss extends EnemyShip {
    /** Reference to the entity (usually PlayerShip) currently being abducted or held by this boss. */
    private GameEntity capturedPrize = null;
    
    /** Flag indicating if the boss is currently in the 'pulling' phase of an abduction. */
    private boolean isDraggingTarget = false;

    /**
     * Constructs a Boss enemy at the specified world position.
     * Initializes the boss with high health and a standard hit box size.
     * @param x Initial horizontal position.
     * @param y Initial vertical position.
     */
    public Boss(float x, float y) {
        super(x, y, Faction.ENEMY, 75, 120f);
        this.hitBox.setSize(GameConfig.TILE_SIZE, GameConfig.TILE_SIZE);
    }

    /**
     * Assigns a captured entity to this boss and initiates the dragging sequence.
     * @param prize The GameEntity to capture (e.g., the PlayerShip).
     */
    public void setCapturedPrize(GameEntity prize) {
        this.capturedPrize = prize;
        this.isDraggingTarget = (prize != null);
    }
    
    public GameEntity getCapturedPrize() {
        return capturedPrize;
    }

    /**
     * Checks if the boss has successfully brought a captured entity to its holding position.
     * @return true if a prize is held and the dragging phase is complete.
     */
    public boolean hasFinishedDragging() {
        return capturedPrize != null && !isDraggingTarget;
    }

    /**
     * Updates boss movement and handles the complex dragging/positioning of a captured entity.
     * If a prize is being dragged, this method calculates movement toward the target 
     * attachment point and notifies the mediator upon completion.
     * 
     * @param delta Seconds since last frame.
     */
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

    /**
     * Returns the point value awarded for destroying a Boss.
     * @return 1000 points.
     */
    @Override
    public int getPointValue() {
        return 1000;
    }
}
