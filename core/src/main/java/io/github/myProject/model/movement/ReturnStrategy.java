package io.github.myProject.model.movement;

import com.badlogic.gdx.math.Vector2;
import io.github.myProject.model.level.FormationManager;
import io.github.myProject.model.entities.EnemyShip;
import io.github.myProject.model.level.FormationTile;

/**
 * AI behavior for enemies returning to their assigned formation slots from world space.
 */
public class ReturnStrategy implements MoveStrategy {
    /** Reference to the manager for tile world-space lookups. */
    private final FormationManager manager;
    
    /** The tile destination this enemy is trying to reach. */
    private final FormationTile targetTile;
    
    /** Pre-allocated vector for target calculations. */
    private final Vector2 targetPos;

    /**
     * Initializes a return strategy for a specific entity slot.
     * @param manager The FormationManager.
     * @param tile The destination FormationTile.
     */
    public ReturnStrategy(FormationManager manager, FormationTile tile) {
        this.manager = manager;
        this.targetTile = tile;
        this.targetPos = new Vector2();
    }

    /**
     * Interpolates the ship position toward the formation tile.
     * Transitions the enemy to IN_FORMATION state once docking distance is reached.
     * @param enemy The EnemyShip returning.
     * @param delta Seconds elapsed.
     */
    @Override
    public void update(EnemyShip enemy, float delta) {
        manager.getTileWorldPosition(targetTile, targetPos);
        Vector2 currentPos = enemy.getPosition();

        Vector2 diff = new Vector2(targetPos).sub(currentPos);
        float distance = diff.len();

        // Dynamically scale speed based on distance for smooth docking
        float moveStep = Math.max(distance * 4.0f, 250f) * delta;

        if (distance <= moveStep) {
            currentPos.set(targetPos);
            enemy.setCurrentState(EnemyShip.ActionState.IN_FORMATION);
            enemy.setMoveStrategy(new FormationStrategy(manager, targetTile));
        } else {
            diff.nor().scl(moveStep);
            currentPos.add(diff);
        }
    }
}
