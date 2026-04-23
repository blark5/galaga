package io.github.myProject.model.entities;

import io.github.myProject.model.physics.Collidable;
import io.github.myProject.util.Faction;
import io.github.myProject.model.movement.MoveStrategy;
import io.github.myProject.model.level.FormationTile;
import io.github.myProject.util.exceptions.InvalidEntityStateException;

/**
 * Base abstract class for all enemy vessels.
 * Implements the Collidable interface for interaction with projectiles.
 * Maintains an AI state and utilizes the Strategy pattern for movement.
 */
public abstract class EnemyShip extends SpaceShip implements Collidable {
    /**
     * Enumerates the possible high-level behaviors of an enemy vessel.
     */
    public enum ActionState {
        /** Currently hovering in the defensive formation */
        IN_FORMATION, 
        /** Actively diving toward the player's position */
        DIVING, 
        /** Moving back to its assigned slot in the formation */
        RETURNING, 
        /** Boss-specific: Emitting a capture beam to kidnap the player */
        USING_TRACTOR_BEAM, 
        /** Returning to formation while carrying a captured player ship */
        RETURNING_WITH_CAPTURE
    }

    /** The current movement strategy assigned to this enemy (Strategy Pattern) */
    protected MoveStrategy moveStrategy;
    
    /** The specific tile location within the formation this enemy is assigned to */
    protected FormationTile assignedTile;
    
    /** The current behavioral state */
    private ActionState currentState = ActionState.IN_FORMATION;

    /**
     * Constructs a baseline enemy ship with standard combat stats.
     * @param x Initial horizontal world position.
     * @param y Initial vertical world position.
     * @param faction Ownership faction (ENEMY).
     * @param health Starting HP capacity.
     * @param speed Base speed.
     */
    public EnemyShip(float x, float y, Faction faction, int health, float speed) {
        super(x, y, faction, health, speed);
    }

    /**
     * Determines if the enemy should deliver a critical hit (if applicable).
     * @return true if the hit is critical, false otherwise.
     */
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
        if (state == null) {
            throw new InvalidEntityStateException("Cannot change EnemyShip to a null state.");
        }
        this.currentState = state;
    }

    /**
     * Handles what happens when an enemy collides with another entity.
     * Standard enemies are destroyed on impact unless they are colliding with a
     * player already in a "being captured" or "captured" sequence.
     * 
     * @param other The entity that was hit.
     */
    @Override
    public void onCollision(GameEntity other) {
        //if player is actively being captured - do nothing, otherwise - die
        if (other instanceof PlayerShip) {
            PlayerShip player = (PlayerShip) other;
            if (player.isInState("BEING_CAPTURED") || player.isInState("CAPTURED")) {
                return;
            }
        }
        this.setAlive(false);
    }


    /** //EnemyShip.java
     * Updates enemy movement using the strategy object and snaps the hitbox to position.
     * @param delta Seconds elapsed.
     */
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

    /**
     * Returns the value of destroying this specific enemy type.
     * @return Point value as an integer.
     */
    public abstract int getPointValue();
}
