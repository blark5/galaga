// io/github/myProject/model/patterns/movement/FormationStrategy.java
package io.github.myProject.model.movement;

import com.badlogic.gdx.math.Vector2;
import io.github.myProject.controller.managers.FormationManager;
import io.github.myProject.model.entities.EnemyShip;
import io.github.myProject.model.level.FormationTile;

public class FormationStrategy implements MoveStrategy {
    private final FormationManager manager;
    private final FormationTile targetTile;
    private final Vector2 targetPos;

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