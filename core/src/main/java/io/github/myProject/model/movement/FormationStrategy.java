// io/github/myProject/model/patterns/movement/FormationStrategy.java
package io.github.myProject.model.movement;

import com.badlogic.gdx.math.Vector2;
import io.github.myProject.model.level.FormationManager;
import io.github.myProject.model.entities.EnemyShip;
import io.github.myProject.model.level.FormationTile;

/**
 * Standard movement behavior for enemies staying in formation.
 * Snaps the enemy position to its designated tile in the formation grid.
 */
public class FormationStrategy implements MoveStrategy {
    /** Reference to the manager that calculates world positions for the formation. */
    private final FormationManager manager;
    
    /** The specific tile this strategy is targeting. */
    private final FormationTile targetTile;
    
    /** Internal buffer for position calculations to avoid frequent heap allocations. */
    private final Vector2 targetPos;

    /**
     * Initializes a formation strategy linked to a specific tile and manager.
     * @param manager The FormationManager.
     * @param tile The FormationTile.
     */
    public FormationStrategy(FormationManager manager, FormationTile tile) {
        this.manager = manager;
        this.targetTile = tile;
        targetPos = new Vector2();
    }

    @Override
    public void update(EnemyShip enemy, float delta) {
        manager.getTileWorldPosition(targetTile, targetPos);
        enemy.getPosition().set(targetPos);
    }
}