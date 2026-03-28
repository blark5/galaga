package io.github.myProject.model.physics;

import com.badlogic.gdx.math.Rectangle;
import io.github.myProject.model.entities.GameEntity;

/**
 * Interface for entities that participate in collision detection.
 */
public interface Collidable {
    Rectangle getHitBox();
    void onCollision(GameEntity other);
}
