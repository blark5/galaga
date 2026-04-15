package io.github.myProject.model.entities;

import io.github.myProject.model.physics.Collidable;
import io.github.myProject.util.Faction;
import io.github.myProject.model.movement.MoveStrategy;
import io.github.myProject.model.level.FormationTile;

public abstract class EnemyShip extends SpaceShip implements Collidable {
    public enum ActionState {
        IN_FORMATION, DIVING, RETURNING, USING_TRACTOR_BEAM, RETURNING_WITH_CAPTURE
    }

    protected MoveStrategy moveStrategy;
    protected FormationTile assignedTile;
    private ActionState currentState = ActionState.IN_FORMATION;

    public EnemyShip(float x, float y, Faction faction, int health, float speed) {
        super(x, y, faction, health, speed);
    }

    public boolean rollCriticalHit() {
        return false;
    }

    public void setAssignedTile(FormationTile assignedTile) {
        this.assignedTile = assignedTile;
    }

    public FormationTile getAssignedTile() {
        return assignedTile;
    }

    public ActionState getCurrentState() {
        return currentState;
    }

    public void setCurrentState(ActionState state) {
        this.currentState = state;
    }

    @Override
    public void onCollision(GameEntity other) {
        if (other instanceof PlayerShip) {
            PlayerShip player = (PlayerShip) other;
            if (player.isInState("BEING_CAPTURED") || player.isInState("CAPTURED")) {
                return;
            }
        }
        this.setAlive(false);
    }


    @Override
    public void update(float delta) {
        if (moveStrategy != null) {
            moveStrategy.update(this, delta);
        }
        this.hitBox.setPosition(position.x, position.y);
    }

    public MoveStrategy getMoveStrategy() {
        return this.moveStrategy;
    }

    public void setMoveStrategy(MoveStrategy ms) {
        this.moveStrategy = ms;
    }

    public abstract int getPointValue();
}
