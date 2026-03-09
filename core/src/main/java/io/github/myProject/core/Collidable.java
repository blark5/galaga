package io.github.myProject.core;

import com.badlogic.gdx.math.Rectangle;
import io.github.myProject.entities.GameEntity;

/**
 * Interface for entities that participate in collision detection.
 */
public interface Collidable {
    Rectangle getHitBox();
    void onCollision(GameEntity other);
}
