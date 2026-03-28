package io.github.myProject.model.movement;

import com.badlogic.gdx.math.Vector2;
import io.github.myProject.controller.managers.FormationManager;
import io.github.myProject.model.level.FormationTile;
import io.github.myProject.model.entities.EnemyShip;

public class ReturnStrategy implements MoveStrategy {
    private final FormationManager manager;
    private final FormationTile targetTile;
    private final Vector2 targetPos;

    public ReturnStrategy(FormationManager manager, FormationTile tile) {
        this.manager = manager;
        this.targetTile = tile;
        this.targetPos = new Vector2();
    }

    @Override
    public void update(EnemyShip enemy, float delta) {
        manager.getTileWorldPosition(targetTile, targetPos);
        Vector2 currentPos = enemy.getPosition();

        Vector2 diff = new Vector2(targetPos).sub(currentPos);
        float distance = diff.len();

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
