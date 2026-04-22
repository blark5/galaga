package io.github.myProject.model.physics;

import com.badlogic.gdx.math.Rectangle;
import io.github.myProject.model.entities.GameEntity;

/**
 * Interface for entities that participate in collision detection.
 * Defines the contract for retrieving bounding boxes and handling collision events.
 */
public interface Collidable {
    /**
     * Retrieves the physical boundaries of the entity.
     * @return A Rectangle object in world coordinates.
     */
    Rectangle getHitBox();

    /**
     * Callback triggered when this entity intersects with another GameEntity.
     * @param other The entity involved in the collision.
     */
    void onCollision(GameEntity other);
}
