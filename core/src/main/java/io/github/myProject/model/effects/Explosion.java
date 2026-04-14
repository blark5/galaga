package io.github.myProject.model.effects;

import io.github.myProject.model.entities.GameEntity;
import com.badlogic.gdx.math.Vector2;
import java.util.HashSet;
import java.util.Set;

public class Explosion extends AreaEffect {
    private final Set<GameEntity> hitEntities = new HashSet<>();

    public Explosion(float x, float y) {
        super(x, y, 5f, 40f, 0.4f); // 5 damage, 40 radius, 0.4s duration
    }

    @Override
    public void applyEffect(GameEntity target) {
        if (!hitEntities.contains(target)) {
            if (target instanceof io.github.myProject.model.entities.SpaceShip) {
                ((io.github.myProject.model.entities.SpaceShip) target).takeDamage((int) this.damage);
            }
            hitEntities.add(target);
        }
    }

    @Override
    public boolean isInside(GameEntity e) {
        Vector2 center = new Vector2(e.getHitBox().x + e.getHitBox().width / 2, e.getHitBox().y + e.getHitBox().height / 2);
        return center.dst(this.x, this.y) <= this.radius;
    }
}
