package io.github.myProject.model.effects;

import io.github.myProject.model.entities.GameEntity;
import com.badlogic.gdx.math.Vector2;
import java.util.HashSet;
import java.util.Set;

/**
 * A standard area-of-effect damage event caused by entity destruction.
 * Deals damage to all entities within its radius using a Set to 
 * prevent double-damage in successive frames.
 */
public class Explosion extends AreaEffect {
    /** Maintains a history of targets already damaged by this explosion instance. */
    private final Set<GameEntity> hitEntities = new HashSet<>();

    /**
     * Constructs a standard explosion at the specified location.
     * 5 damage and a 40-unit radius over a 0.4s duration.
     * @param x Center horizontal position.
     * @param y Center vertical position.
     */
    public Explosion(float x, float y) {
        super(x, y, 5f, 40f, 0.4f); // 5 damage, 40 radius, 0.4s duration
    }

    /**
     * Inflicts damage on a target if it hasn't been hit by this specific explosion frame yet.
     * @param target The GameEntity within range.
     */
    @Override
    public void applyEffect(GameEntity target) {
        if (!hitEntities.contains(target)) {
            if (this.mediator != null) {
                this.mediator.notify(this, "DEAL_DAMAGE", target);
            }
            hitEntities.add(target);
        }
    }

    /**
     * Calculates if the center of an entity's hitbox falls within the explosion's radius.
     * @param e The entity to test.
     * @return true if the entity's center is inside the explosion sphere.
     */
    @Override
    public boolean isInside(GameEntity e) {
        Vector2 center = new Vector2(e.getHitBox().x + e.getHitBox().width / 2, e.getHitBox().y + e.getHitBox().height / 2);
        return center.dst(this.x, this.y) <= this.radius;
    }
}
