package io.github.myProject.model.entities;

import com.badlogic.gdx.math.Rectangle;

/**
 * Interface for entities that participate in collision detection.
 */
public interface Collidable {
    Rectangle getHitBox();
    void onCollision(GameEntity other);
}
