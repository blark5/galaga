// io/github/myProject/model/patterns/movement/FormationStrategy.java
package io.github.myProject.model.patterns.movement;

import com.badlogic.gdx.math.Vector2;
import io.github.myProject.controller.managers.FormationManager;
import io.github.myProject.model.entities.GameEntity;
import io.github.myProject.model.entities.EnemyShip;
import io.github.myProject.controller.managers.FormationTile;

/**
 * Strategy: Calculates target world position based on the FormationManager's anchor.
 * The ship seeks the target slot to maintain formation cohesion.
 */
public class FormationStrategy implements MoveStrategy {
    private final FormationManager manager;
    private final FormationTile targetTile;
    private static final float LERP_FACTOR = 0.15f;
    private final Vector2 targetPos;
    public FormationStrategy(FormationManager manager, FormationTile tile) {
        this.manager = manager;
        this.targetTile = tile;
        targetPos = new Vector2();
    }

    @Override
    public void update(EnemyShip enemy, float delta) {
        manager.getTileWorldPosition(targetTile, targetPos);
        Vector2 currentPos = enemy.getPosition();

        // Calculate vector to target
        float alpha = 1.0f - (float) Math.pow(1.0f - LERP_FACTOR, delta * 60.0f);
        currentPos.lerp(targetPos, alpha);
    }
}