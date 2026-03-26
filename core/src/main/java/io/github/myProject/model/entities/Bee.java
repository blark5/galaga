package io.github.myProject.model.entities;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import io.github.myProject.model.Collidable;

public class Bee extends EnemyShip implements Collidable {
    private Texture texture;

    public Bee(float x, float y, Texture texture) {
        super(x, y, 50, 100f); // 50 health, 100 speed
        this.texture = texture;
    }

    @Override
    public void render(SpriteBatch batch) {
        batch.draw(texture, position.x, position.y);
    }

    @Override
    public void fire() {
        // Implementation for Bee firing...
    }

    @Override
    public void onCollision(GameEntity other) {
        // Handle logic when a Bee hits something
    }
}
